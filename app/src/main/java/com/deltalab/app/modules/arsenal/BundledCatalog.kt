package com.deltalab.app.modules.arsenal

/**
 * Dados publicados por terceiros, ainda não testados no jogo; nada é confirmado.
 * Os códigos são atribuídos pela fonte à Garena Mobile. As listas de acessórios vêm de
 * outras páginas, sem edição informada, e por isso ficam em builds separadas, sem código.
 */
object BundledCatalog {
    private const val COLLECTED_AT = 1_797_206_400_000L // 14/12/2026

    private val overdrive = DataProvenance(
        sourceName = "Overdrive (código de 26/10/2026, anterior à S12)",
        sourceUrl = "https://gameoverdrive.com.br/delta-force-montar-armas-importar-codigos/",
        updatedAtEpochMillis = COLLECTED_AT,
    )
    private val tipsMake = DataProvenance(
        sourceName = "TipsMake (sem data de publicação do código)",
        sourceUrl = "https://tipsmake.com/top-codes-for-the-best-weapon-setup-in-garena-delta-force",
        updatedAtEpochMillis = COLLECTED_AT,
    )

    private fun guide(name: String, url: String) =
        DataProvenance(sourceName = name, sourceUrl = url, updatedAtEpochMillis = COLLECTED_AT)

    private val zillion = guide(
        "Zilliongamer (atualizado em 13/12/2026; edição não informada)",
        "https://zilliongamer.com/delta-force/c/weapons/best-m4a1-build-delta-force",
    )
    private val sportskeedaAk = guide(
        "Sportskeeda (sem data; edição não informada)",
        "https://sportskeeda.com/esports/best-ak-12-build-delta-force",
    )
    private val sportskeedaCi = guide(
        "Sportskeeda (sem data; edição não informada)",
        "https://www.sportskeeda.com/esports/best-ci-19-build-delta-force",
    )
    private val dexertoSg = guide(
        "Dexerto (07/01/2025; edição não informada)",
        "https://www.dexerto.com/gaming/best-sg552-loadout-in-delta-force-meta-build-and-import-code-3023687/",
    )
    private val dexertoSmg = guide(
        "Dexerto (06/01/2025; edição não informada)",
        "https://www.dexerto.com/gaming/best-smg-45-loadout-in-delta-force-meta-build-and-import-code-3022459/",
    )
    private val gameRant = guide(
        "Game Rant (11/12/2024; edição não informada)",
        "https://gamerant.com/delta-force-best-assault-rifles-car15-aks74-scarh-m4a1-qbz-aug-build/",
    )

    private class Part(val name: String, val category: AttachmentCategory)

    private class Reference(
        val key: String,
        val weapon: String,
        val label: String,
        val source: DataProvenance,
        val modes: Set<GameMode>,
        val parts: List<Part>,
    )

    private fun sight(name: String) = Part(name, AttachmentCategory.SIGHT)
    private fun muzzle(name: String) = Part(name, AttachmentCategory.MUZZLE)
    private fun barrel(name: String) = Part(name, AttachmentCategory.BARREL)
    private fun grip(name: String) = Part(name, AttachmentCategory.GRIP)
    private fun mag(name: String) = Part(name, AttachmentCategory.MAGAZINE)
    private fun stock(name: String) = Part(name, AttachmentCategory.STOCK)
    private fun other(name: String) = Part(name, AttachmentCategory.OTHER)

    private val m4Common = listOf(
        barrel("AR Gabriel Long Barrel Combo"), other("KC Houndguard x6"), sight("Reflex Sight"),
        stock("Restricted Zone Integral Stock"), other("Badger Small Mag Assist"), grip("Folding Grip"),
    )

    private val references = listOf(
        Reference(
            "m4a1-guerra", "M4A1", "Acessórios · Guerra", zillion, setOf(GameMode.WARFARE),
            m4Common + muzzle("Spiral Fire Flash Hider") + mag("5.56x45 30-Round Polymer Mag"),
        ),
        Reference(
            "m4a1-operacoes", "M4A1", "Acessórios · Operações", zillion, setOf(GameMode.OPERATIONS),
            m4Common + muzzle("Silent Suppressor") + mag("M4 45-Round Extended Mag"),
        ),
        Reference(
            "ak-12", "AK-12", "Acessórios (referência)", sportskeedaAk, emptySet(),
            listOf(
                muzzle("Sandstorm Vertical Compensator"), barrel("AK-12 Elite Bipod Long Barrel"),
                grip("Secret Order Bevel Foregrip"), stock("UR Spec Ops Tactical Stock"),
                grip("AK Skeleton Foregrip"), mag("AKS-74 45-Round Extended Mag"),
                other("Badger Small Mag Assist (Black)"), sight("Cobra Accuracy Sight"),
                other("DBAL-X2 Purple Laser-Light Combo"), other("DD Python Handguard"),
            ),
        ),
        Reference(
            "aug", "AUG", "Acessórios (referência)", gameRant, emptySet(),
            listOf(
                barrel("AUG Vanguard"), muzzle("Sandstorm Vertical Compensator"), grip("RK-0 Foregrip"),
                stock("AUG Stock Pad"), other("Universal Cheek Pad"),
            ),
        ),
        Reference(
            "sg552", "SG552", "Acessórios (referência)", dexertoSg, emptySet(),
            listOf(
                grip("K1 Elite Bevel Foregrip"), muzzle("Sandstorm Vertical Compensator"),
                other("KC Hound Handguard"), barrel("SG552 Knight Heavy Barrel"), sight("OSIGHT Red Dot"),
                stock("416 Stable Stock"), grip("AR Heavy Tower Grip"), grip("Balanced Grip Base"),
                mag("45-Round Extended Mag"), other("Small Mag Assist (Black)"),
            ),
        ),
        Reference(
            "smg-45", "SMG-45", "Acessórios (referência)", dexertoSmg, emptySet(),
            listOf(
                muzzle("Sandstorm Vertical Compensator"), grip("K1 Elite Bevel Foregrip"),
                barrel("G-45 Fission Long Barrel"), other("Ranger Handguard"), sight("OSIGHT Red Dot"),
                stock("416 Stable Stock"), grip("AR Heavy Tower Grip"), grip("Balanced Grip Base"),
                other("Hornet SMG Mag Assist (Black)"),
            ),
        ),
        Reference(
            "ci-19", "CI-19", "Acessórios (referência)", sportskeedaCi, emptySet(),
            listOf(
                muzzle("Poseidon Flash Hider"), barrel("SR-3M Cast Steel Tactical Barrel"),
                grip("Resonant Ergonomic Grip"), grip("New Type Vanguard Light Grip"),
                stock("416 Stable Stock"), other("New High-Speed Gas Block"),
                mag("5.8 Newtype 60-Round Drum Mag"), sight("Panoramic Red Dot Sight"),
                other("LA-3C Green Laser-Light Combo"), other("Ranger Handguard"),
            ),
        ),
    )

