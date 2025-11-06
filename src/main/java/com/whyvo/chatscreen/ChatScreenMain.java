package com.whyvo.chatscreen;

import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Person;
import com.whyvo.chatscreen.screen.ChatScreen;
import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatScreenMain implements ClientModInitializer {
	public static final String MOD_ID = "chatscreen";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final KeyBinding OPEN_CHAT_SCREEN = new KeyBinding(
			"key.chatscreen.open_chat_screen",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_C,
			KeyBinding.MULTIPLAYER_CATEGORY);

	private static final Text CHAT_SCREEN_NOT_AVAILABLE = Text.translatable("multiplayer.chatscreen.not_available");

	private static ChatManager currentManager;

	private static AbstractTeam lastTeam;
	private static boolean lastConnected;

	public static Identifier modIdentifier(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitializeClient() {
		KeyBindingHelper.registerKeyBinding(OPEN_CHAT_SCREEN);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			boolean connected = canUseChatScreen(client);
			if(connected != lastConnected) {
				if(connected) {
					loadChatManager();
					ChatManager.loadAllMessageTypes(client.player);
				}
				else {
					unloadChatManager();
				}
				lastConnected = connected;
			}

			ClientPlayerEntity player = client.player;

			if(OPEN_CHAT_SCREEN.wasPressed() && client.currentScreen == null) {
				if (!connected) {
					player.sendMessage(CHAT_SCREEN_NOT_AVAILABLE, true);
				}
				else {
					client.setScreen(new ChatScreen());
				}
			}

			if(connected && player != null) {
				AbstractTeam team = player.getScoreboardTeam();
				if(team != lastTeam) {
					if(team == null) {
						currentManager.removeTeamChat();
					}
					else {
						currentManager.addTeamChat();
					}
					lastTeam = team;
				}
			}
		});

		LOGGER.info("Chat Screen Initialized!");
	}

	private static boolean canUseChatScreen(MinecraftClient client) {
		return client.player != null && (!client.isIntegratedServerRunning() || client.getServer() != null && client.getServer().isRemote());
	}

	public static void loadChatManager() {
		currentManager = new ChatManager();
	}

	public static void unloadChatManager() {
		currentManager = null;
		Person.clearCached();
	}

	public static ChatManager getCurrentManager() {
		return currentManager;
	}
}