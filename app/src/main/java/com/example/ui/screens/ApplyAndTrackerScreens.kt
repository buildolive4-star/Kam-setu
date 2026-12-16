package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ApplicationStatus
import com.example.model.JobApplication
import com.example.model.JobListing
import com.example.model.ResumeData
import com.example.model.UserProfile
import com.example.ui.components.CompanyAvatarBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KaamSetuJobCard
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
import com.example.util.AppStrings
import com.example.viewmodel.KaamSetuUiState

// SCREEN 10 – APPLY FOR JOB (5-STEP WIZARD + ANIMATED SUCCESS)
@Composable
fun ApplyForJobScreen(
    job: JobListing,
    profile: UserProfile,
    resume: ResumeData,
    onBack: () -> Unit,
    onOpenResumeBuilder: () -> Unit,
    onSubmitSuccess: (resumeLabel: String) -> Unit,
    onGoToApplications: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var submitted by remember { mutableStateOf(false) }

    // Step 1: Personal
    var name by remember { mutableStateOf(profile.fullName.ifBlank { resume.fullName }) }
    var phone by remember { mutableStateOf(profile.mobileNumber.ifBlank { resume.phone }) }
    var email by remember { mutableStateOf(profile.email.ifBlank { resume.email }) }
    var city by remember { mutableStateOf("${profile.locality}, ${profile.currentCity}") }

    // Step 2: Education
    var qualification by remember { mutableStateOf(profile.highestQualification) }
    var school by remember { mutableStateOf(resume.educationSchool) }
    var passingYear by remember { mutableStateOf(resume.educationYear) }

    // Step 3: Experience
    var experience by remember { mutableStateOf(profile.workExperience) }
    var recentRole by remember { mutableStateOf(resume.experienceRole) }

    // Step 4: Resume selection
    val builtLabel = "KaamSetu Resume (${resume.selectedTemplate.title})"
    val uploadedLabel = resume.uploadedResumeName.ifBlank { null }
    var selectedResumeOption by remember { mutableStateOf(builtLabel) }

    if (submitted) {
        ApplicationSuccessScreen(
            job = job,
            onTrackApplications = onGoToApplications,
            onExploreMore = onBack
        )
        return
    }

    val stepTitles = listOf(
        "1. Confirm Personal Details",
        "2. Confirm Education",
        "3. Confirm Work Experience",
        "4. Select Resume",
        "5. Review & Submit Application"
    )

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = "Apply for Job",
                onBack = {
                    if (step > 1) step-- else onBack()
                }
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Previous")
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 5) {
                                step++
                            } else {
                                onSubmitSuccess(selectedResumeOption)
                                submitted = true
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                            .testTag(if (step == 5) "apply_submit_button" else "apply_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (step == 5) BrandGreen else BrandBlue
                        )
                    ) {
                        Text(if (step == 5) "Submit Application" else "Continue")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Job Banner + Stepper
            Surface(color = PureWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CompanyAvatarBadge(
                            initials = job.companyInitials,
                            colorHex = job.companyLogoColorHex,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(job.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${job.companyName} • ${job.salaryDisplay}", style = MaterialTheme.typography.bodySmall, color = BrandGreen)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stepTitles[step - 1], style = MaterialTheme.typography.labelLarge, color = BrandBlue)
                        Text("Step $step of 5", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { step / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = BrandBlue,
                        trackColor = BrandBlueContainer
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (step) {
                    1 -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text("Mobile Number (+91)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Current Location") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    2 -> {
                        Text("Highest Qualification", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("10th Pass", "12th Pass", "Diploma", "Graduate").forEach { q ->
                                FilterChip(
                                    selected = qualification == q,
                                    onClick = { qualification = q },
                                    label = { Text(q) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = school,
                            onValueChange = { school = it },
                            label = { Text("School / College Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = passingYear,
                            onValueChange = { passingYear = it },
                            label = { Text("Passing Year") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    3 -> {
                        Text("Total Work Experience", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fresher", "0-1 Year", "1-3 Years", "3+ Years").forEach { e ->
                                FilterChip(
                                    selected = experience == e,
                                    onClick = { experience = e },
                                    label = { Text(e) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = recentRole,
                            onValueChange = { recentRole = it },
                            label = { Text("Most Recent Role (Optional for Freshers)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    4 -> {
                        Text("Select Resume to Attach", style = MaterialTheme.typography.titleMedium)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(
                                1.5.dp,
                                if (selectedResumeOption == builtLabel) BrandBlue else OutlineSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedResumeOption = builtLabel }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedResumeOption == builtLabel,
                                    onClick = { selectedResumeOption = builtLabel }
                                )
                                Icon(Icons.Filled.Description, contentDescription = null, tint = BrandBlue)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(builtLabel, style = MaterialTheme.typography.titleSmall)
                                    Text("Built with KaamSetu • Ready to send", style = MaterialTheme.typography.bodySmall, color = BrandGreen)
                                }
                            }
                        }

                        if (uploadedLabel != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selectedResumeOption == uploadedLabel) BrandBlue else OutlineSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedResumeOption = uploadedLabel }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedResumeOption == uploadedLabel,
                                        onClick = { selectedResumeOption = uploadedLabel }
                                    )
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = BrandGreen)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(uploadedLabel, style = MaterialTheme.typography.titleSmall)
                                        Text("Uploaded PDF/DOC File", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenResumeBuilder,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Edit / Preview Resume in Resume Builder")
                        }
                    }

                    5 -> {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Application Summary", style = MaterialTheme.typography.titleMedium)
                                HorizontalDivider(color = OutlineSubtle)
                                SummaryLine("Applicant", name)
                                SummaryLine("Mobile", "+91 $phone")
                                SummaryLine("Location", city)
                                SummaryLine("Education", "$qualification ($passingYear)")
                                SummaryLine("Experience", experience)
                                SummaryLine("Attached Resume", selectedResumeOption)
                                HorizontalDivider(color = OutlineSubtle)
                                Text(
                                    text = "Prototype Notice: Submitting records this application locally in My Applications for demonstration and does not transmit data to external company servers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ApplicationSuccessScreen(
    job: JobListing,
    onTrackApplications: () -> Unit,
    onExploreMore: () -> Unit
) {
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )
    }

    Scaffold(containerColor = PureWhite) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = BrandGreenContainer,
                shape = CircleShape,
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale.value)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Application Submitted",
                        tint = BrandGreen,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Application Recorded!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your application for ${job.title} at ${job.companyName} is saved in My Applications.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onTrackApplications,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("success_track_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Track Application Status")
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onExploreMore,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Back to Job Details")
            }
        }
    }
}

// SCREEN 11 – MY APPLICATIONS
@Composable
fun MyApplicationsScreen(
    applications: List<JobApplication>,
    onOpenJobDetail: (String) -> Unit,
    onOpenDirectHr: (String) -> Unit,
    onAdvanceDemoStatus: (String) -> Unit,
    onExploreJobs: () -> Unit
) {
    var selectedTab by remember { mutableStateOf<ApplicationStatus?>(null) }
    val tabs: List<Pair<String, ApplicationStatus?>> = listOf(
        "All" to null,
        "Applied" to ApplicationStatus.APPLIED,
        "Viewed" to ApplicationStatus.VIEWED,
        "Shortlisted" to ApplicationStatus.SHORTLISTED,
        "Interview Scheduled" to ApplicationStatus.INTERVIEW_SCHEDULED,
        "Rejected" to ApplicationStatus.REJECTED
    )

    val filtered = remember(applications, selectedTab) {
        if (selectedTab == null) applications else applications.filter { it.status == selectedTab }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)) {
                Text(
                    text = "My Applications (${applications.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs) { (label, status) ->
                        val count = if (status == null) applications.size else applications.count { it.status == status }
                        FilterChip(
                            selected = selectedTab == status,
                            onClick = { selectedTab = status },
                            label = { Text("$label ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlueContainer,
                                selectedLabelColor = BrandBlue
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                title = "No applications in this tab",
                subtitle = "Apply to verified jobs near you and track HR updates live here.",
                ctaLabel = "Explore Jobs",
                onCtaClick = onExploreJobs,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { app ->
                    ApplicationCard(
                        app = app,
                        onViewDetails = { onOpenJobDetail(app.jobId) },
                        onContactHr = { onOpenDirectHr(app.jobId) },
                        onAdvanceStatus = { onAdvanceDemoStatus(app.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    app: JobApplication,
    onViewDetails: () -> Unit,
    onContactHr: () -> Unit,
    onAdvanceStatus: () -> Unit
) {
    val (statusBg, statusFg) = when (app.status) {
        ApplicationStatus.APPLIED -> BrandBlueContainer to BrandBlue
        ApplicationStatus.VIEWED -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        ApplicationStatus.SHORTLISTED -> BrandGreenContainer to BrandGreen
        ApplicationStatus.INTERVIEW_SCHEDULED -> BrandAmberContainer to BrandAmber
        ApplicationStatus.REJECTED -> BrandRedContainer to BrandRed
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("application_card_${app.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompanyAvatarBadge(
                    initials = app.companyInitials,
                    colorHex = app.companyColorHex,
                    size = 46.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${app.companyName} • ${app.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = statusBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = app.status.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Applied: ${app.appliedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (app.interviewNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = app.interviewNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("View Details", maxLines = 1)
                }
                Button(
                    onClick = onContactHr,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call HR", maxLines = 1)
                }
            }

            TextButton(
                onClick = onAdvanceStatus,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("advance_status_${app.id}")
            ) {
                Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Simulate Next Status", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

// SCREEN 12 – SAVED JOBS
@Composable
fun SavedJobsScreen(
    uiState: KaamSetuUiState,
    onOpenJobDetail: (String) -> Unit,
    onApplyJob: (String) -> Unit,
    onToggleSaveJob: (String) -> Unit,
    onExploreJobs: () -> Unit
) {
    val strings = AppStrings.forLanguage(uiState.settings.language)
    var savedSearch by remember { mutableStateOf("") }

    val savedJobs = remember(uiState.allJobs, uiState.savedJobIds, savedSearch) {
        val base = uiState.allJobs.filter { uiState.savedJobIds.contains(it.id) }
        val q = savedSearch.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.title.lowercase().contains(q) ||
                it.companyName.lowercase().contains(q) ||
                it.city.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Saved Jobs (${uiState.savedJobIds.size})",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = savedSearch,
                    onValueChange = { savedSearch = it },
                    placeholder = { Text("Search saved jobs...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (savedSearch.isNotEmpty()) {
                            IconButton(onClick = { savedSearch = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_jobs_search")
                )
            }
        }

        if (savedJobs.isEmpty()) {
            EmptyStateView(
                title = if (uiState.savedJobIds.isEmpty()) "No saved jobs yet" else "No matching saved jobs",
                subtitle = "Bookmark jobs you like while browsing to compare salaries and apply quickly.",
                ctaLabel = "Browse Jobs",
                onCtaClick = onExploreJobs,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(savedJobs, key = { it.id }) { job ->
                    KaamSetuJobCard(
                        job = job,
                        isSaved = true,
                        isApplied = uiState.isJobApplied(job.id),
                        applyButtonText = strings.applyNow,
                        appliedLabelText = strings.appliedLabel,
                        onCardClick = { onOpenJobDetail(job.id) },
                        onApplyClick = { onApplyJob(job.id) },
                        onToggleSave = { onToggleSaveJob(job.id) }
                    )
                }
            }
        }
    }
}
