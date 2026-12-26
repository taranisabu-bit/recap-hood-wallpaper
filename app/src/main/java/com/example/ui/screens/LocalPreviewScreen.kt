package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AmoledGradients
import com.example.ui.theme.AuroraGradientButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGlassFill
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.auroraBackdrop
import com.example.ui.theme.frostedGlassCard

private data class BundledPreviewItem(
    val id: String,
    val title: String,
    val category: String,
    val resolution: String,
    val description: String,
    val drawableRes: Int,
)

private val BUNDLED_PREVIEW_ITEMS = listOf(
    BundledPreviewItem(
        id = "prev_supercar",
        title = "Obsidian Apex",
        category = "Supercars",
        resolution = "4K AMOLED",
        description = "Stealth matte-black carbon hypercar emerging from pure OLED darkness.",
        drawableRes = R.drawable.img_amoled_supercar_1798306212364,
    ),
    BundledPreviewItem(
        id = "prev_anime",
        title = "Shadow Ronin",
        category = "Anime",
        resolution = "4K AMOLED",
        description = "Minimalist hooded cyber-ronin silhouette with glowing silver visor line.",
        drawableRes = R.drawable.img_amoled_anime_1798306213470,
    ),
    BundledPreviewItem(
        id = "prev_gaming",
        title = "Eclipse Monolith",
        category = "Gaming",
        resolution = "4K AMOLED",
        description = "Floating obsidian shard with crisp white halo over mirror-black water.",
        drawableRes = R.drawable.img_amoled_gaming_1798306213380,
    ),
    BundledPreviewItem(
        id = "prev_titanium",
        title = "Liquid Titanium",
        category = "Aesthetic",
        resolution = "4K UHD",
        description = "Sculpted dark chrome ribbons dissolving into true #000000 space.",
        drawableRes = R.drawable.img_amoled_hero_banner_1798306213481,
    ),
)

/**
 * Local-only bundled preview screen (zero Firestore calls while unauthenticated).
 * Allows inspecting the AMOLED aesthetic and full-screen preview before Google Sign-In.
 */
@Composable
fun LocalPreviewScreen(
    onBackToSignIn: () -> Unit,
) {
    var selectedItem by remember { mutableStateOf<BundledPreviewItem?>(null) }

    if (selectedItem != null) {
        BundledFullScreenPreview(
            item = selectedItem!!,
            onBack = { selectedItem = null },
            onSignInClick = {
                selectedItem = null
                onBackToSignIn()
            },
        )
        return
    }

    BackHandler(onBack = onBackToSignIn)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auroraBackdrop()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackToSignIn,
                    modifier = Modifier.testTag("preview_back_to_auth"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to sign in",
                        tint = PureWhite,
                    )
                }
                Column {
                    Text(
                        text = "RECAP HOOD",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Text(
                        text = "LOCAL AMOLED PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverText,
                    )
                }
            }

            AuroraGradientButton(
                onClick = onBackToSignIn,
                brush = AmoledGradients.primaryAurora,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("preview_sign_in_cta"),
            ) {
                Text("Sign In", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassCard(cornerRadius = 18.dp, highlightColor = CyberViolet)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Previewing bundled 4K AMOLED samples. Sign in with Google to download, save favorites, sync live drops, or access Admin Console.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                }
            }

            val rows = BUNDLED_PREVIEW_ITEMS.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectedItem = item }
                                .testTag("local_preview_card_${item.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(0.75.dp, PlatinumStroke),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(9f / 14f),
                            ) {
                                val inspectionPainter = if (LocalInspectionMode.current) painterResource(item.drawableRes) else null
                                AsyncImage(
                                    model = item.drawableRes,
                                    contentDescription = item.title,
                                    placeholder = inspectionPainter,
                                    error = inspectionPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(listOf(Color.Transparent, AmoledBlack.copy(alpha = 0.94f)))
                                        ),
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AmoledBlack.copy(alpha = 0.72f),
                                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = "PREVIEW",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${item.category} · ${item.resolution}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SilverText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BundledFullScreenPreview(
    item: BundledPreviewItem,
    onBack: () -> Unit,
    onSignInClick: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var chromeVisible by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { chromeVisible = !chromeVisible },
    ) {
        val inspectionPainter = if (LocalInspectionMode.current) painterResource(item.drawableRes) else null
        AsyncImage(
            model = item.drawableRes,
            contentDescription = item.title,
            placeholder = inspectionPainter,
            error = inspectionPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onBack) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AmoledBlack.copy(alpha = 0.68f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { chromeVisible = false }
                            .testTag("local_preview_hide_ui_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = AmoledBlack.copy(alpha = 0.68f),
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.2f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.VisibilityOff, contentDescription = "Hide UI", tint = PureWhite, modifier = Modifier.size(14.dp))
                                Text("HIDE UI", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, AmoledBlack.copy(alpha = 0.88f), AmoledBlack))
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = SilverText)
                    Text(item.title, style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = SilverText)
                    Spacer(modifier = Modifier.height(4.dp))
                    AuroraGradientButton(
                        onClick = onSignInClick,
                        brush = AmoledGradients.primaryAurora,
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text("Sign in with Google to Download & Apply", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { chromeVisible = true }
                    .testTag("local_preview_exit_button"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CarbonSurface.copy(alpha = 0.82f),
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = "Exit preview", tint = PureWhite, modifier = Modifier.size(16.dp))
                        Text("EXIT PREVIEW", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                    }
                }
            }
        }
    }
}
