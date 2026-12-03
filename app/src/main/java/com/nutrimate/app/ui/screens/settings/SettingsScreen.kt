package com.nutrimate.app.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrimate.app.ui.components.NutriMateTopBar
import com.nutrimate.app.ui.screens.favorites.FavoritesViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: ThemeViewModel = viewModel(),
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val fileMessage by favoritesViewModel.fileMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(favoritesViewModel::exportFavorites) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(favoritesViewModel::importFavorites) }

    LaunchedEffect(fileMessage) {
        fileMessage?.let {
            snackbarHostState.showSnackbar(it)
            favoritesViewModel.clearFileMessage()
        }
    }

    androidx.compose.material3.Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
        NutriMateTopBar("Settings", onBack)
        Text("Preferences", Modifier.padding(20.dp), style = MaterialTheme.typography.titleLarge)
        ListItem(
            headlineContent = { Text("Appearance") },
            supportingContent = { Text(if (darkTheme) "Dark theme" else "Light theme") },
            trailingContent = { Switch(darkTheme, { viewModel.setDarkTheme(it) }) }
        )
        Text("Your data", Modifier.padding(start = 20.dp, top = 20.dp), style = MaterialTheme.typography.titleLarge)
        Button(
            onClick = { exportLauncher.launch("nutrimate-favorites.json") },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        ) { Text("Export favorites") }
        Button(
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
            modifier = Modifier.padding(horizontal = 20.dp)
        ) { Text("Import favorites") }
        }
    }
}
