package com.deltalab.app.modules.arsenal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Silhuetas genéricas desenhadas para o DELTA LAB; não reproduzem as armas do jogo. */
@Composable
internal fun CategoryIcon(category: WeaponCategory, color: Color, modifier: Modifier = Modifier) {
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val (body, barrel, stock, mag, extra) = when (category) {
                WeaponCategory.ASSAULT_RIFLE, WeaponCategory.BATTLE_RIFLE -> Shape(0.36f, 0.34f, 0.2f, 0.3f, 0f)
                WeaponCategory.SUBMACHINE_GUN -> Shape(0.34f, 0.2f, 0.14f, 0.32f, 0f)
                WeaponCategory.SNIPER_RIFLE, WeaponCategory.MARKSMAN_RIFLE -> Shape(0.34f, 0.46f, 0.22f, 0.16f, 0.3f)
                WeaponCategory.SHOTGUN -> Shape(0.34f, 0.4f, 0.2f, 0.1f, 0f)
                WeaponCategory.LIGHT_MACHINE_GUN -> Shape(0.36f, 0.38f, 0.2f, 0.4f, 0f)
                WeaponCategory.PISTOL -> Shape(0.3f, 0.2f, 0f, 0.28f, 0f)
                WeaponCategory.OTHER -> Shape(0.3f, 0.26f, 0.12f, 0.2f, 0f)
            }
            draw(color, body, barrel, stock, mag, extra, category == WeaponCategory.PISTOL)
        }
    }
}

private data class Shape(val body: Float, val barrel: Float, val stock: Float, val mag: Float, val scope: Float)

private fun DrawScope.draw(
    color: Color,
    body: Float,
    barrel: Float,
    stock: Float,
    mag: Float,
    scope: Float,
    pistol: Boolean,
) {
    val w = size.width
    val h = size.height
    val bodyH = h * 0.16f
    val y = h * 0.4f
    val startX = w * (0.06f + stock * 0.45f)
    val bodyW = w * body
    fun rect(x: Float, top: Float, width: Float, height: Float) =
        drawRoundRect(color, Offset(x, top), Size(width, height), CornerRadius(height / 4f))
    if (stock > 0f) rect(w * 0.06f, y - bodyH * 0.1f, startX - w * 0.06f + w * 0.02f, bodyH * 1.2f)
    rect(startX, y, bodyW, bodyH)
    rect(startX + bodyW - w * 0.02f, y + bodyH * 0.25f, w * barrel, bodyH * 0.4f)
    rect(startX + bodyW * 0.45f, y + bodyH * 0.9f, w * 0.07f, h * mag)
    if (pistol) rect(startX + bodyW * 0.05f, y + bodyH * 0.9f, w * 0.08f, h * 0.3f)
    else rect(startX + bodyW * 0.1f, y + bodyH * 0.9f, w * 0.06f, h * 0.14f)
    rect(startX + bodyW * 0.3f, y - h * 0.06f - h * scope * 0.1f, bodyW * 0.4f, h * 0.06f + h * scope * 0.1f)
}
