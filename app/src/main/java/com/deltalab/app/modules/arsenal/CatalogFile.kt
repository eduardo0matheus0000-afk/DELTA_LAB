package com.deltalab.app.modules.arsenal

import java.io.IOException
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Leitor do catálogo publicado (TSV). Todo registro vindo dele é "não confirmado":
 * a confirmação é uma decisão de quem testou o código no jogo.
 */
object CatalogFile {
    fun parse(text: String): ArsenalSnapshot {
        try {
            var version = 0L
            val sources = mutableMapOf<String, DataProvenance>()
            val weapons = linkedMapOf<String, ArsenalWeapon>()
            val attachments = linkedMapOf<String, ArsenalAttachment>()
            val builds = linkedMapOf<String, RecommendedLoadout>()
            text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
                val f = line.split('\t')
                when (f[0]) {
                    "V" -> version = f[1].toLong()
                    "S" -> {
                        require(f.size == 5 && f[3].startsWith("https://"))
                        sources[f[1]] = DataProvenance(
                            sourceName = f[2],
                            sourceUrl = f[3],
                            // Meio-dia UTC: a data exibida não muda com o fuso do aparelho.
                            updatedAtEpochMillis = LocalDate.parse(f[4]).atTime(12, 0)
                                .toInstant(ZoneOffset.UTC).toEpochMilli(),
                        )
                    }
                    "W" -> {
                        require(f.size == 5)
                        weapons[f[1]] = ArsenalWeapon(
                            id = f[1],
                            name = f[2],
                            category = WeaponCategory.valueOf(f[3]),
                            provenance = requireNotNull(sources[f[4]]),
                        )
                    }
                    "B" -> {
                        require(f.size in 9..10 && f[2] in weapons)
                        // O arquivo pode aposentar um código, mas nunca confirmá-lo.
                        require(f.size == 9 || f[9] == DataStatus.OUTDATED.name)
                        val source = requireNotNull(sources[f[7]])
                        val parts = f[8].split('|').filter(String::isNotBlank).map { entry ->
                            val (slot, name) = entry.split(':', limit = 2)
                            val id = "bundled-part-" + name.lowercase().replace(' ', '-')
                            val previous = attachments[id]
                            attachments[id] = previous?.copy(compatibleWeaponIds = previous.compatibleWeaponIds + f[2])
                                ?: ArsenalAttachment(id, name, AttachmentCategory.valueOf(slot), setOf(f[2]), source)
                            id
                        }
                        builds[f[1]] = RecommendedLoadout(
                            id = f[1],
                            name = f[3],
                            weaponId = f[2],
                            attachmentIds = parts.toSet(),
                            provenance = if (f.size == 10) source.copy(status = DataStatus.OUTDATED) else source,
                            modes = f[4].split(',').filter(String::isNotBlank).map(GameMode::valueOf).toSet(),
                            edition = GameEdition.valueOf(f[5]),
                            buildCode = f[6],
                        )
                    }
                    else -> throw IllegalArgumentException("Registro desconhecido.")
                }
            }
            require(version > 0 && weapons.isNotEmpty())
            return ArsenalSnapshot(
                version = version,
                weapons = weapons.values.toList(),
                attachments = attachments.values.toList(),
                recommendations = builds.values.toList(),
            )
        } catch (exception: RuntimeException) {
            throw IOException("O arquivo de catálogo é inválido.", exception)
        }
    }
}
