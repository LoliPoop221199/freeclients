package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text;

public class TTFFontAdapter implements IFontRenderer {
    private final TTFFontRenderer font;

    public TTFFontAdapter(TTFFontRenderer font) { this.font = font; }

    @Override
    public int getStringWidth(String text) { return (int) font.getStringWidth(text); }

    @Override
    public int getHeight() { return font.getHeight(); }

    @Override
    public void drawString(String text, float x, float y, int color) { font.drawString(text, x, y, color); }
}
