package com.whyvo.chatscreen.chat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GroupChat extends Chat {
    private static final Component NAME_SERVER = Component.translatable("chat.server");
    private static final Component NAME_TEAM = Component.translatable("chat.team");

    private static final ResourceLocation GROUP_AVATAR = ResourceLocation.fromNamespaceAndPath("chatscreen", "textures/gui/group_avatar.png");

    public static GroupChat server() {
        return new GroupChat(NAME_SERVER);
    }

    public static GroupChat team() {
        return new GroupChat(NAME_TEAM);
    }

    private GroupChat(Component name) {
        super(name);
    }

    @Override
    public boolean isGroup() {
        return true;
    }

    @Override
    public void renderAvatar(GuiGraphics context, int x, int y) {
        context.blit(GROUP_AVATAR, x, y, 0, 0, 16, 16, 16, 16);
    }
}
