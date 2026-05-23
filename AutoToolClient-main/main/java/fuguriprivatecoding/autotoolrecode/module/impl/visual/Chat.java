package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat.CustomChat;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat.GuiCustomChat;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.MovementInput;
import org.lwjgl.input.Keyboard;

@ModuleInfo(name = "Chat", category = Category.VISUAL, description = "Кастомный чат.")
public class Chat extends Module {

    // NoChatLimit
    final CheckBox noChatLimit = new CheckBox("NoChatLimit", this, true);

    // NoChatClear
    final CheckBox noChatClear = new CheckBox("NoChatClear", this, true);

    // CustomChat
    final CheckBox customChat = new CheckBox("CustomChat", this, false);

    // CommandPrefix
    public final StringSetting commandPrefix = new StringSetting("CommandPrefix", this, () -> true, ".");

    // ClientName
    final StringSetting clientName = new StringSetting("ClientName", this, () -> true, "&3OrangeClient");

    // Separator
    final StringSetting separator = new StringSetting("Separator", this, () -> true, "&8->");

    // MessageColor
    final StringSetting messageColor = new StringSetting("MessageColor", this, () -> true, "&7");

    // ChatX
    public final IntegerSetting chatX = new IntegerSetting("ChatX", this, () -> customChat.isToggled(), -1000, 3000, 4);

    // ChatY
    public final IntegerSetting chatY = new IntegerSetting("ChatY", this, () -> customChat.isToggled(), -1000, 2000, -1);

    // ChatWidth
    public final IntegerSetting chatWidth = new IntegerSetting("ChatWidth", this, () -> customChat.isToggled(), -600, 600, 320);

    // ChatHeight
    public final IntegerSetting chatHeight = new IntegerSetting("ChatHeight", this, () -> customChat.isToggled(), -600, 400, 180);

    // HudX
    public final IntegerSetting hudX = new IntegerSetting("HudX", this, () -> customChat.isToggled(), -1000, 3000, 4);

    // HudY
    public final IntegerSetting hudY = new IntegerSetting("HudY", this, () -> customChat.isToggled(), -100, 2000, -1);

    // HudWidth
    public final IntegerSetting hudWidth = new IntegerSetting("HudWidth", this, () -> customChat.isToggled(), -1000, 600, 320);

    // HudHeight
    public final IntegerSetting hudHeight = new IntegerSetting("HudHeight", this, () -> customChat.isToggled(), -1000, 300, 100);

    // InputFieldFullWidth
    public final CheckBox inputFieldFullWidth = new CheckBox("InputFieldFullWidth", this, () -> customChat.isToggled(), false);

    // InputWidth
    public final IntegerSetting inputWidth = new IntegerSetting("InputWidth", this,
            () -> customChat.isToggled() && !inputFieldFullWidth.isToggled(), -100, 1000, 400);

    // InputOffsetX
    public final IntegerSetting inputOffsetX = new IntegerSetting("InputOffsetX", this, () -> customChat.isToggled(), -500, 500, 4);

    // InputOffsetY
    public final IntegerSetting inputOffsetY = new IntegerSetting("InputOffsetY", this, () -> customChat.isToggled(), -200, 200, 0);

    // InputAnim
    public final Mode inputAnim = new Mode("InputAnim", this)
            .addModes("Slide Down", "Slide Left")
            .setMode("Slide Down");

    // InputFieldOpacity
    public final IntegerSetting inputFieldOpacity = new IntegerSetting("InputFieldOpacity", this, () -> customChat.isToggled(), 0, 100, 85);

    // InputFieldCorner
    public final FloatSetting inputFieldCornerRadius = new FloatSetting("InputFieldCorner", this, () -> customChat.isToggled(), 0, 20, 8, 0.5f);

    // InputFieldBlur
    public final FloatSetting inputFieldBlurRadius = new FloatSetting("InputFieldBlur", this, () -> customChat.isToggled(), 0, 20, 8, 0.5f);

    // ChatBg
    public final ColorSetting chatBgColor = new ColorSetting("ChatBg", this, () -> customChat.isToggled());

    // InputBg
    public final ColorSetting inputBgColor = new ColorSetting("InputBg", this, () -> customChat.isToggled());

    // TextColor
    final ColorSetting textColor = new ColorSetting("TextColor", this, () -> customChat.isToggled());

    // FontSize
    public final IntegerSetting fontSize = new IntegerSetting("FontSize", this, () -> customChat.isToggled(), -8, 72, 32);

    // ChatCorner
    public final FloatSetting cornerRadius = new FloatSetting("ChatCorner", this, () -> customChat.isToggled(), 0, 20, 8, 0.5f);

    // ChatBlur
    public final FloatSetting blurRadius = new FloatSetting("ChatBlur", this, () -> customChat.isToggled(), 0, 20, 8, 0.5f);

