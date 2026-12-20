package wiki.ecohub.ecoshop.api.sell

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

/** The stacks a sale reads from and takes the sold items out of. */
sealed interface SaleStacks {
    /** Some slots of an inventory. A sale takes the sold items out of the inventory. */
    data class Slots(
        /** The inventory sold from. */
        val inventory: Inventory,
        /** The slots of [inventory] to sell from. */
        val slots: List<Int>
    ) : SaleStacks

    /** Stacks held outside any inventory, such as another plugin's storage. A sale lowers their amounts. */
    data class Loose(
        /** The stacks to sell from. */
        val stacks: List<ItemStack>
    ) : SaleStacks
}
