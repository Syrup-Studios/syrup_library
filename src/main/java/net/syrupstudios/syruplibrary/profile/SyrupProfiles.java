package net.syrupstudios.syruplibrary.profile;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
//? if >=1.21.11
//import net.minecraft.server.players.ProfileResolver;
//? if >=1.20.2 && <1.21
//import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Resolves and caches player profiles with version-compatible Minecraft APIs. */
public final class SyrupProfiles {
    private static final Object CACHE_LOCK = new Object();
    private static final int SUCCESS_LIMIT = 1024;
    private static final int FAILURE_LIMIT = 1024;
    private static final Map<String, GameProfile> PROFILE_CACHE = new LinkedHashMap<>(16, 0.75f, true);
    private static final Map<String, CompletableFuture<GameProfile>> IN_FLIGHT = new HashMap<>();
    private static final Map<String, Long> FAILED_UNTIL = new LinkedHashMap<>();
    private static long cacheGeneration;
    //? if >=1.21.11
    //private static volatile ProfileResolver PROFILE_RESOLVER;
    //? if >=1.20.2 && <1.21
    //private static volatile MinecraftServer PROFILE_RESOLVER;
    private static final Pattern VALID_PLAYER_NAME = Pattern.compile("^[A-Za-z0-9_]{1,16}$");
    private static final long FAILURE_COOLDOWN_NANOS = TimeUnit.MINUTES.toNanos(10);

    private SyrupProfiles() {}

    //? if >=1.21.11 {
    /*/^* Sets the resolver for Minecraft 1.21.11 and later. Pass null at shutdown. ^/
    public static void setProfileResolver(MinecraftServer server) {
        PROFILE_RESOLVER = server == null ? null : server.services().profileResolver();
    }
    *///?} else if >=1.20.2 && <1.21 {
    /*/^* Sets the server for profile lookups on Minecraft 1.20.2 to 1.20.4. Pass null at shutdown. ^/
    public static void setProfileResolver(MinecraftServer server) {
        PROFILE_RESOLVER = server;
    }
    *///?}

    /** Resolves a player profile asynchronously. The callback receives null on failure. It can run on the caller thread or the completion thread. */
    public static void resolveProfileAsync(String ownerName, Consumer<GameProfile> callback) {
        String normalizedName = normalizePlayerName(ownerName);
        if (normalizedName == null) {
            callback.accept(null);
            return;
        }
        //? if >=1.21.11 || (>=1.20.2 && <1.21) {
        /*if (PROFILE_RESOLVER == null) {
            callback.accept(null);
            return;
        }
        *///?}

        String cacheKey = normalizedName.toLowerCase(Locale.ROOT);
        GameProfile cached;
        CompletableFuture<GameProfile> pending = new CompletableFuture<>();
        CompletableFuture<GameProfile> request;
        synchronized (CACHE_LOCK) {
            cached = PROFILE_CACHE.get(cacheKey);
            request = cached != null || isFailureCoolingDown(cacheKey) ? null
                    : IN_FLIGHT.computeIfAbsent(cacheKey, key -> pending);
        }
        if (request == null) {
            callback.accept(cached);
            return;
        }
        request.whenComplete((profile, error) -> callback.accept(error == null ? profile : null));
        if (request != pending) return;
        try {
            //? if >=1.21.11 {
            /*ProfileResolver resolver = PROFILE_RESOLVER;
            CompletableFuture<GameProfile> lookup = resolver == null
                    ? CompletableFuture.completedFuture(null)
                    : CompletableFuture.supplyAsync(() -> resolver.fetchByName(normalizedName).orElse(null));
            lookup.whenComplete((profile, error) -> completeLookup(cacheKey, pending, profile, error));
            *///?} else if >=1.20.2 && <1.21 {
            /*MinecraftServer server = PROFILE_RESOLVER;
            CompletableFuture<GameProfile> lookup = server == null
                    ? CompletableFuture.completedFuture(null)
                    : CompletableFuture.supplyAsync(() -> server.getProfileCache().get(normalizedName)
                            .map(cachedProfile -> server.getSessionService().fetchProfile(cachedProfile.getId(), true))
                            .map(ProfileResult::profile)
                            .orElse(null));
            lookup.whenComplete((profile, error) -> completeLookup(cacheKey, pending, profile, error));
            *///?} else if >=1.21 {
            SkullBlockEntity.fetchGameProfile(normalizedName).whenComplete((optionalProfile, error) ->
                    completeLookup(cacheKey, pending,
                            error == null ? optionalProfile.orElse(null) : null, error));
            //?} else {
            /*SkullBlockEntity.updateGameprofile(new GameProfile(null, normalizedName), profile ->
                    completeLookup(cacheKey, pending, profile, null));
            *///?}
        } catch (RuntimeException error) {
            completeLookup(cacheKey, pending, null, error);
        }
    }

    /** Returns a cached profile, or null when no profile is cached. */
    public static GameProfile getCachedProfile(String ownerName) {
        synchronized (CACHE_LOCK) {
            return ownerName != null ? PROFILE_CACHE.get(ownerName.toLowerCase(Locale.ROOT)) : null;
        }
    }

