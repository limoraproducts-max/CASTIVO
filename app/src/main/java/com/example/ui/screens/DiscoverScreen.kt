package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.core.stringsFor
import com.example.data.ArtistProfile
import com.example.data.BookmarkItem
import com.example.data.CastingCall
import com.example.data.TalentPost
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.CastivoEmptyState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.VerifiedChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald

@Composable
fun DiscoverScreen(
    language: AppLanguage,
    initialTab: Int = 0,
    currentUserId: String,
    castingCallsState: UiState<List<CastingCall>>,
    artistsState: UiState<List<ArtistProfile>>,
    talentPostsState: UiState<List<TalentPost>>,
    bookmarksState: UiState<List<BookmarkItem>>,
    onApply: (CastingCall, note: String, link: String) -> Unit,
    onToggleBookmark: (CastingCall, isSaved: Boolean) -> Unit,
    onLikePost: (String) -> Unit,
    onReport: (targetType: String, targetId: String, reason: String) -> Unit,
    onMessagePeer: (peerId: String, peerTitle: String) -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = stringsFor(language)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var paidOnly by remember { mutableStateOf(false) }
    var fresherOnly by remember { mutableStateOf(false) }
    var selectedCallForApply by remember { mutableStateOf<CastingCall?>(null) }

    val savedIds = remember(bookmarksState) {
        (bookmarksState as? UiState.Success)?.data?.map { it.castingCallId }?.toSet().orEmpty()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = LuxuryGold,
        unfocusedBorderColor = BorderHairline,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        cursorColor = LuxuryGold,
        focusedPlaceholderColor = MutedSilver,
        unfocusedPlaceholderColor = MutedSilver,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
    ) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = strings.navDiscover,
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search roles, cities, languages, artists...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryGold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input"),
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DeepBlack,
            contentColor = ChampagneGold,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = LuxuryGold,
                )
            },
        ) {
            listOf("Castings", "Talent", "Feed").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == idx) ChampagneGold else MutedSilver,
                        )
                    },
                    modifier = Modifier.testTag("discover_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val allCalls = (castingCallsState as? UiState.Success)?.data.orEmpty()
                val filtered = allCalls.filter { c ->
                    val q = searchQuery.trim().lowercase()
                    val matchesQuery = q.isEmpty() ||
                        c.projectName.lowercase().contains(q) ||
                        c.roleName.lowercase().contains(q) ||
                        c.locationCity.lowercase().contains(q) ||
                        c.category.lowercase().contains(q) ||
                        c.languages.any { it.lowercase().contains(q) }
                    val matchesPaid = !paidOnly || c.paidType == "PAID"
                    val matchesFresher = !fresherOnly || c.fresherFriendly
                    matchesQuery && matchesPaid && matchesFresher
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = paidOnly,
                                    onClick = { paidOnly = !paidOnly },
                                    label = { Text("Paid Only") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                        selectedLabelColor = ChampagneGold,
                                        containerColor = DarkGrey,
                                        labelColor = MutedSilver,
                                    ),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = fresherOnly,
                                    onClick = { fresherOnly = !fresherOnly },
                                    label = { Text("Fresher Friendly") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                        selectedLabelColor = ChampagneGold,
                                        containerColor = DarkGrey,
                                        labelColor = MutedSilver,
                                    ),
                                )
                            }
                        }
                    }

                    if (castingCallsState is UiState.Error) {
                        item {
                            Text(castingCallsState.message, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (filtered.isEmpty()) {
                        item {
                            CastivoEmptyState(
                                icon = Icons.Rounded.MovieFilter,
                                title = "No Matching Casting Calls",
                                subtitle = strings.noCastingsYet,
                                actionLabel = strings.postCasting,
                                onAction = onOpenCreate,
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { call ->
                            val isSaved = call.id in savedIds
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        GoldTagChip(call.category)
                                        if (call.recruiterVerified) VerifiedChip(strings.verifiedBadge)
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleBookmark(call, isSaved) }) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Save casting call",
                                                tint = if (isSaved) LuxuryGold else MutedSilver,
                                            )
                                        }
                                        IconButton(onClick = { onReport("Casting Call", call.id, "Fake or Suspicious Casting") }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Flag,
                                                contentDescription = "Report fake casting",
                                                tint = MutedSilver,
                                            )
                                        }
                                    }
                                }
                                Text(call.projectName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                Text(
                                    "${call.roleName} • ${call.productionCompany}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(call.roleDescription, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MutedSilver, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${call.locationCity}, ${call.locationState}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                    }
                                    Text(
                                        "${call.paidType} • ${call.compensationText.ifBlank { "Disclosed on shortlist" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (call.paidType == "PAID") VerifiedEmerald else ChampagneGold,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Audition: ${call.auditionType} | Exp: ${call.experienceLevel.ifBlank { "Any" }} | Deadline: ${call.deadlineText.ifBlank { "Open" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver,
                                )
                                if (call.scriptSnippet.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Script: \"${call.scriptSnippet}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldPrimaryButton(
                                        text = strings.applyNow,
                                        onClick = { selectedCallForApply = call },
                                        modifier = Modifier.weight(1f),
                                        testTag = "apply_casting_${call.id}",
                                    )
                                    if (call.recruiterId != currentUserId) {
                                        GoldOutlinedButton(
                                            text = "Message",
                                            onClick = { onMessagePeer(call.recruiterId, call.productionCompany) },
                                            icon = Icons.Rounded.ChatBubbleOutline,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val allArtists = (artistsState as? UiState.Success)?.data.orEmpty()
                val filtered = allArtists.filter { a ->
                    val q = searchQuery.trim().lowercase()
                    q.isEmpty() ||
                        a.displayName.lowercase().contains(q) ||
                        a.category.lowercase().contains(q) ||
                        a.city.lowercase().contains(q) ||
                        a.skills.any { it.lowercase().contains(q) } ||
                        a.languages.any { it.lowercase().contains(q) }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            CastivoEmptyState(
                                icon = Icons.Rounded.PersonSearch,
                                title = "No Public Portfolios Yet",
                                subtitle = strings.noArtistsYet,
                            )
                        }
                    } else {
                        items(filtered, key = { it.id.ifBlank { it.userId } }) { artist ->
                            LuxuryCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AvatarMonogram(artist.displayName, size = 48.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(artist.displayName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                            if (artist.verifiedBadge) VerifiedChip("Pro")
                                        }
                                        Text("${artist.category} • ${artist.city}, ${artist.state}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                        Text("ID: ${artist.castivoId} • ${artist.experienceYears}y exp • ${artist.availability}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                    }
                                }
                                if (artist.bio.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(artist.bio, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                }
                                if (artist.skills.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(artist.skills.take(6)) { GoldTagChip(it) }
                                    }
                                }
                                if (artist.userId != currentUserId && !artist.minorAccount) {
                                    Spacer(Modifier.height(10.dp))
                                    GoldOutlinedButton(
                                        text = "Connect / Invite to Audition",
                                        onClick = { onMessagePeer(artist.userId, artist.displayName) },
                                        icon = Icons.Rounded.ChatBubbleOutline,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else if (artist.minorAccount) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Minor safeguarding active: direct public messaging is restricted.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val posts = (talentPostsState as? UiState.Success)?.data.orEmpty()
                val filtered = posts.filter { p ->
                    val q = searchQuery.trim().lowercase()
                    q.isEmpty() || p.title.lowercase().contains(q) || p.authorName.lowercase().contains(q) || p.caption.lowercase().contains(q)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            CastivoEmptyState(
                                icon = Icons.Rounded.PlayCircle,
                                title = "Talent Feed Awaits Your Reel",
                                subtitle = "Publish acting monologues, modelling photoshoots, dance clips, or BTS moments.",
                                actionLabel = "Create Post",
                                onAction = onOpenCreate,
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AvatarMonogram(post.authorName, size = 38.dp)
                                        Column {
                                            Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                            Text("${post.postType} • ${post.authorCategory}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                        }
                                    }
                                    IconButton(onClick = { onReport("Talent Post", post.id, "Inappropriate Content") }) {
                                        Icon(Icons.Rounded.Flag, contentDescription = "Report post", tint = MutedSilver)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(post.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                                if (post.caption.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(post.caption, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                                }
                                if (post.mediaLabel.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    GoldTagChip("Attached: ${post.mediaLabel}")
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(onClick = { onLikePost(post.id) }) {
                                        Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Like post", tint = LuxuryGold)
                                    }
                                    Text("${post.likeCount} likes", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val applyTarget = selectedCallForApply
    if (applyTarget != null) {
        var note by remember { mutableStateOf("") }
        var link by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selectedCallForApply = null },
            containerColor = DarkGrey,
            title = { Text("Apply: ${applyTarget.roleName}", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${applyTarget.projectName} • Submitting an application does not guarantee casting selection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver,
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Cover Note / Relevant Credits") },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = link,
                        onValueChange = { link = it },
                        label = { Text("Private Self-Tape Link (Optional)") },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Submit Application",
                    onClick = {
                        onApply(applyTarget, note, link)
                        selectedCallForApply = null
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { selectedCallForApply = null }) {
                    Text("Cancel", color = MutedSilver)
                }
            },
        )
    }
}
