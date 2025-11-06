package com.whyvo.chatscreen.screen.rc;

import net.minecraft.network.chat.Component;

public class RCButton {
    private final Component name;
    private final Runnable action;
    public final boolean active;

    public RCButton(Component name, Runnable action) {
        this.name = name;
        this.action = action;
        this.active = true;
    }

    public RCButton(Component name) {
        this.name = name;
        this.action = null;
        this.active = false;
    }

    public boolean onClick() {
        if (this.action != null) {
            this.action.run();
            return true;
        }
        return false;
    }

    public Component getNameText() {
        return this.name;
    }

}
