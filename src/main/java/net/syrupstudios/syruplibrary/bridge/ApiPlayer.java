package net.syrupstudios.syruplibrary.bridge;

import com.mojang.serialization.DynamicOps;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.2 {
/*import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
*///?}
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.inventory.SyrupHatResult;
import net.syrupstudios.syruplibrary.api.inventory.SyrupWorkstation;
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import net.syrupstudios.syruplibrary.api.world.SyrupTeleportResult;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;
import net.syrupstudios.syruplibrary.teleport.SyrupTeleports;
import net.syrupstudios.syruplibrary.teleport.TeleportResult;
import net.syrupstudios.syruplibrary.teleport.TeleportTarget;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;

/** Player handle that is backed by a UUID. It resolves the live player on each call. */
final class ApiPlayer implements SyrupPlayer {
    private final MinecraftServer server;
    private final UUID uuid;
    private final String name;

    ServerPlayer leavingPlayer;

    ApiPlayer(MinecraftServer server, UUID uuid, String name) {
        this.server = Objects.requireNonNull(server, "server");
        this.uuid = Objects.requireNonNull(uuid, "uuid");
        this.name = Objects.requireNonNull(name, "name");
    }

    static ApiPlayer of(ServerPlayer player) {
        MinecraftServer server = ((ServerLevel) player.level()).getServer();
        return new ApiPlayer(server, player.getUUID(), player.getScoreboardName());
    }

    @Override
    public UUID uuid() {
        return uuid;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public boolean isOnline() {
        return resolve() != null;
    }

    @Override
    public SyrupServer server() {
        return new ApiServer(server);
    }

    @Override
    public Component displayName() {
        return TextConverter.toAdventure(require().getDisplayName());
    }

    @Override
    public void refreshDisplayName() {
        ServerPlayer player = require();
        server.getPlayerList().broadcastAll(
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player));
    }

    @Override
    public SyrupLocation location() {
        ServerPlayer player = require();
        return new SyrupLocation(Dimensions.id(player.level().dimension()),
                player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
    }

    @Override
    public float health() {
        return require().getHealth();
    }

    @Override
    public float maxHealth() {
        return require().getMaxHealth();
    }

    @Override
    public void setHealth(float health) {
        require().setHealth(health);
    }

    @Override
    public void setFoodLevel(int foodLevel) {
        require().getFoodData().setFoodLevel(foodLevel);
    }

    @Override
    public void setSaturation(float saturation) {
        require().getFoodData().setSaturation(saturation);
    }

    @Override
    public void clearFire() {
        require().clearFire();
    }

    @Override
    public boolean canFly() {
        return require().getAbilities().mayfly;
    }

    @Override
    public void setCanFly(boolean canFly) {
        ServerPlayer player = require();
        player.getAbilities().mayfly = canFly;
        if (!canFly) {
            player.getAbilities().flying = false;
        }
        player.onUpdateAbilities();
    }

    @Override
    public boolean isFlying() {
        return require().getAbilities().flying;
    }

    @Override
    public void setFlying(boolean flying) {
        ServerPlayer player = require();
        player.getAbilities().flying = flying;
        player.onUpdateAbilities();
    }

    @Override
    public boolean isInvulnerable() {
        return require().getAbilities().invulnerable;
    }

    @Override
    public void setInvulnerable(boolean invulnerable) {
        ServerPlayer player = require();
        player.getAbilities().invulnerable = invulnerable;
        player.onUpdateAbilities();
    }

    @Override
    public boolean isCreativeOrSpectator() {
        GameType gameType = require().gameMode.getGameModeForPlayer();
        return gameType == GameType.CREATIVE || gameType == GameType.SPECTATOR;
    }

    @Override
    public boolean isSpectator() {
        return require().isSpectator();
    }

    @Override
    public OptionalDouble speedBoostPercent(String modifierKey, UUID legacyUuid) {
        String[] parts = Dimensions.parseKeyParts(modifierKey, "modifierKey");
        ServerPlayer player = require();
        AttributeInstance attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return OptionalDouble.empty();
        }
        AttributeModifier modifier = SpeedModifierSupport.getModifier(attribute, parts[0], parts[1], legacyUuid);
        return OptionalDouble.of(modifier == null ? 0.0 : SpeedModifierSupport.getAmount(modifier) * 100.0);
    }

    @Override
    public boolean setSpeedBoostPercent(String modifierKey, UUID legacyUuid, double percent) {
        String[] parts = Dimensions.parseKeyParts(modifierKey, "modifierKey");
        if (!Double.isFinite(percent)) {
            throw new IllegalArgumentException("percent must be finite: " + percent);
        }
        ServerPlayer player = require();
        AttributeInstance attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return false;
        }
        AttributeModifier existing = SpeedModifierSupport.getModifier(attribute, parts[0], parts[1], legacyUuid);
        //? if >=1.21.1 {
        if (SpeedModifierSupport.USE_ID) {
            if (existing != null) {
                attribute.removeModifier(existing);
            }
        } else {
            SpeedModifierSupport.removeByUuid(attribute, parts[0], parts[1], legacyUuid);
        }
        //?} else {
        /*SpeedModifierSupport.removeByUuid(attribute, parts[0], parts[1], legacyUuid);
        *///?}
        if (percent != 0.0) {
            attribute.addPermanentModifier(SpeedModifierSupport.create(parts[0], parts[1], legacyUuid, percent / 100.0));
        }
        return true;
    }

    @Override
    public boolean isAlive() {
        return require().isAlive();
    }

    @Override
    public boolean isRecentlyHurt() {
        return require().hurtTime > 0;
    }

    @Override
    public void sendMessage(Component message) {
        ServerPlayer player = resolve();
        if (player != null) player.sendSystemMessage(TextConverter.toMinecraft(message), false);
    }

    @Override
    public void sendActionBar(Component message) {
        ServerPlayer player = resolve();
        if (player != null) player.sendSystemMessage(TextConverter.toMinecraft(message), true);
    }

    @Override
    public Optional<SyrupLocation> raycastTopBlock(double maxDistance) {
        if (!Double.isFinite(maxDistance) || maxDistance <= 0.0) {
            throw new IllegalArgumentException("maxDistance must be finite and positive: " + maxDistance);
        }
        ServerPlayer player = require();
        Level level = player.level();
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(maxDistance));

        BlockHitResult hitResult = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));
        if (hitResult.getType() == HitResult.Type.MISS) {
            return Optional.empty();
        }
        BlockPos topOfColumn = level.getHeightmapPos(
                Heightmap.Types.MOTION_BLOCKING,
                hitResult.getBlockPos()
        );
        return Optional.of(new SyrupLocation(
                Dimensions.id(level.dimension()),
                topOfColumn.getX() + 0.5,
                topOfColumn.getY(),
                topOfColumn.getZ() + 0.5,
                player.getYRot(),
                player.getXRot()
        ));
    }

    @Override
    public SyrupTeleportResult teleport(SyrupLocation location) {
        Objects.requireNonNull(location, "location");
        ServerPlayer player = resolve();
        if (player == null) return SyrupTeleportResult.PLAYER_OFFLINE;
        var key = Dimensions.key(server, location.dimension());
        if (key == null) return SyrupTeleportResult.UNKNOWN_DIMENSION;

        TeleportTarget target = new TeleportTarget(key,
                new Vec3(location.x(), location.y(), location.z()), location.yaw(), location.pitch());
        TeleportResult result = SyrupTeleports.teleport(player, target);
        return switch (result) {
            case SUCCESS -> SyrupTeleportResult.SUCCESS;
            case INVALID_DESTINATION -> SyrupTeleportResult.INVALID_DESTINATION;
            case UNKNOWN_DIMENSION -> SyrupTeleportResult.UNKNOWN_DIMENSION;
            case WRONG_THREAD -> throw new IllegalStateException("Players must be teleported on the server thread");
            case TELEPORT_REJECTED -> SyrupTeleportResult.REJECTED;
        };
    }

    @Override
    public void openWorkstation(SyrupWorkstation workstation, Component title) {
        Objects.requireNonNull(workstation, "workstation");
        Objects.requireNonNull(title, "title");
        PlayerMenus.openWorkstation(require(), workstation, title);
    }

    @Override
    public void openTrashcan(Component title) {
        Objects.requireNonNull(title, "title");
        PlayerMenus.openTrashcan(require(), title);
    }

    @Override
    public void openEnderChest(SyrupPlayer owner, Component title) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(title, "title");
        ServerPlayer viewer = require();
        ServerPlayer target = ((ApiPlayer) owner).require();
        PlayerMenus.openEnderChest(viewer, target, title);
    }

    @Override
    public void openInventoryView(SyrupPlayer target, Component title) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(title, "title");
        ServerPlayer viewer = require();
        ServerPlayer targetPlayer = ((ApiPlayer) target).require();
        PlayerMenus.openInventoryView(viewer, targetPlayer, title);
    }

    @Override
    public List<SyrupCompound> captureInventoryItems(boolean hotbarOnly) {
        ServerPlayer player = require();
        int limit = hotbarOnly ? 9 : player.getInventory().getContainerSize();
        DynamicOps<Tag> ops = serializationOps(server);
        List<SyrupCompound> result = new ArrayList<>();
        for (int slot = 0; slot < limit; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack.CODEC.encodeStart(ops, stack.copy())
                    .result()
                    .ifPresent(tag -> {
                        if (tag instanceof CompoundTag compound) {
                            result.add(TagConverter.toApi(compound));
                        }
                    });
        }
        return List.copyOf(result);
    }

    @Override
    public int giveItems(List<SyrupCompound> items, boolean dropExcess) {
        Objects.requireNonNull(items, "items");
        ServerPlayer player = require();
        DynamicOps<Tag> ops = serializationOps(server);
        int given = 0;
        for (SyrupCompound itemTag : items) {
            if (itemTag == null) {
                continue;
            }
            Optional<ItemStack> decoded = ItemStack.CODEC.parse(ops, TagConverter.toMinecraft(itemTag)).result();
            if (decoded.isEmpty()) {
                continue;
            }
            ItemStack stack = decoded.get().copy();
            if (stack.isEmpty()) {
                continue;
            }
            int before = stack.getCount();
            player.getInventory().add(stack);
            if (!stack.isEmpty() && dropExcess) {
                dropItem(player, stack);
                stack.setCount(0);
            }
            if (stack.getCount() < before) {
                given++;
            }
        }
        return given;
    }

    @Override
    public SyrupHatResult equipMainHandAsHat() {
        ServerPlayer player = require();
        ItemStack handItem = player.getMainHandItem().copy();
        if (handItem.isEmpty()) {
            return SyrupHatResult.EMPTY_HAND;
        }
        ItemStack headItem = player.getItemBySlot(EquipmentSlot.HEAD).copy();
        if (!headItem.isEmpty() && player.gameMode.getGameModeForPlayer() != GameType.CREATIVE
                && hasBindingCurse(headItem)) {
            return SyrupHatResult.BINDING_CURSE;
        }
        if (handItem.getCount() > 1) {
            player.setItemSlot(EquipmentSlot.HEAD, handItem.copyWithCount(1));
            player.setItemInHand(InteractionHand.MAIN_HAND, handItem.copyWithCount(handItem.getCount() - 1));
            if (!headItem.isEmpty() && !player.getInventory().add(headItem) && !headItem.isEmpty()) {
                dropItem(player, headItem);
            }
        } else {
            player.setItemInHand(InteractionHand.MAIN_HAND, headItem);
            player.setItemSlot(EquipmentSlot.HEAD, handItem);
        }
        return SyrupHatResult.SUCCESS;
    }

    static DynamicOps<Tag> serializationOps(MinecraftServer server) {
        //? if >=1.21.1 {
        return server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        //?} else {
        /*return NbtOps.INSTANCE;
        *///?}
    }

    private static void dropItem(ServerPlayer player, ItemStack stack) {
        Level level = player.level();
        ItemEntity entity = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), stack.copy());
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private static boolean hasBindingCurse(ItemStack stack) {
        //? if >=1.21.2 {
        /*return EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
        *///?} elif >=1.21.1 {
        return BindingCurseSupport.test(stack);
        //?} else {
        /*return EnchantmentHelper.hasBindingCurse(stack);
        *///?}
    }

    //? if >=1.21.1 && <1.21.2 {
    private static final class BindingCurseSupport {
        private static final String HELPER = "net.minecraft.class_1890";
        private static final String STACK = "Lnet/minecraft/class_1799;";
        private static final String COMPONENT = "Lnet/minecraft/class_9331;";
        private static final String EFFECTS = "net.minecraft.class_9701";

        private record Check(Method method, Object effect) {}

        private static final Check CHECK = findCheck();

        private static Check findCheck() {
            String legacy = "hasBindingCurse";
            String modern = "has";
            String effects = "net.minecraft.world.item.enchantment.EnchantmentEffectComponents";
            String preventArmorChange = "PREVENT_ARMOR_CHANGE";
            //? if fabric {
            var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
            if (!loader.isDevelopmentEnvironment()) {
                var mappings = loader.getMappingResolver();
                legacy = mappings.mapMethodName("intermediary", HELPER, "method_8224", "(" + STACK + ")Z");
                modern = mappings.mapMethodName("intermediary", HELPER, "method_60142", "(" + STACK + COMPONENT + ")Z");
                effects = mappings.mapClassName("intermediary", EFFECTS);
                preventArmorChange = mappings.mapFieldName("intermediary", EFFECTS, "field_51656", COMPONENT);
            }
            //?}
            try {
                return new Check(EnchantmentHelper.class.getMethod(legacy, ItemStack.class), null);
            } catch (NoSuchMethodException ignored) {
                try {
                    var field = Class.forName(effects).getField(preventArmorChange);
                    var method = EnchantmentHelper.class.getMethod(modern, ItemStack.class, field.getType());
                    return new Check(method, field.get(null));
                } catch (ReflectiveOperationException exception) {
                    throw new IllegalStateException("Could not locate the binding curse check", exception);
                }
            }
        }

        private static boolean test(ItemStack stack) {
            try {
                if (CHECK.effect() == null) {
                    return (boolean) CHECK.method().invoke(null, stack);
                }
                return (boolean) CHECK.method().invoke(null, stack, CHECK.effect());
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not check the binding curse", exception);
            }
        }
    }
    //?}

    @Override
    public void disconnect(Component reason) {
        Objects.requireNonNull(reason, "reason");
        require().connection.disconnect(TextConverter.toMinecraft(reason));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ApiPlayer player && uuid.equals(player.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }

    private ServerPlayer resolve() {
        ServerPlayer leaving = leavingPlayer;
        if (leaving != null) return leaving;
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player == null || player.isRemoved() || player.hasDisconnected()) return null;
        return player;
    }

    private ServerPlayer require() {
        ServerPlayer player = resolve();
        if (player == null) throw new IllegalStateException("Player is offline: " + name);
        return player;
    }

    private static final class SpeedModifierSupport {
        private static final boolean USE_ID;
        private static final Constructor<AttributeModifier> MODIFIER_CONSTRUCTOR;
        private static final Method ID_FACTORY;
        private static final Method GET_MODIFIER;
        private static final Method REMOVE_BY_UUID;
        private static final Method GET_AMOUNT;
        private static final AttributeModifier.Operation OPERATION =
                //? if >=1.20.5 {
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
                //?} else {
                /*AttributeModifier.Operation.MULTIPLY_TOTAL;
                *///?}

        static {
            Constructor<AttributeModifier> idCtor = null;
            Constructor<AttributeModifier> uuidCtor = null;
            for (Constructor<?> candidate : AttributeModifier.class.getConstructors()) {
                Class<?>[] params = candidate.getParameterTypes();
                if (params.length == 3
                        && params[0] != UUID.class
                        && params[0] != String.class
                        && params[1] == double.class
                        && params[2] == AttributeModifier.Operation.class) {
                    @SuppressWarnings("unchecked")
                    Constructor<AttributeModifier> typed = (Constructor<AttributeModifier>) candidate;
                    idCtor = typed;
                } else if (params.length == 4
                        && params[0] == UUID.class
                        && params[1] == String.class
                        && params[2] == double.class
                        && params[3] == AttributeModifier.Operation.class) {
                    @SuppressWarnings("unchecked")
                    Constructor<AttributeModifier> typed = (Constructor<AttributeModifier>) candidate;
                    uuidCtor = typed;
                }
            }
            if (idCtor != null) {
                Class<?> idType = idCtor.getParameterTypes()[0];
                USE_ID = true;
                MODIFIER_CONSTRUCTOR = idCtor;
                ID_FACTORY = findStaticIdFactory(idType);
                GET_MODIFIER = findGetModifier(idType);
                REMOVE_BY_UUID = null;
            } else if (uuidCtor != null) {
                USE_ID = false;
                MODIFIER_CONSTRUCTOR = uuidCtor;
                ID_FACTORY = null;
                GET_MODIFIER = findGetModifier(UUID.class);
                REMOVE_BY_UUID = findRemoveByUuid();
            } else {
                throw new IllegalStateException("Could not find supported AttributeModifier constructor");
            }
            GET_AMOUNT = findGetAmount();
        }

        private static Method findStaticIdFactory(Class<?> idType) {
            for (Method method : idType.getMethods()) {
                int mods = method.getModifiers();
                Class<?>[] params = method.getParameterTypes();
                if (Modifier.isPublic(mods)
                        && Modifier.isStatic(mods)
                        && method.getReturnType() == idType
                        && params.length == 2
                        && params[0] == String.class
                        && params[1] == String.class) {
                    return method;
                }
            }
            throw new IllegalStateException("Could not find static (String, String) factory on " + idType.getName());
        }

        private static Method findGetModifier(Class<?> keyType) {
            for (Method method : AttributeInstance.class.getMethods()) {
                int mods = method.getModifiers();
                Class<?>[] params = method.getParameterTypes();
                if (Modifier.isPublic(mods)
                        && !Modifier.isStatic(mods)
                        && method.getReturnType() == AttributeModifier.class
                        && params.length == 1
                        && params[0] == keyType) {
                    return method;
                }
            }
            throw new IllegalStateException("Could not find AttributeInstance modifier lookup for " + keyType.getName());
        }

        private static Method findRemoveByUuid() {
            for (Method method : AttributeInstance.class.getMethods()) {
                int mods = method.getModifiers();
                Class<?>[] params = method.getParameterTypes();
                if (Modifier.isPublic(mods)
                        && !Modifier.isStatic(mods)
                        && method.getReturnType() == void.class
                        && params.length == 1
                        && params[0] == UUID.class) {
                    return method;
                }
            }
            throw new IllegalStateException("Could not find AttributeInstance.removeModifier(UUID)");
        }

        private static Method findGetAmount() {
            for (Method method : AttributeModifier.class.getMethods()) {
                int mods = method.getModifiers();
                if (Modifier.isPublic(mods)
                        && !Modifier.isStatic(mods)
                        && method.getReturnType() == double.class
                        && method.getParameterCount() == 0) {
                    return method;
                }
            }
            throw new IllegalStateException("Could not find AttributeModifier amount getter");
        }

        private static Object resolveKey(String namespace, String path, UUID legacyUuid) {
            if (!USE_ID) {
                if (legacyUuid != null) {
                    return legacyUuid;
                }
                return UUID.nameUUIDFromBytes((namespace + ":" + path).getBytes(StandardCharsets.UTF_8));
            }
            try {
                return ID_FACTORY.invoke(null, namespace, path);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof IllegalArgumentException iae) {
                    throw iae;
                }
                throw new IllegalArgumentException("Invalid modifierKey: " + namespace + ":" + path, cause);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to construct modifier id: " + namespace + ":" + path, e);
            }
        }

        private static AttributeModifier getModifier(AttributeInstance instance, String namespace, String path, UUID legacyUuid) {
            Object key = resolveKey(namespace, path, legacyUuid);
            try {
                return (AttributeModifier) GET_MODIFIER.invoke(instance, key);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to read attribute modifier", e);
            }
        }

        private static void removeByUuid(AttributeInstance instance, String namespace, String path, UUID legacyUuid) {
            UUID uuid = (UUID) resolveKey(namespace, path, legacyUuid);
            try {
                REMOVE_BY_UUID.invoke(instance, uuid);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to remove attribute modifier", e);
            }
        }

        private static double getAmount(AttributeModifier modifier) {
            try {
                return (double) GET_AMOUNT.invoke(modifier);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to read attribute modifier amount", e);
            }
        }

        private static AttributeModifier create(String namespace, String path, UUID legacyUuid, double amount) {
            try {
                if (USE_ID) {
                    Object id = resolveKey(namespace, path, legacyUuid);
                    return MODIFIER_CONSTRUCTOR.newInstance(id, amount, OPERATION);
                }
                UUID uuid = (UUID) resolveKey(namespace, path, legacyUuid);
                return MODIFIER_CONSTRUCTOR.newInstance(uuid, namespace + ":" + path, amount, OPERATION);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to create attribute modifier", e);
            }
        }
    }
}
