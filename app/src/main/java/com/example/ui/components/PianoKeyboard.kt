package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.Notes

data class PianoKey(
    val name: String,
    val solfege: String,
    val frequency: Float
)

val PIANO_KEYS = listOf(
    PianoKey("C4", "Đồ", Notes.C4),
    PianoKey("D4", "Rê", Notes.D4),
    PianoKey("E4", "Mi", Notes.E4),
    PianoKey("F4", "Pha", Notes.F4),
    PianoKey("G4", "Sol", Notes.G4),
    PianoKey("A4", "La", Notes.A4),
    PianoKey("B4", "Si", Notes.B4),
    PianoKey("C5", "Đố", Notes.C5)
)

@Composable
fun PianoKeyboard(
    currentFrequency: Float,
    onKeyClick: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top
    ) {
        PIANO_KEYS.forEach { key ->
            val isHighlighted = Math.abs(currentFrequency - key.frequency) < 15f
            
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .width(36.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .background(
                        if (isHighlighted) MaterialTheme.colorScheme.tertiaryContainer
                        else Color.White
                    )
                    .border(
                        width = if (isHighlighted) 2.5.dp else 1.dp,
                        color = if (isHighlighted) MaterialTheme.colorScheme.primary else Color.LightGray,
                        shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                    )
                    .clickable { onKeyClick(key.frequency) },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = key.solfege,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isHighlighted) MaterialTheme.colorScheme.onTertiaryContainer else Color.DarkGray
                    )
                    Text(
                        text = key.name,
                        fontSize = 9.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
