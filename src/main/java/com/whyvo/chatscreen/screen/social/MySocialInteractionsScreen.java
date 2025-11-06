package com.whyvo.chatscreen.screen.social;

import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Person;
import com.whyvo.chatscreen.screen.ChatScreen;
import net.minecraft.client.gui.screen.multiplayer.SocialInteractionsScreen;

import java.util.UUID;

public class MySocialInteractionsScreen extends SocialInteractionsScreen {
    private final ChatScreen parent;

    public MySocialInteractionsScreen(ChatScreen parent) {
        this.parent = parent;
    }

    public void startChatAndClose(UUID uuid) {
        ChatManager chatManager = parent.chatManager;
        chatManager.addPersonChat(Person.of(uuid), true);

        this.close();
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
