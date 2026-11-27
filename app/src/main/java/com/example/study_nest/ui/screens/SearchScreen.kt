package com.example.study_nest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.model.Course
import com.example.study_nest.model.SearchResult
import com.example.study_nest.ui.components.TopHeaderBar

@Composable
fun TypeBadge(label: String) {
    val (bgColor, textColor) = when (label) {
        "Course" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        "Topic" -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
        "Note" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        "Material" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SearchScreen(
    courses: List<Course>,
    onBackClick: () -> Unit,
    onResultClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val results = remember(searchQuery, courses) {
        val query = searchQuery.trim().lowercase()
        if (query.isEmpty()) return@remember emptyList()

        val list = mutableListOf<SearchResult>()
        courses.forEach { course ->
            // Requirement 2: Search for courses with partial keyword matching
            if (course.name.lowercase().contains(query)) {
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
                // Requirement 3: Search for topics and display associated course
                if (topic.name.lowercase().contains(query)) {
                    list.add(
                        SearchResult(
                            typeLabel = "Topic",
                            title = topic.name,
                            subtitle = "in ${course.name}",
                            courseId = course.id,
                            topicId = topic.id,
                            targetTab = "mat"
                        )
                    )
                }
                // Requirement 4: Search for materials
                topic.materials.filter { it.lowercase().contains(query) }.forEach { material ->
                    val cleanName = material.split("|||")[0]
                    list.add(
                        SearchResult(
                            typeLabel = "Material",
                            title = cleanName,
                            subtitle = "in ${topic.name} (${course.code})",
                            courseId = course.id,
                            topicId = topic.id,
                            targetTab = "mat"
                        )
                    )
                }
                // Requirement 4: Search for personal notes
                topic.notes.filter { (it.title + " " + it.body).lowercase().contains(query) }.forEach { note ->
                    list.add(
                        SearchResult(
                            typeLabel = "Note",
                            title = note.title,
                            subtitle = "in ${topic.name} (${course.code})",
                            courseId = course.id,
                            topicId = topic.id,
                            targetTab = "notes"
                        )
                    )
                }
                // Search for saved revision questions
                topic.questions.filter { it.lowercase().contains(query) }.forEach { q ->
                    list.add(
                        SearchResult(
                            typeLabel = "Question",
                            title = q,
                            subtitle = "in ${topic.name} (${course.code})",
                            courseId = course.id,
                            topicId = topic.id,
                            targetTab = "qs"
                        )
                    )
                }
            }
        }
        list
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        TopHeaderBar(
            title = "Search",
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Requirement 1 & 6 & 7: Search Input with clear hint, leading icon, and clear button
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search courses, topics, notes and materials") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Requirement 7: Empty Query State
        if (searchQuery.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔍 Search everything you’ve saved",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Type keywords to search across courses, topics, materials and notes.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Requirement 5: No Results State
        else if (results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No results found for “${searchQuery.trim()}”",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try a different keyword or check spelling.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Search Results List
        else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(results) { res ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onResultClick(res) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = res.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (res.subtitle != null) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = res.subtitle,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TypeBadge(label = res.typeLabel)
                        }
                    }
                }
            }
        }
    }
}
