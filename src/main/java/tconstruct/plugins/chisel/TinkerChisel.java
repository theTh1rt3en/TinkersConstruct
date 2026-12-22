package tconstruct.plugins.chisel;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import com.cricketcraft.chisel.api.carving.CarvingUtils;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import mantle.pulsar.pulse.Handler;
import mantle.pulsar.pulse.Pulse;
import tconstruct.library.ActiveToolMod;
import tconstruct.library.TConstructRegistry;
import tconstruct.tools.TinkerTools;

@Pulse(
        id = "Tinkers' Chisel Compatibility",
        description = "Chisel carving for modified chisels",
        modsRequired = "chisel",
        pulsesRequired = "Tinkers' Tools",
        forced = true)
public class TinkerChisel {

    static final String KEY = "ChiselCarving";
    private static ChiselDetailHandler details;

    @Handler
    public void postInit(FMLPostInitializationEvent event) {
        Item donor = GameRegistry.findItem("chisel", "chisel");
        if (donor == null || TinkerTools.chisel == null) return;
        // Chisel versions without the optional adapter API must still support the native tool.
        try {
            Class.forName("com.cricketcraft.chisel.api.CarvingTool", false, getClass().getClassLoader());
        } catch (ClassNotFoundException absent) {
            return;
        }
        ChiselCarving.register(donor);
        details = new ChiselDetailHandler();
        MinecraftForge.EVENT_BUS.register(details);
        FMLCommonHandler.instance().bus().register(details);
    }

    static boolean isChisel(ItemStack tool) {
        return tool != null && tool.getItem() == TinkerTools.chisel
                && tool.stackSize == 1
                && tool.hasTagCompound()
                && tool.getTagCompound().hasKey("InfiTool", 10);
    }

    public static ItemStack getStoredBlock(ItemStack tool) {
        if (details == null || !isChisel(tool)
                || !tool.getTagCompound().hasKey("chiselTarget", 10)
                || !tool.getTagCompound().getCompoundTag("InfiTool").getBoolean(KEY))
            return null;
        return CarvingUtils.getChiselTarget(tool);
    }

    static void notifyUse(ItemStack tool, EntityPlayer player, boolean automated, boolean lastInBatch) {
        for (ActiveToolMod mod : TConstructRegistry.activeModifiers) {
            mod.afterChisel(tool, player, automated, lastInBatch);
        }
    }

    /** Called only by the native right-click recipe, after a real change, before Forge decides placement. */
    public static void onDetail(ItemStack tool, EntityPlayer player) {
        if (details != null && isChisel(tool) && tool.getTagCompound().getCompoundTag("InfiTool").getBoolean(KEY)) {
            details.capture(player, tool);
        }
    }
}
