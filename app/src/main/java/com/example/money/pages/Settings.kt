package com.example.money.pages

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.money.components.custom.TableRow
import com.example.money.components.navigation.Routes
import com.example.money.data.datastore.UserPreferences
import com.example.money.data.db
import com.example.money.data.models.Category
import com.example.money.data.models.Expense
import com.example.money.data.repository.SmsExpenseRepository
import com.example.money.ui.theme.BackgroundElevated
import com.example.money.ui.theme.DividerColor
import com.example.money.ui.theme.Shapes
import com.example.money.ui.theme.TopAppBarBackground
import com.example.money.utils.shareFile
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun Settings(navController: NavController) {
//    val coroutineScope = rememberCoroutineScope()
//    var deleteConfirmationShowing by remember { mutableStateOf(false) }
//
//    // CSV Export Toast/Error state
//    val context = LocalContext.current
//    val repository = remember { SmsExpenseRepository(context) }
//
//    val permissionLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestPermission()
//    ) { isGranted ->
//        if (isGranted) {
//            coroutineScope.launch {
//                val file = repository.exportRawSmsToCsv()
//                shareFile(context, file)
//            }
//        } else {
//            Toast.makeText(context, "SMS permission required", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    val eraseAllData: () -> Unit = {
//        coroutineScope.launch {
//            db.write {
//                val expenses = query<Expense>().find()
//                val categories = query<Category>().find()
//                delete(expenses)
//                delete(categories)
//                deleteConfirmationShowing = false
//            }
//        }
//    }
//
//    Scaffold(
//        topBar = {
//            MediumTopAppBar(
//                title = { Text("Settings") },
//                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = TopAppBarBackground)
//            )
//        }
//    ) { innerPadding ->
//        Column(modifier = Modifier.padding(innerPadding)) {
//            Column(
//                modifier = Modifier
//                    .padding(16.dp)
//                    .clip(Shapes.large)
//                    .background(BackgroundElevated)
//                    .fillMaxWidth()
//            ) {
//                TableRow(
//                    label = "Categories",
//                    hasArrow = true,
//                    modifier = Modifier.clickable {
//                        navController.navigate(Routes.Categories.route)
//                    }
//                )
//                TableRow(
//                    label = "Keywords",
//                    hasArrow = true,
//                    modifier = Modifier.clickable {
//                        navController.navigate(Routes.Keywords.route)
//                    }
//                )
//                TableRow(
//                    label = "Currency Preference",
//                    hasArrow = true,
//                    modifier = Modifier.clickable {
//                        // navController.navigate("settings/currency") // Placeholder
//                    }
//                )
//                TableRow(
//                    label = "About",
//                    hasArrow = true,
//                    modifier = Modifier.clickable {
//                        // navController.navigate("settings/about")
//                    }
//                )
//
//                Divider(
//                    modifier = Modifier.padding(start = 16.dp),
//                    thickness = 1.dp,
//                    color = DividerColor
//                )
//                TableRow(
//                    label = "Export Parsed Expenses",
//                    modifier = Modifier.clickable {
//                        coroutineScope.launch {
//                            val file = repository.exportExpensesToCsv()
//                            shareFile(context, file)
//                        }
//                    }
//                )
//                TableRow(
//                    label = "Export labelled data",
//                    modifier = Modifier.clickable {
//                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS)
//                            == PackageManager.PERMISSION_GRANTED
//                        ) {
//                            coroutineScope.launch {
//                                val file = repository.exportLabeledDataCsv()
//                                shareFile(context, file)
//                            }
//                        } else {
//                            permissionLauncher.launch(Manifest.permission.READ_SMS)
//                        }
//                    }
//                )
//                TableRow(
//                    label = "Export Raw SMS",
//                    modifier = Modifier.clickable {
//                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS)
//                            == PackageManager.PERMISSION_GRANTED
//                        ) {
//                            coroutineScope.launch {
//                                val file = repository.exportRawSmsToCsv()
//                                shareFile(context, file)
//                            }
//                        } else {
//                            permissionLauncher.launch(Manifest.permission.READ_SMS)
//                        }
//                    }
//                )
//                TableRow(
//                    label = "Erase all data",
//                    isDestructive = true,
//                    modifier = Modifier.clickable {
//                        deleteConfirmationShowing = true
//                    }
//                )
//
//                if (deleteConfirmationShowing) {
//                    AlertDialog(
//                        onDismissRequest = { deleteConfirmationShowing = false },
//                        title = { Text("Are you sure?") },
//                        text = { Text("This action cannot be undone.") },
//                        confirmButton = {
//                            TextButton(onClick = eraseAllData) {
//                                Text("Delete everything")
//                            }
//                        },
//                        dismissButton = {
//                            TextButton(onClick = { deleteConfirmationShowing = false }) {
//                                Text("Cancel")
//                            }
//                        }
//                    )
//                }
//
//                // Footer Text
//                Text(
//                    text = "Made with ❤️ by Bluemix",
//                    modifier = Modifier
//                        .padding(16.dp)
//                        .fillMaxWidth(),
//                    color = MaterialTheme.colorScheme.outline,
//                    style = MaterialTheme.typography.labelSmall
//                )
//            }
//        }
//    }
////}
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun Settings(navController: NavController, viewModel: KeywordMappingViewModel = getViewModel()) {
//    val coroutineScope = rememberCoroutineScope()
//    var deleteConfirmationShowing by remember { mutableStateOf(false) }
//    val context = LocalContext.current
//    val repository = remember { SmsExpenseRepository(context) }
//
//    val permissionLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestPermission()
//    ) { isGranted ->
//        if (isGranted) {
//            coroutineScope.launch {
//                val file = repository.exportRawSmsToCsv()
//                shareFile(context, file)
//            }
//        } else {
//            Toast.makeText(context, "SMS permission required", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    val eraseAllData: () -> Unit = {
//        coroutineScope.launch {
//            db.write {
//                delete(query<Expense>().find())
//                delete(query<Category>().find())
//                deleteConfirmationShowing = false
//            }
//        }
//    }
//
//    Scaffold(
//        topBar = {
//            MediumTopAppBar(
//                title = { Text("Settings") },
//                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = TopAppBarBackground)
//            )
//        }
//    ) { innerPadding ->
//        Column(modifier = Modifier.padding(innerPadding)) {
//            Column(
//                modifier = Modifier
//                    .padding(16.dp)
//                    .clip(Shapes.large)
//                    .background(BackgroundElevated)
//                    .fillMaxWidth()
//            ) {
//                // 🎯 Navigation Shortcuts
//                TableRow(label = "Categories", hasArrow = true, modifier = Modifier.clickable {
//                    navController.navigate(Routes.Categories.route)
//                })
//                TableRow(label = "Keywords", hasArrow = true, modifier = Modifier.clickable {
//                    navController.navigate(Routes.Keywords.route)
//                })
//                TableRow(label = "Currency Preference", hasArrow = true, modifier = Modifier.clickable {})
//                TableRow(label = "About", hasArrow = true, modifier = Modifier.clickable {})
//
//                Divider(Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = DividerColor)
//
//                // 📦 Data Tools
//                Text(
//                    "Data Tools",
//                    style = MaterialTheme.typography.titleSmall,
//                    modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp)
//                )
//
//                TableRow(label = "Reapply Keyword Mappings", modifier = Modifier.clickable {
//                    coroutineScope.launch {
//                        viewModel.reapplyAllKeywordMappings()
//                        Toast.makeText(context, "Mappings reapplied successfully", Toast.LENGTH_SHORT).show()
//                    }
//                })
//                TableRow(label = "Export Parsed Expenses", modifier = Modifier.clickable {
//                    coroutineScope.launch {
//                        val file = repository.exportExpensesToCsv()
//                        shareFile(context, file)
//                    }
//                })
//                TableRow(label = "Export Labelled Data", modifier = Modifier.clickable {
//                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS)
//                        == PackageManager.PERMISSION_GRANTED
//                    ) {
//                        coroutineScope.launch {
//                            val file = repository.exportLabeledDataCsv()
//                            shareFile(context, file)
//                        }
//                    } else permissionLauncher.launch(Manifest.permission.READ_SMS)
//                })
//                TableRow(label = "Export Raw SMS", modifier = Modifier.clickable {
//                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS)
//                        == PackageManager.PERMISSION_GRANTED
//                    ) {
//                        coroutineScope.launch {
//                            val file = repository.exportRawSmsToCsv()
//                            shareFile(context, file)
//                        }
//                    } else permissionLauncher.launch(Manifest.permission.READ_SMS)
//                })
//
//                Divider(Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = DividerColor)
//
//                // ❌ Danger Zone
//                TableRow(
//                    label = "Erase all data",
//                    isDestructive = true,
//                    modifier = Modifier.clickable { deleteConfirmationShowing = true }
//                )
//
//                if (deleteConfirmationShowing) {
//                    AlertDialog(
//                        onDismissRequest = { deleteConfirmationShowing = false },
//                        title = { Text("Are you sure?") },
//                        text = { Text("This action cannot be undone.") },
//                        confirmButton = {
//                            TextButton(onClick = eraseAllData) {
//                                Text("Delete everything")
//                            }
//                        },
//                        dismissButton = {
//                            TextButton(onClick = { deleteConfirmationShowing = false }) {
//                                Text("Cancel")
//                            }
//                        }
//                    )
//                }
//
//                Text(
//                    text = "Made with ❤️ by Bluemix",
//                    modifier = Modifier.padding(16.dp),
//                    color = MaterialTheme.colorScheme.outline,
//                    style = MaterialTheme.typography.labelSmall
//                )
//            }
//        }
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Settings(
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { SmsExpenseRepository(context) }

    var deleteConfirmation by remember { mutableStateOf(false) }
    val smsToggle = remember { mutableStateOf(false) }
    val notifToggle = remember { mutableStateOf(false) }

    val hasSmsPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }
    val hasNotificationPermission = remember {
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }

    // Load parsing preferences
    LaunchedEffect(Unit) {
        smsToggle.value = UserPreferences.getSmsParsingEnabled(context).first()
        notifToggle.value = UserPreferences.getNotificationParsingEnabled(context).first()
    }

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = TopAppBarBackground)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .clip(Shapes.large)
                    .background(BackgroundElevated)
                    .fillMaxWidth()
            ) {
                // Navigation and tools
                TableRow(label = "Categories", hasArrow = true, modifier = Modifier.clickable {
                    navController.navigate(Routes.Categories.route)
                })
                TableRow(label = "Keywords", hasArrow = true, modifier = Modifier.clickable {
                    navController.navigate(Routes.Keywords.route)
                })

                Divider(Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = DividerColor)

                // Toggles for parsing
                TableRow(
                    label = "Enable SMS Parsing (${if (hasSmsPermission) "Granted" else "No Permission"})",
                    content = {
                        Switch(
                            checked = smsToggle.value,
                            onCheckedChange = {
                                smsToggle.value = it
                                scope.launch {
                                    UserPreferences.setSmsParsingEnabled(context, it)
                                }
                            },
                            enabled = hasSmsPermission
                        )
                    }
                )

                TableRow(
                    label = "Enable Notification Parsing (${if (hasNotificationPermission) "Granted" else "No Permission"})",
                    content = {
                        Switch(
                            checked = notifToggle.value,
                            onCheckedChange = {
                                notifToggle.value = it
                                scope.launch {
                                    UserPreferences.setNotificationParsingEnabled(context, it)
                                }
                            },
                            enabled = hasNotificationPermission
                        )
                    }
                )

                Divider(Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = DividerColor)

                TableRow(label = "Export Expenses", modifier = Modifier.clickable {
                    scope.launch {
                        val file = repository.exportExpensesToCsv()
                        shareFile(context, file)
                    }
                })

                TableRow(
                    label = "Erase all data",
                    isDestructive = true,
                    modifier = Modifier.clickable {
                        deleteConfirmation = true
                    })

                if (deleteConfirmation) {
                    AlertDialog(
                        onDismissRequest = { deleteConfirmation = false },
                        title = { Text("Confirm Deletion") },
                        text = { Text("This will delete all expenses and categories.") },
                        confirmButton = {
                            TextButton(onClick = {
                                scope.launch {
                                    db.write {
                                        delete(db.query<Expense>().find())
                                        delete(db.query<Category>().find())
                                    }
                                    deleteConfirmation = false
                                }
                            }) { Text("Delete All") }
                        },
                        dismissButton = {
                            TextButton(onClick = { deleteConfirmation = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                Text(
                    "Made with ❤️ by Bluemix",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.outline,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

