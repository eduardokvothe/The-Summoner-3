package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.entity.SalamanderEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {

    public static final Identifier SALAMANDER_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "salamander");

    public static final ResourceKey<EntityType<?>> SALAMANDER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, SALAMANDER_ID);

    public static final EntityType<SalamanderEntity> SALAMANDER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            SALAMANDER_ID,
            EntityType.Builder.of(SalamanderEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.65F)
                    .fireImmune()
                    .build(SALAMANDER_KEY)
    );

    public static final Identifier IMP_DEMON_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "imp_demon");

    public static final ResourceKey<EntityType<?>> IMP_DEMON_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, IMP_DEMON_ID);

    public static final EntityType<SalamanderEntity> IMP_DEMON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            IMP_DEMON_ID,
            EntityType.Builder.of(SalamanderEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.65F)
                    .fireImmune()
                    .build(IMP_DEMON_KEY)
    );

    public static void registerEntities() {
        FabricDefaultAttributeRegistry.register(SALAMANDER, SalamanderEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(IMP_DEMON, SalamanderEntity.createAttributes());
    }
}
