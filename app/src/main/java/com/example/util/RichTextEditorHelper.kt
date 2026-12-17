package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration

data class EditorStyleFlags(
  val bold: Boolean = false,
  val italic: Boolean = false,
  val underline: Boolean = false,
)

object RichTextEditorHelper {

  private val orderedPrefixRegex = Regex("""^(\d+)\.\s""")

  fun activeStylesAtCursor(
    annotated: AnnotatedString,
    selection: TextRange,
  ): EditorStyleFlags {
    val text = annotated.text
    if (text.isEmpty()) return EditorStyleFlags()
    val probeIdx =
      if (selection.collapsed) {
        (selection.start - 1).coerceIn(0, text.lastIndex)
      } else {
        selection.min.coerceIn(0, text.lastIndex)
      }
    val spans = annotated.spanStyles.filter { it.start <= probeIdx && it.end > probeIdx }
    return EditorStyleFlags(
      bold = spans.any { (it.item.fontWeight?.weight ?: 0) >= FontWeight.Bold.weight },
      italic = spans.any { it.item.fontStyle == FontStyle.Italic },
      underline =
        spans.any { it.item.textDecoration?.contains(TextDecoration.Underline) == true },
    )
  }

  fun toggleStyleOnSelection(
    value: TextFieldValue,
    styleKind: StyleKind,
    currentFlags: EditorStyleFlags,
  ): Pair<TextFieldValue, EditorStyleFlags> {
    val selection = value.selection
    if (selection.collapsed) {
      val updatedFlags =
        when (styleKind) {
          StyleKind.BOLD -> currentFlags.copy(bold = !currentFlags.bold)
          StyleKind.ITALIC -> currentFlags.copy(italic = !currentFlags.italic)
          StyleKind.UNDERLINE -> currentFlags.copy(underline = !currentFlags.underline)
        }
      return value to updatedFlags
    }

    val start = selection.min
    val end = selection.max
    val annotated = value.annotatedString
    val currentlyHas = hasStyleInRange(annotated, start, end, styleKind)

    val builder = AnnotatedString.Builder(annotated.text)
    annotated.spanStyles.forEach { span ->
      val overlaps = span.start < end && span.end > start
      if (!overlaps) {
        builder.addStyle(span.item, span.start, span.end)
      } else {
        if (span.start < start) {
          builder.addStyle(span.item, span.start, start)
        }
        if (span.end > end) {
          builder.addStyle(span.item, end, span.end)
        }
        val adjusted = removeOrKeepStyle(span.item, styleKind, remove = currentlyHas)
        if (adjusted != null) {
          builder.addStyle(adjusted, maxOf(span.start, start), minOf(span.end, end))
        }
      }
    }

    if (!currentlyHas) {
      val addSpan =
        when (styleKind) {
          StyleKind.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
          StyleKind.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
          StyleKind.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
        }
      builder.addStyle(addSpan, start, end)
    }

    val newAnnotated = builder.toAnnotatedString()
    val newFlags = activeStylesAtCursor(newAnnotated, selection)
    return value.copy(annotatedString = newAnnotated) to newFlags
  }

