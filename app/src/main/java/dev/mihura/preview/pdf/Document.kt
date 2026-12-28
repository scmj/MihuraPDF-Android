package dev.mihura.preview.pdf

import android.graphics.Bitmap

enum class Document(val file: String, val title: String) {
    Guide("primeros-pasos.pdf", "Primeros pasos.pdf"),
    Edition("edicion.pdf", "Diploma de inocente.pdf"),
    Notice("burofax.pdf", "Burofax MihuraGate.pdf"),
}

data class Page(
    val document: Document,
    val index: Int,
    val count: Int,
    val bitmap: Bitmap,
) {
    val title get() = document.title
}
