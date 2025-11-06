package com.whyvo.chatscreen;

import com.mojang.blaze3d.platform.InputConstants;
import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Person;
import com.whyvo.chatscreen.screen.ChatScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.Team;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = ChatScreenMain.MOD_ID, dist = Dist.CLIENT)
public class ChatScreenMain {
    public static final String MOD_ID = "chatscreen";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Lazy<KeyMapping> OPEN_CHAT_SCREEN =  Lazy.of(() -> new KeyMapping(
            "key.chatscreen.open_chat_screen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            KeyMapping.CATEGORY_MULTIPLAYER)
    );

    private static final Component CHAT_SCREEN_NOT_AVAILABLE = Component.translatable("multiplayer.chatscreen.not_available");

    private static ChatManager currentManager;

    private static Team lastTeam;
    private static boolean lastConnected;

    public static ResourceLocation modIdentifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public ChatScreenMain(IEventBus modEventBus) {
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::onRegisterKeyMappings);

        NeoForge.EVENT_BUS.addListener(this::onTick);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CHAT_SCREEN.get());
    }

    private void onTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();

        boolean connected = canUseChatScreen(client);
        if(connected != lastConnected) {
            if(connected) {
                loadChatManager();
            }
            else {
                unloadChatManager();
            }
            lastConnected = connected;
        }

        LocalPlayer player = client.player;

        if(OPEN_CHAT_SCREEN.get().consumeClick() && client.screen == null) {
            if (!connected) {
                player.displayClientMessage(CHAT_SCREEN_NOT_AVAILABLE, true);
            }
            else {
                client.setScreen(new ChatScreen());
            }
        }

        if(connected && player != null) {
            Team team = player.getTeam();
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
    }

    private static boolean canUseChatScreen(Minecraft client) {
        return client.player != null && (!client.hasSingleplayerServer() || client.getSingleplayerServer() != null && client.getSingleplayerServer().isPublished());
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

    public void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.info("Chat Screen Initialized!");
    }
}