  fun applyTypingAndListContinuation(
    oldValue: TextFieldValue,
    newValue: TextFieldValue,
    activeFlags: EditorStyleFlags,
  ): Pair<TextFieldValue, EditorStyleFlags> {
    val oldText = oldValue.text
    val newText = newValue.text

    // Check if text didn't change (cursor/selection move only)
    if (oldText == newText) {
      val flags = activeStylesAtCursor(newValue.annotatedString, newValue.selection)
      return newValue to flags
    }

    // Preserve existing spans across the edit
    val mergedAnnotated =
      mergeSpansAcrossEdit(
        oldAnnotated = oldValue.annotatedString,
        newText = newText,
        activeFlags = activeFlags,
      )

    // Check for single newline insertion to continue or exit bullet/numbered lists
    val insertedCount = newText.length - oldText.length
    val cursor = newValue.selection.start
    if (insertedCount == 1 && cursor > 0 && newText[cursor - 1] == '\n') {
      val prevLineEnd = cursor - 1
      val prevLineStart =
        newText.lastIndexOf('\n', startIndex = (prevLineEnd - 1).coerceAtLeast(0)).let { idx ->
          if (idx == -1 || idx >= prevLineEnd) 0 else idx + 1
        }
      val prevLine = newText.substring(prevLineStart, prevLineEnd)

      if (prevLine == "• ") {
        // Empty bullet line -> remove bullet & newline
        val modified = removeRange(mergedAnnotated, prevLineStart, cursor)
        return TextFieldValue(
          annotatedString = modified,
          selection = TextRange(prevLineStart),
        ) to activeFlags
      } else if (prevLine.startsWith("• ")) {
        val inserted = insertPlainText(mergedAnnotated, cursor, "• ")
        return TextFieldValue(
          annotatedString = inserted,
          selection = TextRange(cursor + 2),
        ) to activeFlags
      } else {
        val match = orderedPrefixRegex.find(prevLine)
        if (match != null) {
          val prefix = match.value
          if (prevLine == prefix) {
            val modified = removeRange(mergedAnnotated, prevLineStart, cursor)
            return TextFieldValue(
              annotatedString = modified,
              selection = TextRange(prevLineStart),
            ) to activeFlags
          } else {
            val nextNum = (match.groupValues[1].toIntOrNull() ?: 1) + 1
            val nextPrefix = "$nextNum. "
            val inserted = insertPlainText(mergedAnnotated, cursor, nextPrefix)
            return TextFieldValue(
              annotatedString = inserted,
              selection = TextRange(cursor + nextPrefix.length),
            ) to activeFlags
          }
        }
      }
    }

    return newValue.copy(annotatedString = mergedAnnotated) to activeFlags
  }

  fun toggleLinePrefix(
    value: TextFieldValue,
    ordered: Boolean,
  ): TextFieldValue {
    val text = value.text
    val selStart = value.selection.min.coerceIn(0, text.length)
    val selEnd = value.selection.max.coerceIn(0, text.length)

    val blockStart =
      if (selStart == 0) 0
      else text.lastIndexOf('\n', startIndex = (selStart - 1).coerceAtLeast(0)).let {
        if (it == -1) 0 else it + 1
      }
    val blockEnd =
      text.indexOf('\n', startIndex = selEnd).let { if (it == -1) text.length else it }

    val lineRanges = mutableListOf<IntRange>()
    var cur = blockStart
    while (cur <= blockEnd) {
      val nl = text.indexOf('\n', startIndex = cur).let { if (it == -1 || it > blockEnd) blockEnd else it }
      lineRanges.add(cur until nl)
      if (nl >= blockEnd) break
      cur = nl + 1
    }
    if (lineRanges.isEmpty()) lineRanges.add(0 until 0)

    val allHaveTarget =
      lineRanges.all { range ->
        val line = text.substring(range)
        if (ordered) orderedPrefixRegex.containsMatchIn(line) else line.startsWith("• ")
      }

    // Rebuild text + remap spans line-by-line
    val builder = AnnotatedString.Builder()
    val original = value.annotatedString
    if (blockStart > 0) {
      appendSliceWithSpans(builder, original, 0, blockStart)
    }

    var newCursorDelta = 0
    lineRanges.forEachIndexed { idx, range ->
      if (idx > 0) builder.append('\n')
      val line = text.substring(range)
      val bulletPrefixLen = if (line.startsWith("• ")) 2 else 0
      val orderedPrefixLen = orderedPrefixRegex.find(line)?.value?.length ?: 0
      val existingPrefixLen = maxOf(bulletPrefixLen, orderedPrefixLen)

      val newPrefix =
        if (allHaveTarget) ""
        else if (ordered) "${idx + 1}. "
        else "• "

      val contentStart = range.first + existingPrefixLen
      val lineDiff = newPrefix.length - existingPrefixLen
      if (range.first <= selEnd) {
        newCursorDelta += lineDiff
      }

      builder.append(newPrefix)
      if (contentStart < range.last + 1) {
        appendSliceWithSpans(builder, original, contentStart, range.last + 1)
      }
    }

    if (blockEnd < text.length) {
      appendSliceWithSpans(builder, original, blockEnd, text.length)
    }

    val resultAnnotated = builder.toAnnotatedString()
    val newPos = (selEnd + newCursorDelta).coerceIn(0, resultAnnotated.length)
    return TextFieldValue(
      annotatedString = resultAnnotated,
      selection = TextRange(newPos),
    )
  }

