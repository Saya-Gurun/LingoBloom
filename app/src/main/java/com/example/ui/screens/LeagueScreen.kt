package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.example.ui.components.rememberSampledImagePainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LeaguePeer
import com.example.ui.LingoBloomUiState
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroStandardHeader
import com.example.ui.components.LingoBloomBrandBar
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun LeagueScreen(
    state: LingoBloomUiState,
    onQuickPracticeClick: () -> Unit,
    onEditUsernameClick: () -> Unit,
    onBuyStreakFreeze: () -> Unit,
    onRefillHearts: () -> Unit,
    onBuyXpBoost: () -> Unit,
    onClaimFreeCoins: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val profile = state.profile

    val sortedLeaderboard = remember(profile.username, profile.xp, profile.streakDays) {
        val peers = listOf(
            LeaguePeer(
                username = "nadia",
                displayName = "Nadia Kusuma",
                streakDays = 12,
                xp = 185,
            ),
            LeaguePeer(
                username = "rizky",
                displayName = "Rizky Pratama",
                streakDays = 7,
                xp = 140,
            ),
            LeaguePeer(
                username = "sari",
                displayName = "Sari Melati",
                streakDays = 5,
                xp = 95,
            ),
            LeaguePeer(
                username = "dimas",
                displayName = "Dimas Wijaya",
                streakDays = 4,
                xp = 65,
            ),
            LeaguePeer(
                username = "tari",
                displayName = "Tari Anggraini",
                streakDays = 2,
                xp = 35,
            ),
            LeaguePeer(
                username = profile.username,
                displayName = "@${profile.username}",
                streakDays = profile.streakDays,
                xp = profile.xp,
                isCurrentUser = true,
            ),
        )
        peers.sortedWith(compareByDescending<LeaguePeer> { it.xp }.thenByDescending { it.isCurrentUser })
    }

    val userRank = sortedLeaderboard.indexOfFirst { it.isCurrentUser } + 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LingoBloomBrandBar(
            onQuickPracticeClick = onQuickPracticeClick,
            profile = profile,
            onEditUsernameClick = onEditUsernameClick,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Purple Hero Card with Rank Badge & Trophy Emblem
                item(key = "league_hero_card") {
                    BloomHeroCard(cornerRadius = 24.dp) {
                        BloomHeroStandardHeader(
                            badgeText = "PERINGKAT #$userRank · ${if (userRank <= 3) "ZONA PROMOSI" else "KEJAR TOP 3"}",
                            title = "Liga Perunggu",
                            subtitle = "3 besar naik ke Liga Perak · Total Anda: ${profile.xp} XP",
                            rightAccessory = {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFFEF3C7),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(68.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = "Piala Liga Perunggu",
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                }
                            },
                        )
                    }
                }

                // Papan Peringkat Card
                item(key = "league_leaderboard_card") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Papan Peringkat",
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Top 3 Promosi",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.success,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                sortedLeaderboard.forEachIndexed { idx, peer ->
                                    val rank = idx + 1
                                    val inPromotionZone = rank <= 3
                                    val xpColor = when {
                                        peer.isCurrentUser -> MaterialTheme.colorScheme.primary
                                        inPromotionZone -> extended.success
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (peer.isCurrentUser) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        } else {
                                            MaterialTheme.colorScheme.background
                                        },
                                        border = BorderStroke(
                                            width = if (peer.isCurrentUser) 2.dp else 1.dp,
                                            color = if (peer.isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                if (peer.isCurrentUser) {
                                                    Image(
                                                        painter = rememberSampledImagePainter(
                                                            resId = R.drawable.img_tutor_avatar,
                                                            targetWidthDp = 38.dp,
                                                            targetHeightDp = 38.dp,
                                                            preferRgb565 = true,
                                                        ),
                                                        contentDescription = peer.displayName,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(38.dp)
                                                            .clip(CircleShape)
                                                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                                    )
                                                } else {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (inPromotionZone) extended.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                        modifier = Modifier.size(36.dp),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "$rank",
                                                                fontFamily = OutfitFontFamily,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (inPromotionZone) extended.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            )
                                                        }
                                                    }
                                                }

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    ) {
                                                        Text(
                                                            text = peer.displayName,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (peer.isCurrentUser) {
                                                                MaterialTheme.colorScheme.primary
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurface
                                                            },
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        if (peer.isCurrentUser) {
                                                            Surface(
                                                                shape = CircleShape,
                                                                color = MaterialTheme.colorScheme.surface,
                                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                                            ) {
                                                                Text(
                                                                    text = "Anda · #$rank",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    fontWeight = FontWeight.Bold,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = buildString {
                                                            append("Streak ${peer.streakDays} hari")
                                                            if (peer.isCurrentUser && inPromotionZone) append(" · Zona Promosi")
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (peer.isCurrentUser) {
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        },
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.width(8.dp))

                                            Text(
                                                text = "${peer.xp} XP",
                                                fontFamily = OutfitFontFamily,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = xpColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Toko Item & Daya Card with 3 Side-by-Side Tiles + Emerald Claim CTA
                item(key = "league_shop_card") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Toko Item & Daya",
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = extended.goldContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MonetizationOn,
                                            contentDescription = null,
                                            tint = extended.goldAccent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "${profile.coins} Koin",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = extended.onGoldContainer,
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val freezeFull = profile.streakFreezes >= 2
                                ShopGridTile(
                                    icon = Icons.Rounded.Shield,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    title = "Freeze",
                                    statusText = "${profile.streakFreezes} / 2",
                                    priceLabel = if (freezeFull) "Penuh" else "20 Koin",
                                    isHighlighted = false,
                                    enabled = !freezeFull && profile.coins >= 20,
                                    onClick = onBuyStreakFreeze,
                                    testTag = "shop_buy_streak_freeze",
                                    modifier = Modifier.weight(1f),
                                )

                                val heartsFull = profile.hearts >= 5
                                ShopGridTile(
                                    icon = Icons.Rounded.Favorite,
                                    iconTint = MaterialTheme.colorScheme.error,
                                    title = "Nyawa",
                                    statusText = "${profile.hearts} / 5",
                                    priceLabel = if (heartsFull) "Penuh" else "15 Koin",
                                    isHighlighted = false,
                                    enabled = !heartsFull && profile.coins >= 15,
                                    onClick = onRefillHearts,
                                    testTag = "shop_refill_hearts",
                                    modifier = Modifier.weight(1f),
                                )

                                ShopGridTile(
                                    icon = Icons.Rounded.Bolt,
                                    iconTint = extended.goldAccent,
                                    title = "2× XP",
                                    statusText = if (profile.isXpBoostActive) "Aktif" else "25 Koin",
                                    priceLabel = if (profile.isXpBoostActive) "Siap" else "Aktifkan",
                                    isHighlighted = profile.isXpBoostActive,
                                    enabled = !profile.isXpBoostActive && profile.coins >= 25,
                                    onClick = onBuyXpBoost,
                                    testTag = "shop_buy_xp_boost",
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Button(
                                onClick = onClaimFreeCoins,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extended.success,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("claim_free_coins_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Klaim +25 Koin Gratis",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopGridTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    statusText: String,
    priceLabel: String,
    isHighlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = if (isHighlighted) {
            extended.goldContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.background
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isHighlighted) {
                extended.goldAccent.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            },
        ),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isHighlighted) extended.onGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (enabled) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = priceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
