package com.example.model

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "Hindi", "हिन्दी"),
    HINGLISH("hg", "Hinglish", "Hinglish"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ"),
    MARATHI("mr", "Marathi", "मराठी"),
    TELUGU("te", "Telugu", "తెలుగు"),
    TAMIL("ta", "Tamil", "தமிழ்")
}

enum class ApplicationStatus(val label: String) {
    APPLIED("Applied"),
    VIEWED("Viewed"),
    SHORTLISTED("Shortlisted"),
    INTERVIEW_SCHEDULED("Interview Scheduled"),
    REJECTED("Rejected")
}

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    LATEST("Latest Jobs"),
    RECOMMENDED("Recommended"),
    SALARY_HIGH("Salary: High to Low")
}

enum class ResumeTemplate(val title: String, val subtitle: String) {
    CLASSIC_BLUE("Classic Blue", "Clean corporate layout"),
    MODERN_EMERALD("Modern Emerald", "Fresh & skills-focused"),
    EXECUTIVE_MINIMAL("Executive Minimal", "Compact two-tone style")
}

enum class NotificationType(val label: String) {
    JOB_ALERT("Job Alert"),
    APPLICATION_UPDATE("Application Update"),
    INTERVIEW("Interview Invite"),
    RECRUITER_MESSAGE("Recruiter Message"),
    PROFILE_TIP("Profile Tip")
}

data class JobListing(
    val id: String,
    val title: String,
    val companyName: String,
    val companyLogoColorHex: Long,
    val companyInitials: String,
    val companyType: String, // MNC, Startup, Indian Conglomerate, Local Business
    val salaryMin: Int,
    val salaryMax: Int,
    val salaryDisplay: String,
    val city: String,
    val locality: String,
    val distanceKm: Double,
    val category: String,
    val experienceRequired: String,
    val isFresherFriendly: Boolean,
    val educationRequired: String,
    val jobType: String, // Full Time, Part Time
    val isWorkFromHome: Boolean,
    val genderPreference: String, // Any, Male, Female
    val shiftTiming: String, // Day Shift, Night Shift, Rotational, Flexible
    val isImmediateJoining: Boolean,
    val isVerified: Boolean,
    val openingsCount: Int,
    val postedDaysAgo: Int,
    val postedDateDisplay: String,
    val description: String,
    val responsibilities: List<String>,
    val requiredSkills: List<String>,
    val benefits: List<String>,
    val companyInfo: String,
    val interviewAddress: String,
    val hrName: String,
    val hrRole: String,
    val hrPhone: String,
    val hrAvailability: String,
    val isRecommended: Boolean = false
)

data class JobFilters(
    val location: String = "All Cities",
    val maxDistanceKm: Int = 50,
    val minSalary: Int = 0,
    val category: String = "All",
    val experience: String = "Any",
    val education: String = "Any",
    val jobType: String = "Any", // Any, Full Time, Part Time
    val workFromHomeOnly: Boolean = false,
    val genderPreference: String = "Any",
    val companyType: String = "Any",
    val shiftTiming: String = "Any",
    val fresherOrExperienced: String = "Any", // Any, Fresher, Experienced
    val immediateJoiningOnly: Boolean = false,
    val verifiedOnly: Boolean = false
) {
    fun activeCount(): Int {
        var count = 0
        if (location != "All Cities") count++
        if (maxDistanceKm < 50) count++
        if (minSalary > 0) count++
        if (category != "All") count++
        if (experience != "Any") count++
        if (education != "Any") count++
        if (jobType != "Any") count++
        if (workFromHomeOnly) count++
        if (genderPreference != "Any") count++
        if (companyType != "Any") count++
        if (shiftTiming != "Any") count++
        if (fresherOrExperienced != "Any") count++
        if (immediateJoiningOnly) count++
        if (verifiedOnly) count++
        return count
    }
}

