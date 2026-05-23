package fuguriprivatecoding.autotoolrecode.utils.orangeclient.chat;


import net.minecraft.util.IChatComponent;

public class ChatLine {
    public final IChatComponent component;
    public final byte type;
    public final int id;
    public final long timestamp;
    public float fadeProgress = 1.0f;
    public float slideProgress = 0.0f;
    public float animatedY = 0.0f;
    public boolean initializedY = false;
    public String formattedText;

    public ChatLine(IChatComponent component, byte type, int id) {
        this.component = component;
        this.type = type;
        this.id = id;
        this.timestamp = System.currentTimeMillis();
        this.formattedText = component.getFormattedText();
    }
}
