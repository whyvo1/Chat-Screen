package com.whyvo.chatscreen.chat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class Person {
    private static final Map<UUID, Person> cached = new HashMap<>();

    public final UUID uuid;

    private Text cachedName;

    private final boolean me;

    private final Supplier<SkinTextures> skinSupplier;

    public boolean offline = false;

    public static Person of(UUID uuid) {
        Person person = cached.get(uuid);
        if(person == null) {
            person = new Person(uuid);
            cached.put(uuid, person);
        }
        return person;
    }

    public static Person tryFind(String name) {
        PlayerListEntry player = MinecraftClient.getInstance().player.networkHandler.getPlayerListEntry(name);
        if(player != null) {
            return of(player.getProfile().getId());
        }
        return null;
    }

    public static Person getKnownOrNull(UUID uuid) {
        return cached.get(uuid);
    }

    public static void clearCached() {
        cached.clear();
    }

    private Person(UUID uuid) {
        ClientPlayerEntity myself = MinecraftClient.getInstance().player;
        PlayerListEntry playerListEntry = myself.networkHandler.getPlayerListEntry(uuid);
        if(playerListEntry == null) {
            throw new RuntimeException("No such player!");
        }
        this.uuid = uuid;
        this.me = myself.getUuid().equals(uuid);
        this.cachedName = this.me ? myself.getDisplayName() : Text.literal(playerListEntry.getProfile().getName());
        this.skinSupplier = playerListEntry::getSkinTextures;
    }

    public Text getCachedName() {
        return this.cachedName;
    }

    public void updateName(Text name) {
        this.cachedName = name;
    }

    public boolean isMe() {
        return this.me;
    }

    public SkinTextures getSkinTexture() {
        return this.skinSupplier.get();
    }

    public void drawAvatar(DrawContext context, int x, int y) {
        PlayerSkinDrawer.draw(context, this.getSkinTexture(), x, y, 16);
    }

    @Override
    public int hashCode() {
        return this.uuid.hashCode();
    }
}
