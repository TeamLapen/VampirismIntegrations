package de.teamlapen.vampirism_integrations.jade;

import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
import de.teamlapen.faction.common.world.blocks.TotemTopBlock;
import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.world.blockentity.AlchemyTableBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodGrinderBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodSieveBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.PedestalBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.VaporStillBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.FogDiffuserBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.GarlicDiffuserBlockEntity;
import de.teamlapen.vampirism.common.world.blocks.*;
import de.teamlapen.vampirism.common.world.blocks.diffuser.FogDiffuserBlock;
import de.teamlapen.vampirism.common.world.blocks.diffuser.GarlicDiffuserBlock;
import de.teamlapen.vampirism_integrations.jade.provider.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.view.HideThingsExtensionProvider;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    public static final Identifier ENTITY_BLOOD = VIdentifier.mod("entity_blood");
    public static final Identifier GARLIC_BEACON = VIdentifier.mod( "garlic_beacon");
    public static final Identifier PLAYER_FACTION = VIdentifier.mod( "player_faction");
    public static final Identifier TOTEM = VIdentifier.mod( "totem");
    public static final Identifier PEDESTAL_CHARGING = VIdentifier.mod( "pedestal_charging");
    public static final Identifier POTION_TABLE = VIdentifier.mod( "potion_table");
    public static final Identifier ALCHEMY_TABLE = VIdentifier.mod( "alchemy_table");
    public static final Identifier WEAPON_TABLE = VIdentifier.mod( "weapon_table");
    public static final Identifier RESEARCH_TABLE = VIdentifier.mod( "research_table");
    public static final Identifier ALTAR_OF_INSPIRATION = VIdentifier.mod( "altar_of_inspiration");
    public static final Identifier ALTAR_OF_INFUSION = VIdentifier.mod( "altar_of_infusion");
    public static final Identifier ALTAR_PILLAR = VIdentifier.mod( "altar_pillar");
    public static final Identifier ENTITY_FACTION = VIdentifier.mod("entity_faction");
    public static final Identifier BLOOD_GRINDER = VIdentifier.mod("blood_grinder");
    public static final Identifier BLOOD_SIEVE = VIdentifier.mod("blood_sieve");
    public static final Identifier FOG_DIFFUSER = VIdentifier.mod("fog_diffuser");


    public static final Identifier ENTITY_BLOOD_MAX_FOR_RENDER = VIdentifier.mod( "entity_blood.max_for_render");
    public static final Identifier ENTITY_BLOOD_ICONS_PER_LINE = VIdentifier.mod( "entity_blood.icon_per_line");
    public static final Identifier ENTITY_BLOOD_SHOW_FRACTION = VIdentifier.mod( "entity_blood.show_fraction");
    public static final Identifier PLAYER_FACTION_LORD_LEVEL_NUMBER = VIdentifier.mod( "player_faction.lord_level_number");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(GarlicDiffuserProvider.INSTANCE, GarlicDiffuserBlockEntity.class);
        registration.registerBlockDataProvider(FogDiffuserProvider.INSTANCE, FogDiffuserBlockEntity.class);
        registration.registerBlockDataProvider(TotemProvider.INSTANCE, TotemBlockEntity.class);
        registration.registerBlockDataProvider(PedestalProvider.INSTANCE, PedestalBlockEntity.class);
        registration.registerBlockDataProvider(AlchemyTableProvider.INSTANCE, AlchemyTableBlockEntity.class);
        registration.registerBlockDataProvider(PotionTableProvider.INSTANCE, VaporStillBlockEntity.class);
        registration.registerEntityDataProvider(PlayerFactionProvider.INSTANCE, Player.class);
        registration.registerBlockDataProvider(BloodGrinderProvider.INSTANCE, BloodGrinderBlockEntity.class);
        registration.registerBlockDataProvider(BloodSieveProvider.INSTANCE, BloodSieveBlockEntity.class);
        // the lava level is already shown as bucket icons by WeaponTableProvider
        registration.registerFluidStorage(HideThingsExtensionProvider.instance(), WeaponTableBlock.class);
        // the filter is already shown as a durability percentage by BloodGrinderProvider
        registration.registerItemStorage(HideThingsExtensionProvider.instance(), BloodGrinderBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addConfig(ENTITY_BLOOD_MAX_FOR_RENDER, 40, 0,100,false);
        registration.addConfig(ENTITY_BLOOD_ICONS_PER_LINE, 10, 5,300,false);
        registration.addConfig(ENTITY_BLOOD_SHOW_FRACTION, false);
        registration.addConfig(PLAYER_FACTION_LORD_LEVEL_NUMBER, false);
        registration.registerEntityComponent(EntityBloodProvider.INSTANCE, PathfinderMob.class);
        registration.registerEntityComponent(PlayerFactionProvider.Client.INSTANCE, Player.class);
        registration.registerEntityComponent(EntityFactionProvider.INSTANCE, PathfinderMob.class);
        registration.registerBlockComponent(GarlicDiffuserProvider.Client.INSTANCE, GarlicDiffuserBlock.class);
        registration.registerBlockComponent(FogDiffuserProvider.Client.INSTANCE, FogDiffuserBlock.class);
        registration.registerBlockComponent(TotemProvider.Client.INSTANCE, TotemTopBlock.class);
        registration.registerBlockComponent(PedestalProvider.Client.INSTANCE, PedestalBlock.class);
        registration.registerBlockComponent(AlchemyTableProvider.Client.INSTANCE, AlchemyTableBlock.class);
        registration.registerBlockComponent(PotionTableProvider.Client.INSTANCE, VaporStillBlock.class);
        registration.registerBlockComponent(WeaponTableProvider.INSTANCE, WeaponTableBlock.class);
        registration.registerBlockComponent(AltarOfInspirationProvider.INSTANCE, AltarInspirationBlock.class);
        registration.registerBlockComponent(AltarOfInfusionProvider.INSTANCE, AltarInfusionBlock.class);
        registration.registerBlockComponent(ResearchTableProvider.INSTANCE, HunterTableBlock.class);
        registration.registerBlockComponent(AltarPillarProvider.INSTANCE, AltarPillarBlock.class);
        registration.registerBlockComponent(BloodGrinderProvider.Client.INSTANCE, BloodGrinderBlock.class);
        registration.registerBlockComponent(BloodSieveProvider.Client.INSTANCE, BloodSieveBlock.class);
        registration.markAsClientFeature(ENTITY_BLOOD_MAX_FOR_RENDER);
        registration.markAsClientFeature(ENTITY_BLOOD_ICONS_PER_LINE);
        registration.markAsClientFeature(ENTITY_BLOOD_SHOW_FRACTION);
        registration.markAsClientFeature(PLAYER_FACTION_LORD_LEVEL_NUMBER);
        registration.markAsClientFeature(ENTITY_BLOOD);
        registration.markAsClientFeature(WEAPON_TABLE);
        registration.markAsClientFeature(ALTAR_OF_INSPIRATION);
        registration.markAsClientFeature(ALTAR_OF_INFUSION);
        registration.markAsClientFeature(RESEARCH_TABLE);
        registration.markAsClientFeature(ALTAR_PILLAR);
        registration.markAsClientFeature(ENTITY_FACTION);
    }
}
