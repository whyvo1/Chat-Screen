package com.whyvo.chatscreen.mixin;

import com.mojang.authlib.GameProfile;
import com.whyvo.chatscreen.ChatScreenMain;
import com.whyvo.chatscreen.chat.ChatManager;
import com.whyvo.chatscreen.chat.Message;
import com.whyvo.chatscreen.chat.Person;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.network.message.FilterMask;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.Instant;

@Mixin(MessageHandler.class)
public class MessageHandlerMixin {

    @Inject(method = "processChatMessageInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"))
    private void injectProcessChatMessageInternal(MessageType.Parameters params, SignedMessage message, Text decorated, GameProfile sender, boolean onlyShowSecureChat, Instant receptionTimestamp, CallbackInfoReturnable<Boolean> cir) {
        ChatManager manager = ChatScreenMain.getCurrentManager();
        if(manager != null) {
            FilterMask filterMask = message.filterMask();
            Text content = filterMask.isPassThrough() ? message.getContent() : filterMask.getFilteredText(message.getSignedContent());
            if(content == null) {
                return;
            }

            long time = receptionTimestamp.toEpochMilli();
            MessageType type = params.type();
            Person person = Person.of(sender.getId());
            Message chatMessage = new Message(time, person, content);

            if(type == ChatManager.CHAT_TYPE) {
                manager.newServerMessage(chatMessage);
            }
            else if(type == ChatManager.INCOMING_TYPE) {
                manager.newPersonMessage(person, chatMessage);
            }
            else if(type == ChatManager.OUTGOING_TYPE) {
                Text targetName = params.targetName();
                if(targetName != null) {
                    String name = targetName.getString();
                    Person target = Person.tryFind(name);
                    if (target != null) {
                        manager.newPersonMessage(target, chatMessage);
                    }
                }
            }
            else if(type == ChatManager.TEAM_INCOMING_TYPE || type == ChatManager.TEAM_OUTGOING_TYPE) {
                manager.newTeamMessage(chatMessage);
            }
        }
    }
}
