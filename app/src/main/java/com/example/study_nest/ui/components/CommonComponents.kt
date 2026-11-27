package com.example.study_nest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.study_nest.model.Topic
import com.example.study_nest.model.TopicStatus
import com.example.study_nest.ui.theme.CourseColors
import com.example.study_nest.ui.theme.StatusCompletedBgDark
import com.example.study_nest.ui.theme.StatusCompletedBgLight
import com.example.study_nest.ui.theme.StatusCompletedTextDark
import com.example.study_nest.ui.theme.StatusCompletedTextLight
import com.example.study_nest.ui.theme.StatusInProgressBgDark
import com.example.study_nest.ui.theme.StatusInProgressBgLight
import com.example.study_nest.ui.theme.StatusInProgressTextDark
import com.example.study_nest.ui.theme.StatusInProgressTextLight
import com.example.study_nest.ui.theme.StatusNotStartedBgDark
import com.example.study_nest.ui.theme.StatusNotStartedBgLight
import com.example.study_nest.ui.theme.StatusNotStartedTextDark
import com.example.study_nest.ui.theme.StatusNotStartedTextLight

@Composable
fun TopHeaderBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

@Composable
fun StatusPill(
    status: TopicStatus,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f

    val (bgColor, textColor) = when (status) {
        TopicStatus.NOT_STARTED -> if (isDark) StatusNotStartedBgDark to StatusNotStartedTextDark else StatusNotStartedBgLight to StatusNotStartedTextLight
        TopicStatus.IN_PROGRESS -> if (isDark) StatusInProgressBgDark to StatusInProgressTextDark else StatusInProgressBgLight to StatusInProgressTextLight
        TopicStatus.COMPLETED -> if (isDark) StatusCompletedBgDark to StatusCompletedTextDark else StatusCompletedBgLight to StatusCompletedTextLight
    }

    val modifier = Modifier
        .clip(RoundedCornerShape(20.dp))
        .background(bgColor)
        .then(
            if (isSelected) Modifier.border(
                2.dp,
                textColor,
                RoundedCornerShape(20.dp)
            ) else Modifier
        )
        .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
        .padding(horizontal = 12.dp, vertical = 6.dp)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = status.label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CourseBadge(
    code: String,
    colorIndex: Int,
    size: Dp = 46.dp
) {
    val color = CourseColors.getOrElse(colorIndex % CourseColors.size) { CourseColors[0] }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun MultiSegmentProgressBar(
    topics: List<Topic>,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val total = topics.size.coerceAtLeast(1)
    val completedCount = topics.count { it.status == TopicStatus.COMPLETED }
    val inProgressCount = topics.count { it.status == TopicStatus.IN_PROGRESS }

    val completedFraction = completedCount.toFloat() / total
    val inProgressFraction = inProgressCount.toFloat() / total

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val completedColor = if (isDark) StatusCompletedTextDark else StatusCompletedTextLight
    val inProgressColor = if (isDark) StatusInProgressTextDark else StatusInProgressTextLight
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(9.dp))
            .background(trackColor)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (completedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(completedFraction)
                        .background(completedColor)
                )
            }
            if (inProgressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(inProgressFraction)
                        .background(inProgressColor)
                )
            }
            val remainingFraction = 1f - completedFraction - inProgressFraction
            if (remainingFraction > 0f) {
                Spacer(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(remainingFraction)
                )
            }
        }
    }
}

@Composable
fun ColorSwatchSelector(
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CourseColors.forEachIndexed { index, color ->
            val isSelected = selectedIndex == index
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onSelectIndex(index) }
            )
        }
    }
}

@Composable
fun StatRingChart(
    completedFraction: Float,
    inProgressFraction: Float,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val completedColor = if (isDark) StatusCompletedTextDark else StatusCompletedTextLight
    val inProgressColor = if (isDark) StatusInProgressTextDark else StatusInProgressTextLight
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(130.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = androidx.compose.ui.geometry.Offset(
                (size.width - diameter) / 2,
                (size.height - diameter) / 2
            )
            val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

            // Track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

            // Completed Arc
            val completedSweep = completedFraction * 360f
            if (completedSweep > 0) {
                drawArc(
                    color = completedColor,
                    startAngle = -90f,
                    sweepAngle = completedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // In progress Arc
            val inProgressSweep = inProgressFraction * 360f
            if (inProgressSweep > 0) {
                drawArc(
                    color = inProgressColor,
                    startAngle = -90f + completedSweep,
                    sweepAngle = inProgressSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(92.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "${(completedFraction * 100).toInt()}%",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
