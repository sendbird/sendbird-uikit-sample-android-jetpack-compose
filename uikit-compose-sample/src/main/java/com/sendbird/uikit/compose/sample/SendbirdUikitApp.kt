package com.sendbird.uikit.compose.sample

import android.content.Context
import android.content.Intent
import android.os.Process
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sendbird.android.SendbirdChat
import com.sendbird.android.exception.SendbirdError
import com.sendbird.android.exception.SendbirdException
import com.sendbird.android.ktx.extension.awaitSetDoNotDisturb
import com.sendbird.android.ktx.extension.awaitUpdateCurrentUserInfo
import com.sendbird.android.ktx.extension.push.awaitUnregisterHandler
import com.sendbird.android.params.UserUpdateParams
import com.sendbird.android.push.SendbirdPushHelper
import com.sendbird.uikit.compose.SendbirdUikitCompose
import com.sendbird.uikit.compose.component.CircularProgressIndicator
import com.sendbird.uikit.compose.component.SendbirdSnackbar
import com.sendbird.uikit.compose.component.showError
import com.sendbird.uikit.compose.navigation.SendbirdNavigation
import com.sendbird.uikit.compose.navigation.navigateToChannel
import com.sendbird.uikit.compose.navigation.sendbirdGroupChannelNavGraph
import com.sendbird.uikit.compose.sample.channels.TabbedChannelsScreen
import com.sendbird.uikit.compose.sample.fcm.MyFirebaseMessagingService
import com.sendbird.uikit.compose.sample.login.LoginRoute
import com.sendbird.uikit.compose.sample.login.LoginScreen
import com.sendbird.uikit.compose.sample.pref.SendbirdUikitPref
import com.sendbird.uikit.compose.sample.users.SampleChannelCreationScreen
import com.sendbird.uikit.compose.sample.users.SampleUserInvitationScreen
import com.sendbird.uikit.compose.theme.SendbirdTheme
import com.sendbird.uikit.core.data.model.UikitCurrentUserInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.TimeZone
import kotlin.coroutines.cancellation.CancellationException

/** The connect errors that retrying cannot fix, so the user must log in again. */
private val REFUSED_USER_ERRORS = setOf(
    SendbirdError.ERR_USER_DEACTIVATED,
    SendbirdError.ERR_USER_NOT_EXIST,
    SendbirdError.ERR_TOKEN_EXPIRED,
    SendbirdError.ERR_INVALID_TOKEN,
    SendbirdError.ERR_SESSION_TOKEN_REVOKED,
)

