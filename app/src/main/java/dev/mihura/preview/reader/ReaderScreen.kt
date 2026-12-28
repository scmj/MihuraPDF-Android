package dev.mihura.preview.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mihura.preview.R
import dev.mihura.preview.pdf.Document
import dev.mihura.preview.pdf.Page
import dev.mihura.preview.ui.Action
import dev.mihura.preview.ui.Desk
import dev.mihura.preview.ui.Glyph
import dev.mihura.preview.ui.Grey
import dev.mihura.preview.ui.Hairline
import dev.mihura.preview.ui.Ink
import dev.mihura.preview.ui.Paper
import dev.mihura.preview.ui.Sun
import dev.mihura.preview.ui.ToolButton
import kotlin.math.roundToInt

@Composable
fun ReaderScreen(model: ReaderModel, save: () -> Unit) {
    val page = model.page
    val view = remember(page) { Viewport() }
    BackHandler(page != null && (view.scale > 1f || page.document != Document.Guide)) {
        if (view.scale > 1f) view.zoomTo(1f) else model.previousDocument()
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Paper).safeDrawingPadding()) {
        val short = maxHeight < 500.dp
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Toolbar(model, save, short)
            HorizontalDivider(color = Hairline)
            Box(Modifier.weight(1f).fillMaxWidth().background(Desk), contentAlignment = Alignment.Center) {
                if (page != null) PaperView(page, view, Modifier.fillMaxSize(), model::turnTo)
                if (model.busy) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Ink, strokeWidth = 2.dp)
                } else if (page == null) {
                    Action("Volver a abrir la guía", Glyph.Replay) { model.returnToGuide() }
                }
            }
            if (page != null) {
                if (page.document == Document.Edition) ClaimButton(model::showNotice)
                Box(Modifier.fillMaxWidth().height(3.dp).background(Hairline)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth((page.index + 1f) / page.count).background(Sun))
                }
                PageTools(page, view, short, model::turnTo)
            }
        }
    }
}

@Composable
private fun Toolbar(model: ReaderModel, save: () -> Unit, short: Boolean) {
    val page = model.page
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = if (short) 1.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page == null || page.document == Document.Guide) {
            Image(
                painterResource(R.drawable.glasses), null,
                Modifier.padding(horizontal = 7.dp).size(42.dp)
                    .background(Sun, RoundedCornerShape(13.dp)).padding(3.dp),
            )
        } else {
            ToolButton(Glyph.Back, "Volver al documento anterior") { model.previousDocument() }
        }
        Column(Modifier.weight(1f).padding(start = 5.dp, end = 3.dp)) {
            Text(stringResource(R.string.app_name), fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp,
                color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(page?.title ?: "Abriendo…", fontSize = 13.sp, color = Grey, lineHeight = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (page != null && page.document != Document.Guide) {
            Action("Guardar", Glyph.Save, compact = true, click = save)
        } else if (page != null) {
            GuideIndex(page.index, model::turnTo)
        }
    }
}

@Composable
private fun ClaimButton(openNotice: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    TextButton(onClick = { step = 1 }) {
        Text("MihuraGate · Reclamar daños", fontWeight = FontWeight.Bold)
    }
    if (step == 0) return
    val joined = step == 2
    AlertDialog(
        onDismissRequest = { step = 0 },
        containerColor = Paper,
        title = { Text(if (joined) "Entrega fallida" else "MihuraGate") },
        text = {
            Text(
                if (joined) {
                    "Adhesión registrada en esta simulación. El burofax va dirigido a Mihura.\n\n" +
                        "Mihura no puede abrirlo. Su lector solo abre los PDF que vienen con la aplicación.\n\n" +
                        "Así que se lo hemos metido en la aplicación."
                } else {
                    "Demanda colectiva de afectados por el «ya casi está».\n\n" +
                        "Si llegaste a pensar qué PDF ibas a abrir primero, tienes derecho a indemnización.\n\n" +
                        "Es una parodia. No se recogen datos ni se envía nada."
                },
            )
        },
        confirmButton = {
            if (joined) {
                TextButton(onClick = { step = 0; openNotice() }) { Text("Abrir burofax") }
            } else {
                TextButton(onClick = { step = 2 }) { Text("Adherirme y simular envío") }
            }
        },
        dismissButton = {
            TextButton(onClick = { step = 0 }) { Text(if (joined) "Cerrar" else "Yo aún le creo") }
        },
    )
}

@Composable
private fun GuideIndex(current: Int, turnTo: (Int) -> Unit) {
    var show by remember { mutableStateOf(false) }
    Box {
        Action("Índice", Glyph.Index, compact = true) { show = true }
        DropdownMenu(expanded = show, onDismissRequest = { show = false }, containerColor = Paper) {
            listOf("Portada", "A tu ritmo", "La letra pequeña", "Ahora sí").forEachIndexed { index, title ->
                DropdownMenuItem(
                    text = { Text(title, fontWeight = if (index == current) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = { Text("0${index + 1}", color = Grey) },
                    onClick = { show = false; turnTo(index) },
                )
            }
        }
    }
}

@Composable
private fun PageTools(
    page: Page, view: Viewport, short: Boolean, turnTo: (Int) -> Unit,
) {
    var jump by remember(page) { mutableStateOf(false) }
    BoxWithConstraints(Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
        val narrow = maxWidth < 370.dp || page.count >= 10_000
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (short) 48.dp else 68.dp)
                .padding(horizontal = if (narrow) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToolButton(Glyph.Prev, "Página anterior", page.index > 0) { turnTo(page.index - 1) }
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Desk)
                        .clickable(enabled = page.count > 1) { jump = true }
                        .semantics { contentDescription = "Ir a la página" }
                        .heightIn(min = 36.dp).widthIn(min = if (narrow) 52.dp else 66.dp)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${page.index + 1} / ${page.count}", fontSize = 14.sp,
                        fontWeight = FontWeight.Medium, color = Ink, maxLines = 1)
                }
                ToolButton(Glyph.Next, "Página siguiente", page.index + 1 < page.count) { turnTo(page.index + 1) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!narrow) ToolButton(Glyph.Minus, "Reducir", view.scale > 1f) { view.zoomTo(view.scale / 1.5f) }
                Text(
                    "${(view.scale * 100).roundToInt()} %",
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable { view.zoomTo(1f) }
                        .semantics { contentDescription = "Ajustar página" }
                        .padding(vertical = 12.dp).widthIn(min = 58.dp),
                    fontSize = 14.sp, color = Ink, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium,
                )
                ToolButton(Glyph.Plus, "Ampliar", view.scale < 5f) { view.zoomTo(view.scale * 1.5f) }
            }
        }
    }
    if (jump) PageDialog(page.count, dismiss = { jump = false }) { jump = false; turnTo(it) }
}

@Composable
private fun PageDialog(count: Int, dismiss: () -> Unit, turnTo: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }
    val page = input.toIntOrNull()?.takeIf { it in 1..count }
    val submit = { if (page != null) turnTo(page - 1) }
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = Paper,
        title = { Text("Ir a la página") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 9 && it.all(Char::isDigit)) input = it },
                singleLine = true, label = { Text("De 1 a $count") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() }),
            )
        },
        confirmButton = { TextButton(enabled = page != null, onClick = submit) { Text("Ir") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancelar") } },
    )
}
