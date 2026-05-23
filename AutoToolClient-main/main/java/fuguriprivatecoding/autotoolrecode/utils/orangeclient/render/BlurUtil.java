package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render;


import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.module.impl.visual.Blur;
import fuguriprivatecoding.autotoolrecode.module.impl.visual.Blur2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class BlurUtil {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static int gaussianProgram = -1;
    private static int kawaseProgram = -1;
    private static int mipmapProgram = -1;
    private static Framebuffer framebuffer;

    private static final String GAUSSIAN_SHADER =
            """
                    #version 120
                    uniform sampler2D textureIn;
                    uniform vec2 texelSize;
                    uniform vec2 direction;
                    uniform float radius;
                    uniform vec4 rect;
                    uniform vec4 cornerRadius;
                    uniform float screenHeight;
                    uniform int pass;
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
                        vec2 texCoord = gl_TexCoord[0].st;
                        if(pass == 2) {
                            vec2 pixelPos = vec2(gl_FragCoord.x, screenHeight - gl_FragCoord.y);
                            vec2 halfSize = vec2(rect.z, rect.w) / 2.0;
                            vec2 center = vec2(rect.x, rect.y) + halfSize;
                            if(sdRoundedBox(pixelPos - center, halfSize, cornerRadius) > 0.0) discard;
                        }
                        vec4 color = vec4(0.0);
                        float totalWeight = 0.0;
                        float sigma = radius / 2.0;
                        for(float i = -radius; i <= radius; i++) {
                            float weight = 0.39894 * exp(-0.5 * i * i / (sigma * sigma)) / sigma;
                            color += texture2D(textureIn, texCoord + i * texelSize * direction) * weight;
                            totalWeight += weight;
                        }
                        gl_FragColor = color / totalWeight;
                    }""";

    private static final String KAWASE_SHADER =
            """
                    #version 120
                    uniform sampler2D textureIn;
                    uniform vec2 halfpixel;
                    uniform float offset;
                    uniform int pass;
                    uniform vec4 rect;
                    uniform vec4 cornerRadius;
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
                        vec2 uv = gl_TexCoord[0].st;
                        vec4 sum = texture2D(textureIn, uv) * 4.0;
                        sum += texture2D(textureIn, uv - halfpixel * offset);
                        sum += texture2D(textureIn, uv + halfpixel * offset);
                        sum += texture2D(textureIn, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                        sum += texture2D(textureIn, uv - vec2(halfpixel.x, -halfpixel.y) * offset);
                        vec4 color = sum / 8.0;
                        if(pass == 2) {
                            vec2 pixelPos = vec2(gl_FragCoord.x, screenHeight - gl_FragCoord.y);
                            vec2 halfSize = vec2(rect.z, rect.w) / 2.0;
                            vec2 center = vec2(rect.x, rect.y) + halfSize;
                            if(sdRoundedBox(pixelPos - center, halfSize, cornerRadius) > 0.0) discard;
                        }
                        gl_FragColor = color;
                    }""";

    private static final String MIPMAP_SHADER =
            """
                    #version 120
                    #extension GL_ARB_shader_texture_lod : enable
                    uniform sampler2D textureIn;
                    uniform float lod;
                    uniform vec4 rect;
                    uniform vec4 cornerRadius;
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
                        vec2 uv = gl_TexCoord[0].st;
                        vec2 pixelPos = vec2(gl_FragCoord.x, screenHeight - gl_FragCoord.y);
                        vec2 halfSize = vec2(rect.z, rect.w) / 2.0;
                        vec2 center = vec2(rect.x, rect.y) + halfSize;
                        if(sdRoundedBox(pixelPos - center, halfSize, cornerRadius) > 0.0) discard;
                        gl_FragColor = texture2DLod(textureIn, uv, lod);
                    }""";

    public static void drawBlur(float x, float y, float width, float height, float radius, float cornerRadius) {
        drawBlur(x, y, width, height, radius, new float[]{cornerRadius, cornerRadius, cornerRadius, cornerRadius});
    }

    public static void drawBlur(float x, float y, float width, float height, float radius, float[] cornerRadii) {
        if (!OpenGlHelper.isFramebufferEnabled() || radius <= 0.5f) return;
        Blur2 blurMod = Modules.getModule(Blur2.class);
        if (blurMod == null || !blurMod.isToggled()) return;

        initShaders();

        if (framebuffer == null || framebuffer.framebufferWidth != mc.displayWidth || framebuffer.framebufferHeight != mc.displayHeight) {
            if (framebuffer != null) framebuffer.deleteFramebuffer();
            framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
        }

        int guiScale = mc.gameSettings.guiScale;
        if (guiScale == 0) guiScale = 1000;
        int scale = 1;
        while (scale < guiScale && mc.displayWidth / (scale + 1) >= 320 && mc.displayHeight / (scale + 1) >= 240) {
            scale++;
        }

        GlStateManager.pushMatrix();
        GlStateManager.pushAttrib();

        String type = blurMod.blurType.getMode();
        switch (type) {
            case "Kawase": renderKawase(x, y, width, height, radius, cornerRadii, scale); break;
            case "Mipmap": renderMipmap(x, y, width, height, radius, cornerRadii, scale); break;
            default: renderGaussian(x, y, width, height, radius, cornerRadii, scale); break;
        }

        GlStateManager.popAttrib();
        GlStateManager.popMatrix();
        GlStateManager.bindTexture(0);
        GlStateManager.enableTexture2D();
    }

    private static void renderGaussian(float x, float y, float width, float height, float radius, float[] cornerRadii, int scale) {
        framebuffer.bindFramebuffer(false);
        ARBShaderObjects.glUseProgramObjectARB(gaussianProgram);
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "screenHeight"), (float) mc.displayHeight);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "rect"), x * scale, y * scale, width * scale, height * scale);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "cornerRadius"),
                cornerRadii[0] * scale,
                cornerRadii[1] * scale,
                cornerRadii[3] * scale,
                cornerRadii[2] * scale
        );
        ARBShaderObjects.glUniform2fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "texelSize"), 1.0F / mc.displayWidth, 1.0F / mc.displayHeight);
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "radius"), radius);
        int passLoc = ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "pass");

        ARBShaderObjects.glUniform1iARB(passLoc, 1);
        mc.getFramebuffer().bindFramebufferTexture();
        ARBShaderObjects.glUniform2fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "direction"), 1.0F, 0.0F);
        drawQuads();

        mc.getFramebuffer().bindFramebuffer(false);
        ARBShaderObjects.glUniform1iARB(passLoc, 2);
        ARBShaderObjects.glUniform2fARB(ARBShaderObjects.glGetUniformLocationARB(gaussianProgram, "direction"), 0.0F, 1.0F);
        framebuffer.bindFramebufferTexture();
        drawQuads();
        ARBShaderObjects.glUseProgramObjectARB(0);
    }

    private static void renderKawase(float x, float y, float width, float height, float radius, float[] cornerRadii, int scale) {
        ARBShaderObjects.glUseProgramObjectARB(kawaseProgram);
        ARBShaderObjects.glUniform2fARB(ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "halfpixel"), 0.5f / mc.displayWidth, 0.5f / mc.displayHeight);
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "screenHeight"), (float) mc.displayHeight);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "rect"), x * scale, y * scale, width * scale, height * scale);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "cornerRadius"),
                cornerRadii[0] * scale,
                cornerRadii[1] * scale,
                cornerRadii[3] * scale,
                cornerRadii[2] * scale
        );
        int passLoc = ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "pass");
        int offsetLoc = ARBShaderObjects.glGetUniformLocationARB(kawaseProgram, "offset");

        framebuffer.bindFramebuffer(false);
        ARBShaderObjects.glUniform1iARB(passLoc, 1);
        ARBShaderObjects.glUniform1fARB(offsetLoc, radius * 0.6f);
        mc.getFramebuffer().bindFramebufferTexture();
        drawQuads();

        mc.getFramebuffer().bindFramebuffer(false);
        ARBShaderObjects.glUniform1iARB(passLoc, 2);
        ARBShaderObjects.glUniform1fARB(offsetLoc, radius);
        framebuffer.bindFramebufferTexture();
        drawQuads();
        ARBShaderObjects.glUseProgramObjectARB(0);
    }

    private static void renderMipmap(float x, float y, float width, float height, float radius, float[] cornerRadii, int scale) {
        framebuffer.bindFramebuffer(false);
        mc.getFramebuffer().bindFramebufferTexture();
        drawQuads();

        framebuffer.bindFramebufferTexture();
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);

        mc.getFramebuffer().bindFramebuffer(false);
        ARBShaderObjects.glUseProgramObjectARB(mipmapProgram);
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(mipmapProgram, "screenHeight"), (float) mc.displayHeight);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(mipmapProgram, "rect"), x * scale, y * scale, width * scale, height * scale);
        ARBShaderObjects.glUniform4fARB(ARBShaderObjects.glGetUniformLocationARB(mipmapProgram, "cornerRadius"),
                cornerRadii[0] * scale,
                cornerRadii[1] * scale,
                cornerRadii[3] * scale,
                cornerRadii[2] * scale
        );
        ARBShaderObjects.glUniform1fARB(ARBShaderObjects.glGetUniformLocationARB(mipmapProgram, "lod"), radius / 2.0f);
        framebuffer.bindFramebufferTexture();
        drawQuads();

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        ARBShaderObjects.glUseProgramObjectARB(0);
    }

    private static void initShaders() {
        if (gaussianProgram <= 0 || !isValidProgram(gaussianProgram))
            gaussianProgram = createShader(GAUSSIAN_SHADER);
        if (kawaseProgram <= 0 || !isValidProgram(kawaseProgram))
            kawaseProgram = createShader(KAWASE_SHADER);
        if (mipmapProgram <= 0 || !isValidProgram(mipmapProgram))
            mipmapProgram = createShader(MIPMAP_SHADER);
    }

    private static boolean isValidProgram(int program) {
        if (program <= 0) return false;
        try {
            return ARBShaderObjects.glGetObjectParameteriARB(
                    program, ARBShaderObjects.GL_OBJECT_LINK_STATUS_ARB) == GL11.GL_TRUE;
        } catch (Exception e) {
            return false;
        }
    }

    private static int createShader(String fragmentSrc) {
        int fragmentShader = ARBShaderObjects.glCreateShaderObjectARB(35632);
        ARBShaderObjects.glShaderSourceARB(fragmentShader, fragmentSrc);
        ARBShaderObjects.glCompileShaderARB(fragmentShader);

        if (ARBShaderObjects.glGetObjectParameteriARB(fragmentShader,
                ARBShaderObjects.GL_OBJECT_COMPILE_STATUS_ARB) != GL11.GL_TRUE) {
            logShaderError("compile", fragmentShader);
            ARBShaderObjects.glDeleteObjectARB(fragmentShader);
            return -1;
        }

        int program = ARBShaderObjects.glCreateProgramObjectARB();
        ARBShaderObjects.glAttachObjectARB(program, fragmentShader);
        ARBShaderObjects.glLinkProgramARB(program);

        ARBShaderObjects.glDetachObjectARB(program, fragmentShader);
        ARBShaderObjects.glDeleteObjectARB(fragmentShader);

        if (ARBShaderObjects.glGetObjectParameteriARB(program,
                ARBShaderObjects.GL_OBJECT_LINK_STATUS_ARB) != GL11.GL_TRUE) {
            logShaderError("link", program);
            ARBShaderObjects.glDeleteObjectARB(program);
            return -1;
        }

        return program;
    }

    private static void logShaderError(String stage, int objectId) {
        int logLength = ARBShaderObjects.glGetObjectParameteriARB(objectId, ARBShaderObjects.GL_OBJECT_INFO_LOG_LENGTH_ARB);
        if (logLength <= 1) return;
        String log = ARBShaderObjects.glGetInfoLogARB(objectId, logLength);
        if (!log.trim().isEmpty()) {
            System.err.println("BlurUtil shader " + stage + " error: " + log);
        }
    }

    public static void cleanup() {
        if (gaussianProgram > 0) { ARBShaderObjects.glDeleteObjectARB(gaussianProgram); gaussianProgram = -1; }
        if (kawaseProgram > 0) { ARBShaderObjects.glDeleteObjectARB(kawaseProgram); kawaseProgram = -1; }
        if (mipmapProgram > 0) { ARBShaderObjects.glDeleteObjectARB(mipmapProgram); mipmapProgram = -1; }
        if (framebuffer != null) { framebuffer.deleteFramebuffer(); framebuffer = null; }
    }

    private static void drawQuads() {
        int guiScale = mc.gameSettings.guiScale;
        if (guiScale == 0) guiScale = 1000;
        int scale = 1;
        while (scale < guiScale && mc.displayWidth / (scale + 1) >= 320 && mc.displayHeight / (scale + 1) >= 240) scale++;
        drawQuads((float) mc.displayWidth / scale, (float) mc.displayHeight / scale);
    }

    private static void drawQuads(float width, float height) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 1); GL11.glVertex2f(0, 0);
        GL11.glTexCoord2f(0, 0); GL11.glVertex2f(0, height);
        GL11.glTexCoord2f(1, 0); GL11.glVertex2f(width, height);
        GL11.glTexCoord2f(1, 1); GL11.glVertex2f(width, 0);
        GL11.glEnd();
    }
}
