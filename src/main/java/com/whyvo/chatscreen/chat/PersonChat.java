package com.whyvo.chatscreen.chat;

import net.minecraft.client.gui.GuiGraphics;

public class PersonChat extends Chat {
    public final Person person;

    public PersonChat(Person person) {
        super(person.getCachedName());
        this.person = person;
    }

    @Override
    public boolean isGroup() {
        return false;
    }

    @Override
    public void renderAvatar(GuiGraphics context, int x, int y) {
        this.person.drawAvatar(context, x, y);
    }

    @Override
    protected int getNameColor() {
        return this.person.offline ? 0xFFBBBBBB : 0xFFFFFFFF;
    }
}
