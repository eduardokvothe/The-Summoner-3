package com.thesummoner.command;

import com.mojang.brigadier.CommandDispatcher;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SalamanderEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class SummonerCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("summoner")
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            player.sendSystemMessage(Component.literal("§6=== Grimório do Invocador ==="));
                            player.sendSystemMessage(Component.literal(
                                    "§dNível de Plenitude (Fulfilment): §f" + profile.getUsedFulfilment() + " / " + profile.getFulfilmentLevel()
                            ));
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.literal("§7Demônio Vinculado: §cNenhum"));
                            } else {
                                player.sendSystemMessage(Component.literal(
                                        "§6Demônio: §f" + profile.getDemonName() + " §7(Salamandra - Classe " + profile.getDemonClass() + ")"
                                ));
                                player.sendSystemMessage(Component.literal(
                                        "§bMana: §f" + profile.getMana() + "/" + profile.getMaxMana()
                                                + " §8| §aSaúde: §f" + String.format("%.1f/%.1f", profile.getDemonHealth(), profile.getDemonMaxHealth())
                                                + " §8| §eEstado: §f" + (profile.isInfused() ? "Infuso" : "Invocado")
                                ));
                            }
                            return 1;
                        }))
                .then(Commands.literal("release")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.literal("§cVocê não possui nenhum demônio vinculado."));
                                return 0;
                            }
                            if (profile.getActiveDemonEntityUuid() != null && player.level() instanceof ServerLevel serverLevel) {
                                Entity e = serverLevel.getEntity(profile.getActiveDemonEntityUuid());
                                if (e instanceof SalamanderEntity demon) {
                                    demon.discard();
                                }
                            }
                            String oldName = profile.getDemonName();
                            profile.releaseDemon();
                            SummonerDataManager.saveProfile(player.getUUID());
                            player.sendSystemMessage(Component.literal("§eVocê dissolveu seu vínculo e libertou §6" + oldName + " §ede volta ao Éter."));
                            return 1;
                        }))
        );
    }
}
