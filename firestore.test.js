const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";
const OWNER_ADMIN_UID = "owner_admin_1";
const OWNER_EMAIL = "taranisabu@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("wallpapers").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("categories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_settings").doc("global").get());
});

test("User profile isolation and anti-privilege-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastTime(5000);

  // Valid create payload (mirrors Kotlin UserRepository)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "user",
      accessStatus: "active",
      emailVerified: true,
      downloadCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Self-escalation to admin role must fail
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      role: "admin",
      accessStatus: "active",
      emailVerified: true,
      downloadCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shadow update on role must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastTime(1000),
    })
  );

  // Cross-user PII read and list must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Valid owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice AMOLED",
      downloadCount: 1,
      updatedAt: pastTime(1000),
    })
  );
});

test("Email spoofing attack without email_verified is blocked from admin access", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
  const ts = pastTime(3000);

  await assertFails(
    spoofDb.collection("categories").doc("amoled").set({
      name: "AMOLED",
      slug: "amoled",
      description: "Spoof attempt",
      coverUrl: "",
      coverResKey: "img_amoled_gaming",
      sortOrder: 1,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(spoofDb.collection("users").get());
});

test("Verified admin can manage categories, wallpapers, banners, settings, and roles", async () => {
  const adminDb = testEnv.authenticatedContext(OWNER_ADMIN_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const userDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = pastTime(5000);

  // Admin creates category
  await assertSucceeds(
    adminDb.collection("categories").doc("supercars").set({
      name: "Supercars",
      slug: "supercars",
      description: "Matte hypercars on true black",
      coverUrl: "",
      coverResKey: "img_amoled_supercar",
      sortOrder: 1,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin creates published wallpaper (no `id` key inside payload)
  await assertSucceeds(
    adminDb.collection("wallpapers").doc("wall_1").set({
      title: "Obsidian Apex",
      description: "Stealth carbon hypercar.",
      categoryId: "supercars",
      categoryName: "Supercars",
      imageUrl: "",
      thumbnailUrl: "",
      assetId: "",
      resKey: "img_amoled_supercar",
      resolution: "4K AMOLED",
      aspectRatio: "9:16",
      tags: ["supercar", "amoled"],
      featured: true,
      trending: true,
      status: "published",
      uploadedBy: OWNER_ADMIN_UID,
      viewsCount: 0,
      downloadsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject document containing @DocumentId `id` field
  await assertFails(
    adminDb.collection("wallpapers").doc("wall_bad").set({
      id: "wall_bad",
      title: "Bad Doc",
      description: "Includes id field",
      categoryId: "supercars",
      categoryName: "Supercars",
      imageUrl: "",
      thumbnailUrl: "",
      assetId: "",
      resKey: "img_amoled_supercar",
      resolution: "4K",
      aspectRatio: "9:16",
      tags: [],
      featured: false,
      trending: false,
      status: "published",
      uploadedBy: OWNER_ADMIN_UID,
      viewsCount: 0,
      downloadsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // User filtered query succeeds; unfiltered query fails
  await assertSucceeds(userDb.collection("wallpapers").where("status", "==", "published").get());
  await assertFails(userDb.collection("wallpapers").get());

  // User cannot edit wallpaper metadata
  await assertFails(userDb.collection("wallpapers").doc("wall_1").update({ title: "Hacked" }));

  // User can atomically increment viewsCount by exactly +1
  await assertSucceeds(userDb.collection("wallpapers").doc("wall_1").update({ viewsCount: 1 }));
  // User cannot jump viewsCount by +10
  await assertFails(userDb.collection("wallpapers").doc("wall_1").update({ viewsCount: 11 }));

  // User cannot create categories or grant admin role
  await assertFails(
    userDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      label: "admin",
      grantedBy: ALICE_UID,
      createdAt: ts,
    })
  );

  // Admin can manage favorites, banners, settings, and download logs
  await assertSucceeds(
    adminDb.collection("app_settings").doc("global").set({
      appTagline: "Pure Black Luxury Walls",
      maintenanceMode: false,
      featuredSectionTitle: "Featured Drops",
      trendingSectionTitle: "Trending Now",
      allowHighResDownloads: true,
      bannerAdsEnabled: true,
      bannerAdUnitId: "ca-app-pub-3940256099942544/6300978111",
      interstitialAdsEnabled: true,
      interstitialAdUnitId: "ca-app-pub-3940256099942544/1033173712",
      interstitialIntervalDownloads: 3,
      rewardedAdsEnabled: false,
      rewardedAdUnitId: "ca-app-pub-3940256099942544/5224354917",
      admobAppId: "ca-app-pub-3940256099942544~3347511713",
      updatedAt: ts,
    })
  );

  // User favorites isolation
  await assertSucceeds(
    userDb.collection("users").doc(ALICE_UID).collection("favorites").doc("wall_1").set({
      wallpaperId: "wall_1",
      title: "Obsidian Apex",
      categoryId: "supercars",
      categoryName: "Supercars",
      imageUrl: "",
      assetId: "",
      resKey: "img_amoled_supercar",
      resolution: "4K AMOLED",
      createdAt: ts,
    })
  );
  await assertSucceeds(userDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(
    adminDb.collection("users").doc(ALICE_UID).collection("favorites").doc("wall_1").get()
  );

  // Download records strictly scoped
  await assertSucceeds(
    userDb.collection("downloads").doc("dl_1").set({
      userId: ALICE_UID,
      wallpaperId: "wall_1",
      wallpaperTitle: "Obsidian Apex",
      categoryName: "Supercars",
      actionType: "download",
      createdAt: ts,
    })
  );
  await assertSucceeds(userDb.collection("downloads").where("userId", "==", ALICE_UID).get());
  await assertFails(userDb.collection("downloads").get());
  await assertSucceeds(adminDb.collection("downloads").get());
});
