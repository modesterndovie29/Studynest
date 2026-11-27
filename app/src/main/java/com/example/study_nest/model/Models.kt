package com.example.study_nest.model

enum class TopicStatus(val code: Int, val label: String) {
    NOT_STARTED(0, "Not started"),
    IN_PROGRESS(1, "In progress"),
    COMPLETED(2, "Completed")
}

data class Note(
    val id: Int,
    var title: String,
    var body: String
)

data class Topic(
    val id: Int,
    val courseId: Int,
    var name: String,
    var status: TopicStatus = TopicStatus.NOT_STARTED,
    val materials: MutableList<String> = mutableListOf(),
    val notes: MutableList<Note> = mutableListOf(),
    val questions: MutableList<String> = mutableListOf()
)

data class Course(
    val id: Int,
    var name: String,
    var code: String,
    var colorIndex: Int = 0,
    val topics: MutableList<Topic> = mutableListOf()
)

data class Reminder(
    val id: Int,
    val topicId: Int,
    var topicName: String,
    var courseName: String,
    val whenTime: String,
    var isEnabled: Boolean = true
)

data class SearchResult(
    val typeLabel: String, // Course, Topic, Material, Note, Question
    val title: String,
    val subtitle: String?,
    val courseId: Int,
    val topicId: Int? = null,
    val targetTab: String = "mat" // mat, notes, qs
)
