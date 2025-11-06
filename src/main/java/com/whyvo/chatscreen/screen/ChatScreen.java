package com.whyvo.chatscreen.screen;

import com.whyvo.chatscreen.ChatScreenMain;
import com.whyvo.chatscreen.chat.*;
import com.whyvo.chatscreen.screen.rc.RCContext;
import com.whyvo.chatscreen.screen.social.MySocialInteractionsScreen;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringHelper;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ChatScreen extends Screen {

    private static final Identifier GUI_TEXTURE = ChatScreenMain.modIdentifier("textures/gui/chat_screen.png");

    private static final Text NO_CHAT = Text.translatable("chat_screen.no_chat");
    private static final Text INPUT_EMPTY = Text.translatable("chat_screen.input_empty").formatted(Formatting.GRAY);
    private static final Text DELETE_PERSON = Text.translatable("rc.delete_person");
    private static final Text ADD_PERSON = Text.translatable("chat_screen.add_person");
    private static final Text SCROLL_TO_BOTTOM = Text.translatable("chat_screen.scroll_to_bottom");
    private static final Text OFFLINE = Text.translatable("chat_screen.offline");
    private static final Text COPY_AS_TEXT = Text.translatable("rc.copy_as_text");

    private final int screenWidth = 322;
    private final int screenHeight = 202;
    private int bx;
    private int by;

    public final ChatManager chatManager;

    private double contactsScrollAmount = 0;

    private MyEditBoxWidget inputBox;

    private Chat hoveredChat = null;
    private Message hoveredMessage = null;

    private RCContext rcContext;

    private boolean addPersonHovered = false;
    private boolean toBottomHovered = false;

    public ChatScreen() {
        super(Text.empty());

        this.chatManager = ChatScreenMain.getCurrentManager();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderDarkening(context);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, bx, by, 0, 0, screenWidth, screenHeight, 512, 512);
    }

    public boolean checkCanChat() {
        Chat selectedChat = chatManager.getSelectedChat();
        return selectedChat != null && !(selectedChat instanceof PersonChat personChat && personChat.person.offline);
    }

    @Override
    protected void init() {
        super.init();
        this.bx = (width - screenWidth) / 2;
        this.by = (height - screenHeight) / 2;

        this.inputBox = new MyEditBoxWidget(this.client.textRenderer, bx + 108, by + 161, 205, 32, INPUT_EMPTY, Text.empty());
        this.inputBox.setMaxLength(256);
        addDrawableChild(this.inputBox);

        boolean canChat = this.checkCanChat();
        this.inputBox.active = canChat;
        this.inputBox.visible = canChat;
        if(!canChat) {
            this.inputBox.setFocused(false);
        }

        this.rcContext = null;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        TextRenderer font = this.client.textRenderer;

        List<Chat> chats = this.chatManager.getAllChats();
        Chat selectedChat = this.chatManager.getSelectedChat();
        this.fixScrollAmount(chats.size());
        int csa = this.getCSA();

        int x0 = bx + 7;
        int x1 = bx + 100;
        int y0 = by + 9;
        this.hoveredChat = null;
        for(int i = 0; i < 6; i++) {
            if(i + csa >= chats.size()) {
                break;
            }
            Chat chat = chats.get(i + csa);
            if(this.rcContext == null && mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y0 + 30) {
                context.fill(x0, y0, x1, y0 + 30, 0x6BFFFFFF);
                this.hoveredChat = chat;
                context.setCursor(StandardCursors.POINTING_HAND);
            }
            if(selectedChat == chat) {
                context.fill(x0, y0, x1, y0 + 30, 0x44FFFFFF);
            }
            chat.render(context, x0, y0, font);
            y0 += 30;
        }

        boolean offlineHovered = false;
        if(selectedChat == null) {
            context.drawText(font, NO_CHAT, bx + 112, by + 10, 0xFF404040, false);
        }
        else {
            selectedChat.renderAvatar(context, bx + 107, by + 6);
            Text text = selectedChat.name;
            int tx = bx + 128;
            int ty = by + 10;
            context.drawText(font, text, tx, ty, 0xFF404040, false);
            if(selectedChat instanceof PersonChat personChat && personChat.person.offline) {
                int width = font.getWidth(text);
                int tox = tx + width + 5;
                int toy = ty + 2;
                context.fill(tox, toy, tox + 5, toy + 5, 0xFF555555);
                if(mouseX >= tox && mouseX < tox + 5 && mouseY >= ty && mouseY < ty + 5) {
                    offlineHovered = true;
                }
            }
        }

        this.addPersonHovered = false;
        int bux = bx + 299;
        int buy = by + 7;
        if(this.rcContext == null && mouseX >= bux && mouseX < bux + 12 && mouseY >= buy && mouseY < buy + 12) {
            this.addPersonHovered = true;
            context.fill(bux, buy, bux + 12, buy + 12, 0x44FFFFFF);
            context.setCursor(StandardCursors.POINTING_HAND);
        }

        this.hoveredMessage = null;
        if(selectedChat != null) {
            int left = bx + 106;
            int right = bx + 315;
            int top = by + 26;
            int bottom = by + 158;
            context.enableScissor(left, top, right, bottom);
            boolean mouseIn = this.rcContext == null && mouseX >= left && mouseX < right;
            this.hoveredMessage = selectedChat.renderMessages(context, left, top, right, bottom, font, mouseIn, mouseY);
            context.disableScissor();
        }

        boolean canChat = this.checkCanChat();
        this.inputBox.active = canChat;
        this.inputBox.visible = canChat;
        if(!canChat) {
            this.inputBox.setFocused(false);
        }

        this.toBottomHovered = false;
        if(selectedChat != null && (selectedChat.newMessagesCount() > 0 || selectedChat.isLastScrollDown())) {
            int tx = bx + 202;
            int ty = by + 148;

            int nmc = selectedChat.newMessagesCount();
            if(nmc > 0) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, tx, ty, 349, 5, 17, 9, 512, 512);
                String count = nmc < 100 ? String.valueOf(nmc) : "99+";
                int width = font.getWidth(count);
                context.drawText(font, count, tx + 9 - width / 2, ty + 1, 0xFFFFFFFF, false);
            }
            else {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, tx, ty, 327, 5, 17, 9, 512, 512);
            }

            if(this.rcContext == null && mouseX >= tx && mouseX < tx + 17 && mouseY >= ty && mouseY < ty + 9) {
                this.toBottomHovered = true;
                context.fill(tx, ty, tx + 17, ty + 9, 0x44FFFFFF);
                context.setCursor(StandardCursors.POINTING_HAND);
            }
        }

        if(this.addPersonHovered) {
            context.drawTooltip(font, ADD_PERSON, mouseX, mouseY);
        }
        if(this.toBottomHovered) {
            context.drawTooltip(font, SCROLL_TO_BOTTOM, mouseX, mouseY);
        }
        if(offlineHovered) {
            context.drawTooltip(font, OFFLINE, mouseX, mouseY);
        }

        if(this.rcContext != null) {
            this.rcContext.render(context, mouseX, mouseY, font);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if(doubled) {
            return super.mouseClicked(click, true);
        }
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if(this.rcContext != null) {
            if(this.rcContext.onMouseClicked((int) mouseX, (int) mouseY)) {
                this.rcContext = null;
            }
            return true;
        }
        if(button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            Chat selectedChat = this.chatManager.getSelectedChat();
            if(this.toBottomHovered && selectedChat != null) {
                selectedChat.scrollToBottom();
                return true;
            }
            if(this.addPersonHovered) {
                this.client.setScreen(new MySocialInteractionsScreen(this));
                return true;
            }
            if(this.hoveredChat != null) {
                if(this.hoveredChat != selectedChat) {
                    this.chatManager.selectChat(this.hoveredChat);
                }
                return true;
            }
        }
        else if(button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            if(this.hoveredChat instanceof PersonChat personChat) {
                this.rcContext = RCContext.builder((int) mouseX, (int) mouseY)
                        .addButton(DELETE_PERSON, () -> this.chatManager.removePersonChat(personChat))
                        .build();
                return true;
            }
            if(this.hoveredMessage != null) {
                Message hoveredMessage = this.hoveredMessage;
                RCContext.Builder builder = RCContext.builder((int) mouseX, (int) mouseY);
                Person person = hoveredMessage.sender;
                if(!person.isMe()) {
                    builder.addButton(Text.translatable("rc.chat_with", person.getCachedName()), () -> this.chatManager.addPersonChat(person, true));
                }
                builder.addButton(COPY_AS_TEXT, () -> this.copyToClipboard(hoveredMessage.content));
                this.rcContext = builder.build();
                return true;
            }
        }
        return super.mouseClicked(click, false);
    }

    private void fixScrollAmount(int size) {
        if(this.contactsScrollAmount + 6 > size) {
            this.contactsScrollAmount = size - 6;
        }
        if(this.contactsScrollAmount < 0) {
            this.contactsScrollAmount = 0;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if(this.rcContext != null) return true;
        if(mouseX >= bx + 7 && mouseX < bx + 100 && mouseY >= by + 7 && mouseY < by + 195) {
            this.contactsScrollAmount -= verticalAmount;
            return true;
        }
        Chat selectedChat = this.chatManager.getSelectedChat();
        if(selectedChat != null) {
            if(mouseX >= bx + 106 && mouseX < bx + 315 && mouseY >= by + 26 && mouseY < by + 158) {
                selectedChat.scroll(verticalAmount * 8);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (this.inputBox.isFocused() && input.isEnter()) {
            Chat selectedChat = this.chatManager.getSelectedChat();
            if (selectedChat != null) {
                String content = normalize(this.inputBox.getText());
                if(this.chatManager.submitMessage(content)) {
                    this.inputBox.setText("");
                    selectedChat.scrollToBottom();
                    return true;
                }
            }
        }

        if (!this.inputBox.isFocused() && ChatScreenMain.OPEN_CHAT_SCREEN.matchesKey(input)) {
            this.client.setScreen(null);
            return true;
        } else {
            return super.keyPressed(input);
        }
    }

    public static String normalize(String chatText) {
        return StringHelper.truncateChat(StringUtils.normalizeSpace(chatText.trim()));
    }

    private void copyToClipboard(Text text) {
        String s = text.getString();
        this.client.keyboard.setClipboard(s);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private int getCSA() {
        return (int) this.contactsScrollAmount;
    }
}
