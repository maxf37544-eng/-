package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

object RichTextHtmlConverter {

  private data class ActiveStyle(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
  ) {
    fun toSpanStyle(): SpanStyle? {
      if (!bold && !italic && !underline) return null
      return SpanStyle(
        fontWeight = if (bold) FontWeight.Bold else null,
        fontStyle = if (italic) FontStyle.Italic else null,
        textDecoration = if (underline) TextDecoration.Underline else null,
      )
    }
  }

  private enum class ListKind {
    UNORDERED,
    ORDERED,
  }

  private data class ListState(
    val kind: ListKind,
    var index: Int = 0,
  )

  fun htmlToAnnotatedString(html: String): AnnotatedString {
    if (html.isBlank()) return AnnotatedString("")
    return buildAnnotatedString {
      var boldDepth = 0
      var italicDepth = 0
      var underlineDepth = 0
      val listStack = ArrayDeque<ListState>()
      var pendingBreak = false
      var i = 0

      fun ensureLineBreakIfNeeded() {
        if (pendingBreak && length > 0) {
          append('\n')
          pendingBreak = false
        }
      }

      fun appendStyled(text: String) {
        if (text.isEmpty()) return
        ensureLineBreakIfNeeded()
        val style =
          ActiveStyle(
            bold = boldDepth > 0,
            italic = italicDepth > 0,
            underline = underlineDepth > 0,
          ).toSpanStyle()
        if (style != null) {
          val start = length
          append(text)
          addStyle(style, start, length)
        } else {
          append(text)
        }
      }

      while (i < html.length) {
        val ch = html[i]
        if (ch == '<') {
          val closeIdx = html.indexOf('>', i + 1)
          if (closeIdx == -1) {
            appendStyled(html.substring(i))
            break
          }
          val rawTag = html.substring(i + 1, closeIdx).trim()
          val isClosing = rawTag.startsWith("/")
          val tagName =
            rawTag
              .removePrefix("/")
              .trimEnd('/')
              .substringBefore(' ')
              .substringBefore('\t')
              .lowercase()

          when (tagName) {
            "b", "strong" -> {
              if (isClosing) boldDepth = (boldDepth - 1).coerceAtLeast(0) else boldDepth++
            }
            "i", "em" -> {
              if (isClosing) italicDepth = (italicDepth - 1).coerceAtLeast(0) else italicDepth++
            }
            "u" -> {
              if (isClosing) underlineDepth = (underlineDepth - 1).coerceAtLeast(0) else underlineDepth++
            }
            "br" -> {
              if (pendingBreak) {
                append('\n')
              }
              append('\n')
              pendingBreak = false
            }
            "ul" -> {
              if (!isClosing) {
                if (length > 0 && !toAnnotatedString().endsWith("\n")) {
                  pendingBreak = true
                }
                listStack.addLast(ListState(ListKind.UNORDERED))
              } else {
                if (listStack.isNotEmpty()) listStack.removeLast()
                pendingBreak = true
              }
            }
            "ol" -> {
              if (!isClosing) {
                if (length > 0 && !toAnnotatedString().endsWith("\n")) {
                  pendingBreak = true
                }
                listStack.addLast(ListState(ListKind.ORDERED))
              } else {
                if (listStack.isNotEmpty()) listStack.removeLast()
                pendingBreak = true
              }
            }
            "li" -> {
              if (!isClosing) {
                if (length > 0 && !toAnnotatedString().endsWith("\n")) {
                  append('\n')
                }
                pendingBreak = false
                val currentList = listStack.lastOrNull()
                if (currentList != null) {
                  currentList.index++
                  val prefix =
                    when (currentList.kind) {
                      ListKind.UNORDERED -> "• "
                      ListKind.ORDERED -> "${currentList.index}. "
                    }
                  append(prefix)
                } else {
                  append("• ")
                }
              } else {
                pendingBreak = true
              }
            }
            "p", "div", "h1", "h2", "h3" -> {
              if (isClosing && length > 0) {
                pendingBreak = true
              }
            }
          }
          i = closeIdx + 1
        } else if (ch == '&') {
          val semi = html.indexOf(';', i + 1)
          if (semi != -1 && semi - i <= 10) {
            val entity = html.substring(i, semi + 1)
            appendStyled(decodeEntity(entity))
            i = semi + 1
          } else {
            appendStyled("&")
            i++
          }
        } else {
          val nextSpecial = findNextSpecial(html, i)
          val chunk = html.substring(i, nextSpecial)
          if (chunk.isNotEmpty()) {
            appendStyled(chunk)
          }
          i = nextSpecial
        }
      }
    }
  }

