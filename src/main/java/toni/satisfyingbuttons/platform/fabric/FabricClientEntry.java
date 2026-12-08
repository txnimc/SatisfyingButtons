package toni.satisfyingbuttons.platform.fabric;

//? fabric {
import toni.satisfyingbuttons.SatisfyingButtonsClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SatisfyingButtonsClient.init();
    }
}
//?}
