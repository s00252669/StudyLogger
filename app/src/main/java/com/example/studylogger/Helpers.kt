package com.example.studylogger

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val modules = listOf("Mobile Apps", "Maths 3", "Databases", "Other")

fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatMinutes(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "$minutes min"
}

fun minutesThisWeek(sessions: List<StudySession>): Int {
    val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
    return sessions.filter { it.date >= sevenDaysAgo }.sumOf { it.minutes }
}

@Composable
fun SessionPhoto(photoPath: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(photoPath) {
        if (photoPath == null) {
            null
        } else {
            val options = BitmapFactory.Options()
            options.inSampleSize = 4
            BitmapFactory.decodeFile(photoPath, options)?.asImageBitmap()
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Photo of notes",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "No photo", style = MaterialTheme.typography.bodySmall)
        }
    }
}