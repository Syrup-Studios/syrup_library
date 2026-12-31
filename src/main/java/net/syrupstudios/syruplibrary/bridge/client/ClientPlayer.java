package net.syrupstudios.syruplibrary.bridge.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.syrupstudios.syruplibrary.api.client.SyrupArmorPiece;
import net.syrupstudios.syruplibrary.api.client.SyrupArmorSlot;
import net.syrupstudios.syruplibrary.api.client.SyrupArmorTrim;
import net.syrupstudios.syruplibrary.api.client.SyrupClientPlayer;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import net.syrupstudios.syruplibrary.item.ItemComponents;
//?} else {
/*import net.minecraft.world.item.DyeableLeatherItem;
*///?}
//? if >=1.21.2 {
/*import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
*///?} else {
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.armortrim.ArmorTrim;
//?}

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

final class ClientPlayer implements SyrupClientPlayer {
    final WeakReference<LocalPlayer> player;

    ClientPlayer(LocalPlayer player) {
        this.player = new WeakReference<>(player);
    }

    @Override
    public int armorValue() {
        LocalPlayer current = player.get();
        return current == null ? 0 : current.getArmorValue();
    }

    @Override
    public List<SyrupArmorPiece> armor() {
        List<SyrupArmorPiece> pieces = new ArrayList<>(4);
        LocalPlayer current = player.get();
        if (current != null) {
            addPiece(pieces, current, EquipmentSlot.FEET, SyrupArmorSlot.FEET);
            addPiece(pieces, current, EquipmentSlot.LEGS, SyrupArmorSlot.LEGS);
            addPiece(pieces, current, EquipmentSlot.CHEST, SyrupArmorSlot.CHEST);
            addPiece(pieces, current, EquipmentSlot.HEAD, SyrupArmorSlot.HEAD);
        }
        return pieces;
    }

    private static void addPiece(List<SyrupArmorPiece> pieces, LocalPlayer player, EquipmentSlot slot,
                                 SyrupArmorSlot apiSlot) {
        ItemStack stack = player.getItemBySlot(slot);
        if (stack.isEmpty()) return;

        String itemId = keyId(BuiltInRegistries.ITEM.getResourceKey(stack.getItem()).orElseThrow());
        int separator = itemId.indexOf(':');
        String namespace = itemId.substring(0, separator);
        String path = itemId.substring(separator + 1);
        String assetId = null;
        int points = 0;
        //? if >=1.21.2 {
        /*Equippable equippable = ItemComponents.get(stack, DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot() == slot) {
            assetId = equipmentAsset(equippable);
            points = armorPoints(stack, slot);
        }
        *///?} else {
        if (stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == slot) {
            points = armor.getDefense();
            //? if >=1.20.5 {
            assetId = armor.getMaterial().unwrapKey().map(ClientPlayer::keyId).orElse(null);
            //?} else {
            /*assetId = armor.getMaterial().getName();
            if (assetId != null && !assetId.isEmpty() && assetId.indexOf(':') < 0) {
                assetId = namespace + ":" + assetId;
            }
            *///?}
            if (assetId == null || assetId.isEmpty()) assetId = fallbackAsset(namespace, path);
        }
        //?}

        Integer dyeColor = null;
        if (assetId != null && ("minecraft:leather".equals(assetId) || path.startsWith("leather_"))) {
            //? if >=1.20.5 {
            var dyed = ItemComponents.get(stack, DataComponents.DYED_COLOR);
            dyeColor = dyed == null ? DyedItemColor.LEATHER_COLOR : dyed.rgb();
            //?} else {
            /*if (stack.getItem() instanceof DyeableLeatherItem leather) dyeColor = leather.getColor(stack);
            *///?}
        }

        pieces.add(new SyrupArmorPiece(apiSlot, itemId, assetId, points, stack.hasFoil(),
                stack.getDamageValue(), dyeColor, trim(player, stack)));
    }

