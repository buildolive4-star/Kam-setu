package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun seedMetadata_containsExpectedCategoriesAndCompanies() {
    assertEquals(15, com.example.data.JobSeedData.allCategories.size)
    assertEquals(9, com.example.data.JobSeedData.topCompanies.size)
    assertEquals(6, com.example.data.JobSeedData.preferenceShortcuts.size)
    val filters = com.example.model.JobFilters(
      location = "Bengaluru",
      workFromHomeOnly = true,
      verifiedOnly = true
    )
    assertEquals(3, filters.activeCount())
  }

  @Test
  fun userProfile_completionPercentageBounds() {
    val empty = com.example.model.UserProfile(
      fullName = "",
      mobileNumber = "",
      email = "",
      gender = "",
      dateOfBirth = "",
      currentCity = "",
      preferredJobLocation = "",
      locality = "",
      highestQualification = "",
      workExperience = "",
      skills = emptyList(),
      preferredJobCategory = "",
      expectedSalary = 0
    )
    assertEquals(0, empty.completionPercentage())

    val full = com.example.model.UserProfile(
      fullName = "Aarav Sharma",
      mobileNumber = "9876543210",
      email = "aarav@example.in",
      gender = "Male",
      dateOfBirth = "14 Aug 2001",
      currentCity = "Bengaluru",
      preferredJobLocation = "Bengaluru",
      locality = "Koramangala",
      highestQualification = "Graduate",
      workExperience = "1-3 Years",
      skills = listOf("Excel"),
      preferredJobCategory = "Back Office",
      expectedSalary = 22000
    )
    assertEquals(100, full.completionPercentage())
  }
}
