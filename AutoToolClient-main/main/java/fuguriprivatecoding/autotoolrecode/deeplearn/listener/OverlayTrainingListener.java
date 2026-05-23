package fuguriprivatecoding.autotoolrecode.deeplearn.listener;

import ai.djl.training.Trainer;
import ai.djl.training.dataset.Batch;
import ai.djl.training.listener.TrainingListener;
import ai.djl.training.listener.TrainingListenerAdapter;
import fuguriprivatecoding.autotoolrecode.Client;
import java.util.List;

import fuguriprivatecoding.autotoolrecode.gui.console.ConsoleScreen;
import net.minecraft.util.EnumChatFormatting;

public class OverlayTrainingListener extends TrainingListenerAdapter {
    private int epoch;
    private final int maxEpoch;

    public OverlayTrainingListener(int maxEpoch) {
        this.maxEpoch = maxEpoch;
    }

    public void onEpoch(Trainer trainer) {
        ++this.epoch;
        super.onEpoch(trainer);
    }

    public void onTrainingBatch(Trainer trainer, TrainingListener.BatchData batchData) {
        this.reportBatchData(batchData);
        super.onTrainingBatch(trainer, batchData);
    }

    public void onValidationBatch(Trainer trainer, TrainingListener.BatchData batchData) {
        this.reportBatchData(batchData);
        super.onValidationBatch(trainer, batchData);
    }

    private void reportBatchData(TrainingListener.BatchData batchData) {
        Batch batch = batchData.getBatch();
        long progressCurrent = batch.getProgress();
        long progressTotal = batch.getProgressTotal();
        int progress = (int)((float)progressCurrent / (float)progressTotal * 100.0F);
        this.updateProgress(this.epoch, this.maxEpoch, progress);
    }

    private void updateProgress(int epoch, int maxEpoch, int progress) {
        String var10000 = this.getAnimatedSpinner();
        String newMessage = "§7[§2DJL§7] " + var10000 + " " + this.getFormattedEpoch(epoch, maxEpoch) + " - " + buildProgressBar(progress) + " " + this.getColoredPercentage(progress);
        List<String> history = ConsoleScreen.history;
        if (!history.isEmpty()) {
            String last = (String)history.getLast();
            if (last.contains("/") && last.contains("%") && last.contains("░") && last.contains("█")) {
                history.set(history.size() - 1, newMessage);
                return;
            }
        }

        history.add(newMessage);
    }

    private String getAnimatedSpinner() {
        String[] spinnerFrames = new String[]{"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
        int frame = (int)(System.currentTimeMillis() / 100L) % spinnerFrames.length;
        String var10000 = String.valueOf(EnumChatFormatting.AQUA);
        return var10000 + spinnerFrames[frame];
    }

    private String getFormattedEpoch(int epoch, int maxEpoch) {
        String var10000 = String.valueOf(EnumChatFormatting.GOLD);
        return var10000 + String.valueOf(epoch) + String.valueOf(EnumChatFormatting.DARK_GRAY) + "/" + String.valueOf(EnumChatFormatting.YELLOW) + maxEpoch;
    }

    private static String buildProgressBar(int progress) {
        int filled = progress * 25 / 100;
        int remaining = 25 - filled;
        EnumChatFormatting progressColor = progress < 30 ? EnumChatFormatting.RED : (progress < 70 ? EnumChatFormatting.YELLOW : EnumChatFormatting.GREEN);
        String filledChar = "░";
        String remainingChar = "░";
        String var10000 = String.valueOf(progressColor);
        return var10000 + filledChar.repeat(filled) + "█" + String.valueOf(EnumChatFormatting.DARK_GRAY) + remainingChar.repeat(remaining);
    }

    private String getColoredPercentage(int progress) {
        EnumChatFormatting color = progress < 30 ? EnumChatFormatting.RED : (progress < 70 ? EnumChatFormatting.YELLOW : EnumChatFormatting.GREEN);
        String var10000 = color.toString();
        return var10000 + progress + "%";
    }
}
