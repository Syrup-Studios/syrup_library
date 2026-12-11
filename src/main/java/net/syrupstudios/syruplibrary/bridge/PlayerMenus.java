package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
//? if <1.21.1 {
/*import net.minecraft.world.entity.LivingEntity;
*///?}
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
//? if <26.1 {
import net.minecraft.world.inventory.ClickType;
//?}
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.syrupstudios.syruplibrary.api.inventory.SyrupWorkstation;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

/** Virtual workstation, trashcan, ender chest, and inventory view menus. */
final class PlayerMenus {
    private static final int INVENTORY_VIEW_SIZE = 45;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private PlayerMenus() {}

    static void openWorkstation(ServerPlayer player, SyrupWorkstation workstation, Component title) {
        BlockPos pos = workstation == SyrupWorkstation.ANVIL
                ? new BlockPos(player.getBlockX(), 2047, player.getBlockZ())
                : player.blockPosition();
        ContainerLevelAccess access = ContainerLevelAccess.create(player.level(), pos);
        net.minecraft.network.chat.Component mcTitle = TextConverter.toMinecraft(title);
        player.openMenu(new SimpleMenuProvider((id, inventory, user) -> switch (workstation) {
            case CRAFTING -> new VirtualCraftingMenu(id, inventory, access);
            case ANVIL -> new VirtualAnvilMenu(id, inventory, access);
            case SMITHING -> new VirtualSmithingMenu(id, inventory, access);
            case STONECUTTER -> new VirtualStonecutterMenu(id, inventory, access);
            case GRINDSTONE -> new VirtualGrindstoneMenu(id, inventory, access);
            case LOOM -> new VirtualLoomMenu(id, inventory, access);
            case CARTOGRAPHY -> new VirtualCartographyTableMenu(id, inventory, access);
        }, mcTitle));
    }

