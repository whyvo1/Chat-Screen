package com.whyvo.chatscreen.screen.social;

import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Person;
import com.whyvo.chatscreen.screen.ChatScreen;
import java.util.UUID;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;

public class MySocialInteractionsScreen extends SocialInteractionsScreen {
    private final ChatScreen parent;

    public MySocialInteractionsScreen(ChatScreen parent) {
        this.parent = parent;
    }

    public void startChatAndClose(UUID uuid) {
        ChatManager chatManager = parent.chatManager;
        chatManager.addPersonChat(Person.of(uuid), true);

        this.onClose();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
