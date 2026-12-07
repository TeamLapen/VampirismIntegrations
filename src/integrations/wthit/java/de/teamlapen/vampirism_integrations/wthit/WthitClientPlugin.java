package de.teamlapen.vampirism_integrations.wthit;

import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.AlchemyTableBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.AltarInspirationBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodContainerBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodGrinderBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodSieveBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.PedestalBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.VaporStillBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.FogDiffuserBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.GarlicDiffuserBlockEntity;
import de.teamlapen.vampirism.common.world.blocks.AltarInfusionBlock;
import de.teamlapen.vampirism.common.world.blocks.AltarInspirationBlock;
import de.teamlapen.vampirism.common.world.blocks.AltarPillarBlock;
import de.teamlapen.vampirism.common.world.blocks.HunterTableBlock;
import de.teamlapen.vampirism.common.world.blocks.WeaponTableBlock;
import de.teamlapen.vampirism_integrations.wthit.provider.AltarPillarProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.BloodGrinderProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.BloodSieveProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.BrewingProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.CreatureProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.FogDiffuserProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.GarlicDiffuserProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.LevelRangeProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.PedestalProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.PlayerFactionProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.TankProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.TotemProvider;
import de.teamlapen.vampirism_integrations.wthit.provider.WeaponTableProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;

public class WthitClientPlugin implements IWailaClientPlugin {

    @Override
    public void register(IClientRegistrar registrar) {
        registrar.body(CreatureProvider.INSTANCE, PathfinderMob.class, 975);
        registrar.body(PlayerFactionProvider.Client.INSTANCE, Player.class);
        registrar.body(TankProvider.INSTANCE, AltarInspirationBlockEntity.class);
        registrar.body(TankProvider.INSTANCE, BloodContainerBlockEntity.class);
        registrar.body(GarlicDiffuserProvider.Client.INSTANCE, GarlicDiffuserBlockEntity.class);
        registrar.body(FogDiffuserProvider.Client.INSTANCE, FogDiffuserBlockEntity.class);
        registrar.body(TotemProvider.Client.INSTANCE, TotemBlockEntity.class);
        registrar.body(PedestalProvider.Client.INSTANCE, PedestalBlockEntity.class);
        registrar.body(BloodGrinderProvider.Client.INSTANCE, BloodGrinderBlockEntity.class);
        registrar.body(BloodSieveProvider.Client.INSTANCE, BloodSieveBlockEntity.class);
        registrar.body(BrewingProvider.Client.ALCHEMY_TABLE, AlchemyTableBlockEntity.class);
        registrar.body(BrewingProvider.Client.POTION_TABLE, VaporStillBlockEntity.class);
        registrar.body(WeaponTableProvider.INSTANCE, WeaponTableBlock.class);
        registrar.body(LevelRangeProvider.ALTAR_OF_INSPIRATION, AltarInspirationBlock.class);
        registrar.body(LevelRangeProvider.ALTAR_OF_INFUSION, AltarInfusionBlock.class);
        registrar.body(LevelRangeProvider.RESEARCH_TABLE, HunterTableBlock.class);
        registrar.body(AltarPillarProvider.INSTANCE, AltarPillarBlock.class);
    }
}
