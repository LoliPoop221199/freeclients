package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text;


import net.minecraft.client.gui.FontRenderer;

public class VanillaFontAdapter implements IFontRenderer {
    private final FontRenderer fr;

    public VanillaFontAdapter(FontRenderer fr, boolean b) { this.fr = fr; }

    @Override public int getStringWidth(String text) { return fr.getStringWidth(text); }
    @Override public int getHeight() { return fr.FONT_HEIGHT; }

    @Override
    public void drawString(String text, float x, float y, int color) {
        fr.drawString(text, Math.round(x), Math.round(y), color);
    }

    @Override
    public void drawStringWithShadow(String text, float x, float y, int color) {
        fr.drawStringWithShadow(text, Math.round(x), Math.round(y), color);
    }
}
