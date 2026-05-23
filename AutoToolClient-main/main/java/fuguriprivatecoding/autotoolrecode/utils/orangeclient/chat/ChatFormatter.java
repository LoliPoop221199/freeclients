package fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat;


import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;

import java.util.ArrayList;
import java.util.List;

public class ChatFormatter {

    public static class ColoredSegment {
        public final String text;
        public final int color;
        public final ChatStyle style;

        public ColoredSegment(String text, int color, ChatStyle style) {
            this.text = text;
            this.color = color;
            this.style = style;
        }
    }

    private static final int[] COLORS = new int[16];

    static {
        COLORS[0]  = 0xFF000000;
        COLORS[1]  = 0xFF0000AA;
        COLORS[2]  = 0xFF00AA00;
        COLORS[3]  = 0xFF00AAAA;
        COLORS[4]  = 0xFFAA0000;
        COLORS[5]  = 0xFFAA00AA;
        COLORS[6]  = 0xFFFFAA00;
        COLORS[7]  = 0xFFAAAAAA;
        COLORS[8]  = 0xFF555555;
        COLORS[9]  = 0xFF5555FF;
        COLORS[10] = 0xFF55FF55;
        COLORS[11] = 0xFF55FFFF;
        COLORS[12] = 0xFFFF5555;
        COLORS[13] = 0xFFFF55FF;
        COLORS[14] = 0xFFFFFF55;
        COLORS[15] = 0xFFFFFFFF;
    }

    public static List<ColoredSegment> parse(String formatted) {
        return parse(formatted, null);
    }

    public static List<ColoredSegment> parse(String formatted, ChatStyle defaultStyle) {
        List<ColoredSegment> segments = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int currentColor = 0xFFFFFFFF;
        ChatStyle currentStyle = defaultStyle;

        for (int i = 0; i < formatted.length(); i++) {
            if (formatted.charAt(i) == '§' && i + 1 < formatted.length()) {
                char code = Character.toLowerCase(formatted.charAt(i + 1));

                if (current.length() > 0) {
                    segments.add(new ColoredSegment(current.toString(), currentColor, currentStyle));
                    current.setLength(0);
                }

                if (code == 'r') {
                    currentColor = 0xFFFFFFFF;
                    currentStyle = defaultStyle;
                } else if (code >= '0' && code <= '9') {
                    currentColor = COLORS[code - '0'];
                } else if (code >= 'a' && code <= 'f') {
                    currentColor = COLORS[code - 'a' + 10];
                }
                i++;
            } else {
                current.append(formatted.charAt(i));
            }
        }

        if (current.length() > 0) {
            segments.add(new ColoredSegment(current.toString(), currentColor, currentStyle));
        }

        return segments;
    }

    public static List<ColoredSegment> parseComponent(IChatComponent component) {
        List<ColoredSegment> result = new ArrayList<>();
        if (component == null) return result;

        for (IChatComponent part : component) {
            String text = part.getUnformattedTextForChat();
            ChatStyle style = part.getChatStyle();

            if (text == null || text.isEmpty()) continue;

            StringBuilder current = new StringBuilder();
            int currentColor = getColorFromStyle(style);
            ChatStyle currentStyle = style;

            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) == '§' && i + 1 < text.length()) {
                    char code = Character.toLowerCase(text.charAt(i + 1));

                    if (current.length() > 0) {
                        result.add(new ColoredSegment(current.toString(), currentColor, currentStyle));
                        current.setLength(0);
                    }

                    if (code == 'r') {
                        currentColor = getColorFromStyle(style);
                    } else if (code >= '0' && code <= '9') {
                        currentColor = COLORS[code - '0'];
                    } else if (code >= 'a' && code <= 'f') {
                        currentColor = COLORS[code - 'a' + 10];
                    }
                    i++;
                } else {
                    current.append(text.charAt(i));
                }
            }

            if (current.length() > 0) {
                result.add(new ColoredSegment(current.toString(), currentColor, currentStyle));
            }
        }

        return result;
    }

    private static String getFormattingPrefix(ChatStyle style) {
        if (style == null) return "";
        StringBuilder sb = new StringBuilder();
        if (style.getColor() != null) {
            sb.append('§').append(style.getColor().getColorIndex());
        }
        if (style.getBold()) sb.append("§l");
        if (style.getItalic()) sb.append("§o");
        if (style.getUnderlined()) sb.append("§n");
        if (style.getStrikethrough()) sb.append("§m");
        if (style.getObfuscated()) sb.append("§k");
        return sb.toString();
    }

    private static int getColorFromStyle(ChatStyle style) {
        if (style == null || style.getColor() == null) return 0xFFFFFFFF;
        int idx = style.getColor().getColorIndex();
        return (idx >= 0 && idx < 16) ? COLORS[idx] : 0xFFFFFFFF;
    }
}
