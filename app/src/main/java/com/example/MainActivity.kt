package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.InboxViewModel
import com.example.ui.components.AppScaffold
import com.example.ui.components.NavigationScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebAccessScreen
import com.example.ui.theme.Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: InboxViewModel = viewModel()
            val appTheme by viewModel.appTheme.collectAsStateWithLifecycle()
            val dynamicColor by viewModel.dynamicColor.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val folders by viewModel.folders.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (appTheme) {
                "dark" -> true
                "system" -> systemDark
                else -> false
            }

            Theme(darkTheme = isDarkTheme, dynamicColor = dynamicColor) {
                var currentScreen by remember { mutableStateOf(NavigationScreen.INBOX) }

                val activeFolder = remember(folders, uiState.selectedFolderId) {
                    uiState.selectedFolderId?.let { id -> folders.firstOrNull { it.id == id } }
                }
                val inScopedCollection = currentScreen == NavigationScreen.INBOX &&
                    (activeFolder != null || uiState.isFavoritesTab || uiState.isArchiveTab)

                val topBarTitle = when {
                    currentScreen != NavigationScreen.INBOX -> currentScreen.title
                    activeFolder != null -> activeFolder.name
                    uiState.isFavoritesTab -> "Favorites"
                    uiState.isArchiveTab -> "Archive"
                    else -> "Inbox"
                }

                BackHandler(enabled = inScopedCollection) {
                    viewModel.exitCollectionView()
                    currentScreen = NavigationScreen.FOLDERS
                }

                AppScaffold(
                    currentScreen = currentScreen,
                    onNavigate = { target ->
                        if (target == NavigationScreen.INBOX && currentScreen == NavigationScreen.INBOX && inScopedCollection) {
                            viewModel.exitCollectionView()
                        }
                        currentScreen = target
                    },
                    title = topBarTitle,
                    navigationIcon = {
                        if (inScopedCollection) {
                            IconButton(
                                onClick = {
                                    viewModel.exitCollectionView()
                                    currentScreen = NavigationScreen.FOLDERS
                                },
                                modifier = Modifier.testTag("collection_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Folders"
                                )
                            }
                        }
                    }
                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        when (currentScreen) {
                            NavigationScreen.INBOX -> InboxScreen(
                                viewModel = viewModel,
                                onOpenWebAccess = { currentScreen = NavigationScreen.WEB_ACCESS },
                                onBackToFolders = {
                                    viewModel.exitCollectionView()
                                    currentScreen = NavigationScreen.FOLDERS
                                }
                            )
                            NavigationScreen.FOLDERS -> FoldersScreen(
                                viewModel = viewModel,
                                onNavigateToInbox = { currentScreen = NavigationScreen.INBOX }
                            )
                            NavigationScreen.WEB_ACCESS -> WebAccessScreen(
                                viewModel = viewModel
                            )
                            NavigationScreen.SETTINGS -> SettingsScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
