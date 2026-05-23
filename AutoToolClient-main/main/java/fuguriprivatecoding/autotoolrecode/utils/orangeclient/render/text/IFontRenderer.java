package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text;

public interface IFontRenderer {
    int getStringWidth(String text);
    int getHeight();
    void drawString(String text, float x, float y, int color);

    default void drawStringWithShadow(String text, float x, float y, int color) {
        drawString(text, x, y, color);
    }
}
