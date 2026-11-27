package com.example.study_nest

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.data.SampleData
import com.example.study_nest.data.StorageManager
import com.example.study_nest.model.Course
import com.example.study_nest.model.Note
import com.example.study_nest.model.Reminder
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import com.example.study_nest.ui.screens.AiRevisionScreen
import com.example.study_nest.ui.screens.CoursesScreen
import com.example.study_nest.ui.screens.HomeScreen
import com.example.study_nest.ui.screens.ProgressScreen
import com.example.study_nest.ui.screens.RemindersScreen
import com.example.study_nest.ui.screens.SearchScreen
import com.example.study_nest.ui.screens.TopicDetailScreen
import com.example.study_nest.ui.theme.StudynestTheme
import com.example.study_nest.util.ReminderScheduler
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {

    private var launchTopicId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReminderScheduler.createNotificationChannel(this)
        launchTopicId = intent?.getIntExtra(ReminderScheduler.EXTRA_TOPIC_ID, 0) ?: 0

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            StudynestTheme(darkTheme = isDarkTheme) {
                StudyNestApp(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    initialNotificationTopicId = launchTopicId
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val topicId = intent.getIntExtra(ReminderScheduler.EXTRA_TOPIC_ID, 0)
        if (topicId != 0) {
            launchTopicId = topicId
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudyNest() {
    StudynestTheme {
        StudyNestApp()
    }
}

@Preview(showBackground = true)
@Composable
fun StudyNestApp(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    initialNotificationTopicId: Int = 0
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    var idCounter by remember { mutableIntStateOf(1000) }

    val courses = remember {
        mutableStateListOf<Course>().apply {
            if (isPreview) {
                addAll(SampleData.getInitialCourses())
            } else {
                addAll(StorageManager.loadCourses(context))
            }
        }
    }

    val reminders = remember {
        mutableStateListOf<Reminder>().apply {
            if (isPreview) {
                addAll(SampleData.getInitialReminders())
            } else {
                addAll(StorageManager.loadReminders(context))
            }
        }
    }

    fun persistData() {
        if (!isPreview) {
            StorageManager.saveCourses(context, courses)
            StorageManager.saveReminders(context, reminders)
        }
    }

    var selectedNavTab by remember { mutableIntStateOf(0) } // 0: Home, 1: Courses, 2: AI, 3: Reminders
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var selectedTopic by remember { mutableStateOf<Topic?>(null) }
    var selectedTopicCourse by remember { mutableStateOf<Course?>(null) }
    var selectedTopicTab by remember { mutableStateOf("mat") }

    var showSearchScreen by remember { mutableStateOf(false) }
    var showProgressScreen by remember { mutableStateOf(false) }
    var reminderTopicId by remember { mutableStateOf<Int?>(null) }

    var toastMessage by remember { mutableStateOf<String?>(null) }

    // Requirement 7: Open relevant topic when notification is tapped
    LaunchedEffect(initialNotificationTopicId) {
        if (initialNotificationTopicId != 0) {
            courses.forEach { course ->
                val matchingTopic = course.topics.find { it.id == initialNotificationTopicId }
                if (matchingTopic != null) {
                    selectedTopic = matchingTopic
                    selectedTopicCourse = course
                    selectedTopicTab = "mat"
                }
            }
        }
    }

    fun showToast(msg: String) {
        toastMessage = msg
    }

    // Auto-clear toast
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(1800.milliseconds)
            toastMessage = null
        }
    }

    Scaffold(
        bottomBar = {
            if (!showSearchScreen && !showProgressScreen && selectedTopic == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedNavTab == 0 && selectedCourse == null,
                        onClick = {
                            selectedNavTab = 0
                            selectedCourse = null
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    NavigationBarItem(
                        selected = selectedNavTab == 1 || (selectedNavTab == 0 && selectedCourse != null),
                        onClick = {
                            selectedNavTab = 1
                            selectedCourse = null
                        },
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Courses") },
                        label = { Text("Courses", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    NavigationBarItem(
                        selected = selectedNavTab == 2,
                        onClick = {
                            selectedNavTab = 2
                            selectedCourse = null
                        },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI revision") },
                        label = { Text("AI revision", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    NavigationBarItem(
                        selected = selectedNavTab == 3,
                        onClick = {
                            selectedNavTab = 3
                            selectedCourse = null
                            reminderTopicId = null
                        },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Reminders") },
                        label = { Text("Reminders", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                showSearchScreen -> {
                    SearchScreen(
                        courses = courses,
                        onBackClick = { showSearchScreen = false },
                        onResultClick = { result ->
                            showSearchScreen = false
                            val course = courses.find { it.id == result.courseId }
                            if (result.topicId != null && course != null) {
                                val topic = course.topics.find { it.id == result.topicId }
                                if (topic != null) {
                                    selectedTopic = topic
                                    selectedTopicCourse = course
                                    selectedTopicTab = result.targetTab
                                }
                            } else if (course != null) {
                                selectedCourse = course
                                selectedNavTab = 1
                            }
                        }
                    )
                }

                showProgressScreen -> {
                    ProgressScreen(
                        courses = courses,
                        onBackClick = { showProgressScreen = false },
                        onCourseClick = { course ->
                            showProgressScreen = false
                            selectedCourse = course
                            selectedNavTab = 1
                        },
                        onTopicClick = { topic, course ->
                            showProgressScreen = false
                            selectedTopic = topic
                            selectedTopicCourse = course
                            selectedTopicTab = "mat"
                        }
                    )
                }

                selectedTopic != null && selectedTopicCourse != null -> {
                    val topic = selectedTopic!!
                    val course = selectedTopicCourse!!

                    TopicDetailScreen(
                        topic = topic,
                        course = course,
                        initialTab = selectedTopicTab,
                        onBackClick = { selectedTopic = null },
                        onStatusChange = { newStatus ->
                            topic.status = newStatus
                            val updatedTopic = topic.copy()
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Status: ${newStatus.label}")
                        },
                        onSetReminderClick = {
                            selectedTopic = null
                            selectedNavTab = 3
                            reminderTopicId = topic.id
                        },
                        onEditTopic = { topicToEdit, newTitle ->
                            val oldTitle = topicToEdit.name
                            topicToEdit.name = newTitle
                            reminders.forEachIndexed { i, r ->
                                if (r.topicId == topicToEdit.id || r.topicName == oldTitle) {
                                    r.topicName = newTitle
                                    reminders[i] = r.copy()
                                }
                            }
                            val updatedTopic = topicToEdit.copy()
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Topic updated")
                        },
                        onDeleteTopic = { topicToDelete ->
                            course.topics.remove(topicToDelete)
                            val toRemove = reminders.filter { it.topicId == topicToDelete.id || it.topicName == topicToDelete.name }
                            toRemove.forEach { r ->
                                if (!isPreview) ReminderScheduler.cancelAlarm(context, r.id)
                            }
                            reminders.removeAll(toRemove)

                            selectedTopic = null
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Topic deleted")
                        },
                        onAttachMaterial = { materialName ->
                            topic.materials.add(materialName)
                            val updatedTopic = topic.copy(materials = topic.materials.toMutableList())
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Material attached")
                        },
                        onDeleteMaterial = { index ->
                            if (index in topic.materials.indices) {
                                topic.materials.removeAt(index)
                                val updatedTopic = topic.copy(materials = topic.materials.toMutableList())
                                selectedTopic = updatedTopic
                                val idx = courses.indexOf(course)
                                if (idx >= 0) courses[idx] = course.copy()
                                persistData()
                                showToast("Deleted")
                            }
                        },
                        onSaveNote = { existingNote, title, body ->
                            if (existingNote != null) {
                                existingNote.title = title
                                existingNote.body = body
                            } else {
                                topic.notes.add(Note(id = ++idCounter, title = title, body = body))
                            }
                            val updatedTopic = topic.copy(notes = topic.notes.toMutableList())
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Note saved")
                        },
                        onDeleteNote = { note ->
                            topic.notes.remove(note)
                            val updatedTopic = topic.copy(notes = topic.notes.toMutableList())
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Deleted")
                        },
                        onSaveQuestions = { newQs ->
                            topic.questions.addAll(newQs)
                            val updatedTopic = topic.copy(questions = topic.questions.toMutableList())
                            selectedTopic = updatedTopic
                            val idx = courses.indexOf(course)
                            if (idx >= 0) courses[idx] = course.copy()
                            persistData()
                            showToast("Questions saved")
                        },
                        onDeleteQuestion = { index ->
                            if (index in topic.questions.indices) {
                                topic.questions.removeAt(index)
                                val updatedTopic = topic.copy(questions = topic.questions.toMutableList())
                                selectedTopic = updatedTopic
                                val idx = courses.indexOf(course)
                                if (idx >= 0) courses[idx] = course.copy()
                                persistData()
                                showToast("Deleted")
                            }
                        }
                    )
                }

                else -> {
                    when (selectedNavTab) {
                        0 -> HomeScreen(
                            courses = courses,
                            reminders = reminders,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onToggleTheme,
                            onNavigateToCourses = {
                                selectedNavTab = 1
                                selectedCourse = null
                            },
                            onNavigateToSearch = { showSearchScreen = true },
                            onNavigateToProgress = { showProgressScreen = true },
                            onCourseClick = { course ->
                                selectedCourse = course
                                selectedNavTab = 1
                            },
                            onNewCourseClick = {
                                selectedNavTab = 1
                                selectedCourse = null
                            }
                        )

                        1 -> CoursesScreen(
                            courses = courses,
                            selectedCourse = selectedCourse,
                            onSelectCourse = { course -> selectedCourse = course },
                            onTopicClick = { topic, course ->
                                selectedTopic = topic
                                selectedTopicCourse = course
                                selectedTopicTab = "mat"
                            },
                            onAddCourse = { name, code, colorIdx ->
                                val newCourse = Course(
                                    id = ++idCounter,
                                    name = name,
                                    code = code,
                                    colorIndex = colorIdx,
                                    topics = mutableListOf()
                                )
                                courses.add(newCourse)
                                persistData()
                                showToast("Course created")
                            },
                            onEditCourse = { course, newName, newCode, newColorIdx ->
                                val oldName = course.name
                                course.name = newName
                                course.code = newCode
                                course.colorIndex = newColorIdx
                                reminders.forEachIndexed { i, r ->
                                    if (r.courseName == oldName) {
                                        r.courseName = newName
                                        reminders[i] = r.copy()
                                    }
                                }
                                val updatedCourse = course.copy()
                                val idx = courses.indexOf(course)
                                if (idx >= 0) courses[idx] = updatedCourse
                                if (selectedCourse?.id == course.id) {
                                    selectedCourse = updatedCourse
                                }
                                persistData()
                                showToast("Course updated")
                            },
                            onDeleteCourse = { course ->
                                courses.remove(course)
                                val toRemove = reminders.filter { it.courseName == course.name }
                                toRemove.forEach { r ->
                                    if (!isPreview) ReminderScheduler.cancelAlarm(context, r.id)
                                }
                                reminders.removeAll(toRemove)
                                if (selectedCourse?.id == course.id) {
                                    selectedCourse = null
                                }
                                persistData()
                                showToast("Course deleted")
                            },
                            onAddTopic = { course, topicName ->
                                val newTopic = Topic(
                                    id = ++idCounter,
                                    courseId = course.id,
                                    name = topicName,
                                    status = TopicStatus.NOT_STARTED
                                )
                                course.topics.add(newTopic)
                                val updatedCourse = course.copy(topics = course.topics.toMutableList())
                                val idx = courses.indexOf(course)
                                if (idx >= 0) courses[idx] = updatedCourse
                                if (selectedCourse?.id == course.id) {
                                    selectedCourse = updatedCourse
                                }
                                persistData()
                                showToast("Topic added")
                            }
                        )

                        2 -> AiRevisionScreen(
                            courses = courses,
                            onTopicGenerateClick = { topic, course ->
                                selectedTopic = topic
                                selectedTopicCourse = course
                                selectedTopicTab = "qs"
                            }
                        )

                        3 -> RemindersScreen(
                            reminders = reminders,
                            courses = courses,
                            initialTopicId = reminderTopicId,
                            onToggleReminder = { reminder ->
                                val targetIndex = reminders.indexOfFirst { it.id == reminder.id }
                                if (targetIndex >= 0) {
                                    val currentReminder = reminders[targetIndex]
                                    val newEnabled = !currentReminder.isEnabled
                                    val updatedReminder = currentReminder.copy(isEnabled = newEnabled)
                                    reminders[targetIndex] = updatedReminder

                                    if (!isPreview) {
                                        if (newEnabled) {
                                            val parsedTime = ReminderScheduler.parseTimeStringToMillis(updatedReminder.whenTime)
                                            val finalAlarmTime = if (parsedTime > System.currentTimeMillis()) parsedTime else System.currentTimeMillis() + 300_000L
                                            ReminderScheduler.scheduleAlarm(context, updatedReminder, finalAlarmTime)
                                            showToast("Reminder enabled 🔔")
                                        } else {
                                            ReminderScheduler.cancelAlarm(context, updatedReminder.id)
                                            showToast("Reminder disabled 🔕")
                                        }
                                    } else {
                                        showToast(if (newEnabled) "Reminder enabled 🔔" else "Reminder disabled 🔕")
                                    }
                                    persistData()
                                }
                            },
                            onDeleteReminder = { reminder ->
                                if (!isPreview) ReminderScheduler.cancelAlarm(context, reminder.id)
                                reminders.remove(reminder)
                                persistData()
                                showToast("Reminder deleted")
                            },
                            onAddReminder = { topic, course, timeStr ->
                                val newReminder = Reminder(
                                    id = ++idCounter,
                                    topicId = topic.id,
                                    topicName = topic.name,
                                    courseName = course.name,
                                    whenTime = timeStr,
                                    isEnabled = true
                                )
                                reminders.add(newReminder)
                                if (!isPreview) {
                                    val parsedTime = ReminderScheduler.parseTimeStringToMillis(timeStr)
                                    val finalAlarmTime = if (parsedTime > System.currentTimeMillis()) parsedTime else System.currentTimeMillis() + 300_000L
                                    ReminderScheduler.scheduleAlarm(context, newReminder, finalAlarmTime)
                                }
                                persistData()
                                showToast("Reminder set 🔔")
                            }
                        )
                    }
                }
            }

            // Toast overlay
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.onBackground,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = toastMessage ?: "",
                        color = MaterialTheme.colorScheme.background,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudyNestPreview() {
    StudynestTheme {
        StudyNestApp()
    }
}

@Preview(showBackground = true)
@Composable
fun StudyNestAppPreview() {
    StudynestTheme {
        StudyNestApp()
    }
}
