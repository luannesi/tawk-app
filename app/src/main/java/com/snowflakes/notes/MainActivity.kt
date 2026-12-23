package com.snowflakes.notes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.luan.familia.FamiliaTheme
import br.luan.familia.ThemeMode
import br.luan.familia.isDark
import com.snowflakes.notes.ui.screens.AskScreen
import com.snowflakes.notes.ui.screens.FolderScreen
import com.snowflakes.notes.ui.screens.FoldersScreen
import com.snowflakes.notes.ui.screens.HomeScreen
import com.snowflakes.notes.ui.screens.MeetingScreen
import com.snowflakes.notes.ui.screens.SearchScreen
import com.snowflakes.notes.ui.screens.SettingsScreen
import com.snowflakes.notes.ui.screens.TemplatesScreen

class MainActivity : ComponentActivity() {
    /** Reunião a abrir quando a pessoa toca na notificação de transcrição. */
    private val pendingMeeting = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readIntent(intent)
        setContent {
            val settings by app.repository.settings.settings
                .collectAsStateWithLifecycle(initialValue = null)
            FamiliaTheme(dark = (settings?.theme ?: ThemeMode.SYSTEM).isDark()) {
                val nav = rememberNavController()
                val open = pendingMeeting.value
                LaunchedEffect(open) {
                    if (open != null) {
                        nav.navigate("meeting/$open") { launchSingleTop = true }
                        pendingMeeting.value = null
                    }
                }
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            openMeeting = { nav.navigate("meeting/$it") },
                            record = { nav.navigate("meeting/$it?record=true") },
                            openSearch = { nav.navigate("search") },
                            openAsk = { nav.navigate("ask") },
                            openFolders = { nav.navigate("folders") },
                            openFolder = { nav.navigate("folder/$it") },
                            openSettings = { nav.navigate("settings") },
                        )
                    }
                    composable(
                        "meeting/{id}?record={record}",
                        arguments =
                            listOf(
                                navArgument("id") { type = NavType.LongType },
                                navArgument("record") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                },
                            ),
                    ) { entry ->
                        MeetingScreen(
                            meetingId = entry.arguments?.getLong("id") ?: 0L,
                            startRecording = entry.arguments?.getBoolean("record") ?: false,
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("search") {
                        SearchScreen(onBack = { nav.popBackStack() }, openMeeting = { nav.navigate("meeting/$it") })
                    }
                    composable("ask") { AskScreen(onBack = { nav.popBackStack() }) }
                    composable("folders") {
                        FoldersScreen(onBack = { nav.popBackStack() }, openFolder = { nav.navigate("folder/$it") })
                    }
                    composable(
                        "folder/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.LongType }),
                    ) { entry ->
                        FolderScreen(
                            folderId = entry.arguments?.getLong("id") ?: 0L,
                            onBack = { nav.popBackStack() },
                            openMeeting = { nav.navigate("meeting/$it") },
                        )
                    }
                    composable("templates") { TemplatesScreen(onBack = { nav.popBackStack() }) }
                    composable("settings") {
                        SettingsScreen(onBack = { nav.popBackStack() }, openTemplates = { nav.navigate("templates") })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
    }

    private fun readIntent(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_MEETING_ID, -1L) ?: -1L
        if (id >= 0) pendingMeeting.value = id
    }

    companion object {
        const val EXTRA_MEETING_ID = "open_meeting_id"
    }
}