    // HudOpacity
    public final IntegerSetting hudOpacity = new IntegerSetting("HudOpacity", this, () -> customChat.isToggled(), 0, 100, 40);

    // GuiOpacity
    public final IntegerSetting guiOpacity = new IntegerSetting("GuiOpacity", this, () -> customChat.isToggled(), 0, 100, 85);

    // AnimSpeed
    public final FloatSetting animSpeed = new FloatSetting("AnimSpeed", this, () -> customChat.isToggled(), 1, 30, 14, 0.5f);

    // MsgAnimLeft
    public final CheckBox messageAnimLeft = new CheckBox("MsgAnimLeft", this, () -> customChat.isToggled(), true);

    private boolean lastCustomChat  = false;
    private boolean wasDotDown      = false;
    private boolean wasCommandDown  = false;
    private boolean wasChatDown     = false;

    public String getFormattedPrefix() {
        String name   = clientName.getValue().replace("&", "§");
        String sep    = separator.getValue().replace("&", "§");
        String msgCol = messageColor.getValue().replace("&", "§");
        return name + " " + sep + " " + msgCol;
    }

    public static boolean isNoLimitEnabled() {
        return getInstance() != null
                && getInstance().isToggled()
                && getInstance().noChatLimit.isToggled();
    }

    public static boolean isNoClearEnabled() {
        return getInstance() != null
                && getInstance().isToggled()
                && getInstance().noChatClear.isToggled();
    }

    public static Chat getInstance() {
        return Modules.getModule(Chat.class);
    }

    @Override
    public void onEnable() {
        if (customChat.isToggled()) mc.ingameGUI.getChatGUI().clearChatMessages();
    }

    @Override
    public void onEvent(Event event) {

        if (event instanceof Render2DEvent && customChat.isToggled()) {
            if (mc.currentScreen instanceof net.minecraft.client.gui.GuiChat
                    && !(mc.currentScreen instanceof GuiCustomChat)) {
                mc.displayGuiScreen(new GuiCustomChat());
            }
            if (!(mc.currentScreen instanceof GuiCustomChat)) {
                CustomChat.getInstance().renderHud();
            }
        }

        if (event instanceof TickEvent) {
            if (customChat.isToggled() && mc.currentScreen == null) {

                // Command key
                int cmdKey = mc.gameSettings.keyBindCommand.getKeyCode();
                if (cmdKey != 0 && Keyboard.isKeyDown(cmdKey)) {
                    if (!wasCommandDown) {
                        mc.gameSettings.keyBindCommand.setPressTime(0);
                        mc.displayGuiScreen(new GuiCustomChat("/"));
                        wasCommandDown = true;
                    }
                } else {
                    wasCommandDown = false;
                }

                // Chat key
                if (mc.currentScreen == null) {
                    int chatKey = mc.gameSettings.keyBindChat.getKeyCode();
                    if (chatKey != 0 && Keyboard.isKeyDown(chatKey)) {
                        if (!wasChatDown) {
                            mc.gameSettings.keyBindChat.setPressTime(0);
                            mc.displayGuiScreen(new GuiCustomChat(""));
                            wasChatDown = true;
                        }
                    } else {
                        wasChatDown = false;
                    }
                }

                // Dot key (command prefix shortcut)
                if (mc.currentScreen == null) {
                    if (Keyboard.isKeyDown(Keyboard.KEY_PERIOD)) {
                        if (!wasDotDown) {
                            mc.displayGuiScreen(new GuiCustomChat(commandPrefix.getValue()));
                            wasDotDown = true;
                        }
                    } else {
                        wasDotDown = false;
                    }
                }

            } else {
                wasCommandDown = false;
                wasChatDown    = false;
                wasDotDown     = false;
            }

            // toggle CustomChat
            if (customChat.isToggled() != lastCustomChat) {
                lastCustomChat = customChat.isToggled();
                if (customChat.isToggled()) mc.ingameGUI.getChatGUI().clearChatMessages();
            }
        }

        // Восстановить MovementInput если не в кастомном чате
        if (!(mc.currentScreen instanceof GuiCustomChat)) {
            if (mc.thePlayer != null && mc.thePlayer.movementInput != null
                    && mc.thePlayer.movementInput.getClass() == MovementInput.class) {
                mc.thePlayer.movementInput = new net.minecraft.util.MovementInputFromOptions(mc.gameSettings);
            }
        }

        // Перехват S02 пакета
        if (event instanceof PacketEvent pe) {
            if (!(pe.getPacket() instanceof S02PacketChat packet)) return;
            if (!customChat.isToggled()) return;
            if (packet.getType() == 2) return;

            pe.cancel();
            CustomChat.getInstance().addMessage(packet.getChatComponent(), packet.getType());
        }
    }
}