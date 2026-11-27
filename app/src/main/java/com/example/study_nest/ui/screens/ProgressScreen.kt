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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.model.Course
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import com.example.study_nest.ui.components.MultiSegmentProgressBar
import com.example.study_nest.ui.components.StatRingChart
import com.example.study_nest.ui.components.StatusPill
import com.example.study_nest.ui.components.TopHeaderBar

@Composable
fun ProgressScreen(
    courses: List<Course>,
    onBackClick: () -> Unit,
    onCourseClick: (Course) -> Unit,
    onTopicClick: (Topic, Course) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTopics = courses.flatMap { it.topics }
    val total = allTopics.size.coerceAtLeast(1)
    val completed = allTopics.count { it.status == TopicStatus.COMPLETED }
    val inProgress = allTopics.count { it.status == TopicStatus.IN_PROGRESS }
    val notStarted = total - completed - inProgress

    val completedFraction = completed.toFloat() / total
    val inProgressFraction = inProgress.toFloat() / total

    val needsAttentionTopics = allTopics.filter { it.status != TopicStatus.COMPLETED }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        TopHeaderBar(
            title = "Study progress",
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // Ring Chart Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatRingChart(
                            completedFraction = completedFraction,
                            inProgressFraction = inProgressFraction
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(status = TopicStatus.COMPLETED)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("$completed Completed", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(status = TopicStatus.IN_PROGRESS)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("$inProgress In progress", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(status = TopicStatus.NOT_STARTED)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("$notStarted Not started", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "By course",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Courses Progress items
            items(courses) { course ->
                val cTotal = course.topics.size.coerceAtLeast(1)
                val cCompleted = course.topics.count { it.status == TopicStatus.COMPLETED }
                val cPct = (cCompleted.toFloat() / cTotal * 100).toInt()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onCourseClick(course) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = course.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$cPct%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        MultiSegmentProgressBar(topics = course.topics)
                    }
                }
            }

            // Needs Attention section
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Needs attention",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (needsAttentionTopics.isEmpty()) {
                    Text(
                        text = "All topics completed. Great work!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }

            items(needsAttentionTopics) { topic ->
                val course = courses.find { it.id == topic.courseId }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .then(
                            if (course != null) Modifier.clickable { onTopicClick(topic, course) } else Modifier
                        ),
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
                                text = topic.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (course != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = course.name,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusPill(status = topic.status)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
