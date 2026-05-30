package fuguriprivatecoding.autotoolrecode.utils;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;

public class Utils implements Imports {
    public static boolean isWorldLoaded() {
        return mc.player != null && mc.level != null;
    }
}
