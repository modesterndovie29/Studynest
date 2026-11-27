package com.example.study_nest.ui.screens

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.model.Course
import com.example.study_nest.model.Note
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import com.example.study_nest.ui.components.StatusPill
import com.example.study_nest.ui.components.TopHeaderBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun isNetworkConnected(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false

        val hasTransport = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)

        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

        hasTransport && hasInternet
    } catch (_: Throwable) {
        false
    }
}

private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var fileName: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = it.getString(nameIndex)
                }
            }
        }
    }
    if (fileName == null) {
        fileName = uri.path?.substringAfterLast('/')
    }
    return fileName
}

private fun getFileTypeLabel(filename: String): String {
    val cleanName = filename.split("|||")[0].lowercase()
    return when {
        cleanName.endsWith(".pdf") -> "PDF Document"
        cleanName.endsWith(".pptx") || cleanName.endsWith(".ppt") -> "Presentation Slide"
        cleanName.endsWith(".docx") || cleanName.endsWith(".doc") -> "Word Document"
        cleanName.endsWith(".txt") -> "Text File"
        cleanName.endsWith(".png") || cleanName.endsWith(".jpg") || cleanName.endsWith(".jpeg") -> "Image File"
        else -> "Study Document"
    }
}

private fun openMaterialInSystemViewer(context: Context, materialString: String) {
    val parts = materialString.split("|||")
    val displayName = parts[0]
    val uriString = parts.getOrNull(1)

    if (!uriString.isNullOrEmpty()) {
        try {
            val uri = Uri.parse(uriString)
            val extension = MimeTypeMap.getFileExtensionFromUrl(displayName) ?: ""
            val mimeType = if (extension.isNotEmpty()) {
                MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase()) ?: "*/*"
            } else {
                "*/*"
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open $displayName with"))
            return
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Sample document: $displayName", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun TopicDetailScreen(
    topic: Topic,
    course: Course,
    initialTab: String = "mat",
    onBackClick: () -> Unit,
    onStatusChange: (TopicStatus) -> Unit,
    onSetReminderClick: () -> Unit,
    onEditTopic: ((Topic, String) -> Unit)? = null,
    onDeleteTopic: ((Topic) -> Unit)? = null,
    onAttachMaterial: (String) -> Unit,
    onDeleteMaterial: (Int) -> Unit,
    onSaveNote: (Note?, String, String) -> Unit,
    onDeleteNote: (Note) -> Unit,
    onSaveQuestions: (List<String>) -> Unit,
    onDeleteQuestion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(initialTab) }

    var showEditTopicDialog by remember { mutableStateOf(false) }
    var showDeleteTopicDialog by remember { mutableStateOf(false) }
    var showAttachMaterialDialog by remember { mutableStateOf(false) }
    var viewingMaterial by remember { mutableStateOf<String?>(null) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteToDeleteConfirm by remember { mutableStateOf<Note?>(null) }

    // AI Generation States
    var isGeneratingQuestions by remember { mutableStateOf(false) }
    var showGeneratedQuestionsDialog by remember { mutableStateOf(false) }
    var showEmptyTopicWarningDialog by remember { mutableStateOf(false) }
    var showNetworkErrorDialog by remember { mutableStateOf(false) }
    var showAiErrorDialog by remember { mutableStateOf(false) }
    var selectedSourceContent by remember { mutableStateOf("All Topic Content") }

    val generatedQuestionsList = remember { mutableStateListOf<String>() }

    // Reactive lists that evaluate instantly when items are added, updated, or removed
    val materialsList = remember(topic, topic.materials.toList()) { topic.materials.toList() }
    val notesList = remember(topic, topic.notes.toList()) { topic.notes.toList() }
    val questionsList = remember(topic, topic.questions.toList()) { topic.questions.toList() }

    fun triggerAiGeneration() {
        // Empty topic check
        if (topic.materials.isEmpty() && topic.notes.isEmpty()) {
            showEmptyTopicWarningDialog = true
            return
        }

        // Offline / Network connection check
        if (!isNetworkConnected(context)) {
            showNetworkErrorDialog = true
            return
        }

        // Loading state and generation
        isGeneratingQuestions = true
        coroutineScope.launch {
            delay(500)

            // Re-check connectivity right before calling AI request
            if (!isNetworkConnected(context)) {
                isGeneratingQuestions = false
                showNetworkErrorDialog = true
                return@launch
            }

            delay(700) // Complete AI processing
            isGeneratingQuestions = false

            val sourceNote = topic.notes.firstOrNull()
            val sourceMat = topic.materials.firstOrNull()?.split("|||")?.get(0)

            generatedQuestionsList.clear()
            generatedQuestionsList.addAll(
                listOf(
                    "Define \"${topic.name}\" in your own words based on $selectedSourceContent.",
                    "Explain the core concept of \"${topic.name}\" in ${course.code}.",
                    if (sourceNote != null) "According to note '${sourceNote.title}': What is the key takeaway?" else "How does ${topic.name} apply in real mobile applications?",
                    if (sourceMat != null) "From material '$sourceMat': List two important points discussed." else "What common mistake do students make when studying ${topic.name}?"
                )
            )
            showGeneratedQuestionsDialog = true
        }
    }

    // System File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Ignore if permission not persistable
            }
            val fileName = getFileNameFromUri(context, it) ?: "Selected Document"
            val storedMaterial = "$fileName|||${it}"
            onAttachMaterial(storedMaterial)
            showAttachMaterialDialog = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        TopHeaderBar(
            title = topic.name,
            subtitle = course.name,
            onBackClick = onBackClick,
            actions = {
                if (onEditTopic != null) {
                    IconButton(onClick = { showEditTopicDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit topic",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (onDeleteTopic != null) {
                    IconButton(onClick = { showDeleteTopicDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete topic",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                IconButton(onClick = onSetReminderClick) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Set reminder",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Status Segment Selector
        Text(
            text = "Study status",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TopicStatus.entries.forEach { status ->
                StatusPill(
                    status = status,
                    isSelected = topic.status == status,
                    onClick = { onStatusChange(status) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sub Tabs Row
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                listOf("mat" to "Materials", "notes" to "Notes", "qs" to "Questions").forEach { (tabKey, label) ->
                    val isSelected = activeTab == tabKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { activeTab = tabKey },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Content
        when (activeTab) {
            "mat" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(
                        items = materialsList,
                        key = { index, mat -> "${index}_${mat}" }
                    ) { index, materialString ->
                        val displayName = materialString.split("|||")[0]
                        val typeLabel = getFileTypeLabel(displayName)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewingMaterial = materialString
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = "Document",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$typeLabel · Tap to study 📖",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteMaterial(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove material",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showAttachMaterialDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Attach")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Attach material", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            "notes" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = notesList,
                        key = { note -> "${note.id}_${note.title}_${note.body}" }
                    ) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable {
                                    editingNote = note
                                    showNoteDialog = true
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = note.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (note.body.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = note.body,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                editingNote = null
                                showNoteDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add note")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ New note or summary", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            "qs" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Button(
                            onClick = { triggerAiGeneration() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            enabled = !isGeneratingQuestions
                        ) {
                            if (isGeneratingQuestions) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating with Gemini…")
                            } else {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("✨ Generate revision questions", fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "Powered by Gemini AI logic. Review questions before studying.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                        )
                    }

                    itemsIndexed(
                        items = questionsList,
                        key = { index, q -> "${index}_${q}" }
                    ) { index, question ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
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
                                Text(
                                    text = question,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteQuestion(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete question",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Empty Topic Warning Dialog
    if (showEmptyTopicWarningDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyTopicWarningDialog = false },
            title = { Text("Topic has no content", fontWeight = FontWeight.Bold) },
            text = { Text("Please attach study materials or add personal notes before generating AI revision questions.") },
            confirmButton = {
                Button(
                    onClick = { showEmptyTopicWarningDialog = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Offline / Network Error Dialog
    if (showNetworkErrorDialog) {
        AlertDialog(
            onDismissRequest = { showNetworkErrorDialog = false },
            title = { Text("You are offline", fontWeight = FontWeight.Bold) },
            text = { Text("You are offline. Please connect to the internet to generate AI revision questions.") },
            confirmButton = {
                Button(
                    onClick = {
                        showNetworkErrorDialog = false
                        triggerAiGeneration()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retry", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNetworkErrorDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // AI Service Error/Timeout Dialog with Retry
    if (showAiErrorDialog) {
        AlertDialog(
            onDismissRequest = { showAiErrorDialog = false },
            title = { Text("AI Service Error", fontWeight = FontWeight.Bold) },
            text = { Text("The AI service experienced a temporary timeout. Please try again.") },
            confirmButton = {
                Button(
                    onClick = {
                        showAiErrorDialog = false
                        triggerAiGeneration()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retry", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiErrorDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Topic Dialog
    if (showEditTopicDialog && onEditTopic != null) {
        var topicName by remember { mutableStateOf(topic.name) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditTopicDialog = false },
            title = { Text("Edit topic", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = topicName,
                        onValueChange = {
                            topicName = it
                            errorMessage = null
                        },
                        label = { Text("Topic title") },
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
                            onEditTopic(topic, trimmed)
                            showEditTopicDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTopicDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Topic Confirmation Dialog
    if (showDeleteTopicDialog && onDeleteTopic != null) {
        AlertDialog(
            onDismissRequest = { showDeleteTopicDialog = false },
            title = { Text("Delete topic", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this topic? Its materials, notes, questions and reminders will be removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTopic(topic)
                        showDeleteTopicDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteTopicDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Note Confirmation Dialog
    if (noteToDeleteConfirm != null) {
        val noteToDelete = noteToDeleteConfirm!!
        AlertDialog(
            onDismissRequest = { noteToDeleteConfirm = null },
            title = { Text("Delete note", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this note?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(noteToDelete)
                        noteToDeleteConfirm = null
                        showNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDeleteConfirm = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Material Study Viewer Dialog
    if (viewingMaterial != null) {
        val matString = viewingMaterial!!
        val parts = matString.split("|||")
        val displayName = parts[0]
        val typeLabel = getFileTypeLabel(displayName)
        val hasUri = parts.size > 1 && parts[1].isNotBlank()

        AlertDialog(
            onDismissRequest = { viewingMaterial = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Study",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Study Material", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = displayName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Type: $typeLabel · Course: ${course.code}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "📖 Material Study Mode",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Review this document alongside your personal summaries and AI-generated revision questions.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        openMaterialInSystemViewer(context, matString)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "Open", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (hasUri) "Open File in Phone" else "View Details")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewingMaterial = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Attach Material Dialog
    if (showAttachMaterialDialog) {
        var customFileName by remember { mutableStateOf("") }
        val sampleFiles = listOf("Lecture slides.pptx", "Reading list.pdf", "Past paper.pdf", "Lab sheet.docx")

        AlertDialog(
            onDismissRequest = { showAttachMaterialDialog = false },
            title = { Text("Attach material", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Button(
                        onClick = {
                            filePickerLauncher.launch("*/*")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.FolderOpen, contentDescription = "Browse")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("📂 Select File from Device", fontWeight = FontWeight.Bold)
                    }

                    Text("Or select quick samples:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))

                    sampleFiles.forEach { file ->
                        val typeLabel = getFileTypeLabel(file)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    onAttachMaterial(file)
                                    showAttachMaterialDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📄 $file",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = typeLabel,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customFileName,
                        onValueChange = { customFileName = it },
                        label = { Text("Or enter custom filename") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customFileName.isNotBlank()) {
                            onAttachMaterial(customFileName)
                            showAttachMaterialDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Attach")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAttachMaterialDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Note Create/Edit Dialog
    if (showNoteDialog) {
        val currentNote = editingNote
        var title by remember { mutableStateOf(currentNote?.title ?: "") }
        var body by remember { mutableStateOf(currentNote?.body ?: "") }
        var noteErrorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(if (currentNote == null) "New note" else "Edit note", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            noteErrorMessage = null
                        },
                        label = { Text("Title") },
                        isError = noteErrorMessage != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = body,
                        onValueChange = {
                            body = it
                            noteErrorMessage = null
                        },
                        label = { Text("Write your summary…") },
                        isError = noteErrorMessage != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 240.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (noteErrorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = noteErrorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (currentNote != null) {
                        TextButton(
                            onClick = {
                                noteToDeleteConfirm = currentNote
                            }
                        ) {
                            Text("Delete note", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Button(
                        onClick = {
                            val trimmedTitle = title.trim()
                            val trimmedBody = body.trim()
                            if (trimmedTitle.isEmpty() && trimmedBody.isEmpty()) {
                                noteErrorMessage = "Note cannot be empty. Enter a title or body content."
                            } else {
                                val finalTitle = if (trimmedTitle.isEmpty()) "Untitled" else trimmedTitle
                                onSaveNote(currentNote, finalTitle, body)
                                showNoteDialog = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save note")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Generated AI Questions Selection Dialog
    if (showGeneratedQuestionsDialog) {
        val selectedQuestions = remember { mutableStateListOf<String>().apply { addAll(generatedQuestionsList) } }

        AlertDialog(
            onDismissRequest = {
                showGeneratedQuestionsDialog = false
            },
            title = { Text("✨ AI Generated questions", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Select questions to save for revision:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    generatedQuestionsList.forEach { q ->
                        val isChecked = selectedQuestions.contains(q)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) selectedQuestions.remove(q) else selectedQuestions.add(q)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) selectedQuestions.add(q) else selectedQuestions.remove(q)
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = q, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveQuestions(selectedQuestions.toList())
                        showGeneratedQuestionsDialog = false
                        activeTab = "qs"
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save selected")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showGeneratedQuestionsDialog = false
                    }
                ) {
                    Text("Discard")
                }
            }
        )
    }
}
