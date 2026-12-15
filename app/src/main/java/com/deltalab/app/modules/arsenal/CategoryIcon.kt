package com.deltalab.app.modules.arsenal

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

/** Silhuetas genéricas desenhadas para o DELTA LAB; não reproduzem as armas do jogo. */
private class Silhouette(
    val stock: Float,
    val body: Float,
    val barrel: Float,
    val magazine: Float,
    val scope: Float,
    val grip: Float = 9f,
)

private fun silhouette(category: WeaponCategory) = when (category) {
    WeaponCategory.ASSAULT_RIFLE -> Silhouette(16f, 30f, 26f, 11f, 3f)
    WeaponCategory.BATTLE_RIFLE -> Silhouette(18f, 32f, 22f, 8f, 3f)
    WeaponCategory.SUBMACHINE_GUN -> Silhouette(8f, 24f, 14f, 15f, 2f)
    WeaponCategory.SNIPER_RIFLE -> Silhouette(20f, 30f, 42f, 5f, 8f)
    WeaponCategory.MARKSMAN_RIFLE -> Silhouette(18f, 30f, 32f, 7f, 5f)
    WeaponCategory.SHOTGUN -> Silhouette(18f, 28f, 36f, 3f, 0f)
    WeaponCategory.LIGHT_MACHINE_GUN -> Silhouette(16f, 32f, 28f, 14f, 3f)
    WeaponCategory.PISTOL -> Silhouette(0f, 22f, 6f, 0f, 0f, grip = 14f)
    WeaponCategory.OTHER -> Silhouette(10f, 24f, 18f, 8f, 0f)
}

@Composable
internal fun CategoryIcon(category: WeaponCategory, color: Color, modifier: Modifier = Modifier) {
    val shape = silhouette(category)
    Canvas(modifier) {
        val length = shape.stock + shape.body + shape.barrel
        val unit = minOf(size.width / length, size.height / 34f)
        val left = (size.width - length * unit) / 2f
        val top = (size.height - 34f * unit) / 2f
        fun rect(x: Float, y: Float, w: Float, h: Float) = drawRoundRect(
            color,
            Offset(left + x * unit, top + y * unit),
            Size(w * unit, h * unit),
            CornerRadius(1.2f * unit),
        )
        val bodyX = shape.stock
        val bodyY = 10f
        if (shape.stock > 0f) rect(0f, bodyY, shape.stock + 2f, 9f)
        rect(bodyX, bodyY, shape.body, 8f)
        rect(bodyX + shape.body - 1f, bodyY + 2f, shape.barrel + 1f, 3.5f)
        if (shape.scope > 0f) rect(bodyX + shape.body * 0.25f, bodyY - shape.scope, shape.body * 0.45f, shape.scope + 1f)
        rect(bodyX + 3f, bodyY + 7f, 5f, shape.grip)
        if (shape.magazine > 0f) rect(bodyX + shape.body * 0.5f, bodyY + 7f, 5f, shape.magazine + 1f)
    }
}
