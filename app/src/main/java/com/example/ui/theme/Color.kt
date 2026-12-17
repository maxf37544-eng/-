package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.NoteColor

// Core Brand & Surface Tokens (Light)
val LightPrimary = Color(0xFF4F46E5)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE0E7FF)
val LightOnPrimaryContainer = Color(0xFF1E1B4B)

val LightBackground = Color(0xFFF4F6F9)
val LightOnBackground = Color(0xFF1E293B)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1E293B)
val LightSurfaceVariant = Color(0xFFF1F3F5)
val LightOnSurfaceVariant = Color(0xFF64748B)
val LightOutline = Color(0xFFE2E8F0)
val LightOutlineVariant = Color(0xFFCBD5E1)
val LightError = Color(0xFFEF4444)
val LightOnError = Color(0xFFFFFFFF)

// Core Brand & Surface Tokens (Dark)
val DarkPrimary = Color(0xFF6366F1)
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkPrimaryContainer = Color(0xFF312E81)
val DarkOnPrimaryContainer = Color(0xFFE0E7FF)

val DarkBackground = Color(0xFF0F172A)
val DarkOnBackground = Color(0xFFF8FAFC)
val DarkSurface = Color(0xFF1E293B)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkSurfaceVariant = Color(0xFF334155)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)
val DarkOutlineVariant = Color(0xFF475569)
val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF450A0A)

data class NoteSurfaceColors(
  val container: Color,
  val content: Color,
  val dotColor: Color,
  val border: Color,
)

fun noteColorsFor(noteColor: NoteColor, isDark: Boolean): NoteSurfaceColors =
  if (!isDark) {
    when (noteColor) {
      NoteColor.DEFAULT ->
        NoteSurfaceColors(
          container = LightSurface,
          content = LightOnSurface,
          dotColor = Color(0xFFFFFFFF),
          border = LightOutline,
        )
      NoteColor.YELLOW ->
        NoteSurfaceColors(
          container = Color(0xFFFEF9C3),
          content = Color(0xFF1E293B),
          dotColor = Color(0xFFFEF9C3),
          border = Color(0xFFFDE047).copy(alpha = 0.45f),
        )
      NoteColor.GREEN ->
        NoteSurfaceColors(
          container = Color(0xFFDCFCE7),
          content = Color(0xFF1E293B),
          dotColor = Color(0xFFDCFCE7),
          border = Color(0xFF86EFAC).copy(alpha = 0.55f),
        )
      NoteColor.BLUE ->
        NoteSurfaceColors(
          container = Color(0xFFDBEAFE),
          content = Color(0xFF1E293B),
          dotColor = Color(0xFFDBEAFE),
          border = Color(0xFF93C5FD).copy(alpha = 0.55f),
        )
      NoteColor.PURPLE ->
        NoteSurfaceColors(
          container = Color(0xFFF3E8FF),
          content = Color(0xFF1E293B),
          dotColor = Color(0xFFF3E8FF),
          border = Color(0xFFD8B4FE).copy(alpha = 0.55f),
        )
      NoteColor.PINK ->
        NoteSurfaceColors(
          container = Color(0xFFFCE7F3),
          content = Color(0xFF1E293B),
          dotColor = Color(0xFFFCE7F3),
          border = Color(0xFFF9A8D4).copy(alpha = 0.55f),
        )
    }
  } else {
    when (noteColor) {
      NoteColor.DEFAULT ->
        NoteSurfaceColors(
          container = DarkSurface,
          content = DarkOnSurface,
          dotColor = DarkSurface,
          border = DarkOutline,
        )
      NoteColor.YELLOW ->
        NoteSurfaceColors(
          container = Color(0xFF423D18),
          content = Color(0xFFFEF9C3),
          dotColor = Color(0xFFFACC15),
          border = Color(0xFF854D0E),
        )
      NoteColor.GREEN ->
        NoteSurfaceColors(
          container = Color(0xFF163B28),
          content = Color(0xFFDCFCE7),
          dotColor = Color(0xFF4ADE80),
          border = Color(0xFF166534),
        )
      NoteColor.BLUE ->
        NoteSurfaceColors(
          container = Color(0xFF172E4D),
          content = Color(0xFFDBEAFE),
          dotColor = Color(0xFF60A5FA),
          border = Color(0xFF1E40AF),
        )
      NoteColor.PURPLE ->
        NoteSurfaceColors(
          container = Color(0xFF341D4B),
          content = Color(0xFFF3E8FF),
          dotColor = Color(0xFFC084FC),
          border = Color(0xFF6B21A8),
        )
      NoteColor.PINK ->
        NoteSurfaceColors(
          container = Color(0xFF4A1936),
          content = Color(0xFFFCE7F3),
          dotColor = Color(0xFFF472B6),
          border = Color(0xFF9D174D),
        )
    }
  }
