package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.JobSeedData
import com.example.model.AppNotification
import com.example.model.AppSettingsState
import com.example.model.JobAlert
import com.example.model.NotificationType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoPill
import com.example.ui.components.KaamSetuTopBar
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenContainer
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedContainer
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.viewmodel.KaamSetuUiState

// SCREEN 15 – PROFILE DASHBOARD
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDashboardScreen(
    uiState: KaamSetuUiState,
    onEditProfile: () -> Unit,
    onUpdateResume: () -> Unit,
    onManageAlerts: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSettings: () -> Unit,
    onPhotoSelected: (String) -> Unit
) {
    val profile = uiState.profile
    val completion = profile.completionPercentage()
    val displayName = profile.fullName.ifBlank { "Aarav Sharma" }
    val displayPhone = profile.mobileNumber.ifBlank { "9876543210" }
    val displayEmail = profile.email.ifBlank { "aarav.sharma@example.in" }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoSelected(uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, OutlineSubtle)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Surface(
                            color = BrandBlueContainer,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = displayName.take(2).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = BrandBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            color = BrandBlue,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(26.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.CameraAlt,
                                    contentDescription = "Change Photo",
                                    tint = PureWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                        Text("+91 $displayPhone", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(displayEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Profile Completion", style = MaterialTheme.typography.labelLarge)
                    Text("$completion%", style = MaterialTheme.typography.labelLarge, color = BrandGreen, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { completion / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = BrandGreen,
                    trackColor = BrandGreenContainer
                )

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onEditProfile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_edit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onUpdateResume,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_resume_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resume", maxLines = 1)
                    }
                }
            }
        }

        // Career Details Summary
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, OutlineSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Career Snapshot", style = MaterialTheme.typography.titleMedium)
                ProfileDetailLine("Education", profile.highestQualification)
                ProfileDetailLine("Experience", profile.workExperience)
                ProfileDetailLine("Preferred Location", "${profile.locality}, ${profile.preferredJobLocation}")
                ProfileDetailLine("Preferred Category", profile.preferredJobCategory)
                ProfileDetailLine("Expected Salary", "₹${profile.expectedSalary}/month")

                Text("Skills", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    profile.skills.forEach { skill ->
                        InfoPill(text = skill, containerColor = BrandBlueContainer, contentColor = BrandBlue)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onManageAlerts,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Manage Preferences & Job Alerts")
                }
            }
        }

        // Quick Action Menu
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, OutlineSubtle)
        ) {
            Column {
                ProfileMenuRow(
                    icon = Icons.Filled.NotificationsActive,
                    title = "Job Alerts",
                    subtitle = "${uiState.alerts.count { it.isActive }} active alerts",
                    onClick = onManageAlerts
                )
                HorizontalDivider(color = OutlineSubtle)
                ProfileMenuRow(
                    icon = Icons.Filled.Notifications,
                    title = "Notifications",
                    subtitle = "${uiState.unreadNotificationCount} unread updates",
                    onClick = onOpenNotifications
                )
                HorizontalDivider(color = OutlineSubtle)
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    title = "Help & Support",
                    subtitle = "FAQs, Report Fake Job, Safety Guidelines",
                    onClick = onOpenHelp
                )
                HorizontalDivider(color = OutlineSubtle)
                ProfileMenuRow(
                    icon = Icons.Filled.Settings,
                    title = "Settings",
                    subtitle = "Language (${uiState.settings.language.displayName}), Privacy & Account",
                    onClick = onOpenSettings
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ProfileDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = BrandBlueContainer, shape = CircleShape, modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// SCREEN 16 – JOB ALERTS
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobAlertsScreen(
    alerts: List<JobAlert>,
    settings: AppSettingsState,
    onBack: () -> Unit,
    onCreateAlert: (JobAlert) -> Unit,
    onToggleAlert: (String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onUpdateNotifPrefs: (push: Boolean, whatsapp: Boolean, daily: Boolean) -> Unit
) {
    var jobTitle by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Bengaluru") }
    var salary by remember { mutableStateOf("18000") }
    var category by remember { mutableStateOf("Delivery Jobs") }
    var experience by remember { mutableStateOf("Fresher") }
    var frequency by remember { mutableStateOf("Instant") }
    var catExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SoftSurface,
        topBar = { KaamSetuTopBar(title = "Job Alerts", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Create New Job Alert", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = jobTitle,
                            onValueChange = { jobTitle = it },
                            label = { Text("Job Title / Keyword *") },
                            placeholder = { Text("e.g. Back Office, Delivery Partner") },
                            modifier = Modifier.fillMaxWidth().testTag("alert_title_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = location,
                                onValueChange = { location = it },
                                label = { Text("Location") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = salary,
                                onValueChange = { salary = it.filter { c -> c.isDigit() } },
                                label = { Text("Min Salary (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        ExposedDropdownMenuBox(
                            expanded = catExpanded,
                            onExpandedChange = { catExpanded = !catExpanded }
                        ) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = catExpanded,
                                onDismissRequest = { catExpanded = false }
                            ) {
                                JobSeedData.allCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            category = cat
                                            catExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Text("Experience & Alert Frequency", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fresher", "0-1 Year", "1-3 Years").forEach { exp ->
                                FilterChip(selected = experience == exp, onClick = { experience = exp }, label = { Text(exp) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Instant", "Daily", "Weekly").forEach { freq ->
                                FilterChip(selected = frequency == freq, onClick = { frequency = freq }, label = { Text(freq) })
                            }
                        }

                        Button(
                            onClick = {
                                val title = jobTitle.trim().ifBlank { "$category in $location" }
                                onCreateAlert(
                                    JobAlert(
                                        id = "alert_${System.currentTimeMillis()}",
                                        jobTitle = title,
                                        location = location.ifBlank { "Bengaluru" },
                                        minSalary = salary.toIntOrNull() ?: 15000,
                                        category = category,
                                        experience = experience,
                                        frequency = frequency,
                                        pushEnabled = settings.pushNotifications,
                                        whatsappEnabled = settings.whatsappAlerts,
                                        dailyUpdates = settings.dailyDigest
                                    )
                                )
                                jobTitle = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_alert_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Job Alert")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Alert Channels", style = MaterialTheme.typography.titleMedium)
                        SettingSwitchRow("Push Notifications", "Instant mobile alerts for matching vacancies", settings.pushNotifications) {
                            onUpdateNotifPrefs(it, settings.whatsappAlerts, settings.dailyDigest)
                        }
                        SettingSwitchRow("WhatsApp Alerts", "Receive direct HR openings on WhatsApp", settings.whatsappAlerts) {
                            onUpdateNotifPrefs(settings.pushNotifications, it, settings.dailyDigest)
                        }
                        SettingSwitchRow("Daily Updates", "Evening summary of new jobs near you", settings.dailyDigest) {
                            onUpdateNotifPrefs(settings.pushNotifications, settings.whatsappAlerts, it)
                        }
                    }
                }
            }

            item {
                Text("Saved Alerts (${alerts.size})", style = MaterialTheme.typography.titleMedium)
            }

            items(alerts, key = { it.id }) { alert ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alert.jobTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${alert.location} • ₹${alert.minSalary}+ • ${alert.frequency}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = alert.isActive, onCheckedChange = { onToggleAlert(alert.id) })
                        IconButton(onClick = { onDeleteAlert(alert.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Alert", tint = BrandRed)
                        }
                    }
                }
            }
        }
    }
}

// SCREEN 17 – NOTIFICATIONS
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    if (notifications.any { !it.isRead }) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Mark all read")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (notifications.isEmpty()) {
            EmptyStateView(
                title = "You're all caught up",
                subtitle = "Interview invitations, recruiter messages, and matching job alerts will appear here.",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    val badgeColor = when (item.type) {
                        NotificationType.INTERVIEW -> BrandAmber to BrandAmberContainer
                        NotificationType.APPLICATION_UPDATE -> BrandGreen to BrandGreenContainer
                        NotificationType.JOB_ALERT -> BrandBlue to BrandBlueContainer
                        NotificationType.RECRUITER_MESSAGE -> Color(0xFF7C3AED) to Color(0xFFF3E8FF)
                        NotificationType.PROFILE_TIP -> Color(0xFF0284C7) to Color(0xFFE0F2FE)
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isRead) PureWhite else Color(0xFFF0F7FF)
                        ),
                        border = BorderStroke(1.dp, if (item.isRead) OutlineSubtle else BrandBlue.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotificationClick(item) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoPill(
                                    text = item.type.label,
                                    containerColor = badgeColor.second,
                                    contentColor = badgeColor.first
                                )
                                Text(item.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// SCREEN 18 – HELP & SUPPORT
@Composable
fun HelpAndSupportScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val faqs = remember {
        listOf(
            "Is KaamSetu completely free for job seekers?" to "Yes! Searching for jobs, calling HR, creating PDF resumes, and applying are 100% free. Never pay any registration fee.",
            "How do I contact HR directly?" to "Open any Job Details screen and tap 'Call HR' to view the verified recruiter phone number, availability, and WhatsApp option.",
            "How can I verify if a job is genuine?" to "Look for the green 'Verified' badge on job cards. Report any recruiter asking for money via 'Report Fake Job' below.",
            "Are demo applications sent to real companies?" to "In this prototype build, applications are stored locally on your device so you can test applying and status tracking safely."
        )
    }
    var expandedIndex by remember { mutableIntStateOf(0) }
    var activeModal by remember { mutableStateOf<String?>(null) }
    var reportInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = SoftSurface,
        topBar = { KaamSetuTopBar(title = "Help & Support", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Quick Support Actions", style = MaterialTheme.typography.titleMedium)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column {
                    ProfileMenuRow(Icons.Filled.ReportProblem, "Report Fake Job", "Flag suspicious listings asking for money") {
                        activeModal = "Report Fake Job"
                    }
                    HorizontalDivider(color = OutlineSubtle)
                    ProfileMenuRow(Icons.Filled.Security, "Report Recruiter", "Report unprofessional or fraudulent HR behavior") {
                        activeModal = "Report Recruiter"
                    }
                    HorizontalDivider(color = OutlineSubtle)
                    ProfileMenuRow(Icons.Filled.SupportAgent, "Contact Support", "Email support@kaamsetu.in • Helpline 1800-103-0000") {
                        activeModal = "Contact Support"
                    }
                    HorizontalDivider(color = OutlineSubtle)
                    ProfileMenuRow(Icons.Filled.WorkOutline, "Safety Guidelines", "Essential tips before attending interviews") {
                        activeModal = "Safety Guidelines"
                    }
                    HorizontalDivider(color = OutlineSubtle)
                    ProfileMenuRow(Icons.Filled.Policy, "Privacy Policy & Terms", "How KaamSetu protects your personal data") {
                        activeModal = "Privacy Policy & Terms"
                    }
                }
            }

            Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium)
            faqs.forEachIndexed { index, (question, answer) ->
                val isOpen = expandedIndex == index
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedIndex = if (isOpen) -1 else index }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(question, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        if (isOpen) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (activeModal != null) {
        val isForm = activeModal == "Report Fake Job" || activeModal == "Report Recruiter" || activeModal == "Contact Support"
        AlertDialog(
            onDismissRequest = { activeModal = null; reportInput = "" },
            title = { Text(activeModal!!) },
            text = {
                if (isForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Provide details below and our Trust & Safety team will review promptly.")
                        OutlinedTextField(
                            value = reportInput,
                            onValueChange = { reportInput = it },
                            label = { Text("Describe the issue / company name") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (activeModal == "Safety Guidelines") {
                    Text("1. Never pay money for interviews, uniforms, or training.\n2. Meet HR at verified office addresses during daytime.\n3. Never share bank OTPs or Aadhaar OTPs with anyone.")
                } else {
                    Text("KaamSetu Privacy Policy & Terms: Your profile, resume, and applications are stored locally on your device in this prototype. Verified employers only see your contact details when enabled in Settings.")
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (isForm) {
                        onShowMessage("$activeModal ticket recorded. Thank you for keeping KaamSetu safe.")
                    }
                    activeModal = null
                    reportInput = ""
                }) {
                    Text(if (isForm) "Submit" else "Got It")
                }
            },
            dismissButton = {
                if (isForm) {
                    TextButton(onClick = { activeModal = null; reportInput = "" }) { Text("Cancel") }
                }
            }
        )
    }
}

// SCREEN 19 – SETTINGS
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    currentMobile: String,
    onBack: () -> Unit,
    onOpenLanguage: () -> Unit,
    onUpdateNotifPrefs: (push: Boolean, whatsapp: Boolean, email: Boolean) -> Unit,
    onUpdatePrivacyPrefs: (showToVerified: Boolean, hideNumberUntilApplied: Boolean) -> Unit,
    onChangeMobileNumber: (String) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showChangeMobileDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var newMobileInput by remember { mutableStateOf(currentMobile) }

    Scaffold(
        containerColor = SoftSurface,
        topBar = { KaamSetuTopBar(title = "Settings", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                ProfileMenuRow(
                    icon = Icons.Filled.Translate,
                    title = "App Language",
                    subtitle = "${settings.language.nativeName} (${settings.language.displayName})",
                    onClick = onOpenLanguage
                )
            }

            // Notification Settings
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Notification Settings", style = MaterialTheme.typography.titleMedium)
                    SettingSwitchRow("Push Notifications", "Interview updates & instant job alerts", settings.pushNotifications) {
                        onUpdateNotifPrefs(it, settings.whatsappAlerts, settings.emailAlerts)
                    }
                    SettingSwitchRow("WhatsApp Job Alerts", "Get verified local openings on WhatsApp", settings.whatsappAlerts) {
                        onUpdateNotifPrefs(settings.pushNotifications, it, settings.emailAlerts)
                    }
                    SettingSwitchRow("Email Digest", "Weekly summary of top matching companies", settings.emailAlerts) {
                        onUpdateNotifPrefs(settings.pushNotifications, settings.whatsappAlerts, it)
                    }
                }
            }

            // Privacy Settings
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Privacy Settings", style = MaterialTheme.typography.titleMedium)
                    SettingSwitchRow(
                        "Visible to Verified HR",
                        "Allow verified companies to discover your profile",
                        settings.showProfileToVerifiedHr
                    ) {
                        onUpdatePrivacyPrefs(it, settings.hideNumberUntilApplied)
                    }
                    SettingSwitchRow(
                        "Hide Mobile Until Applied",
                        "Keep your phone number private before applying",
                        settings.hideNumberUntilApplied
                    ) {
                        onUpdatePrivacyPrefs(settings.showProfileToVerifiedHr, it)
                    }
                }
            }

            // Account Management
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Filled.PhoneAndroid,
                        title = "Change Mobile Number",
                        subtitle = "+91 ${currentMobile.ifBlank { "9876543210" }}",
                        onClick = { showChangeMobileDialog = true }
                    )
                    HorizontalDivider(color = OutlineSubtle)
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Logout",
                        subtitle = "Sign out from this device",
                        onClick = { showLogoutDialog = true }
                    )
                }
            }

            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BrandRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRed)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Account")
            }
        }
    }

    if (showChangeMobileDialog) {
        AlertDialog(
            onDismissRequest = { showChangeMobileDialog = false },
            title = { Text("Change Mobile Number") },
            text = {
                OutlinedTextField(
                    value = newMobileInput,
                    onValueChange = { newMobileInput = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("New 10-digit Mobile (+91)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = newMobileInput.length == 10,
                    onClick = {
                        onChangeMobileNumber(newMobileInput)
                        showChangeMobileDialog = false
                    }
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeMobileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout from KaamSetu?") },
            text = { Text("Your saved jobs and resume stay stored locally. You can sign back in with your mobile number anytime.") },
            confirmButton = {
                Button(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Logout") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account & Data?") },
            text = { Text("This clears your local profile, saved jobs, applications, and resume from this device.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
