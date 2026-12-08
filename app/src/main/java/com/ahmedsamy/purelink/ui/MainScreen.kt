package com.ahmedsamy.purelink.ui

import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedsamy.purelink.MainViewModel
import com.ahmedsamy.purelink.ToastMessage
import com.ahmedsamy.purelink.R
import com.ahmedsamy.purelink.UpdateStatus
import com.ahmedsamy.purelink.ui.components.SettingsSwitch
import com.ahmedsamy.purelink.ui.components.TerminalCard
import com.ahmedsamy.purelink.ui.theme.ButtonActive
import com.ahmedsamy.purelink.ui.theme.ButtonInactive
import com.ahmedsamy.purelink.ui.theme.ButtonInactiveLabel
import com.ahmedsamy.purelink.ui.theme.ButtonLabel
import com.ahmedsamy.purelink.ui.theme.ButtonSecondary
import com.ahmedsamy.purelink.ui.theme.ButtonSecondaryLabel
import com.ahmedsamy.purelink.ui.theme.DividerDark
import com.ahmedsamy.purelink.ui.theme.DividerMedium
import com.ahmedsamy.purelink.ui.theme.StatusPaused
import com.ahmedsamy.purelink.ui.theme.TerminalCardBackground
import com.ahmedsamy.purelink.ui.theme.TerminalGreen
import com.ahmedsamy.purelink.ui.theme.TextHint
import com.ahmedsamy.purelink.ui.theme.TextLighter
import com.ahmedsamy.purelink.ui.theme.TextMuted
import com.ahmedsamy.purelink.ui.theme.TextPrimary
import com.ahmedsamy.purelink.ui.theme.TextSecondary
import com.ahmedsamy.purelink.utils.FeedbackUtils
import com.ahmedsamy.purelink.utils.SafeResources

