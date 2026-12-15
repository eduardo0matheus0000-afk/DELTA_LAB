package com.deltalab.app.modules.arsenal

enum class GameMode(val label: String) {
    WARFARE("Guerra (Warfare)"),
    OPERATIONS("Operações (Operations)"),
}

/** Códigos de build de uma edição não são presumidos válidos em outra. */
enum class GameEdition(val label: String) {
    GARENA_MOBILE("Garena Mobile"),
    GLOBAL_MOBILE("Global Mobile"),
    PC("PC"),
    UNKNOWN("Edição não informada"),
}

enum class BuildCompatibility(val label: String) {
    COMPATIBLE("Acessórios compatíveis"),
    UNVERIFIED("Compatibilidade não verificada"),
    INCOMPATIBLE("Há acessório incompatível ou ausente"),
}

data class BuildFilter(
    val query: String = "",
    val weaponId: String? = null,
    val mode: GameMode? = null,
    val edition: GameEdition? = null,
    val favoritesOnly: Boolean = false,
)

object BuildCatalog {
    fun filter(
        snapshot: ArsenalSnapshot,
        filter: BuildFilter,
        favoriteIds: Set<String>,
    ): List<RecommendedLoadout> {
        val weaponNames = snapshot.weapons.associate { it.id to it.name }
        val query = filter.query.trim()
        return snapshot.recommendations.filter { build ->
            (query.isEmpty() ||
                listOf(build.name, weaponNames[build.weaponId].orEmpty(), build.buildCode)
                    .any { it.contains(query, ignoreCase = true) }) &&
                (filter.weaponId == null || build.weaponId == filter.weaponId) &&
                (filter.mode == null || filter.mode in build.modes) &&
                (filter.edition == null || build.edition == filter.edition) &&
                (!filter.favoritesOnly || build.id in favoriteIds)
        }
    }

    /** Código em destaque no card: confirmado, depois Garena, depois o mais recente. */
    fun bestCode(weaponId: String, snapshot: ArsenalSnapshot): RecommendedLoadout? =
        snapshot.recommendations
            .filter {
                it.weaponId == weaponId && it.buildCode.isNotBlank() &&
                    it.provenance.status != DataStatus.OUTDATED
            }
            .maxWithOrNull(
                compareBy<RecommendedLoadout> { hasConfirmedCode(it) }
                    .thenBy { it.edition == GameEdition.GARENA_MOBILE }
                    .thenBy { it.provenance.updatedAtEpochMillis },
            )

    fun compatibility(build: RecommendedLoadout, snapshot: ArsenalSnapshot): BuildCompatibility {
        if (snapshot.weapons.none { it.id == build.weaponId }) return BuildCompatibility.INCOMPATIBLE
        val byId = snapshot.attachments.associateBy { it.id }
        val attachments = build.attachmentIds.map { byId[it] ?: return BuildCompatibility.INCOMPATIBLE }
        return when {
            attachments.any {
                it.compatibleWeaponIds.isNotEmpty() && build.weaponId !in it.compatibleWeaponIds
            } -> BuildCompatibility.INCOMPATIBLE
            attachments.isEmpty() || attachments.any {
                it.compatibleWeaponIds.isEmpty() || it.provenance.status != DataStatus.CONFIRMED
            } ->
                BuildCompatibility.UNVERIFIED
            else -> BuildCompatibility.COMPATIBLE
        }
    }

    /** Um código só é tratado como confirmado com edição, versão e link da fonte. */
    fun hasConfirmedCode(build: RecommendedLoadout): Boolean =
        build.buildCode.isNotBlank() &&
            build.provenance.status == DataStatus.CONFIRMED &&
            isWebUrl(build.provenance.sourceUrl) &&
            build.edition != GameEdition.UNKNOWN &&
            build.gameVersion.isNotBlank()

    fun validate(build: RecommendedLoadout): String? = when {
        build.name.isBlank() || build.provenance.sourceName.isBlank() -> "Informe o nome e a fonte da build."
        build.weaponId.isBlank() -> "Selecione uma arma."
        build.buildCode.isNotBlank() && build.edition == GameEdition.UNKNOWN ->
            "Informe a edição do jogo antes de registrar um código."
        build.provenance.status == DataStatus.CONFIRMED && build.buildCode.isNotBlank() && !hasConfirmedCode(build) ->
            "Código confirmado exige versão do jogo e link da fonte (http ou https)."
        else -> null
    }

    private fun isWebUrl(url: String): Boolean =
        url.startsWith("https://") || url.startsWith("http://")
}
