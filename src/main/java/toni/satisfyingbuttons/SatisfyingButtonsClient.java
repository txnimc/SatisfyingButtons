package toni.satisfyingbuttons;

import toni.satisfyingbuttons.foundation.config.AllConfigs;

/** Client-only setup, called by each loader's client entry after {@link SatisfyingButtons#init}. Never runs on a dedicated server. */
public final class SatisfyingButtonsClient {
    private SatisfyingButtonsClient() {
    }

    public static void init() {
        AllConfigs.register();
        SatisfyingButtons.LOG.info("{} client ready", SatisfyingButtons.NAME);
    }
}
