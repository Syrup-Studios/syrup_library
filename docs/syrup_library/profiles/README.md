---
title: Player profiles
description: Resolve and cache player profiles.
---

# Player profiles

Use `SyrupProfiles.resolveProfileAsync` for profile lookups. The callback receives a texture-bearing `GameProfile` or `null` when the name is invalid, the resolver is unavailable, or lookup fails.

```java
import net.syrupstudios.syruplibrary.profile.SyrupProfiles;

SyrupProfiles.resolveProfileAsync(playerName, profile -> {
    if (profile == null) return;
    // Use the profile. Schedule game-state changes on the required game thread.
});
```

Cached results and early failures can call the callback on the caller thread.
A lookup can call it on the completion thread. Schedule game state changes on the game thread.

## Cache

The success cache uses lowercase player names. Concurrent requests for the same name share a lookup.
Failed lookups use a ten-minute cooldown.

Each cache holds up to 1,024 entries. The success cache removes the least recently used entry when full.
The failure cache removes expired entries and removes the oldest entry when full.

`getCachedProfile` returns the cached profile or `null`.
`getOrResolveServerProfile` returns a cached profile when available.
On Minecraft 1.20 to 1.20.1 it can resolve a profile before it returns.
On Minecraft 1.20.2 and later it can start a lookup and return `null` while the lookup runs.

## Server lifecycle

Minecraft 1.20.2 to 1.20.4 and 1.21.11 and later use a resolver from the active server.
When it starts a lookup on these releases, `getOrResolveServerProfile` sets the resolver from its server argument.

Before you call `resolveProfileAsync` directly on these releases, call `setProfileResolver(server)`.
If the resolver is missing, the callback receives `null`. Call `setProfileResolver(null)` at shutdown.

Call `clearCache()` at shutdown on all releases. It clears cached profiles, pending lookup records, and failure cooldowns.
Pending lookups can still call their callbacks. They cannot update the cleared caches.
