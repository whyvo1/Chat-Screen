package com.whyvo.chatscreen.chat;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public abstract class Chat {
    public Text name;

    private final Deque<Message> messages;
    private final Deque<Message> newMessages;
    private boolean scrolled = false;

    public long lastMessageTime;

    private String tempMessage = null;

    public int unreadMessages = 0;

    private double scrollAmount = 0.0d;
    private boolean lastScrollDown = false;

    public Chat(Text name) {
        this.name = name;
        this.messages = new ArrayDeque<>();
        this.newMessages = new ArrayDeque<>();
    }

    public void newMessage(Message message) {
        this.lastMessageTime = message.time;
        if(this.scrolled) {
            this.newMessages.addLast(message);
        }
        else {
            this.messages.addFirst(message);
        }

        this.tempMessage = message.getTempMessage();
    }

    public abstract boolean isGroup();

    public boolean isScrolled() {
        return scrolled;
    }

    public void scroll(double scrollAmount) {
        if(!this.scrolled && scrollAmount < 0.0d) {
            this.lastScrollDown = false;
            return;
        }
        this.scrollAmount += scrollAmount;
        if(scrollAmount < 0.0d) {
            this.lastScrollDown = true;
        }
        else if(scrollAmount > 0.0d) {
            this.lastScrollDown = false;
        }
    }

    public boolean isLastScrollDown() {
        return this.lastScrollDown;
    }

    public int newMessagesCount() {
        return this.newMessages.size();
    }

    protected int getNameColor() {
        return 0xFFFFFFFF;
    }

    public void render(DrawContext context, int x, int y, TextRenderer font) {
        context.drawText(font, this.name, x + 24, y + 5, this.getNameColor(), false);
        String tempMessage = this.tempMessage;
        if(tempMessage != null) {
            Text temp = Text.literal(font.trimToWidth(tempMessage, 66));
            context.drawText(font, temp, x + 24, y + 17, 0xFFE3D4D1, false);
        }

        this.renderAvatar(context, x + 4, y + 8);
        if(this.unreadMessages > 0) {
            String unread = this.unreadMessages < 100 ? String.valueOf(this.unreadMessages) : "99+";
            int width = font.getWidth(unread);
            context.drawText(font, unread, x + 20 - width, y + 3, 0xFFFF0000, true);
        }
    }

    public void scrollToBottom() {
        this.scrolled = false;
        while (true) {
            Message message = this.newMessages.poll();
            if (message == null) {
                break;
            }
            this.messages.addFirst(message);
        }
        this.scrollAmount = 0.0d;
        this.lastScrollDown = false;
    }

    public Message renderMessages(DrawContext context, int left, int top, int right, int bottom, TextRenderer font, boolean mouseIn, int mouseY) {
        int width = right - left;
        if(this.scrollAmount < 0.0d) {
            if(!scrolled) {
                this.scrollAmount = 0.0d;
            } else {
                while (true) {
                    Message message = this.newMessages.poll();
                    if (message == null) {
                        break;
                    }
                    int h = this.estimateMessageHeight(message, font, width);
                    this.scrollAmount += h;
                    this.messages.addFirst(message);
                    if (this.scrollAmount >= 0.0d) {
                        break;
                    }
                }
                if(this.scrollAmount < 0.0d) {
                    this.scrollAmount = 0.0d;
                }
            }
        }
        this.scrolled = !(this.newMessages.isEmpty() && this.scrollAmount == 0.0d);
        if(!this.scrolled) {
            this.lastScrollDown = false;
        }

        Message hoveredMessage = null;
        int msa = (int) this.scrollAmount;
        int yb = bottom + msa;
        for(Message message : this.messages) {
            int h = message.render(context, left, yb, bottom, right, font, this.isGroup());
            yb -= h;
            if(mouseIn && mouseY >= yb && mouseY < yb + h) {
                hoveredMessage = message;
            }
            if(yb < top) {
                break;
            }
        }
        yb -= 2;
        if(yb > top) {
            this.scrollAmount -= yb - top;
        }

        return hoveredMessage;
    }

    public int estimateMessageHeight(Message message, TextRenderer font, int width) {
        int contentMaxWidth = width - 28;
        List<OrderedText> lines = font.wrapLines(message.content, contentMaxWidth);
        int contentHeight = lines.size() * 10;

        return contentHeight + (this.isGroup() ? 17 : 5);
    }

    public abstract void renderAvatar(DrawContext context, int x, int y);
}
