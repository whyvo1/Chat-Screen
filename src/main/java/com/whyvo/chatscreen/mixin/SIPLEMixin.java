package com.whyvo.chatscreen.mixin;

import com.whyvo.chatscreen.ChatScreenMain;
import com.whyvo.chatscreen.screen.social.MySocialInteractionsScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.social.PlayerEntry;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;

@Mixin(PlayerEntry.class)
public class SIPLEMixin {
    @Unique
    private static final WidgetSprites START_CHAT_BUTTON_TEXTURES = new WidgetSprites(
            ChatScreenMain.modIdentifier("social_interactions/start_chat_button"),
            ChatScreenMain.modIdentifier("social_interactions/start_chat_button_highlighted")
    );
    @Unique
    private static final Duration TOOLTIP_DELAY = Duration.ofMillis(500L);
    @Unique
    private static final Component START_CHAT = Component.translatable("gui.socialInteractions.start_chat");

    @Shadow @Final private List<AbstractWidget> children;

    @Unique
    private Button startChatButton = null;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void injectInit(Minecraft client, SocialInteractionsScreen parent, UUID uuid, String name, Supplier<PlayerSkin> skinTexture, boolean reportable, CallbackInfo ci) {
        if(!(parent instanceof MySocialInteractionsScreen myParent)) {
            return;
        }
        if (!this.children.isEmpty()) {
            this.startChatButton = new ImageButton(0, 0, 20, 20, START_CHAT_BUTTON_TEXTURES,
                    button -> myParent.startChatAndClose(uuid), START_CHAT);
            this.startChatButton.setTooltip(Tooltip.create(START_CHAT));
            this.startChatButton.setTooltipDelay(TOOLTIP_DELAY);
            this.children.add(this.startChatButton);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void injectRender(GuiGraphics context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta, CallbackInfo ci) {
        if(this.startChatButton != null) {
            this.startChatButton.setX(x + (entryWidth - this.startChatButton.getWidth() - 4) - 48);
            this.startChatButton.setY(y + (entryHeight - this.startChatButton.getHeight()) / 2);
            this.startChatButton.render(context, mouseX, mouseY, tickDelta);
        }
    }
}