enum class Screen {
    HOME, HISTORY, IGNORE_LIST, WELCOME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onServiceClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onWhatsAppClick: (String) -> Unit,
    onTelegramClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val animationsEnabled = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    // One scroll position per tab, kept across tab switches and configuration changes.
    val dashboardScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val toolsScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val settingsScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { toast ->
            val message = try {
                when (toast) {
                    is ToastMessage.Resource ->
                        SafeResources.plainText(context, toast.resId, *toast.args.toTypedArray())
                    is ToastMessage.Quantity ->
                        SafeResources.quantityText(context, toast.resId, toast.quantity, *toast.args.toTypedArray())
                    is ToastMessage.Literal -> toast.message
                }
            } catch (_: Exception) {
                // A broken or missing translation must never take the app down.
                ""
            }
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
            viewModel.clearToast()
        }
    }

    when (uiState.updateStatus) {
        UpdateStatus.LOADING -> {
            LaunchedEffect(Unit) {
                Toast.makeText(context, context.getString(R.string.checking_updates), Toast.LENGTH_SHORT).show()
            }
        }
        UpdateStatus.SUCCESS -> {
            AlertDialog(
                onDismissRequest = { viewModel.resetUpdateStatus() },
                title = { Text(text = stringResource(R.string.update_success_title), fontFamily = FontFamily.Monospace, color = TerminalGreen) },
                text = { Text(stringResource(R.string.update_success_msg), color = TextPrimary) },
                confirmButton = {
                    TextButton(onClick = { viewModel.resetUpdateStatus() }) {
                        Text(stringResource(R.string.btn_ok), color = TerminalGreen)
                    }
                },
                containerColor = TerminalCardBackground,
                textContentColor = TextPrimary
            )
        }
        UpdateStatus.ERROR -> {
            AlertDialog(
                onDismissRequest = { viewModel.resetUpdateStatus() },
                title = { Text(text = stringResource(R.string.update_failed_title), fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.error) },
                text = { Text(stringResource(R.string.update_failed_msg), color = TextPrimary) },
                confirmButton = {
                    TextButton(onClick = { viewModel.resetUpdateStatus() }) {
                        Text(stringResource(R.string.btn_ok), color = MaterialTheme.colorScheme.error)
                    }
                },
                containerColor = TerminalCardBackground,
                textContentColor = TextPrimary
            )
        }
        else -> {}
    }

    if (uiState.showAccessibilityDisclosure) {
        AccessibilityDisclosureDialog(
            onAgree = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.dismissAccessibilityDisclosure()
                onServiceClick()
            },
            onDecline = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.dismissAccessibilityDisclosure()
            }
        )
    }

    if (uiState.showSmartCommandsHelp) {
        SmartCommandsHelpDialog(
            onDismiss = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.dismissSmartCommandsHelp()
            }
        )
    }

    if (uiState.showRatingDialog) {
        AlertDialog(
            onDismissRequest = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.dismissRatingDialog()
            },
            title = { Text(text = stringResource(R.string.rating_title), fontFamily = FontFamily.Monospace, color = TextPrimary) },
            text = { Text(stringResource(R.string.rating_message), color = TextPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        FeedbackUtils.performHapticFeedback(context)
                        viewModel.openRatingStore()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
                ) {
                    Text(stringResource(R.string.btn_rate_now), color = ButtonLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    FeedbackUtils.performHapticFeedback(context)
                    viewModel.dismissRatingDialog()
                }) {
                    Text(stringResource(R.string.btn_not_now), color = TextSecondary)
                }
            },
            containerColor = TerminalCardBackground,
            textContentColor = TextPrimary
        )
    }

    if (uiState.showDonationDialog) {
        AlertDialog(
            onDismissRequest = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.dismissDonationDialog()
            },
            title = { Text(text = stringResource(R.string.donate_title), fontFamily = FontFamily.Monospace, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.donate_message), color = TextPrimary)
                    Button(
                        onClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.dismissDonationDialog()
                            viewModel.openPayPal()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
                    ) {
                        Text(stringResource(R.string.btn_paypal), color = ButtonLabel)
                    }
                    Button(
                        onClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.dismissDonationDialog()
                            viewModel.openInstaPay()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
                    ) {
                        Text(stringResource(R.string.btn_instapay), color = ButtonLabel)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    FeedbackUtils.performHapticFeedback(context)
                    viewModel.dismissDonationDialog()
                }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            },
            containerColor = TerminalCardBackground,
            textContentColor = TextPrimary
        )
    }

    if (uiState.showWelcome) {
        WelcomeScreen(
            showBack = false,
            onBack = {},
            onStart = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.markWelcomeSeen()
            },
            onEnableService = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.markWelcomeSeen()
                viewModel.requestAccessibilityDisclosure()
            }
        )
    } else if (currentScreen == Screen.WELCOME) {
        WelcomeScreen(
            showBack = true,
            onBack = {
                FeedbackUtils.performHapticFeedback(context)
                currentScreen = Screen.HOME
            },
            onStart = {
                FeedbackUtils.performHapticFeedback(context)
                currentScreen = Screen.HOME
            },
            onEnableService = {
                FeedbackUtils.performHapticFeedback(context)
                currentScreen = Screen.HOME
                viewModel.requestAccessibilityDisclosure()
            }
        )
    } else if (currentScreen == Screen.IGNORE_LIST) {
        IgnoreListScreen(
            viewModel = viewModel,
            onBackClick = {
                FeedbackUtils.performHapticFeedback(context)
                currentScreen = Screen.HOME
            }
        )
    } else if (currentScreen == Screen.HISTORY) {
        HistoryScreen(
            viewModel = viewModel,
            onBackClick = {
                FeedbackUtils.performHapticFeedback(context)
                currentScreen = Screen.HOME
            },
            onCopyClick = { viewModel.copyToClipboard(it) },
            onOpenClick = {
                FeedbackUtils.performHapticFeedback(context)
                viewModel.openUrl(it)
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                PureLinkTopBar(
                    onHistoryClick = {
                        FeedbackUtils.performHapticFeedback(context)
                        currentScreen = Screen.HISTORY
                    }
                )
            },
            bottomBar = {
                PureLinkBottomBar(
                    selectedTab = uiState.selectedTab,
                    vibrateEnabled = uiState.vibrateEnabled,
                    onTabSelected = { viewModel.setSelectedTab(it) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                AnimatedContent(
                    targetState = uiState.selectedTab,
                    transitionSpec = {
                        val duration = if (animationsEnabled) 55 else 0
                        (fadeIn(tween(duration)) +
                                slideInVertically(
                                    animationSpec = tween(duration),
                                    initialOffsetY = { height -> if (animationsEnabled) height / 22 else 0 }
                                )) togetherWith
                                (fadeOut(tween(duration)) +
                                        slideOutVertically(
                                            animationSpec = tween(duration),
                                            targetOffsetY = { height -> if (animationsEnabled) -height / 22 else 0 }
                                        ))
                    },
                    label = "tab_content"
                ) { tab ->
                when (tab) {
                    0 -> DashboardTab(
                        scrollState = dashboardScroll,
                        isMonitoringActive = uiState.isMonitoringActive,
                        cleanCount = uiState.cleanCount,
                        unshortenCount = uiState.unshortenCount,
                        filterCount = uiState.filterCount,
                        ignoredCount = uiState.ignoreList.size,
                        inputText = uiState.inputText,
                        isResolving = uiState.isResolving,
                        onPauseResumeClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.toggleMonitoring()
                        },
                        onInputChange = viewModel::updateInputText,
                        onPasteClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.pasteFromClipboard()
                        },
                        onExecuteClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.executeClean()
                        },
                        onClearInput = {
                            viewModel.updateInputText("")
                        }
                    )
                    1 -> ToolsTab(
                        scrollState = toolsScroll,
                        inputText = uiState.inputText,
                        outputText = uiState.toolsOutputText,
                        onInputChange = viewModel::updateInputText,
                        onPasteClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.pasteFromClipboard()
                        },
                        onClearInput = {
                            viewModel.updateInputText("")
                        },
                        onCopyOutput = {
                            viewModel.copyToClipboard(uiState.toolsOutputText)
                        },
                        onClearOutput = {
                            viewModel.clearToolsOutput()
                        },
                        onWhatsAppClick = {
                            onWhatsAppClick(uiState.inputText)
                        },
                        onTelegramClick = {
                            onTelegramClick(uiState.inputText)
                        },
                        onBase64Encode = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.encodeBase64()
                        },
                        onBase64Decode = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.decodeBase64()
                        },
                        onGenerateUuid = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.generateUuid()
                        },
                        onUrlEncode = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.urlEncodeInput()
                        },
                        onUrlDecode = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.urlDecodeInput()
                        },
                        onDirectLink = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.convertDirectLink()
                        }
                    )
                    2 -> SettingsTab(
                        scrollState = settingsScroll,
                        isServiceEnabled = uiState.isServiceEnabled,
                        unshortenEnabled = uiState.unshortenEnabled,
                        youtubeShortsEnabled = uiState.youtubeShortsEnabled,
                        cloudBoostEnabled = uiState.cloudBoostEnabled,
                        smartCommandsEnabled = uiState.smartCommandsEnabled,
                        ignoreList = uiState.ignoreList,
                        vibrateEnabled = uiState.vibrateEnabled,
                        soundEnabled = uiState.soundEnabled,
                        toastEnabled = uiState.toastEnabled,
                        selectedLanguage = uiState.selectedLanguage,
                        selectedTheme = uiState.selectedTheme,
                        onServiceClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            if (uiState.isServiceEnabled) onServiceClick() else viewModel.requestAccessibilityDisclosure()
                        },
                        onBatteryClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            onBatteryClick()
                        },
                        onAppGuideClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            currentScreen = Screen.WELCOME
                        },
                        onUnshortenChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setUnshortenEnabled(it)
                        },
                        onYoutubeShortsChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setYoutubeShortsEnabled(it)
                        },
                        onCloudBoostChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setCloudBoostEnabled(it)
                        },
                        onSmartCommandsChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setSmartCommandsEnabled(it)
                        },
                        onSmartCommandsHelpClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.showSmartCommandsHelp()
                        },
                        onIgnoreListClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            currentScreen = Screen.IGNORE_LIST
                        },
                        onVibrateChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setVibrateEnabled(it)
                        },
                        onSoundChange = {
                            viewModel.setSoundEnabled(it)
                            if (it) FeedbackUtils.performHapticFeedback(context)
                        },
                        onToastChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setToastEnabled(it)
                        },
                        onLanguageChange = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.setLanguage(it)
                        },
                        onThemeChange = {
                            viewModel.setTheme(it)
                        },
                        onUpdateFilters = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.updateRules()
                        },
                        onGitHubClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.openRepo()
                        },
                        onRateClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.rateApp()
                        },
                        onDonateClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.showDonationDialog()
                        },
                        onShareClick = {
                            FeedbackUtils.performHapticFeedback(context)
                            viewModel.shareApp()
                        }
                    )
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PureLinkTopBar(onHistoryClick: () -> Unit) {
    val context = LocalContext.current

    TopAppBar(
        title = {
            Text(
                text = ">_ " + stringResource(R.string.app_title),
                color = TerminalGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        },
        actions = {
            IconButton(onClick = {
                FeedbackUtils.performHapticFeedback(context)
                onHistoryClick()
            }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.desc_history_icon),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
private fun PureLinkBottomBar(selectedTab: Int, vibrateEnabled: Boolean, onTabSelected: (Int) -> Unit) {
    val context = LocalContext.current
    val tabs = listOf(
        Triple(Icons.Default.Home, R.string.tab_dashboard, R.string.tab_dashboard),
        Triple(Icons.Default.Build, R.string.tab_tools, R.string.tab_tools),
        Triple(Icons.Default.Settings, R.string.tab_settings, R.string.tab_settings)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        tabs.forEachIndexed { index, (icon, labelRes, descRes) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = {
                    if (vibrateEnabled) FeedbackUtils.performHapticFeedback(context)
                    onTabSelected(index)
                },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(descRes),
                        tint = if (selectedTab == index) MaterialTheme.colorScheme.primary else TextSecondary
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        color = if (selectedTab == index) MaterialTheme.colorScheme.primary else TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                )
            )
        }
    }
}

@Composable
private fun DashboardTab(
    isMonitoringActive: Boolean,
    cleanCount: Int,
    unshortenCount: Int,
    filterCount: Int,
    ignoredCount: Int,
    inputText: String,
    isResolving: Boolean,
    onPauseResumeClick: () -> Unit,
    onInputChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onExecuteClick: () -> Unit,
    onClearInput: () -> Unit,
    scrollState: ScrollState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PowerButton(
                isActive = isMonitoringActive,
                onClick = onPauseResumeClick
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        StatsGrid(
            cleanCount = cleanCount,
            unshortenCount = unshortenCount,
            filterCount = filterCount,
            ignoredCount = ignoredCount
        )

        Spacer(modifier = Modifier.height(20.dp))

        InputCard(
            inputText = inputText,
            isResolving = isResolving,
            onInputChange = onInputChange,
            onPasteClick = onPasteClick,
            onExecuteClick = onExecuteClick,
            onClearInput = onClearInput,
            showClearButton = true
        )

        Spacer(modifier = Modifier.height(24.dp))
        // Extra clearance so the input card's bottom border is not clipped by the navigation bar.
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PowerButton(isActive: Boolean, onClick: () -> Unit) {
    val statusText = if (isActive) stringResource(R.string.system_online) else stringResource(R.string.system_offline)
    val statusColor = if (isActive) MaterialTheme.colorScheme.primary else StatusPaused
    val desc = "$statusText, ${stringResource(R.string.monitoring_label)}"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(role = Role.Button) { onClick() }
            .padding(16.dp)
            .semantics { contentDescription = desc }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .then(
                        if (!isActive) Modifier.border(
                            width = 3.dp,
                            color = statusColor,
                            shape = CircleShape
                        ) else Modifier
                    ),
                color = if (isActive) statusColor else MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                tonalElevation = if (isActive) 8.dp else 0.dp,
                shadowElevation = if (isActive) 12.dp else 0.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isActive) "ON" else "OFF",
                        color = if (isActive) MaterialTheme.colorScheme.surface else statusColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = statusText,
            color = statusColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun StatsGrid(cleanCount: Int, unshortenCount: Int, filterCount: Int, ignoredCount: Int) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                icon = Icons.Filled.CheckCircle,
                label = stringResource(R.string.stat_cleaned),
                value = cleanCount.toString(),
                contentDesc = context.getString(R.string.stat_cleaned) + ": $cleanCount",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Filled.Link,
                label = stringResource(R.string.stat_unshortened),
                value = unshortenCount.toString(),
                contentDesc = context.getString(R.string.stat_unshortened) + ": $unshortenCount",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                icon = Icons.Filled.FilterAlt,
                label = stringResource(R.string.stat_filters),
                value = filterCount.toString(),
                contentDesc = context.getString(R.string.stat_filters) + ": $filterCount",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Filled.Block,
                label = stringResource(R.string.stat_ignored),
                value = ignoredCount.toString(),
                contentDesc = context.getString(R.string.stat_ignored) + ": $ignoredCount",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatCard(icon: ImageVector, label: String, value: String, contentDesc: String, modifier: Modifier = Modifier) {
    TerminalCard(modifier = modifier.semantics { contentDescription = contentDesc }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun InputCard(
    inputText: String,
    isResolving: Boolean,
    onInputChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onExecuteClick: () -> Unit,
    onClearInput: () -> Unit = {},
    showClearButton: Boolean = false
) {
    val inputDesc = stringResource(R.string.input_field_desc)

    TerminalCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .semantics {
                            contentDescription = inputDesc
                        },
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Monospace
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.input_hint),
                                    color = TextHint,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                if (showClearButton && inputText.isNotEmpty()) {
                    TextButton(onClick = onClearInput) {
                        Text(
                            text = stringResource(R.string.btn_clear),
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DividerMedium)

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onPasteClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
                ) {
                    Text(
                        text = stringResource(R.string.btn_paste),
                        color = ButtonSecondaryLabel,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onExecuteClick,
                    modifier = Modifier.weight(1f),
                    enabled = !isResolving,
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
                ) {
                    Text(
                        text = if (isResolving) stringResource(R.string.btn_resolving) else stringResource(R.string.btn_execute),
                        color = ButtonLabel,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolsTab(
    inputText: String,
    outputText: String,
    onInputChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onClearInput: () -> Unit,
    onCopyOutput: () -> Unit,
    onClearOutput: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onTelegramClick: () -> Unit,
    onBase64Encode: () -> Unit,
    onBase64Decode: () -> Unit,
    onGenerateUuid: () -> Unit,
    onUrlEncode: () -> Unit,
    onUrlDecode: () -> Unit,
    onDirectLink: () -> Unit,
    scrollState: ScrollState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        InputCard(
            inputText = inputText,
            isResolving = false,
            onInputChange = onInputChange,
            onPasteClick = onPasteClick,
            onExecuteClick = {},
            onClearInput = onClearInput,
            showClearButton = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                val outputDesc = stringResource(R.string.output_field_desc)
                Text(
                    text = outputDesc,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.semantics { contentDescription = outputDesc }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (outputText.isEmpty()) stringResource(R.string.output_hint) else outputText,
                    color = if (outputText.isEmpty()) TextHint else MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onCopyOutput,
                        modifier = Modifier.weight(1f),
                        enabled = outputText.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_copy),
                            color = ButtonLabel,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onClearOutput,
                        modifier = Modifier.weight(1f),
                        enabled = outputText.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_clear),
                            color = ButtonSecondaryLabel,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_social_utilities),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onWhatsAppClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
            ) {
                Icon(
                    imageVector = Icons.Filled.Forum,
                    contentDescription = null,
                    tint = ButtonLabel,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_wa),
                    color = ButtonLabel,
                    fontFamily = FontFamily.Monospace
                )
            }
            Button(
                onClick = onTelegramClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = ButtonSecondaryLabel,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_tg),
                    color = ButtonSecondaryLabel,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_dev_tools),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onBase64Encode,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = ButtonLabel,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_b64e),
                    color = ButtonLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            Button(
                onClick = onBase64Decode,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
            ) {
                Icon(
                    imageVector = Icons.Filled.LockOpen,
                    contentDescription = null,
                    tint = ButtonSecondaryLabel,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_b64d),
                    color = ButtonSecondaryLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onGenerateUuid,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonInactive)
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = ButtonInactiveLabel,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_uuid),
                    color = ButtonInactiveLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onUrlEncode,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
            ) {
                Text(
                    text = stringResource(R.string.btn_url_encode),
                    color = ButtonLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            Button(
                onClick = onUrlDecode,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
            ) {
                Text(
                    text = stringResource(R.string.btn_url_decode),
                    color = ButtonSecondaryLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onDirectLink,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonInactive)
            ) {
                Text(
                    text = stringResource(R.string.btn_direct_link),
                    color = ButtonInactiveLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTab(
    isServiceEnabled: Boolean,
    unshortenEnabled: Boolean,
    youtubeShortsEnabled: Boolean,
    cloudBoostEnabled: Boolean,
    smartCommandsEnabled: Boolean,
    ignoreList: Set<String>,
    vibrateEnabled: Boolean,
    soundEnabled: Boolean,
    toastEnabled: Boolean,
    selectedLanguage: String,
    selectedTheme: String,
    onServiceClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onAppGuideClick: () -> Unit,
    onUnshortenChange: (Boolean) -> Unit,
    onYoutubeShortsChange: (Boolean) -> Unit,
    onCloudBoostChange: (Boolean) -> Unit,
    onSmartCommandsChange: (Boolean) -> Unit,
    onSmartCommandsHelpClick: () -> Unit,
    onIgnoreListClick: () -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onToastChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onUpdateFilters: () -> Unit,
    onGitHubClick: () -> Unit,
    onRateClick: () -> Unit,
    onDonateClick: () -> Unit,
    onShareClick: () -> Unit,
    scrollState: ScrollState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = stringResource(R.string.section_lang_theme),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                LanguageSelector(
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = onLanguageChange
                )
                HorizontalDivider(color = DividerDark)
                ThemeSelector(
                    selectedTheme = selectedTheme,
                    onThemeChange = onThemeChange
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_permissions),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = isServiceEnabled,
                            onValueChange = { onServiceClick() },
                            role = Role.Switch
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.service_card_title),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                        Text(
                            text = stringResource(R.string.service_card_subtitle),
                            color = TextLighter,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isServiceEnabled,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
                HorizontalDivider(color = DividerDark)
                val batteryDesc = stringResource(R.string.setting_battery_title)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onBatteryClick() }
                        .padding(vertical = 12.dp)
                        .semantics { contentDescription = batteryDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = batteryDesc,
                            color = TextLighter,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = stringResource(
                                if (isServiceEnabled) R.string.setting_battery_desc
                                else R.string.setting_battery_hint
                            ),
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_filter_engine),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingsSwitch(
                    label = stringResource(R.string.setting_unshorten),
                    checked = unshortenEnabled,
                    onCheckedChange = onUnshortenChange
                )
                HorizontalDivider(color = DividerDark)
                SettingsSwitch(
                    label = stringResource(R.string.setting_youtube_shorts),
                    checked = youtubeShortsEnabled,
                    onCheckedChange = onYoutubeShortsChange
                )
                HorizontalDivider(color = DividerDark)
                SettingsSwitch(
                    label = stringResource(R.string.setting_direct_link),
                    checked = cloudBoostEnabled,
                    onCheckedChange = onCloudBoostChange
                )
                HorizontalDivider(color = DividerDark)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = smartCommandsEnabled,
                            onValueChange = onSmartCommandsChange,
                            role = Role.Switch
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val smartCmdDesc = stringResource(R.string.desc_smart_commands_help)
                    Text(
                        text = stringResource(R.string.setting_smart_commands),
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onSmartCommandsHelpClick,
                        modifier = Modifier.semantics { contentDescription = smartCmdDesc }
                    ) {
                        Text(
                            text = "?",
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = smartCommandsEnabled,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
                HorizontalDivider(color = DividerDark)
                val ignoreListDesc = stringResource(R.string.setting_ignore_list) + " (${ignoreList.size})"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onIgnoreListClick() }
                        .padding(vertical = 12.dp)
                        .semantics { contentDescription = ignoreListDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.setting_ignore_list),
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "(${ignoreList.size})",
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_system),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingsSwitch(
                    label = stringResource(R.string.setting_haptic),
                    checked = vibrateEnabled,
                    onCheckedChange = onVibrateChange
                )
                HorizontalDivider(color = DividerDark)
                SettingsSwitch(
                    label = stringResource(R.string.setting_sound),
                    checked = soundEnabled,
                    onCheckedChange = onSoundChange
                )
                HorizontalDivider(color = DividerDark)
                SettingsSwitch(
                    label = stringResource(R.string.setting_verbose),
                    checked = toastEnabled,
                    onCheckedChange = onToastChange
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.section_app_info),
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TerminalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                val updateDesc = stringResource(R.string.menu_update)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onUpdateFilters() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = updateDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = updateDesc,
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = DividerDark)
                val guideDesc = stringResource(R.string.setting_app_guide)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onAppGuideClick() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = guideDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = guideDesc,
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = DividerDark)
                val githubDesc = stringResource(R.string.btn_github)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onGitHubClick() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = githubDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = githubDesc,
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = DividerDark)
                val rateDesc = stringResource(R.string.btn_rate)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onRateClick() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = rateDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = rateDesc,
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = DividerDark)
                val shareDesc = stringResource(R.string.btn_share)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onShareClick() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = shareDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = shareDesc,
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = DividerDark)
                val donateDesc = stringResource(R.string.btn_donate)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onDonateClick() }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .semantics { contentDescription = donateDesc },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_donate),
                        color = TextLighter,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ">",
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelector(selectedTheme: String, onThemeChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val themes = listOf(
        "system" to R.string.theme_system,
        "matrix" to R.string.theme_matrix,
        "amber" to R.string.theme_amber,
        "dracula" to R.string.theme_dracula,
        "monokai" to R.string.theme_monokai,
        "light" to R.string.theme_light,
        "high_contrast" to R.string.theme_high_contrast
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.theme_label),
                color = TextLighter,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(themes.find { it.first == selectedTheme }?.second ?: R.string.theme_matrix),
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
        }
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            themes.forEach { (key, labelRes) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(labelRes),
                            fontFamily = FontFamily.Monospace,
                            color = if (key == selectedTheme) MaterialTheme.colorScheme.primary else TextPrimary
                        )
                    },
                    onClick = {
                        onThemeChange(key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageSelector(selectedLanguage: String, onLanguageChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val languages = listOf(
        "" to R.string.lang_system,
        "en" to R.string.lang_english,
        "ar" to R.string.lang_arabic
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.language_label),
                color = TextLighter,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(languages.find { it.first == selectedLanguage }?.second ?: R.string.lang_system),
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
        }
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            languages.forEach { (key, labelRes) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(labelRes),
                            fontFamily = FontFamily.Monospace,
                            color = if (key == selectedLanguage) MaterialTheme.colorScheme.primary else TextPrimary
                        )
                    },
                    onClick = {
                        onLanguageChange(key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SmartCommandsHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.smart_commands_help_title),
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.smart_commands_help_desc),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val commands = listOf(
                    "wa <number>" to stringResource(R.string.smart_cmd_wa),
                    "tg <user>" to stringResource(R.string.smart_cmd_tg),
                    "b64e <text>" to stringResource(R.string.smart_cmd_b64e),
                    "b64d <data>" to stringResource(R.string.smart_cmd_b64d),
                    "uuid" to stringResource(R.string.smart_cmd_uuid),
                    "direct <url>" to stringResource(R.string.smart_cmd_direct),
                    "upper [text]" to stringResource(R.string.smart_cmd_upper),
                    "lower [text]" to stringResource(R.string.smart_cmd_lower),
                    "capitalize [text]" to stringResource(R.string.smart_cmd_capitalize),
                    "reverse [text]" to stringResource(R.string.smart_cmd_reverse),
                    "clear [text]" to stringResource(R.string.smart_cmd_clear),
                    "trim [text]" to stringResource(R.string.smart_cmd_trim)
                )
                commands.forEach { (cmd, desc) ->
                    Row(
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .semantics(mergeDescendants = true) { contentDescription = "/$cmd: $desc" }
                    ) {
                        Text(
                            text = "/$cmd",
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.widthIn(min = 100.dp)
                        )
                        Text(text = desc, color = TextSecondary)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_got_it), color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = TerminalCardBackground,
        textContentColor = TextPrimary
    )
}

