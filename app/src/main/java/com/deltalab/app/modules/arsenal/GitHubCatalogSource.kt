package com.deltalab.app.modules.arsenal

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Baixa o catálogo publicado no GitHub. Só lê: nada do aparelho é enviado. */
class GitHubCatalogSource(private val url: String = CATALOG_URL) : RemoteArsenalDataSource {
    override suspend fun fetchSnapshot(): ArsenalSnapshot = withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            if (connection.responseCode != HttpsURLConnection.HTTP_OK) {
                throw IOException("O GitHub respondeu ${connection.responseCode}.")
            }
            val bytes = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(8 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    bytes.write(buffer, 0, read)
                    if (bytes.size() > MAX_BYTES) throw IOException("Catálogo grande demais.")
                }
            }
            CatalogFile.parse(bytes.toString("UTF-8"))
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val CATALOG_URL =
            "https://raw.githubusercontent.com/eduardo0matheus0000-afk/DELTA_LAB/catalog-data/catalog.tsv"
        private const val TIMEOUT_MILLIS = 10_000
        private const val MAX_BYTES = 512 * 1024
    }
}
