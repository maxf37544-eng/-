package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ContactEntry
import com.example.ui.ContactEditorState
import com.example.ui.ContactsViewModel
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
  viewModel: ContactsViewModel,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val editorState by viewModel.editorState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val copiedMessage = stringResource(R.string.msg_number_copied)

  BackHandler(enabled = editorState != null) {
    viewModel.closeEditor()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Text(
              text = stringResource(R.string.contacts_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = "${uiState.totalCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.testTag("contacts_theme_toggle"),
            ) {
              Icon(
                imageVector =
                  if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription =
                  stringResource(if (isDarkTheme) R.string.theme_light else R.string.theme_dark),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.weight(1f).height(44.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                  if (uiState.searchQuery.isEmpty()) {
                    Text(
                      text = stringResource(R.string.contacts_search_hint),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                    )
                  }
                  BasicTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearch,
                    textStyle =
                      MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                      ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("contacts_search_input"),
                  )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                  IconButton(
                    onClick = { viewModel.updateSearch("") },
                    modifier = Modifier.size(32.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Close,
                      contentDescription = stringResource(R.string.cd_clear_search),
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }

            FilterChip(
              selected = uiState.favoritesOnly,
              onClick = viewModel::toggleFavoritesOnly,
              label = {
                Text(
                  text = "${stringResource(R.string.filter_favorites)} (${uiState.favoriteCount})",
                  style = MaterialTheme.typography.labelMedium,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector =
                    if (uiState.favoritesOnly) Icons.Filled.Star else Icons.Outlined.StarOutline,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              modifier = Modifier.testTag("contacts_favorites_chip"),
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
      }
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = viewModel::openNewContact,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(16.dp),
        icon = { Icon(Icons.Outlined.PersonAdd, contentDescription = null) },
        text = { Text(stringResource(R.string.action_add_contact)) },
        modifier = Modifier.testTag("add_contact_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      if (uiState.contacts.isEmpty()) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                  Brush.radialGradient(
                    listOf(
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
                    )
                  )
                ),
          ) {
            Icon(
              imageVector = Icons.Outlined.Contacts,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.contacts_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.contacts_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        ) {
          items(items = uiState.contacts, key = { it.id }) { contact ->
            ContactItemCard(
              contact = contact,
              onClick = { viewModel.openEditContact(contact) },
              onToggleFavorite = { viewModel.toggleFavorite(contact) },
              onDial = {
                val dialIntent =
                  Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                context.startActivity(dialIntent)
              },
              onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("phone", contact.phoneNumber))
                scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
              },
              onDelete = { viewModel.deleteContact(contact.id) },
            )
          }
        }
      }
    }
  }

  editorState?.let { state ->
    ContactEditorDialog(
      state = state,
      onUpdate = viewModel::updateEditor,
      onSave = viewModel::saveContact,
      onDelete = {
        state.editingId?.let { viewModel.deleteContact(it) }
      },
      onDismiss = viewModel::closeEditor,
    )
  }
}

@Composable
private fun ContactItemCard(
  contact: ContactEntry,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDial: () -> Unit,
  onCopy: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("contact_card_${contact.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        val initial = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(46.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = contact.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (contact.phoneNumber.isNotBlank()) {
            Text(
              text = contact.phoneNumber,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("contact_fav_${contact.id}"),
        ) {
          Icon(
            imageVector = if (contact.favorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
            contentDescription = stringResource(R.string.filter_favorites),
            tint =
              if (contact.favorite) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (contact.identity.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Badge,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = contact.identity,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (contact.note.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = contact.note,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
      ) {
        if (contact.phoneNumber.isNotBlank()) {
          Surface(
            onClick = onDial,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Call,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.contact_call),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Surface(
            onClick = onCopy,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.contact_copy),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.action_delete),
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun ContactEditorDialog(
  state: ContactEditorState,
  onUpdate: ((ContactEditorState) -> ContactEditorState) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(18.dp),
      ) {
        Text(
          text =
            if (state.editingId == null) stringResource(R.string.action_add_contact)
            else stringResource(R.string.contacts_title),
          style = MaterialTheme.typography.titleLarge,
        )

        OutlinedTextField(
          value = state.name,
          onValueChange = { v -> onUpdate { it.copy(name = v) } },
          label = { Text(stringResource(R.string.contact_name_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("contact_name_input"),
        )

        OutlinedTextField(
          value = state.phoneNumber,
          onValueChange = { v -> onUpdate { it.copy(phoneNumber = v) } },
          label = { Text(stringResource(R.string.contact_phone_hint)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("contact_phone_input"),
        )

        OutlinedTextField(
          value = state.identity,
          onValueChange = { v -> onUpdate { it.copy(identity = v) } },
          label = { Text(stringResource(R.string.contact_identity_hint)) },
          singleLine = false,
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("contact_identity_input"),
        )

        OutlinedTextField(
          value = state.note,
          onValueChange = { v -> onUpdate { it.copy(note = v) } },
          label = { Text(stringResource(R.string.contact_note_hint)) },
          singleLine = false,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("contact_note_input"),
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Checkbox(
            checked = state.favorite,
            onCheckedChange = { checked -> onUpdate { it.copy(favorite = checked) } },
          )
          Text(
            text = stringResource(R.string.contact_favorite_label),
            style = MaterialTheme.typography.bodyMedium,
          )
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (state.editingId != null) {
            TextButton(onClick = onDelete) {
              Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }
          Row {
            TextButton(onClick = onDismiss) {
              Text(stringResource(R.string.action_cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onSave,
              modifier = Modifier.testTag("contact_save_button"),
            ) {
              Text(stringResource(R.string.action_save))
            }
          }
        }
      }
    }
  }
}
