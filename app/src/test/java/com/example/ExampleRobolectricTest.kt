package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("KaamSetu", appName)
  }

  @Test
  fun `seed jobs load cleanly with verified employers`() {
    val jobs = com.example.data.JobSeedData.loadSeedJobs()
    org.junit.Assert.assertTrue(jobs.size >= 24)
    org.junit.Assert.assertTrue(jobs.all { it.isVerified })
  }
}
