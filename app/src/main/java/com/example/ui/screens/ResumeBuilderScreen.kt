package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.ui.components.KaamSetuTopBar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenContainer
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.util.PdfResumeGenerator

// SCREEN 14 – RESUME BUILDER
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeBuilderScreen(
    resume: ResumeData,
    onBack: () -> Unit,
    onSaveResume: (ResumeData) -> Unit,
    onAttachUploadedResume: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Edit, 1 = Live Preview

    var fullName by remember(resume) { mutableStateOf(resume.fullName) }
    var phone by remember(resume) { mutableStateOf(resume.phone) }
    var email by remember(resume) { mutableStateOf(resume.email) }
    var city by remember(resume) { mutableStateOf(resume.city) }
    var objective by remember(resume) { mutableStateOf(resume.careerObjective) }
    var eduDegree by remember(resume) { mutableStateOf(resume.educationDegree) }
    var eduSchool by remember(resume) { mutableStateOf(resume.educationSchool) }
    var eduYear by remember(resume) { mutableStateOf(resume.educationYear) }
    var expRole by remember(resume) { mutableStateOf(resume.experienceRole) }
    var expCompany by remember(resume) { mutableStateOf(resume.experienceCompany) }
    var expDuration by remember(resume) { mutableStateOf(resume.experienceDuration) }
    var expSummary by remember(resume) { mutableStateOf(resume.experienceSummary) }
    var skills by remember(resume) { mutableStateOf(resume.skills) }
    var newSkill by remember { mutableStateOf("") }
    var languages by remember(resume) { mutableStateOf(resume.languages) }
    var newLanguage by remember { mutableStateOf("") }
    var projectTitle by remember(resume) { mutableStateOf(resume.projectTitle) }
    var projectDetails by remember(resume) { mutableStateOf(resume.projectDetails) }
    var certification by remember(resume) { mutableStateOf(resume.certificationTitle) }
    var selectedTemplate by remember(resume) { mutableStateOf(resume.selectedTemplate) }

    val draftResume = ResumeData(
        fullName = fullName,
        phone = phone,
        email = email,
        city = city,
        careerObjective = objective,
        educationDegree = eduDegree,
        educationSchool = eduSchool,
        educationYear = eduYear,
        experienceRole = expRole,
        experienceCompany = expCompany,
        experienceDuration = expDuration,
        experienceSummary = expSummary,
        skills = skills,
        languages = languages,
        projectTitle = projectTitle,
        projectDetails = projectDetails,
        certificationTitle = certification,
        selectedTemplate = selectedTemplate,
        uploadedResumeName = resume.uploadedResumeName
    )

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var displayName = "Uploaded_Resume.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) {
                    displayName = cursor.getString(idx)
                }
            }
            onAttachUploadedResume(displayName)
        }
    }

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = "Resume Builder",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onSaveResume(draftResume) },
                        modifier = Modifier.testTag("resume_save_icon")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = "Save Resume", tint = BrandBlue)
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
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            pdfPickerLauncher.launch(arrayOf("application/pdf", "application/msword"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("resume_upload_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onSaveResume(draftResume)
                            PdfResumeGenerator.generateAndShareResume(context, draftResume)
                                .onSuccess { file ->
                                    onShowMessage("PDF generated: ${file.name}")
                                }
                                .onFailure {
                                    onShowMessage("Saved resume locally")
                                }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("resume_download_pdf_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download PDF", maxLines = 1)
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
            TabRow(selectedTabIndex = activeTab, containerColor = PureWhite) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Edit Sections (8)") }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Live Preview")
                        }
                    },
                    modifier = Modifier.testTag("resume_preview_tab")
                )
            }

            if (activeTab == 0) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (resume.uploadedResumeName.isNotBlank()) {
                        Surface(color = BrandGreenContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Uploaded File Attached: ${resume.uploadedResumeName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandGreen,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Template Picker
                    Text("Choose Resume Template", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResumeTemplate.entries.forEach { tpl ->
                            val selected = tpl == selectedTemplate
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTemplate = tpl },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) BrandBlueContainer else PureWhite
                                ),
                                border = BorderStroke(1.5.dp, if (selected) BrandBlue else OutlineSubtle)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(tpl.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(tpl.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    ResumeSectionCard("1. Personal Information") {
                        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City & State") }, modifier = Modifier.fillMaxWidth())
                    }

                    ResumeSectionCard("2. Career Objective") {
                        OutlinedTextField(
                            value = objective,
                            onValueChange = { objective = it },
                            label = { Text("Career Objective") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    ResumeSectionCard("3. Education") {
                        OutlinedTextField(value = eduDegree, onValueChange = { eduDegree = it }, label = { Text("Degree / Class") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = eduSchool, onValueChange = { eduSchool = it }, label = { Text("School / College") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = eduYear, onValueChange = { eduYear = it }, label = { Text("Passing Year") }, modifier = Modifier.fillMaxWidth())
                    }

                    ResumeSectionCard("4. Work Experience") {
                        OutlinedTextField(value = expRole, onValueChange = { expRole = it }, label = { Text("Job Role") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = expCompany, onValueChange = { expCompany = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = expDuration, onValueChange = { expDuration = it }, label = { Text("Duration") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = expSummary, onValueChange = { expSummary = it }, label = { Text("Key Work Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    }

                    ResumeSectionCard("5. Skills") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newSkill,
                                onValueChange = { newSkill = it },
                                placeholder = { Text("Add skill") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                val t = newSkill.trim()
                                if (t.isNotEmpty() && !skills.contains(t)) {
                                    skills = skills + t
                                    newSkill = ""
                                }
                            }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add")
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            skills.forEach { skill ->
                                InputChip(
                                    selected = true,
                                    onClick = { skills = skills - skill },
                                    label = { Text(skill) },
                                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }

                    ResumeSectionCard("6. Languages") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newLanguage,
                                onValueChange = { newLanguage = it },
                                placeholder = { Text("Add language") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                val t = newLanguage.trim()
                                if (t.isNotEmpty() && !languages.contains(t)) {
                                    languages = languages + t
                                    newLanguage = ""
                                }
                            }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add")
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            languages.forEach { lang ->
                                InputChip(
                                    selected = true,
                                    onClick = { languages = languages - lang },
                                    label = { Text(lang) },
                                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }

                    ResumeSectionCard("7. Projects") {
                        OutlinedTextField(value = projectTitle, onValueChange = { projectTitle = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = projectDetails, onValueChange = { projectDetails = it }, label = { Text("Project Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    }

                    ResumeSectionCard("8. Certifications") {
                        OutlinedTextField(value = certification, onValueChange = { certification = it }, label = { Text("Certification / License") }, modifier = Modifier.fillMaxWidth())
                    }

                    Button(
                        onClick = {
                            onSaveResume(draftResume)
                            activeTab = 1
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Save & Preview Resume")
                    }
                }
            } else {
                LiveResumePreviewPane(resume = draftResume)
            }
        }
    }
}

@Composable
private fun ResumeSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = BrandBlue)
            content()
        }
    }
}

@Composable
private fun LiveResumePreviewPane(resume: ResumeData) {
    val accent = when (resume.selectedTemplate) {
        ResumeTemplate.CLASSIC_BLUE -> BrandBlue
        ResumeTemplate.MODERN_EMERALD -> BrandGreen
        ResumeTemplate.EXECUTIVE_MINIMAL -> Color(0xFF0F172A)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accent)
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = resume.fullName.ifBlank { "Your Name" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+91 ${resume.phone} • ${resume.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                        Text(
                            text = resume.city,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreviewSection("CAREER OBJECTIVE", accent) {
                        Text(resume.careerObjective, style = MaterialTheme.typography.bodySmall)
                    }
                    PreviewSection("WORK EXPERIENCE", accent) {
                        Text("${resume.experienceRole} • ${resume.experienceCompany}", style = MaterialTheme.typography.labelLarge)
                        Text(resume.experienceDuration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(resume.experienceSummary, style = MaterialTheme.typography.bodySmall)
                    }
                    PreviewSection("EDUCATION", accent) {
                        Text(resume.educationDegree, style = MaterialTheme.typography.labelLarge)
                        Text("${resume.educationSchool} (${resume.educationYear})", style = MaterialTheme.typography.bodySmall)
                    }
                    PreviewSection("SKILLS", accent) {
                        Text(resume.skills.joinToString("  •  "), style = MaterialTheme.typography.bodySmall)
                    }
                    PreviewSection("PROJECTS", accent) {
                        Text(resume.projectTitle, style = MaterialTheme.typography.labelLarge)
                        Text(resume.projectDetails, style = MaterialTheme.typography.bodySmall)
                    }
                    PreviewSection("CERTIFICATIONS & LANGUAGES", accent) {
                        Text("Certification: ${resume.certificationTitle}", style = MaterialTheme.typography.bodySmall)
                        Text("Languages: ${resume.languages.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSection(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        HorizontalDivider(color = accent.copy(alpha = 0.25f))
        content()
    }
}
