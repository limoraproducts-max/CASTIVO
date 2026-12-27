package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.core.stringsFor
import com.example.data.ArtistProfile
import com.example.data.CastingCall
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.CastivoBannerImage
import com.example.ui.components.CastivoEmptyState
import com.example.ui.components.CastivoLogoMark
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGrey

@Composable
fun HomeScreen(
    language: AppLanguage,
    userName: String,
    castingCallsState: UiState<List<CastingCall>>,
    artistsState: UiState<List<ArtistProfile>>,
    onOpenDiscoverCastings: () -> Unit,
    onOpenDiscoverTalent: () -> Unit,
    onOpenAcademy: () -> Unit,
    onOpenAuditionRoom: () -> Unit,
    onOpenAiMatcher: () -> Unit,
    onOpenPhotoshootMarket: () -> Unit,
    onOpenTalentFeed: () -> Unit,
    onOpenSafetyCenter: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = stringsFor(language)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CastivoLogoMark(size = 34.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onOpenDiscoverCastings,
                        modifier = Modifier.testTag("home_search_button"),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search Castivo", tint = PureWhite)
                    }
                    IconButton(
                        onClick = onOpenSafetyCenter,
                        modifier = Modifier.testTag("home_safety_button"),
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Safety & Alerts", tint = ChampagneGold)
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenProfile)
                            .testTag("home_avatar_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        AvatarMonogram(name = userName, size = 34.dp)
                    }
                }
            }
        }

        // Cinematic Hero Card
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(DarkGrey),
            ) {
                CastivoBannerImage(
                    resId = R.drawable.img_hero_spotlight_1798361267484,
                    contentDescription = "Castivo spotlight stage",
                    aspectRatio = 16f / 10f,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to DeepBlack.copy(alpha = 0.92f),
                                0.65f to DeepBlack.copy(alpha = 0.65f),
                                1.0f to Color.Transparent,
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    GoldTagChip(text = strings.subtitle)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.heroTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureWhite,
                            maxLines = 2,
                        )
                        Text(
                            text = strings.heroBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldPrimaryButton(
                            text = strings.findCasting,
                            onClick = onOpenDiscoverCastings,
                            modifier = Modifier.weight(1f),
                            testTag = "hero_find_casting_button",
                        )
                        GoldOutlinedButton(
                            text = strings.exploreTalent,
                            onClick = onOpenDiscoverTalent,
                            modifier = Modifier.weight(1f),
                            testTag = "hero_explore_talent_button",
                        )
                    }
                }
            }
        }

        // Studio Quick Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(title = strings.recommendedForYou)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StudioTile(
                        icon = Icons.Rounded.Videocam,
                        title = strings.auditionRoom,
                        subtitle = "Self-Tapes",
                        onClick = onOpenAuditionRoom,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_audition_room",
                    )
                    StudioTile(
                        icon = Icons.Rounded.AutoAwesome,
                        title = strings.aiMatcher,
                        subtitle = "Gemini AI",
                        onClick = onOpenAiMatcher,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_ai_matching",
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StudioTile(
                        icon = Icons.Rounded.CameraAlt,
                        title = strings.photoshootMarket,
                        subtitle = "Studios & MUA",
                        onClick = onOpenPhotoshootMarket,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_photoshoot",
                    )
                    StudioTile(
                        icon = Icons.Rounded.PlayCircle,
                        title = strings.talentFeed,
                        subtitle = "Reels & Showcase",
                        onClick = onOpenTalentFeed,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_talent_feed",
                    )
                }
            }
        }

        // Castivo Acting Academy ₹50 Offer Banner
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenAcademy)
                    .testTag("home_academy_banner"),
            ) {
                CastivoBannerImage(
                    resId = R.drawable.img_academy_banner_1798361269163,
                    contentDescription = "Castivo Acting Academy",
                    aspectRatio = 16f / 8.5f,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to DeepBlack.copy(alpha = 0.94f),
                                0.68f to DeepBlack.copy(alpha = 0.72f),
                                1.0f to DeepBlack.copy(alpha = 0.25f),
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    GoldTagChip(text = strings.academyOfferBadge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.academyHeadline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = strings.academySub,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.School,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = strings.joinAcademy,
                            style = MaterialTheme.typography.labelLarge,
                            color = LuxuryGold,
                        )
                    }
                }
            }
        }

        // Active Casting Calls section (NO fake jobs — real Firestore data only!)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(
                    title = strings.trendingCastings,
                    actionText = "See all",
                    onActionClick = onOpenDiscoverCastings,
                )
                val calls = (castingCallsState as? UiState.Success)?.data.orEmpty()
                if (calls.isEmpty()) {
                    CastivoEmptyState(
                        icon = Icons.Rounded.MovieFilter,
                        title = "Ready for Live Opportunities",
                        subtitle = strings.noCastingsYet,
                        actionLabel = strings.postCasting,
                        onAction = onOpenCreate,
                    )
                } else {
                    calls.take(4).forEach { call ->
                        LuxuryCard(onClick = onOpenDiscoverCastings) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GoldTagChip(call.category)
                                if (call.recruiterVerified) VerifiedChip(strings.verifiedBadge)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = call.projectName,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "${call.roleName} • ${call.productionCompany}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MutedSilver,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        "${call.locationCity}, ${call.locationState}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                    )
                                }
                                Text(
                                    "${call.paidType} ${call.compensationText}".trim(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryGold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Artists (real Firestore public profiles)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(
                    title = strings.featuredTalent,
                    actionText = "Directory",
                    onActionClick = onOpenDiscoverTalent,
                )
                val artists = (artistsState as? UiState.Success)?.data.orEmpty()
                if (artists.isEmpty()) {
                    CastivoEmptyState(
                        icon = Icons.Rounded.Shield,
                        title = "Build Your Digital Portfolio",
                        subtitle = strings.noArtistsYet,
                        actionLabel = "Complete Profile",
                        onAction = onOpenProfile,
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(artists.take(8), key = { it.id.ifBlank { it.userId } }) { artist ->
                            Surface(
                                color = DarkGrey,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier
                                    .width(175.dp)
                                    .clickable(onClick = onOpenDiscoverTalent),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        AvatarMonogram(artist.displayName, size = 40.dp)
                                        if (artist.verifiedBadge) VerifiedChip("Pro")
                                    }
                                    Text(
                                        artist.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        artist.category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        "${artist.city}, ${artist.state}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Legal disclosure
        item {
            Text(
                text = strings.disclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = SubtleGrey,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun StudioTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = DarkGrey,
        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GoldGlow),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = LuxuryGold, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver,
                    maxLines = 1,
                )
            }
        }
    }
}