    static void openTrashcan(ServerPlayer player, Component title) {
        SimpleContainer container = new SimpleContainer(27);
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, user) -> new TrashMenu(id, inventory, container),
                TextConverter.toMinecraft(title)));
    }

    static void openEnderChest(ServerPlayer viewer, ServerPlayer owner, Component title) {
        viewer.openMenu(new SimpleMenuProvider(
                (id, inventory, user) -> new EnderChestMenu(id, inventory, owner),
                TextConverter.toMinecraft(title)));
    }

    static void openInventoryView(ServerPlayer viewer, ServerPlayer target, Component title) {
        viewer.openMenu(new SimpleMenuProvider(
                (id, inventory, user) -> new InventoryViewMenu(id, inventory, new PlayerInventoryContainer(target), target),
                TextConverter.toMinecraft(title)));
    }

    private static boolean isOwnerValid(ServerPlayer owner) {
        return !owner.isRemoved() && !owner.hasDisconnected();
    }

    private static boolean isTargetValid(ServerPlayer target) {
        return !target.isRemoved() && target.isAlive() && !target.hasDisconnected();
    }

    private static boolean canEquip(ServerPlayer target, ItemStack stack, EquipmentSlot equipmentSlot) {
        //? if >=1.21.2 {
        /*return target.isEquippableInSlot(stack, equipmentSlot);
        *///?} else if >=1.21.1 {
        return target.getEquipmentSlotForItem(stack) == equipmentSlot;
        //?} else {
        /*return LivingEntity.getEquipmentSlotForItem(stack) == equipmentSlot;
        *///?}
    }

    private static final class TrashMenu extends ChestMenu {
        private final SimpleContainer container;

        private TrashMenu(int id, Inventory inventory, SimpleContainer container) {
            super(MenuType.GENERIC_9x3, id, inventory, container, 3);
            this.container = container;
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            container.clearContent();
        }
    }

    private static final class EnderChestMenu extends ChestMenu {
        private final ServerPlayer owner;

        private EnderChestMenu(int id, Inventory inventory, ServerPlayer owner) {
            super(MenuType.GENERIC_9x3, id, inventory, new EnderChestContainer(owner), 3);
            this.owner = owner;
        }

        @Override
        public boolean stillValid(Player player) {
            return isOwnerValid(owner);
        }
    }

    private static final class EnderChestContainer implements Container {
        private final ServerPlayer owner;

        private EnderChestContainer(ServerPlayer owner) {
            this.owner = owner;
        }

        @Override
        public int getContainerSize() {
            return owner.getEnderChestInventory().getContainerSize();
        }

        @Override
        public boolean isEmpty() {
            return !isOwnerValid(owner) || owner.getEnderChestInventory().isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return isOwnerValid(owner) ? owner.getEnderChestInventory().getItem(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            if (!isOwnerValid(owner)) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = owner.getEnderChestInventory().removeItem(slot, count);
            if (!removed.isEmpty()) {
                setChanged();
            }
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (!isOwnerValid(owner)) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = owner.getEnderChestInventory().removeItemNoUpdate(slot);
            if (!removed.isEmpty()) {
                setChanged();
            }
            return removed;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (isOwnerValid(owner)) {
                owner.getEnderChestInventory().setItem(slot, stack);
                setChanged();
            }
        }

        @Override
        public void setChanged() {
            if (isOwnerValid(owner)) {
                owner.getEnderChestInventory().setChanged();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return isOwnerValid(owner);
        }

        @Override
        public void clearContent() {
            if (isOwnerValid(owner)) {
                owner.getEnderChestInventory().clearContent();
                setChanged();
            }
        }
    }

    private static final class InventoryViewMenu extends ChestMenu {
        private InventoryViewMenu(int id, Inventory inventory,
                                  PlayerInventoryContainer container, ServerPlayer target) {
            super(MenuType.GENERIC_9x5, id, inventory, container, 5);
            for (int index = 0; index < ARMOR_SLOTS.length; index++) {
                Slot slot = slots.get(index);
                EquipmentSlot equipmentSlot = ARMOR_SLOTS[index];
                Slot armorSlot = new Slot(slot.container, slot.getContainerSlot(), slot.x, slot.y
                        //? if >=26.4
                        //, slot.getSection()
                ) {
                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return isTargetValid(target) && canEquip(target, stack, equipmentSlot);
                    }
                };
                armorSlot.index = slot.index;
                slots.set(index, armorSlot);
            }
            for (int index = 5; index <= 8; index++) {
                Slot slot = slots.get(index);
                Slot blockedSlot = new Slot(slot.container, slot.getContainerSlot(), slot.x, slot.y
                        //? if >=26.4
                        //, slot.getSection()
                ) {
                    @Override
                    public boolean mayPickup(Player player) {
                        return false;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public boolean allowModification(Player player) {
                        return false;
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 0;
                    }

                    @Override
                    public int getMaxStackSize(ItemStack stack) {
                        return 0;
                    }
                };
                blockedSlot.index = slot.index;
                slots.set(index, blockedSlot);
            }
        }

        //? if <26.1 {
        @Override
        public void clicked(int slot, int button, ClickType clickType, Player player) {
            if (slot >= 5 && slot <= 8) {
                return;
            }
            super.clicked(slot, button, clickType, player);
        }
        //?}

        @Override
        public boolean canDragTo(Slot slot) {
            return !(slot.index >= 5 && slot.index <= 8) && super.canDragTo(slot);
        }

        @Override
        public boolean canTakeItemForPickAll(ItemStack carried, Slot targetSlot) {
            return !(targetSlot.index >= 5 && targetSlot.index <= 8) && super.canTakeItemForPickAll(carried, targetSlot);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slotIndex) {
            if (slotIndex >= 5 && slotIndex <= 8) {
                return ItemStack.EMPTY;
            }
            Slot slot = slots.get(slotIndex);
            if (slot == null || !slot.hasItem()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = slot.getItem();
            ItemStack copied = stack.copy();
            if (slotIndex < INVENTORY_VIEW_SIZE) {
                if (!moveItemStackTo(stack, INVENTORY_VIEW_SIZE, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 9, INVENTORY_VIEW_SIZE, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            return copied;
        }
    }

    private static final class PlayerInventoryContainer implements Container {
        private final ServerPlayer target;

        private PlayerInventoryContainer(ServerPlayer target) {
            this.target = target;
        }

        @Override
        public int getContainerSize() {
            return INVENTORY_VIEW_SIZE;
        }

        @Override
        public boolean isEmpty() {
            if (!isTargetValid(target)) {
                return true;
            }
            for (int slot = 0; slot < INVENTORY_VIEW_SIZE; slot++) {
                int invSlot = slotToInventory(slot);
                if (invSlot >= 0 && !target.getInventory().getItem(invSlot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot >= 5 && slot <= 8) {
                return new ItemStack(Items.BARRIER);
            }
            int invSlot = slotToInventory(slot);
            if (invSlot < 0 || !isTargetValid(target)) {
                return ItemStack.EMPTY;
            }
            return target.getInventory().getItem(invSlot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            int invSlot = slotToInventory(slot);
            if (invSlot < 0 || !isTargetValid(target)) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = target.getInventory().removeItem(invSlot, amount);
            if (!removed.isEmpty()) {
                setChanged();
            }
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            int invSlot = slotToInventory(slot);
            if (invSlot < 0 || !isTargetValid(target)) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = target.getInventory().removeItemNoUpdate(invSlot);
            if (!removed.isEmpty()) {
                setChanged();
            }
            return removed;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            int invSlot = slotToInventory(slot);
            if (invSlot >= 0 && isTargetValid(target)) {
                target.getInventory().setItem(invSlot, stack);
                setChanged();
            }
        }

        @Override
        public void setChanged() {
            if (isTargetValid(target)) {
                target.getInventory().setChanged();
                target.inventoryMenu.broadcastChanges();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return isTargetValid(target);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            int invSlot = slotToInventory(slot);
            if (invSlot < 0 || !isTargetValid(target)) {
                return false;
            }
            if (slot < ARMOR_SLOTS.length) {
                return canEquip(target, stack, ARMOR_SLOTS[slot]);
            }
            return true;
        }

        @Override
        public void clearContent() {}

        private static int slotToInventory(int slot) {
            if (slot >= 0 && slot <= 3) {
                return 39 - slot;
            }
            if (slot == 4) {
                return 40;
            }
            return slot >= 9 && slot < INVENTORY_VIEW_SIZE ? slot - 9 : -1;
        }
    }

    private static final class VirtualCraftingMenu extends CraftingMenu {
        private VirtualCraftingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualAnvilMenu extends AnvilMenu {
        private VirtualAnvilMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualSmithingMenu extends SmithingMenu {
        private VirtualSmithingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualStonecutterMenu extends StonecutterMenu {
        private VirtualStonecutterMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualGrindstoneMenu extends GrindstoneMenu {
        private VirtualGrindstoneMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualLoomMenu extends LoomMenu {
        private VirtualLoomMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class VirtualCartographyTableMenu extends CartographyTableMenu {
        private VirtualCartographyTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
