package dev.mihura.preview.reader

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.mihura.preview.pdf.Document
import dev.mihura.preview.pdf.Page
import dev.mihura.preview.pdf.PageStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val FINAL_PAGE_INDEX = 3

class ReaderModel(app: Application) : AndroidViewModel(app) {
    private val store = PageStore(app)
    private var job: Job? = null

    var page by mutableStateOf<Page?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var run by mutableIntStateOf(0)
        private set

    private var openingStarted: Long? = null

    private var cuePlayed = false

    init { open(Document.Guide) }

    // A paused or recreated activity must never restart the jingle by itself.
    fun consumeCue(): Boolean {
        if (cuePlayed) return false
        cuePlayed = true
        return true
    }

    fun elapsedMillis(): Long = openingStarted?.let { SystemClock.uptimeMillis() - it } ?: 0L

    fun markOpeningStarted() {
        if (openingStarted == null) openingStarted = SystemClock.uptimeMillis()
    }

    fun present() {
        val current = page ?: return
        if (current.document != Document.Guide || current.index != FINAL_PAGE_INDEX) return
        openingStarted = null
        cuePlayed = false
        playing = true
        run++
    }

    fun dismiss() {
        playing = false
    }

    fun showDiploma() {
        dismiss()
        open(Document.Edition)
    }

    fun showNotice() = open(Document.Notice)

    fun previousDocument() {
        if (page?.document == Document.Notice) showDiploma() else returnToGuide()
    }

    fun returnToGuide() {
        open(Document.Guide, if (page?.document == Document.Edition) FINAL_PAGE_INDEX else 0)
    }

    fun turnTo(index: Int) {
        val current = page ?: return
        if (busy || playing || index !in 0 until current.count || index == current.index) return
        open(current.document, index)
    }

    private fun open(document: Document, index: Int = 0) {
        job?.cancel()
        val previous = page
        busy = true
        job = viewModelScope.launch {
            try {
                page = store.render(document, index)
                // Only a turn within the guide counts. Returning from the diploma is silent.
                if (previous?.document == Document.Guide && index == FINAL_PAGE_INDEX) present()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                message = "No se ha podido cargar la página."
            } finally {
                if (isActive) busy = false
            }
        }
    }

    fun saveCopy(uri: Uri, document: Document) {
        val name = if (document == Document.Notice) "burofax" else "diploma"
        viewModelScope.launch {
            val app = getApplication<Application>()
            try {
                withContext(Dispatchers.IO) {
                    require(uri.scheme == "content")
                    checkNotNull(app.contentResolver.openOutputStream(uri, "wt")).use { output ->
                        app.assets.open(document.file).use { it.copyTo(output) }
                    }
                }
                message = if (document == Document.Notice) "Burofax guardado" else "Diploma guardado"
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                message = "No se ha podido guardar el $name."
            }
        }
    }

    fun clearMessage() { message = null }

    override fun onCleared() { store.close() }
}
