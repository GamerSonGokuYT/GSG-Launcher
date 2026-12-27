package com.movtery.zalithlauncher.gsg

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties

/**
 * GSG "sıvı cam" (iOS Liquid Glass'tan esinlenen) görünümü; diyalog, açılır menü ve widget gibi
 * ayrı pencerede çizilen yüzeyler için. Arka planı yakalamaz (ayrı pencerelerde güvenilmez), bu yüzden:
 *  - yüzey hafif saydam,
 *  - kenarda ışığa dönük parlak/karşı tarafta sönük "speküler" kenar çizgisi,
 *  - FULL modda üstte yumuşak ışık yansıması.
 * LITE modda yalnızca saydamlık + ince kenar kullanılır (daha ucuz).
 */
object GsgGlass {
    fun rimBrush(full: Boolean): Brush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (full) 0.70f else 0.45f),
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = if (full) 0.35f else 0.20f)
        ),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    )

    fun containerAlpha(full: Boolean) = if (full) 0.74f else 0.88f
}

@Composable
private fun isFullGlass(): Boolean = LocalGsgStyle.current.glassMode == GsgGlassMode.FULL

/** Saydam yüzey rengi. */
@Composable
fun gsgGlassContainer(base: Color): Color {
    val full = isFullGlass()
    return base.copy(alpha = GsgGlass.containerAlpha(full))
}

/** Kenar çizgisi + (FULL) üst ışık yansıması. Şekil kırpmaz; yalnızca çizer. */
@Composable
fun Modifier.gsgGlassRim(shape: Shape, width: Dp = 1.dp): Modifier {
    val full = isFullGlass()
    val brush = GsgGlass.rimBrush(full)
    val sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.10f),
        0.35f to Color.Transparent
    )
    return this
        .border(width, brush, shape)
        .then(
            if (full) Modifier.drawWithContent {
                drawContent()
                drawRect(sheen)
            } else Modifier
        )
}

/** [AlertDialog] ile aynı imza; saydam cam yüzey ve kenar çizgisi uygular. */
@Composable
fun GsgAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape,
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties()
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier.gsgGlassRim(shape),
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = shape,
        containerColor = gsgGlassContainer(containerColor),
        iconContentColor = iconContentColor,
        titleContentColor = titleContentColor,
        textContentColor = textContentColor,
        tonalElevation = tonalElevation,
        properties = properties
    )
}

/** [DropdownMenu] için cam sürümü (projede kullanılan parametreleri destekler). */
@Composable
fun GsgDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    properties: PopupProperties = PopupProperties(focusable = true),
    shape: Shape = MenuDefaultsShape(),
    shadowElevation: Dp = 3.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val full = isFullGlass()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        properties = properties,
        shape = shape,
        containerColor = gsgGlassContainer(MaterialTheme.colorScheme.surfaceContainer),
        shadowElevation = shadowElevation,
        border = BorderStroke(1.dp, GsgGlass.rimBrush(full)),
        content = content
    )
}

@Composable
private fun MenuDefaultsShape(): Shape = MaterialTheme.shapes.extraSmall
