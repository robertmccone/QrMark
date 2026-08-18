package com.qrmark.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qrmark.app.ui.QrViewModel
import com.qrmark.app.ui.home.HomeScreen
import com.qrmark.app.ui.save.ManualEntryScreen
import com.qrmark.app.ui.save.SaveScreen
import com.qrmark.app.ui.scan.ScanScreen
import com.qrmark.app.ui.theme.QrMarkTheme
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QrMarkTheme { QrMarkNavHost() }
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val SCAN = "scan"
    const val MANUAL = "manual"
    const val SAVE = "save/{data}/{format}"
    fun save(data: String, format: String) =
        "save/${data.urlEncode()}/${format.urlEncode()}"
}

private fun String.urlEncode(): String =
    URLEncoder.encode(this, StandardCharsets.UTF_8.name())

private fun String.urlDecode(): String =
    URLDecoder.decode(this, StandardCharsets.UTF_8.name())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QrMarkNavHost(vm: QrViewModel = viewModel()) {
    val navController = rememberNavController()
    val entries by vm.entries.collectAsState()
    val scope = rememberCoroutineScope()
    var showAddSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                entries = entries,
                onAdd = { showAddSheet = true },
                onDelete = { vm.delete(it) },
                onReorder = { vm.applyOrder(it) },
            )
        }

        composable(Routes.SCAN) {
            ScanScreen(
                onScanned = { data, format ->
                    navController.navigate(Routes.save(data, format)) {
                        // Drop the scanner so Back from Save returns to the list.
                        popUpTo(Routes.SCAN) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.MANUAL) {
            ManualEntryScreen(
                onBack = { navController.popBackStack() },
                onContinue = { text ->
                    navController.navigate(Routes.save(text, "QR_CODE")) {
                        popUpTo(Routes.MANUAL) { inclusive = true }
                    }
                },
            )
        }

        composable(
            Routes.SAVE,
            arguments = listOf(
                navArgument("data") { type = NavType.StringType },
                navArgument("format") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val data = backStackEntry.arguments?.getString("data")?.urlDecode().orEmpty()
            val format = backStackEntry.arguments?.getString("format")?.urlDecode().orEmpty()

            var suggested by remember(data) { mutableStateOf("") }
            var duplicateOf by remember(data) { mutableStateOf<String?>(null) }
            var nameTaken by remember(data) { mutableStateOf(false) }

            LaunchedEffect(data) {
                suggested = vm.suggestName()
                duplicateOf = vm.findByData(data)?.name
            }

            if (suggested.isNotEmpty()) {
                SaveScreen(
                    data = data,
                    format = format,
                    suggestedName = suggested,
                    duplicateOfName = duplicateOf,
                    nameTakenError = nameTaken,
                    onNameChanged = { nameTaken = false },
                    onCancel = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    },
                    onSave = { name ->
                        scope.launch {
                            val ok = vm.save(name, data, format)
                            if (ok) {
                                navController.popBackStack(Routes.HOME, inclusive = false)
                            } else {
                                nameTaken = true
                            }
                        }
                    },
                )
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                ListItem(
                    headlineContent = { Text("Scan a code") },
                    supportingContent = { Text("Use the camera to read a QR code") },
                    leadingContent = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    modifier = Modifier.clickableRow {
                        showAddSheet = false
                        navController.navigate(Routes.SCAN)
                    },
                )
                ListItem(
                    headlineContent = { Text("Create from text") },
                    supportingContent = { Text("Type text or a URL to generate a code") },
                    leadingContent = { Icon(Icons.Default.Keyboard, contentDescription = null) },
                    modifier = Modifier.clickableRow {
                        showAddSheet = false
                        navController.navigate(Routes.MANUAL)
                    },
                )
            }
        }
    }
}

private fun Modifier.clickableRow(onClick: () -> Unit): Modifier =
    this.clickable(onClick = onClick)
