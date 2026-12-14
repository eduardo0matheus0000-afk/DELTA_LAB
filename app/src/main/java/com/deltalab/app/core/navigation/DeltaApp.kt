package com.deltalab.app.core.navigation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deltalab.app.BuildConfig
import com.deltalab.app.modules.ModuleAvailability
import com.deltalab.app.modules.ModuleCatalog
import com.deltalab.app.modules.ModuleDefinition

private data class MainDestination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val mainDestinations = listOf(
    MainDestination("dashboard", "Início", Icons.Default.Dashboard),
    MainDestination("apk-analyzer", "Analyzer", Icons.Default.Shield),
    MainDestination("weapon-lab", "Weapon Lab", Icons.Default.Tune),
    MainDestination("research-center", "Pesquisa", Icons.Default.Description)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeltaApp(
    darkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: "dashboard"
    val isPrimary = mainDestinations.any { it.route == route }
    val title = when (route) {
        "dashboard" -> "DELTA LAB"
        "settings" -> "Configurações"
        else -> ModuleCatalog.find(route)?.title ?: "DELTA LAB"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (route == "dashboard") {
                            Text("RESEARCH & SIMULATION", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.2.sp)
                        }
                    }
                },
                navigationIcon = {
                    if (!isPrimary) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                        }
                    } else {
                        Icon(Icons.Default.BugReport, contentDescription = "Marca DELTA LAB", modifier = Modifier.padding(start = 16.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurações")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (isPrimary) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val destination = backStackEntry?.destination
                    mainDestinations.forEach { item ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label, maxLines = 1) }
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    onModuleSelected = { navController.navigate(it) },
                    onSettingsSelected = { navController.navigate("settings") }
                )
            }
            ModuleCatalog.modules.forEach { module ->
                composable(module.route) {
                    ModuleScreen(
                        module = module,
                        onRouteSelected = { navController.navigate(it) }
                    )
                }
            }
            composable("settings") {
                SettingsScreen(
                    darkTheme = darkTheme,
                    onThemeChanged = onThemeChanged,
                    onAboutSelected = { navController.navigate("about") }
                )
            }
            composable("about") { AboutScreen() }
        }
    }
}

@Composable
private fun DashboardScreen(
    onModuleSelected: (String) -> Unit,
    onSettingsSelected: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BrandCard()
        }
        item {
            SystemStatusCard()
        }
        item {
            SectionHeading("MÓDULOS", "8 áreas de pesquisa")
        }
        items(ModuleCatalog.modules) { module ->
            ModuleCard(module = module, onClick = { onModuleSelected(module.route) })
        }
        item {
            SectionHeading("ATIVIDADE RECENTE", "Neste dispositivo")
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Nenhuma atividade registrada.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            FilledTonalButton(
                onClick = onSettingsSelected,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Configurações e informações")
            }
        }
    }
}

@Composable
private fun BrandCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(17.dp)).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("Δ", fontSize = 34.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("DELTA LAB", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("Plataforma independente de pesquisa", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text("VERSÃO ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun SystemStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("STATUS DO SISTEMA", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            StatusLine("Aplicativo", "Operacional", true)
            StatusLine("Estado dos módulos", "1 parcial · 7 em desenvolvimento", false)
            StatusLine("Desempenho do dispositivo", "Não disponível", false)
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String, positive: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (positive) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Spacer(Modifier.width(6.dp))
            }
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModuleCard(module: ModuleDefinition, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(module.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(module.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(module.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    when (module.availability) {
                        ModuleAvailability.AVAILABLE -> "PRONTO"
                        ModuleAvailability.PARTIAL -> "PARCIAL"
                        ModuleAvailability.IN_DEVELOPMENT -> "EM BREVE"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (module.availability != ModuleAvailability.IN_DEVELOPMENT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.ArrowForward, contentDescription = "Abrir ${module.title}", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ModuleScreen(module: ModuleDefinition, onRouteSelected: (String) -> Unit) {
    var selectedUri by remember(module.route) { mutableStateOf<Uri?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val apkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
                selectedUri = uri
            } catch (securityException: SecurityException) {
                selectedUri = uri
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(module.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Text(module.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(module.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AvailabilityBadge(module.availability)
                }
            }
        }
        if (module.route == "apk-analyzer") {
            item {
                FilledTonalButton(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Selecionar arquivo APK")
                }
            }
            item {
                InfoPanel(
                    title = if (selectedUri == null) "Nenhum APK selecionado" else "Arquivo selecionado",
                    body = selectedUri?.lastPathSegment ?: "A seleção abre o seletor de arquivos do Android. A análise avançada de pacote será implementada na Missão 02."
                )
            }
            item { InfoPanel("Histórico de análises", "Nenhuma análise registrada.") }
            item { InfoPanel("Resultados", "Informações de pacote e versão aparecerão após a implementação do analisador.") }
        } else {
            item {
                InfoPanel(
                    title = "Módulo em desenvolvimento",
                    body = "Esta área apresenta a estrutura planejada. As funções de simulação e análise ainda não estão implementadas."
                )
            }
            items(module.sections) { section ->
                InfoPanel(section, "Preparado para integração nas próximas missões.")
            }
            if (module.route == "esp-lab") {
                item { InfoPanel("Uso autorizado", "Demonstrações e funcionalidades futuras destinam-se somente a ambientes próprios ou autorizados.") }
            }
            if (module.route == "weapon-lab") {
                item { InfoPanel("Fontes de dados", "Dados confirmados, estimados e inseridos manualmente serão identificados separadamente. Nenhum atributo real de arma é apresentado nesta versão.") }
            }
        }
        item {
            FilledTonalButton(onClick = { onRouteSelected("settings") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Configurações do aplicativo")
            }
        }
    }
}

@Composable
private fun AvailabilityBadge(availability: ModuleAvailability) {
    val label = when (availability) {
        ModuleAvailability.AVAILABLE -> "DISPONÍVEL"
        ModuleAvailability.PARTIAL -> "PARCIAL · ANÁLISE EM DESENVOLVIMENTO"
        ModuleAvailability.IN_DEVELOPMENT -> "EM DESENVOLVIMENTO"
    }
    Text(label, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsScreen(
    darkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onAboutSelected: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Tema escuro", fontWeight = FontWeight.SemiBold)
                        Text("Preferência salva neste dispositivo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = darkTheme, onCheckedChange = onThemeChanged)
                }
            }
        }
        item { InfoPanel("Versão instalada", BuildConfig.VERSION_NAME) }
        item {
            InfoPanel(
                "Dispositivo",
                "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} · Android ${android.os.Build.VERSION.RELEASE}"
            )
        }
        item {
            InfoPanel(
                "Privacidade",
                "O DELTA LAB não solicita permissões no primeiro acesso. Preferências visuais são armazenadas localmente; nenhum dado é enviado a servidores."
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onAboutSelected),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Sobre, créditos e documentação", modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun AboutScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { InfoPanel("DELTA LAB ${BuildConfig.VERSION_NAME}", "Aplicativo Android independente para pesquisa e simulação em ambientes próprios ou autorizados.") }
        item { InfoPanel("Créditos", "Projeto DELTA LAB. Ícones do conjunto Material Design. Marca Δ original, sem afiliação a produtos ou marcas de terceiros.") }
        item { InfoPanel("Documentação", "Consulte README.md, DOCUMENTATION.md, ARCHITECTURE.md e BUILD_GUIDE.md no repositório.") }
        item { InfoPanel("Licença e privacidade", "Esta versão não contém serviços de rede, telemetria nem solicita permissões sensíveis.") }
    }
}
