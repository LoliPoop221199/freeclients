package fuguriprivatecoding.autotoolrecode.deeplearn.translators;

import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;

public class FloatArrayInAndOutTranslator implements Translator<float[], float[]> {
    public NDList processInput(TranslatorContext translatorContext, float[] floats) {
        return new NDList(new NDArray[]{translatorContext.getNDManager().create(floats)});
    }

    public float[] processOutput(TranslatorContext translatorContext, NDList ndList) {
        return ((NDArray)ndList.getFirst()).toFloatArray();
    }
}
