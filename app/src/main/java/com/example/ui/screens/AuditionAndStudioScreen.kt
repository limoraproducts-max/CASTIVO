package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiMatchReport
import com.example.core.UiState
import com.example.data.AuditionRecord
import com.example.data.BookingRequest
import com.example.data.CastivoCatalog
import com.example.data.StudioPackage
import com.example.ui.components.CastivoBannerImage
import com.example.ui.components.CastivoEmptyState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald

@Composable
private fun studioFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LuxuryGold,
    unfocusedBorderColor = BorderHairline,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = MutedSilver,
    cursorColor = LuxuryGold,
)

@Composable
fun AuditionRoomScreen(
    auditionsState: UiState<List<AuditionRecord>>,
    onSaveAudition: (title: String, scriptTitle: String, dialogue: String, videoLabel: String, link: String, desc: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedScriptIdx by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var privateLink by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedVideoLabel by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker for selecting existing audition video
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedVideoLabel = uri.lastPathSegment ?: "Selected audition video"
        }
    }

    val currentScript = CastivoCatalog.auditionPracticeScripts[selectedScriptIdx]

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Text("Castivo Audition Room", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            }
        }
        item {
            Box(modifier = Modifier.clip(RoundedCornerShape(18.dp))) {
                CastivoBannerImage(
                    resId = R.drawable.img_audition_room_1798361268031,
                    contentDescription = "Self-tape audition studio",
                    aspectRatio = 16f / 9f,
                )
            }
        }
        item {
            LuxuryCard(borderColor = GoldBorder) {
                Text("Self-Tape Dialogue Script", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CastivoCatalog.auditionPracticeScripts.forEachIndexed { idx, _ ->
                        FilterChip(
                            selected = selectedScriptIdx == idx,
                            onClick = { selectedScriptIdx = idx },
                            label = { Text("Script ${idx + 1}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DeepBlack,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(currentScript.first, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                Spacer(Modifier.height(4.dp))
                Text(currentScript.second, style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)
            }
        }
        item {
            LuxuryCard {
                Text("Submit Private Self-Tape", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Audition Title *") },
                    singleLine = true,
                    colors = studioFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("audition_title_input"),
                )
                Spacer(Modifier.height(8.dp))
                GoldOutlinedButton(
                    text = if (selectedVideoLabel.isBlank()) "Pick Audition Video (Zero-Permission)" else "Selected: $selectedVideoLabel",
                    onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    icon = Icons.Rounded.VideoLibrary,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Note: Cloud video upload requires Firebase Storage configured in Firebase Console. Until then, paste a private unlisted link below to log your audition safely.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = privateLink,
                    onValueChange = { privateLink = it },
                    label = { Text("Private Unlisted Video Link") },
                    singleLine = true,
                    colors = studioFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Director Notes / Slate Info") },
                    colors = studioFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Save Private Audition",
                    onClick = {
                        onSaveAudition(title, currentScript.first, currentScript.second, selectedVideoLabel, privateLink, description)
                        title = ""
                        privateLink = ""
                        description = ""
                        selectedVideoLabel = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "audition_save_button",
                )
            }
        }
        item {
            Text("Submission History", style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }
        val list = (auditionsState as? UiState.Success)?.data.orEmpty()
        if (list.isEmpty()) {
            item {
                CastivoEmptyState(
                    icon = Icons.Rounded.VideoLibrary,
                    title = "No Self-Tapes Yet",
                    subtitle = "Practice the dialogue scripts above and log private audition records securely.",
                )
            }
        } else {
            items(list, key = { it.id }) { a ->
                LuxuryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(a.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        GoldTagChip(a.status)
                    }
                    if (a.scriptTitle.isNotBlank()) {
                        Text(a.scriptTitle, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    }
                    if (a.privateLink.isNotBlank()) {
                        Text("Link: ${a.privateLink}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    if (a.feedback.isNotBlank()) {
                        Text("Feedback: ${a.feedback}", style = MaterialTheme.typography.bodySmall, color = VerifiedEmerald)
                    }
                }
            }
        }
    }
}

@Composable
fun AiMatchingScreen(
    aiState: UiState<AiMatchReport>?,
    onRunMatch: (brief: String, mode: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf("Find Talent for a Role") }
    var brief by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Text("AI Talent Matching", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            }
        }
        item {
            LuxuryCard(borderColor = GoldBorder) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LuxuryGold)
                    Text("Ethical Casting Assistant", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Powered by Firebase AI Logic. Matches real Castivo profiles & open casting calls based on skills, languages, city, experience, and availability. Never auto-rejects applicants.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Find Talent for a Role", "Find Castings for Me").forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DeepBlack,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = brief,
                    onValueChange = { brief = it },
                    label = { Text("Describe role or artist profile") },
                    placeholder = { Text("e.g., Male actor, 25–30, Bengali-speaking, Kolkata, camera experience") },
                    minLines = 3,
                    colors = studioFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("ai_match_brief_input"),
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Analyze Matches with Gemini",
                    onClick = { onRunMatch(brief, mode) },
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_match_run_button",
                )
            }
        }

        when (aiState) {
            is UiState.Loading -> item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(color = LuxuryGold)
                    Text("Evaluating live Castivo records...", color = ChampagneGold, style = MaterialTheme.typography.bodySmall)
                }
            }

            is UiState.Error -> item {
                LuxuryCard(borderColor = ErrorCrimson.copy(alpha = 0.5f)) {
                    Text("AI Matching Error", style = MaterialTheme.typography.titleSmall, color = ErrorCrimson)
                    Spacer(Modifier.height(4.dp))
                    Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                }
            }

            is UiState.Success -> {
                item {
                    LuxuryCard(borderColor = GoldBorder) {
                        Text("Match Summary", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        Spacer(Modifier.height(4.dp))
                        Text(aiState.data.summary, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        Spacer(Modifier.height(8.dp))
                        Text(aiState.data.fairnessNote, style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
                    }
                }
                items(aiState.data.recommendations) { rec ->
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(rec.subtitle, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            }
                            GoldTagChip("${rec.matchScore}% match")
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { rec.matchScore / 100f },
                            color = LuxuryGold,
                            trackColor = DeepBlack,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        )
                        Spacer(Modifier.height(8.dp))
                        rec.reasons.forEach { reason ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                                Text(reason, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                            }
                        }
                        if (rec.coachingTip.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Tip: ${rec.coachingTip}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                    }
                }
            }

            null -> Unit
        }
    }
}

@Composable
fun PhotoshootMarketplaceScreen(
    bookingsState: UiState<List<BookingRequest>>,
    onCreateBooking: (provider: String, category: String, pkg: String, priceInr: Long, city: String, date: String, notes: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPkg by remember { mutableStateOf<StudioPackage?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Text("Photoshoot Marketplace", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            }
        }
        item {
            Box(modifier = Modifier.clip(RoundedCornerShape(18.dp))) {
                CastivoBannerImage(
                    resId = R.drawable.img_studio_marketplace_1798361267944,
                    contentDescription = "Fashion photography studio",
                    aspectRatio = 16f / 10f,
                )
            }
        }
        items(CastivoCatalog.photoshootPackages) { pkg ->
            LuxuryCard(borderColor = GoldBorder) {
                GoldTagChip(pkg.category)
                Spacer(Modifier.height(6.dp))
                Text(pkg.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                Text(pkg.deliverables, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(pkg.priceRangeInr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                    GoldPrimaryButton(text = "Request Booking", onClick = { selectedPkg = pkg })
                }
            }
        }
        item {
            Text("My Booking Inquiries", style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }
        val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
        if (bookings.isEmpty()) {
            item {
                CastivoEmptyState(
                    icon = Icons.Rounded.CameraAlt,
                    title = "No Bookings Yet",
                    subtitle = "Compare packages above and submit an inquiry with your preferred Indian city and shoot date.",
                )
            }
        } else {
            items(bookings, key = { it.id }) { b ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(b.packageName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        GoldTagChip(b.status)
                    }
                    Text("${b.city} • ${b.preferredDate} • ₹${b.priceInr}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }
        }
    }

    val target = selectedPkg
    if (target != null) {
        var city by remember { mutableStateOf("Kolkata") }
        var date by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selectedPkg = null },
            containerColor = DarkGrey,
            title = { Text("Book: ${target.title}", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Estimated ${target.priceRangeInr}. Final fee confirmed by provider.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, colors = studioFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Preferred Date (e.g., 15 Jan 2027)") }, colors = studioFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Shoot Goals / References") }, colors = studioFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Send Inquiry",
                    onClick = {
                        onCreateBooking("Castivo Studio Network", target.category, target.title, target.estimatedPriceInr, city, date, notes)
                        selectedPkg = null
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { selectedPkg = null }) { Text("Cancel", color = MutedSilver) }
            },
        )
    }
}
