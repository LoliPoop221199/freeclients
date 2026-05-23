//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package fuguriprivatecoding.autotoolrecode.deeplearn.rotation;

import ai.djl.translate.TranslateException;
import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.deeplearn.data.TrainingData;
import fuguriprivatecoding.autotoolrecode.deeplearn.models.MinaraiModel;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.RotUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

import fuguriprivatecoding.autotoolrecode.utils.value.Constants;
import lombok.Generated;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.util.vector.Vector2f;

public final class AIRotationSmooth implements Imports {
    public static String currentModelName = "";
    static MinaraiModel model;
    static Vec3 prevVec;
    static Rot prevRotation;

    public static Rot compute(Rot startsFrom, Rot targetRot, EntityLivingBase target, float yawMultiplier, float pitchMultiplier, boolean correct, float yawCorrectSpeed, float pitchCorrectSpeed) {
        Vec3 currentVec = mc.thePlayer.getLookVec();
        Vec3 targetVec = mc.thePlayer.getVectorForRotation(targetRot.getPitch(), targetRot.getYaw());
        Rot correctRot = RotUtils.getDelta(startsFrom, targetRot);
        TrainingData input = new TrainingData(currentVec, prevVec, targetVec, new Vector2f(startsFrom.getYaw() - prevRotation.getYaw(), startsFrom.getPitch() - prevRotation.getPitch()), mc.thePlayer.getPositionVector().subtract(mc.thePlayer.getPrevPositionVector()), target.getPositionVector().subtract(target.getPrevPositionVector()), mc.thePlayer.getDistanceToEntity(target), target.hurtTime, 0);
        prevVec = currentVec;
        prevRotation = startsFrom;

        try {
            float[] output = (float[])model.predict(input.getAsInput());
            float yawOutputDelta = output[0];
            float pitchOutputDelta = output[1];
            yawOutputDelta *= yawMultiplier;
            pitchOutputDelta *= pitchMultiplier;
            correctRot.setYaw(MathHelper.clamp(correctRot.getYaw(), -yawCorrectSpeed, yawCorrectSpeed));
            correctRot.setPitch(MathHelper.clamp(correctRot.getPitch(), -pitchCorrectSpeed, pitchCorrectSpeed));
            if (!correct) {
                correctRot = Constants.ROT_ZERO;
            }

            return startsFrom.plus(new Rot(yawOutputDelta, pitchOutputDelta)).plus(correctRot);
        } catch (TranslateException e) {
            e.printStackTrace(System.out);
            return startsFrom;
        }
    }

    public static void changeModel(String modelName) {
        currentModelName = modelName;
        model = new MinaraiModel(modelName + ".params");

        try {
            InputStream inputStream = new FileInputStream(new File(Client.CLIENT_DIR, modelName + ".params"));
            model.load(inputStream);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Generated
    private AIRotationSmooth() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    static {
        prevVec = Vec3.ZERO;
        prevRotation = Constants.ROT_ZERO;
    }
}
