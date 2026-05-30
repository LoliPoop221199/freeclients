package fuguriprivatecoding.autotoolrecode.utils.packet;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.network.protocol.Packet;

public class PacketUtils implements Imports {
    public static void sendPacket(Packet<?> packet) {
        if (mc.player != null && mc.player.connection != null) {
            mc.player.connection.send(packet);
        }
    }
}
