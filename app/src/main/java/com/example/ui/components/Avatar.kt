package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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

data class AvatarCharacter(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Color
)

val AVATAR_CHARACTERS = listOf(
    AvatarCharacter("bear", "Gấu Beats", "🎧", Color(0xFFFFB74D)),
    AvatarCharacter("cat", "Mèo Maestro", "🐱", Color(0xFF64B5F6)),
    AvatarCharacter("bunny", "Thỏ Melody", "🐰", Color(0xFFF06292)),
    AvatarCharacter("robot", "Robot Rhythm", "🤖", Color(0xFF81C784)),
    AvatarCharacter("star", "Ngôi Sao Star", "🌟", Color(0xFFFFD54F))
)

@Composable
fun AvatarItem(
    character: AvatarCharacter,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .padding(8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(character.color.copy(alpha = if (isSelected) 0.35f else 0.15f))
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape
                )
        ) {
            Text(text = character.emoji, fontSize = 32.sp)
        }
        Text(
            text = character.name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
