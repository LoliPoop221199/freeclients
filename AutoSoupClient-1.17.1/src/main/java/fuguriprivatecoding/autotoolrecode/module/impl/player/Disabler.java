package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;

/**
 * Disabler — Lite 1.17.1 port.
 *
 * The original 1.8.9 Disabler exploited specific anticheats (Matrix, Polar, NCP)
 * by abusing C0F transactions, C03 player packets, and S08 server pos-look —
 * none of which exist in 1.17.1 with the same semantics.
 *
 * This 1.17.1 version exposes a Custom mode that cancels selected packets
 * client-side. It is intentionally minimal — extend per server requirements.
 */
@ModuleInfo(name = "Disabler", category = Category.PLAYER, description = "Минималистичный отключатель проверок (Custom).")
public class Disabler extends Module {

    final Mode mode = new Mode("Mode", this).addModes("Custom").setMode("Custom");

    final CheckBox cancelDigging = new CheckBox("CancelDigging", this, false);
    final CheckBox cancelSwing   = new CheckBox("CancelSwing", this, false);

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof PacketEvent e)) return;

        if (cancelDigging.isToggled() && e.getPacket() instanceof ServerboundPlayerActionPacket act) {
            ServerboundPlayerActionPacket.Action a = act.getAction();
            if (a == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
             || a == ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK) {
                e.cancel();
            }
        }

        if (cancelSwing.isToggled() && e.getPacket() instanceof ServerboundSwingPacket) {
            e.cancel();
        }
    }
}
