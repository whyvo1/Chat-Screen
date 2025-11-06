package com.whyvo.chatscreen.chat;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

public class Message {
    public final long time;

    public final Person sender;
    public final boolean outgoing;

    public final Text content;

    public Message(long time, Person sender, Text content) {
        this.time = time;
        this.sender = sender;
        this.outgoing = sender.isMe();
        this.content = content;
    }

    public String getTempMessage() {
        return this.content.getString();
    }

    public int render(DrawContext context, int left, int bottom, int screenBottom, int right, TextRenderer font, boolean group) {
        int contentMaxWidth = right - left - 40;
        List<OrderedText> lines = font.wrapLines(this.content, contentMaxWidth);
        int contentHeight = lines.size() * 10;

        int fullHeight = Math.max(contentHeight + (group ? 18 : 4), 20);
        int top = bottom - fullHeight;

        if(top > screenBottom) {
            return fullHeight;
        }

        top += 3;

        this.sender.drawAvatar(context, this.outgoing ? right - 17 : left + 1, top);

        if(group) {
            Text name = this.sender.getCachedName();
            int x1 = this.outgoing ? right - 20 - font.getWidth(name) : left + 20;
            context.drawText(font, name, x1, top, 0xFF000000, false);
        }

        if(group) {
            top += 11;
        }
        for (OrderedText line : lines) {
            int x0 = this.outgoing ? right - 20 - font.getWidth(line) : left + 20;
            context.drawText(font, line, x0, top, 0xFFFFFFFF, true);
            top += 10;
        }

        return fullHeight;
    }
}
