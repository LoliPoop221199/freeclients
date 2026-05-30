package fuguriprivatecoding.autotoolrecode.setting;

import com.google.gson.JsonObject;

import java.util.function.BooleanSupplier;

public interface ISetting {
    String getName();
    void setVisible(boolean visible);
    void setVisible(BooleanSupplier visible);
    boolean isVisible();
    JsonObject getObject();
    void setObject(JsonObject object);
}
