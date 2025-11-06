package com.whyvo.chatscreen.chat;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class GroupChat extends Chat {
    private static final Text NAME_SERVER = Text.translatable("chat.server");
    private static final Text NAME_TEAM = Text.translatable("chat.team");

    private static final Identifier GROUP_AVATAR = Identifier.of("chatscreen", "textures/gui/group_avatar.png");

    public static GroupChat server() {
        return new GroupChat(NAME_SERVER);
    }

    public static GroupChat team() {
        return new GroupChat(NAME_TEAM);
    }

    private GroupChat(Text name) {
        super(name);
    }

    @Override
    public boolean isGroup() {
        return true;
    }

    @Override
    public void renderAvatar(DrawContext context, int x, int y) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, GROUP_AVATAR, x, y, 0, 0, 16, 16, 16, 16);
    }
}
