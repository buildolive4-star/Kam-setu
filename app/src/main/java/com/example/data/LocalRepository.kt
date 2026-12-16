package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppNotification
import com.example.model.AppSettingsState
import com.example.model.ApplicationStatus
import com.example.model.JobAlert
import com.example.model.JobApplication
import com.example.model.NotificationType
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.model.UserProfile
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.kaamSetuDataStore: DataStore<Preferences> by preferencesDataStore(name = "kaamsetu_local_store")

data class PersistedAppState(
    val settings: AppSettingsState,
    val profile: UserProfile,
    val savedJobIds: Set<String>,
    val applications: List<JobApplication>,
    val resume: ResumeData,
    val alerts: List<JobAlert>,
    val notifications: List<AppNotification>
)

class LocalRepository(private val context: Context) {

    private object Keys {
        val SETTINGS_JSON = stringPreferencesKey("settings_json")
        val PROFILE_JSON = stringPreferencesKey("profile_json")
        val SAVED_IDS_JSON = stringPreferencesKey("saved_ids_json")
        val APPLICATIONS_JSON = stringPreferencesKey("applications_json")
        val RESUME_JSON = stringPreferencesKey("resume_json")
        val ALERTS_JSON = stringPreferencesKey("alerts_json")
        val NOTIFICATIONS_JSON = stringPreferencesKey("notifications_json")
    }

    suspend fun loadState(): PersistedAppState {
        val prefs = context.kaamSetuDataStore.data.first()
        val settings = prefs[Keys.SETTINGS_JSON]?.let(::decodeSettings) ?: AppSettingsState()
        val profile = prefs[Keys.PROFILE_JSON]?.let(::decodeProfile) ?: UserProfile()
        val savedIds = prefs[Keys.SAVED_IDS_JSON]?.let(::decodeStringSet) ?: setOf("job_01", "job_03")
        val applications = prefs[Keys.APPLICATIONS_JSON]?.let(::decodeApplications) ?: JobSeedData.seedApplications()
        val resume = prefs[Keys.RESUME_JSON]?.let(::decodeResume) ?: ResumeData()
        val alerts = prefs[Keys.ALERTS_JSON]?.let(::decodeAlerts) ?: JobSeedData.seedAlerts()
        val notifications = prefs[Keys.NOTIFICATIONS_JSON]?.let(::decodeNotifications) ?: JobSeedData.seedNotifications()

        return PersistedAppState(
            settings = settings,
            profile = profile,
            savedJobIds = savedIds,
            applications = applications,
            resume = resume,
            alerts = alerts,
            notifications = notifications
        )
    }

    suspend fun saveSettings(settings: AppSettingsState) {
        context.kaamSetuDataStore.edit { it[Keys.SETTINGS_JSON] = encodeSettings(settings) }
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.kaamSetuDataStore.edit { it[Keys.PROFILE_JSON] = encodeProfile(profile) }
    }

    suspend fun saveSavedJobIds(ids: Set<String>) {
        context.kaamSetuDataStore.edit { it[Keys.SAVED_IDS_JSON] = JSONArray(ids.toList()).toString() }
    }

    suspend fun saveApplications(applications: List<JobApplication>) {
        context.kaamSetuDataStore.edit { it[Keys.APPLICATIONS_JSON] = encodeApplications(applications) }
    }

    suspend fun saveResume(resume: ResumeData) {
        context.kaamSetuDataStore.edit { it[Keys.RESUME_JSON] = encodeResume(resume) }
    }

    suspend fun saveAlerts(alerts: List<JobAlert>) {
        context.kaamSetuDataStore.edit { it[Keys.ALERTS_JSON] = encodeAlerts(alerts) }
    }

    suspend fun saveNotifications(notifications: List<AppNotification>) {
        context.kaamSetuDataStore.edit { it[Keys.NOTIFICATIONS_JSON] = encodeNotifications(notifications) }
    }

    suspend fun clearAllUserData() {
        context.kaamSetuDataStore.edit { it.clear() }
    }

    private fun encodeSettings(s: AppSettingsState): String = JSONObject().apply {
        put("hasCompletedOnboarding", s.hasCompletedOnboarding)
        put("hasSelectedLanguage", s.hasSelectedLanguage)
        put("isLoggedIn", s.isLoggedIn)
        put("hasCompletedProfileSetup", s.hasCompletedProfileSetup)
        put("language", s.language.name)
        put("pushNotifications", s.pushNotifications)
        put("whatsappAlerts", s.whatsappAlerts)
        put("emailAlerts", s.emailAlerts)
        put("dailyDigest", s.dailyDigest)
        put("showProfileToVerifiedHr", s.showProfileToVerifiedHr)
        put("hideNumberUntilApplied", s.hideNumberUntilApplied)
    }.toString()

