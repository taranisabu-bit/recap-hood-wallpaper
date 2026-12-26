package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AmoledGradients
import com.example.ui.theme.AuroraGradientButton
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGlassFill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.frostedGlassCard
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.92f) }
    val alpha = remember { Animatable(1f) }
    val progress = remember { Animatable(0.08f) }
    val ringPulse = remember { Animatable(0.15f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                scale.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
            }
            launch {
                ringPulse.animateTo(1f, animationSpec = tween(850, easing = FastOutSlowInEasing))
            }
            progress.animateTo(1f, animationSpec = tween(1050, easing = FastOutSlowInEasing))
        }
        delay(180)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f - 40f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberViolet.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.25f),
                    radius = size.maxDimension * 0.45f,
                ),
                center = Offset(size.width * 0.25f, size.height * 0.25f),
                radius = size.maxDimension * 0.45f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.65f),
                    radius = size.maxDimension * 0.42f,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.65f),
                radius = size.maxDimension * 0.42f,
            )

            val baseRadius = size.minDimension * 0.24f
            val ringColors = listOf(NeonCyan, CyberViolet, VividMagenta)
            for (i in 1..3) {
                val r = baseRadius + (i * 80f * ringPulse.value)
                val ringAlpha = (0.36f / i) * (1f - 0.12f * ringPulse.value)
                drawCircle(
                    color = ringColors[i - 1].copy(alpha = ringAlpha),
                    radius = r,
                    center = center,
                    style = Stroke(width = if (i == 1) 2.2f else 1.2f),
                )
            }
        }

        Column(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .frostedGlassCard(cornerRadius = 28.dp, highlightColor = NeonCyan)
                    .padding(4.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.recap_hood_icon_1798306210757),
                    contentDescription = "Recap Hood & Wallpaper Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "RECAP HOOD",
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 5.sp,
                    fontSize = 31.sp,
                ),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "& WALLPAPER",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 6.sp),
                color = NeonCyan,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = DeepGlassFill,
                border = BorderStroke(0.9.dp, AmoledGradients.glassCardBorder),
            ) {
                Text(
                    text = "3D GLASS · 2K & 4K AMOLED",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp, start = 48.dp, end = 48.dp)
                .widthIn(max = 260.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0.06f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(AmoledGradients.primaryAurora),
                )
            }
            Text(
                text = "INITIALIZING GALLERY",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
                color = SilverText,
            )
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onPreviewGallery: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "login_3d_bg")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift_phase",
    )
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns",
    )
    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack),
    ) {
        // Layer 1: Animated Ken Burns 3D Background Wallpaper
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_amoled_supercar_1798306212364)
        } else {
            null
        }
        AsyncImage(
            model = R.drawable.img_amoled_supercar_1798306212364,
            contentDescription = "Animated 3D AMOLED hypercar background",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                    translationX = sin(driftPhase) * 26f
                    translationY = cos(driftPhase) * 18f
                }
                .alpha(0.55f),
        )

        // Layer 2: Moving Colorful Aurora Orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val orb1 = Offset(
                x = size.width * (0.22f + 0.16f * sin(driftPhase)),
                y = size.height * (0.20f + 0.08f * cos(driftPhase)),
            )
            val orb2 = Offset(
                x = size.width * (0.78f - 0.14f * cos(driftPhase)),
                y = size.height * (0.36f + 0.10f * sin(driftPhase)),
            )
            val orb3 = Offset(
                x = size.width * (0.50f + 0.18f * sin(driftPhase + 1.2f)),
                y = size.height * (0.82f + 0.06f * cos(driftPhase)),
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(CyberViolet.copy(alpha = 0.44f), Color.Transparent), center = orb1, radius = size.maxDimension * 0.40f),
                center = orb1,
                radius = size.maxDimension * 0.40f,
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(NeonCyan.copy(alpha = 0.34f), Color.Transparent), center = orb2, radius = size.maxDimension * 0.36f),
                center = orb2,
                radius = size.maxDimension * 0.36f,
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(VividMagenta.copy(alpha = 0.30f), Color.Transparent), center = orb3, radius = size.maxDimension * 0.38f),
                center = orb3,
                radius = size.maxDimension * 0.38f,
            )
        }

        // Layer 3: Floating 3D Perspective Wallpaper Cards Showcase
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .statusBarsPadding()
                .padding(top = 66.dp)
                .align(Alignment.TopCenter),
            contentAlignment = Alignment.Center,
        ) {
            Floating3DWallpaperCard(
                drawableRes = R.drawable.img_amoled_anime_1798306213470,
                accentColor = VividMagenta,
                modifier = Modifier
                    .width(134.dp)
                    .offset(x = (-104).dp, y = 26.dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationY = 22f + sin(driftPhase) * 7f
                        rotationX = 6f + cos(driftPhase) * 4f
                        rotationZ = -11f + sin(driftPhase) * 2.5f
                        translationY = sin(driftPhase + 0.8f) * 18f
                    },
            )
            Floating3DWallpaperCard(
                drawableRes = R.drawable.img_amoled_gaming_1798306213380,
                accentColor = NeonCyan,
                modifier = Modifier
                    .width(134.dp)
                    .offset(x = 104.dp, y = 24.dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationY = -22f + cos(driftPhase) * 7f
                        rotationX = -5f + sin(driftPhase) * 4f
                        rotationZ = 11f - sin(driftPhase) * 2.5f
                        translationY = cos(driftPhase + 1.4f) * 18f
                    },
            )
            Floating3DWallpaperCard(
                drawableRes = R.drawable.img_amoled_supercar_1798306212364,
                accentColor = SolarAmber,
                modifier = Modifier
                    .width(152.dp)
                    .graphicsLayer {
                        cameraDistance = 16f * density
                        rotationY = sin(driftPhase) * 10f
                        rotationX = cos(driftPhase) * 6f
                        translationY = sin(driftPhase) * -14f
                    },
            )
        }

        // Bottom atmospheric vignette for razor-sharp glass legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AmoledBlack.copy(alpha = 0.25f),
                            AmoledBlack.copy(alpha = 0.12f),
                            AmoledBlack.copy(alpha = 0.68f),
                            AmoledBlack.copy(alpha = 0.94f),
                        )
                    )
                ),
        )

        // Layer 4: Foreground Brand Bar & Frosted Glass Login Panel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .frostedGlassCard(cornerRadius = 14.dp, highlightColor = NeonCyan)
                        .padding(2.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.recap_hood_icon_1798306210757),
                        contentDescription = "App Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
                Column {
                    Text(
                        text = "RECAP HOOD",
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                        color = PureWhite,
                    )
                    Text(
                        text = "& WALLPAPER",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
                        color = NeonCyan,
                    )
                }
            }

            // Frosted Glass Action Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlassCard(cornerRadius = 26.dp, highlightColor = CyberViolet)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AuthFeaturePill("3D GLASS", NeonCyan)
                    AuthFeaturePill("2K / 4K", VividMagenta)
                    AuthFeaturePill("LIVE SYNC", NeonEmerald)
                }

                Text(
                    text = "Darkness,\nCurated in 3D.",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                    ),
                    color = PureWhite,
                )

                Text(
                    text = "Explore Supercars, Anime, Gaming & AMOLED walls in vivid 2K/4K with cloud favorites and instant apply.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverText,
                )

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonContainer.copy(alpha = 0.9f),
                        border = BorderStroke(0.75.dp, CrimsonAlert.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                AuroraGradientButton(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            },
                        )
                    },
                    enabled = !isLoading,
                    brush = AmoledGradients.primaryAurora,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PureWhite),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "G",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ElectricBlue,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPreviewGallery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .testTag("preview_gallery_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AmoledGradients.cyberSunset),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Preview 3D Wallpapers",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Secured by Firebase Auth · Owner Admin Verified",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverText,
                    )
                }
            }
        }
    }
}

@Composable
private fun Floating3DWallpaperCard(
    drawableRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface)
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f),
                        accentColor.copy(alpha = 0.75f),
                        accentColor.copy(alpha = 0.2f),
                    )
                ),
                shape = RoundedCornerShape(18.dp),
            ),
    ) {
        val inspectionPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
        AsyncImage(
            model = drawableRes,
            contentDescription = null,
            placeholder = inspectionPainter,
            error = inspectionPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Specular diagonal glass sheen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent,
                            accentColor.copy(alpha = 0.16f),
                        )
                    )
                ),
        )
    }
}

@Composable
private fun AuthFeaturePill(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.55f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
    }
}
