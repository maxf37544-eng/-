package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NoteFilter

@Composable
fun NotebookDrawerContent(
  activeFilter: NoteFilter,
  selectedTag: String?,
  countAll: Int,
  countPinned: Int,
  countArchive: Int,
  countTrash: Int,
  tagCounts: List<Pair<String, Int>>,
  onNewNoteClick: () -> Unit,
  onSelectFilter: (NoteFilter) -> Unit,
  onSelectTag: (String) -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxHeight().width(276.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxHeight()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 16.dp)
    ) {
      // Illustrated Brand Header Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(14.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_notebook_banner_1796887677048),
          contentDescription = stringResource(R.string.brand_title),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color.Black.copy(alpha = 0.15f),
                    Color(0xFF1E1B4B).copy(alpha = 0.84f),
                  )
                )
              )
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.MenuBook,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.brand_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Primary New Note Button
      Button(
        onClick = onNewNoteClick,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .height(48.dp)
            .testTag("new_note_sidebar_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.NoteAdd,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.action_new_note),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Scrollable Navigation Items + Tags
      Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        DrawerNavItem(
          icon = Icons.Outlined.Description,
          label = stringResource(R.string.filter_all),
          count = countAll,
          selected = activeFilter == NoteFilter.ALL,
          onClick = { onSelectFilter(NoteFilter.ALL) },
          testTag = "nav_filter_all",
        )
        DrawerNavItem(
          icon = Icons.Outlined.PushPin,
          label = stringResource(R.string.filter_pinned),
          count = countPinned,
          selected = activeFilter == NoteFilter.PINNED,
          onClick = { onSelectFilter(NoteFilter.PINNED) },
          testTag = "nav_filter_pinned",
        )
        DrawerNavItem(
          icon = Icons.Outlined.Archive,
          label = stringResource(R.string.filter_archive),
          count = countArchive,
          selected = activeFilter == NoteFilter.ARCHIVE,
          onClick = { onSelectFilter(NoteFilter.ARCHIVE) },
          testTag = "nav_filter_archive",
        )
        DrawerNavItem(
          icon = Icons.Outlined.DeleteOutline,
          label = stringResource(R.string.filter_trash),
          count = countTrash,
          selected = activeFilter == NoteFilter.TRASH,
          onClick = { onSelectFilter(NoteFilter.TRASH) },
          testTag = "nav_filter_trash",
        )

        if (tagCounts.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.section_tags),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
          tagCounts.forEach { (tag, count) ->
            DrawerNavItem(
              icon = Icons.Outlined.Label,
              label = tag,
              count = count,
              selected = activeFilter == NoteFilter.TAG && selectedTag == tag,
              onClick = { onSelectTag(tag) },
              testTag = "nav_tag_$tag",
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(10.dp))

      // Backup Export & Restore Footer
      OutlinedButton(
        onClick = onExportBackup,
        shape = RoundedCornerShape(10.dp),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("backup_export_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Download,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.action_backup_export),
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      OutlinedButton(
        onClick = onImportBackup,
        shape = RoundedCornerShape(10.dp),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("backup_import_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.UploadFile,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.action_backup_import),
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun DrawerNavItem(
  icon: ImageVector,
  label: String,
  count: Int,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val bgColor =
    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    else MaterialTheme.colorScheme.surface
  val textColor =
    if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurface

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(bgColor)
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = textColor,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = label,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
          ),
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.width(8.dp))
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(999.dp),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      )
    }
  }
}
