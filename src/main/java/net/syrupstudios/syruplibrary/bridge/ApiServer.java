package net.syrupstudios.syruplibrary.bridge;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.server.SyrupProfile;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import java.util.OptionalInt;
import net.syrupstudios.syruplibrary.api.world.SyrupWorldBorder;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Server handle that wraps the running {@link MinecraftServer}. */
final class ApiServer implements SyrupServer {
    private static final double PLAYER_HALF_WIDTH = 0.6F / 2;
    private static final double PLAYER_HEIGHT = 1.8F;
    private static final Set<Block> HAZARDOUS_GROUND_BLOCKS = Set.of(
            Blocks.LAVA,
            Blocks.MAGMA_BLOCK,
            Blocks.CACTUS,
            Blocks.FIRE,
            Blocks.SOUL_FIRE,
            Blocks.CAMPFIRE,
            Blocks.SOUL_CAMPFIRE,
            Blocks.SWEET_BERRY_BUSH,
            Blocks.POWDER_SNOW,
            Blocks.WITHER_ROSE,
            Blocks.POINTED_DRIPSTONE,
            Blocks.NETHER_PORTAL,
            Blocks.END_PORTAL,
            Blocks.END_GATEWAY
    );
    private static final Set<Block> HAZARDOUS_PASSABLE_BLOCKS = Set.of(
            Blocks.LAVA,
            Blocks.FIRE,
            Blocks.SOUL_FIRE,
            Blocks.SWEET_BERRY_BUSH,
            Blocks.POWDER_SNOW,
            Blocks.WITHER_ROSE,
            Blocks.COBWEB,
            Blocks.NETHER_PORTAL,
            Blocks.END_PORTAL,
            Blocks.END_GATEWAY
    );

    private final MinecraftServer server;

    ApiServer(MinecraftServer server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public List<SyrupPlayer> onlinePlayers() {
        return server.getPlayerList().getPlayers().stream().<SyrupPlayer>map(ApiPlayer::of).toList();
    }

    @Override
    public Optional<SyrupPlayer> player(UUID uuid) {
        return Optional.ofNullable(server.getPlayerList().getPlayer(uuid)).<SyrupPlayer>map(ApiPlayer::of);
    }

    @Override
    public Optional<SyrupPlayer> player(String name) {
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> player.getScoreboardName().equalsIgnoreCase(name))
                .findFirst()
                .<SyrupPlayer>map(ApiPlayer::of);
    }

    @Override
    public SyrupPlayer offlinePlayer(UUID uuid, String name) {
        return new ApiPlayer(server, uuid, name);
    }

    @Override
    public Optional<UUID> cachedPlayerId(String name) {
        //? if >=1.21.11 {
        /*return server.services().nameToIdCache().get(name).map(entry -> entry.id());
        *///?} else {
        var cache = server.getProfileCache();
        if (cache == null) return Optional.empty();
        return cache.get(name).map(profile -> profile.getId());
        //?}
    }

    @Override
    public Optional<String> cachedPlayerName(UUID uuid) {
        Objects.requireNonNull(uuid, "uuid");
        //? if >=1.21.11 {
        /*return server.services().nameToIdCache().get(uuid).map(entry -> entry.name());
        *///?} else {
        var cache = server.getProfileCache();
        if (cache == null) return Optional.empty();
        return cache.get(uuid).map(profile -> profile.getName());
        //?}
    }

    @Override
    public Optional<SyrupProfile> cachedProfile(String name) {
        //? if >=1.21.11 {
        /*return server.services().nameToIdCache().get(name)
                .map(entry -> new SyrupProfile(entry.id(), entry.name()));
        *///?} else {
        var cache = server.getProfileCache();
        if (cache == null) return Optional.empty();
        return cache.get(name).map(profile -> new SyrupProfile(profile.getId(), profile.getName()));
        //?}
    }

    @Override
    public boolean hasPlayerData(UUID uuid) {
        Path directory = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
        return Files.isRegularFile(directory.resolve(uuid + ".dat"));
    }

    @Override
    public Path worldDirectory() {
        return server.getWorldPath(LevelResource.ROOT);
    }

    @Override
    public String levelName() {
        return server.getWorldData().getLevelName();
    }

    @Override
    public SyrupLocation spawnLocation() {
        ServerLevel overworld = server.overworld();
        //? if >=1.21.11 {
        /*BlockPos pos = overworld.getRespawnData().pos();
        *///?} else {
        BlockPos pos = overworld.getSharedSpawnPos();
        //?}
        return new SyrupLocation(Dimensions.id(Level.OVERWORLD),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0F, 0.0F);
    }

    @Override
    public Optional<SyrupWorldBorder> worldBorder(String dimension) {
        var key = Dimensions.key(server, dimension);
        if (key == null) return Optional.empty();
        ServerLevel level = server.getLevel(key);
        if (level == null) return Optional.empty();
        WorldBorder border = level.getWorldBorder();
        return Optional.of(new SyrupWorldBorder(
                border.getCenterX(),
                border.getCenterZ(),
                border.getMinX(),
                border.getMaxX(),
                border.getMinZ(),
                border.getMaxZ()
        ));
    }