    /** Returns a cached server profile when available. On Minecraft 1.20.2 and later, it can start a lookup and return null. */
    public static GameProfile getOrResolveServerProfile(String ownerName, MinecraftServer server) {
        String normalizedName = normalizePlayerName(ownerName);
        if (normalizedName == null) return null;

        String cacheKey = normalizedName.toLowerCase(Locale.ROOT);
        GameProfile profile;
        //? if <1.20.2
        //long generation;
        synchronized (CACHE_LOCK) {
            profile = PROFILE_CACHE.get(cacheKey);
            if (profile != null || server == null || isFailureCoolingDown(cacheKey)) return profile;
            //? if <1.20.2
            //generation = cacheGeneration;
        }

        //? if >=1.21.11 {
        /*PROFILE_RESOLVER = server.services().profileResolver();
        resolveProfileAsync(normalizedName, ignored -> {});
        return null;
        *///?} else if >=1.20.2 && <1.21 {
        /*PROFILE_RESOLVER = server;
        resolveProfileAsync(normalizedName, ignored -> {});
        return null;
        *///?} else if >=1.21 {
        resolveProfileAsync(normalizedName, ignored -> {});
        return null;
        //?} else {
        /*try {
            profile = server.getProfileCache().get(normalizedName)
                    .map(cachedProfile -> server.getSessionService().fillProfileProperties(cachedProfile, true))
                    .filter(SyrupProfiles::hasTextures)
                    .orElse(null);
        } catch (RuntimeException error) {
            profile = null;
        }
        synchronized (CACHE_LOCK) {
            if (cacheGeneration == generation) {
                if (profile != null) cacheProfile(cacheKey, profile);
                else if (!PROFILE_CACHE.containsKey(cacheKey)) recordFailure(cacheKey);
            }
        }
        return profile;
        *///?}
    }

    /** Returns whether a profile lookup should be attempted for the name. */
    public static boolean shouldAttemptResolution(String ownerName) {
        String normalizedName = normalizePlayerName(ownerName);
        if (normalizedName == null) return false;
        String cacheKey = normalizedName.toLowerCase(Locale.ROOT);
        synchronized (CACHE_LOCK) {
            return !PROFILE_CACHE.containsKey(cacheKey)
                    && !IN_FLIGHT.containsKey(cacheKey)
                    && !isFailureCoolingDown(cacheKey);
        }
    }

    /** Starts profile resolution when the name is not already cached or cooling down. */
    public static void preload(String ownerName) {
        if (shouldAttemptResolution(ownerName)) resolveProfileAsync(ownerName, profile -> {});
    }

    /** Clears cached profiles and invalidates completion from older requests. */
    public static void clearCache() {
        synchronized (CACHE_LOCK) {
            cacheGeneration++;
            PROFILE_CACHE.clear();
            IN_FLIGHT.clear();
            FAILED_UNTIL.clear();
        }
    }

    private static void completeLookup(String cacheKey, CompletableFuture<GameProfile> request,
                                       GameProfile profile, Throwable error) {
        GameProfile resolved = error == null && hasTextures(profile) ? profile : null;
        synchronized (CACHE_LOCK) {
            if (IN_FLIGHT.remove(cacheKey, request)) {
                if (resolved != null) cacheProfile(cacheKey, resolved);
                else if (!PROFILE_CACHE.containsKey(cacheKey)) recordFailure(cacheKey);
            }
        }
        request.complete(resolved);
    }

    private static String normalizePlayerName(String ownerName) {
        if (ownerName == null) return null;
        String trimmed = ownerName.trim();
        return VALID_PLAYER_NAME.matcher(trimmed).matches() ? trimmed : null;
    }

    private static boolean hasTextures(GameProfile profile) {
        //? if >=1.21.11 {
        /*return profile != null && profile.properties().containsKey("textures")
                && !profile.properties().get("textures").isEmpty();
        *///?} else {
        return profile != null && profile.getProperties().containsKey("textures")
                && !profile.getProperties().get("textures").isEmpty();
        //?}
    }

    private static void cacheProfile(String requestedKey, GameProfile profile) {
        PROFILE_CACHE.put(requestedKey, profile);
        //? if >=1.21.11 {
        /*if (profile.name() != null) PROFILE_CACHE.put(profile.name().toLowerCase(Locale.ROOT), profile);
        *///?} else {
        if (profile.getName() != null) PROFILE_CACHE.put(profile.getName().toLowerCase(Locale.ROOT), profile);
        //?}
        trimCache(PROFILE_CACHE, SUCCESS_LIMIT);
        FAILED_UNTIL.remove(requestedKey);
    }

    private static void recordFailure(String cacheKey) {
        long now = System.nanoTime();
        pruneFailures(now);
        FAILED_UNTIL.remove(cacheKey);
        FAILED_UNTIL.put(cacheKey, now + FAILURE_COOLDOWN_NANOS);
        trimCache(FAILED_UNTIL, FAILURE_LIMIT);
    }

    private static void trimCache(Map<String, ?> cache, int limit) {
        var entries = cache.keySet().iterator();
        while (cache.size() > limit) {
            entries.next();
            entries.remove();
        }
    }

    private static boolean isFailureCoolingDown(String cacheKey) {
        pruneFailures(System.nanoTime());
        return FAILED_UNTIL.containsKey(cacheKey);
    }

    private static void pruneFailures(long now) {
        var deadlines = FAILED_UNTIL.values().iterator();
        while (deadlines.hasNext() && now - deadlines.next() >= 0) {
            deadlines.remove();
        }
    }
}