data class UserProfile(
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val gender: String = "Male",
    val dateOfBirth: String = "",
    val currentCity: String = "Bengaluru",
    val preferredJobLocation: String = "Bengaluru",
    val locality: String = "Koramangala",
    val highestQualification: String = "12th Pass",
    val workExperience: String = "Fresher",
    val skills: List<String> = listOf("Communication", "MS Excel"),
    val preferredJobCategory: String = "Delivery Jobs",
    val expectedSalary: Int = 18000,
    val photoUri: String = ""
) {
    fun completionPercentage(): Int {
        var score = 0
        if (fullName.isNotBlank()) score += 10
        if (mobileNumber.length == 10) score += 10
        if (email.isNotBlank()) score += 8
        if (gender.isNotBlank()) score += 6
        if (dateOfBirth.isNotBlank()) score += 8
        if (currentCity.isNotBlank()) score += 8
        if (preferredJobLocation.isNotBlank()) score += 8
        if (locality.isNotBlank()) score += 8
        if (highestQualification.isNotBlank()) score += 8
        if (workExperience.isNotBlank()) score += 8
        if (skills.isNotEmpty()) score += 8
        if (preferredJobCategory.isNotBlank()) score += 5
        if (expectedSalary > 0) score += 5
        return score.coerceIn(0, 100)
    }
}

data class JobApplication(
    val id: String,
    val jobId: String,
    val jobTitle: String,
    val companyName: String,
    val companyInitials: String,
    val companyColorHex: Long,
    val location: String,
    val salaryDisplay: String,
    val appliedDate: String,
    val status: ApplicationStatus,
    val resumeLabel: String,
    val hrName: String,
    val hrPhone: String,
    val interviewNote: String = ""
)

data class ResumeData(
    val fullName: String = "Aarav Sharma",
    val phone: String = "9876543210",
    val email: String = "aarav.sharma@example.in",
    val city: String = "Bengaluru, Karnataka",
    val careerObjective: String = "Dedicated and punctual professional seeking a growth-oriented role where I can contribute strong customer handling, operations coordination, and reliability.",
    val educationDegree: String = "B.Com / 12th Pass",
    val educationSchool: String = "National Public Senior Secondary School",
    val educationYear: String = "2022",
    val experienceRole: String = "Operations & Delivery Associate",
    val experienceCompany: String = "QuickMart Logistics",
    val experienceDuration: String = "1 Year 4 Months",
    val experienceSummary: String = "Managed 35+ daily doorstep deliveries with 99% on-time record and handled digital COD reconciliations.",
    val skills: List<String> = listOf("Customer Support", "Route Navigation", "MS Excel", "Hindi & English", "Time Management"),
    val languages: List<String> = listOf("English", "Hindi", "Kannada"),
    val projectTitle: String = "Local Inventory & Dispatch Tracker",
    val projectDetails: String = "Organized daily dispatch sheets using Excel formulas to reduce parcel sorting errors by 20%.",
    val certificationTitle: String = "NSDC Certified Retail & Logistics Associate",
    val selectedTemplate: ResumeTemplate = ResumeTemplate.CLASSIC_BLUE,
    val uploadedResumeName: String = ""
)

data class JobAlert(
    val id: String,
    val jobTitle: String,
    val location: String,
    val minSalary: Int,
    val category: String,
    val experience: String,
    val frequency: String,
    val pushEnabled: Boolean = true,
    val whatsappEnabled: Boolean = true,
    val dailyUpdates: Boolean = false,
    val isActive: Boolean = true
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val relatedJobId: String? = null
)

data class AppSettingsState(
    val hasCompletedOnboarding: Boolean = false,
    val hasSelectedLanguage: Boolean = false,
    val isLoggedIn: Boolean = false,
    val hasCompletedProfileSetup: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val pushNotifications: Boolean = true,
    val whatsappAlerts: Boolean = true,
    val emailAlerts: Boolean = false,
    val dailyDigest: Boolean = true,
    val showProfileToVerifiedHr: Boolean = true,
    val hideNumberUntilApplied: Boolean = false
)
