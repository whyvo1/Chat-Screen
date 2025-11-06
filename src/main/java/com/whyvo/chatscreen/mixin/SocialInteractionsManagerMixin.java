package com.whyvo.chatscreen.mixin;

import com.whyvo.chatscreen.chat.Person;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.SocialInteractionsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(SocialInteractionsManager.class)
public class SocialInteractionsManagerMixin {

    @Inject(method = "setPlayerOnline", at = @At("RETURN"))
    public void injectSetPlayerOnline(PlayerListEntry player, CallbackInfo ci) {
        Person person = Person.getKnownOrNull(player.getProfile().getId());
        if(person != null) {
            person.offline = false;
        }
    }

    @Inject(method = "setPlayerOffline", at = @At("RETURN"))
    public void injectSetPlayerOffline(UUID uuid, CallbackInfo ci) {
        Person person = Person.getKnownOrNull(uuid);
        if(person != null) {
            person.offline = true;
        }
    }
}
