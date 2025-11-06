package com.whyvo.chatscreen.screen.rc;

import net.minecraft.text.Text;

public class RCButton {
    private final Text name;
    private final Runnable action;
    public final boolean active;

    public RCButton(Text name, Runnable action) {
        this.name = name;
        this.action = action;
        this.active = true;
    }

    public RCButton(Text name) {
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

    public Text getNameText() {
        return this.name;
    }

}
