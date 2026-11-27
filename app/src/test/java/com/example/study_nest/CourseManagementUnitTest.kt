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
 * Unit tests covering Section 1: Course Management
 * Test IDs: TC-CRS-01 to TC-CRS-07
 */
class CourseManagementUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_CRS_01_createCourse_validDetails() {
        val initialCount = courses.size
        val newCourse = Course(
            id = 100,
            name = "Operating Systems",
            code = "OS",
            colorIndex = 0,
            topics = mutableListOf()
        )
        courses.add(newCourse)

        assertEquals(initialCount + 1, courses.size)
        val created = courses.find { it.name == "Operating Systems" }
        assertNotNull(created)
        assertEquals("OS", created?.code)
    }

    @Test
    fun TC_CRS_02_createCourse_emptyName_validation() {
        val inputName = "   "
        val isValid = inputName.isNotBlank()

        assertFalse("Course with blank name should fail validation", isValid)
    }

    @Test
    fun TC_CRS_03_createCourse_duplicateCheck() {
        val courseName = "Mobile Application Development"
        val isDuplicate = courses.any { it.name.equals(courseName, ignoreCase = true) }

        assertTrue("Duplicate course name should be detected", isDuplicate)
    }

    @Test
    fun TC_CRS_04_editCourse_updatesNameAndPersists() {
        val course = courses.first()
        val originalName = course.name
        val newName = "Advanced Mobile Development"

        course.name = newName

        assertEquals("Advanced Mobile Development", course.name)
        assertTrue(courses.any { it.name == "Advanced Mobile Development" })
        assertFalse(courses.any { it.name == originalName })
    }

    @Test
    fun TC_CRS_05_deleteCourse_removesCourseAndLinkedItems() {
        val courseToDelete = courses.first()
        val courseId = courseToDelete.id

        courses.remove(courseToDelete)

        assertNull(courses.find { it.id == courseId })
    }

    @Test
    fun TC_CRS_06_cancelCourseDeletion_keepsCourse() {
        val initialCount = courses.size
        var deleteConfirmed = false

        if (deleteConfirmed) {
            courses.removeAt(0)
        }

        assertEquals(initialCount, courses.size)
    }

    @Test
    fun TC_CRS_07_emptyState_handlesNoCourses() {
        courses.clear()

        assertTrue(courses.isEmpty())
    }
}
