package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import com.example.study_nest.model.Note
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 4: Personal Notes and Summaries
 * Test IDs: TC-NOT-01 to TC-NOT-07
 */
class PersonalNotesUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_NOT_01_createNote() {
        val topic = courses.first().topics.first()
        val newNote = Note(
            id = 401,
            title = "Android Architecture",
            body = "Android uses MVVM architecture separating UI, ViewModel, and Repository."
        )

        topic.notes.add(newNote)

        val savedNote = topic.notes.find { it.id == 401 }
        assertNotNull(savedNote)
        assertEquals("Android Architecture", savedNote?.title)
    }

    @Test
    fun TC_NOT_02_createSummary() {
        val topic = courses.first().topics.first()
        val summaryNote = Note(
            id = 402,
            title = "Key Summary",
            body = "Summary of main concepts for mobile development."
        )

        topic.notes.add(summaryNote)

        assertTrue(topic.notes.any { it.title == "Key Summary" })
    }

    @Test
    fun TC_NOT_03_emptyNote_validation() {
        val titleInput = "  "
        val bodyInput = "   "
        val isValid = titleInput.isNotBlank() || bodyInput.isNotBlank()

        assertFalse("Blank note should fail validation", isValid)
    }

    @Test
    fun TC_NOT_04_editNote() {
        val topic = courses.first().topics.first()
        val note = topic.notes.first()

        note.title = "Updated Title"
        note.body = "Updated Body Content"

        assertEquals("Updated Title", note.title)
        assertEquals("Updated Body Content", note.body)
    }

    @Test
    fun TC_NOT_05_deleteNote() {
        val topic = courses.first().topics.first()
        val noteToDelete = topic.notes.first()

        topic.notes.remove(noteToDelete)

        assertFalse(topic.notes.contains(noteToDelete))
    }

    @Test
    fun TC_NOT_06_veryLongNote_handledWithoutTruncation() {
        val topic = courses.first().topics.first()
        val longBody = "A".repeat(10000)
        val longNote = Note(id = 403, title = "Long Note", body = longBody)

        topic.notes.add(longNote)

        val retrieved = topic.notes.find { it.id == 403 }
        assertEquals(10000, retrieved?.body?.length)
    }

    @Test
    fun TC_NOT_07_specialCharacters_savedAndRetained() {
        val topic = courses.first().topics.first()
        val specialText = "Special symbols: !@#$%^&*()_+-=[]{}|;':\",./<>? 🚀📱"
        val specialNote = Note(id = 404, title = "Special Chars", body = specialText)

        topic.notes.add(specialNote)

        val retrieved = topic.notes.find { it.id == 404 }
        assertEquals(specialText, retrieved?.body)
    }
}
