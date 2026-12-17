package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.NoteFilter
import com.example.ui.components.NoteCard
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.NotebookDrawerContent
import com.example.util.NoteExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun NotebookScreen(viewModel: NotesViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val editorState by viewModel.editorState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

  var pendingTxtPayload by remember { mutableStateOf("") }
  var pendingHtmlPayload by remember { mutableStateOf("") }

  val backupSavedMsg = stringResource(R.string.msg_backup_saved)
  val backupRestoredMsg = stringResource(R.string.msg_backup_restored)
  val backupErrorMsg = stringResource(R.string.msg_backup_error)
  val noteExportedMsg = stringResource(R.string.msg_note_exported)
  val trashedMsg = stringResource(R.string.msg_moved_to_trash)
  val restoredMsg = stringResource(R.string.msg_restored)

  val exportBackupLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
      if (uri != null) {
        scope.launch {
          val ok = writeTextToUri(context, uri, viewModel.exportAllNotesJson())
          snackbarHostState.showSnackbar(if (ok) backupSavedMsg else backupErrorMsg)
        }
      }
    }

  val importBackupLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
      if (uri != null) {
        scope.launch {
          val raw = readTextFromUri(context, uri)
          if (raw == null) {
            snackbarHostState.showSnackbar(backupErrorMsg)
          } else {
            val result = viewModel.importBackupJson(raw)
            snackbarHostState.showSnackbar(
              if (result.isSuccess) backupRestoredMsg else backupErrorMsg
            )
          }
        }
      }
    }

  val exportTxtLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
      if (uri != null) {
        scope.launch {
          val ok = writeTextToUri(context, uri, pendingTxtPayload)
          snackbarHostState.showSnackbar(if (ok) noteExportedMsg else backupErrorMsg)
        }
      }
    }

  val exportHtmlLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
      if (uri != null) {
        scope.launch {
          val ok = writeTextToUri(context, uri, pendingHtmlPayload)
          snackbarHostState.showSnackbar(if (ok) noteExportedMsg else backupErrorMsg)
        }
      }
    }

  BackHandler(enabled = drawerState.isOpen) {
    scope.launch { drawerState.close() }
  }
  BackHandler(
    enabled = !drawerState.isOpen && editorState == null && (uiState.filter != NoteFilter.ALL || uiState.searchQuery.isNotEmpty())
  ) {
    if (uiState.searchQuery.isNotEmpty()) {
      viewModel.updateSearchQuery("")
    } else {
      viewModel.setFilter(NoteFilter.ALL)
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
      ) {
        NotebookDrawerContent(
          activeFilter = uiState.filter,
          selectedTag = uiState.selectedTag,
          countAll = uiState.countAll,
          countPinned = uiState.countPinned,
          countArchive = uiState.countArchive,
          countTrash = uiState.countTrash,
          tagCounts = uiState.tagCounts,
          onNewNoteClick = {
            scope.launch { drawerState.close() }
            viewModel.openNewNote()
          },
          onSelectFilter = { filter ->
            viewModel.setFilter(filter)
            scope.launch { drawerState.close() }
          },
          onSelectTag = { tag ->
            viewModel.setTagFilter(tag)
            scope.launch { drawerState.close() }
          },
          onExportBackup = {
            scope.launch { drawerState.close() }
            exportBackupLauncher.launch("notebook-backup-${NoteExportHelper.todayDateStamp()}.json")
          },
          onImportBackup = {
            scope.launch { drawerState.close() }
            importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
          },
        )
      }
    },
  ) {
    NotebookMainScaffold(
      uiState = uiState,
      showMenuButton = true,
      showFab = uiState.filter != NoteFilter.TRASH,
      snackbarHostState = snackbarHostState,
      onOpenMenu = { scope.launch { drawerState.open() } },
      onSearchChange = viewModel::updateSearchQuery,
      onToggleViewMode = viewModel::toggleViewMode,
      onToggleTheme = viewModel::toggleTheme,
      onNewNote = viewModel::openNewNote,
      onOpenNote = viewModel::openNote,
      onTogglePin = viewModel::togglePinNote,
      onTrashNote = { id ->
        viewModel.trashNote(id)
        scope.launch { snackbarHostState.showSnackbar(trashedMsg) }
      },
      onRestoreNote = { id ->
        viewModel.restoreNote(id)
        scope.launch { snackbarHostState.showSnackbar(restoredMsg) }
      },
      onPermanentDelete = viewModel::requestPermanentDelete,
      modifier = Modifier.fillMaxSize(),
    )
  }

  editorState?.let { editor ->
    NoteEditorDialog(
      state = editor,
      onTitleChange = viewModel::updateEditorTitle,
      onBodyChange = viewModel::updateEditorBody,
      onToggleStyle = viewModel::toggleEditorStyle,
      onToggleBulletList = { viewModel.toggleEditorList(ordered = false) },
      onToggleNumberedList = { viewModel.toggleEditorList(ordered = true) },
      onAddChecklistItem = viewModel::addChecklistItem,
      onToggleChecklistItem = viewModel::toggleChecklistItem,
      onUpdateChecklistText = viewModel::updateChecklistItemText,
      onRemoveChecklistItem = viewModel::removeChecklistItem,
      onSelectColor = viewModel::selectEditorColor,
      onTagsChange = viewModel::updateEditorTags,
      onTogglePin = viewModel::toggleEditorPin,
      onToggleArchive = viewModel::toggleEditorArchive,
      onTrash = {
        viewModel.trashEditorNote()
        scope.launch { snackbarHostState.showSnackbar(trashedMsg) }
      },
      onRestore = {
        viewModel.restoreEditorNote()
        scope.launch { snackbarHostState.showSnackbar(restoredMsg) }
      },
      onExportTxt = {
        pendingTxtPayload = viewModel.buildEditorTxt()
        val fileName = "${NoteExportHelper.sanitizeFileName(editor.title)}.txt"
        exportTxtLauncher.launch(fileName)
      },
      onExportHtml = {
        pendingHtmlPayload = viewModel.buildEditorHtml()
        val fileName = "${NoteExportHelper.sanitizeFileName(editor.title)}.html"
        exportHtmlLauncher.launch(fileName)
      },
      onPrint = {
        val bodyHtml =
          com.example.util.RichTextHtmlConverter.annotatedStringToHtml(
            editor.bodyField.annotatedString
          )
        val tags = NoteExportHelper.parseTagsCsv(editor.tagsText)
        NoteExportHelper.printHtmlNote(
          context = context,
          title = editor.title,
          bodyHtml = bodyHtml,
          checklist = editor.checklist,
          tags = tags,
        )
      },
      onSave = viewModel::saveEditorNote,
      onDismiss = viewModel::closeEditor,
    )
  }

  if (uiState.pendingPermanentDeleteId != null) {
    AlertDialog(
      onDismissRequest = viewModel::dismissPermanentDelete,
      title = { Text(stringResource(R.string.confirm_permanent_delete_title)) },
      text = { Text(stringResource(R.string.confirm_permanent_delete_body)) },
      confirmButton = {
        TextButton(
          onClick = viewModel::confirmPermanentDelete,
          modifier = Modifier.testTag("confirm_permanent_delete_button"),
        ) {
          Text(
            text = stringResource(R.string.action_delete_forever),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = viewModel::dismissPermanentDelete) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun NotebookMainScaffold(
  uiState: NotesUiState,
  showMenuButton: Boolean,
  showFab: Boolean,
  snackbarHostState: SnackbarHostState,
  onOpenMenu: () -> Unit,
  onSearchChange: (String) -> Unit,
  onToggleViewMode: () -> Unit,
  onToggleTheme: () -> Unit,
  onNewNote: () -> Unit,
  onOpenNote: (com.example.data.Note) -> Unit,
  onTogglePin: (String) -> Unit,
  onTrashNote: (String) -> Unit,
  onRestoreNote: (String) -> Unit,
  onPermanentDelete: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      NotebookTopBar(
        showMenuButton = showMenuButton,
        searchQuery = uiState.searchQuery,
        isListView = uiState.isListView,
        isDarkTheme = uiState.isDarkTheme,
        onOpenMenu = onOpenMenu,
        onSearchChange = onSearchChange,
        onToggleViewMode = onToggleViewMode,
        onToggleTheme = onToggleTheme,
      )
    },
    floatingActionButton = {
      if (showFab) {
        ExtendedFloatingActionButton(
          onClick = onNewNote,
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          shape = RoundedCornerShape(16.dp),
          icon = {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
            )
          },
          text = {
            Text(
              text = stringResource(R.string.action_new_note),
              style = MaterialTheme.typography.labelLarge,
            )
          },
          modifier = Modifier.testTag("new_note_fab"),
        )
      }
    },
  ) { innerPadding ->
    val hasPinned = uiState.pinnedNotes.isNotEmpty()
    val hasRegular = uiState.regularNotes.isNotEmpty()

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      if (!hasPinned && !hasRegular) {
        EmptyNotesState(
          modifier = Modifier.fillMaxSize().padding(24.dp),
        )
      } else {
        val columns =
          if (uiState.isListView) StaggeredGridCells.Fixed(1)
          else StaggeredGridCells.Adaptive(minSize = 250.dp)

        LazyVerticalStaggeredGrid(
          columns = columns,
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalItemSpacing = 14.dp,
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = if (uiState.isListView) 780.dp else 1280.dp),
        ) {
          if (uiState.filter == NoteFilter.ALL && uiState.searchQuery.isEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine, key = "hero_banner") {
              NotebookHeroBanner(
                activeCount = uiState.countAll,
                pinnedCount = uiState.countPinned,
              )
            }
          }
          if (hasPinned) {
            item(span = StaggeredGridItemSpan.FullLine, key = "header_pinned") {
              SectionHeader(
                title = stringResource(R.string.section_pinned),
                showPinIcon = true,
              )
            }
            items(
              items = uiState.pinnedNotes,
              key = { "pinned_${it.id}" },
            ) { note ->
              NoteCard(
                note = note,
                onClick = { onOpenNote(note) },
                onTogglePin = { onTogglePin(note.id) },
                onTrash = { onTrashNote(note.id) },
                onRestore = { onRestoreNote(note.id) },
                onPermanentDelete = { onPermanentDelete(note.id) },
              )
            }
            if (hasRegular) {
              item(span = StaggeredGridItemSpan.FullLine, key = "header_others") {
                SectionHeader(
                  title = stringResource(R.string.section_others),
                  showPinIcon = false,
                  modifier = Modifier.padding(top = 8.dp),
                )
              }
            }
          }

          items(
            items = uiState.regularNotes,
            key = { "note_${it.id}" },
          ) { note ->
            NoteCard(
              note = note,
              onClick = { onOpenNote(note) },
              onTogglePin = { onTogglePin(note.id) },
              onTrash = { onTrashNote(note.id) },
              onRestore = { onRestoreNote(note.id) },
              onPermanentDelete = { onPermanentDelete(note.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NotebookTopBar(
  showMenuButton: Boolean,
  searchQuery: String,
  isListView: Boolean,
  isDarkTheme: Boolean,
  onOpenMenu: () -> Unit,
  onSearchChange: (String) -> Unit,
  onToggleViewMode: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        if (showMenuButton) {
          IconButton(
            onClick = onOpenMenu,
            modifier = Modifier.testTag("menu_toggle_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Menu,
              contentDescription = stringResource(R.string.cd_open_menu),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Search Box
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.search_placeholder),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                textStyle =
                  MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                  ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.size(32.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }

        // Grid / List View Toggle
        IconButton(
          onClick = onToggleViewMode,
          modifier = Modifier.testTag("view_toggle_button"),
        ) {
          Icon(
            imageVector =
              if (isListView) Icons.AutoMirrored.Outlined.ViewList
              else Icons.Outlined.GridView,
            contentDescription =
              stringResource(if (isListView) R.string.view_list else R.string.view_grid),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        // Theme Toggle
        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier.testTag("theme_toggle_button"),
        ) {
          Icon(
            imageVector =
              if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            contentDescription =
              stringResource(if (isDarkTheme) R.string.theme_light else R.string.theme_dark),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  showPinIcon: Boolean,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
  ) {
    if (showPinIcon) {
      Icon(
        imageVector = Icons.Outlined.PushPin,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun NotebookHeroBanner(
  activeCount: Int,
  pinnedCount: Int,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(132.dp)
        .clip(RoundedCornerShape(18.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_notebook_banner_1796887677048),
      contentDescription = stringResource(R.string.hero_banner_title),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              listOf(
                Color(0xFF1E1B4B).copy(alpha = 0.88f),
                Color(0xFF312E81).copy(alpha = 0.56f),
                Color.Transparent,
              )
            )
          )
    )
    Column(
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
      Text(
        text = stringResource(R.string.hero_banner_title),
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.hero_banner_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.88f),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        color = Color.White.copy(alpha = 0.18f),
        shape = RoundedCornerShape(999.dp),
      ) {
        Text(
          text = "$activeCount টি নোট • $pinnedCount টি পিন করা",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun EmptyNotesState(modifier: Modifier = Modifier) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_empty_notes_1796887676795),
      contentDescription = stringResource(R.string.empty_title),
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.width(210.dp)
          .height(156.dp)
          .clip(RoundedCornerShape(22.dp)),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.empty_title),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.empty_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 320.dp),
    )
  }
}

private suspend fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean =
  withContext(Dispatchers.IO) {
    runCatching {
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(content.toByteArray(Charsets.UTF_8))
      } ?: error("Null output stream")
      true
    }.getOrDefault(false)
  }

private suspend fun readTextFromUri(context: Context, uri: Uri): String? =
  withContext(Dispatchers.IO) {
    runCatching {
      context.contentResolver.openInputStream(uri)?.use { input ->
        input.bufferedReader(Charsets.UTF_8).readText()
      }
    }.getOrNull()
  }
