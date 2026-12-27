package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.stringsFor
import com.example.data.CastivoCatalog
import com.example.ui.components.CastivoLogoMark
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    selectedLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSubmit: (
        fullName: String,
        phone: String,
        role: String,
        lang: AppLanguage,
        state: String,
        district: String,
        city: String,
        minorAccount: Boolean,
        guardianConsent: Boolean,
        termsAccepted: Boolean,
    ) -> Unit,
) {
    val strings = stringsFor(selectedLanguage)
    var selectedRole by remember { mutableStateOf("TALENT") }
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("West Bengal") }
    var stateExpanded by remember { mutableStateOf(false) }
    var district by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var isMinor by remember { mutableStateOf(false) }
    var guardianConsent by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = LuxuryGold,
        unfocusedBorderColor = BorderHairline,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = MutedSilver,
        cursorColor = LuxuryGold,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .widthIn(max = 580.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CastivoLogoMark(size = 38.dp)
        Text(
            text = strings.chooseRole,
            style = MaterialTheme.typography.displayMedium,
            color = PureWhite,
        )
        Text(
            text = "Complete your All-India Castivo identity to unlock auditions, portfolios, and safe casting discovery.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSilver,
        )

        // Language chips
        Text(strings.chooseLanguage, style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == selectedLanguage
                FilterChip(
                    selected = selected,
                    onClick = { onLanguageChange(lang) },
                    label = { Text(lang.nativeLabel) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LuxuryGold.copy(alpha = 0.22f),
                        selectedLabelColor = ChampagneGold,
                        containerColor = DarkGrey,
                        labelColor = MutedSilver,
                    ),
                )
            }
        }

        // Role selection cards
        RoleCard(
            title = strings.talentRole,
            description = strings.talentRoleDesc,
            icon = Icons.Rounded.Person,
            selected = selectedRole == "TALENT",
            onClick = { selectedRole = "TALENT" },
            testTag = "role_talent_card",
        )
        RoleCard(
            title = strings.recruiterRole,
            description = strings.recruiterRoleDesc,
            icon = Icons.Rounded.Movie,
            selected = selectedRole == "RECRUITER",
            onClick = { selectedRole = "RECRUITER" },
            testTag = "role_recruiter_card",
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name *") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 13) phone = it },
            label = { Text("Indian Mobile Number (+91)") },
            placeholder = { Text("98XXXXXXXX") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth().testTag("onboarding_phone_input"),
        )

        ExposedDropdownMenuBox(
            expanded = stateExpanded,
            onExpandedChange = { stateExpanded = !stateExpanded },
        ) {
            OutlinedTextField(
                value = selectedState,
                onValueChange = {},
                readOnly = true,
                label = { Text("State *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = stateExpanded,
                onDismissRequest = { stateExpanded = false },
                containerColor = DarkGrey,
            ) {
                CastivoCatalog.indianStates.forEach { stateName ->
                    DropdownMenuItem(
                        text = { Text(stateName, color = PureWhite) },
                        onClick = {
                            selectedState = stateName
                            stateExpanded = false
                        },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = district,
                onValueChange = { district = it },
                label = { Text("District") },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City *") },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier.weight(1f),
            )
        }

        // Under-18 Safeguarding control
        Surface(
            color = DarkGrey,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Under-18 Artist Account", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(
                            "Enables strict minor safeguarding & restricts open direct messaging.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                        )
                    }
                    Switch(checked = isMinor, onCheckedChange = { isMinor = it })
                }
                if (isMinor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Checkbox(
                            checked = guardianConsent,
                            onCheckedChange = { guardianConsent = it },
                            colors = CheckboxDefaults.colors(checkedColor = LuxuryGold, checkmarkColor = DeepBlack),
                        )
                        Text(
                            "Parent / legal guardian consent is confirmed for this account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold,
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
                colors = CheckboxDefaults.colors(checkedColor = LuxuryGold, checkmarkColor = DeepBlack),
                modifier = Modifier.testTag("onboarding_terms_checkbox"),
            )
            Text(
                "I accept Castivo Terms, Privacy Policy & Casting Safety Guidelines. Castivo does not guarantee jobs.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
            )
        }

        if (validationError != null) {
            Text(validationError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
        }

        GoldPrimaryButton(
            text = strings.continueText,
            onClick = {
                val cleanedDigits = phone.filter { it.isDigit() }
                when {
                    fullName.trim().length < 2 -> validationError = "Please enter your full name."
                    cleanedDigits.isNotEmpty() && cleanedDigits.length !in 10..12 ->
                        validationError = "Please enter a valid 10-digit Indian mobile number."
                    city.trim().isEmpty() -> validationError = "Please enter your city."
                    isMinor && !guardianConsent -> validationError = "Guardian consent is required for under-18 accounts."
                    !termsAccepted -> validationError = "Please accept the Terms & Safety Guidelines to continue."
                    else -> {
                        validationError = null
                        onSubmit(
                            fullName, phone, selectedRole, selectedLanguage,
                            selectedState, district, city, isMinor, guardianConsent, true
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "onboarding_submit_button",
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = if (selected) LuxuryGold.copy(alpha = 0.14f) else DarkGrey,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) LuxuryGold else BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) LuxuryGold else MutedSilver,
                modifier = Modifier.size(30.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) ChampagneGold else PureWhite,
                )
                Text(description, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        }
    }
}
