package com.example.money.pages.OnboardingScreens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.money.R
import com.example.money.data.datastore.UserPreferences
import com.example.money.viewmodels.ExpensesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.getViewModel

@Composable
fun PermissionRequestPage(
    onPermissionGranted: () -> Unit
) {
    val expensesViewModel: ExpensesViewModel = getViewModel()
    val context = LocalContext.current

    var permissionGranted by remember { mutableStateOf(false) }
    var notificationAccessGranted by remember { mutableStateOf(false) }

    val requiredPermissions = listOf(
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS
    )

    fun checkPermissions(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun isNotificationServiceEnabled(context: Context): Boolean {
        val pkgName = context.packageName
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )
        return !enabledListeners.isNullOrEmpty() && enabledListeners.contains(pkgName)
    }


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionGranted = result.values.all { it }
    }

    // Initial check
    LaunchedEffect(Unit) {
        val storedPermission = withContext(Dispatchers.IO) {
            UserPreferences.getSmsPermission(context)
        }

        if (storedPermission || checkPermissions()) {
            permissionGranted = true
        } else {
            permissionLauncher.launch(requiredPermissions.toTypedArray())
        }
    }

    // Handle permission result
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            UserPreferences.saveSmsPermission(context, true)
            expensesViewModel.setPermissionGranted(true)
            onPermissionGranted()
        }
    }

    PermissionExplanationUI(
        buttonText = if (permissionGranted) "Permission Granted" else "Grant Permission",
        onButtonClick = {
            if (!checkPermissions()) {
                permissionLauncher.launch(requiredPermissions.toTypedArray())
            } else {
                permissionGranted = true
            }
        },
        isEnabled = !permissionGranted
    )
}

@Composable
fun PermissionExplanationUI(
    title: String = "Grant SMS \nPermissions",
    description: String = "We need access to SMS to automatically read bank messages and track your expenses.",
    imageRes: Int = R.drawable.sc4,
    buttonText: String,
    onButtonClick: () -> Unit,
    isEnabled: Boolean
) {
    OnBoardingPage(
        imageRes = imageRes,
        title = title,
        description = description,
        onButtonClick = onButtonClick,
        button_text = buttonText,
        isEnabled = isEnabled,
        currentPage = 1,
        totalPages = 3
    )

}


//@Composable
//fun PermissionRequestPage(
//    onPermissionGranted: () -> Unit
//) {
//    val expensesViewModel: ExpensesViewModel = getViewModel()
//    val context = LocalContext.current
//
//    var smsPermissionGranted by remember { mutableStateOf(false) }
//    var notificationAccessGranted by remember { mutableStateOf(false) }
//
//    val requiredSmsPermissions = listOf(
//        Manifest.permission.READ_SMS,
//        Manifest.permission.RECEIVE_SMS
//    )
//
//    fun checkSmsPermissions(): Boolean {
//        return requiredSmsPermissions.all {
//            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
//        }
//    }
//
//    fun isNotificationServiceEnabled(context: Context): Boolean {
//        val pkgName = context.packageName
//        val enabledListeners = Settings.Secure.getString(
//            context.contentResolver,
//            "enabled_notification_listeners"
//        )
//        return !enabledListeners.isNullOrEmpty() && enabledListeners.contains(pkgName)
//    }
//
//    val permissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestMultiplePermissions()
//    ) { result ->
//        smsPermissionGranted = result.values.all { it }
//    }
//
//    // Initial permission check
//    LaunchedEffect(Unit) {
//        val storedPermission = withContext(Dispatchers.IO) {
//            UserPreferences.getSmsPermission(context)
//        }
//
//        smsPermissionGranted = storedPermission || checkSmsPermissions()
//        notificationAccessGranted = isNotificationServiceEnabled(context)
//
//        if (smsPermissionGranted) {
//            UserPreferences.saveSmsPermission(context, true)
//            expensesViewModel.setPermissionGranted(true)
//            onPermissionGranted()
//        }
//    }
//
//    LaunchedEffect(smsPermissionGranted) {
//        if (smsPermissionGranted) {
//            UserPreferences.saveSmsPermission(context, true)
//            expensesViewModel.setPermissionGranted(true)
//            onPermissionGranted()
//        }
//    }
//    PermissionExplanationUI(
//        buttonText = if (smsPermissionGranted) "Permission Granted" else "Grant Permission",
//        onButtonClick = {
//            if (!checkSmsPermissions()) {
//                permissionLauncher.launch(requiredSmsPermissions.toTypedArray())
//            } else {
//                smsPermissionGranted = true
//            }
//        },
//        isEnabled = !smsPermissionGranted
//    )
//}
//
//@Composable
//fun PermissionExplanationUI(
//    title: String = "Grant SMS \nPermissions",
//    description: String = "We need access to SMS to automatically read bank messages and track your expenses.",
//    imageRes: Int = R.drawable.sc4,
//    buttonText: String,
//    onButtonClick: () -> Unit,
//    isEnabled: Boolean
//) {
//    OnBoardingPage(
//        imageRes = imageRes,
//        title = title,
//        description = description,
//        onButtonClick = onButtonClick,
//        button_text = buttonText,
//        isEnabled = isEnabled,
//        currentPage = 1,
//        totalPages = 3
//    )
//
//}
