package com.whyvo.chatscreen.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;
import com.whyvo.chatscreen.ChatScreenMain;
import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Message;
import com.whyvo.chatscreen.chat.Person;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.network.message.FilterMask;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.Instant;
import java.util.Optional;

@Mixin(MessageHandler.class)
public class MessageHandlerMixin {

    @Inject(method = "processChatMessageInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"))
    private void injectProcessChatMessageInternal(MessageType.Parameters params, SignedMessage message, Text decorated, GameProfile sender, boolean onlyShowSecureChat, Instant receptionTimestamp, CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 0) FilterMask filterMask) {
        ChatManager manager = ChatScreenMain.getCurrentManager();
        if(manager != null) {
            Text content = filterMask.isPassThrough() ? message.getContent() : filterMask.getFilteredText(message.getSignedContent());
            if(content == null) {
                return;
            }

            long time = receptionTimestamp.toEpochMilli();
            RegistryEntry<MessageType> type = params.type();
            Person person = Person.of(sender.id());
            Message chatMessage = new Message(time, person, message.getContent());
            if(type.matchesKey(MessageType.CHAT)) {
                manager.newServerMessage(chatMessage);
            }
            else if(type.matchesKey(MessageType.MSG_COMMAND_INCOMING)) {
                manager.newPersonMessage(person, chatMessage);
            }
            else if (type.matchesKey(MessageType.MSG_COMMAND_OUTGOING)) {
                Optional<Text> targetName = params.targetName();
                if(targetName.isPresent()) {
                    String name = targetName.get().getString();
                    Person target = Person.tryFind(name);
                    if (target != null) {
                        manager.newPersonMessage(target, chatMessage);
                    }
                }
            }
            else if(type.matchesKey(MessageType.TEAM_MSG_COMMAND_INCOMING) || type.matchesKey(MessageType.TEAM_MSG_COMMAND_OUTGOING)) {
                manager.newTeamMessage(chatMessage);
            }
        }
    }
}
