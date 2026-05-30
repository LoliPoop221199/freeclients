package fuguriprivatecoding.autotoolrecode.event.events.render;

import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.screens.Screen;

@Getter @Setter @AllArgsConstructor
public class ScreenEvent extends Event {
    Screen screen;
}
