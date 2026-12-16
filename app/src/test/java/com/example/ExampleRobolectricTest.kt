package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MoshiDatabase
import com.example.data.MoshiRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun testAppNameIsMoshi() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MOSHI", appName)
    }

    @Test
    fun testDatabasePrepopulationAndProjectCreation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = MoshiDatabase.getDatabase(context)
        MoshiDatabase.prepopulate(db)

        val repo = MoshiRepository(db)
        val projects = repo.getProjectsFlow().first()
        assertTrue("Expected prepopulated projects", projects.isNotEmpty())

        val newProject = repo.createNewProject("Test Motion Project", "16:9", 10)
        assertEquals("Test Motion Project", newProject.name)
        assertEquals(10, newProject.durationSeconds)
    }
}
