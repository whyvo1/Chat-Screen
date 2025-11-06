package com.whyvo.chatscreen.mixin;

import com.whyvo.chatscreen.ChatScreenMain;
import com.whyvo.chatscreen.screen.social.MySocialInteractionsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.multiplayer.SocialInteractionsPlayerListEntry;
import net.minecraft.client.gui.screen.multiplayer.SocialInteractionsScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;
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

@Mixin(SocialInteractionsPlayerListEntry.class)
public class SIPLEMixin {
    @Unique
    private static final ButtonTextures START_CHAT_BUTTON_TEXTURES = new ButtonTextures(
            ChatScreenMain.modIdentifier("social_interactions/start_chat_button"),
            ChatScreenMain.modIdentifier("social_interactions/start_chat_button_highlighted")
    );
    @Unique
    private static final Duration TOOLTIP_DELAY = Duration.ofMillis(500L);
    @Unique
    private static final Text START_CHAT = Text.translatable("gui.socialInteractions.start_chat");

    @Shadow @Final private List<ClickableWidget> buttons;

    @Unique
    private ButtonWidget startChatButton = null;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void injectInit(MinecraftClient client, SocialInteractionsScreen parent, UUID uuid, String name, Supplier<SkinTextures> skinTexture, boolean reportable, CallbackInfo ci) {
        if(!(parent instanceof MySocialInteractionsScreen myParent)) {
            return;
        }
        if (!this.buttons.isEmpty()) {
            this.startChatButton = new TexturedButtonWidget(0, 0, 20, 20, START_CHAT_BUTTON_TEXTURES,
                    button -> myParent.startChatAndClose(uuid), START_CHAT);
            this.startChatButton.setTooltip(Tooltip.of(START_CHAT));
            this.startChatButton.setTooltipDelay(TOOLTIP_DELAY);
            this.buttons.add(this.startChatButton);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void injectRender(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta, CallbackInfo ci) {
        if(this.startChatButton != null) {
            this.startChatButton.setX(x + (entryWidth - this.startChatButton.getWidth() - 4) - 48);
            this.startChatButton.setY(y + (entryHeight - this.startChatButton.getHeight()) / 2);
            this.startChatButton.render(context, mouseX, mouseY, tickDelta);
        }
    }
}