    private static String keyId(ResourceKey<?> key) {
        // The key text has the form "ResourceKey[<registry> / <id>]" across the resource ID rename.
        String text = key.toString();
        return text.substring(text.lastIndexOf(" / ") + 3, text.length() - 1);
    }

    private static String fallbackAsset(String namespace, String path) {
        for (String suffix : List.of("_helmet", "_chestplate", "_leggings", "_boots")) {
            if (path.endsWith(suffix)) {
                return namespace + ":" + path.substring(0, path.length() - suffix.length());
            }
        }
        return namespace + ":" + path;
    }

    //? if >=1.21.2 {
    /*private static int armorPoints(ItemStack stack, EquipmentSlot slot) {
        ItemAttributeModifiers modifiers = ItemComponents.get(stack, DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null) return 0;

        // Compute the contribution from a base armor value of zero.
        double base = 0;
        double baseMultiplier = 0;
        double totalMultiplier = 1;
        for (var entry : modifiers.modifiers()) {
            if (!entry.slot().test(slot) || !entry.attribute().equals(Attributes.ARMOR)) continue;
            var modifier = entry.modifier();
            switch (modifier.operation()) {
                case ADD_VALUE -> base += modifier.amount();
                case ADD_MULTIPLIED_BASE -> baseMultiplier += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> totalMultiplier *= 1 + modifier.amount();
            }
        }
        long points = Math.round((base + base * baseMultiplier) * totalMultiplier);
        return (int) Math.clamp(points, 0, Integer.MAX_VALUE);
    }

    private static String equipmentAsset(Equippable equippable) {
        //? if <1.21.9 {
        /^return EquipmentAssetAccess.get(equippable);
        ^///?} else {
        return equippable.assetId().map(ClientPlayer::keyId).orElse(null);
        //?}
    }

    //? if <1.21.9 {
    /^// The equipment model accessor changed within this node's Minecraft range.
    private static final class EquipmentAssetAccess {
        private static final java.lang.reflect.Method ACCESSOR = accessor();

        static String get(Equippable equippable) {
            try {
                var asset = (java.util.Optional<?>) ACCESSOR.invoke(equippable);
                return asset.map(value -> value instanceof ResourceKey<?> key ? keyId(key) : value.toString())
                        .orElse(null);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
        }

        private static java.lang.reflect.Method accessor() {
            //? if fabric {
            try {
                var mappings = net.fabricmc.loader.api.FabricLoader.getInstance().getMappingResolver();
                String name = mappings.mapMethodName("intermediary", "net.minecraft.class_10192",
                        "comp_3176", "()Ljava/util/Optional;");
                return Equippable.class.getMethod(name);
            } catch (NoSuchMethodException exception) {
                throw new IllegalStateException(exception);
            }
            //?} else {
            for (var component : Equippable.class.getRecordComponents()) {
                String name = component.getName();
                if (name.equals("assetId") || name.equals("model")) return component.getAccessor();
            }
            throw new IllegalStateException("Missing equipment asset accessor");
            //?}
        }
    }
    ^///?}
    *///?}

    private static SyrupArmorTrim trim(LocalPlayer player, ItemStack stack) {
        //? if >=1.20.5 {
        ArmorTrim trim = ItemComponents.get(stack, DataComponents.TRIM);
        //?} elif >=1.20.2 {
        /*ArmorTrim trim = ArmorTrim.getTrim(player.level().registryAccess(), stack, false).orElse(null);
        *///?} else {
        /*ArmorTrim trim = ArmorTrim.getTrim(player.level().registryAccess(), stack).orElse(null);
        *///?}
        if (trim == null) return null;
        var pattern = trim.pattern().value();
        //? if neoforge && >=1.21.11 && <26 {
        /*String patternId = ClientAccess.trimPatternId(pattern);
        *///?} else {
        String patternId = pattern.assetId().toString();
        //?}
        String materialId = trim.material().unwrapKey().map(ClientPlayer::keyId).orElse("");
        var color = trim.material().value().description().getStyle().getColor();
        return new SyrupArmorTrim(patternId, materialId, color == null ? 0xFFFFFF : color.getValue());
    }
}
