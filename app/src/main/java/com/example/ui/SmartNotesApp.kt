package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppTab
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.WalletScreen

private data class TabItem(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val appTabs =
  listOf(
    TabItem(
      tab = AppTab.NOTES,
      labelRes = R.string.tab_notes,
      selectedIcon = Icons.Filled.Description,
      unselectedIcon = Icons.Outlined.Description,
      testTag = "tab_notes",
    ),
    TabItem(
      tab = AppTab.CONTACTS,
      labelRes = R.string.tab_contacts,
      selectedIcon = Icons.Filled.Contacts,
      unselectedIcon = Icons.Outlined.Contacts,
      testTag = "tab_contacts",
    ),
    TabItem(
      tab = AppTab.REMINDERS,
      labelRes = R.string.tab_reminders,
      selectedIcon = Icons.Filled.Alarm,
      unselectedIcon = Icons.Outlined.Alarm,
      testTag = "tab_reminders",
    ),
    TabItem(
      tab = AppTab.WALLET,
      labelRes = R.string.tab_wallet,
      selectedIcon = Icons.Filled.AccountBalanceWallet,
      unselectedIcon = Icons.Outlined.AccountBalanceWallet,
      testTag = "tab_wallet",
    ),
  )

@Composable
fun SmartNotesApp(
  notesViewModel: NotesViewModel,
  contactsViewModel: ContactsViewModel,
  remindersViewModel: RemindersViewModel,
  walletViewModel: WalletViewModel,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.NOTES) }
  val notesUiState by notesViewModel.uiState.collectAsStateWithLifecycle()

  BackHandler(enabled = currentTab != AppTab.NOTES) {
    currentTab = AppTab.NOTES
  }

  val tabContent: @Composable () -> Unit = {
    when (currentTab) {
      AppTab.NOTES -> NotebookScreen(viewModel = notesViewModel)
      AppTab.CONTACTS ->
        ContactsScreen(
          viewModel = contactsViewModel,
          isDarkTheme = notesUiState.isDarkTheme,
          onToggleTheme = notesViewModel::toggleTheme,
        )
      AppTab.REMINDERS ->
        RemindersScreen(
          viewModel = remindersViewModel,
          isDarkTheme = notesUiState.isDarkTheme,
          onToggleTheme = notesViewModel::toggleTheme,
        )
      AppTab.WALLET ->
        WalletScreen(
          viewModel = walletViewModel,
          isDarkTheme = notesUiState.isDarkTheme,
          onToggleTheme = notesViewModel::toggleTheme,
        )
    }
  }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val isExpanded = maxWidth >= 840.dp

    if (isExpanded) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding(),
        ) {
          appTabs.forEach { item ->
            val selected = currentTab == item.tab
            NavigationRailItem(
              selected = selected,
              onClick = { currentTab = item.tab },
              icon = {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = stringResource(item.labelRes),
                )
              },
              label = { Text(stringResource(item.labelRes)) },
              modifier = Modifier.testTag(item.testTag),
            )
          }
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outline)
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
          tabContent()
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            appTabs.forEach { item ->
              val selected = currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = item.tab },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(stringResource(item.labelRes)) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          tabContent()
        }
      }
    }
  }
}
