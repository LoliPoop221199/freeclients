package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;

public final class RoundedUtil {
    private static int program = -1;

    private static final String FRAGMENT_SHADER =
            """
                    #version 120
                    #extension GL_ARB_shader_derivatives : enable
                    uniform vec4 rect;
                    uniform vec4 radii;
                    uniform vec4 color;
                    uniform float screenHeight;
                    float sdRoundedBox(vec2 p, vec2 b, vec4 r) {
                        float rad = 0.0;
                        if (p.x < 0.0 && p.y < 0.0) rad = r.x;
                        else if (p.x >= 0.0 && p.y < 0.0) rad = r.y;
                        else if (p.x >= 0.0 && p.y >= 0.0) rad = r.z;
                        else if (p.x < 0.0 && p.y >= 0.0) rad = r.w;
                        vec2 q = abs(p) - b + rad;
                        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - rad;
                    }
                    void main() {
                        vec2 pixelPos = vec2(gl_FragCoord.x, screenHeight - gl_FragCoord.y);
                        vec2 halfSize = vec2(rect.z, rect.w) / 2.0;
                        vec2 center = vec2(rect.x, rect.y) + halfSize;
                        float dist = sdRoundedBox(pixelPos - center, halfSize, radii);
                        float aa = fwidth(dist);
                        float alpha = 1.0 - smoothstep(-aa, aa, dist);
                        if (alpha <= 0.0) discard;
                        gl_FragColor = vec4(color.rgb, color.a * alpha);
                    }""";

    public static void drawRoundedRect(float x1, float y1, float x2, float y2, float radius, int color) {
        drawRoundedRect(x1, y1, x2, y2, new float[]{radius, radius, radius, radius}, color);
    }

    public static void drawRoundedRect(float x1, float y1, float x2, float y2, float[] radii, int color) {
        drawRoundedRect(x1, y1, x2, y2, radii, color, 1.0f, 0f, 0f);
    }

    public static void drawRoundedRect(float x1, float y1, float x2, float y2,
                                       float[] radii, int color,
                                       float renderScale, float pivotX, float pivotY) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !org.lwjgl.opengl.Display.isCreated()) return;
        if (!ensureProgram()) return;

        int scale = (int) new ScaledResolution(mc).getScaleFactor();

        float tx1 = pivotX + (x1 - pivotX) * renderScale;
        float ty1 = pivotY + (y1 - pivotY) * renderScale;
        float tx2 = pivotX + (x2 - pivotX) * renderScale;
        float ty2 = pivotY + (y2 - pivotY) * renderScale;

        float glX = tx1 * scale;
        float glY = ty1 * scale;
        float w = (tx2 - tx1) * scale;
        float h = (ty2 - ty1) * scale;

        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean wasTexture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        int prevBlendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int prevBlendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);
        int previousProgram = ARBShaderObjects.glGetHandleARB(ARBShaderObjects.GL_PROGRAM_OBJECT_ARB);

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableTexture2D();
        ARBShaderObjects.glUseProgramObjectARB(program);

        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(program, "rect"), glX, glY, w, h);

        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(program, "radii"),
                radii[0] * scale * renderScale,
                radii[1] * scale * renderScale,
                radii[3] * scale * renderScale,
                radii[2] * scale * renderScale
        );

        float a = ((color >> 24) & 0xFF) / 255.0F;
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(program, "color"), r, g, b, a);
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(program, "screenHeight"), (float) mc.displayHeight);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x1, y2);
        GL11.glVertex2f(x2, y2);
        GL11.glVertex2f(x2, y1);
        GL11.glEnd();

        ARBShaderObjects.glUseProgramObjectARB(previousProgram);
        if (wasTexture) GlStateManager.enableTexture2D();
        else GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(prevBlendSrc, prevBlendDst);
        if (!wasBlend) GlStateManager.disableBlend();
    }

    private static boolean ensureProgram() {
        if (program != -1 && ARBShaderObjects.glGetObjectParameteriARB(program, ARBShaderObjects.GL_OBJECT_LINK_STATUS_ARB) == GL11.GL_TRUE) {
            return true;
        }

        if (program != -1) {
            ARBShaderObjects.glDeleteObjectARB(program);
            program = -1;
        }

        int fragmentShader = ARBShaderObjects.glCreateShaderObjectARB(35632);
        ARBShaderObjects.glShaderSourceARB(fragmentShader, FRAGMENT_SHADER);
        ARBShaderObjects.glCompileShaderARB(fragmentShader);

        if (ARBShaderObjects.glGetObjectParameteriARB(fragmentShader, ARBShaderObjects.GL_OBJECT_COMPILE_STATUS_ARB) != GL11.GL_TRUE) {
            logShaderError("compile", fragmentShader);
            ARBShaderObjects.glDeleteObjectARB(fragmentShader);
            return false;
        }

        int shaderProgram = ARBShaderObjects.glCreateProgramObjectARB();
        ARBShaderObjects.glAttachObjectARB(shaderProgram, fragmentShader);
        ARBShaderObjects.glLinkProgramARB(shaderProgram);

        ARBShaderObjects.glDetachObjectARB(shaderProgram, fragmentShader);
        ARBShaderObjects.glDeleteObjectARB(fragmentShader);

        if (ARBShaderObjects.glGetObjectParameteriARB(shaderProgram, ARBShaderObjects.GL_OBJECT_LINK_STATUS_ARB) != GL11.GL_TRUE) {
            logShaderError("link", shaderProgram);
            ARBShaderObjects.glDeleteObjectARB(shaderProgram);
            return false;
        }

        program = shaderProgram;
        return true;
    }

    private static void logShaderError(String stage, int objectId) {
        int logLength = ARBShaderObjects.glGetObjectParameteriARB(objectId, ARBShaderObjects.GL_OBJECT_INFO_LOG_LENGTH_ARB);
        if (logLength <= 1) return;
        String log = ARBShaderObjects.glGetInfoLogARB(objectId, logLength);
        if (!log.trim().isEmpty()) {
            System.err.println("RoundedUtil shader " + stage + " error: " + log);
        }
    }

    public static void cleanup() {
        if (program > 0) {
            ARBShaderObjects.glDeleteObjectARB(program);
            program = -1;
        }
    }
}
