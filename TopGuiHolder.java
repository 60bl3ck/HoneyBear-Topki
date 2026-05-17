package pl.blackcode.honeybeartopki.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class TopGuiHolder implements InventoryHolder {

    private Inventory inventory;
    private final TopCategory category;

    public TopGuiHolder(TopCategory category) {
        this.category = category;
    }

    public TopCategory getCategory() {
        return category;
    }

    public boolean isMainGui() {
        return category == null;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}