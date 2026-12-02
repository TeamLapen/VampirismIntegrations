package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.world.blockentity.BloodGrinderBlockEntity;
import de.teamlapen.vampirism.common.world.blocks.BloodGrinderBlock;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

public enum BloodGrinderProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof BloodGrinderBlockEntity grinder) {
            CompoundTag tag = new CompoundTag();
            FilterTooltip.write(tag, grinder.filterStack);
            // the cooldown counts down from GRIND_DELAY while grinding and is negative while idle
            int cooldown = grinder.saveWithoutMetadata(blockAccessor.getLevel().registryAccess()).getIntOr(BloodGrinderBlockEntity.KEY_GRIND_COOLDOWN_TIME, -1);
            if (cooldown >= 0) {
                tag.putFloat("progress", 1f - Math.clamp((float) cooldown / BloodGrinderBlockEntity.GRIND_DELAY, 0f, 1f));
            }
            compoundTag.put("bloodGrinder", tag);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.BLOOD_GRINDER;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            BlockState state = blockAccessor.getBlockState();
            if (state.hasProperty(BloodGrinderBlock.ENABLED) && !state.getValue(BloodGrinderBlock.ENABLED)) {
                iTooltip.add(IThemeHelper.get().warning(Component.translatable("text.vampirism_integrations.disabled_by_redstone")));
            }
            blockAccessor.getServerData().getCompound("bloodGrinder").ifPresent(tag -> {
                FilterTooltip.append(iTooltip, tag);
                tag.getFloat("progress").ifPresent(progress -> {
                    if (state.hasProperty(BloodGrinderBlock.GRINDING) && state.getValue(BloodGrinderBlock.GRINDING)) {
                        iTooltip.add(JadeUI.progress(new ProgressView(ProgressView.Part.of(Math.clamp(progress, 0f, 1f), 0xFF8A0303), null, JadeUI.progressStyle(), BoxStyle.nestedBox())));
                    }
                });
            });
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.BLOOD_GRINDER;
        }
    }
}
