package com.whyvo.chatscreen.mixin;

import com.whyvo.chatscreen.chat.Person;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.multiplayer.PlayerInfo;

@Mixin(PlayerSocialManager.class)
public class SocialInteractionsManagerMixin {

    @Inject(method = "addPlayer", at = @At("RETURN"))
    public void injectSetPlayerOnline(PlayerInfo player, CallbackInfo ci) {
        Person person = Person.getKnownOrNull(player.getProfile().getId());
        if(person != null) {
            person.offline = false;
        }
    }

    @Inject(method = "removePlayer", at = @At("RETURN"))
    public void injectSetPlayerOffline(UUID uuid, CallbackInfo ci) {
        Person person = Person.getKnownOrNull(uuid);
        if(person != null) {
            person.offline = true;
        }
    }
}