    @Override
    public Optional<SyrupLocation> findSafeRandomLocation(
            String dimension,
            double centerX,
            double centerZ,
            int minDistance,
            int maxDistance,
            int maxAttempts,
            boolean avoidOceans,
            float yaw,
            float pitch
    ) {
        if (dimension == null || dimension.isBlank()) {
            throw new IllegalArgumentException("dimension must not be null or blank");
        }
        if (!Double.isFinite(centerX) || !Double.isFinite(centerZ)) {
            throw new IllegalArgumentException("center coordinates must be finite");
        }
        if (minDistance < 0) {
            throw new IllegalArgumentException("minDistance must be non-negative: " + minDistance);
        }
        if (maxDistance < minDistance) {
            throw new IllegalArgumentException("maxDistance must be >= minDistance");
        }
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("maxAttempts must be positive: " + maxAttempts);
        }
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("yaw and pitch must be finite");
        }

        var key = Dimensions.key(server, dimension);
        if (key == null) return Optional.empty();
        ServerLevel level = server.getLevel(key);
        if (level == null) return Optional.empty();

        WorldBorder border = level.getWorldBorder();
        double minBorderX = Math.max(border.getMinX() + 1, -30_000_000.0);
        double maxBorderX = Math.min(border.getMaxX() - 1, 30_000_000.0);
        double minBorderZ = Math.max(border.getMinZ() + 1, -30_000_000.0);
        double maxBorderZ = Math.min(border.getMaxZ() - 1, 30_000_000.0);
        boolean hasCeiling = level.dimensionType().hasCeiling();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        double minSq = (double) minDistance * minDistance;
        double maxSq = (double) maxDistance * maxDistance;

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            double distance = maxSq <= minSq ? minDistance
                    : Math.sqrt(minSq + random.nextDouble() * (maxSq - minSq));
            double angle = random.nextDouble() * Math.PI * 2.0;
            double rawX = centerX + Math.cos(angle) * distance;
            double rawZ = centerZ + Math.sin(angle) * distance;

            if (rawX < minBorderX || rawX > maxBorderX || rawZ < minBorderZ || rawZ > maxBorderZ) {
                continue;
            }

            int x = (int) Math.floor(rawX);
            int z = (int) Math.floor(rawZ);
            double landingX = x + 0.5;
            double landingZ = z + 0.5;
            if (landingX < minBorderX || landingX > maxBorderX || landingZ < minBorderZ || landingZ > maxBorderZ) {
                continue;
            }
            double finalDist = Math.hypot(landingX - centerX, landingZ - centerZ);
            if (finalDist < minDistance || finalDist > maxDistance) {
                continue;
            }
            if (avoidOceans && !hasCeiling) {
                Holder<Biome> biome = level.getBiome(new BlockPos(x, 64, z));
                if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)) {
                    continue;
                }
            }

            level.getChunk(x >> 4, z >> 4);
            Optional<BlockPos> landing = findColumnLanding(level, x, z, hasCeiling);
            if (landing.isPresent()) {
                BlockPos pos = landing.get();
                return Optional.of(new SyrupLocation(
                        Dimensions.id(level.dimension()),
                        x + 0.5,
                        pos.getY(),
                        z + 0.5,
                        yaw,
                        pitch
                ));
            }
        }
        return Optional.empty();
    }

    private static Optional<BlockPos> findColumnLanding(ServerLevel level, int x, int z, boolean hasCeiling) {
        if (!hasCeiling) {
            int feetY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, feetY, z);
            return isSafeLandingSpot(level, feet) ? Optional.of(feet) : Optional.empty();
        }
        int minY = getMinY(level) + 2;
        int maxY = Math.min(getMaxY(level) - 2, level.dimensionType().logicalHeight() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (isSafeLandingSpot(level, cursor)) {
                return Optional.of(cursor.immutable());
            }
        }
        return Optional.empty();
    }

    private static boolean isSafeLandingSpot(ServerLevel level, BlockPos feetPos) {
        int y = feetPos.getY();
        if (y <= getMinY(level) || y >= getMaxY(level) - 1) {
            return false;
        }
        BlockPos groundPos = feetPos.below();
        BlockState ground = level.getBlockState(groundPos);
        if (!ground.getFluidState().isEmpty()
                || HAZARDOUS_GROUND_BLOCKS.contains(ground.getBlock())) {
            return false;
        }
        double x = feetPos.getX() + 0.5;
        double z = feetPos.getZ() + 0.5;
        AABB standing = new AABB(x - PLAYER_HALF_WIDTH, y, z - PLAYER_HALF_WIDTH,
                x + PLAYER_HALF_WIDTH, y + PLAYER_HEIGHT, z + PLAYER_HALF_WIDTH);
        AABB support = new AABB(standing.minX, y - 1.0E-5, standing.minZ, standing.maxX, y, standing.maxZ);
        return isSafePassable(level, feetPos) && isSafePassable(level, feetPos.above())
                && !level.getBlockCollisions(null, standing).iterator().hasNext()
                && level.getBlockCollisions(null, support).iterator().hasNext();
    }

    private static boolean isSafePassable(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty()
                && !HAZARDOUS_PASSABLE_BLOCKS.contains(state.getBlock());
    }

    private static int getMinY(ServerLevel level) {
        //? if >=1.21.2 {
        /*return level.getMinY();
        *///?} else {
        return level.getMinBuildHeight();
        //?}
    }

    private static int getMaxY(ServerLevel level) {
        //? if >=1.21.2 {
        /*return level.getMaxY();
        *///?} else {
        return level.getMaxBuildHeight();
        //?}
    }

    @Override
    public void broadcast(Component message) {
        server.getPlayerList().broadcastSystemMessage(TextConverter.toMinecraft(message), false);
    }

    @Override
    public boolean isServerThread() {
        return server.isSameThread();
    }

    @Override
    public void execute(Runnable task) {
        server.execute(task);
    }

    @Override
    public Optional<Component> itemDisplayName(SyrupCompound itemTag) {
        Objects.requireNonNull(itemTag, "itemTag");
        return ItemStack.CODEC.parse(ApiPlayer.serializationOps(server), TagConverter.toMinecraft(itemTag))
                .result()
                .filter(stack -> !stack.isEmpty())
                .map(stack -> TextConverter.toAdventure(stack.getHoverName()));
    }

    @Override
    public void resendCommands() {
        var commands = server.getCommands();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            commands.sendCommands(player);
        }
    }

    @Override
    public Map<UUID, Integer> readCustomStats(String customStatId) {
        String[] parts = Dimensions.parseKeyParts(customStatId, "customStatId");
        String normalizedId = parts[0] + ":" + parts[1];

        Map<UUID, Integer> values = new LinkedHashMap<>();
        Stat<?> stat = findCustomStat(normalizedId);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            values.put(player.getUUID(), stat == null ? 0 : player.getStats().getValue(stat));
        }

        Path statsDir = server.getWorldPath(LevelResource.PLAYER_STATS_DIR);
        if (!Files.isDirectory(statsDir)) {
            return Collections.unmodifiableMap(values);
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(statsDir, "*.json")) {
            for (Path file : stream) {
                if (!Files.isRegularFile(file)) {
                    continue;
                }
                String fileName = file.getFileName().toString();
                if (!fileName.endsWith(".json")) {
                    continue;
                }
                String stem = fileName.substring(0, fileName.length() - 5);
                UUID uuid;
                try {
                    uuid = UUID.fromString(stem);
                } catch (IllegalArgumentException ignored) {
                    continue;
                }
                if (values.containsKey(uuid)) {
                    continue;
                }
                OptionalInt value = readCustomStatFromFile(file, normalizedId);
                if (value.isPresent()) {
                    values.put(uuid, value.getAsInt());
                }
            }
        } catch (IOException ignored) {
            // Return values collected so far if the directory cannot be scanned.
        }

        return Collections.unmodifiableMap(values);
    }

    private static Stat<?> findCustomStat(String normalizedId) {
        for (Object entry : BuiltInRegistries.CUSTOM_STAT) {
            if (normalizedId.equals(entry.toString())) {
                return getCustomStat(Stats.CUSTOM, entry);
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> Stat<T> getCustomStat(StatType<T> type, Object key) {
        return type.get((T) key);
    }

    private static OptionalInt readCustomStatFromFile(Path file, String normalizedId) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setLenient(false);
            JsonElement parsed = new Gson().getAdapter(JsonElement.class).read(jsonReader);
            if (jsonReader.peek() != JsonToken.END_DOCUMENT || !parsed.isJsonObject()) {
                return OptionalInt.empty();
            }
            JsonObject root = parsed.getAsJsonObject();
            JsonElement statsElement = root.get("stats");
            if (statsElement == null) {
                return OptionalInt.of(0);
            }
            if (!statsElement.isJsonObject()) {
                return OptionalInt.empty();
            }
            JsonElement customElement = statsElement.getAsJsonObject().get("minecraft:custom");
            if (customElement == null) {
                return OptionalInt.of(0);
            }
            if (!customElement.isJsonObject()) {
                return OptionalInt.empty();
            }
            JsonElement valueElement = customElement.getAsJsonObject().get(normalizedId);
            if (valueElement == null) {
                return OptionalInt.of(0);
            }
            if (!valueElement.isJsonPrimitive() || !valueElement.getAsJsonPrimitive().isNumber()) {
                return OptionalInt.empty();
            }
            return OptionalInt.of(new BigDecimal(valueElement.getAsString()).intValueExact());
        } catch (IOException | JsonParseException | NumberFormatException | ArithmeticException ignored) {
            return OptionalInt.empty();
        }
    }
}
