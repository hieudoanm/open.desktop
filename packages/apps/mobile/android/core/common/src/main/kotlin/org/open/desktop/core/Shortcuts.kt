package org.open.desktop.core

enum class ShortcutAction {
    OPEN_LAUNCHER,
    OPEN_SEARCH,
    CLOSE_SURFACE,
    SWITCH_APPLICATION,
    CLOSE_WINDOW,
    COPY,
    PASTE,
    CUT,
    SELECT_ALL,
}

data class KeyCombination(
    val keyName: String,
    val ctrl: Boolean = false,
    val alt: Boolean = false,
    val meta: Boolean = false,
    val shift: Boolean = false,
) {
    val normalized: String =
        listOfNotNull(
            if (ctrl) "ctrl" else null,
            if (alt) "alt" else null,
            if (meta) "meta" else null,
            if (shift) "shift" else null,
            keyName.lowercase(),
        ).joinToString("+")
}

class ShortcutMap(
    val bindings: Map<KeyCombination, ShortcutAction> = defaults,
) {
    fun actionFor(combination: KeyCombination): ShortcutAction? = bindings[combination]

    fun conflicts(): Map<KeyCombination, List<ShortcutAction>> =
        bindings.entries
            .groupBy({ it.key }, { it.value })
            .filterValues { it.distinct().size > 1 }

    fun rebinding(
        combination: KeyCombination,
        action: ShortcutAction,
    ): ShortcutMap {
        val withoutAction = bindings.filterValues { it != action }
        return ShortcutMap(withoutAction + (combination to action))
    }

    companion object {
        val defaults: Map<KeyCombination, ShortcutAction> =
            linkedMapOf(
                KeyCombination("meta", meta = true) to ShortcutAction.OPEN_LAUNCHER,
                KeyCombination("k", ctrl = true) to ShortcutAction.OPEN_SEARCH,
                KeyCombination("escape") to ShortcutAction.CLOSE_SURFACE,
                KeyCombination("tab", alt = true) to ShortcutAction.SWITCH_APPLICATION,
                KeyCombination("f4", alt = true) to ShortcutAction.CLOSE_WINDOW,
                KeyCombination("c", ctrl = true) to ShortcutAction.COPY,
                KeyCombination("v", ctrl = true) to ShortcutAction.PASTE,
                KeyCombination("x", ctrl = true) to ShortcutAction.CUT,
                KeyCombination("a", ctrl = true) to ShortcutAction.SELECT_ALL,
            )
    }
}
