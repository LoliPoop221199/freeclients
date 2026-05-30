package fuguriprivatecoding.autotoolrecode.utils.math;

import java.util.Random;

public class RandomUtils {
    public static final Random random = new Random();

    public static double nextGaussian(double stdDev, double scale) {
        return random.nextGaussian() * stdDev * scale;
    }

    public static float nextFloat(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }
}
