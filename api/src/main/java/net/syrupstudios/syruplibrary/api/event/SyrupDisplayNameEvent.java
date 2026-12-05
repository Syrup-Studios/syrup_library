package net.syrupstudios.syruplibrary.api.event;

import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Fired when a player's display name or tab list name is resolved. */
public final class SyrupDisplayNameEvent {
    private final SyrupPlayer player;
    private final boolean tabList;
    private Component nickname;
    private final List<Component> prefixes = new ArrayList<>();
    private final List<Component> suffixes = new ArrayList<>();

    public SyrupDisplayNameEvent(SyrupPlayer player, boolean tabList) {
        this.player = Objects.requireNonNull(player, "player");
        this.tabList = tabList;
    }

    public SyrupPlayer player() {
        return player;
    }

    public boolean isTabList() {
        return tabList;
    }

    public void setNickname(Component nickname) {
        this.nickname = Objects.requireNonNull(nickname, "nickname");
    }

    public void prependPrefix(Component prefix) {
        prefixes.add(0, Objects.requireNonNull(prefix, "prefix"));
    }

    public void appendSuffix(Component suffix) {
        suffixes.add(Objects.requireNonNull(suffix, "suffix"));
    }

    public Optional<Component> nickname() {
        return Optional.ofNullable(nickname);
    }

    public List<Component> prefixes() {
        return List.copyOf(prefixes);
    }

    public List<Component> suffixes() {
        return List.copyOf(suffixes);
    }

    public boolean isModified() {
        return nickname != null || !prefixes.isEmpty() || !suffixes.isEmpty();
    }
}
