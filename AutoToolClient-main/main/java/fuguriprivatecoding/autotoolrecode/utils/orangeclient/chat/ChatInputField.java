package fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat;


import fuguriprivatecoding.autotoolrecode.utils.animation.Easing;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.RoundedUtil;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.AnimationUtils;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.ColorUtils;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text.TTFFontRenderer;
import lombok.Getter;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class ChatInputField {
    public interface TextRenderer {
        float getStringWidth(String text);
        float getHeight();
        void drawString(String text, float x, float y, int color);
    }

    @Getter
    private String text = "";
    private int cursorPos = 0;
    private int selStart = -1, selEnd = -1;
    private final List<String> history = new ArrayList<>();
    private int historyIndex = -1;
    private String preHistoryText = "";
    private final List<EditState> undoStack = new ArrayList<>();
    private final List<EditState> redoStack = new ArrayList<>();
    private static final int MAX_UNDO = 50;
    private int heldKey = -1;
    private long heldKeyTime = 0, lastRepeatTime = 0;
    private static final long REPEAT_DELAY_MS = 300, REPEAT_RATE_MS = 50;
    private boolean mouseDragging = false;
    private float cursorXAnim = 0.0f;
    private float selStartAnim = 0.0f;
    private float selEndAnim = 0.0f;
    private float textScrollAnim = 0.0f;
    private float textScrollTarget = 0.0f;
    private long lastCharAnimTime = 0;
    private int lastCharAnimIndex = -1;
    private static final long CHAR_ANIM_DURATION_MS = 250;
    private boolean restoreScissorEnabled = false;
    private int restoreScissorX, restoreScissorY, restoreScissorWidth, restoreScissorHeight;
    private long suppressUntil = 0;
    private final Predicate<Character> charFilter = ChatAllowedCharacters::isAllowedCharacter;
    private final boolean historyEnabled = true;

    public void setText(String text) {
        this.text = text;
        this.cursorPos = text.length();
        clearSelection();
        if (!text.isEmpty()) suppressUntil = System.currentTimeMillis() + 150L;
    }

    public boolean hasSelection() { return selStart != -1 && selEnd != selStart; }
    public int getSelectionMin() { return Math.min(selStart, selEnd); }
    public int getSelectionMax() { return Math.max(selStart, selEnd); }

    public void startSelection(int a) { selStart = a; selEnd = a; }
    public void extendSelection(int p) { selEnd = p; }
    public void clearSelection() { selStart = -1; selEnd = -1; }
    private void deleteSelection() {
        if (!hasSelection()) return;
        int a = getSelectionMin(), b = getSelectionMax();
        text = text.substring(0, a) + text.substring(b); cursorPos = a; clearSelection();
    }
    public String getSelectedText() { return hasSelection() ? text.substring(getSelectionMin(), getSelectionMax()) : ""; }

    private int findWordLeft(int p) {
        if (p <= 0) return 0; int i = p - 1;
        while (i > 0 && text.charAt(i) == ' ') i--;
        while (i > 0 && text.charAt(i - 1) != ' ') i--;
        return i;
    }
    private int findWordRight(int p) {
        if (p >= text.length()) return text.length(); int i = p;
        while (i < text.length() && text.charAt(i) == ' ') i++;
        while (i < text.length() && text.charAt(i) != ' ') i++;
        return i;
    }
    private void pushUndo() { undoStack.add(new EditState(text, cursorPos)); if (undoStack.size() > MAX_UNDO) undoStack.removeFirst(); redoStack.clear(); }
    public void undo() { if (undoStack.isEmpty()) return; redoStack.add(new EditState(text, cursorPos)); EditState s = undoStack.removeLast(); text = s.text; cursorPos = s.cursorPos; clearSelection(); }
    public void redo() { if (redoStack.isEmpty()) return; undoStack.add(new EditState(text, cursorPos)); EditState s = redoStack.removeLast(); text = s.text; cursorPos = s.cursorPos; clearSelection(); }
    private void copy() { String sel = getSelectedText(); if (!sel.isEmpty()) GuiScreen.setClipboardString(sel); }
    private void cut() { if (!hasSelection()) return; copy(); pushUndo(); deleteSelection(); }
    private void paste() {
        String cl = GuiScreen.getClipboardString();
        if (cl.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (char ch : cl.toCharArray()) {
            if (charFilter.test(ch)) sb.append(ch);
        }
        String clean = sb.toString();
        if (clean.isEmpty()) return;
        pushUndo();
        deleteSelection();
        text = text.substring(0, cursorPos) + clean + text.substring(cursorPos);
        cursorPos += clean.length();
    }
    public void commitHistory(String line) { if (!historyEnabled || line.isEmpty()) return; if (!history.isEmpty() && history.getFirst().equals(line)) return; history.addFirst(line); if (history.size() > 50) history.removeLast(); historyIndex = -1; preHistoryText = ""; }
    private void historyUp() { if (history.isEmpty()) return; if (historyIndex == -1) preHistoryText = text; historyIndex = Math.min(historyIndex + 1, history.size() - 1); text = history.get(historyIndex); cursorPos = text.length(); clearSelection(); }
    private void historyDown() { if (historyIndex <= -1) return; historyIndex--; text = (historyIndex < 0) ? preHistoryText : history.get(historyIndex); cursorPos = text.length(); clearSelection(); }

    public void handleKeyTyped(char typedChar, int keyCode) {
        if (System.currentTimeMillis() < suppressUntil && charFilter.test(typedChar)) {
            return;
        }

        boolean ctrl = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        boolean shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (keyCode == Keyboard.KEY_RETURN) return;
        if (ctrl && keyCode == Keyboard.KEY_Z) { undo(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_Y) { redo(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_A) { selectAll(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_C) { copy(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_X) { cut(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_V) { paste(); heldKey = -1; return; }
        if (ctrl && keyCode == Keyboard.KEY_BACK) { if (hasSelection()) { pushUndo(); deleteSelection(); } else if (cursorPos > 0) { pushUndo(); int np = findWordLeft(cursorPos); text = text.substring(0, np) + text.substring(cursorPos); cursorPos = np; } heldKey = -1; clearSelection(); return; }
        if (ctrl && keyCode == Keyboard.KEY_DELETE) { if (hasSelection()) { pushUndo(); deleteSelection(); } else if (cursorPos < text.length()) { pushUndo(); int np = findWordRight(cursorPos); text = text.substring(0, cursorPos) + text.substring(np); } heldKey = -1; clearSelection(); return; }
        if (keyCode == Keyboard.KEY_BACK) { if (hasSelection()) { pushUndo(); deleteSelection(); } else if (cursorPos > 0) { pushUndo(); text = text.substring(0, cursorPos - 1) + text.substring(cursorPos); cursorPos--; } clearSelection(); heldKey = keyCode; heldKeyTime = System.currentTimeMillis(); lastRepeatTime = heldKeyTime; return; }
        if (keyCode == Keyboard.KEY_DELETE) { if (hasSelection()) { pushUndo(); deleteSelection(); } else if (cursorPos < text.length()) { pushUndo(); text = text.substring(0, cursorPos) + text.substring(cursorPos + 1); } clearSelection(); heldKey = keyCode; heldKeyTime = System.currentTimeMillis(); lastRepeatTime = heldKeyTime; return; }
        if (keyCode == Keyboard.KEY_LEFT) { if (ctrl) moveCursorTo(findWordLeft(cursorPos), shift); else moveCursorTo(cursorPos - 1, shift); heldKey = keyCode; heldKeyTime = System.currentTimeMillis(); lastRepeatTime = heldKeyTime; return; }
        if (keyCode == Keyboard.KEY_RIGHT) { if (ctrl) moveCursorTo(findWordRight(cursorPos), shift); else moveCursorTo(cursorPos + 1, shift); heldKey = keyCode; heldKeyTime = System.currentTimeMillis(); lastRepeatTime = heldKeyTime; return; }
        if (keyCode == Keyboard.KEY_HOME) { moveCursorTo(0, shift); heldKey = -1; return; }
        if (keyCode == Keyboard.KEY_END) { moveCursorTo(text.length(), shift); heldKey = -1; return; }
        if (historyEnabled && keyCode == Keyboard.KEY_UP && !shift) { historyUp(); heldKey = -1; return; }
        if (historyEnabled && keyCode == Keyboard.KEY_DOWN && !shift) { historyDown(); heldKey = -1; return; }
        if (!ctrl && charFilter.test(typedChar)) {
            pushUndo(); deleteSelection();
            text = text.substring(0, cursorPos) + typedChar + text.substring(cursorPos);
            lastCharAnimIndex = cursorPos;
            lastCharAnimTime = System.currentTimeMillis();
            cursorPos++; clearSelection();
        }
        heldKey = -1;
    }

    private void moveCursorTo(int np, boolean shift) { np = Math.max(0, Math.min(text.length(), np)); if (shift) { if (!hasSelection()) startSelection(cursorPos); extendSelection(np); } else clearSelection(); cursorPos = np; }
    private void selectAll() { selStart = 0; selEnd = text.length(); cursorPos = text.length(); }

    public void tick() {
        if (heldKey == -1) return;
        if (!Keyboard.isKeyDown(heldKey)) { heldKey = -1; return; }
        long now = System.currentTimeMillis();
        if (now - heldKeyTime < REPEAT_DELAY_MS) return;
        if (now - lastRepeatTime < REPEAT_RATE_MS) return;
        lastRepeatTime = now;
        boolean shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        switch (heldKey) {
            case Keyboard.KEY_BACK: if (hasSelection()) deleteSelection(); else if (cursorPos > 0) { text = text.substring(0, cursorPos - 1) + text.substring(cursorPos); cursorPos--; } clearSelection(); break;
            case Keyboard.KEY_DELETE: if (hasSelection()) deleteSelection(); else if (cursorPos < text.length()) text = text.substring(0, cursorPos) + text.substring(cursorPos + 1); clearSelection(); break;
            case Keyboard.KEY_LEFT: moveCursorTo(cursorPos - 1, shift); break;
            case Keyboard.KEY_RIGHT: moveCursorTo(cursorPos + 1, shift); break;
        }
    }

    public void handleMouseClick(float mouseX, float textStartX, int button, TextRenderer font) {
        if (button != 0) return;
        float actualMouseX = mouseX + textScrollAnim;
        int np = getTextIndexAt(textStartX + 6.0f, actualMouseX, font);
        boolean shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (shift) { if (!hasSelection()) startSelection(cursorPos); extendSelection(np); } else clearSelection();
        cursorPos = np; mouseDragging = true;
    }
    public void handleMouseDrag(float mouseX, float textStartX, TextRenderer font) {
        if (!mouseDragging) return;
        float actualMouseX = mouseX + textScrollAnim;
        int np = getTextIndexAt(textStartX + 6.0f, actualMouseX, font);
        extendSelection(np); cursorPos = np;
    }
    public void handleMouseRelease() { mouseDragging = false; if (hasSelection() && selStart == selEnd) clearSelection(); }

    public void setCursorToEnd() {
        cursorPos = text.length();
    }

    private int getTextIndexAt(float textStartX, float mouseX, TextRenderer font) {
        if (text.isEmpty()) return 0;
        float relX = mouseX - textStartX;
        for (int i = 1; i <= text.length(); i++) {
            float w = font.getStringWidth(text.substring(0, i));
            if (w > relX) { float prev = font.getStringWidth(text.substring(0, i - 1)); return (relX - prev < w - relX) ? i - 1 : i; }
        }
        return text.length();
    }

    public void commitAndClear() { text = ""; cursorPos = 0; clearSelection(); undoStack.clear(); redoStack.clear(); heldKey = -1; lastCharAnimIndex = -1; textScrollTarget = 0.0f; textScrollAnim = 0.0f; }

    public float getDynamicTextWidth(TextRenderer font) {
        float w = 0;
        long now = System.currentTimeMillis();
        for (int i = 0; i < text.length(); i++) {
            float scale = 1.0f;
            if (i == lastCharAnimIndex) {
                long elapsed = now - lastCharAnimTime;
                if (elapsed < CHAR_ANIM_DURATION_MS) {
                    scale = (float) Easing.OUT_CUBIC.get(elapsed / (float) CHAR_ANIM_DURATION_MS);
                }
            }
            w += font.getStringWidth(text.substring(i, i + 1)) * scale;
        }
        return w;
    }

    public void render(float x, float y, float drawnBoxWidth, TextRenderer font, float globalAlpha, int textColor, int selectionColor, int cursorColor, boolean showCursor) {
        tick();

        long now = System.currentTimeMillis();
        float[] charWidths = new float[text.length()];
        float exactCursorX = 0;

        for (int i = 0; i < text.length(); i++) {
            float fullCw = font.getStringWidth(text.substring(i, i + 1));
            float scale = 1.0f;
            if (i == lastCharAnimIndex) {
                long elapsed = now - lastCharAnimTime;
                if (elapsed < CHAR_ANIM_DURATION_MS) {
                    scale = (float) Easing.OUT_CUBIC.get(elapsed / (float) CHAR_ANIM_DURATION_MS);
                }
            }
            float cw = fullCw * scale;
            charWidths[i] = cw;

            if (i < cursorPos) exactCursorX += cw;
        }

        float maxVisibleTextWidth = drawnBoxWidth - 13.0f;
        if (exactCursorX - textScrollTarget > maxVisibleTextWidth) {
            textScrollTarget = exactCursorX - maxVisibleTextWidth;
        } else if (exactCursorX - textScrollTarget < 0) {
            textScrollTarget = exactCursorX;
        }

        textScrollAnim = AnimationUtils.animateExp(textScrollAnim, textScrollTarget, 30.0f);

        boolean isTypingCurrentChar = (lastCharAnimIndex != -1 && cursorPos == lastCharAnimIndex + 1 && (now - lastCharAnimTime) < CHAR_ANIM_DURATION_MS);

        if (isTypingCurrentChar) {
            cursorXAnim = exactCursorX;
        } else if (!mouseDragging) {
            cursorXAnim = AnimationUtils.animateExp(cursorXAnim, exactCursorX, 35.0f);
        } else {
            cursorXAnim = exactCursorX;
        }

        if (hasSelection()) {
            float targetSelStart = 0, targetSelEnd = 0;
            for (int i = 0; i < getSelectionMin(); i++) targetSelStart += charWidths[i];
            for (int i = 0; i < getSelectionMax(); i++) targetSelEnd += charWidths[i];

            selStartAnim = AnimationUtils.animateExp(selStartAnim, targetSelStart, 30.0f);
            selEndAnim = AnimationUtils.animateExp(selEndAnim, targetSelEnd, 30.0f);
        } else {
            selStartAnim = exactCursorX;
            selEndAnim = exactCursorX;
        }

        beginScissor(x, y - 2.0f, drawnBoxWidth, font.getHeight() + 4.0f);

        if (hasSelection() && Math.abs(selEndAnim - selStartAnim) > 0.1f) {
            float sx = x + 6.0f + selStartAnim - textScrollAnim;
            float ex = x + 6.0f + selEndAnim - textScrollAnim;
            RoundedUtil.drawRoundedRect(sx, y - 1.0f, ex, y + font.getHeight() + 1.0f, 2.0f, ColorUtils.applyAlpha(selectionColor, globalAlpha));
        }

        float drawX = x + 6.0f - textScrollAnim;
        int textBaseColor = ColorUtils.multiplyAlpha(textColor, globalAlpha);

        for (int i = 0; i < text.length(); i++) {
            String ch = text.substring(i, i + 1);
            float cw = charWidths[i];
            float fullW = font.getStringWidth(ch);
            float scale = (fullW > 0) ? (cw / fullW) : 1.0f;

            if (scale < 1.0f) {
                int col = ColorUtils.multiplyAlpha(textBaseColor, scale);
                GlStateManager.pushMatrix();
                GlStateManager.translate(drawX + cw * 0.5f, y + font.getHeight() * 0.5f, 0);
                GlStateManager.scale(scale, scale, 1);
                font.drawString(ch, -fullW * 0.5f, -font.getHeight() * 0.5f, col);
                GlStateManager.popMatrix();
            } else {
                font.drawString(ch, drawX, y, textBaseColor);
            }
            drawX += cw;
        }

        if (showCursor) {
            float actualCursorX = x + 6.0f + cursorXAnim - textScrollAnim;
            double blinkTime = (System.nanoTime() % 10_000_000_000L) / 1_000_000_000.0;
            float blink = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(blinkTime * 6.5));
            int ca = (int) (blink * 255 * globalAlpha);
            Gui.drawRect((int) actualCursorX, (int) y, (int) (actualCursorX + 1.0f), (int) (y + font.getHeight()), ColorUtils.multiplyAlpha(cursorColor, ca / 255.0f));
        }

        endScissor();
    }

    public void render(float x, float y, float drawnBoxWidth, TTFFontRenderer font, float globalAlpha, int bgColor) {
        render(x, y, drawnBoxWidth, wrap(font), globalAlpha, 0xFFFFFFFF, 0x55FFFFFF, 0xFFFFFFFF, true);
    }

    public float getDynamicTextWidth(TTFFontRenderer font) {
        return getDynamicTextWidth(wrap(font));
    }

    public void handleMouseClick(float mouseX, float textStartX, int button, TTFFontRenderer font) {
        handleMouseClick(mouseX, textStartX, button, wrap(font));
    }

    public void handleMouseDrag(float mouseX, float textStartX, TTFFontRenderer font) {
        handleMouseDrag(mouseX, textStartX, wrap(font));
    }

    private static TextRenderer wrap(final TTFFontRenderer font) {
        return new TextRenderer() {
            @Override
            public float getStringWidth(String text) {
                return font.getStringWidth(text);
            }

            @Override
            public float getHeight() {
                return font.getHeight();
            }

            @Override
            public void drawString(String text, float x, float y, int color) {
                font.drawString(text, x, y, color);
            }
        };
    }

    private void beginScissor(float x, float y, float width, float height) {
        net.minecraft.client.gui.ScaledResolution sr = new net.minecraft.client.gui.ScaledResolution(net.minecraft.client.Minecraft.getMinecraft());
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

    private static class EditState { final String text; final int cursorPos; EditState(String t, int c) { text = t; cursorPos = c; } }
}
