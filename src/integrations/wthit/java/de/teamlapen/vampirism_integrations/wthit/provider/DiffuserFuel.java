package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.faction.common.config.FactionConfig;
import de.teamlapen.vampirism.api.datamaps.IDiffuserFuel;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.DiffuserBlockEntity;
import io.netty.buffer.ByteBuf;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.BarComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * Fuel and start-up state shared by garlic and fog diffusers
 */
public record DiffuserFuel(int fuelTime, float bootProgress) {

    public static final StreamCodec<ByteBuf, DiffuserFuel> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DiffuserFuel::fuelTime,
            ByteBufCodecs.FLOAT, DiffuserFuel::bootProgress,
            DiffuserFuel::new
    );

    /**
     * @param saved the saved data of the diffuser, as it does not expose its timers
     */
    static DiffuserFuel of(DiffuserBlockEntity diffuser, CompoundTag saved, DataMapType<Item, ? extends IDiffuserFuel> fuelMap) {
        int litTime = saved.getIntOr("litTime", 0);
        int bootTimer = saved.getIntOr("bootTimer", 0);
        int maxBootTime = Math.max(1, FactionConfig.server().diffuserBootTime.get() * 20);

        // remaining burn time of the current fuel plus everything left in the fuel slot
        ItemStack fuelStack = diffuser.getItem(DiffuserBlockEntity.SLOT_FUEL);
        IDiffuserFuel fuel = fuelStack.isEmpty() ? null : fuelStack.typeHolder().getData(fuelMap);
        long fuelTime = litTime + (fuel != null ? (long) fuel.burnDuration() * fuelStack.getCount() : 0);

        return new DiffuserFuel((int) Math.min(Integer.MAX_VALUE, fuelTime), litTime > 0 ? 1f - Math.clamp((float) bootTimer / maxBootTime, 0f, 1f) : 0f);
    }

    void append(ITooltip tooltip, int progressColor) {
        if (this.fuelTime <= 0) {
            tooltip.addLine(Component.translatable("text.vampirism_integrations.no_fuel").withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.addLine(Component.translatable("text.vampirism_integrations.fuel_time", StringUtil.formatTickDuration(this.fuelTime, 20)));
        if (this.bootProgress < 1f) {
            tooltip.addLine(new BarComponent(this.bootProgress, progressColor, Component.translatable("text.vampirism_integrations.diffuser.startup")));
        }
    }
}
