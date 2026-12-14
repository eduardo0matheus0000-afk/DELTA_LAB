package com.deltalab.app.modules

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deltalab.app.modules.apkanalyzer.ApkAnalysisHistory
import com.deltalab.app.modules.apkanalyzer.ApkAnalysisHistoryEntry
import com.deltalab.app.modules.apkanalyzer.ApkAnalysisResult
import com.deltalab.app.modules.apkanalyzer.ApkAnalyzer
import com.deltalab.app.modules.apkanalyzer.ApkComponent
import com.deltalab.app.modules.apkanalyzer.ApkReportFormatter
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.ScreenHeading
import com.deltalab.core.designsystem.StatusBadge
import java.io.IOException
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ApkAnalyzerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val analyzer = remember(context) { ApkAnalyzer(context) }
    val historyStore = remember(context) {
        ApkAnalysisHistory(context.getSharedPreferences("delta_lab_preferences", Context.MODE_PRIVATE))
    }
    var result by remember { mutableStateOf<ApkAnalysisResult?>(null) }
    var history by remember { mutableStateOf<List<ApkAnalysisHistoryEntry>>(emptyList()) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(historyStore) {
        try {
            history = withContext(Dispatchers.IO) { historyStore.load() }
        } catch (exception: IOException) {
            errorMessage = exception.message ?: "Não foi possível ler o histórico local."
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            result = null
            scope.launch {
                isAnalyzing = true
                errorMessage = null
                exportMessage = null
                try {
                    val analysis = withContext(Dispatchers.IO) { analyzer.analyze(uri) }
                    result = analysis
                    history = withContext(Dispatchers.IO) { historyStore.record(analysis) }
                } catch (exception: IOException) {
                    errorMessage = exception.message ?: "Não foi possível analisar o APK."
                } catch (exception: SecurityException) {
                    errorMessage = "O Android não concedeu acesso de leitura ao arquivo selecionado."
                } finally {
                    isAnalyzing = false
                }
            }
        }
    }

    val textExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        saveReport(
            context = context,
            uri = uri,
            content = result?.let(ApkReportFormatter::toText),
            scope = scope,
            onSaving = { isExporting = it },
            onError = { errorMessage = it },
            onSaved = { exportMessage = it },
        )
    }
    val jsonExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        saveReport(
            context = context,
            uri = uri,
            content = result?.let(ApkReportFormatter::toJson),
            scope = scope,
            onSaving = { isExporting = it },
            onError = { errorMessage = it },
            onSaved = { exportMessage = it },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ScreenHeading("APK Analyzer", "Inspeção local de pacotes Android")
                HudCard {
                    HudCardContent {
                        StatusBadge("SOMENTE LEITURA · LOCAL")
                        Text(
                            "O APK não é instalado, executado nem enviado. A análise lê o arquivo selecionado neste dispositivo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrimaryText,
                        )
                    }
                }
                Button(
                    onClick = {
                        picker.launch(apkFilePickerMimeTypes())
                    },
                    enabled = !isAnalyzing && !isExporting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isAnalyzing) "Analisando arquivo…" else "Selecionar arquivo APK")
                }
                if (isAnalyzing) CircularProgressIndicator()
                errorMessage?.let { MessageCard("Falha", it) }
                exportMessage?.let { MessageCard("Exportação concluída", it) }
            }
        }

        result?.let { analysis ->
            item {
                AnalysisResultCard(
                    result = analysis,
                    onExportText = { textExporter.launch("DELTA-LAB-${analysis.packageName}.txt") },
                    onExportJson = { jsonExporter.launch("DELTA-LAB-${analysis.packageName}.json") },
                    exportsEnabled = !isAnalyzing && !isExporting,
                )
            }
        }

        item {
            Text("HISTÓRICO LOCAL", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        if (history.isEmpty()) {
            item { MessageCard("Sem análises", "Os últimos 20 resultados analisados neste dispositivo aparecerão aqui.") }
        } else {
            items(history, key = { "${it.analyzedAtEpochMillis}-${it.apkSha256}" }) { entry ->
                HistoryCard(entry)
            }
        }
    }
}

