package com.example.seniorenbeheerder

import androidx.annotation.StringRes
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.filled.People
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.osmdroid.config.Configuration
import com.example.seniorenbeheerder.ui.DashboardScreen
import com.example.seniorenbeheerder.ui.FittedText
import com.example.seniorenbeheerder.ui.MAP_USER_AGENT
import com.example.seniorenbeheerder.ui.ListsScreen
import com.example.seniorenbeheerder.ui.SafetyScreen
import com.example.seniorenbeheerder.ui.SeniorBar
import com.example.seniorenbeheerder.ui.SeniorDialog
import com.example.seniorenbeheerder.ui.SettingsScreen
import com.example.seniorenbeheerder.ui.ZorgAgendaScreen
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme

class MainActivity : ComponentActivity() {
    companion object {
        /** Extra: the number ([com.example.seniorenbeheerder.data.Senior.id]) of the senior to show. */
        const val SENIOR = "senior"
    }
    // Kept by Android when the phone is rotated or the text size changes, so what the senior's phone reported stays.
    private val viewModel: SeniorenViewModel by viewModels {
        viewModelFactory { initializer { SeniorenViewModel(applicationContext) } }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Before any map is drawn: load() puts back the package name as the app's name for the map server.
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = MAP_USER_AGENT

        // From a notification about one senior: show that one.
        val senior = intent.getIntExtra(SENIOR, -1)
        if (savedInstanceState == null && senior >= 0) viewModel.show(senior)

        enableEdgeToEdge()
        setContent {
            SeniorenBeheerderTheme {
                SetupHandler(viewModel)
                SmsListener(viewModel)
                SeniorenBeheerderApp(viewModel)
            }
        }
    }
}

@Composable
fun SetupHandler(viewModel: SeniorenViewModel) {
    val context = LocalContext.current
    val permissionsEssentialMsg = stringResource(R.string.permissions_essential)
    var showPrivacyDialog by remember { mutableStateOf(!viewModel.isPrivacyAccepted) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var showPhoneSetupDialog by remember { mutableStateOf(false) }

    val requiredPermissions = remember {
        mutableListOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_PHONE_STATE
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            Toast.makeText(context, permissionsEssentialMsg, Toast.LENGTH_LONG).show()
        }
        // Check phone number after permissions
        if (viewModel.state.phoneNumber.isEmpty()) {
            showPhoneSetupDialog = true
        }
    }

    LaunchedEffect(viewModel.isPrivacyAccepted) {
        if (viewModel.isPrivacyAccepted) {
            val missingPermissions = requiredPermissions.filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }

            if (missingPermissions.isNotEmpty()) {
                showPermissionDialog = true
            } else if (viewModel.state.phoneNumber.isEmpty()) {
                showPhoneSetupDialog = true
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text(stringResource(R.string.privacy_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        stringResource(R.string.privacy_welcome),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.privacy_point_data))
                    Text(stringResource(R.string.privacy_point_sms))
                    Text(stringResource(R.string.privacy_point_location))
                    Text(stringResource(R.string.privacy_point_rights))
                    Text(stringResource(R.string.privacy_point_telegram))
                    Text(stringResource(R.string.privacy_point_updates))
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.acceptPrivacy()
                    showPrivacyDialog = false
                }) {
                    Text(stringResource(R.string.privacy_accept))
                }
            }
        )
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text(stringResource(R.string.permissions_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.permissions_text)) },
            confirmButton = {
                Button(onClick = {
                    launcher.launch(requiredPermissions.toTypedArray())
                    showPermissionDialog = false
                }) {
                    Text(stringResource(R.string.permissions_grant))
                }
            }
        )
    }

    if (showPhoneSetupDialog) {
        SeniorDialog(null, canRemove = false, isTaken = { false }, isFirst = true, onRemove = {}, onClose = {},
            onSave = { name, number, photo -> viewModel.saveSenior(viewModel.shownId, name, number, photo); showPhoneSetupDialog = false })
    }
}

@Composable
fun SmsListener(viewModel: SeniorenViewModel) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Log.d("MainActivity", "Received SMS_UPDATED broadcast")
                val body = intent?.getStringExtra("body") ?: ""
                // Only replies from a senior's phone, and only to what is shown of that senior.
                val sentAt = intent?.getLongExtra("sentAt", 0L)?.takeIf { it > 0 } ?: System.currentTimeMillis()
                viewModel.onSms(intent?.getStringExtra("sender"), body, sentAt)
            }
        }
        val filter = IntentFilter(com.example.seniorenbeheerder.sms.SmsReceiver.ACTION_SMS_UPDATED)
        // Not exported: only this app's own SmsReceiver may deliver it.
        androidx.core.content.ContextCompat.registerReceiver(context, receiver, filter, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
}

@Composable
fun SeniorenBeheerderApp(viewModel: SeniorenViewModel) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.DASHBOARD) }

    var editShown by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { SeniorBar(viewModel, Modifier.windowInsetsPadding(WindowInsets.statusBars), editShown) { editShown = false } },
        bottomBar = { TabBar(currentDestination) { currentDestination = it } }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        // Another senior: nothing that was typed or opened for the last one stays.
        key(viewModel.shownId) { when (currentDestination) {
            AppDestinations.DASHBOARD -> DashboardScreen(viewModel, modifier) { editShown = true }
            AppDestinations.LIJSTEN -> ListsScreen(viewModel, modifier)
            AppDestinations.ZORG -> ZorgAgendaScreen(viewModel, modifier)
            AppDestinations.INSTELLINGEN -> SettingsScreen(viewModel, modifier)
            AppDestinations.VEILIGHEID -> SafetyScreen(viewModel, modifier)
        } }
    }
}

@Composable
fun TabBar(current: AppDestinations, onSelect: (AppDestinations) -> Unit) {
    val labels = AppDestinations.entries.map { stringResource(it.label) }
    // Five words next to each other: past this text size the longest ("Einstellungen") no longer fit, however small they are made.
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, minOf(density.fontScale, 1.5f))) {
        NavigationBar {
            AppDestinations.entries.forEach { destination ->
                NavigationBarItem(
                    selected = current == destination,
                    onClick = { onSelect(destination) },
                    icon = { Icon(destination.icon, contentDescription = stringResource(destination.label)) },
                    label = { FittedText(stringResource(destination.label), maxLines = 1, group = labels) }
                )
            }
        }
    }
}

enum class AppDestinations(@StringRes val label: Int, val icon: ImageVector) {
    DASHBOARD(R.string.nav_dashboard, Icons.Default.Home),
    LIJSTEN(R.string.nav_contacts, Icons.Default.People),
    ZORG(R.string.nav_care, Icons.Default.DateRange),
    INSTELLINGEN(R.string.nav_settings, Icons.Default.Settings),
    VEILIGHEID(R.string.nav_safety, Icons.Default.Lock)
}
