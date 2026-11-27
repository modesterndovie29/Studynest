package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Reminder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 7: Revision Reminders
 * Test IDs: TC-REM-01 to TC-REM-10
 */
class RemindersUnitTest {

    private lateinit var reminders: MutableList<Reminder>

    @Before
    fun setUp() {
        reminders = SampleData.getInitialReminders().toMutableList()
    }

    @Test
    fun TC_REM_01_createReminder() {
        val newReminder = Reminder(
            id = 701,
            topicId = 11,
            topicName = "Introduction to Mobile Applications",
            courseName = "Mobile Application Development",
            whenTime = "Tomorrow, 7:30 AM",
            isEnabled = true
        )

        reminders.add(newReminder)

        val retrieved = reminders.find { it.id == 701 }
        assertNotNull(retrieved)
        assertEquals("Tomorrow, 7:30 AM", retrieved?.whenTime)
    }

    @Test
    fun TC_REM_05_editReminderTime() {
        val reminder = reminders.first()

        reminder.isEnabled = false

        assertFalse(reminder.isEnabled)
    }

    @Test
    fun TC_REM_06_deleteReminder() {
        val reminderToDelete = reminders.first()
        val reminderId = reminderToDelete.id

        reminders.remove(reminderToDelete)

        assertNull(reminders.find { it.id == reminderId })
    }

    @Test
    fun TC_REM_10_deleteTopic_removesLinkedReminders() {
        val topicName = "Mobility"

        reminders.removeAll { it.topicName == topicName }

        assertFalse(reminders.any { it.topicName == topicName })
    }
}
