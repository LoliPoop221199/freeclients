package fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat;


import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.MovementInput;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

public class GuiCustomChat extends GuiScreen {
    private final String initialText;
    private MovementInput originalMovementInput;

    public GuiCustomChat() { this(""); }

    public GuiCustomChat(String initialText) {
        this.initialText = initialText;
        this.allowUserInput = false;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);

        CustomChat chat = CustomChat.getInstance();
        chat.scrollBuffer = 0.0f;
        chat.scrollTarget = 0.0f;
        chat.scroll = 0.0f;

        if (mc.thePlayer != null) {
            originalMovementInput = mc.thePlayer.movementInput;
            mc.thePlayer.movementInput = new MovementInput();
        }

        if (!initialText.isEmpty()) {
            chat.setInputText(initialText);
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);

        if (mc.thePlayer != null && originalMovementInput != null) {
            mc.thePlayer.movementInput = originalMovementInput;
            originalMovementInput = null;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        CustomChat chat = CustomChat.getInstance();
        chat.getInputField().tick();
        chat.render(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            CustomChat chat = CustomChat.getInstance();
            chat.getInputField().commitAndClear();
            mc.displayGuiScreen(null);
            return;
        }

        CustomChat.getInstance().onKeyTyped(typedChar, keyCode);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int scroll = Mouse.getEventDWheel();
        if (scroll != 0) CustomChat.getInstance().scrollBuffer += Math.signum(scroll) * 18.0f;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        CustomChat.getInstance().onMouseClick(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        CustomChat.getInstance().onMouseDrag(mouseX, mouseY, clickedMouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        CustomChat.getInstance().onMouseRelease(mouseX, mouseY, state);
    }
}
