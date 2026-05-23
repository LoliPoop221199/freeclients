package fuguriprivatecoding.autotoolrecode.module.impl.misc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.deeplearn.data.TrainingData;
import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.AttackEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import fuguriprivatecoding.autotoolrecode.utils.client.ClientUtils;
import fuguriprivatecoding.autotoolrecode.utils.math.RandomUtils;
import fuguriprivatecoding.autotoolrecode.utils.player.distance.DistanceUtils;
import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.RotUtils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Generated;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.util.vector.Vector2f;

@ModuleInfo(
        name = "ModelTrainer",
        category = Category.MISC
)
public class ModelTrainer extends Module {
    Mode modeTrainer = new Mode("Mode", this)
            .addModes("Osu", "Combat");
    FloatSetting distanceToTarget = new FloatSetting("DistanceToTarget", this, () -> this.modeTrainer.getMode().equalsIgnoreCase("Combat"), 6.0F, 12.0F, 10.0F, 1.0F);
    private final String name = "modelSamples";
    private final List<TrainingData> packets = new ArrayList();
    private final File folder;
    private final DateFormat dateFormat;
    private int fightTicks;
    private EntityLivingBase slime;
    private EntityLivingBase target;
    private float prevYaw;
    private float prevPitch;
    private float prevPrevYaw;
    private float prevPrevPitch;

    public ModelTrainer() {
        this.folder = new File(Client.CLIENT_DIR, "modelSamples");
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        if (!this.folder.exists()) {
            this.folder.mkdirs();
        }

    }

    public void onEnable() {
        this.packets.clear();
        if (this.modeTrainer.getMode().equalsIgnoreCase("Osu")) {
            this.slime = this.spawn();
        }

    }

    public void onDisable() {
        if (this.modeTrainer.getMode().equalsIgnoreCase("Osu")) {
            mc.theWorld.removeEntity(this.slime);
            this.slime = null;
        }

        if (this.packets.isEmpty()) {
            ClientUtils.chatLog("No packets recorder");
        } else {
            String baseName = this.dateFormat.format(new Date());
            File file = new File(this.folder, baseName + ".json");

            for(int idx = 0; file.exists(); file = new File(this.folder, baseName + idx + ".json")) {
            }

            Gson gson = (new GsonBuilder()).setPrettyPrinting().create();

            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter(file));
                writer.write(gson.toJson(this.packets));
                writer.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void onEvent(Event event) {
        switch (this.modeTrainer.getMode()) {
            case "Osu":
                if (event instanceof AttackEvent e) {
                    if (e.getHittingEntity() == this.slime) {
                        e.cancel();
                        ClientUtils.chatLog("Recorded: " + this.packets.size() + " samples.");
                        mc.theWorld.removeEntity(this.slime);
                        this.slime = this.spawn();
                    }
                }

                if (event instanceof TickEvent && this.slime != null) {
                    float yaw = MathHelper.wrapDegree(mc.thePlayer.rotationYaw);
                    float pitch = MathHelper.wrapDegree(mc.thePlayer.rotationPitch);
                    Rot next = new Rot(yaw, pitch);
                    Rot current = new Rot(this.prevYaw, this.prevPitch);
                    Rot prev = new Rot(this.prevPrevYaw, this.prevPrevPitch);
                    float distance = (float)mc.thePlayer.getDistanceSqToEntity(this.slime);
                    Rot deltaRot = RotUtils.getDelta(current, next);
                    this.packets.add(new TrainingData(
                            current.getVec3d(),
                            prev.getVec3d(),
                            RotUtils.getRotationToPoint(new Vec3(this.slime.posX, this.slime.posY + (double)(this.slime.height / 2.0F), this.slime.posZ)).getVec3d(),
                            new Vector2f(deltaRot.getYaw(), deltaRot.getPitch()),
                            mc.thePlayer.getPositionVector().subtract(mc.thePlayer.getPrevPositionVector()),
                            this.slime.getPositionVector().subtract(this.slime.getPrevPositionVector()),
                            distance,
                            this.slime.hurtTime,
                            this.slime.getAge()
                    ));
                }
                break;
            case "Combat":
                if (event instanceof TickEvent) {
                    this.target = null;
                    double bestDistance = Double.MAX_VALUE;

                    for(EntityPlayer playerEntity : mc.theWorld.playerEntities) {
                        double distance = DistanceUtils.getDistance(playerEntity);
                        if (!(distance > (double)this.distanceToTarget.getValue()) && distance < bestDistance) {
                            this.target = playerEntity;
                            bestDistance = distance;
                        }
                    }
                }

                if (this.target == null || this.target.hurtResistantTime == 0) {
                    this.fightTicks = 0;
                    return;
                }

                if (event instanceof TickEvent) {
                    float yaw = MathHelper.wrapDegree(mc.thePlayer.rotationYaw);
                    float pitch = MathHelper.wrapDegree(mc.thePlayer.rotationPitch);
                    Rot next = new Rot(yaw, pitch);
                    Rot current = new Rot(this.prevYaw, this.prevPitch);
                    Rot prev = new Rot(this.prevPrevYaw, this.prevPrevPitch);
                    float distance = (float)mc.thePlayer.getDistanceSqToEntity(this.target);
                    Rot deltaRot = RotUtils.getDelta(current, next);
                    this.packets.add(new TrainingData(
                            current.getVec3d(),
                            prev.getVec3d(),
                            RotUtils.getRotationToPoint(RotUtils.getBestHitVec(this.target)).getVec3d(),
                            new Vector2f(deltaRot.getYaw(), deltaRot.getPitch()),
                            mc.thePlayer.getPositionVector().subtract(mc.thePlayer.getPrevPositionVector()),
                            this.target.getPositionVector().subtract(this.target.getPrevPositionVector()),
                            distance,
                            this.target.hurtTime,
                            ++this.fightTicks
                    ));
                    this.prevPrevYaw = this.prevYaw;
                    this.prevPrevPitch = this.prevPitch;
                    this.prevYaw = yaw;
                    this.prevPitch = pitch;
                }
        }

    }

    private EntityLivingBase spawn() {
        EntitySlime slime = new EntitySlime(mc.theWorld);
        double distance = (double)2.0F + RandomUtils.nextDouble((double)0.0F, 0.9);
        Vec3 direction = (new Rot(mc.thePlayer.rotationYaw + RandomUtils.nextFloat(-60.0F, 60.0F), RandomUtils.nextFloat(-35.0F, 35.0F))).getVec3d().multiple(distance);
        Vec3 pos = mc.thePlayer.getPositionEyes(1.0F).add(direction);
        slime.setPosition(pos);
        slime.setEntityBoundingBox((new AxisAlignedBB(slime.getPositionVector(), slime.getPositionVector())).expand((double)0.25F, (double)0.25F, (double)0.25F).offset((double)0.0F, (double)0.25F, (double)0.0F));
        mc.theWorld.addEntityToWorld(slime.getEntityId(), slime);
        mc.theWorld.playSound(pos.xCoord, pos.yCoord, pos.zCoord, "random.orb", 1.0F, 1.0F, false);
        return slime;
    }

    @Generated
    public File getFolder() {
        return this.folder;
    }
}