@Composable
private fun AnalysisResultCard(
    result: ApkAnalysisResult,
    onExportText: () -> Unit,
    onExportJson: () -> Unit,
    exportsEnabled: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HudCard {
            HudCardContent {
                Text("RESULTADO DA ANÁLISE", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                DetailLine("Arquivo", result.fileName)
                DetailLine("Tamanho", "${result.fileSizeBytes} bytes")
                DetailLine("Aplicativo", result.applicationName)
                DetailLine("Package name", result.packageName)
                DetailLine("Versão", "${result.versionName ?: "Não informada"} (${result.versionCode})")
                DetailLine("SDK mínimo / alvo", "${result.minSdkVersion} / ${result.targetSdkVersion}")
                DetailLine("SHA-256 do APK", result.apkSha256)
                Text("Assinatura (SHA-256)", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
                if (result.signingCertificateSha256.isEmpty()) {
                    Text("Não disponível no arquivo", style = MaterialTheme.typography.bodySmall, color = MutedText)
                } else {
                    result.signingCertificateSha256.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MutedText) }
                }
                Text("Permissões solicitadas (${result.requestedPermissions.size})", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
                if (result.requestedPermissions.isEmpty()) {
                    Text("Nenhuma declarada", style = MaterialTheme.typography.bodySmall, color = MutedText)
                } else {
                    result.requestedPermissions.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MutedText) }
                }
                Text("Componentes (${result.components.size})", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
                if (result.components.isEmpty()) {
                    Text("Nenhum declarado", style = MaterialTheme.typography.bodySmall, color = MutedText)
                } else {
                    result.components.forEach { ComponentLine(it) }
                }
                Text(
                    "Analisado ${formatDate(result.analyzedAtEpochMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
        onClick = onExportText,
        enabled = exportsEnabled,
            ) { Text("Exportar TXT") }
            OutlinedButton(
        onClick = onExportJson,
        enabled = exportsEnabled,
            ) { Text("Exportar JSON") }
        }
    }
}

@Composable
private fun ComponentLine(component: ApkComponent) {
    Text(
        "${component.type} · ${component.className} · ${if (component.exported) "exportado" else "não exportado"}",
        style = MaterialTheme.typography.bodySmall,
        color = MutedText,
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MutedText)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = PrimaryText)
    }
}

@Composable
private fun HistoryCard(entry: ApkAnalysisHistoryEntry) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(entry.fileName, style = MaterialTheme.typography.titleSmall, color = PrimaryText)
            Text(entry.packageName, style = MaterialTheme.typography.bodySmall, color = MutedText)
            Text(
                "Versão ${entry.versionName ?: "não informada"} · ${formatDate(entry.analyzedAtEpochMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
        }
    }
}

@Composable
private fun MessageCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PrimaryText)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
    }
}

private fun saveReport(
    context: Context,
    uri: Uri?,
    content: String?,
    scope: kotlinx.coroutines.CoroutineScope,
    onSaving: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onSaved: (String) -> Unit,
) {
    if (uri == null) return
    if (content == null) {
        onError("Nenhum resultado de análise está disponível para exportar.")
        return
    }
    scope.launch {
        onSaving(true)
        try {
            withContext(Dispatchers.IO) {
                val output = context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Não foi possível criar o arquivo de relatório.")
                output.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            }
            onSaved("Relatório salvo no local escolhido.")
        } catch (exception: IOException) {
            onError(exception.message ?: "Não foi possível salvar o relatório.")
        } catch (exception: SecurityException) {
            onError("O Android não concedeu permissão para salvar o relatório.")
        } finally {
            onSaving(false)
        }
    }
}

private fun formatDate(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale("pt", "BR"))
        .format(Date(epochMillis))

internal fun apkFilePickerMimeTypes(): Array<String> =
    arrayOf("application/vnd.android.package-archive", "application/octet-stream")
