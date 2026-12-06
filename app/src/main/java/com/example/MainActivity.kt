package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.SuperHeroTeacherStage
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.HomeLearnScreen
import com.example.ui.screens.LessonPathScreen
import com.example.ui.screens.MediaGalleryScreen
import com.example.ui.screens.ProgressReportScreen
import com.example.ui.screens.QuizSkinsScreen
import com.example.ui.screens.SongsRhymesScreen
import com.example.ui.screens.TalkToHeroScreen
import com.example.ui.screens.VideoLibraryScreen
import com.example.ui.screens.WebBlasterArcadeScreen
import com.example.ui.theme.AnimatedGlassBackdrop
import com.example.ui.theme.YusufTheme

enum class AppScreen { HOME, QUIZ, PATH, GALLERY, VIDEOLIB, GAMES, RACING, BLASTER, SONGS, REPORT, TALK }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YusufTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    AnimatedGlassBackdrop {
                        YusufApp()
                    }
                }
            }
        }
    }
}

@Composable
fun YusufApp() {
    val viewModel: YusufLearnViewModel = viewModel()
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.Transparent) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 6 }) togetherWith
                        (fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 6 })
                },
                label = "screenNav"
            ) { current ->
                when (current) {
                    AppScreen.HOME -> HomeLearnScreen(
                        viewModel = viewModel,
                        onGoQuiz = { screen = AppScreen.QUIZ },
                        onGoPath = { screen = AppScreen.PATH },
                        onGoGallery = { screen = AppScreen.GALLERY },
                        onGoVideoLib = { screen = AppScreen.VIDEOLIB },
                        onGoGames = { screen = AppScreen.GAMES },
                        onGoSongs = { screen = AppScreen.SONGS },
                        onGoReport = { screen = AppScreen.REPORT },
                        onGoTalk = { screen = AppScreen.TALK }
                    )
                    AppScreen.QUIZ -> QuizSkinsScreen(viewModel)
                    AppScreen.PATH -> LessonPathScreen(
                        viewModel = viewModel,
                        onStartLesson = { screen = AppScreen.HOME },
                        onFreePractice = { screen = AppScreen.HOME },
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.GALLERY -> MediaGalleryScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.VIDEOLIB -> VideoLibraryScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.GAMES -> GamesMenuScreen(
                        onRacing = { screen = AppScreen.RACING },
                        onBlaster = { screen = AppScreen.BLASTER },
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.RACING -> GamesArcadeScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.GAMES }
                    )
                    AppScreen.BLASTER -> WebBlasterArcadeScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.GAMES }
                    )
                    AppScreen.SONGS -> SongsRhymesScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.REPORT -> ProgressReportScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.HOME }
                    )
                    AppScreen.TALK -> TalkToHeroScreen(
                        viewModel = viewModel,
                        onBack = { screen = AppScreen.HOME }
                    )
                }
            }

            SuperHeroTeacherStage(
                skinId = progress.activeSkin,
                power = viewModel.heroPower,
                speech = viewModel.heroSpeech,
                onTap = { viewModel.heroTap() },
                modifier = Modifier.padding(top = 40.dp)
            )
        }
    }
}


@Composable
fun GamesMenuScreen(
    onRacing: () -> Unit,
    onBlaster: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🎮 গেম আর্কেড", style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = onRacing,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
        ) {
            Text("🏎️ সুপারহিরো রেস", style = MaterialTheme.typography.titleLarge)
        }
        Button(
            onClick = onBlaster,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
        ) {
            Text("🕷️ ওয়েব-ব্লাস্টার (IQ)", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedButton(onClick = onBack) {
            Text("🏠 হোমে ফেরো")
        }
    }
}