    private fun decodeSettings(json: String): AppSettingsState = runCatching {
        val o = JSONObject(json)
        AppSettingsState(
            hasCompletedOnboarding = o.optBoolean("hasCompletedOnboarding", false),
            hasSelectedLanguage = o.optBoolean("hasSelectedLanguage", false),
            isLoggedIn = o.optBoolean("isLoggedIn", false),
            hasCompletedProfileSetup = o.optBoolean("hasCompletedProfileSetup", false),
            language = runCatching { AppLanguage.valueOf(o.optString("language", "ENGLISH")) }
                .getOrDefault(AppLanguage.ENGLISH),
            pushNotifications = o.optBoolean("pushNotifications", true),
            whatsappAlerts = o.optBoolean("whatsappAlerts", true),
            emailAlerts = o.optBoolean("emailAlerts", false),
            dailyDigest = o.optBoolean("dailyDigest", true),
            showProfileToVerifiedHr = o.optBoolean("showProfileToVerifiedHr", true),
            hideNumberUntilApplied = o.optBoolean("hideNumberUntilApplied", false)
        )
    }.getOrDefault(AppSettingsState())

    private fun encodeProfile(p: UserProfile): String = JSONObject().apply {
        put("fullName", p.fullName)
        put("mobileNumber", p.mobileNumber)
        put("email", p.email)
        put("gender", p.gender)
        put("dateOfBirth", p.dateOfBirth)
        put("currentCity", p.currentCity)
        put("preferredJobLocation", p.preferredJobLocation)
        put("locality", p.locality)
        put("highestQualification", p.highestQualification)
        put("workExperience", p.workExperience)
        put("skills", JSONArray(p.skills))
        put("preferredJobCategory", p.preferredJobCategory)
        put("expectedSalary", p.expectedSalary)
        put("photoUri", p.photoUri)
    }.toString()

    private fun decodeProfile(json: String): UserProfile = runCatching {
        val o = JSONObject(json)
        UserProfile(
            fullName = o.optString("fullName", ""),
            mobileNumber = o.optString("mobileNumber", ""),
            email = o.optString("email", ""),
            gender = o.optString("gender", "Male"),
            dateOfBirth = o.optString("dateOfBirth", ""),
            currentCity = o.optString("currentCity", "Bengaluru"),
            preferredJobLocation = o.optString("preferredJobLocation", "Bengaluru"),
            locality = o.optString("locality", "Koramangala"),
            highestQualification = o.optString("highestQualification", "12th Pass"),
            workExperience = o.optString("workExperience", "Fresher"),
            skills = o.optJSONArray("skills").toList(),
            preferredJobCategory = o.optString("preferredJobCategory", "Delivery Jobs"),
            expectedSalary = o.optInt("expectedSalary", 18000),
            photoUri = o.optString("photoUri", "")
        )
    }.getOrDefault(UserProfile())