  private fun appendSliceWithSpans(
    builder: AnnotatedString.Builder,
    source: AnnotatedString,
    start: Int,
    end: Int,
  ) {
    if (start >= end) return
    val destStart = builder.length
    builder.append(source.text.substring(start, end))
    source.spanStyles.forEach { span ->
      val s = maxOf(span.start, start)
      val e = minOf(span.end, end)
      if (s < e) {
        builder.addStyle(span.item, destStart + (s - start), destStart + (e - start))
      }
    }
  }

  private fun insertPlainText(
    source: AnnotatedString,
    index: Int,
    insertion: String,
  ): AnnotatedString {
    val builder = AnnotatedString.Builder()
    appendSliceWithSpans(builder, source, 0, index)
    builder.append(insertion)
    appendSliceWithSpans(builder, source, index, source.length)
    return builder.toAnnotatedString()
  }

  private fun removeRange(
    source: AnnotatedString,
    start: Int,
    end: Int,
  ): AnnotatedString {
    val builder = AnnotatedString.Builder()
    appendSliceWithSpans(builder, source, 0, start)
    appendSliceWithSpans(builder, source, end, source.length)
    return builder.toAnnotatedString()
  }

  private fun mergeSpansAcrossEdit(
    oldAnnotated: AnnotatedString,
    newText: String,
    activeFlags: EditorStyleFlags,
  ): AnnotatedString {
    val oldText = oldAnnotated.text
    var prefixLen = 0
    val minLen = minOf(oldText.length, newText.length)
    while (prefixLen < minLen && oldText[prefixLen] == newText[prefixLen]) {
      prefixLen++
    }
    var suffixLen = 0
    while (
      suffixLen < (minLen - prefixLen) &&
        oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
    ) {
      suffixLen++
    }

    val oldMiddleEnd = oldText.length - suffixLen
    val newMiddleEnd = newText.length - suffixLen
    val delta = newText.length - oldText.length

    val builder = AnnotatedString.Builder(newText)
    oldAnnotated.spanStyles.forEach { span ->
      // Left part before edit
      val leftStart = span.start
      val leftEnd = minOf(span.end, prefixLen)
      if (leftStart < leftEnd) {
        builder.addStyle(span.item, leftStart, leftEnd)
      }
      // Right part after edit
      val rightStart = maxOf(span.start, oldMiddleEnd)
      val rightEnd = span.end
      if (rightStart < rightEnd) {
        val shiftedStart = (rightStart + delta).coerceIn(0, newText.length)
        val shiftedEnd = (rightEnd + delta).coerceIn(0, newText.length)
        if (shiftedStart < shiftedEnd) {
          builder.addStyle(span.item, shiftedStart, shiftedEnd)
        }
      }
    }

    if (newMiddleEnd > prefixLen) {
      val style =
        SpanStyle(
          fontWeight = if (activeFlags.bold) FontWeight.Bold else null,
          fontStyle = if (activeFlags.italic) FontStyle.Italic else null,
          textDecoration = if (activeFlags.underline) TextDecoration.Underline else null,
        )
      if (style.fontWeight != null || style.fontStyle != null || style.textDecoration != null) {
        builder.addStyle(style, prefixLen, newMiddleEnd)
      }
    }
    return builder.toAnnotatedString()
  }

  private fun hasStyleInRange(
    annotated: AnnotatedString,
    start: Int,
    end: Int,
    styleKind: StyleKind,
  ): Boolean {
    return annotated.spanStyles.any { span ->
      span.start < end &&
        span.end > start &&
        when (styleKind) {
          StyleKind.BOLD -> (span.item.fontWeight?.weight ?: 0) >= FontWeight.Bold.weight
          StyleKind.ITALIC -> span.item.fontStyle == FontStyle.Italic
          StyleKind.UNDERLINE ->
            span.item.textDecoration?.contains(TextDecoration.Underline) == true
        }
    }
  }

  private fun removeOrKeepStyle(
    span: SpanStyle,
    styleKind: StyleKind,
    remove: Boolean,
  ): SpanStyle? {
    if (!remove) return span
    val updated =
      when (styleKind) {
        StyleKind.BOLD -> span.copy(fontWeight = null)
        StyleKind.ITALIC -> span.copy(fontStyle = null)
        StyleKind.UNDERLINE -> span.copy(textDecoration = null)
      }
    val hasAny =
      updated.fontWeight != null || updated.fontStyle != null || updated.textDecoration != null
    return if (hasAny) updated else null
  }
}

enum class StyleKind {
  BOLD,
  ITALIC,
  UNDERLINE,
}
