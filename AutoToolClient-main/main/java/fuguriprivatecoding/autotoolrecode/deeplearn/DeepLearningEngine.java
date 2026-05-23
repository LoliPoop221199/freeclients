//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package fuguriprivatecoding.autotoolrecode.deeplearn;

import ai.djl.engine.Engine;
import fuguriprivatecoding.autotoolrecode.Client;
import java.io.File;

public class DeepLearningEngine {

    public void init() {
        File cacheDir = new File(Client.CLIENT_DIR + "/djlCache");
        System.setProperty("DJL_CACHE_DIR", cacheDir.getAbsolutePath());
        System.setProperty("ENGINE_CACHE_DIR", cacheDir.getAbsolutePath());
        System.setProperty("OPT_OUT_TRACKING", "true");
        Engine.getInstance();
    }
}
