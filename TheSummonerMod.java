package com.thesummoner;

import com.thesummoner.command.SummonerCommand;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheSummonerMod implements ModInitializer {

    public static final String MOD_ID = "the_summoner";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        ModEntities.registerEntities();
        ModItems.registerItems();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SummonerCommand.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(SummonerDataManager::loadServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SummonerDataManager.saveAll());

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
            if (profile.hasDemon() && !profile.isInfused()) {
                for (ServerLevel level : server.getAllLevels()) {
                    if (profile.getActiveDemonEntityUuid() != null) {
                        Entity entity = level.getEntity(profile.getActiveDemonEntityUuid());
                        if (entity instanceof SalamanderEntity demon) {
                            profile.setDemonHealth(demon.getHealth());
                            demon.discard();
                        }
                    }
                }
                profile.setInfused(true);
                profile.setActiveDemonEntityUuid(null);
            }
            SummonerDataManager.saveProfile(player.getUUID());
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 20 != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                if (!profile.hasDemon()) {
                    continue;
                }

                int maxMana = profile.getMaxMana();
                if (profile.getMana() < maxMana) {
                    int regen = profile.isInfused() ? 3 : 2;
                    profile.setMana(Math.min(maxMana, profile.getMana() + regen));
                }

                if (profile.isInfused() && profile.getDemonHealth() < profile.getDemonMaxHealth()) {
                    profile.setDemonHealth(Math.min(profile.getDemonMaxHealth(), profile.getDemonHealth() + 1.5F));
                }

                if (!profile.isInfused() && profile.getActiveDemonEntityUuid() != null) {
                    Entity active = ((ServerLevel) player.level()).getEntity(profile.getActiveDemonEntityUuid());
                    if (active instanceof SalamanderEntity demon && demon.isAlive()) {
                        profile.setDemonHealth(demon.getHealth());
                    }
                }

                if (ModItems.isSummonerItem(player.getMainHandItem()) || ModItems.isSummonerItem(player.getOffhandItem())) {
                    String status = profile.isInfused() ? "Infuso (Descansando)" : "Invocado";
                    String hud = String.format(
                            "§bMana: %d/%d §8| §dPlenitude: %d/%d §8| §6%s: §f%.0f/%.0f HP §7[%s]",
                            profile.getMana(),
                            profile.getMaxMana(),
                            profile.getUsedFulfilment(),
                            profile.getFulfilmentLevel(),
                            profile.getDemonName(),
                            profile.getDemonHealth(),
                            profile.getDemonMaxHealth(),
                            status
                    );
                    player.sendOverlayMessage(Component.literal(hud));
                }
            }
        });

        LOGGER.info("The Summoner v0.2.1 (The Novice Edition) inicializado com sucesso!");
    }
}
