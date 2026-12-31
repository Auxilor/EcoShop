package wiki.ecohub.ecoshop.categories.model

import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.rotation.model.RotationPlan

/** A slot on one page of a category menu, counted from 1. */
data class SlotPosition(val page: Int, val row: Int, val column: Int)

/**
 * Where a category's items go: [staticItems] at their own positions, and, with rotation on,
 * the [rotationSlots] (free `r` slots, numbered in page order) the [plan] fills.
 */
data class CategoryLayout(
    val staticItems: List<ShopItem>,
    val rotationSlots: Map<SlotPosition, Int>,
    val plan: RotationPlan?
) {
    companion object {
        /**
         * Lays out [items] over pages whose mask patterns are [masks] (page number to rows).
         * Rotation items fixed to a slot a static item or another fixed item already holds are
         * passed to [warn] and left out.
         */
        fun from(
            categoryId: String,
            masks: List<Pair<Int, List<String>>>,
            items: List<ShopItem>,
            rotationEnabled: Boolean,
            warn: (String) -> Unit
        ): CategoryLayout {
            if (!rotationEnabled) {
                return CategoryLayout(items, emptyMap(), null)
            }

            val positions = rotationPositions(masks)
            val staticItems = items.filter { !it.rotationEnabled }
            val rotationItems = items.filter { it.rotationEnabled }

            val blocked = staticItems.mapNotNull { item ->
                positions[SlotPosition(page = item.page, row = item.row, column = item.column)]
            }.toSet()
            val fixed = fixedSlots(categoryId, rotationItems, positions, blocked, warn)

            val free = positions.entries.filter { it.value !in blocked }.sortedBy { it.value }
            val slots = free.mapIndexed { index, entry -> entry.key to index }.toMap()

            val fixedIds = fixed.values.map { it.id }.toSet()
            val weighted = rotationItems.filter { it.id !in fixedIds }
            val slotOfPosition = free.mapIndexed { index, entry -> entry.value to index }.toMap()
            val plan = RotationPlan(
                rotatingItems = weighted + fixed.values,
                fixedSlotItems = fixed.mapKeys { (position, _) -> slotOfPosition.getValue(position) },
                capacity = free.size
            )

            return CategoryLayout(staticItems, slots, plan)
        }

        private fun rotationPositions(masks: List<Pair<Int, List<String>>>): Map<SlotPosition, Int> {
            val positions = mutableMapOf<SlotPosition, Int>()
            for ((page, pattern) in masks) {
                for ((rowIndex, row) in pattern.withIndex()) {
                    for ((columnIndex, char) in row.withIndex()) {
                        if (char == 'r') {
                            val position = SlotPosition(page = page, row = rowIndex + 1, column = columnIndex + 1)
                            positions[position] = positions.size
                        }
                    }
                }
            }
            return positions
        }

        private fun fixedSlots(
            categoryId: String,
            rotationItems: List<ShopItem>,
            positions: Map<SlotPosition, Int>,
            blocked: Set<Int>,
            warn: (String) -> Unit
        ): Map<Int, ShopItem> {
            val fixed = mutableMapOf<Int, ShopItem>()
            for (item in rotationItems.filter { it.hasFixedPosition }) {
                val index = positions[SlotPosition(page = item.page, row = item.row, column = item.column)] ?: continue
                val holder = fixed[index]
                when {
                    index in blocked -> warn(
                        "Rotation: fixed-slot rotation item '${item.id}' in category '$categoryId' " +
                            "conflicts with a static item at the same position; skipped."
                    )
                    holder != null -> warn(
                        "Rotation: two fixed-slot rotation items claim r-slot $index in category '$categoryId'; " +
                            "keeping '${holder.id}', skipping '${item.id}'."
                    )
                    else -> fixed[index] = item
                }
            }
            return fixed
        }
    }
}
