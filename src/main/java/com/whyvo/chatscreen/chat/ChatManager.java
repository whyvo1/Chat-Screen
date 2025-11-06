package com.whyvo.chatscreen.chat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.message.MessageType;
import net.minecraft.registry.*;

import java.time.Instant;
import java.util.*;
import java.util.function.ToLongFunction;

public class ChatManager {

    public static MessageType CHAT_TYPE;
    public static MessageType INCOMING_TYPE;
    public static MessageType OUTGOING_TYPE;
    public static MessageType TEAM_INCOMING_TYPE;
    public static MessageType TEAM_OUTGOING_TYPE;

    public static void loadAllMessageTypes(ClientPlayerEntity player) {
        Registry<MessageType> registry = player.networkHandler.getRegistryManager().get(RegistryKeys.MESSAGE_TYPE);
        CHAT_TYPE = registry.getOrThrow(MessageType.CHAT);
        INCOMING_TYPE = registry.getOrThrow(MessageType.MSG_COMMAND_INCOMING);
        OUTGOING_TYPE = registry.getOrThrow(MessageType.MSG_COMMAND_OUTGOING);
        TEAM_INCOMING_TYPE = registry.getOrThrow(MessageType.TEAM_MSG_COMMAND_INCOMING);
        TEAM_OUTGOING_TYPE = registry.getOrThrow(MessageType.TEAM_MSG_COMMAND_OUTGOING);
    }

    private static final ToLongFunction<? super PersonChat> LONG_EXTRACT = personChat -> personChat.lastMessageTime;

    public final GroupChat serverChat;

    public GroupChat teamChat = null;

    public final List<PersonChat> personChats;
    private final Map<Person, PersonChat> personChatMap;

    private Chat selectedChat = null;

    public ChatManager() {
        this.serverChat = GroupChat.server();
        this.personChats = new ArrayList<>();
        this.personChatMap = new HashMap<>();
    }

    public GroupChat addTeamChat() {
        this.teamChat = GroupChat.team();
        this.selectChat(this.teamChat);
        return this.teamChat;
    }

    public void removeTeamChat() {
        if(this.selectedChat == this.teamChat) {
            this.selectedChat = null;
        }
        this.teamChat = null;
    }

    public PersonChat addPersonChat(Person person, boolean select) {
        PersonChat chat = this.personChatMap.get(person);
        if(chat == null) {
            chat = new PersonChat(person);
            chat.lastMessageTime = Instant.now().getEpochSecond();
            this.personChatMap.put(person, chat);
            this.personChats.add(chat);
            this.sortPersonChats();
        }
        if(select) {
            this.selectChat(chat);
        }
        return chat;
    }

    public void removePersonChat(PersonChat chat) {
        if(chat == this.selectedChat) {
            this.selectChat(null);
        }
        this.personChats.remove(chat);
        this.personChatMap.remove(chat.person);
    }

    public void selectChat(Chat chat) {
        this.selectedChat = chat;
        if(this.selectedChat != null) {
            this.selectedChat.unreadMessages = 0;
        }
    }

    public Chat getSelectedChat() {
        return this.selectedChat;
    }

    public void newServerMessage(Message message) {
        this.serverChat.newMessage(message);
        if(this.selectedChat != this.serverChat) {
            this.serverChat.unreadMessages++;
        }
    }

    public void newTeamMessage(Message message) {
        if(this.teamChat == null) {
            return;
        }
        this.teamChat.newMessage(message);
        if(this.selectedChat != this.teamChat) {
            this.teamChat.unreadMessages++;
        }
    }

    public void newPersonMessage(Person person, Message message) {
        PersonChat chat = this.personChatMap.get(person);
        if(chat == null) {
            chat = this.addPersonChat(person, false);
        }
        chat.newMessage(message);
        if(this.selectedChat != chat) {
            chat.unreadMessages++;
        }
        this.sortPersonChats();
    }

    private void sortPersonChats() {
        this.personChats.sort((c1, c2) -> Long.compare(LONG_EXTRACT.applyAsLong(c2), LONG_EXTRACT.applyAsLong(c1)));
    }

    public boolean submitMessage(String content) {
        MinecraftClient client = MinecraftClient.getInstance();
        Chat chat = this.selectedChat;
        if(chat == null) {
            return false;
        }

        if (!content.isEmpty()) {
            client.inGameHud.getChatHud().addToMessageHistory(content);

            if(chat == this.serverChat) {
                client.player.networkHandler.sendChatMessage(content);
            }
            else if(chat == this.teamChat) {
                client.player.networkHandler.sendChatCommand("teammsg " + content);
            }
            else if(chat instanceof PersonChat personChat) {
                client.player.networkHandler.sendChatCommand("msg " + personChat.person.getCachedName().getString() + " " + content);
            }
            else {
                return false;
            }
            return true;
        }
        return false;
    }

    public List<Chat> getAllChats() {
        List<Chat> chats = new ArrayList<>();
        chats.add(this.serverChat);
        if(this.teamChat != null) {
            chats.add(this.teamChat);
        }
        chats.addAll(this.personChats);
        return chats;
    }

}
