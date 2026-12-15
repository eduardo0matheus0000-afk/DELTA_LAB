package com.deltalab.app.modules.arsenal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.IOException

/** Fotos escolhidas pelo usuário. Ficam só no armazenamento privado do app, nunca no catálogo. */
object WeaponPhotos {
    private const val MAX_SIDE = 720

    private fun file(context: Context, weaponId: String): File {
        val safe = weaponId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return File(File(context.filesDir, "weapon_photos"), "$safe.jpg")
    }

    fun load(context: Context, weaponId: String): Bitmap? =
        file(context, weaponId).takeIf(File::exists)?.let { BitmapFactory.decodeFile(it.path) }

    fun save(context: Context, weaponId: String, uri: Uri) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Não foi possível ler a imagem.")
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IOException("Não foi possível ler a imagem.")
        val scale = MAX_SIDE.toFloat() / maxOf(decoded.width, decoded.height)
        val bitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
        } else {
            decoded
        }
        val target = file(context, weaponId)
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, target.name + ".tmp")
        temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        if (!temp.renameTo(target)) throw IOException("Não foi possível salvar a foto.")
    }

    fun remove(context: Context, weaponId: String) {
        file(context, weaponId).delete()
    }
}
