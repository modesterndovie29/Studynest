package com.example.study_nest.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.model.Course
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import com.example.study_nest.ui.components.ColorSwatchSelector
import com.example.study_nest.ui.components.CourseBadge
import com.example.study_nest.ui.components.MultiSegmentProgressBar
import com.example.study_nest.ui.components.StatusPill
import com.example.study_nest.ui.components.TopHeaderBar

@Composable
fun CoursesScreen(
    courses: List<Course>,
    selectedCourse: Course?,
    onSelectCourse: (Course?) -> Unit,
    onTopicClick: (Topic, Course) -> Unit,
    onAddCourse: (String, String, Int) -> Unit,
    onEditCourse: (Course, String, String, Int) -> Unit,
    onDeleteCourse: (Course) -> Unit,
    onAddTopic: (Course, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var showEditCourseDialog by remember { mutableStateOf(false) }
    var showDeleteCourseDialog by remember { mutableStateOf(false) }
    var showAddTopicDialog by remember { mutableStateOf(false) }

    if (selectedCourse == null) {
        // Course List View
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            TopHeaderBar(
                title = "Courses",
                actions = {
                    IconButton(onClick = { showAddCourseDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New course",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (courses.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📚 No courses yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap + New course to create one and start organizing your study materials.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(courses) { course ->
                        val cTotal = course.topics.size
                        val cCompleted = course.topics.count { it.status == TopicStatus.COMPLETED }
                        val cPct = if (cTotal > 0) (cCompleted * 100) / cTotal else 0

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable { onSelectCourse(course) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CourseBadge(code = course.code, colorIndex = course.colorIndex)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = course.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$cPct%",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "$cCompleted of $cTotal topics completed",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    MultiSegmentProgressBar(topics = course.topics)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Course Detail View
        val cTotal = selectedCourse.topics.size
        val cCompleted = selectedCourse.topics.count { it.status == TopicStatus.COMPLETED }
        val cPct = if (cTotal > 0) (cCompleted * 100) / cTotal else 0

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            TopHeaderBar(
                title = selectedCourse.name,
                subtitle = "$cPct% completed · $cCompleted of $cTotal topics done",
                onBackClick = { onSelectCourse(null) },
                actions = {
                    IconButton(onClick = { showEditCourseDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit course",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = { showDeleteCourseDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete course",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            MultiSegmentProgressBar(topics = selectedCourse.topics, height = 8.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Topics",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Button(
                    onClick = { showAddTopicDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add topic",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add topic", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedCourse.topics.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No topics yet. Add the first topic for this course.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(selectedCourse.topics) { topic ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable { onTopicClick(topic, selectedCourse) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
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
                                        text = topic.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${topic.materials.size} materials · ${topic.notes.size} notes · ${topic.questions.size} questions",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusPill(status = topic.status)
                            }
                        }
                    }
                }
            }
        }
    }

    // New Course Dialog
    if (showAddCourseDialog) {
        var courseName by remember { mutableStateOf("") }
        var courseCode by remember { mutableStateOf("") }
        var selectedColorIndex by remember { mutableIntStateOf(0) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddCourseDialog = false },
            title = { Text("New course", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = {
                            courseName = it
                            errorMessage = null
                        },
                        label = { Text("Course name, e.g. Operating Systems") },
                        isError = errorMessage != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { if (it.length <= 4) courseCode = it.uppercase() },
                        label = { Text("Short code, e.g. OS") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Choose color:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorSwatchSelector(
                        selectedIndex = selectedColorIndex,
                        onSelectIndex = { selectedColorIndex = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = courseName.trim()
                        when {
                            trimmedName.isEmpty() -> {
                                errorMessage = "Course name cannot be empty"
                            }
                            courses.any { it.name.equals(trimmedName, ignoreCase = true) } -> {
                                errorMessage = "A course with this name already exists"
                            }
                            else -> {
                                val code = if (courseCode.isNotBlank()) courseCode else trimmedName.take(3).uppercase()
                                onAddCourse(trimmedName, code, selectedColorIndex)
                                showAddCourseDialog = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Create course")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCourseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Course Dialog
    if (showEditCourseDialog && selectedCourse != null) {
        var courseName by remember { mutableStateOf(selectedCourse.name) }
        var courseCode by remember { mutableStateOf(selectedCourse.code) }
        var selectedColorIndex by remember { mutableIntStateOf(selectedCourse.colorIndex) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditCourseDialog = false },
            title = { Text("Edit course", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = {
                            courseName = it
                            errorMessage = null
                        },
                        label = { Text("Course name") },
                        isError = errorMessage != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { if (it.length <= 4) courseCode = it.uppercase() },
                        label = { Text("Short code") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Choose color:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorSwatchSelector(
                        selectedIndex = selectedColorIndex,
                        onSelectIndex = { selectedColorIndex = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = courseName.trim()
                        val isDuplicate = courses.any {
                            it.id != selectedCourse.id && it.name.equals(trimmedName, ignoreCase = true)
                        }

                        when {
                            trimmedName.isEmpty() -> {
                                errorMessage = "Course name cannot be empty"
                            }
                            isDuplicate -> {
                                errorMessage = "A course with this name already exists"
                            }
                            else -> {
                                val code = if (courseCode.isNotBlank()) courseCode else trimmedName.take(3).uppercase()
                                onEditCourse(selectedCourse, trimmedName, code, selectedColorIndex)
                                showEditCourseDialog = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditCourseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Course Confirmation Dialog
    if (showDeleteCourseDialog && selectedCourse != null) {
        AlertDialog(
            onDismissRequest = { showDeleteCourseDialog = false },
            title = { Text("Delete course", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this course? Its topics, materials, notes, questions and reminders will be removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCourse(selectedCourse)
                        showDeleteCourseDialog = false
                        onSelectCourse(null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCourseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Topic Dialog
    if (showAddTopicDialog && selectedCourse != null) {
        var topicName by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddTopicDialog = false },
            title = { Text("Add topic", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = topicName,
                        onValueChange = {
                            topicName = it
                            errorMessage = null
                        },
                        label = { Text("Topic name") },
                        isError = errorMessage != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = topicName.trim()
                        if (trimmed.isEmpty()) {
                            errorMessage = "Topic name cannot be empty"
                        } else {
                            onAddTopic(selectedCourse, trimmed)
                            showAddTopicDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add topic")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTopicDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
