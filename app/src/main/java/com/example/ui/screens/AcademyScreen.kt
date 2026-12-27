package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.UiState
import com.example.data.AcademyEnrollment
import com.example.data.CastivoCatalog
import com.example.ui.components.CastivoBannerImage
import com.example.ui.components.CastivoLogoMark
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.InfoAmber
import com.example.ui.theme.InfoAmberBg
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.VerifiedEmerald

@Composable
fun AcademyScreen(
    studentName: String,
    enrollmentState: UiState<AcademyEnrollment?>,
    onRequestEnrollment: (orderRef: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enrollment = (enrollmentState as? UiState.Success)?.data
    var paymentRef by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Text("Castivo Acting Academy", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                CastivoBannerImage(
                    resId = R.drawable.img_academy_banner_1798361269163,
                    contentDescription = "Acting Academy Studio",
                    aspectRatio = 16f / 9f,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.5f to DeepBlack.copy(alpha = 0.72f),
                                1.0f to DeepBlack.copy(alpha = 0.96f),
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GoldTagChip("ONLY ₹50 FOR 30 DAYS")
                    Text("Beginner Acting Course", style = MaterialTheme.typography.displayMedium, color = PureWhite)
                    Text(
                        "3 live classes/week • 12 classes/month • 45–60 min • Practical assignments • Verified trainer feedback",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold,
                    )
                }
            }
        }

        // Payment / Enrollment Gate Card (transparent: never fakes Razorpay verification!)
        item {
            LuxuryCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = GoldBorder,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("₹50 INR • One-Time", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                        Text("30-day access upon verified payment", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Surface(
                        color = if (enrollment?.status == "ACTIVE") VerifiedEmerald.copy(alpha = 0.16f) else InfoAmberBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = when (enrollment?.status) {
                                "ACTIVE" -> "ACTIVE"
                                "PENDING_PAYMENT" -> "PENDING VERIFICATION"
                                else -> "NOT ENROLLED"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (enrollment?.status == "ACTIVE") VerifiedEmerald else InfoAmber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Razorpay Checkout requires server-side Cloud Functions order verification so access unlocks strictly after confirmed INR payment. No secret payment keys are stored inside the app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                )
                Spacer(Modifier.height(12.dp))
                if (enrollment?.status != "ACTIVE") {
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = { Text("UPI / Razorpay Reference (Optional)") },
                        placeholder = { Text("e.g., pay_XXXX when webhook enabled") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = BorderHairline,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedLabelColor = ChampagneGold,
                            unfocusedLabelColor = MutedSilver,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldPrimaryButton(
                        text = if (enrollment?.status == "PENDING_PAYMENT") "Update Enrollment Request (₹50)" else "Request ₹50 Enrollment",
                        onClick = { onRequestEnrollment(paymentRef.ifBlank { "REQUESTED_IN_APP" }) },
                        icon = Icons.Rounded.Lock,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "academy_enroll_button",
                    )
                } else {
                    Text(
                        "Attendance: ${enrollment.attendanceCount} / 12 Live Classes • Completed Lessons: ${enrollment.completedLessons.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedEmerald,
                    )
                }
            }
        }

        // Live Class SDK Integration Notice
        item {
            LuxuryCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                backgroundColor = Color(0xFF14120D),
                borderColor = BorderHairline,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                    Column {
                        Text("Live Class Streaming Integration", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(
                            "Live classes are NOT simulated with static videos. Connect Agora, 100ms, or Zoom SDK credentials via backend tokens to enable interactive live classrooms and replays.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                        )
                    }
                }
            }
        }

        // 4-Week Curriculum
        items(CastivoCatalog.academySyllabus, key = { it.weekNumber }) { week ->
            LuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                GoldTagChip("WEEK ${week.weekNumber}")
                Spacer(Modifier.height(6.dp))
                Text(week.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                Spacer(Modifier.height(8.dp))
                week.topics.forEach { topic ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(15.dp))
                        Text(topic, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Scheduled Live Classes (IST)", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Spacer(Modifier.height(4.dp))
                week.liveClasses.forEach { slot ->
                    Text("• $slot", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Text("Assignment: ${week.assignment}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }
        }

        // Certificate Preview Card
        item {
            LuxuryCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = GoldBorder,
                backgroundColor = Color(0xFF110F0A),
                contentPadding = 20.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CastivoLogoMark(size = 28.dp)
                    Icon(Icons.Rounded.QrCode2, contentDescription = "Verification QR placeholder", tint = ChampagneGold, modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "CERTIFICATE OF COMPLETION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = LuxuryGold,
                )
                Text(
                    studentName.ifBlank { "Student Name" },
                    style = MaterialTheme.typography.displayMedium.copy(fontFamily = CormorantGaramondFontFamily),
                    color = PureWhite,
                )
                Text(
                    "Castivo Beginner Acting Course • 30 Days",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                    Text(
                        "ID issued after Cloud Function verifies attendance & final assessment.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "This certificate confirms course completion and is not a professional or government acting license.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SubtleGrey,
                )
            }
        }
    }
}
