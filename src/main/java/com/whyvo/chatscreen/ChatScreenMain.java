package com.whyvo.chatscreen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Person;
import com.whyvo.chatscreen.screen.ChatScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

@Mod(ChatScreenMain.MOD_ID)
public class ChatScreenMain {

    public static final String MOD_ID = "chatscreen";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final Lazy<KeyMapping> OPEN_CHAT_SCREEN = Lazy.of(() -> new KeyMapping(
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
        return ResourceLocation.tryBuild(MOD_ID, path);
    }

    public ChatScreenMain(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::onRegisterKeyMappings);

        MinecraftForge.EVENT_BUS.addListener(this::onTick);
    }

    public ChatScreenMain(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegisterKeyMappings);

        MinecraftForge.EVENT_BUS.addListener(this::onTick);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CHAT_SCREEN.get());
    }

    private void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft client = Minecraft.getInstance();

            boolean connected = canUseChatScreen(client);
            if(connected != lastConnected) {
                if(connected) {
                    loadChatManager(client);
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
    }

    private static boolean canUseChatScreen(Minecraft client) {
        return client.player != null && (!client.hasSingleplayerServer() || client.getSingleplayerServer() != null && client.getSingleplayerServer().isPublished());
    }

    public static void loadChatManager(Minecraft client) {
        currentManager = new ChatManager();
        if(client.player != null) {
            ChatManager.loadAllMessageType(client.player);
        }
    }

    public static void unloadChatManager() {
        currentManager = null;
        Person.clearCached();
    }

    public static ChatManager getCurrentManager() {
        return currentManager;
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("Chat Screen Initialized!");
        }
    }
}
