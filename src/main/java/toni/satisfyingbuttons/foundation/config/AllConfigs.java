package toni.satisfyingbuttons.foundation.config;

import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;
import toni.satisfyingbuttons.SatisfyingButtons;

/** config/satisfying_buttons-client.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CClient client;

    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(SatisfyingButtons.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
