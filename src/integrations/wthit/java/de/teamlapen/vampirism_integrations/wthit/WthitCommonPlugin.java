package de.teamlapen.vampirism_integrations.wthit;

import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.world.blockentity.AlchemyTableBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodGrinderBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodSieveBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.PedestalBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.VaporStillBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.FogDiffuserBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.GarlicDiffuserBlockEntity;
import de.teamlapen.vampirism_integrations.wthit.provider.BloodGrinderProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.BloodSieveProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.BrewingProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.FogDiffuserProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.GarlicDiffuserProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.PedestalProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.PlayerFactionProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.TotemProvider;
import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class WthitCommonPlugin implements IWailaCommonPlugin {

    public static final Identifier SHOW_CREATURE_INFO = VIdentifier.mod("show_creature_info");
    public static final Identifier SHOW_PLAYER_INFO = VIdentifier.mod("show_player_info");
    public static final Identifier GARLIC_DIFFUSER = VIdentifier.mod("garlic_diffuser");
    public static final Identifier FOG_DIFFUSER = VIdentifier.mod("fog_diffuser");
    public static final Identifier TOTEM = VIdentifier.mod("totem");
    public static final Identifier PEDESTAL_CHARGING = VIdentifier.mod("pedestal_charging");
    public static final Identifier ALCHEMY_TABLE = VIdentifier.mod("alchemy_table");
    public static final Identifier POTION_TABLE = VIdentifier.mod("potion_table");
    public static final Identifier BLOOD_GRINDER = VIdentifier.mod("blood_grinder");
    public static final Identifier BLOOD_SIEVE = VIdentifier.mod("blood_sieve");
    public static final Identifier WEAPON_TABLE = VIdentifier.mod("weapon_table");
    public static final Identifier ALTAR_OF_INSPIRATION = VIdentifier.mod("altar_of_inspiration");
    public static final Identifier ALTAR_OF_INFUSION = VIdentifier.mod("altar_of_infusion");
    public static final Identifier RESEARCH_TABLE = VIdentifier.mod("research_table");
    public static final Identifier ALTAR_PILLAR = VIdentifier.mod("altar_pillar");
    public static final Identifier BLOOD_ICONS_PER_LINE = VIdentifier.mod("blood.icon_per_line");
    public static final Identifier BLOOD_LONG_MAX = VIdentifier.mod("blood.long_max");

    @Override
    public void register(ICommonRegistrar registrar) {
        registrar.featureConfig(SHOW_CREATURE_INFO, true);
        registrar.featureConfig(SHOW_PLAYER_INFO, false);
        registrar.featureConfig(GARLIC_DIFFUSER, false);
        registrar.featureConfig(FOG_DIFFUSER, false);
        registrar.featureConfig(TOTEM, false);
        registrar.featureConfig(PEDESTAL_CHARGING, false);
        registrar.featureConfig(ALCHEMY_TABLE, false);
        registrar.featureConfig(POTION_TABLE, false);
        registrar.featureConfig(BLOOD_GRINDER, false);
        registrar.featureConfig(BLOOD_SIEVE, false);
        registrar.featureConfig(WEAPON_TABLE, true);
        registrar.featureConfig(ALTAR_OF_INSPIRATION, true);
        registrar.featureConfig(ALTAR_OF_INFUSION, true);
        registrar.featureConfig(RESEARCH_TABLE, true);
        registrar.featureConfig(ALTAR_PILLAR, true);
        registrar.localConfig(BLOOD_LONG_MAX, 100);
        registrar.localConfig(BLOOD_ICONS_PER_LINE, 20);

        registrar.dataType(PlayerFactionProvider.DATA, PlayerFactionProvider.DATA_CODEC);
        registrar.entityData(PlayerFactionProvider.INSTANCE, Player.class);
        registrar.dataType(GarlicDiffuserProvider.DATA, GarlicDiffuserProvider.DATA_CODEC);
        registrar.blockData(GarlicDiffuserProvider.INSTANCE, GarlicDiffuserBlockEntity.class);
        registrar.dataType(FogDiffuserProvider.DATA, FogDiffuserProvider.DATA_CODEC);
        registrar.blockData(FogDiffuserProvider.INSTANCE, FogDiffuserBlockEntity.class);
        registrar.dataType(TotemProvider.DATA, TotemProvider.DATA_CODEC);
        registrar.blockData(TotemProvider.INSTANCE, TotemBlockEntity.class);
        registrar.dataType(PedestalProvider.DATA, PedestalProvider.DATA_CODEC);
        registrar.blockData(PedestalProvider.INSTANCE, PedestalBlockEntity.class);
        registrar.dataType(BloodGrinderProvider.DATA, BloodGrinderProvider.DATA_CODEC);
        registrar.blockData(BloodGrinderProvider.INSTANCE, BloodGrinderBlockEntity.class);
        registrar.dataType(BloodSieveProvider.DATA, BloodSieveProvider.DATA_CODEC);
        registrar.blockData(BloodSieveProvider.INSTANCE, BloodSieveBlockEntity.class);
        registrar.dataType(BrewingProvider.DATA, BrewingProvider.DATA_CODEC);
        registrar.blockData(BrewingProvider.ALCHEMY_TABLE, AlchemyTableBlockEntity.class);
        registrar.blockData(BrewingProvider.POTION_TABLE, VaporStillBlockEntity.class);
    }
}
