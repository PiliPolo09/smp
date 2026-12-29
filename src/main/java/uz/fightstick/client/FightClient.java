package uz.fightstick.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import uz.fightstick.FightMod;

public class FightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(FightMod.BOT, BotRenderer::new);
    }
}