@Composable
fun SendbirdUikitApp(
    intent: Intent? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val appState = remember { SendbirdUikitSampleAppState(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val viewScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var isDarkTheme by remember { mutableStateOf(appState.isDarkTheme) }
    var doNotDisturb by remember { mutableStateOf(appState.doNotDisturb) }

    val restoreSession = remember { appState.isLoggedIn }
    LaunchedEffect(Unit) {
        if (restoreSession) {
            SendbirdUikitCompose.prepare(
                UikitCurrentUserInfo(
                    userId = appState.pref.userId,
                    authToken = appState.pref.accessToken.ifEmpty { null },
                )
            )
            try {
                SendbirdUikitCompose.connect()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e is SendbirdException && e.code in REFUSED_USER_ERRORS) {
                    // The server refuses the saved user, for example when the access token expired or
                    // was revoked. That user logs in again.
                    appState.pref.userId = ""
                    appState.pref.accessToken = ""
                    navController.navigate(LoginRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                } else {
                    snackbarHostState.showError("Failed to connect")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) {
                SendbirdSnackbar(data = it)
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = if (restoreSession) SendbirdNavigation.GroupChannel.route else LoginRoute,
            enterTransition = {
                EnterTransition.None
            },
            exitTransition = {
                ExitTransition.None
            }
        ) {
            composable(route = LoginRoute) {
                LoginScreen(
                    defaultAppId = appState.pref.appId,
                    onSaveAppId = {
                        viewScope.launch {
                            appState.saveAppId(it)
                        }
                    },
                    onLogin = { userId, accessToken, nickname ->
                        viewScope.launch {
                            isLoading = true
                            try {
                                appState.login(userId, accessToken.trim().ifEmpty { null })
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                isLoading = false
                                snackbarHostState.showError("Failed to sign in")
                                return@launch
                            }
                            isLoading = false
                            navController.navigate(SendbirdNavigation.GroupChannel.route) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                            try {
                                appState.updateNickname(nickname)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                snackbarHostState.showError("Signed in, but could not update your nickname")
                            }
                        }
                    },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            sendbirdGroupChannelNavGraph(
                navController = navController,
                theme = { content ->
                    SendbirdTheme(
                        isDarkTheme = isDarkTheme
                    ) {
                        content()
                    }
                },
                channelsScreen = {
                    TabbedChannelsScreen(
                        navController = navController,
                        isDarkTheme = isDarkTheme,
                        doNotDisturb = doNotDisturb,
                        onDarkThemeClick = { darkTheme ->
                            appState.updateDarkTheme(darkTheme)
                            isDarkTheme = darkTheme
                        },
                        onDoNotDisturbClick = {
                            viewScope.launch {
                                appState.updateDoNotDisturb(it)
                                doNotDisturb = it
                            }
                        },
                        onLogoutClick = {
                            viewScope.launch {
                                runCatching {
                                    appState.logout()
                                }.onSuccess {
                                    navController.navigate(LoginRoute) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                    }
                                }.onFailure {
                                    snackbarHostState.showError("Failed to logout")
                                }
                            }
                        }
                    )
                },
                // These two screens show the test users of the sample instead of all users.
                channelCreationScreen = { SampleChannelCreationScreen(navController) },
                userInvitationScreen = { channelUrl -> SampleUserInvitationScreen(navController, channelUrl) }
            )
        }

        if (isLoading) {
            Dialog(
                onDismissRequest = { isLoading = false },
                properties = DialogProperties(dismissOnBackPress = false)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(80.dp)
                )
            }
        }
    }

    LaunchedEffect(intent) {
        // Redirect to the channel if the intent has a channel URL
        appState.redirectChannelIfNeeded(intent) {
            navController.navigateToChannel(it)
        }
    }
}

class SendbirdUikitSampleAppState(context: Context) {
    val pref = SendbirdUikitPref(context)
    val isLoggedIn: Boolean
        get() = pref.userId.isNotEmpty()
    val isDarkTheme: Boolean
        get() = pref.themeMode
    val doNotDisturb: Boolean
        get() = pref.doNotDisturb

    suspend fun saveAppId(appId: String) {
        pref.appId = appId
        delay(1000)
        Process.killProcess(Process.myPid())
    }

    suspend fun login(userId: String, accessToken: String?) {
        require(userId.isNotBlank())
        SendbirdUikitCompose.prepare(
            UikitCurrentUserInfo(userId = userId, authToken = accessToken)
        )
        SendbirdUikitCompose.connect()
        SendbirdPushHelper.registerHandler(MyFirebaseMessagingService())
        pref.userId = userId
        pref.accessToken = accessToken.orEmpty()
    }

    suspend fun updateNickname(nickname: String) {
        SendbirdChat.awaitUpdateCurrentUserInfo(UserUpdateParams().apply {
            this.nickname = nickname
        })
    }

    suspend fun logout() {
        runCatching {
            SendbirdPushHelper.awaitUnregisterHandler()
        }.onFailure {
            // ignore
        }

        runCatching {
            SendbirdUikitCompose.disconnect()
        }.onSuccess {
            pref.userId = ""
            pref.accessToken = ""
        }.onFailure {
            throw it
        }
    }

    fun redirectChannelIfNeeded(
        intent: Intent?,
        onNavigateToChannel: (channelUrl: String) -> Unit = {}
    ) {
        if (intent == null) return
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) {
            intent.removeExtra(MyFirebaseMessagingService.PUSH_REDIRECT_CHANNEL)
            intent.removeExtra(MyFirebaseMessagingService.PUSH_REDIRECT_MESSAGE_ID)
        }
        if (intent.hasExtra(MyFirebaseMessagingService.PUSH_REDIRECT_CHANNEL)) {
            val channelUrl = intent.getStringExtra(MyFirebaseMessagingService.PUSH_REDIRECT_CHANNEL) ?: return
            onNavigateToChannel(channelUrl)
            intent.removeExtra(MyFirebaseMessagingService.PUSH_REDIRECT_CHANNEL)
        }
    }

    fun updateDarkTheme(isDarkTheme: Boolean) {
        pref.themeMode = isDarkTheme
    }

    suspend fun updateDoNotDisturb(doNotDisturb: Boolean) {
        val (startHour, startMin, endHour, endMin) = listOf(0, 0, 23, 59)
        pref.doNotDisturb = doNotDisturb
        SendbirdChat.awaitSetDoNotDisturb(
            doNotDisturbOn = doNotDisturb,
            startHour,
            startMin,
            endHour,
            endMin,
            TimeZone.getDefault().id
        )
    }
}
