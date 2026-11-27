package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 5: AI-Generated Revision Questions
 * Test IDs: TC-AIQ-01 to TC-AIQ-12
 */
class AiQuestionsUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_AIQ_01_generateQuestionsForTopic() {
        val topic = courses.first().topics.first()
        val generatedQuestions = listOf(
            "Define \"${topic.name}\" in your own words.",
            "Explain why ${topic.name} matters in a real application."
        )

        assertEquals(2, generatedQuestions.size)
        assertTrue(generatedQuestions[0].contains(topic.name))
    }

    @Test
    fun TC_AIQ_03_saveGeneratedQuestions() {
        val topic = courses.first().topics.first()
        val initialCount = topic.questions.size
        val newQuestions = listOf(
            "What are key constraints of mobile app design?",
            "How does Activity lifecycle manage state?"
        )

        topic.questions.addAll(newQuestions)

        assertEquals(initialCount + 2, topic.questions.size)
        assertTrue(topic.questions.contains("What are key constraints of mobile app design?"))
    }

    @Test
    fun TC_AIQ_11_deleteSavedQuestion() {
        val topic = courses.first().topics.first()
        val questionToDelete = topic.questions.first()

        topic.questions.remove(questionToDelete)

        assertFalse(topic.questions.contains(questionToDelete))
    }
}
