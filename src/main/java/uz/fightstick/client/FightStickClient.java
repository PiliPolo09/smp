package uz.fightstick.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import uz.fightstick.FightStickMod;

public class FightStickClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(FightStickMod.BOT, BotRenderer::new);
    }
}