  fun htmlToPlainText(html: String): String = htmlToAnnotatedString(html).text

  fun annotatedStringToHtml(annotated: AnnotatedString): String {
    val text = annotated.text
    if (text.isEmpty()) return ""

    val lines = mutableListOf<IntRange>()
    var lineStart = 0
    for (idx in text.indices) {
      if (text[idx] == '\n') {
        lines.add(lineStart until idx)
        lineStart = idx + 1
      }
    }
    lines.add(lineStart until text.length)

    val orderedRegex = Regex("""^\d+\.\s""")
    val out = StringBuilder()
    var openList: ListKind? = null

    fun closeOpenList() {
      when (openList) {
        ListKind.UNORDERED -> out.append("</ul>")
        ListKind.ORDERED -> out.append("</ol>")
        null -> Unit
      }
      openList = null
    }

    lines.forEachIndexed { lineIdx, range ->
      val lineStr = text.substring(range)
      val isBullet = lineStr.startsWith("• ")
      val orderedMatch = orderedRegex.find(lineStr)
      val isOrdered = orderedMatch != null

      when {
        isBullet -> {
          if (openList != ListKind.UNORDERED) {
            closeOpenList()
            out.append("<ul>")
            openList = ListKind.UNORDERED
          }
          val contentStart = range.first + 2
          out.append("<li>")
          out.append(renderStyledSlice(annotated, contentStart, range.last + 1))
          out.append("</li>")
        }
        isOrdered -> {
          if (openList != ListKind.ORDERED) {
            closeOpenList()
            out.append("<ol>")
            openList = ListKind.ORDERED
          }
          val prefixLen = orderedMatch!!.value.length
          val contentStart = range.first + prefixLen
          out.append("<li>")
          out.append(renderStyledSlice(annotated, contentStart, range.last + 1))
          out.append("</li>")
        }
        else -> {
          val wasList = openList != null
          closeOpenList()
          if (lineIdx > 0 && !wasList) {
            out.append("<br>")
          }
          out.append(renderStyledSlice(annotated, range.first, range.last + 1))
        }
      }
    }
    closeOpenList()
    return out.toString()
  }

  private fun renderStyledSlice(
    annotated: AnnotatedString,
    start: Int,
    endExclusive: Int,
  ): String {
    if (start >= endExclusive) return ""
    val boundaries = sortedSetOf(start, endExclusive)
    val relevantSpans =
      annotated.spanStyles.filter { it.start < endExclusive && it.end > start }
    relevantSpans.forEach { span ->
      boundaries.add(span.start.coerceIn(start, endExclusive))
      boundaries.add(span.end.coerceIn(start, endExclusive))
    }

    val boundaryList = boundaries.toList()
    val sb = StringBuilder()
    for (idx in 0 until boundaryList.size - 1) {
      val segStart = boundaryList[idx]
      val segEnd = boundaryList[idx + 1]
      if (segStart >= segEnd) continue

      val activeSpans = relevantSpans.filter { it.start <= segStart && it.end >= segEnd }
      val isBold = activeSpans.any { (it.item.fontWeight?.weight ?: 0) >= FontWeight.Bold.weight }
      val isItalic = activeSpans.any { it.item.fontStyle == FontStyle.Italic }
      val isUnderline =
        activeSpans.any { it.item.textDecoration?.contains(TextDecoration.Underline) == true }

      if (isBold) sb.append("<b>")
      if (isItalic) sb.append("<i>")
      if (isUnderline) sb.append("<u>")
      sb.append(escapeHtml(annotated.text.substring(segStart, segEnd)))
      if (isUnderline) sb.append("</u>")
      if (isItalic) sb.append("</i>")
      if (isBold) sb.append("</b>")
    }
    return sb.toString()
  }

  private fun findNextSpecial(s: String, from: Int): Int {
    var idx = from
    while (idx < s.length) {
      val c = s[idx]
      if (c == '<' || c == '&') return idx
      idx++
    }
    return s.length
  }

  private fun decodeEntity(entity: String): String =
    when (entity) {
      "&amp;" -> "&"
      "&lt;" -> "<"
      "&gt;" -> ">"
      "&quot;" -> "\""
      "&#39;", "&apos;" -> "'"
      "&nbsp;" -> " "
      else -> entity
    }

  fun escapeHtml(text: String): String =
    buildString(text.length) {
      text.forEach { ch ->
        when (ch) {
          '&' -> append("&amp;")
          '<' -> append("&lt;")
          '>' -> append("&gt;")
          '"' -> append("&quot;")
          '\'' -> append("&#39;")
          else -> append(ch)
        }
      }
    }
}
