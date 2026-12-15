package com.deltalab.app.modules.arsenal

/**
 * Mescla em três vias. Um registro do catálogo que o usuário não alterou é atualizado;
 * o que ele criou ou editou é mantido. Nada é removido.
 */
object CatalogMerge {
    class Result(val merged: ArsenalSnapshot, val base: ArsenalSnapshot)

    fun merge(current: ArsenalSnapshot, base: ArsenalSnapshot, incoming: ArsenalSnapshot): Result {
        // Reaproveita uma arma que o usuário já cadastrou com o mesmo nome.
        val weaponIds = incoming.weapons.associate { new ->
            val existing = current.weapons.firstOrNull { it.id == new.id }
                ?: current.weapons.firstOrNull { it.name.equals(new.name, ignoreCase = true) }
            new.id to (existing?.id ?: new.id)
        }
        fun mapped(id: String) = weaponIds[id] ?: id

        val weapons = incoming.weapons.filter { mapped(it.id) == it.id }
        val attachments = incoming.attachments.map { part ->
            part.copy(compatibleWeaponIds = part.compatibleWeaponIds.mapTo(mutableSetOf(), ::mapped))
        }
        val builds = incoming.recommendations.map { it.copy(weaponId = mapped(it.weaponId)) }

        return Result(
            merged = current.copy(
                version = maxOf(current.version, incoming.version),
                weapons = combine(current.weapons, base.weapons, weapons) { it.id },
                attachments = combine(current.attachments, base.attachments, attachments) { it.id },
                recommendations = combine(current.recommendations, base.recommendations, builds) { it.id },
            ),
            base = incoming.copy(weapons = weapons, attachments = attachments, recommendations = builds),
        )
    }

    private fun <T> combine(current: List<T>, base: List<T>, incoming: List<T>, id: (T) -> String): List<T> {
        val original = base.associateBy(id)
        val updates = incoming.associateBy(id)
        val kept = current.map { local ->
            val update = updates[id(local)]
            if (update != null && local == original[id(local)]) update else local
        }
        val known = current.mapTo(mutableSetOf(), id)
        return kept + incoming.filter { id(it) !in known }
    }
}
