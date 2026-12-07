package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.VReference;
import de.teamlapen.vampirism.common.world.blockentity.AltarInspirationBlockEntity;
import de.teamlapen.vampirism.common.world.blockentity.BloodContainerBlockEntity;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Provides the fluid level of blood containers
 */
public enum TankProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof BloodContainerBlockEntity container) {
            append(tooltip, container.getFluid(), BloodContainerBlockEntity.CAPACITY);
        } else if (blockEntity instanceof AltarInspirationBlockEntity altar) {
            append(tooltip, altar.getFluid(), AltarInspirationBlockEntity.CAPACITY);
        }
    }

    private static void append(ITooltip tooltip, FluidStack fluid, int capacity) {
        if (!fluid.isEmpty()) {
            tooltip.addLine(Component.empty().append(fluid.getHoverName()).append(": %d/%d".formatted(fluid.getAmount() / VReference.FOOD_TO_FLUID_BLOOD, capacity / VReference.FOOD_TO_FLUID_BLOOD)).withStyle(ChatFormatting.RED));
        }
    }
}
