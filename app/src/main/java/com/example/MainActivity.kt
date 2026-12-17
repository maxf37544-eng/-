package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.NotesRepository
import com.example.data.UserPreferencesRepository
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.ContactsViewModel
import com.example.ui.NotesViewModel
import com.example.ui.RemindersViewModel
import com.example.ui.SmartNotesApp
import com.example.ui.WalletViewModel
import com.example.ui.theme.SmartNotesTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    ReminderNotificationHelper.ensureChannel(applicationContext)

    val database = AppDatabase.getInstance(applicationContext)
    val prefsRepository = UserPreferencesRepository(applicationContext)
    val repository =
      NotesRepository(
        noteDao = database.noteDao(),
        contactDao = database.contactDao(),
        reminderDao = database.reminderDao(),
        transactionDao = database.transactionDao(),
        preferencesRepository = prefsRepository,
      )

    setContent {
      val notesViewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory(repository))
      val contactsViewModel: ContactsViewModel =
        viewModel(factory = ContactsViewModel.Factory(repository))
      val remindersViewModel: RemindersViewModel =
        viewModel(factory = RemindersViewModel.Factory(repository))
      val walletViewModel: WalletViewModel =
        viewModel(factory = WalletViewModel.Factory(repository))

      val uiState by notesViewModel.uiState.collectAsStateWithLifecycle()

      LaunchedEffect(uiState.isDarkTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            if (uiState.isDarkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              ),
          navigationBarStyle =
            if (uiState.isDarkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              ),
        )
      }

      SmartNotesTheme(darkTheme = uiState.isDarkTheme) {
        SmartNotesApp(
          notesViewModel = notesViewModel,
          contactsViewModel = contactsViewModel,
          remindersViewModel = remindersViewModel,
          walletViewModel = walletViewModel,
        )
      }
    }
  }
}
