package org.open.desktop.ui

import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import org.open.desktop.DesktopViewModel

fun Drawable.toImageBitmap(sizePx: Int = 144): ImageBitmap {
    val width = intrinsicWidth.takeIf { it > 0 } ?: sizePx
    val height = intrinsicHeight.takeIf { it > 0 } ?: sizePx
    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap.asImageBitmap()
}

@Composable
fun rememberApplicationIcon(
    viewModel: DesktopViewModel,
    packageName: String,
): ImageBitmap? {
    val state =
        produceState<ImageBitmap?>(initialValue = null, packageName) {
            value = viewModel.iconFor(packageName)?.toImageBitmap()
        }
    return state.value
}
