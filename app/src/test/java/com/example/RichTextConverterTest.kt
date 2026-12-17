package com.example

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import com.example.data.ChecklistItem
import com.example.util.EditorStyleFlags
import com.example.util.NoteExportHelper
import com.example.util.RichTextEditorHelper
import com.example.util.RichTextHtmlConverter
import com.example.util.StyleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RichTextConverterTest {

  @Test
  fun `html to annotated string preserves bold italic underline and lists`() {
    val html =
      "সাধারণ লেখা<br><b>বোল্ড</b> <i>ইটালিক</i> <u>আন্ডারলাইন</u><ul><li>প্রথম</li><li>দ্বিতীয়</li></ul>"
    val annotated = RichTextHtmlConverter.htmlToAnnotatedString(html)

    assertTrue(annotated.text.contains("সাধারণ লেখা"))
    assertTrue(annotated.text.contains("• প্রথম"))
    assertTrue(annotated.text.contains("• দ্বিতীয়"))
    assertTrue(annotated.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
    assertTrue(annotated.spanStyles.any { it.item.fontStyle == FontStyle.Italic })
    assertTrue(
      annotated.spanStyles.any {
        it.item.textDecoration?.contains(TextDecoration.Underline) == true
      }
    )

    val roundTripHtml = RichTextHtmlConverter.annotatedStringToHtml(annotated)
    assertTrue(roundTripHtml.contains("<b>বোল্ড</b>"))
    assertTrue(roundTripHtml.contains("<i>ইটালিক</i>"))
    assertTrue(roundTripHtml.contains("<u>আন্ডারলাইন</u>"))
    assertTrue(roundTripHtml.contains("<ul><li>প্রথম</li><li>দ্বিতীয়</li></ul>"))
  }

  @Test
  fun `ordered list converts to numbered lines and back`() {
    val html = "<ol><li>ধাপ এক</li><li>ধাপ দুই</li></ol>"
    val annotated = RichTextHtmlConverter.htmlToAnnotatedString(html)
    assertEquals("1. ধাপ এক\n2. ধাপ দুই", annotated.text)

    val back = RichTextHtmlConverter.annotatedStringToHtml(annotated)
    assertEquals("<ol><li>ধাপ এক</li><li>ধাপ দুই</li></ol>", back)
  }

  @Test
  fun `editor helper toggles bold on selection and continues bullet list on enter`() {
    val initial = TextFieldValue(AnnotatedString("হ্যালো বিশ্ব"), TextRange(0, 6))
    val (bolded, _) =
      RichTextEditorHelper.toggleStyleOnSelection(initial, StyleKind.BOLD, EditorStyleFlags())
    assertTrue(bolded.annotatedString.spanStyles.any { it.item.fontWeight == FontWeight.Bold })

    val (unbolded, _) =
      RichTextEditorHelper.toggleStyleOnSelection(bolded, StyleKind.BOLD, EditorStyleFlags())
    assertFalse(unbolded.annotatedString.spanStyles.any { it.item.fontWeight == FontWeight.Bold })

    val bulleted =
      RichTextEditorHelper.toggleLinePrefix(
        TextFieldValue(AnnotatedString("কাজ এক"), TextRange(6)),
        ordered = false,
      )
    assertEquals("• কাজ এক", bulleted.text)

    val withNewline =
      TextFieldValue(AnnotatedString("• কাজ এক\n"), TextRange("• কাজ এক\n".length))
    val (continued, _) =
      RichTextEditorHelper.applyTypingAndListContinuation(bulleted, withNewline, EditorStyleFlags())
    assertEquals("• কাজ এক\n• ", continued.text)
  }

  @Test
  fun `export txt and html helpers format title checklist and tags`() {
    val txt =
      NoteExportHelper.buildTxtContent(
        title = "দৈনন্দিন কাজ",
        bodyHtml = "<b>জরুরি</b> মিটিং",
        checklist = listOf(ChecklistItem("রিপোর্ট পাঠানো", done = true)),
      )
    assertTrue(txt.contains("দৈনন্দিন কাজ"))
    assertTrue(txt.contains("জরুরি মিটিং"))
    assertTrue(txt.contains("[x] রিপোর্ট পাঠানো"))

    val html =
      NoteExportHelper.buildHtmlDocument(
        title = "দৈনন্দিন কাজ",
        bodyHtml = "<b>জরুরি</b> মিটিং",
        checklist = listOf(ChecklistItem("রিপোর্ট পাঠানো", done = false)),
        tags = listOf("অফিস"),
      )
    assertTrue(html.contains("<title>দৈনন্দিন কাজ</title>"))
    assertTrue(html.contains("#অফিস"))
  }
}
