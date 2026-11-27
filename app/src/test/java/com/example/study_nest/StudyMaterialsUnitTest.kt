package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 3: Study Materials
 * Test IDs: TC-MAT-01 to TC-MAT-07
 */
class StudyMaterialsUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    @Test
    fun TC_MAT_01_attachPdfToTopic() {
        val topic = courses.first().topics.first()
        val pdfName = "Course Syllabus.pdf"

        topic.materials.add(pdfName)

        assertTrue(topic.materials.contains("Course Syllabus.pdf"))
    }

    @Test
    fun TC_MAT_02_attachPresentationOrTextFile() {
        val topic = courses.first().topics.first()
        val pptxName = "Lecture 2 Slides.pptx"
        val docxName = "Assignment Guidelines.docx"

        topic.materials.add(pptxName)
        topic.materials.add(docxName)

        assertTrue(topic.materials.contains("Lecture 2 Slides.pptx"))
        assertTrue(topic.materials.contains("Assignment Guidelines.docx"))
    }

    @Test
    fun TC_MAT_05_deleteMaterial() {
        val topic = courses.first().topics.first()
        val materialToRemove = topic.materials.first()

        topic.materials.remove(materialToRemove)

        assertFalse(topic.materials.contains(materialToRemove))
    }

    @Test
    fun TC_MAT_07_materialsScopedToCorrectTopic() {
        val topic1 = courses[0].topics[0]
        val topic2 = courses[0].topics[1]

        topic1.materials.add("Topic1_Doc.pdf")
        topic2.materials.add("Topic2_Doc.pdf")

        assertTrue(topic1.materials.contains("Topic1_Doc.pdf"))
        assertFalse(topic1.materials.contains("Topic2_Doc.pdf"))

        assertTrue(topic2.materials.contains("Topic2_Doc.pdf"))
        assertFalse(topic2.materials.contains("Topic1_Doc.pdf"))
    }
}
