package fuguriprivatecoding.autotoolrecode.deeplearn.models;

import ai.djl.MalformedModelException;
import ai.djl.Model;
import ai.djl.inference.Predictor;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.Shape;
import ai.djl.nn.Activation;
import ai.djl.nn.Block;
import ai.djl.nn.Blocks;
import ai.djl.nn.SequentialBlock;
import ai.djl.nn.core.Linear;
import ai.djl.nn.norm.BatchNorm;
import ai.djl.training.DefaultTrainingConfig;
import ai.djl.training.EasyTrain;
import ai.djl.training.Trainer;
import ai.djl.training.dataset.ArrayDataset;
import ai.djl.training.dataset.Dataset;
import ai.djl.training.initializer.XavierInitializer;
import ai.djl.training.listener.LoggingTrainingListener;
import ai.djl.training.listener.TrainingListener;
import ai.djl.training.loss.Loss;
import ai.djl.training.optimizer.Adam;
import ai.djl.training.tracker.Tracker;
import ai.djl.translate.TranslateException;
import ai.djl.translate.Translator;
import fuguriprivatecoding.autotoolrecode.deeplearn.listener.OverlayTrainingListener;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import lombok.Generated;
import org.apache.commons.lang3.Validate;

public class ModelWrapper<I, O> implements Closeable {
    private String name;
    private Model model;
    private Predictor<I, O> predictor;

    public ModelWrapper(String name, Translator<I, O> translator, long outputs) {
        this.name = name;
        this.model = Model.newInstance(name);
        this.model.setBlock(this.createMlpBlock(outputs));
        this.predictor = this.model.newPredictor(translator);
    }

    public O predict(I input) throws TranslateException {
        return (O)this.predictor.predict(input);
    }

    public void train(float[][] features, float[][] labels) {
        Validate.isTrue(features.length == labels.length, "Features and labels must have the same size", new Object[0]);
        Validate.isTrue(features.length != 0, "Features and labels must not be empty", new Object[0]);
        long inputs = (long)features[0].length;
        DefaultTrainingConfig config = (new DefaultTrainingConfig(Loss.l2Loss())).optInitializer(new XavierInitializer(), "weight").optOptimizer(Adam.builder().optLearningRateTracker(Tracker.fixed(0.001F)).build()).addTrainingListeners(new TrainingListener[]{new LoggingTrainingListener(), new OverlayTrainingListener(100)});
        Trainer trainer = this.model.newTrainer(config);
        NDManager manager = NDManager.newBaseManager();
        ArrayDataset trainingSet = ((ArrayDataset.Builder)(new ArrayDataset.Builder()).setData(new NDArray[]{manager.create(features)}).optLabels(new NDArray[]{manager.create(labels)}).setSampling(32, true)).build();
        trainer.initialize(new Shape[]{new Shape(new long[]{32L, inputs})});

        try {
            EasyTrain.fit(trainer, 100, trainingSet, (Dataset)null);
        } catch (TranslateException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void load(InputStream is) {
        try {
            this.model.load(is);
        } catch (MalformedModelException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void load(Path path) {
        try {
            this.model.load(path);
        } catch (MalformedModelException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void save(Path path, String name) {
        try {
            this.model.save(path, name);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        this.predictor.close();
        this.model.close();
    }

    private Block createMlpBlock(long outputs) {
        return (new SequentialBlock()).add(Linear.builder().setUnits(128L).build()).add(Blocks.batchFlattenBlock()).add(BatchNorm.builder().build()).add(Activation.reluBlock()).add(Linear.builder().setUnits(64L).build()).add(Blocks.batchFlattenBlock()).add(BatchNorm.builder().build()).add(Activation.reluBlock()).add(Linear.builder().setUnits(32L).build()).add(Blocks.batchFlattenBlock()).add(BatchNorm.builder().build()).add(Activation.reluBlock()).add(Linear.builder().setUnits(outputs).build());
    }

    @Generated
    public String getName() {
        return this.name;
    }
}