/**
 * The prominent disclosure Google Play asks for before an accessibility service is enabled.
 * The system settings screen only opens when the user accepts this dialog.
 */
@Composable
private fun AccessibilityDisclosureDialog(
    onAgree: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDecline,
        title = {
            Text(
                text = stringResource(R.string.disclosure_title),
                fontFamily = FontFamily.Monospace,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.disclosure_body),
                color = TextPrimary,
                fontSize = 13.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onAgree,
                colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
            ) {
                Text(
                    text = stringResource(R.string.disclosure_agree),
                    color = ButtonLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text(
                    text = stringResource(R.string.disclosure_decline),
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        },
        containerColor = TerminalCardBackground,
        textContentColor = TextPrimary
    )
}

@Composable
private fun WelcomeStep(number: String, title: String, body: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = number,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.width(28.dp)
        )
        Column {
            Text(
                text = title,
                color = TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                color = TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}

/**
 * The single-page guide. Shown on first launch, and again from Settings > App Guide.
 */
@Composable
private fun WelcomeScreen(
    showBack: Boolean,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onEnableService: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        if (showBack) {
            TextButton(onClick = onBack) {
                Text(
                    text = stringResource(R.string.btn_back),
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
        Text(
            text = stringResource(R.string.welcome_title),
            color = MaterialTheme.colorScheme.primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.welcome_intro),
            color = TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        WelcomeStep(
            number = "1",
            title = stringResource(R.string.welcome_step1_title),
            body = stringResource(R.string.welcome_step1_body)
        )
        WelcomeStep(
            number = "2",
            title = stringResource(R.string.welcome_step2_title),
            body = stringResource(R.string.welcome_step2_body)
        )
        WelcomeStep(
            number = "3",
            title = stringResource(R.string.welcome_step3_title),
            body = stringResource(R.string.welcome_step3_body)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ButtonActive)
        ) {
            Text(
                text = stringResource(R.string.btn_get_started),
                color = ButtonLabel,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onEnableService,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ButtonSecondary)
        ) {
            Text(
                text = stringResource(R.string.btn_enable_auto),
                color = ButtonSecondaryLabel,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}
