package com.example.study_nest.data

import com.example.study_nest.model.Course
import com.example.study_nest.model.Note
import com.example.study_nest.model.Reminder
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus

object SampleData {
    fun getInitialCourses(): List<Course> {
        return listOf(
            Course(
                id = 1,
                name = "Mobile Application Development",
                code = "MAD",
                colorIndex = 0,
                topics = mutableListOf(
                    Topic(
                        id = 11,
                        courseId = 1,
                        name = "Introduction to Mobile Applications",
                        status = TopicStatus.COMPLETED,
                        materials = mutableListOf("Lecture 1 slides.pdf", "Android overview.pdf"),
                        notes = mutableListOf(
                            Note(
                                id = 101,
                                title = "Native vs cross-platform",
                                body = "Native apps use the platform SDK; cross-platform tools share one codebase across Android and iOS."
                            )
                        ),
                        questions = mutableListOf(
                            "What is the difference between a native app and a hybrid app?",
                            "List three constraints that shape mobile app design."
                        )
                    ),
                    Topic(
                        id = 12,
                        courseId = 1,
                        name = "Mobility",
                        status = TopicStatus.IN_PROGRESS,
                        materials = mutableListOf("Mobility notes.docx"),
                        notes = mutableListOf(),
                        questions = mutableListOf()
                    ),
                    Topic(
                        id = 13,
                        courseId = 1,
                        name = "Activity lifecycle",
                        status = TopicStatus.NOT_STARTED,
                        materials = mutableListOf(),
                        notes = mutableListOf(),
                        questions = mutableListOf()
                    )
                )
            ),
            Course(
                id = 2,
                name = "Database Systems",
                code = "DBS",
                colorIndex = 1,
                topics = mutableListOf(
                    Topic(
                        id = 21,
                        courseId = 2,
                        name = "Relational model",
                        status = TopicStatus.COMPLETED,
                        materials = mutableListOf("ER diagrams.pdf"),
                        notes = mutableListOf(),
                        questions = mutableListOf()
                    ),
                    Topic(
                        id = 22,
                        courseId = 2,
                        name = "Normalisation",
                        status = TopicStatus.IN_PROGRESS,
                        materials = mutableListOf("Lecture 4.pptx"),
                        notes = mutableListOf(),
                        questions = mutableListOf()
                    )
                )
            ),
            Course(
                id = 3,
                name = "Computer Networks",
                code = "CNW",
                colorIndex = 2,
                topics = mutableListOf(
                    Topic(
                        id = 31,
                        courseId = 3,
                        name = "OSI model",
                        status = TopicStatus.NOT_STARTED,
                        materials = mutableListOf(),
                        notes = mutableListOf(),
                        questions = mutableListOf()
                    )
                )
            )
        )
    }

    fun getInitialReminders(): List<Reminder> {
        return listOf(
            Reminder(
                id = 1,
                topicId = 12,
                topicName = "Mobility",
                courseName = "Mobile Application Development",
                whenTime = "Today, 6:00 PM",
                isEnabled = true
            ),
            Reminder(
                id = 2,
                topicId = 22,
                topicName = "Normalisation",
                courseName = "Database Systems",
                whenTime = "Thu, 8:00 AM",
                isEnabled = true
            )
        )
    }
}
