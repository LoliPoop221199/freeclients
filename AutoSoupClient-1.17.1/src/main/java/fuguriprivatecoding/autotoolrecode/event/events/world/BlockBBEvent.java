package fuguriprivatecoding.autotoolrecode.event.events.world;

import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

@Getter @Setter @AllArgsConstructor
public class BlockBBEvent extends Event {
    BlockPos blockPos;
    AABB boundingBox;
}
