package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text;


import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class TTFFontRenderer {
    private final int textureId;
    private final Map<Character, Glyph> glyphs = new HashMap<>();
    private final int fontHeight;
    private final float scale;

    private static class Glyph {
        float u1, v1, u2, v2;
        int width;
    }

    public TTFFontRenderer(String resourcePath, float size) {
        Font font = loadFont(resourcePath, size);

        int imgSize = 512;
        BufferedImage img = new BufferedImage(imgSize, imgSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setFont(font);
        g.setColor(Color.WHITE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        FontMetrics fm = g.getFontMetrics();
        this.fontHeight = fm.getHeight();
        this.scale = 0.5f;

        int x = 2, y = 0, rowH = 0;
        int[][] ranges = new int[][]{{32, 127}, {0x0400, 0x04FF}, {0x00A0, 0x00FF}};

        for (int[] range : ranges) {
            for (int i = range[0]; i < range[1]; i++) {
                char c = (char) i;
                int w = fm.charWidth(c);
                if (w <= 0) continue;

                if (x + w + 2 > imgSize) {
                    x = 2;
                    y += rowH + 2;
                    rowH = 0;
                }
                if (y + fm.getHeight() > imgSize) break;

                g.drawString(String.valueOf(c), x, y + fm.getAscent());

                Glyph gl = new Glyph();
                gl.u1 = (float) x / imgSize;
                gl.v1 = (float) y / imgSize;
                gl.u2 = (float) (x + w) / imgSize;
                gl.v2 = (float) (y + fm.getHeight()) / imgSize;
                gl.width = w;
                glyphs.put(c, gl);

                x += w + 2;
                rowH = Math.max(rowH, fm.getHeight());
            }
        }

        g.dispose();

        int[] pixels = new int[imgSize * imgSize];
        img.getRGB(0, 0, imgSize, imgSize, pixels, 0, imgSize);

        java.nio.ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(imgSize * imgSize * 4);
        for (int pixel : pixels) {
            buffer.put((byte) ((pixel >> 16) & 0xFF));
            buffer.put((byte) ((pixel >> 8) & 0xFF));
            buffer.put((byte) (pixel & 0xFF));
            buffer.put((byte) ((pixel >> 24) & 0xFF));
        }
        buffer.flip();

        textureId = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, imgSize, imgSize, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
    }

    private static Font loadFont(String path, float size) {
        try (InputStream is = TTFFontRenderer.class.getResourceAsStream(path)) {
            if (is != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, is);
                return f.deriveFont(Font.PLAIN, size);
            } else {
                System.err.println("[TTFFontRenderer] Font not found: " + path + ", using SansSerif");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Font("SansSerif", Font.PLAIN, (int) size);
    }

    public float drawString(String text, float x, float y1, int color) {
        float startX = x;
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        boolean blendWas = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean texWas = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.color(r / 255f, g / 255f, b / 255f, a / 255f);
        GlStateManager.bindTexture(textureId);

        GL11.glBegin(GL11.GL_QUADS);
        for (char ch : text.toCharArray()) {
            Glyph gl = glyphs.get(ch);
            if (gl == null) {
                x += fontHeight * 0.4f;
                continue;
            }
            float x1 = x;
            float x2 = x + gl.width * scale;
            float y2 = y1 + fontHeight * scale;

            GL11.glTexCoord2f(gl.u1, gl.v2);
            GL11.glVertex2f(x1, y2);
            GL11.glTexCoord2f(gl.u2, gl.v2);
            GL11.glVertex2f(x2, y2);
            GL11.glTexCoord2f(gl.u2, gl.v1);
            GL11.glVertex2f(x2, y1);
            GL11.glTexCoord2f(gl.u1, gl.v1);
            GL11.glVertex2f(x1, y1);

            x += gl.width * scale;
        }
        GL11.glEnd();

        GlStateManager.bindTexture(0);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

        if (!blendWas) GlStateManager.disableBlend();
        if (!texWas) GlStateManager.disableTexture2D();

        return x - startX;
    }

    public float getStringWidth(String text) {
        float w = 0;
        for (char ch : text.toCharArray()) {
            Glyph g = glyphs.get(ch);
            float spacing = (ch == ' ') ? 0.25f : 0.5f;
            w += (g == null ? fontHeight * 0.4f : g.width * scale);
        }
        return w;
    }

    public int getHeight() {
        return (int) (fontHeight * scale);
    }

    public void dispose() {
        GL11.glDeleteTextures(textureId);
    }
}
