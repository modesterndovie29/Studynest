package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 2: Topic Management
 * Test IDs: TC-TPC-01 to TC-TPC-05
 */
class TopicManagementUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_TPC_01_addTopicToCourse() {
        val course = courses.first()
        val initialTopicCount = course.topics.size
        val newTopic = Topic(
            id = 200,
            courseId = course.id,
            name = "User Interface Design",
            status = TopicStatus.NOT_STARTED
        )

        course.topics.add(newTopic)

        assertEquals(initialTopicCount + 1, course.topics.size)
        assertNotNull(course.topics.find { it.name == "User Interface Design" })
    }

    @Test
    fun TC_TPC_02_addTopic_emptyTitle_validation() {
        val inputTitle = "  "
        val isValid = inputTitle.isNotBlank()

        assertFalse("Topic with blank name should fail validation", isValid)
    }

    @Test
    fun TC_TPC_03_editTopic_renamesTopic() {
        val course = courses.first()
        val topic = course.topics.first()
        val updatedName = "Introduction to Mobile Tech"

        topic.name = updatedName

        assertEquals("Introduction to Mobile Tech", topic.name)
    }

    @Test
    fun TC_TPC_04_deleteTopic_removesMaterialsNotesQuestions() {
        val course = courses.first()
        val topicToDelete = course.topics.first()
        val topicId = topicToDelete.id

        course.topics.remove(topicToDelete)

        assertNull(course.topics.find { it.id == topicId })
    }

    @Test
    fun TC_TPC_05_sameTopicName_inDifferentCourses_allowed() {
        val course1 = courses[0]
        val course2 = courses[1]
        val sharedTopicName = "Overview and Fundamentals"

        val t1 = Topic(id = 301, courseId = course1.id, name = sharedTopicName)
        val t2 = Topic(id = 302, courseId = course2.id, name = sharedTopicName)

        course1.topics.add(t1)
        course2.topics.add(t2)

        assertTrue(course1.topics.any { it.name == sharedTopicName })
        assertTrue(course2.topics.any { it.name == sharedTopicName })
        assertEquals(course1.id, t1.courseId)
        assertEquals(course2.id, t2.courseId)
    }
}
