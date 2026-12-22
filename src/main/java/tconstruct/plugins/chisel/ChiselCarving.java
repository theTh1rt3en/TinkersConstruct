package tconstruct.plugins.chisel;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.cricketcraft.chisel.api.CarvingTool;
import com.cricketcraft.chisel.api.carving.CarvingUtils;

import tconstruct.library.crafting.ModifyBuilder;
import tconstruct.library.modifier.ItemModifier;
import tconstruct.library.tools.AbilityHelper;
import tconstruct.tools.TinkerTools;

final class ChiselCarving extends CarvingTool {

    static void register(Item donor) {
        CarvingTool.register(TinkerTools.chisel, new ChiselCarving());
        ModifyBuilder.registerModifier(new Modifier(donor));
    }

    @Override
    public boolean storesInput() {
        return true;
    }

    @Override
    public boolean isUsable(ItemStack stack) {
        if (!TinkerChisel.isChisel(stack)) return false;
        NBTTagCompound tags = stack.getTagCompound().getCompoundTag("InfiTool");
        return tags.getBoolean(TinkerChisel.KEY) && !tags.getBoolean("Broken");
    }

    @Override
    public boolean canOpenGui(ItemStack stack, EntityPlayer player) {
        return player.isSneaking();
    }

    @Override
    public int carve(ItemStack stack, EntityPlayer player, int requested, boolean damage, Use use) {
        if (player.worldObj.isRemote || requested < 1 || !isUsable(stack)) return 0;
        if (player.capabilities.isCreativeMode) return requested;
        int completed = 0;
        while (completed < requested && isUsable(stack)) {
            if (damage) AbilityHelper.damageTool(stack, 1, player, false);
            completed++;
            TinkerChisel.notifyUse(stack, player, use == Use.MACHINE, completed == requested || !isUsable(stack));
        }
        return completed;
    }

    private static final class Modifier extends ItemModifier {

        private final Item donor;

        private Modifier(Item donor) {
            super(new ItemStack[] { new ItemStack(donor) }, -1, TinkerChisel.KEY);
            this.donor = donor;
        }

        @Override
        protected boolean canModify(ItemStack input, ItemStack[] recipe) {
            if (!TinkerChisel.isChisel(input)) return false;
            NBTTagCompound tags = getModifierTag(input);
            if (tags.hasKey(key) || tags.getBoolean("Broken")) return false;
            for (ItemStack item : recipe) {
                if (item != null && (item.getItem() != donor || item.isItemEnchanted()
                        || CarvingUtils.getChiselTarget(item) != null))
                    return false;
            }
            return true;
        }

        @Override
        public void addMatchingEffect(ItemStack input) {
            // No additional render layer or modifier slot.
        }

        @Override
        public void modify(ItemStack[] recipe, ItemStack input) {
            getModifierTag(input).setBoolean(key, true);
            addToolTip(input, "Chisel Carving", "Chisel Carving");
        }
    }
}