    val snapshot: ArsenalSnapshot = build(
        entry("M4A1", WeaponCategory.ASSAULT_RIFLE, "Assault Rifle", "6LNRCVO0FPHT1TKSPQS4I", overdrive),
        entry("AK-12", WeaponCategory.ASSAULT_RIFLE, "Assault Rifle", "6GTCHU809B793ILS11ON5", tipsMake),
        entry("AUG", WeaponCategory.ASSAULT_RIFLE, "Assault Rifle", "6F5I6RO09B793ILS11ON5", tipsMake),
        entry("SG552", WeaponCategory.ASSAULT_RIFLE, "Assault Rifle", "6F577V409B793ILS11ON5", tipsMake),
        entry("CI-19", WeaponCategory.ASSAULT_RIFLE, "Assault Rifle", "6FC4LL009B793ILS11ON5", tipsMake),
        entry("SMG-45", WeaponCategory.SUBMACHINE_GUN, "Submachine Gun", "6FC4HF009B793ILS11ON5", tipsMake),
    )

    private fun entry(
        name: String,
        category: WeaponCategory,
        codeType: String,
        codeId: String,
        source: DataProvenance,
    ): Pair<ArsenalWeapon, RecommendedLoadout> {
        val key = name.lowercase()
        val weapon = ArsenalWeapon(id = "bundled-weapon-$key", name = name, category = category, provenance = source)
        return weapon to RecommendedLoadout(
            id = "bundled-build-$key-warfare",
            name = "$name · Guerra",
            weaponId = weapon.id,
            attachmentIds = emptySet(),
            provenance = source,
            modes = setOf(GameMode.WARFARE),
            edition = GameEdition.GARENA_MOBILE,
            buildCode = "$name $codeType-Warfare-$codeId",
        )
    }

    private fun build(vararg entries: Pair<ArsenalWeapon, RecommendedLoadout>): ArsenalSnapshot {
        val weapons = entries.map { it.first }
        val weaponIds = weapons.associate { it.name to it.id }
        val attachments = linkedMapOf<String, ArsenalAttachment>()
        val referenceBuilds = references.map { reference ->
            val weaponId = weaponIds.getValue(reference.weapon)
            val ids = reference.parts.map { part ->
                val id = "bundled-part-" + part.name.lowercase().replace(' ', '-')
                val previous = attachments[id]
                attachments[id] = previous?.copy(compatibleWeaponIds = previous.compatibleWeaponIds + weaponId)
                    ?: ArsenalAttachment(id, part.name, part.category, setOf(weaponId), reference.source)
                id
            }
            RecommendedLoadout(
                id = "bundled-reference-${reference.key}",
                name = "${reference.weapon} · ${reference.label}",
                weaponId = weaponId,
                attachmentIds = ids.toSet(),
                provenance = reference.source,
                modes = reference.modes,
            )
        }
        return ArsenalSnapshot(
            weapons = weapons,
            attachments = attachments.values.toList(),
            recommendations = entries.map { it.second } + referenceBuilds,
        )
    }

    /**
     * Acrescenta apenas o que falta. Registros do usuário nunca são alterados, e uma arma
     * já cadastrada com o mesmo nome é reaproveitada.
     */
    fun mergeInto(current: ArsenalSnapshot, bundled: ArsenalSnapshot = snapshot): ArsenalSnapshot {
        val weapons = current.weapons.toMutableList()
        val weaponIds = bundled.weapons.associate { source ->
            val existing = weapons.firstOrNull { it.id == source.id }
                ?: weapons.firstOrNull { it.name.equals(source.name, ignoreCase = true) }
            if (existing == null) weapons += source
            source.id to (existing?.id ?: source.id)
        }
        val attachments = current.attachments + bundled.attachments
            .filter { new -> current.attachments.none { it.id == new.id } }
            .map { new ->
                new.copy(compatibleWeaponIds = new.compatibleWeaponIds.mapTo(mutableSetOf()) { weaponIds.getValue(it) })
            }
        val builds = current.recommendations + bundled.recommendations
            .filter { new -> current.recommendations.none { it.id == new.id } }
            .map { it.copy(weaponId = weaponIds.getValue(it.weaponId)) }
        return current.copy(weapons = weapons, attachments = attachments, recommendations = builds)
    }
}
