package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Note
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteColorsFor
import com.example.util.NoteExportHelper
import com.example.util.RichTextHtmlConverter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteCard(
  note: Note,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onTrash: () -> Unit,
  onRestore: () -> Unit,
  onPermanentDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val palette = noteColorsFor(note.color, isDark)
  val bodyAnnotated = remember(note.bodyHtml) { RichTextHtmlConverter.htmlToAnnotatedString(note.bodyHtml) }
  val formattedDate = remember(note.updatedAtEpochMs) { NoteExportHelper.formatDisplayDate(note.updatedAtEpochMs) }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = palette.container,
    contentColor = palette.content,
    border = BorderStroke(1.dp, palette.border),
    tonalElevation = 1.dp,
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("note_card_${note.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      // Title Row
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = note.title.ifBlank { stringResource(R.string.untitled_note) },
          style = MaterialTheme.typography.titleMedium,
          color = palette.content,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (note.pinned && !note.trashed) {
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.Filled.PushPin,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Rich Text Body Preview
      if (bodyAnnotated.text.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = bodyAnnotated,
          style = MaterialTheme.typography.bodyMedium,
          color = palette.content.copy(alpha = 0.88f),
          maxLines = 6,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Checklist Preview (up to 4 items)
      if (note.checklist.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          note.checklist.take(4).forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector =
                  if (item.done) Icons.Filled.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = palette.content.copy(alpha = if (item.done) 0.55f else 0.8f),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = item.text,
                style =
                  MaterialTheme.typography.bodySmall.copy(
                    textDecoration = if (item.done) TextDecoration.LineThrough else null
                  ),
                color = palette.content.copy(alpha = if (item.done) 0.6f else 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (note.checklist.size > 4) {
            Text(
              text = "+${note.checklist.size - 4} আরও…",
              style = MaterialTheme.typography.labelSmall,
              color = palette.content.copy(alpha = 0.65f),
            )
          }
        }
      }

      // Tag Pills
      if (note.tags.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          note.tags.forEach { tag ->
            Surface(
              color = palette.content.copy(alpha = 0.1f),
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = "#$tag",
                style = MaterialTheme.typography.labelSmall,
                color = palette.content.copy(alpha = 0.85f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = palette.content.copy(alpha = 0.14f))

      // Footer Date + Quick Actions (48dp touch targets)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      ) {
        Text(
          text = formattedDate,
          style = MaterialTheme.typography.labelSmall,
          color = palette.content.copy(alpha = 0.7f),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (note.trashed) {
            IconButton(
              onClick = onRestore,
              modifier = Modifier.testTag("card_restore_${note.id}"),
            ) {
              Icon(
                imageVector = Icons.Outlined.RestoreFromTrash,
                contentDescription = stringResource(R.string.action_restore),
                tint = palette.content.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onPermanentDelete,
              modifier = Modifier.testTag("card_delete_forever_${note.id}"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteForever,
                contentDescription = stringResource(R.string.action_delete_forever),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
              )
            }
          } else {
            IconButton(
              onClick = onTogglePin,
              modifier = Modifier.testTag("card_pin_${note.id}"),
            ) {
              Icon(
                imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = stringResource(R.string.cd_toggle_pin),
                tint =
                  if (note.pinned) MaterialTheme.colorScheme.primary
                  else palette.content.copy(alpha = 0.75f),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onTrash,
              modifier = Modifier.testTag("card_trash_${note.id}"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.cd_trash_note),
                tint = palette.content.copy(alpha = 0.75f),
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}
