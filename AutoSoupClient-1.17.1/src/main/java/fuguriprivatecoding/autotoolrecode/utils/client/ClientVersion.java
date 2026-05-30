package fuguriprivatecoding.autotoolrecode.utils.client;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ClientVersion {
    int major, minor, patch;

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
