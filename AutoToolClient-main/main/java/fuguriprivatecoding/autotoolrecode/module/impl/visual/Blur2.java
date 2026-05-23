package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import lombok.Getter;

@ModuleInfo(name = "Blur2", category = Category.VISUAL, description = "Размытие экрана.")
public class Blur2 extends Module {
    public final Mode blurType = new Mode("Type", this)
            .addModes("Kawase", "Gaussian", "Mipmap")
            .setMode("Cancel");

    @Getter
    private static Blur2 instance;

    public Blur2() {
        instance = this;
    }
}
