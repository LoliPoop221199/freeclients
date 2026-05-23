package fuguriprivatecoding.autotoolrecode.command.impl;

import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.deeplearn.data.TrainingData;
import fuguriprivatecoding.autotoolrecode.deeplearn.models.MinaraiModel;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.module.impl.combat.KillAura;
import fuguriprivatecoding.autotoolrecode.module.impl.misc.ModelTrainer;

import java.io.File;
import java.util.List;

public class CommandModel extends Command {

    public CommandModel() {
        super("Model", "/model create <name>", "model");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            addMessage("Not enough arguments!");
            super.usage();
            return;
        }

        if (args.length == 3 && args[1].equalsIgnoreCase("create")) {
            String modelName = args[2];

            ModelTrainer trainer = (ModelTrainer) Modules.getModule(ModelTrainer.class);
            if (trainer == null) {
                addMessage("ModelTrainer module not found!");
                return;
            }

            List<TrainingData> samples = TrainingData.parse(new File[]{ trainer.getFolder() });

            if (samples.isEmpty()) {
                addMessage("Not enough samples!");
                return;
            }

            float[][] featuresArray = new float[samples.size()][6];
            float[][] labelsArray = new float[samples.size()][2];

            for (int i = 0; i < samples.size(); ++i) {
                featuresArray[i] = samples.get(i).getAsInput();
                labelsArray[i] = samples.get(i).getAsOutput();
            }

            MinaraiModel model = new MinaraiModel(modelName);

            addMessage("Training model " + modelName + " has started. Please wait...");

            new Thread(() -> {
                long currentMS = System.currentTimeMillis();

                model.train(featuresArray, labelsArray);

                // Создаем/получаем папку моделей в корне директории клиента
                File modelsDir = new File(Client.CLIENT_DIR, "models");
                if (!modelsDir.exists()) {
                    modelsDir.mkdirs();
                }

                model.save(modelsDir.toPath(), model.getName());

                File savedFile = new File(modelsDir, model.getName() + "-0000");
                File renamedFile = new File(modelsDir, model.getName());

                if (savedFile.exists()) {
                    savedFile.renameTo(renamedFile);
                }

                KillAura killAura = (KillAura) Modules.getModule(KillAura.class);
                if (killAura != null) {
                    killAura.updateModels();
                }

                double seconds = (System.currentTimeMillis() - currentMS) / 1000.0;
                addMessage("Created model " + modelName + " in " + String.format("%.2f", seconds) + " s.");
            }).start();

        } else {
            addMessage("Unknown arguments!");
            super.usage();
        }
    }
}