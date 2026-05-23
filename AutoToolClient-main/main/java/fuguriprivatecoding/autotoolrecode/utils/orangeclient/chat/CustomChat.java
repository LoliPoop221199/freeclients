package fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat;

import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.command.Commands;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.module.impl.visual.Chat;
import fuguriprivatecoding.autotoolrecode.utils.animation.Easing;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.BlurUtil;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.RoundedUtil;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.AnimationUtils;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.ColorUtils;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text.*;
import lombok.Getter;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.net.URI;
import java.nio.IntBuffer;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CustomChat implements Imports {
    private final List<InteractiveSegment> interactiveSegments = new ArrayList<>();
    private final Map<ChatLine, WrapCacheEntry> wrapCache = new IdentityHashMap<>();



    private final List<String> hoverLines = new ArrayList<>();
    private final List<String> orderedHoverLines = new ArrayList<>();
    private final Map<String, Float> hoverLineProgressMap = new HashMap<>();
    private ChatStyle hoveredStyle = null;
    private float hoverOpenProgress = 0.0f;
    private float hoverCurrentX, hoverCurrentY, hoverCurrentW, hoverCurrentH;
    private boolean hoverLayoutInitialized = false;

    private TTFFontRenderer font;
    private float lastFontSize = -1.0f;

    public float guiOpenProgress = 0.0f;
    public float inputOpenProgress = 0.0f;
    public float scrollBuffer = 0.0f;
    public float scrollTarget = 0.0f;
    public float scroll = 0.0f;
    public float currentX, currentY, currentWidth, currentHeight;
    private float hudHeightProgress = 0.0f;
    private float inputWidthAnim = 60.0f;
    private boolean isDraggingScrollbar = false;
    private float dragOffsetY = 0.0f;
    private float animatedThumbHeight = 18.0f;
    private float scrollbarDragProgress = 0.0f;

    private final List<String> activeSuggestions = new ArrayList<>();
    private int selectedSuggestionIndex = 0;
    private String lastSuggestionInput = "";
    private final AnimatedRect suggestionRect = new AnimatedRect();
    private final Map<String, Float> suggestionProgressMap = new HashMap<>();
    private final List<String> orderedTrackedSuggestions = new ArrayList<>();

    public float suggestionOpenProgress = 0.0f;
    private float suggCurrentX, suggCurrentY, suggCurrentW, suggCurrentH;
    private boolean suggLayoutInitialized = false;
    private float selectionRectProgress = 0.0f;

    private static final float MESSAGE_PAD_X = 6.0f;
    private static final float MESSAGE_PAD_Y = 6.0f;
    private int lastScaleFactor = -1;
    private boolean restoreScissorEnabled = false;
    private int restoreScissorX, restoreScissorY, restoreScissorWidth, restoreScissorHeight;
    private float currentInputX = 0.0f, currentInputY = 0.0f, currentInputWidth = 0.0f, currentInputHeight = 0.0f;

    private final List<ChatLine> lines = new CopyOnWriteArrayList<>();
    @Getter
    private final ChatInputField inputField = new ChatInputField();
    private final List<ClickableLine> clickableLines = new ArrayList<>();

    private static class ClickableLine {
        final ChatLine line;
        final float x, y, width, height;
        ClickableLine(ChatLine line, float x, float y, float width, float height) {
            this.line = line; this.x = x; this.y = y; this.width = width; this.height = height;
        }
    }

    private static CustomChat INSTANCE = null;
    public static CustomChat getInstance() {
        if (INSTANCE == null) INSTANCE = new CustomChat();
        return INSTANCE;
    }

    private static class InteractiveSegment {
        final float x, y, width, height;
        final ChatStyle style;
        InteractiveSegment(float x, float y, float width, float height, ChatStyle style) {
            this.x = x; this.y = y; this.width = width; this.height = height; this.style = style;
        }
    }

    private static class VisualSegment {
        final String text;
        final int color;
        final float width;
        final ChatStyle style;
        VisualSegment(String text, int color, float width, ChatStyle style) {
            this.text = text; this.color = color; this.width = width; this.style = style;
        }
    }

    private static class VisualLine {
        final List<VisualSegment> segments = new ArrayList<>();
        float width = 0;
        void add(VisualSegment seg) {
            segments.add(seg);
            width += seg.width;
        }
    }

    private static final class WrapCacheEntry {
        final float maxWidth;
        final TTFFontRenderer font;
        final List<VisualLine> lines;

        private WrapCacheEntry(float maxWidth, TTFFontRenderer font, List<VisualLine> lines) {
            this.maxWidth = maxWidth;
            this.font = font;
            this.lines = lines;
        }
    }

    private static final class AnimatedRect {
        float left, top, right, bottom;
        boolean initialized;
        void animateTo(float tL, float tT, float tR, float tB) {
            if (!initialized) { left = tL; top = tT; right = tR; bottom = tB; initialized = true; return; }
            left = AnimationUtils.animateExp(left, tL, (float) 18.0);
            top = AnimationUtils.animateExp(top, tT, (float) 18.0);
            right = AnimationUtils.animateExp(right, tR, (float) 18.0);
            bottom = AnimationUtils.animateExp(bottom, tB, (float) 18.0);
        }
    }

    private CustomChat() {}

    TTFFontRenderer getFont() {
        checkFontSize();
        return font;
    }

    private void checkFontSize() {
        Chat chat = Chat.getInstance();
        if (chat == null) return;
        float size = (float) chat.fontSize.getValue();
        if (size != lastFontSize || font == null) {
            if (font != null) font.dispose();
            lastFontSize = size;
            font = new TTFFontRenderer("/assets/orangeclient/fonts/Exo.ttf", size);
            clearWrapCache();
        }
    }

    public void addMessage(IChatComponent component, byte type) {
        ChatLine line = new ChatLine(component, type, lines.size());
        line.slideProgress = 0.0f;
        lines.add(line);
        while (lines.size() > 250) {
            ChatLine removed = lines.removeFirst();
            wrapCache.remove(removed);
        }
    }

    public void setInputText(String text) { inputField.setText(text); }

    public void renderHud() {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.currentScreen instanceof GuiCustomChat) return;

        Chat chat = Chat.getInstance();
        float speed = (float) chat.animSpeed.getValue();

        guiOpenProgress = AnimationUtils.animateExp(guiOpenProgress, 0.0f, speed);
        inputOpenProgress = AnimationUtils.animateExp(inputOpenProgress, 0.0f, speed);

        updateLayout();


        boolean isFullyClosed = guiOpenProgress < 0.01f && Math.abs(currentHeight - hudHeightProgress) < 1.0f;

        if (isFullyClosed) {
            if (currentHeight < 1.0f) return;
            float opacity = (float) chat.hudOpacity.getValue() / 100.0f;
            renderBackground(opacity);
            renderMessages(opacity, false);
        } else {
            float guiOp = (float) chat.guiOpacity.getValue() / 100.0f;
            float hudOp = (float) chat.hudOpacity.getValue() / 100.0f;
            float bgOpacity = AnimationUtils.lerp(hudOp, guiOp, guiOpenProgress);

            renderBackground(bgOpacity);
            renderMessages(bgOpacity, guiOpenProgress > 0.5f);

            if (guiOpenProgress > 0.5f) drawScrollBar(bgOpacity);
            if (inputOpenProgress > 0.001f) renderInputField(bgOpacity);
        }
    }

    public void render(float mouseX, float mouseY, float partialTicks) {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        Chat chat = Chat.getInstance();
        float speed = (float) chat.animSpeed.getValue();

        guiOpenProgress = AnimationUtils.animateExp(guiOpenProgress, 1.0f, speed);
        inputOpenProgress = AnimationUtils.animateExp(inputOpenProgress, 1.0f, speed);

        updateLayout();

        float guiOp = (float) chat.guiOpacity.getValue() / 100.0f;
        float hudOp = (float) chat.hudOpacity.getValue() / 100.0f;
        float bgOpacity = AnimationUtils.lerp(hudOp, guiOp, guiOpenProgress);

        renderBackground(bgOpacity);
        renderMessages(bgOpacity, true);

        if (guiOpenProgress > 0.5f) drawScrollBar(bgOpacity);
        renderInputField(bgOpacity);
        renderInputField(bgOpacity);
        updateAndRenderHover(mouseX, mouseY, bgOpacity);
    }

    private void updateAndRenderHover(float mouseX, float mouseY, float globalOpacity) {
        InteractiveSegment hovered = null;
        for (InteractiveSegment seg : interactiveSegments) {
            if (mouseX >= seg.x && mouseX <= seg.x + seg.width
                    && mouseY >= seg.y && mouseY <= seg.y + seg.height) {
                if (seg.style.getChatHoverEvent() != null) {
                    hovered = seg;
                    break;
                }
            }
        }

        boolean hasHover = hovered != null;
        float targetProgress = hasHover ? 1.0f : 0.0f;
        hoverOpenProgress = AnimationUtils.animateExp(hoverOpenProgress, targetProgress, 24.0f);

        if (hoverOpenProgress < 0.001f && !hasHover) {
            hoverLayoutInitialized = false;
            hoveredStyle = null;
            hoverLines.clear();
            orderedHoverLines.clear();
            hoverLineProgressMap.clear();
            return;
        }

        List<String> newLines = new ArrayList<>();
        if (hasHover && hoveredStyle != hovered.style) {
            hoveredStyle = hovered.style;
            HoverEvent event = hovered.style.getChatHoverEvent();
            if (event != null) {
                IChatComponent comp = event.getValue();
                if (comp != null) {
                    String[] split = comp.getFormattedText().split("\n");
                    Collections.addAll(newLines, split);
                }
            }
        } else if (hasHover) {
            newLines.addAll(hoverLines);
        }

        if (!newLines.equals(hoverLines)) {
            hoverLines.clear();
            hoverLines.addAll(newLines);
        }

        for (String s : hoverLines) {
            if (!orderedHoverLines.contains(s)) {
                orderedHoverLines.add(s);
                hoverLineProgressMap.put(s, 0.0f);
            }
        }

        List<String> toRemove = new ArrayList<>();
        for (String s : orderedHoverLines) {
            float target = hoverLines.contains(s) ? 1.0f : 0.0f;
            float p = hoverLineProgressMap.getOrDefault(s, 0.0f);
            p = AnimationUtils.animateExp(p, target, 32.0f);
            hoverLineProgressMap.put(s, p);
            if (p < 0.001f && target == 0.0f) toRemove.add(s);
        }
        orderedHoverLines.removeAll(toRemove);
        for (String s : toRemove) hoverLineProgressMap.remove(s);

        if (hoverLines.isEmpty()) {
            hoverOpenProgress = AnimationUtils.animateExp(hoverOpenProgress, 0.0f, 32.0f);
            if (hoverOpenProgress < 0.001f) {
                hoverLayoutInitialized = false;
                return;
            }
        }

        TTFFontRenderer f = getFont();
        float padX = 6.0f;
        float padY = 4.0f;
        float lineH = f.getHeight() + 2.0f;

        float targetW = 40.0f;
        for (String s : hoverLines) {
            List<ChatFormatter.ColoredSegment> segs = ChatFormatter.parse(s, null);
            float w = 0.0f;
            for (ChatFormatter.ColoredSegment seg : segs) w += f.getStringWidth(seg.text);
            targetW = Math.max(targetW, w + padX * 2);
        }

        float targetH = hoverLines.isEmpty() ? 0.0f : padY * 2;
        for (String s : hoverLines) {
            float p = hoverLineProgressMap.getOrDefault(s, 0.0f);
            targetH += lineH * (float) Easing.OUT_CUBIC.get(p);
        }

        float targetX = mouseX + 12.0f;
        float targetY = mouseY - targetH * 0.5f;

        ScaledResolution sr = new ScaledResolution(mc);
        if (targetX + targetW > sr.getScaledWidth()) targetX = mouseX - targetW - 8.0f;
        if (targetY < 0) targetY = 4.0f;
        if (targetY + targetH > sr.getScaledHeight()) targetY = sr.getScaledHeight() - targetH - 4.0f;

        if (!hoverLayoutInitialized) {
            hoverCurrentX = targetX;
            hoverCurrentY = targetY;
            hoverCurrentW = targetW;
            hoverCurrentH = targetH;
            hoverLayoutInitialized = true;
        } else {
            float sp = 28.0f;
            hoverCurrentX = AnimationUtils.animateExp(hoverCurrentX, targetX, sp);
            hoverCurrentY = AnimationUtils.animateExp(hoverCurrentY, targetY, sp);
            hoverCurrentW = AnimationUtils.animateExp(hoverCurrentW, targetW, sp);
            hoverCurrentH = AnimationUtils.animateExp(hoverCurrentH, targetH, sp);
        }

        float boxOp = (float) Easing.OUT_CUBIC.get(hoverOpenProgress) * globalOpacity;
        if (boxOp < 0.001f) return;

        Chat chat = Chat.getInstance();
        float corner = (float) chat.cornerRadius.getValue();

        beginScissor(hoverCurrentX, hoverCurrentY, hoverCurrentW, hoverCurrentH);

        if (chat.blurRadius.getValue() > 0.5f) {
            BlurUtil.drawBlur(hoverCurrentX, hoverCurrentY, hoverCurrentW, hoverCurrentH,
                    (float) chat.blurRadius.getValue(), corner);
        }

        int bg = ColorUtils.applyAlpha(chat.chatBgColor.getColor().getRGB(), boxOp);
        RoundedUtil.drawRoundedRect(hoverCurrentX, hoverCurrentY,
                hoverCurrentX + hoverCurrentW, hoverCurrentY + hoverCurrentH,
                corner, bg);


        float currentYOffset = padY;
        for (String s : orderedHoverLines) {
            float p = hoverLineProgressMap.getOrDefault(s, 0.0f);
            float eased = (float) Easing.OUT_CUBIC.get(p);
            if (eased < 0.01f) {
                currentYOffset += lineH * eased;
                continue;
            }

            float drawY = hoverCurrentY + currentYOffset;
            float slideOffset = (1.0f - eased) * -5.0f;
            int baseAlpha = (int) (255 * boxOp * p);

            List<ChatFormatter.ColoredSegment> segs = ChatFormatter.parse(s, null);
            float segX = hoverCurrentX + padX + slideOffset;

            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            for (ChatFormatter.ColoredSegment seg : segs) {
                int segCol = ColorUtils.multiplyAlpha(seg.color, baseAlpha / 255.0f);
                f.drawString(seg.text, segX, drawY, segCol);
                segX += f.getStringWidth(seg.text);
            }

            currentYOffset += lineH * eased;
        }
        endScissor();
    }

    private void updateLayout() {
        Chat chat = Chat.getInstance();
        ScaledResolution sr = new ScaledResolution(mc);
        float speed = (float) chat.animSpeed.getValue();
        int scaleFactor = (int) sr.getScaleFactor();
        boolean scaleChanged = scaleFactor != lastScaleFactor;
        lastScaleFactor = scaleFactor;

        float hudW = (float) chat.hudWidth.getValue();
        float maxHudH = (float) chat.hudHeight.getValue();
        float contentH = getVisibleContentHeight(hudW - MESSAGE_PAD_X * 2, getFont());
        float targetHudH = Math.min(maxHudH, contentH);

        float hudSpeed = (contentH > hudHeightProgress + 10.0f) ? 32.0f : 25.0f;
        hudHeightProgress = scaleChanged ? targetHudH : AnimationUtils.animateExp(hudHeightProgress, targetHudH, hudSpeed);

        float hudX = (float) chat.hudX.getValue();
        float cfgHudY = (float) chat.hudY.getValue();
        float hudBottomY = (cfgHudY < 0) ? sr.getScaledHeight() - 4.0f : cfgHudY;
        float hudY = hudBottomY - hudHeightProgress;

        float guiW = (float) chat.chatWidth.getValue();
        float guiH = (float) chat.chatHeight.getValue();
        float guiX = (float) chat.chatX.getValue();
        float cfgGuiY = (float) chat.chatY.getValue();
        float guiBottomY = (cfgGuiY < 0) ? sr.getScaledHeight() - 4.0f : cfgGuiY;
        float guiY = guiBottomY - guiH;

        float p = guiOpenProgress;
        float targetW = AnimationUtils.lerp(hudW, guiW, p);
        float targetH = AnimationUtils.lerp(hudHeightProgress, guiH, p);
        float targetX = AnimationUtils.lerp(hudX, guiX, p);
        float bottomFixed = AnimationUtils.lerp(hudBottomY, guiBottomY, p);

        if (scaleChanged) {
            currentX = targetX;
            currentWidth = targetW;
            currentHeight = (p < 0.01f) ? hudHeightProgress : targetH;
            currentY = bottomFixed - currentHeight;
            suggLayoutInitialized = false;
            return;
        }

        currentX = AnimationUtils.animateExp(currentX, targetX, speed);
        currentWidth = AnimationUtils.animateExp(currentWidth, targetW, speed);
        currentHeight = AnimationUtils.animateExp(currentHeight, targetH, speed);
        currentY = bottomFixed - currentHeight;
    }

    private void renderMessages(float globalOpacity, boolean isGui) {
        interactiveSegments.clear();
        TTFFontRenderer f = getFont();
        Chat chat = Chat.getInstance();
        float speed = (float) chat.animSpeed.getValue();
        float lineHeight = f.getHeight() + 2.0f;
        float maxTextW = currentWidth - MESSAGE_PAD_X * 2;

        if (isGui) handleScroll(getContentHeight(maxTextW, f), currentHeight);
        else scroll = 0.0f;

        float bottomY = currentY + currentHeight - MESSAGE_PAD_Y + scroll;
        long now = System.currentTimeMillis();

        beginScissor(currentX, currentY, currentWidth, currentHeight);

        boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean prevLighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        int prevBlendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int prevBlendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1, 1, 1, 1);

        float currentTargetY = bottomY;

        for (int i = lines.size() - 1; i >= 0; i--) {
            ChatLine line = lines.get(i);

            long age = now - line.timestamp;
            float targetFade = (guiOpenProgress > 0.01f || age <= 10000) ? 1.0f : 0.0f;
            line.fadeProgress = AnimationUtils.animateExp(line.fadeProgress, targetFade, 4.0f);

            float textAlpha = isGui ? 1.0f : (float) Easing.OUT_CUBIC.get(line.fadeProgress);
            if (!isGui && textAlpha < 0.01f) continue;

            List<VisualLine> wrapped = wrapLine(line, maxTextW, f);
            float currentLineTotalH = wrapped.size() * lineHeight;

            currentTargetY -= currentLineTotalH;

            if (!line.initializedY) {
                line.animatedY = currentTargetY + 6.0f;
                line.initializedY = true;
            }

            line.animatedY = AnimationUtils.animateExp(line.animatedY, currentTargetY, speed);

            if (line.animatedY > currentY + currentHeight || line.animatedY + currentLineTotalH < currentY) {
                continue;
            }

            float drawY = line.animatedY;
            float slideOffset = 0.0f;
            if (line.slideProgress < 0.999f) {
                float dist = 8.0f;
                boolean fromLeft = chat.messageAnimLeft.isToggled();
                slideOffset = (1.0f - (float) Easing.OUT_CUBIC.get(line.slideProgress)) * (fromLeft ? -dist : dist);
            }

            for (VisualLine vLine : wrapped) {
                float currentSegX = currentX + MESSAGE_PAD_X + slideOffset;

                for (VisualSegment seg : vLine.segments) {
                    int col = ColorUtils.multiplyAlpha(seg.color, textAlpha);
                    f.drawString(seg.text, currentSegX, drawY, col);

                    if (seg.style != null && (seg.style.getChatClickEvent() != null || seg.style.getChatHoverEvent() != null)) {
                        interactiveSegments.add(new InteractiveSegment(currentSegX, drawY, seg.width, lineHeight, seg.style));
                    }

                    currentSegX += seg.width;
                }

                drawY += lineHeight;
            }
        }
        endScissor();

        if (prevLighting) GlStateManager.enableLighting();
        else GlStateManager.disableLighting();
        if (prevBlend) GlStateManager.enableBlend();
        else GlStateManager.disableBlend();
        GlStateManager.blendFunc(prevBlendSrc, prevBlendDst);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private List<VisualLine> wrapLine(ChatLine line, float maxWidth, TTFFontRenderer font) {
        WrapCacheEntry cached = wrapCache.get(line);
        if (cached != null && cached.font == font && Math.abs(cached.maxWidth - maxWidth) < 0.01f) {
            return cached.lines;
        }

        List<VisualLine> wrapped = wrapFormattedText(line.component, maxWidth, font);
        wrapCache.put(line, new WrapCacheEntry(maxWidth, font, wrapped));
        return wrapped;
    }

    private List<VisualLine> wrapFormattedText(IChatComponent component, float maxWidth, TTFFontRenderer font) {
        List<ChatFormatter.ColoredSegment> segs = ChatFormatter.parseComponent(component);
        List<VisualLine> lines = new ArrayList<>();
        VisualLine currentLine = new VisualLine();

        for (ChatFormatter.ColoredSegment seg : segs) {
            String[] parts = seg.text.split("\n", -1);
            for (int p = 0; p < parts.length; p++) {
                if (p > 0) {
                    lines.add(currentLine);
                    currentLine = new VisualLine();
                }

                String text = parts[p];
                while (!text.isEmpty()) {
                    int spaceIdx = text.indexOf(' ');
                    String word, rem;
                    if (spaceIdx == -1) { word = text; rem = ""; }
                    else { word = text.substring(0, spaceIdx + 1); rem = text.substring(spaceIdx + 1); }

                    float wordW = font.getStringWidth(word);
                    if (currentLine.width + wordW > maxWidth && currentLine.width > 0) {
                        lines.add(currentLine);
                        currentLine = new VisualLine();
                        if (word.equals(" ")) { text = rem; continue; }
                    }

                    while (font.getStringWidth(word) > maxWidth) {
                        int fit = 1;
                        while (fit < word.length() && font.getStringWidth(word.substring(0, fit + 1)) <= maxWidth) fit++;
                        String part = word.substring(0, fit);
                        currentLine.add(new VisualSegment(part, seg.color, font.getStringWidth(part), seg.style));
                        lines.add(currentLine);
                        currentLine = new VisualLine();
                        word = word.substring(fit);
                    }

                    if (!word.isEmpty()) currentLine.add(new VisualSegment(word, seg.color, font.getStringWidth(word), seg.style));
                    text = rem;
                }
            }
        }
        lines.add(currentLine);
        return lines;
    }

    private float getVisibleContentHeight(float maxTextW, TTFFontRenderer font) {
        if (lines.isEmpty()) return 0.0f;

        float h = 0.0f;
        float lineH = font.getHeight() + 2.0f;
        boolean anyVisible = false;

        for (ChatLine line : lines) {
            if (line.fadeProgress > 0.01f) {
                anyVisible = true;
                h += wrapLine(line, maxTextW, font).size() * lineH;
            }
        }

        return anyVisible ? h + (MESSAGE_PAD_Y * 2.0f) : 0.0f;
    }

    private float getContentHeight(float maxTextW, TTFFontRenderer font) {
        float h = 0.0f;
        float lineH = font.getHeight() + 2.0f;
        for (ChatLine line : lines) h += wrapLine(line, maxTextW, font).size() * lineH;
        if (h > 0.01f) h += MESSAGE_PAD_Y * 2.0f;
        return h;
    }

    private void handleScroll(float contentH, float viewH) {
        if (!isDraggingScrollbar) {
            if (scrollBuffer != 0.0f) {
                scrollTarget += scrollBuffer;
                scrollBuffer = 0.0f;
            }
            float maxScroll = Math.max(0.0f, contentH - viewH);
            scrollTarget = AnimationUtils.clamp(scrollTarget, 0.0f, maxScroll);
        }
        scroll = AnimationUtils.animateExp(scroll, scrollTarget, 18.0f);
    }

    private void drawScrollBar(float opacity) {
        float contentH = getContentHeight(currentWidth - MESSAGE_PAD_X * 2, getFont());
        float viewH = currentHeight;

        if (contentH <= viewH) {
            animatedThumbHeight = AnimationUtils.animateExp(animatedThumbHeight, 0.0f, 18.0f);
            scrollbarDragProgress = AnimationUtils.animateExp(scrollbarDragProgress, 0.0f, 20.0f);
            return;
        }

        float barX = currentX + currentWidth - 4.0f;
        float barY = currentY + MESSAGE_PAD_Y;
        float barH = viewH - MESSAGE_PAD_Y * 2;
        float targetThumbH = Math.max(18.0f, barH * (barH / contentH));

        animatedThumbHeight = AnimationUtils.animateExp(animatedThumbHeight, targetThumbH, 18.0f);
        float thumbH = animatedThumbHeight;

        float dragTarget = isDraggingScrollbar ? 1.0f : 0.0f;
        scrollbarDragProgress = AnimationUtils.animateExp(scrollbarDragProgress, dragTarget, 20.0f);

        int bgNormal = 0x22000000, bgDrag = 0x44000000;
        int thumbNormal = 0x88FFFFFF, thumbDrag = 0xFFFFFFFF;
        int c1 = ColorUtils.lerpColor(bgNormal, bgDrag, scrollbarDragProgress);
        int c2 = ColorUtils.lerpColor(thumbNormal, thumbDrag, scrollbarDragProgress);

        float maxScroll = Math.max(0.0f, contentH - viewH);
        float progress = (maxScroll == 0.0f) ? 0.0f : scroll / maxScroll;
        float thumbY = barY + (barH - thumbH) * (1.0f - progress);

        RoundedUtil.drawRoundedRect(barX, barY, barX + 2.0f, barY + barH, 1.0f, ColorUtils.applyAlpha(c1, opacity));
        RoundedUtil.drawRoundedRect(barX, thumbY, barX + 2.0f, thumbY + thumbH, 1.0f, ColorUtils.applyAlpha(c2, opacity));
    }

    private void renderInputField(float globalOpacity) {
        if (inputOpenProgress < 0.001f) return;
        ScaledResolution sr = new ScaledResolution(mc);
        TTFFontRenderer f = getFont();
        Chat chat = Chat.getInstance();

        float inputH = f.getHeight() + 6.0f;
        float margin = (float) chat.inputOffsetX.getValue();
        float dynamicTextW = inputField.getDynamicTextWidth(f);

        float targetW;
        float visibleX;

        if (chat.inputFieldFullWidth.isToggled()) {
            visibleX = margin;
            targetW = sr.getScaledWidth() - (margin * 2);
        } else {
            visibleX = margin;
            float maxW = (float) chat.inputWidth.getValue();
            targetW = Math.clamp(dynamicTextW + 13.0f, 60.0f, maxW);
        }

        float visibleY = sr.getScaledHeight() - inputH - 4.0f;
        float renderInputX, renderInputY;
        float animProgress = (float) Easing.OUT_CUBIC.get(inputOpenProgress);

        if (chat.inputAnim.is("Slide Left")) {
            float hiddenX = -targetW - 50.0f;
            renderInputX = AnimationUtils.lerp(hiddenX, visibleX, animProgress);
            renderInputY = visibleY;
        } else {
            float hiddenY = sr.getScaledHeight() + 50.0f;
            renderInputX = visibleX;
            renderInputY = AnimationUtils.lerp(hiddenY, visibleY, animProgress);
        }

        renderInputY += (float) chat.inputOffsetY.getValue();

        inputWidthAnim = AnimationUtils.animateExp(inputWidthAnim, targetW, 40.0f);

        this.currentInputX = renderInputX;
        this.currentInputY = renderInputY;
        this.currentInputWidth = inputWidthAnim;
        this.currentInputHeight = inputH;

        float corner = (float) chat.inputFieldCornerRadius.getValue();
        float blur = (float) chat.inputFieldBlurRadius.getValue();

        float baseInputOp = (float) chat.inputFieldOpacity.getValue() / 100.0f;
        float currentInputOp = AnimationUtils.lerp(0.0f, baseInputOp, inputOpenProgress);

        if (blur > 0.5f) {
            BlurUtil.drawBlur(renderInputX, renderInputY, inputWidthAnim, inputH, blur, corner);
        }

        int bg = ColorUtils.applyAlpha(chat.inputBgColor.getColor().getRGB(), currentInputOp);
        RoundedUtil.drawRoundedRect(renderInputX, renderInputY, renderInputX + inputWidthAnim, renderInputY + inputH, corner, bg);

        renderSuggestions(renderInputX, renderInputY, inputField.getText(), f, globalOpacity);

        GlStateManager.color(1, 1, 1, 1);
        inputField.render(renderInputX, renderInputY + 3.0f, inputWidthAnim, f, currentInputOp, chat.inputBgColor.getColor().getRGB());
    }

    private void updateSuggestions(String text) {
        if (!text.equals(lastSuggestionInput)) {
            lastSuggestionInput = text;
            activeSuggestions.clear();
            selectedSuggestionIndex = 0;
            if (!text.startsWith(".")) return;

            String[] args = text.split(" ", -1);
            String cmd = args[0].toLowerCase();

            if (args.length == 1) {
                for (String c : Arrays.asList(".config", ".bind", ".toggle", ".model", ".t")) {
                    if (c.startsWith(cmd) && !c.equalsIgnoreCase(text)) activeSuggestions.add(c);
                }
            } else if (args.length == 2) {
                String sub = args[1].toLowerCase();
                switch (cmd) {
                    case ".config", ".cfg" -> {
                        for (String c : Arrays.asList("load", "save", "list", "delete", "folder")) {
                            if (c.startsWith(sub) && !c.equalsIgnoreCase(sub)) activeSuggestions.add(cmd + " " + c);
                        }
                    }
                    case ".model" -> {
                        for (String c : Arrays.asList("create", "list")) {
                            if (c.startsWith(sub) && !c.equalsIgnoreCase(sub)) activeSuggestions.add(cmd + " " + c);
                        }
                    }
                    case ".bind" -> {
                        if ("list".startsWith(sub) && !"list".equalsIgnoreCase(sub))
                            activeSuggestions.add(cmd + " list");
                        for (fuguriprivatecoding.autotoolrecode.module.Module m : Modules.getModules()) {
                            if (m.getName().toLowerCase().startsWith(sub) && !m.getName().equalsIgnoreCase(sub)) {
                                activeSuggestions.add(cmd + " " + m.getName());
                            }
                        }
                    }
                    case ".toggle", ".t" -> {
                        for (fuguriprivatecoding.autotoolrecode.module.Module m : Modules.getModules()) {
                            if (m.getName().toLowerCase().startsWith(sub) && !m.getName().equalsIgnoreCase(sub)) {
                                activeSuggestions.add(cmd + " " + m.getName());
                            }
                        }
                    }
                }
            }
        }
    }

    private void renderSuggestions(float targetX, float inputY, String text, TTFFontRenderer font, float globalOpacity) {
        updateSuggestions(text);

        for (String s : activeSuggestions) {
            if (!orderedTrackedSuggestions.contains(s)) {
                orderedTrackedSuggestions.add(s);
                suggestionProgressMap.put(s, 0.0f);
            }
        }

        List<String> toRemove = new ArrayList<>();
        for (String s : orderedTrackedSuggestions) {
            float itemTarget = activeSuggestions.contains(s) ? 1.0f : 0.0f;
            float p = suggestionProgressMap.getOrDefault(s, 0.0f);
            p = AnimationUtils.animateExp(p, itemTarget, 22.0f);
            suggestionProgressMap.put(s, p);

            if (p < 0.001f && itemTarget == 0.0f) {
                toRemove.add(s);
            }
        }
        orderedTrackedSuggestions.removeAll(toRemove);
        for (String s : toRemove) suggestionProgressMap.remove(s);

        boolean hasActive = !activeSuggestions.isEmpty();
        boolean hasTracked = !orderedTrackedSuggestions.isEmpty();
        float targetProgress = (hasActive || hasTracked) ? 1.0f : 0.0f;
        suggestionOpenProgress = AnimationUtils.animateExp(suggestionOpenProgress, targetProgress, 22.0f);

        if (suggestionOpenProgress < 0.001f && !hasActive && !hasTracked) {
            suggLayoutInitialized = false;
            return;
        }

        float lineH = font.getHeight() + 4.0f;
        float targetMaxW = 80.0f;
        for (String s : activeSuggestions) {
            targetMaxW = Math.max(targetMaxW, font.getStringWidth(s) + 16.0f);
        }

        float targetTotalH = activeSuggestions.isEmpty() ? 0.0f : 4.0f;
        for (String s : activeSuggestions) {
            float p = suggestionProgressMap.getOrDefault(s, 0.0f);
            targetTotalH += lineH * (float) Easing.OUT_CUBIC.get(p);
        }

        float targetY = inputY - 4.0f - targetTotalH;
        float targetW = targetMaxW;
        float targetH = targetTotalH;

        if (!suggLayoutInitialized) {
            suggCurrentX = targetX;
            suggCurrentY = targetY;
            suggCurrentW = targetW;
            suggCurrentH = targetH;
            suggLayoutInitialized = true;
        } else {
            float layoutSpeed = 32.0f;
            suggCurrentX = AnimationUtils.animateExp(suggCurrentX, targetX, layoutSpeed);
            suggCurrentY = AnimationUtils.animateExp(suggCurrentY, targetY, layoutSpeed);
            suggCurrentW = AnimationUtils.animateExp(suggCurrentW, targetW, layoutSpeed);
            suggCurrentH = AnimationUtils.animateExp(suggCurrentH, targetH, layoutSpeed);
        }

        if (suggCurrentH < 0.5f || suggCurrentW < 0.5f) return;

        float boxOpacity = (float) Easing.OUT_CUBIC.get(suggestionOpenProgress) * globalOpacity;

        beginScissor(suggCurrentX, suggCurrentY, suggCurrentW, suggCurrentH);

        if (Chat.getInstance().blurRadius.getValue() > 0.5f) {
            BlurUtil.drawBlur(suggCurrentX, suggCurrentY, suggCurrentW, suggCurrentH,
                    (float) Chat.getInstance().blurRadius.getValue(), 4.0f);
        }

        int bg = ColorUtils.applyAlpha(Chat.getInstance().inputBgColor.getColor().getRGB(), boxOpacity);
        RoundedUtil.drawRoundedRect(suggCurrentX, suggCurrentY,
                suggCurrentX + suggCurrentW, suggCurrentY + suggCurrentH,
                4.0f, bg);

        boolean hasSelection = !activeSuggestions.isEmpty();
        float targetSelProgress = hasSelection ? 1.0f : 0.0f;
        selectionRectProgress = AnimationUtils.animateExp(selectionRectProgress, targetSelProgress, 20.0f);

        if (hasSelection) {
            selectedSuggestionIndex = AnimationUtils.clamp(selectedSuggestionIndex, 0, activeSuggestions.size() - 1);
            String selectedText = activeSuggestions.get(selectedSuggestionIndex);

            float currentYOffset = 4.0f;
            for (String s : activeSuggestions) {
                float p = suggestionProgressMap.getOrDefault(s, 0.0f);
                float eased = (float) Easing.OUT_CUBIC.get(p);
                float itemH = lineH * eased;

                if (s.equals(selectedText)) {
                    float selY = suggCurrentY + currentYOffset;
                    suggestionRect.animateTo(
                            suggCurrentX + 2.0f, selY,
                            suggCurrentX + suggCurrentW - 2.0f, selY + itemH
                    );
                    break;
                }
                currentYOffset += itemH;
            }
        }

        if (selectionRectProgress > 0.001f && suggestionRect.initialized) {
            float scale = (float) Easing.OUT_CUBIC.get(selectionRectProgress);
            float alpha = selectionRectProgress * boxOpacity;

            float cx = (suggestionRect.left + suggestionRect.right) * 0.5f;
            float cy = (suggestionRect.top + suggestionRect.bottom) * 0.5f;
            float hw = (suggestionRect.right - suggestionRect.left) * 0.5f * scale;
            float hh = (suggestionRect.bottom - suggestionRect.top) * 0.5f * scale;

            RoundedUtil.drawRoundedRect(cx - hw, cy - hh, cx + hw, cy + hh,
                    2.0f * scale, ColorUtils.applyAlpha(0x44FFFFFF, alpha));
        }

        float currentYOffset = 4.0f;
        for (String s : orderedTrackedSuggestions) {
            float p = suggestionProgressMap.getOrDefault(s, 0.0f);
            float eased = (float) Easing.OUT_CUBIC.get(p);

            if (eased > 0.01f) {
                float drawY = suggCurrentY + currentYOffset;
                float slideOffset = (1.0f - (float) Easing.OUT_CUBIC.get(suggestionOpenProgress)) * -6.0f;
                int col = ColorUtils.multiplyAlpha(0xFFFFFFFF, boxOpacity * p);

                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                font.drawString(s, suggCurrentX + 6.0f + slideOffset, drawY + 2.0f, col);
            }
            currentYOffset += lineH * eased;
        }

        endScissor();
    }

    private float getStaggeredProgress(float progress, int index, float delayStep) {
        float start = Math.min(0.85f, index * delayStep);
        return AnimationUtils.clamp((progress - start) / Math.max(0.0001f, 1.0f - start), 0.0f, 1.0f);
    }

    private void beginScissor(float x, float y, float width, float height) {
        ScaledResolution sr = new ScaledResolution(mc);
        int scale = (int) sr.getScaleFactor();
        restoreScissorEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

        if (restoreScissorEnabled) {
            IntBuffer box = BufferUtils.createIntBuffer(4);
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, box);
            restoreScissorX = box.get(0);
            restoreScissorY = box.get(1);
            restoreScissorWidth = box.get(2);
            restoreScissorHeight = box.get(3);
        }

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
                (int) (x * scale),
                (int) ((sr.getScaledHeight() - (y + height)) * scale),
                Math.max(0, (int) (width * scale)),
                Math.max(0, (int) (height * scale))
        );
    }

    private void endScissor() {
        if (restoreScissorEnabled) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(restoreScissorX, restoreScissorY, restoreScissorWidth, restoreScissorHeight);
        } else {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
        restoreScissorEnabled = false;
    }

    public void onKeyTyped(char typedChar, int keyCode) {
        if (!activeSuggestions.isEmpty()) {
            if (keyCode == Keyboard.KEY_UP) {
                selectedSuggestionIndex = Math.max(0, selectedSuggestionIndex - 1);
                return;
            } else if (keyCode == Keyboard.KEY_DOWN) {
                selectedSuggestionIndex = Math.min(activeSuggestions.size() - 1, selectedSuggestionIndex + 1);
                return;
            } else if (keyCode == Keyboard.KEY_TAB) {
                inputField.setText(activeSuggestions.get(selectedSuggestionIndex) + " ");
                activeSuggestions.clear();
                return;
            }
        }

        if (keyCode == Keyboard.KEY_RETURN) {
            String txt = inputField.getText().trim();
            if (!txt.isEmpty()) {
                Chat cm = Chat.getInstance();
                if (cm != null && txt.startsWith(cm.commandPrefix.getValue())) {
                    Commands.handle(txt);
                } else if (mc.thePlayer != null) {
                    mc.thePlayer.sendChatMessage(txt);
                }
                inputField.commitHistory(txt);
            }
            inputField.commitAndClear();
            mc.displayGuiScreen(null);
            return;
        }
        inputField.handleKeyTyped(typedChar, keyCode);
    }

    public void onMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;

        if (mouseX >= currentInputX && mouseX <= currentInputX + currentInputWidth
                && mouseY >= currentInputY && mouseY <= currentInputY + currentInputHeight) {
            inputField.handleMouseClick(mouseX, currentInputX, mouseButton, getFont());
            return;
        }

        float viewH = currentHeight;
        float contentH = getContentHeight(currentWidth - MESSAGE_PAD_X * 2, getFont());
        if (contentH > viewH) {
            float barX = currentX + currentWidth - 4.0f;
            float barY = currentY + MESSAGE_PAD_Y;
            float barH = viewH - MESSAGE_PAD_Y * 2;
            float thumbH = Math.max(18.0f, barH * (barH / contentH));
            float maxScroll = Math.max(0.0f, contentH - viewH);
            float progress = (maxScroll == 0.0f) ? 0.0f : scroll / maxScroll;
            float thumbY = barY + (barH - thumbH) * (1.0f - progress);

            if (mouseX >= barX - 2.0f && mouseX <= barX + 6.0f && mouseY >= thumbY && mouseY <= thumbY + thumbH) {
                isDraggingScrollbar = true;
                dragOffsetY = mouseY - thumbY;
                return;
            }
        }

        for (InteractiveSegment seg : interactiveSegments) {
            if (mouseX >= seg.x && mouseX <= seg.x + seg.width
                    && mouseY >= seg.y && mouseY <= seg.y + seg.height) {
                if (seg.style.getChatClickEvent() != null) {
                    handleClickEvent(seg.style.getChatClickEvent());
                }
                return;
            }
        }
    }

    public void onMouseDrag(int mouseX, int mouseY, int button) {
        if (isDraggingScrollbar) {
            float viewH = currentHeight;
            float contentH = getContentHeight(currentWidth - MESSAGE_PAD_X * 2, getFont());
            float barY = currentY + MESSAGE_PAD_Y;
            float barH = viewH - MESSAGE_PAD_Y * 2;
            float thumbH = Math.max(18.0f, barH * (barH / contentH));
            float maxScroll = Math.max(0.0f, contentH - viewH);

            float newThumbY = mouseY - dragOffsetY;
            newThumbY = AnimationUtils.clamp(newThumbY, barY, barY + barH - thumbH);

            float progress = 1.0f - ((newThumbY - barY) / Math.max(0.0001f, barH - thumbH));
            scrollTarget = progress * maxScroll;
            scrollTarget = AnimationUtils.clamp(scrollTarget, 0, maxScroll);
        }

        inputField.handleMouseDrag(mouseX, currentInputX, getFont());
    }

    public void onMouseRelease(int mouseX, int mouseY, int state) {
        isDraggingScrollbar = false;
        inputField.handleMouseRelease();
    }

    private void handleClickEvent(ClickEvent click) {
        if (click == null) return;
        switch (click.getAction()) {
            case OPEN_URL:
                try { Desktop.getDesktop().browse(new URI(click.getValue())); }
                catch (Exception e) { e.printStackTrace(); }
                break;
            case RUN_COMMAND:
                String cmd = click.getValue();
                if (mc.thePlayer != null) mc.thePlayer.sendChatMessage(cmd.startsWith("/") ? cmd : "/" + cmd);
                mc.displayGuiScreen(null);
                break;
            case SUGGEST_COMMAND:
                if (mc.currentScreen instanceof GuiCustomChat) inputField.setText(click.getValue());
                else mc.displayGuiScreen(new GuiCustomChat(click.getValue()));
                break;
            default: break;
        }
    }

    private void renderBackground(float opacity) {
        if (currentWidth < 1.0f || currentHeight < 1.0f) return;
        if (opacity < 0.01f) return;

        Chat chat = Chat.getInstance();
        if (chat == null) return;

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        float corner = (float) chat.cornerRadius.getValue();
        int bg = ColorUtils.applyAlpha(chat.chatBgColor.getColor().getRGB(), opacity);

        if (chat.blurRadius.getValue() > 0.5f) {
            BlurUtil.drawBlur(currentX, currentY, currentWidth, currentHeight,
                    (float) chat.blurRadius.getValue(), corner);
        }

        RoundedUtil.drawRoundedRect(currentX, currentY,
                currentX + currentWidth, currentY + currentHeight,
                corner, bg);

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void clearWrapCache() {
        wrapCache.clear();
    }
}
