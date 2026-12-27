package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.data.ArtistProfile
import com.example.data.CastingApplication
import com.example.data.RecruiterProfile
import com.example.data.SafetyReport
import com.example.data.UserAccount
import com.example.data.VerificationRequest
import com.example.ui.components.AvatarMonogram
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
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.VerifiedEmerald

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LuxuryGold,
    unfocusedBorderColor = BorderHairline,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = MutedSilver,
    cursorColor = LuxuryGold,
)

@Composable
fun ProfileScreen(
    language: AppLanguage,
    isSuperAdmin: Boolean,
    accountState: UiState<UserAccount?>,
    artistProfileState: UiState<ArtistProfile?>,
    recruiterProfileState: UiState<RecruiterProfile?>,
    myApplicationsState: UiState<List<CastingApplication>>,
    recruiterApplicationsState: UiState<List<CastingApplication>>,
    myVerificationsState: UiState<List<VerificationRequest>>,
    onSaveArtistProfile: (ArtistProfile) -> Unit,
    onSaveRecruiterProfile: (RecruiterProfile) -> Unit,
    onUpdateApplicationStatus: (appId: String, status: String) -> Unit,
    onSubmitVerification: (type: String, org: String, docRef: String, notes: String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenSafetyCenter: () -> Unit,
    onOpenAdminConsole: () -> Unit,
    onRequestDeletion: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account = (accountState as? UiState.Success)?.data
    val artist = (artistProfileState as? UiState.Success)?.data
    val recruiter = (recruiterProfileState as? UiState.Success)?.data
    val myApps = (myApplicationsState as? UiState.Success)?.data.orEmpty()
    val recApps = (recruiterApplicationsState as? UiState.Success)?.data.orEmpty()
    val verifs = (myVerificationsState as? UiState.Success)?.data.orEmpty()

    var showEditArtist by remember { mutableStateOf(false) }
    var showEditRecruiter by remember { mutableStateOf(false) }
    var showVerificationDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val displayName = account?.fullName?.ifBlank { null } ?: artist?.displayName ?: "Castivo Member"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Profile Header
        item {
            LuxuryCard(borderColor = GoldBorder) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AvatarMonogram(displayName, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(displayName, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                            if (artist?.verifiedBadge == true || recruiter?.verifiedBadge == true) {
                                VerifiedChip("Pro")
                            }
                        }
                        Text(
                            "ID: ${account?.castivoId ?: "Pending"} • ${account?.role ?: "TALENT"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                        )
                        Text(
                            listOfNotNull(account?.city, account?.state).filter { it.isNotBlank() }.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                        )
                    }
                }
                if (artist != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Portfolio Completeness: ${artist.profileCompleteness}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (artist.profileCompleteness / 100f).coerceIn(0f, 1f) },
                        color = LuxuryGold,
                        trackColor = DeepBlack,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(
                        text = if (account?.role == "RECRUITER") "Edit Company" else "Edit Portfolio",
                        onClick = {
                            if (account?.role == "RECRUITER") showEditRecruiter = true
                            else showEditArtist = true
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "edit_profile_button",
                    )
                    GoldOutlinedButton(
                        text = "Get Verified",
                        onClick = { showVerificationDialog = true },
                        icon = Icons.Rounded.VerifiedUser,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Super Admin Shortcut (visible ONLY to verified owner email!)
        if (isSuperAdmin) {
            item {
                LuxuryCard(borderColor = LuxuryGold, onClick = onOpenAdminConsole) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Super Admin Console", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                            Text("Manage users, verify accounts & moderate safety reports.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        }
                    }
                }
            }
        }

        // Membership Overview (Transparent)
        item {
            LuxuryCard {
                Text("Membership Tier: ${account?.membershipTier ?: "FREE"}", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Spacer(Modifier.height(4.dp))
                Text(
                    "FREE includes basic profile, casting discovery & applications. Artist/Recruiter Premium pricing & limits are configurable server-side. Paid plans never guarantee employment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                )
            }
        }

        // Language Switcher (EN / HI / BN)
        item {
            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = LuxuryGold)
                    Text("App Language", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == language
                        FilterChip(
                            selected = selected,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.nativeLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DeepBlack,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
            }
        }

        // Verification Status
        if (verifs.isNotEmpty()) {
            item {
                LuxuryCard {
                    Text("Verification Requests", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Spacer(Modifier.height(6.dp))
                    verifs.forEach { v ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(v.requestedType, style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)
                            GoldTagChip(v.status)
                        }
                    }
                }
            }
        }

        // Applications Tracker (Talent)
        item {
            Text("My Applications (${myApps.size})", style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }
        if (myApps.isEmpty()) {
            item {
                LuxuryCard {
                    Text("No casting applications submitted yet.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            }
        } else {
            items(myApps, key = { it.id }) { app ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(app.projectName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        GoldTagChip(app.status)
                    }
                    Text(app.roleName, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    if (app.status != "WITHDRAWN") {
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = { onUpdateApplicationStatus(app.id, "WITHDRAWN") }) {
                            Text("Withdraw Application", color = ErrorCrimson)
                        }
                    }
                }
            }
        }

        // Recruiter Applicants Manager
        if (recApps.isNotEmpty()) {
            item {
                Text("Applicants Received (${recApps.size})", style = MaterialTheme.typography.titleLarge, color = PureWhite)
            }
            items(recApps, key = { "rec_${it.id}" }) { app ->
                LuxuryCard(borderColor = GoldBorder) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(app.applicantName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        GoldTagChip(app.status)
                    }
                    Text("${app.projectName} • ${app.roleName}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    if (app.auditionNote.isNotBlank()) {
                        Text(app.auditionNote, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldOutlinedButton(
                            text = "Shortlist",
                            onClick = { onUpdateApplicationStatus(app.id, "SHORTLISTED") },
                            modifier = Modifier.weight(1f),
                        )
                        GoldPrimaryButton(
                            text = "Invite",
                            onClick = { onUpdateApplicationStatus(app.id, "AUDITION_INVITED") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Safety, Legal, Account Management & Sign Out
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldOutlinedButton(
                    text = "Safety Center & Report Fraud",
                    onClick = onOpenSafetyCenter,
                    icon = Icons.Rounded.Shield,
                    modifier = Modifier.fillMaxWidth(),
                )
                GoldOutlinedButton(
                    text = "Privacy, Terms & Refund Policy",
                    onClick = { showLegalDialog = true },
                    icon = Icons.Rounded.Gavel,
                    modifier = Modifier.fillMaxWidth(),
                )
                GoldOutlinedButton(
                    text = "Request Account Deletion",
                    onClick = { showDeleteConfirm = true },
                    icon = Icons.Rounded.DeleteForever,
                    modifier = Modifier.fillMaxWidth(),
                )
                GoldOutlinedButton(
                    text = "Sign Out",
                    onClick = onSignOut,
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "sign_out_button",
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showEditArtist) {
        EditArtistDialog(
            initial = artist ?: ArtistProfile(
                userId = account?.userId.orEmpty(),
                castivoId = account?.castivoId.orEmpty(),
                displayName = displayName,
                city = account?.city.orEmpty().ifBlank { "Kolkata" },
                state = account?.state.orEmpty().ifBlank { "West Bengal" },
            ),
            onSave = {
                onSaveArtistProfile(it)
                showEditArtist = false
            },
            onDismiss = { showEditArtist = false },
        )
    }

    if (showEditRecruiter) {
        var company by remember { mutableStateOf(recruiter?.companyName.orEmpty()) }
        var category by remember { mutableStateOf(recruiter?.category ?: "Casting Director") }
        var city by remember { mutableStateOf(recruiter?.city ?: account?.city.orEmpty()) }
        var state by remember { mutableStateOf(recruiter?.state ?: account?.state.orEmpty()) }
        var website by remember { mutableStateOf(recruiter?.website.orEmpty()) }
        var about by remember { mutableStateOf(recruiter?.about.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditRecruiter = false },
            containerColor = DarkGrey,
            title = { Text("Recruiter / Company Profile", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company / Studio Name") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, colors = profileFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, colors = profileFieldColors(), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website / IMDb") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("About Production House") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                GoldPrimaryButton(text = "Save", onClick = {
                    onSaveRecruiterProfile(RecruiterProfile(companyName = company, category = category, city = city, state = state, website = website, about = about))
                    showEditRecruiter = false
                })
            },
            dismissButton = { TextButton(onClick = { showEditRecruiter = false }) { Text("Cancel", color = MutedSilver) } },
        )
    }

    if (showVerificationDialog) {
        var reqType by remember { mutableStateOf("ARTIST") }
        var org by remember { mutableStateOf("") }
        var docRef by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showVerificationDialog = false },
            containerColor = DarkGrey,
            title = { Text("Request Verified Badge", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Super Admin reviews all identity, agency & trainer requests. Never upload raw IDs publicly.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ARTIST", "CASTING_DIRECTOR", "TRAINER").forEach { t ->
                            FilterChip(
                                selected = reqType == t,
                                onClick = { reqType = t },
                                label = { Text(t.replace('_', ' '), style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ChampagneGold,
                                    containerColor = DeepBlack,
                                    labelColor = MutedSilver,
                                ),
                            )
                        }
                    }
                    OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organization / Portfolio Name") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = docRef, onValueChange = { docRef = it }, label = { Text("Credential / IMDb / Business Link") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes for Admin") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                GoldPrimaryButton(text = "Submit", onClick = {
                    onSubmitVerification(reqType, org, docRef, notes)
                    showVerificationDialog = false
                })
            },
            dismissButton = { TextButton(onClick = { showVerificationDialog = false }) { Text("Cancel", color = MutedSilver) } },
        )
    }

    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            containerColor = DarkGrey,
            title = { Text("Policies & Legal Disclosures", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Platform Role: Castivo connects talent & industry professionals. It does not guarantee employment, casting selection, or income.", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                    Text("• Privacy & DPDP: Private phone/email records stay isolated in user-owned Firestore documents. Request account deletion anytime.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text("• Acting Academy & Refund Policy: ₹50 INR for 30 days activates only after verified Razorpay backend confirmation. Course certificate confirms completion and is not an acting license.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text("• Safety: Never pay unverified registration fees for auditions. Report suspicious posts immediately in Safety Center.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            },
            confirmButton = { GoldPrimaryButton(text = "Close", onClick = { showLegalDialog = false }) },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkGrey,
            title = { Text("Request Account Deletion?", color = ErrorCrimson) },
            text = { Text("This marks your Castivo account as DELETION_REQUESTED for compliant data removal.", style = MaterialTheme.typography.bodySmall, color = MutedSilver) },
            confirmButton = {
                GoldPrimaryButton(text = "Confirm Request", onClick = {
                    onRequestDeletion()
                    showDeleteConfirm = false
                })
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = MutedSilver) } },
        )
    }
}

@Composable
private fun EditArtistDialog(
    initial: ArtistProfile,
    onSave: (ArtistProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    var displayName by remember { mutableStateOf(initial.displayName) }
    var headline by remember { mutableStateOf(initial.headline) }
    var category by remember { mutableStateOf(initial.category) }
    var city by remember { mutableStateOf(initial.city) }
    var state by remember { mutableStateOf(initial.state) }
    var langs by remember { mutableStateOf(initial.languages.joinToString(", ")) }
    var skills by remember { mutableStateOf(initial.skills.joinToString(", ")) }
    var bio by remember { mutableStateOf(initial.bio) }
    var introLink by remember { mutableStateOf(initial.introVideoLink) }
    var publicProfile by remember { mutableStateOf(initial.publicProfile) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGrey,
        title = { Text("Edit Artist Portfolio", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Stage / Full Name") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Headline (e.g., Theatre & Film Actor)") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, colors = profileFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, colors = profileFieldColors(), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = langs, onValueChange = { langs = it }, label = { Text("Languages (comma-separated)") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills (comma-separated)") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio & Previous Projects") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = introLink, onValueChange = { introLink = it }, label = { Text("Intro Video / Showreel Link") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Visible in Public Discovery", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                    Switch(checked = publicProfile, onCheckedChange = { publicProfile = it })
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(text = "Save Portfolio", onClick = {
                onSave(
                    initial.copy(
                        displayName = displayName,
                        headline = headline,
                        category = category,
                        city = city,
                        state = state,
                        languages = langs.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        skills = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        bio = bio,
                        introVideoLink = introLink,
                        publicProfile = publicProfile,
                    )
                )
            })
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSilver) } },
    )
}

@Composable
fun SafetyCenterScreen(
    reportsState: UiState<List<SafetyReport>>,
    onSubmitReport: (targetType: String, targetId: String, reason: String, details: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var targetType by remember { mutableStateOf("Casting Call") }
    var targetId by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("Suspicious Audition Fee") }
    var details by remember { mutableStateOf("") }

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
                Text("Safety Center", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            }
        }
        item {
            LuxuryCard(borderColor = GoldBorder) {
                Text("In-Person Audition Safety Guide", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Spacer(Modifier.height(6.dp))
                Text("• Never pay hidden registration fees or deposits to attend an audition.", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                Text("• Always inform a trusted family member or friend of the venue address.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Text("• Under-18 talent must always be accompanied by a parent or guardian.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Text("• Prefer verified recruiters with Castivo emerald badges.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        }
        item {
            LuxuryCard {
                Text("Report Fraud, Fake Casting or Abuse", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Casting Call", "Recruiter", "Talent Post").forEach { t ->
                        FilterChip(
                            selected = targetType == t,
                            onClick = { targetType = t },
                            label = { Text(t) },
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
                OutlinedTextField(value = targetId, onValueChange = { targetId = it }, label = { Text("Listing / Account Name or ID") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason *") }, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details") }, minLines = 2, colors = profileFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                GoldPrimaryButton(
                    text = "Submit Safety Report",
                    onClick = {
                        onSubmitReport(targetType, targetId, reason, details)
                        targetId = ""
                        details = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "safety_report_submit_button",
                )
            }
        }
        val list = (reportsState as? UiState.Success)?.data.orEmpty()
        if (list.isNotEmpty()) {
            item { Text("My Submitted Reports", style = MaterialTheme.typography.titleLarge, color = PureWhite) }
            items(list, key = { it.id }) { r ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.reason, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        GoldTagChip(r.status)
                    }
                    Text("${r.targetType} ${r.targetId}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            }
        }
    }
}

@Composable
fun SuperAdminScreen(
    usersState: UiState<List<UserAccount>>,
    verificationsState: UiState<List<VerificationRequest>>,
    reportsState: UiState<List<SafetyReport>>,
    onReviewVerification: (requestId: String, userId: String, approve: Boolean) -> Unit,
    onResolveReport: (reportId: String, status: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val verifs = (verificationsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()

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
                Text("Super Admin Console", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Users", users.size.toString(), Modifier.weight(1f))
                AdminMetricCard("Verify Q", verifs.count { it.status == "PENDING" }.toString(), Modifier.weight(1f))
                AdminMetricCard("Reports", reports.count { it.status == "OPEN" }.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Verification Queue", style = MaterialTheme.typography.titleLarge, color = PureWhite) }
        if (verifs.isEmpty()) {
            item { Text("No verification requests pending.", color = MutedSilver, style = MaterialTheme.typography.bodySmall) }
        } else {
            items(verifs, key = { it.id }) { v ->
                LuxuryCard(borderColor = GoldBorder) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(v.userName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        GoldTagChip(v.status)
                    }
                    Text("${v.requestedType} • ${v.organizationName}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    if (v.documentReference.isNotBlank()) {
                        Text("Ref: ${v.documentReference}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    if (v.status == "PENDING") {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldPrimaryButton(text = "Approve", onClick = { onReviewVerification(v.id, v.userId, true) }, modifier = Modifier.weight(1f))
                            GoldOutlinedButton(text = "Reject", onClick = { onReviewVerification(v.id, v.userId, false) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { Text("Moderation Reports", style = MaterialTheme.typography.titleLarge, color = PureWhite) }
        if (reports.isEmpty()) {
            item { Text("No safety reports submitted.", color = MutedSilver, style = MaterialTheme.typography.bodySmall) }
        } else {
            items(reports, key = { it.id }) { r ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.reason, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        GoldTagChip(r.status)
                    }
                    Text("${r.targetType}: ${r.targetId} — ${r.details}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    if (r.status == "OPEN") {
                        Spacer(Modifier.height(8.dp))
                        GoldOutlinedButton(text = "Mark Resolved", onClick = { onResolveReport(r.id, "RESOLVED") })
                    }
                }
            }
        }
        item { Text("Registered Users", style = MaterialTheme.typography.titleLarge, color = PureWhite) }
        items(users.take(25), key = { it.id.ifBlank { it.userId } }) { u ->
            LuxuryCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(u.fullName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    GoldTagChip(u.role)
                }
                Text("${u.castivoId} • ${u.city}, ${u.state} • ${u.preferredLanguage}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        }
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    LuxuryCard(modifier = modifier, borderColor = GoldBorder, contentPadding = 12.dp) {
        Text(value, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
    }
}
