package com.example.study_nest

import com.example.study_nest.data.SampleData
import com.example.study_nest.model.Course
import com.example.study_nest.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests covering Section 8: Search
 * Test IDs: TC-SRC-01 to TC-SRC-07
 */
class SearchUnitTest {

    private lateinit var courses: MutableList<Course>

    @Before
    fun setUp() {
        courses = SampleData.getInitialCourses().toMutableList()
    }

    private fun performSearch(query: String): List<SearchResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()

        val list = mutableListOf<SearchResult>()
        courses.forEach { course ->
            if (course.name.lowercase().contains(q)) {
                list.add(
                    SearchResult(
                        typeLabel = "Course",
                        title = course.name,
                        subtitle = "${course.topics.size} topics",
                        courseId = course.id
                    )
                )
            }
            course.topics.forEach { topic ->
                if (topic.name.lowercase().contains(q)) {
                    list.add(
                        SearchResult(
                            typeLabel = "Topic",
                            title = topic.name,
                            subtitle = "in ${course.name}",
                            courseId = course.id,
                            topicId = topic.id
                        )
                    )
                }
                topic.materials.filter { it.lowercase().contains(q) }.forEach { m ->
                    list.add(
                        SearchResult(
                            typeLabel = "Material",
                            title = m,
                            subtitle = "in ${topic.name}",
                            courseId = course.id,
                            topicId = topic.id
                        )
                    )
                }
                topic.notes.filter { (it.title + it.body).lowercase().contains(q) }.forEach { n ->
                    list.add(
                        SearchResult(
                            typeLabel = "Note",
                            title = n.title,
                            subtitle = "in ${topic.name}",
                            courseId = course.id,
                            topicId = topic.id
                        )
                    )
                }
                topic.questions.filter { it.lowercase().contains(q) }.forEach { question ->
                    list.add(
                        SearchResult(
                            typeLabel = "Question",
                            title = question,
                            subtitle = "in ${topic.name}",
                            courseId = course.id,
                            topicId = topic.id
                        )
                    )
                }
            }
        }
        return list
    }

    @Test
    fun TC_SRC_01_searchCourse_returnsMatchingCourses() {
        val results = performSearch("Mobile")

        assertTrue(results.any { it.typeLabel == "Course" && it.title.contains("Mobile") })
    }

    @Test
    fun TC_SRC_02_searchTopic_returnsMatchingTopics() {
        val results = performSearch("Introduction")

        assertTrue(results.any { it.typeLabel == "Topic" && it.title.contains("Introduction") })
    }

    @Test
    fun TC_SRC_03_searchNoteOrMaterial_returnsMatchingItems() {
        val results = performSearch("slides")

        assertTrue(results.any { it.typeLabel == "Material" && it.title.contains("slides") })
    }

    @Test
    fun TC_SRC_04_search_noResults_returnsEmptyList() {
        val results = performSearch("xyzabc123")

        assertTrue(results.isEmpty())
    }

    @Test
    fun TC_SRC_05_search_caseInsensitive() {
        val lowerResults = performSearch("mobile")
        val upperResults = performSearch("MOBILE")

        assertEquals(lowerResults.size, upperResults.size)
    }

    @Test
    fun TC_SRC_06_search_emptyQuery_returnsEmpty() {
        val results = performSearch("   ")

        assertTrue(results.isEmpty())
    }

    @Test
    fun TC_SRC_07_search_afterEditOrDelete_matchesNewOnly() {
        val course = courses.first()
        val oldName = course.name
        course.name = "Distributed Computing"

        val oldResults = performSearch(oldName)
        val newResults = performSearch("Distributed")

        assertFalse(oldResults.any { it.typeLabel == "Course" && it.title == oldName })
        assertTrue(newResults.any { it.typeLabel == "Course" && it.title == "Distributed Computing" })
    }
}
