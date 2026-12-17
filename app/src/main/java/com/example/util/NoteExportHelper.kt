package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.ChecklistItem
import com.example.data.NotesJsonCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NoteExportHelper {

  fun sanitizeFileName(rawTitle: String, fallback: String = "note"): String {
    val trimmed = rawTitle.trim().ifBlank { fallback }
    return trimmed.replace(Regex("""[^a-zA-Z0-9\u0980-\u09FF_-]"""), "_").take(50)
  }

  fun buildTxtContent(
    title: String,
    bodyHtml: String,
    checklist: List<ChecklistItem>,
  ): String {
    val cleanTitle = title.trim().ifBlank { "শিরোনামহীন নোট" }
    val bodyText = RichTextHtmlConverter.htmlToPlainText(bodyHtml)
    val checks =
      checklist
        .filter { it.text.isNotBlank() }
        .joinToString("\n") { "${if (it.done) "[x]" else "[ ]"} ${it.text}" }
    return buildString {
      append(cleanTitle)
      append('\n')
      append("=".repeat(cleanTitle.length.coerceIn(4, 32)))
      append("\n\n")
      append(bodyText)
      if (checks.isNotBlank()) {
        append("\n\nচেকলিস্ট:\n")
        append(checks)
      }
    }
  }

  fun buildHtmlDocument(
    title: String,
    bodyHtml: String,
    checklist: List<ChecklistItem>,
    tags: List<String>,
  ): String {
    val cleanTitle = RichTextHtmlConverter.escapeHtml(title.trim().ifBlank { "শিরোনামহীন নোট" })
    val checksHtml =
      checklist
        .filter { it.text.isNotBlank() }
        .takeIf { it.isNotEmpty() }
        ?.joinToString("") { item ->
          val mark = if (item.done) "☑️" else "⬜"
          val style = if (item.done) "text-decoration:line-through;opacity:0.65;" else ""
          "<li>$mark <span style=\"$style\">${RichTextHtmlConverter.escapeHtml(item.text)}</span></li>"
        }
        ?.let { "<h3>চেকলিস্ট</h3><ul style=\"list-style:none;padding-left:0;\">$it</ul>" }
        ?: ""
    val tagsHtml =
      tags
        .takeIf { it.isNotEmpty() }
        ?.joinToString(" ") {
          "<span style=\"display:inline-block;padding:2px 8px;border-radius:6px;background:#e2e8f0;font-size:12px;\">#${RichTextHtmlConverter.escapeHtml(it)}</span>"
        }
        ?.let { "<p style=\"margin-top:20px;\">$it</p>" }
        ?: ""

    return """
      <!DOCTYPE html>
      <html lang="bn">
      <head>
        <meta charset="UTF-8">
        <title>$cleanTitle</title>
      </head>
      <body style="font-family:sans-serif;max-width:720px;margin:32px auto;line-height:1.65;color:#1e293b;">
        <h1>$cleanTitle</h1>
        <div>$bodyHtml</div>
        $checksHtml
        $tagsHtml
      </body>
      </html>
    """.trimIndent()
  }

  fun formatDisplayDate(epochMs: Long): String {
    val locale = Locale.forLanguageTag("bn-BD")
    val sdf = SimpleDateFormat("d MMM, yyyy", locale)
    return sdf.format(Date(epochMs))
  }

  fun todayDateStamp(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  fun printHtmlNote(
    context: Context,
    title: String,
    bodyHtml: String,
    checklist: List<ChecklistItem>,
    tags: List<String>,
  ) {
    val webView = WebView(context)
    val htmlDoc = buildHtmlDocument(title, bodyHtml, checklist, tags)
    val jobName = title.trim().ifBlank { "নোটবুক নোট" }
    webView.webViewClient =
      object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
          val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
          if (printManager != null && view != null) {
            val adapter = view.createPrintDocumentAdapter(jobName)
            printManager.print(
              jobName,
              adapter,
              PrintAttributes.Builder().build(),
            )
          }
        }
      }
    webView.loadDataWithBaseURL(null, htmlDoc, "text/html", "UTF-8", null)
  }

  fun parseTagsCsv(csv: String): List<String> =
    csv.split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

  fun nowIso(): String = NotesJsonCodec.nowIso()
}
