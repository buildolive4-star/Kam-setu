package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.JobListing
import com.example.ui.components.CompanyAvatarBadge
import com.example.ui.components.InfoPill
import com.example.ui.components.KaamSetuTopBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenContainer
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface

// SCREEN 09 – JOB DETAILS
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobDetailsScreen(
    job: JobListing,
    isSaved: Boolean,
    isApplied: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onApplyNow: () -> Unit,
    onOpenDirectHr: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = "Job Details",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("detail_save_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save Job",
                            tint = if (isSaved) BrandBlue else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 10.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenDirectHr,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_call_hr_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, BrandGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call HR", style = MaterialTheme.typography.labelLarge)
                    }

                    if (isApplied) {
                        Button(
                            onClick = { onShowMessage("Already applied! Track status in My Applications.") },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Applied", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = onApplyNow,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("detail_apply_now_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Apply Now", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Summary Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CompanyAvatarBadge(
                            initials = job.companyInitials,
                            colorHex = job.companyLogoColorHex,
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = job.companyName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (job.isVerified) VerifiedBadge("Verified Employer")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = BrandGreenContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = job.salaryDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BrandGreen
                            )
                            Text(
                                text = job.postedDateDisplay,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    DetailSpecRow(Icons.Filled.LocationOn, "Location", "${job.locality}, ${job.city} (${job.distanceKm} km away)")
                    DetailSpecRow(Icons.Filled.WorkOutline, "Experience", job.experienceRequired)
                    DetailSpecRow(Icons.Filled.School, "Education", job.educationRequired)
                    DetailSpecRow(Icons.Filled.AccessTime, "Job Type & Shift", "${job.jobType} • ${job.shiftTiming}")
                    DetailSpecRow(Icons.Filled.People, "Openings", "${job.openingsCount} Vacancies Available")
                }
            }

            // Job Description
            DetailSectionCard(title = "Job Description") {
                Text(
                    text = job.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Responsibilities
            DetailSectionCard(title = "Key Responsibilities") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    job.responsibilities.forEach { item ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = BrandBlue, fontWeight = FontWeight.Bold)
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Skills & Benefits
            DetailSectionCard(title = "Required Skills") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    job.requiredSkills.forEach { skill ->
                        InfoPill(text = skill, containerColor = BrandBlueContainer, contentColor = BrandBlue)
                    }
                }
            }

            DetailSectionCard(title = "Perks & Benefits") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    job.benefits.forEach { benefit ->
                        InfoPill(text = "✓ $benefit", containerColor = BrandGreenContainer, contentColor = BrandGreen)
                    }
                }
            }

            // Company & Interview Address
            DetailSectionCard(title = "Company & Interview Address") {
                Text(
                    text = job.companyInfo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = OutlineSubtle)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Interview / Hub Address", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(job.interviewAddress, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = {
                        copyText(context, "Interview Address", job.interviewAddress)
                        onShowMessage("Interview address copied")
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy address", tint = BrandBlue)
                    }
                }
            }

            // HR Contact Summary Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDirectHr() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("HR Contact Person", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(job.hrName, style = MaterialTheme.typography.titleMedium)
                        Text("${job.hrRole} • ${job.hrAvailability}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        color = BrandGreenContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Call, contentDescription = "Contact HR", tint = BrandGreen)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DetailSpecRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandBlue,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

// SCREEN 13 – DIRECT HR CONTACT
@Composable
fun DirectHrContactScreen(
    job: JobListing,
    onBack: () -> Unit,
    onApplyInstead: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = SoftSurface,
        topBar = { KaamSetuTopBar(title = "Direct HR Contact", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = BrandBlueContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = job.hrName.take(2).uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(job.hrName, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${job.hrRole} at ${job.companyName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    VerifiedBadge("Verified Recruiter")

                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = SoftSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Contact Availability", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                            Text(job.hrAvailability, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                            Text("Job Reference", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                            Text("${job.title} (${job.id.uppercase()})", style = MaterialTheme.typography.bodyMedium)
                            Text(job.salaryDisplay, style = MaterialTheme.typography.labelLarge, color = BrandGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${job.hrPhone.replace(" ", "")}"))
                            runCatching { context.startActivity(dialIntent) }
                                .onFailure { onShowMessage("HR Phone: ${job.hrPhone}") }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hr_call_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call HR (${job.hrPhone})")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val cleanPhone = job.hrPhone.replace(Regex("[^0-9]"), "")
                            val text = Uri.encode("Hello ${job.hrName}, I saw the ${job.title} opening at ${job.companyName} on KaamSetu and would like to apply.")
                            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone?text=$text"))
                            runCatching { context.startActivity(waIntent) }
                                .onFailure { onShowMessage("WhatsApp message prepared for ${job.hrName}") }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hr_whatsapp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Contact on WhatsApp")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            copyText(context, "HR Phone", job.hrPhone)
                            onShowMessage("HR phone number copied")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Phone Number")
                    }
                }
            }

            // Safety Tip Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Candidate Safety Reminder",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandAmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Verified employers on KaamSetu never ask for registration fees, uniform deposits, or OTPs before hiring.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78350F)
                    )
                }
            }

            OutlinedButton(
                onClick = onApplyInstead,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Submit Formal Application Too")
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
