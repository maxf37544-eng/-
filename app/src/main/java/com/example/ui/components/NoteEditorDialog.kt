package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.NoteColor
import com.example.ui.NoteEditorState
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteColorsFor
import com.example.util.StyleKind

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorDialog(
  state: NoteEditorState,
  onTitleChange: (String) -> Unit,
  onBodyChange: (TextFieldValue) -> Unit,
  onToggleStyle: (StyleKind) -> Unit,
  onToggleBulletList: () -> Unit,
  onToggleNumberedList: () -> Unit,
  onAddChecklistItem: () -> Unit,
  onToggleChecklistItem: (Int, Boolean) -> Unit,
  onUpdateChecklistText: (Int, String) -> Unit,
  onRemoveChecklistItem: (Int) -> Unit,
  onSelectColor: (NoteColor) -> Unit,
  onTagsChange: (String) -> Unit,
  onTogglePin: () -> Unit,
  onToggleArchive: () -> Unit,
  onTrash: () -> Unit,
  onRestore: () -> Unit,
  onExportTxt: () -> Unit,
  onExportHtml: () -> Unit,
  onPrint: () -> Unit,
  onSave: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val isDark = LocalIsDarkTheme.current
  val palette = noteColorsFor(state.color, isDark)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = palette.container,
      contentColor = palette.content,
      border = BorderStroke(1.dp, palette.border),
      tonalElevation = 4.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 16.dp)
          .widthIn(max = 720.dp)
          .heightIn(max = 760.dp)
          .navigationBarsPadding()
          .imePadding(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Editor Top Title + Pin
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        ) {
          Box(modifier = Modifier.weight(1f)) {
            if (state.title.isEmpty()) {
              Text(
                text = stringResource(R.string.editor_title_hint),
                style = MaterialTheme.typography.titleLarge,
                color = palette.content.copy(alpha = 0.45f),
              )
            }
            BasicTextField(
              value = state.title,
              onValueChange = onTitleChange,
              textStyle = MaterialTheme.typography.titleLarge.copy(color = palette.content),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              singleLine = false,
              maxLines = 2,
              modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
            )
          }

          IconButton(
            onClick = onTogglePin,
            modifier = Modifier.testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector = if (state.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
              contentDescription = stringResource(R.string.cd_toggle_pin),
              tint = if (state.pinned) MaterialTheme.colorScheme.primary else palette.content.copy(alpha = 0.75f),
            )
          }
        }

        HorizontalDivider(color = palette.content.copy(alpha = 0.14f))

        // Formatting Toolbar
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
          ToolbarIconButton(
            icon = Icons.Outlined.FormatBold,
            contentDescription = "Bold",
            active = state.styleFlags.bold,
            contentColor = palette.content,
            onClick = { onToggleStyle(StyleKind.BOLD) },
            testTag = "tool_bold_button",
          )
          ToolbarIconButton(
            icon = Icons.Outlined.FormatItalic,
            contentDescription = "Italic",
            active = state.styleFlags.italic,
            contentColor = palette.content,
            onClick = { onToggleStyle(StyleKind.ITALIC) },
            testTag = "tool_italic_button",
          )
          ToolbarIconButton(
            icon = Icons.Outlined.FormatUnderlined,
            contentDescription = "Underline",
            active = state.styleFlags.underline,
            contentColor = palette.content,
            onClick = { onToggleStyle(StyleKind.UNDERLINE) },
            testTag = "tool_underline_button",
          )
          ToolbarIconButton(
            icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
            contentDescription = "Bullet list",
            active = false,
            contentColor = palette.content,
            onClick = onToggleBulletList,
            testTag = "tool_bullet_button",
          )
          ToolbarIconButton(
            icon = Icons.Outlined.FormatListNumbered,
            contentDescription = "Numbered list",
            active = false,
            contentColor = palette.content,
            onClick = onToggleNumberedList,
            testTag = "tool_number_button",
          )
          Surface(
            onClick = onAddChecklistItem,
            shape = RoundedCornerShape(8.dp),
            color = palette.content.copy(alpha = 0.1f),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("tool_checklist_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckBox,
                contentDescription = null,
                tint = palette.content,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = stringResource(R.string.action_add_checklist),
                style = MaterialTheme.typography.labelMedium,
                color = palette.content,
              )
            }
          }
        }

        HorizontalDivider(color = palette.content.copy(alpha = 0.14f))

        // Scrollable Body + Checklist
        Column(
          modifier =
            Modifier.weight(1f, fill = false)
              .fillMaxWidth()
              .heightIn(min = 180.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp)) {
            if (state.bodyField.text.isEmpty()) {
              Text(
                text = stringResource(R.string.editor_body_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.content.copy(alpha = 0.45f),
              )
            }
            BasicTextField(
              value = state.bodyField,
              onValueChange = onBodyChange,
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.content),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp).testTag("editor_body_input"),
            )
          }

          if (state.checklist.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              state.checklist.forEachIndexed { idx, item ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Checkbox(
                    checked = item.done,
                    onCheckedChange = { onToggleChecklistItem(idx, it) },
                    modifier = Modifier.testTag("editor_check_box_$idx"),
                  )
                  Box(modifier = Modifier.weight(1f)) {
                    if (item.text.isEmpty()) {
                      Text(
                        text = stringResource(R.string.editor_checklist_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.content.copy(alpha = 0.45f),
                      )
                    }
                    BasicTextField(
                      value = item.text,
                      onValueChange = { onUpdateChecklistText(idx, it) },
                      textStyle =
                        MaterialTheme.typography.bodyMedium.copy(
                          color = palette.content.copy(alpha = if (item.done) 0.55f else 1f),
                          textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        ),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      modifier = Modifier.fillMaxWidth().testTag("editor_check_text_$idx"),
                    )
                  }
                  IconButton(
                    onClick = { onRemoveChecklistItem(idx) },
                    modifier = Modifier.testTag("editor_check_remove_$idx"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Close,
                      contentDescription = stringResource(R.string.cd_remove_checklist),
                      tint = palette.content.copy(alpha = 0.65f),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(color = palette.content.copy(alpha = 0.14f))

        // Color Picker + Tags Input
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          ) {
            Text(
              text = stringResource(R.string.editor_color_label),
              style = MaterialTheme.typography.labelMedium,
              color = palette.content.copy(alpha = 0.8f),
              modifier = Modifier.padding(end = 4.dp),
            )
            NoteColor.entries.forEach { noteColor ->
              val dotPalette = noteColorsFor(noteColor, isDark)
              val isSelected = state.color == noteColor
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(40.dp)
                    .clip(CircleShape)
                    .clickable { onSelectColor(noteColor) }
                    .testTag("color_dot_${noteColor.key}"),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(if (isSelected) 28.dp else 24.dp)
                      .clip(CircleShape)
                      .background(dotPalette.dotColor)
                      .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color =
                          if (isSelected) MaterialTheme.colorScheme.primary
                          else palette.content.copy(alpha = 0.35f),
                        shape = CircleShape,
                      ),
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.content.copy(alpha = 0.08f))
                .padding(horizontal = 10.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Label,
              contentDescription = null,
              tint = palette.content.copy(alpha = 0.7f),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (state.tagsText.isEmpty()) {
                Text(
                  text = stringResource(R.string.editor_tags_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.content.copy(alpha = 0.5f),
                )
              }
              BasicTextField(
                value = state.tagsText,
                onValueChange = onTagsChange,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = palette.content),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("editor_tags_input"),
              )
            }
          }
        }

        HorizontalDivider(color = palette.content.copy(alpha = 0.14f))

        // Footer Utilities + Save / Cancel
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FooterUtilityChip(
              icon = Icons.Outlined.Download,
              label = stringResource(R.string.action_export_txt),
              contentColor = palette.content,
              onClick = onExportTxt,
              testTag = "editor_export_txt",
            )
            FooterUtilityChip(
              icon = Icons.Outlined.Download,
              label = stringResource(R.string.action_export_html),
              contentColor = palette.content,
              onClick = onExportHtml,
              testTag = "editor_export_html",
            )
            FooterUtilityChip(
              icon = Icons.Outlined.Print,
              label = stringResource(R.string.action_print),
              contentColor = palette.content,
              onClick = onPrint,
              testTag = "editor_print_button",
            )
            if (state.editingId != null && !state.trashed) {
              FooterUtilityChip(
                icon = if (state.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                label =
                  stringResource(
                    if (state.archived) R.string.action_unarchive else R.string.action_archive
                  ),
                contentColor = palette.content,
                onClick = onToggleArchive,
                testTag = "editor_archive_button",
              )
              FooterUtilityChip(
                icon = Icons.Outlined.DeleteOutline,
                label = stringResource(R.string.action_delete),
                contentColor = MaterialTheme.colorScheme.error,
                onClick = onTrash,
                testTag = "editor_trash_button",
              )
            } else if (state.editingId != null && state.trashed) {
              FooterUtilityChip(
                icon = Icons.Outlined.RestoreFromTrash,
                label = stringResource(R.string.action_restore),
                contentColor = MaterialTheme.colorScheme.primary,
                onClick = onRestore,
                testTag = "editor_restore_button",
              )
            }
          }

          Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_cancel_button"),
            ) {
              Text(
                text = stringResource(R.string.action_cancel),
                color = palette.content.copy(alpha = 0.8f),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onSave,
              shape = RoundedCornerShape(10.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_save_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.action_save))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ToolbarIconButton(
  icon: ImageVector,
  contentDescription: String,
  active: Boolean,
  contentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color =
      if (active) MaterialTheme.colorScheme.primary
      else contentColor.copy(alpha = 0.08f),
    modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (active) MaterialTheme.colorScheme.onPrimary else contentColor,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}

@Composable
private fun FooterUtilityChip(
  icon: ImageVector,
  label: String,
  contentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color = contentColor.copy(alpha = 0.09f),
    modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
      )
    }
  }
}
