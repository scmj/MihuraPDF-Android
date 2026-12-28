package dev.mihura.preview

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mihura.preview.edition.Opening
import dev.mihura.preview.edition.OpeningSound
import dev.mihura.preview.pdf.Document
import dev.mihura.preview.reader.ReaderModel
import dev.mihura.preview.reader.ReaderScreen
import dev.mihura.preview.ui.Ink
import dev.mihura.preview.ui.Paper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightPage = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        enableEdgeToEdge(statusBarStyle = lightPage, navigationBarStyle = lightPage)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Ink, background = Paper, surface = Paper)) {
                ReaderApp()
            }
        }
    }
}

@Composable
private fun ReaderApp(model: ReaderModel = viewModel()) {
    val context = LocalContext.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val resumed = lifecycle == Lifecycle.State.RESUMED
    val playing = model.playing
    val audio = remember { OpeningSound(context.applicationContext) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) model.saveCopy(uri, Document.Edition)
    }
    val saveNotice = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) model.saveCopy(uri, Document.Notice)
    }

    LaunchedEffect(model.message) {
        model.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            model.clearMessage()
        }
    }

    Box {
        Box(if (playing) Modifier.clearAndSetSemantics { } else Modifier) {
            ReaderScreen(
                model,
                save = {
                    if (model.page?.document == Document.Notice) saveNotice.launch(Document.Notice.title)
                    else save.launch("Diploma-${context.getString(R.string.app_name)}.pdf")
                },
            )
        }
        if (playing) key(model.run) {
            var ready by remember { mutableStateOf(false) }
            DisposableEffect(audio, resumed, ready) {
                if (ready && resumed && model.consumeCue()) audio.play()
                onDispose { audio.stop() }
            }
            Opening(
                elapsedMillis = remember { model.elapsedMillis() },
                onReady = { model.markOpeningStarted(); ready = true },
                dismiss = model::dismiss,
                replay = model::present,
                certificate = model::showDiploma,
            )
        }
    }
}
