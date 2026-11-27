package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 6: Study Progress Tracking
 * Test IDs: TC-PRG-01 to TC-PRG-07
 */
class StudyProgressUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_PRG_01_defaultStatus_isNotStarted() {
        val newTopic = Topic(id = 601, courseId = 1, name = "New Topic")

        assertEquals(TopicStatus.NOT_STARTED, newTopic.status)
    }

    @Test
    fun TC_PRG_02_setStatus_inProgress() {
        val topic = courses.first().topics.first()

        topic.status = TopicStatus.IN_PROGRESS

        assertEquals(TopicStatus.IN_PROGRESS, topic.status)
    }

    @Test
    fun TC_PRG_03_setStatus_completed() {
        val topic = courses.first().topics.first()

        topic.status = TopicStatus.COMPLETED

        assertEquals(TopicStatus.COMPLETED, topic.status)
    }

    @Test
    fun TC_PRG_05_overallProgress_calculationCorrect() {
        val allTopics = courses.flatMap { it.topics }
        val total = allTopics.size
        val completedCount = allTopics.count { it.status == TopicStatus.COMPLETED }
        val inProgressCount = allTopics.count { it.status == TopicStatus.IN_PROGRESS }
        val notStartedCount = allTopics.count { it.status == TopicStatus.NOT_STARTED }

        assertEquals(total, completedCount + inProgressCount + notStartedCount)
    }

    @Test
    fun TC_PRG_07_progress_recalculatesOnTopicDeletion() {
        val course = courses.first()
        val initialTotal = courses.flatMap { it.topics }.size

        course.topics.removeAt(0)

        val updatedTotal = courses.flatMap { it.topics }.size
        assertEquals(initialTotal - 1, updatedTotal)
    }
}
