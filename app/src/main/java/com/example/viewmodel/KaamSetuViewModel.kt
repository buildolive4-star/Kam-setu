package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JobSeedData
import com.example.data.LocalRepository
import com.example.model.AppLanguage
import com.example.model.AppNotification
import com.example.model.AppSettingsState
import com.example.model.ApplicationStatus
import com.example.model.JobAlert
import com.example.model.JobApplication
import com.example.model.JobFilters
import com.example.model.JobListing
import com.example.model.NotificationType
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.model.SortOption
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KaamSetuUiState(
    val isLoading: Boolean = true,
    val settings: AppSettingsState = AppSettingsState(),
    val profile: UserProfile = UserProfile(),
    val allJobs: List<JobListing> = emptyList(),
    val searchQuery: String = "",
    val searchLocation: String = "Bengaluru",
    val filters: JobFilters = JobFilters(),
    val sortOption: SortOption = SortOption.RELEVANCE,
    val visibleSearchCount: Int = 10,
    val savedJobIds: Set<String> = emptySet(),
    val applications: List<JobApplication> = emptyList(),
    val resume: ResumeData = ResumeData(),
    val alerts: List<JobAlert> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val pendingOtpMobile: String = "",
    val snackbarMessage: String? = null
) {
    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val filteredJobs: List<JobListing>
        get() {
            val query = searchQuery.trim().lowercase()
            val list = allJobs.filter { job ->
                val matchesQuery = query.isEmpty() ||
                    job.title.lowercase().contains(query) ||
                    job.companyName.lowercase().contains(query) ||
                    job.category.lowercase().contains(query) ||
                    job.locality.lowercase().contains(query) ||
                    job.requiredSkills.any { it.lowercase().contains(query) }

                val matchesLocation = filters.location == "All Cities" ||
                    job.city.equals(filters.location, ignoreCase = true)

                val matchesDistance = job.distanceKm <= filters.maxDistanceKm
                val matchesSalary = job.salaryMax >= filters.minSalary
                val matchesCategory = filters.category == "All" ||
                    job.category.equals(filters.category, ignoreCase = true)
                val matchesExperience = filters.experience == "Any" ||
                    job.experienceRequired.equals(filters.experience, ignoreCase = true)
                val matchesEducation = filters.education == "Any" ||
                    job.educationRequired.equals(filters.education, ignoreCase = true)
                val matchesJobType = filters.jobType == "Any" ||
                    job.jobType.equals(filters.jobType, ignoreCase = true)
                val matchesWfh = !filters.workFromHomeOnly || job.isWorkFromHome
                val matchesGender = filters.genderPreference == "Any" ||
                    job.genderPreference == "Any" ||
                    job.genderPreference.equals(filters.genderPreference, ignoreCase = true)
                val matchesCompanyType = filters.companyType == "Any" ||
                    job.companyType.equals(filters.companyType, ignoreCase = true)
                val matchesShift = filters.shiftTiming == "Any" ||
                    job.shiftTiming.equals(filters.shiftTiming, ignoreCase = true)
                val matchesFresherExp = when (filters.fresherOrExperienced) {
                    "Fresher" -> job.isFresherFriendly
                    "Experienced" -> !job.isFresherFriendly
                    else -> true
                }
                val matchesImmediate = !filters.immediateJoiningOnly || job.isImmediateJoining
                val matchesVerified = !filters.verifiedOnly || job.isVerified

                matchesQuery && matchesLocation && matchesDistance && matchesSalary &&
                    matchesCategory && matchesExperience && matchesEducation &&
                    matchesJobType && matchesWfh && matchesGender &&
                    matchesCompanyType && matchesShift && matchesFresherExp &&
                    matchesImmediate && matchesVerified
            }

            return when (sortOption) {
                SortOption.RELEVANCE -> list.sortedByDescending { it.isRecommended }
                SortOption.LATEST -> list.sortedBy { it.postedDaysAgo }
                SortOption.RECOMMENDED -> list.sortedWith(
                    compareByDescending<JobListing> { it.isRecommended }.thenBy { it.distanceKm }
                )
                SortOption.SALARY_HIGH -> list.sortedByDescending { it.salaryMax }
            }
        }

    fun isJobApplied(jobId: String): Boolean = applications.any { it.jobId == jobId }
}

class KaamSetuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(KaamSetuUiState())
    val uiState: StateFlow<KaamSetuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val jobs = JobSeedData.loadSeedJobs()
            val persisted = repository.loadState()
            delay(900)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    settings = persisted.settings,
                    profile = persisted.profile,
                    searchLocation = persisted.profile.currentCity.ifBlank { "Bengaluru" },
                    allJobs = jobs,
                    savedJobIds = persisted.savedJobIds,
                    applications = persisted.applications,
                    resume = persisted.resume,
                    alerts = persisted.alerts,
                    notifications = persisted.notifications
                )
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun completeOnboarding() {
        updateSettings { it.copy(hasCompletedOnboarding = true) }
    }

    fun selectLanguage(language: AppLanguage, markCompleted: Boolean = true) {
        updateSettings {
            it.copy(
                language = language,
                hasSelectedLanguage = if (markCompleted) true else it.hasSelectedLanguage
            )
        }
    }

    fun setPendingOtpMobile(mobile: String) {
        _uiState.update { it.copy(pendingOtpMobile = mobile) }
    }

    fun completeOtpLogin(mobile: String) {
        val currentProfile = _uiState.value.profile
        val updatedProfile = currentProfile.copy(mobileNumber = mobile)
        val currentResume = _uiState.value.resume.copy(phone = mobile)
        _uiState.update {
            it.copy(
                profile = updatedProfile,
                resume = currentResume
            )
        }
        viewModelScope.launch {
            repository.saveProfile(updatedProfile)
            repository.saveResume(currentResume)
        }
        updateSettings { it.copy(isLoggedIn = true) }
    }

    fun saveProfileSetup(profile: UserProfile, markSetupComplete: Boolean = true) {
        val updatedResume = _uiState.value.resume.copy(
            fullName = profile.fullName.ifBlank { _uiState.value.resume.fullName },
            phone = profile.mobileNumber.ifBlank { _uiState.value.resume.phone },
            email = profile.email.ifBlank { _uiState.value.resume.email },
            city = "${profile.currentCity}, ${profile.locality}".trim(',', ' ')
        )
        _uiState.update {
            it.copy(
                profile = profile,
                searchLocation = profile.currentCity.ifBlank { "Bengaluru" },
                resume = updatedResume,
                snackbarMessage = "Profile saved (${profile.completionPercentage()}% complete)"
            )
        }
        viewModelScope.launch {
            repository.saveProfile(profile)
            repository.saveResume(updatedResume)
        }
        if (markSetupComplete) {
            updateSettings { it.copy(hasCompletedProfileSetup = true) }
        }
    }

    fun updateUserCityAndLocality(city: String, locality: String) {
        val updated = _uiState.value.profile.copy(
            currentCity = city,
            locality = locality
        )
        _uiState.update {
            it.copy(
                profile = updated,
                searchLocation = city,
                filters = it.filters.copy(location = if (city == "All Cities") "All Cities" else city),
                snackbarMessage = "Location set to $locality, $city"
            )
        }
        viewModelScope.launch { repository.saveProfile(updated) }
    }

    fun updateUserPhotoUri(uriString: String) {
        val updated = _uiState.value.profile.copy(photoUri = uriString)
        _uiState.update {
            it.copy(profile = updated, snackbarMessage = "Profile photo updated")
        }
        viewModelScope.launch { repository.saveProfile(updated) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, visibleSearchCount = 10) }
    }

    fun applyQuickCategory(category: String) {
        _uiState.update {
            it.copy(
                searchQuery = "",
                filters = JobFilters(category = category),
                visibleSearchCount = 12
            )
        }
    }

    fun applyCompanyShortcut(companyName: String) {
        _uiState.update {
            it.copy(
                searchQuery = companyName,
                filters = JobFilters(),
                visibleSearchCount = 12
            )
        }
    }

    fun applyPreferenceShortcut(shortcut: String) {
        val newFilters = when (shortcut) {
            "Work From Home" -> JobFilters(workFromHomeOnly = true)
            "Part Time" -> JobFilters(jobType = "Part Time")
            "Full Time" -> JobFilters(jobType = "Full Time")
            "Fresher Jobs" -> JobFilters(fresherOrExperienced = "Fresher")
            "Jobs for Women" -> JobFilters(genderPreference = "Female")
            "Jobs for Experienced" -> JobFilters(fresherOrExperienced = "Experienced")
            else -> JobFilters()
        }
        _uiState.update {
            it.copy(
                searchQuery = "",
                filters = newFilters,
                visibleSearchCount = 12
            )
        }
    }

    fun updateFilters(filters: JobFilters) {
        _uiState.update { it.copy(filters = filters, visibleSearchCount = 12) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(filters = JobFilters(), searchQuery = "", visibleSearchCount = 10) }
    }

    fun updateSortOption(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun loadMoreSearchResults() {
        _uiState.update {
            it.copy(visibleSearchCount = (it.visibleSearchCount + 6).coerceAtMost(it.allJobs.size + 10))
        }
    }

    fun toggleSaveJob(jobId: String) {
        val current = _uiState.value.savedJobIds
        val updated = if (current.contains(jobId)) current - jobId else current + jobId
        val msg = if (updated.contains(jobId)) "Job saved to bookmarks" else "Removed from saved jobs"
        _uiState.update { it.copy(savedJobIds = updated, snackbarMessage = msg) }
        viewModelScope.launch { repository.saveSavedJobIds(updated) }
    }

    fun submitJobApplication(
        job: JobListing,
        resumeLabel: String
    ) {
        if (_uiState.value.isJobApplied(job.id)) {
            showMessage("You have already applied for this job")
            return
        }
        val newApp = JobApplication(
            id = "app_${System.currentTimeMillis()}",
            jobId = job.id,
            jobTitle = job.title,
            companyName = job.companyName,
            companyInitials = job.companyInitials,
            companyColorHex = job.companyLogoColorHex,
            location = "${job.locality}, ${job.city}",
            salaryDisplay = job.salaryDisplay,
            appliedDate = "15 Dec 2026",
            status = ApplicationStatus.APPLIED,
            resumeLabel = resumeLabel,
            hrName = job.hrName,
            hrPhone = job.hrPhone,
            interviewNote = "Prototype submission saved locally. Recruiter contact is available in Direct HR tab."
        )
        val newNotif = AppNotification(
            id = "notif_${System.currentTimeMillis()}",
            title = "Application Submitted: ${job.companyName}",
            message = "Your application for ${job.title} has been recorded in My Applications.",
            timestamp = "Just now",
            type = NotificationType.APPLICATION_UPDATE,
            isRead = false,
            relatedJobId = job.id
        )
        val updatedApps = listOf(newApp) + _uiState.value.applications
        val updatedNotifs = listOf(newNotif) + _uiState.value.notifications
        _uiState.update {
            it.copy(applications = updatedApps, notifications = updatedNotifs)
        }
        viewModelScope.launch {
            repository.saveApplications(updatedApps)
            repository.saveNotifications(updatedNotifs)
        }
    }

    fun advanceDemoApplicationStatus(applicationId: String) {
        val updatedApps = _uiState.value.applications.map { app ->
            if (app.id == applicationId) {
                val nextStatus = when (app.status) {
                    ApplicationStatus.APPLIED -> ApplicationStatus.VIEWED
                    ApplicationStatus.VIEWED -> ApplicationStatus.SHORTLISTED
                    ApplicationStatus.SHORTLISTED -> ApplicationStatus.INTERVIEW_SCHEDULED
                    ApplicationStatus.INTERVIEW_SCHEDULED -> ApplicationStatus.APPLIED
                    ApplicationStatus.REJECTED -> ApplicationStatus.APPLIED
                }
                val note = when (nextStatus) {
                    ApplicationStatus.VIEWED -> "Demo: HR ${app.hrName} viewed your resume"
                    ApplicationStatus.SHORTLISTED -> "Demo: Profile shortlisted by ${app.companyName}"
                    ApplicationStatus.INTERVIEW_SCHEDULED -> "Demo: Walk-in / Call interview scheduled at 11:00 AM"
                    else -> ""
                }
                app.copy(status = nextStatus, interviewNote = note)
            } else {
                app
            }
        }
        _uiState.update {
            it.copy(
                applications = updatedApps,
                snackbarMessage = "Application demo status updated"
            )
        }
        viewModelScope.launch { repository.saveApplications(updatedApps) }
    }

    fun saveResume(resume: ResumeData) {
        _uiState.update {
            it.copy(resume = resume, snackbarMessage = "Resume saved (${resume.selectedTemplate.title})")
        }
        viewModelScope.launch { repository.saveResume(resume) }
    }

    fun selectResumeTemplate(template: ResumeTemplate) {
        val updated = _uiState.value.resume.copy(selectedTemplate = template)
        _uiState.update { it.copy(resume = updated) }
        viewModelScope.launch { repository.saveResume(updated) }
    }

    fun attachUploadedResume(fileName: String) {
        val updated = _uiState.value.resume.copy(uploadedResumeName = fileName)
        _uiState.update {
            it.copy(resume = updated, snackbarMessage = "Uploaded resume attached: $fileName")
        }
        viewModelScope.launch { repository.saveResume(updated) }
    }

    fun addJobAlert(alert: JobAlert) {
        val updated = listOf(alert) + _uiState.value.alerts
        _uiState.update {
            it.copy(alerts = updated, snackbarMessage = "Job alert created for ${alert.jobTitle}")
        }
        viewModelScope.launch { repository.saveAlerts(updated) }
    }

    fun toggleJobAlertActive(alertId: String) {
        val updated = _uiState.value.alerts.map {
            if (it.id == alertId) it.copy(isActive = !it.isActive) else it
        }
        _uiState.update { it.copy(alerts = updated) }
        viewModelScope.launch { repository.saveAlerts(updated) }
    }

    fun deleteJobAlert(alertId: String) {
        val updated = _uiState.value.alerts.filterNot { it.id == alertId }
        _uiState.update { it.copy(alerts = updated, snackbarMessage = "Job alert deleted") }
        viewModelScope.launch { repository.saveAlerts(updated) }
    }

    fun markNotificationRead(notifId: String) {
        val updated = _uiState.value.notifications.map {
            if (it.id == notifId) it.copy(isRead = true) else it
        }
        _uiState.update { it.copy(notifications = updated) }
        viewModelScope.launch { repository.saveNotifications(updated) }
    }

    fun markAllNotificationsRead() {
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        _uiState.update { it.copy(notifications = updated, snackbarMessage = "All notifications marked as read") }
        viewModelScope.launch { repository.saveNotifications(updated) }
    }

    fun updateNotificationPrefs(
        push: Boolean = _uiState.value.settings.pushNotifications,
        whatsapp: Boolean = _uiState.value.settings.whatsappAlerts,
        email: Boolean = _uiState.value.settings.emailAlerts,
        dailyDigest: Boolean = _uiState.value.settings.dailyDigest
    ) {
        updateSettings {
            it.copy(
                pushNotifications = push,
                whatsappAlerts = whatsapp,
                emailAlerts = email,
                dailyDigest = dailyDigest
            )
        }
    }

    fun updatePrivacyPrefs(
        showToVerified: Boolean = _uiState.value.settings.showProfileToVerifiedHr,
        hideNumberUntilApplied: Boolean = _uiState.value.settings.hideNumberUntilApplied
    ) {
        updateSettings {
            it.copy(
                showProfileToVerifiedHr = showToVerified,
                hideNumberUntilApplied = hideNumberUntilApplied
            )
        }
    }

    fun changeMobileNumber(newNumber: String) {
        val updatedProfile = _uiState.value.profile.copy(mobileNumber = newNumber)
        val updatedResume = _uiState.value.resume.copy(phone = newNumber)
        _uiState.update {
            it.copy(
                profile = updatedProfile,
                resume = updatedResume,
                snackbarMessage = "Mobile number updated to +91 $newNumber"
            )
        }
        viewModelScope.launch {
            repository.saveProfile(updatedProfile)
            repository.saveResume(updatedResume)
        }
    }

    fun logout() {
        updateSettings { it.copy(isLoggedIn = false) }
        showMessage("Logged out successfully")
    }

    fun deleteAccount() {
        viewModelScope.launch {
            repository.clearAllUserData()
            _uiState.update {
                KaamSetuUiState(
                    isLoading = false,
                    allJobs = JobSeedData.loadSeedJobs(),
                    savedJobIds = emptySet(),
                    applications = emptyList(),
                    alerts = emptyList(),
                    notifications = JobSeedData.seedNotifications(),
                    snackbarMessage = "Account data cleared from device"
                )
            }
        }
    }

    private fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next) }
        viewModelScope.launch { repository.saveSettings(next) }
    }
}
