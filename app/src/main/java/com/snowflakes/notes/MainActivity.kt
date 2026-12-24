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
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.luan.familia.FamiliaTheme
import br.luan.familia.RepoCopyPage
import br.luan.familia.ThemeMode
import br.luan.familia.isDark
import com.snowflakes.notes.calendar.MeetingReminder
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.ui.screens.AskScreen
import com.snowflakes.notes.ui.screens.FolderScreen
import com.snowflakes.notes.ui.screens.FoldersScreen
import com.snowflakes.notes.ui.screens.HomeScreen
import com.snowflakes.notes.ui.screens.MeetingScreen
import com.snowflakes.notes.ui.screens.SettingsScreen
import com.snowflakes.notes.ui.screens.TemplatesScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    /** Reunião a abrir quando a pessoa toca na notificação de transcrição. */
    private val pendingMeeting = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Ao girar a tela, o mesmo pedido volta: só vale na primeira vez.
        if (savedInstanceState == null) readIntent(intent)
        setContent {
            val settings by app.repository.settings.settings
                .collectAsStateWithLifecycle(initialValue = null)
            FamiliaTheme(dark = (settings?.theme ?: ThemeMode.SYSTEM).isDark()) {
                val nav = rememberNavController()
                val record by app.pendingRecord.collectAsStateWithLifecycle()
                LaunchedEffect(record) {
                    record?.let {
                        app.pendingRecord.value = null
                        nav.navigate("meeting/$it?record=true")
                    }
                }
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
                            openAsk = { nav.navigate("ask") },
                            openFolders = { nav.navigate("folders") },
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
                    composable("copy") {
                        RepoCopyPage(
                            copy = app.noteCopy.copy,
                            name = "tawk-data",
                            what =
                                "As notas e transcrições vão para um repositório privado seu. " +
                                    "Se forem de trabalho, confira antes se a empresa permite.",
                            onBack = { nav.popBackStack() },
                            copyNow = { app.noteCopy.run() },
                            restore = app.noteCopy::restore,
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            onBack = { nav.popBackStack() },
                            openTemplates = { nav.navigate("templates") },
                            openCopy = { nav.navigate("copy") },
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // A permissão ou o calendário podem ter mudado enquanto o app estava fechado.
        app.appScope.launch { MeetingReminder.reschedule(applicationContext) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
    }

    private fun readIntent(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_MEETING_ID, -1L) ?: -1L
        if (id >= 0) pendingMeeting.value = id
        if (intent?.action == Intent.ACTION_SEND) createFrom(intent)
    }

    /** Texto mandado por outro app vira as notas de uma reunião nova. */
    private fun createFrom(intent: Intent) {
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.take(MAX_TEXT)
        if (text.isNullOrEmpty()) return
        val title =
            intent
                .getStringExtra(Intent.EXTRA_SUBJECT)
                ?.trim()
                .orEmpty()
                .take(MAX_TITLE)
        lifecycleScope.launch { pendingMeeting.value = app.repository.createMeeting(Meeting(title = title, myNotes = text)) }
    }

    companion object {
        const val EXTRA_MEETING_ID = "open_meeting_id"
        private const val MAX_TEXT = 100_000
        private const val MAX_TITLE = 200
    }
}
