package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CastingCall
import com.example.data.CastivoCatalog
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(
    defaultRole: String,
    defaultCompany: String,
    onPublishCasting: (CastingCall) -> Unit,
    onPublishPost: (postType: String, title: String, caption: String, mediaLabel: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by remember(defaultRole) { mutableIntStateOf(if (defaultRole == "RECRUITER") 0 else 1) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = LuxuryGold,
        unfocusedBorderColor = BorderHairline,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = MutedSilver,
        cursorColor = LuxuryGold,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
    ) {
        Text(
            text = "Create on Castivo",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        TabRow(
            selectedTabIndex = tab,
            containerColor = DeepBlack,
            contentColor = ChampagneGold,
            indicator = { pos ->
                SecondaryIndicator(Modifier.tabIndicatorOffset(pos[tab]), color = LuxuryGold)
            },
        ) {
            listOf("Casting Call", "Talent Post").forEachIndexed { i, title ->
                Tab(
                    selected = tab == i,
                    onClick = { tab = i },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (tab == i) ChampagneGold else MutedSilver,
                        )
                    },
                )
            }
        }

        if (tab == 0) {
            var projectName by remember { mutableStateOf("") }
            var company by remember { mutableStateOf(defaultCompany) }
            var roleName by remember { mutableStateOf("") }
            var description by remember { mutableStateOf("") }
            var category by remember { mutableStateOf(CastivoCatalog.castingCategories.first()) }
            var catExpanded by remember { mutableStateOf(false) }
            var ageRange by remember { mutableStateOf("20–30") }
            var languagesText by remember { mutableStateOf("Hindi, English") }
            var city by remember { mutableStateOf("Mumbai") }
            var state by remember { mutableStateOf("Maharashtra") }
            var compText by remember { mutableStateOf("₹15,000 / day") }
            var paidType by remember { mutableStateOf("PAID") }
            var auditionType by remember { mutableStateOf("SELF_TAPE") }
            var deadline by remember { mutableStateOf("") }
            var scriptSnippet by remember { mutableStateOf("") }
            var fresherFriendly by remember { mutableStateOf(true) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LuxuryCard {
                    Text("Publish Live Casting Call", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    Text(
                        "Do not charge hidden registration or audition fees. All posts must comply with Castivo safety rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver,
                    )
                }
                OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project Name *") }, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("create_project_name"))
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Production Company *") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = roleName, onValueChange = { roleName = it }, label = { Text("Role Name *") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }, containerColor = DarkGrey) {
                        CastivoCatalog.castingCategories.forEach { c ->
                            DropdownMenuItem(text = { Text(c, color = PureWhite) }, onClick = { category = c; catExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Role Description *") }, minLines = 3, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State *") }, colors = fieldColors, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ageRange, onValueChange = { ageRange = it }, label = { Text("Age Range") }, colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = languagesText, onValueChange = { languagesText = it }, label = { Text("Languages") }, colors = fieldColors, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PAID", "UNPAID", "REVENUE_SHARE").forEach { t ->
                        FilterChip(
                            selected = paidType == t,
                            onClick = { paidType = t },
                            label = { Text(t.replace('_', ' ')) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DarkGrey,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
                OutlinedTextField(value = compText, onValueChange = { compText = it }, label = { Text("Compensation Range (₹ INR)") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SELF_TAPE", "ONLINE_LIVE", "IN_PERSON").forEach { t ->
                        FilterChip(
                            selected = auditionType == t,
                            onClick = { auditionType = t },
                            label = { Text(t.replace('_', ' ')) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DarkGrey,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
                OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Application Deadline") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = scriptSnippet, onValueChange = { scriptSnippet = it }, label = { Text("Audition Script Snippet (Optional)") }, minLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Fresher Friendly", color = PureWhite, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = fresherFriendly, onCheckedChange = { fresherFriendly = it })
                }
                GoldPrimaryButton(
                    text = "Publish Casting Call",
                    onClick = {
                        val langs = languagesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        onPublishCasting(
                            CastingCall(
                                projectName = projectName,
                                productionCompany = company,
                                roleName = roleName,
                                roleDescription = description,
                                category = category,
                                ageRange = ageRange,
                                languages = langs,
                                locationCity = city,
                                locationState = state,
                                compensationText = compText,
                                paidType = paidType,
                                auditionType = auditionType,
                                deadlineText = deadline,
                                scriptSnippet = scriptSnippet,
                                fresherFriendly = fresherFriendly,
                            )
                        )
                        projectName = ""
                        roleName = ""
                        description = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "publish_casting_button",
                )
                Spacer(Modifier.height(16.dp))
            }
        } else {
            var postType by remember { mutableStateOf("REEL") }
            var title by remember { mutableStateOf("") }
            var caption by remember { mutableStateOf("") }
            var mediaLabel by remember { mutableStateOf("") }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("REEL", "MONOLOGUE", "PHOTOSHOOT", "DANCE", "BTS").forEach { t ->
                        FilterChip(
                            selected = postType == t,
                            onClick = { postType = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                                selectedLabelColor = ChampagneGold,
                                containerColor = DarkGrey,
                                labelColor = MutedSilver,
                            ),
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Post Title *") }, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("create_post_title"))
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Story / Dialogue Context") }, minLines = 3, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mediaLabel, onValueChange = { mediaLabel = it }, label = { Text("Reel / Portfolio Link or Reference") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                GoldPrimaryButton(
                    text = "Publish to Talent Feed",
                    onClick = {
                        onPublishPost(postType, title, caption, mediaLabel)
                        title = ""
                        caption = ""
                        mediaLabel = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "publish_post_button",
                )
            }
        }
    }
}
