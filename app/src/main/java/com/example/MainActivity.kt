package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddEditContactDialog
import com.example.ui.components.ContactDetailSheet
import com.example.ui.screens.*
import com.example.ui.theme.PhoneTheme
import com.example.viewmodel.PhoneTab
import com.example.viewmodel.PhoneViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhoneTheme {
                PhoneApp()
            }
        }
    }
}

@Composable
fun PhoneApp(
    viewModel: PhoneViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val incomingCall by viewModel.incomingCall.collectAsStateWithLifecycle()
    val selectedContact by viewModel.selectedContactForDetail.collectAsStateWithLifecycle()
    val contactDialogState by viewModel.contactDialogState.collectAsStateWithLifecycle()

    val missedCallsCount by viewModel.missedCallsCount.collectAsStateWithLifecycle()
    val unreadVoicemailCount by viewModel.unreadVoicemailCount.collectAsStateWithLifecycle()

    // Runtime Permission Request for CALL_PHONE
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Permissions handled
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CALL_PHONE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.testTag("phone_bottom_nav"),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 3.dp
                ) {
                    val tabs = listOf(
                        NavTabItem(PhoneTab.FAVORITES, Icons.Filled.Star, Icons.Outlined.StarOutline, "Favorites"),
                        NavTabItem(PhoneTab.RECENTS, Icons.Filled.History, Icons.Outlined.History, "Recents", badgeCount = missedCallsCount),
                        NavTabItem(PhoneTab.CONTACTS, Icons.Filled.Contacts, Icons.Outlined.Contacts, "Contacts"),
                        NavTabItem(PhoneTab.KEYPAD, Icons.Filled.Dialpad, Icons.Outlined.Dialpad, "Keypad"),
                        NavTabItem(PhoneTab.VOICEMAIL, Icons.Filled.Voicemail, Icons.Outlined.Voicemail, "Voicemail", badgeCount = unreadVoicemailCount)
                    )

                    tabs.forEach { item ->
                        val selected = currentTab == item.tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.setTab(item.tab) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.badgeCount > 0) {
                                            Badge {
                                                Text(text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                }
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    PhoneTab.FAVORITES -> FavoritesScreen(viewModel = viewModel)
                    PhoneTab.RECENTS -> RecentsScreen(viewModel = viewModel)
                    PhoneTab.CONTACTS -> ContactsScreen(viewModel = viewModel)
                    PhoneTab.KEYPAD -> KeypadScreen(viewModel = viewModel)
                    PhoneTab.VOICEMAIL -> VoicemailScreen(viewModel = viewModel)
                }
            }
        }

        // Contact Detail Sheet
        selectedContact?.let { contact ->
            ContactDetailSheet(
                contact = contact,
                onDismiss = { viewModel.selectContactForDetail(null) },
                onCallClick = { viewModel.startCall(contact.name, contact.phoneNumber) },
                onEditClick = {
                    viewModel.openEditContactDialog(contact)
                },
                onDeleteClick = {
                    viewModel.deleteContact(contact)
                },
                onFavoriteToggle = {
                    viewModel.toggleFavorite(contact)
                }
            )
        }

        // Add / Edit Contact Dialog
        contactDialogState?.let { state ->
            AddEditContactDialog(
                contact = state.contact,
                initialPhone = state.initialPhone,
                onDismiss = { viewModel.dismissContactDialog() },
                onSave = { name, phone, email, label, isFavorite, notes ->
                    viewModel.saveContact(name, phone, email, label, isFavorite, notes)
                }
            )
        }

        // Active In-Call Fullscreen Overlay
        AnimatedVisibility(
            visible = activeCall != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            activeCall?.let { call ->
                ActiveCallScreen(
                    callState = call,
                    viewModel = viewModel
                )
            }
        }

        // Incoming Call Fullscreen Overlay
        AnimatedVisibility(
            visible = incomingCall != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            incomingCall?.let { incoming ->
                IncomingCallScreen(
                    incomingState = incoming,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavTabItem(
    val tab: PhoneTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val badgeCount: Int = 0
)