    private fun encodeApplications(apps: List<JobApplication>): String {
        val arr = JSONArray()
        apps.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("jobId", a.jobId)
                put("jobTitle", a.jobTitle)
                put("companyName", a.companyName)
                put("companyInitials", a.companyInitials)
                put("companyColorHex", a.companyColorHex)
                put("location", a.location)
                put("salaryDisplay", a.salaryDisplay)
                put("appliedDate", a.appliedDate)
                put("status", a.status.name)
                put("resumeLabel", a.resumeLabel)
                put("hrName", a.hrName)
                put("hrPhone", a.hrPhone)
                put("interviewNote", a.interviewNote)
            })
        }
        return arr.toString()
    }

    private fun decodeApplications(json: String): List<JobApplication> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            JobApplication(
                id = o.getString("id"),
                jobId = o.getString("jobId"),
                jobTitle = o.getString("jobTitle"),
                companyName = o.getString("companyName"),
                companyInitials = o.getString("companyInitials"),
                companyColorHex = o.getLong("companyColorHex"),
                location = o.getString("location"),
                salaryDisplay = o.getString("salaryDisplay"),
                appliedDate = o.getString("appliedDate"),
                status = runCatching { ApplicationStatus.valueOf(o.getString("status")) }
                    .getOrDefault(ApplicationStatus.APPLIED),
                resumeLabel = o.optString("resumeLabel", "KaamSetu Resume"),
                hrName = o.optString("hrName", "HR Team"),
                hrPhone = o.optString("hrPhone", "+91 9800000000"),
                interviewNote = o.optString("interviewNote", "")
            )
        }
    }.getOrDefault(JobSeedData.seedApplications())

    private fun encodeResume(r: ResumeData): String = JSONObject().apply {
        put("fullName", r.fullName)
        put("phone", r.phone)
        put("email", r.email)
        put("city", r.city)
        put("careerObjective", r.careerObjective)
        put("educationDegree", r.educationDegree)
        put("educationSchool", r.educationSchool)
        put("educationYear", r.educationYear)
        put("experienceRole", r.experienceRole)
        put("experienceCompany", r.experienceCompany)
        put("experienceDuration", r.experienceDuration)
        put("experienceSummary", r.experienceSummary)
        put("skills", JSONArray(r.skills))
        put("languages", JSONArray(r.languages))
        put("projectTitle", r.projectTitle)
        put("projectDetails", r.projectDetails)
        put("certificationTitle", r.certificationTitle)
        put("selectedTemplate", r.selectedTemplate.name)
        put("uploadedResumeName", r.uploadedResumeName)
    }.toString()

    private fun decodeResume(json: String): ResumeData = runCatching {
        val o = JSONObject(json)
        ResumeData(
            fullName = o.optString("fullName", "Aarav Sharma"),
            phone = o.optString("phone", "9876543210"),
            email = o.optString("email", "aarav.sharma@example.in"),
            city = o.optString("city", "Bengaluru, Karnataka"),
            careerObjective = o.optString("careerObjective", ""),
            educationDegree = o.optString("educationDegree", "12th Pass"),
            educationSchool = o.optString("educationSchool", ""),
            educationYear = o.optString("educationYear", "2022"),
            experienceRole = o.optString("experienceRole", ""),
            experienceCompany = o.optString("experienceCompany", ""),
            experienceDuration = o.optString("experienceDuration", ""),
            experienceSummary = o.optString("experienceSummary", ""),
            skills = o.optJSONArray("skills").toList(),
            languages = o.optJSONArray("languages").toList(),
            projectTitle = o.optString("projectTitle", ""),
            projectDetails = o.optString("projectDetails", ""),
            certificationTitle = o.optString("certificationTitle", ""),
            selectedTemplate = runCatching {
                ResumeTemplate.valueOf(o.optString("selectedTemplate", "CLASSIC_BLUE"))
            }.getOrDefault(ResumeTemplate.CLASSIC_BLUE),
            uploadedResumeName = o.optString("uploadedResumeName", "")
        )
    }.getOrDefault(ResumeData())

    private fun encodeAlerts(alerts: List<JobAlert>): String {
        val arr = JSONArray()
        alerts.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("jobTitle", a.jobTitle)
                put("location", a.location)
                put("minSalary", a.minSalary)
                put("category", a.category)
                put("experience", a.experience)
                put("frequency", a.frequency)
                put("pushEnabled", a.pushEnabled)
                put("whatsappEnabled", a.whatsappEnabled)
                put("dailyUpdates", a.dailyUpdates)
                put("isActive", a.isActive)
            })
        }
        return arr.toString()
    }

    private fun decodeAlerts(json: String): List<JobAlert> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            JobAlert(
                id = o.getString("id"),
                jobTitle = o.getString("jobTitle"),
                location = o.getString("location"),
                minSalary = o.getInt("minSalary"),
                category = o.getString("category"),
                experience = o.getString("experience"),
                frequency = o.getString("frequency"),
                pushEnabled = o.optBoolean("pushEnabled", true),
                whatsappEnabled = o.optBoolean("whatsappEnabled", true),
                dailyUpdates = o.optBoolean("dailyUpdates", false),
                isActive = o.optBoolean("isActive", true)
            )
        }
    }.getOrDefault(JobSeedData.seedAlerts())

    private fun encodeNotifications(items: List<AppNotification>): String {
        val arr = JSONArray()
        items.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("message", n.message)
                put("timestamp", n.timestamp)
                put("type", n.type.name)
                put("isRead", n.isRead)
                put("relatedJobId", n.relatedJobId ?: "")
            })
        }
        return arr.toString()
    }

    private fun decodeNotifications(json: String): List<AppNotification> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val jobId = o.optString("relatedJobId", "")
            AppNotification(
                id = o.getString("id"),
                title = o.getString("title"),
                message = o.getString("message"),
                timestamp = o.getString("timestamp"),
                type = runCatching { NotificationType.valueOf(o.getString("type")) }
                    .getOrDefault(NotificationType.JOB_ALERT),
                isRead = o.optBoolean("isRead", false),
                relatedJobId = jobId.ifBlank { null }
            )
        }
    }.getOrDefault(JobSeedData.seedNotifications())

    private fun decodeStringSet(json: String): Set<String> = runCatching {
        val arr = JSONArray(json)
        buildSet {
            for (i in 0 until arr.length()) add(arr.getString(i))
        }
    }.getOrDefault(emptySet())

    private fun JSONArray?.toList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { getString(it) }
    }
}
