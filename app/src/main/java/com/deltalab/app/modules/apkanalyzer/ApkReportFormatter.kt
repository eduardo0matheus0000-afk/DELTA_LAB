package com.deltalab.app.modules.apkanalyzer

object ApkReportFormatter {
    fun toText(result: ApkAnalysisResult): String = buildString {
        appendLine("DELTA LAB - APK ANALYZER")
        appendLine("Analisado em (epoch ms): ${result.analyzedAtEpochMillis}")
        appendLine("Arquivo: ${result.fileName}")
        appendLine("Tamanho: ${result.fileSizeBytes} bytes")
        appendLine("Aplicativo: ${result.applicationName}")
        appendLine("Package name: ${result.packageName}")
        appendLine("Versão: ${result.versionName ?: "não informada"} (${result.versionCode})")
        appendLine("SDK mínimo: ${result.minSdkVersion}")
        appendLine("SDK alvo: ${result.targetSdkVersion}")
        appendLine("SHA-256 do APK: ${result.apkSha256}")
        appendLine("Certificados SHA-256:")
        result.signingCertificateSha256.forEach { appendLine("- $it") }
        if (result.signingCertificateSha256.isEmpty()) appendLine("- não disponível")
        appendLine("Permissões solicitadas:")
        result.requestedPermissions.forEach { appendLine("- $it") }
        if (result.requestedPermissions.isEmpty()) appendLine("- nenhuma declarada")
        appendLine("Componentes:")
        result.components.forEach {
            appendLine("- ${it.type}: ${it.className} (exportado: ${it.exported})")
        }
        if (result.components.isEmpty()) appendLine("- nenhum declarado")
        appendLine("O arquivo foi inspecionado localmente; não foi executado nem enviado.")
    }

    fun toJson(result: ApkAnalysisResult): String = buildString {
        appendLine("{")
        appendLine("  \"fileName\": ${result.fileName.toJsonString()},")
        appendLine("  \"fileSizeBytes\": ${result.fileSizeBytes},")
        appendLine("  \"applicationName\": ${result.applicationName.toJsonString()},")
        appendLine("  \"packageName\": ${result.packageName.toJsonString()},")
        appendLine("  \"versionName\": ${result.versionName?.toJsonString() ?: "null"},")
        appendLine("  \"versionCode\": ${result.versionCode},")
        appendLine("  \"minSdkVersion\": ${result.minSdkVersion},")
        appendLine("  \"targetSdkVersion\": ${result.targetSdkVersion},")
        appendLine("  \"requestedPermissions\": ${result.requestedPermissions.toJsonArray()},")
        appendLine("  \"components\": [")
        result.components.forEachIndexed { index, component ->
            append("    {\"type\": ${component.type.toJsonString()}, ")
            append("\"className\": ${component.className.toJsonString()}, ")
            append("\"exported\": ${component.exported}}")
            appendLine(if (index < result.components.lastIndex) "," else "")
        }
        appendLine("  ],")
        appendLine("  \"signingCertificateSha256\": ${result.signingCertificateSha256.toJsonArray()},")
        appendLine("  \"apkSha256\": ${result.apkSha256.toJsonString()},")
        appendLine("  \"analyzedAtEpochMillis\": ${result.analyzedAtEpochMillis}")
        appendLine("}")
    }

    private fun List<String>.toJsonArray(): String = joinToString(
        prefix = "[",
        postfix = "]",
        separator = ", ",
        transform = { it.toJsonString() },
    )

    private fun String.toJsonString(): String = buildString {
        append('"')
        this@toJsonString.forEach { character ->
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000c' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (character.code < 0x20) {
                    append("\\u%04x".format(character.code))
                } else {
                    append(character)
                }
            }
        }
        append('"')
    }
}
