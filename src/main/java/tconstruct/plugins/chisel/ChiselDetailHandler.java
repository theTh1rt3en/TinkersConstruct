package tconstruct.plugins.chisel;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Forge restores the post-use tool NBT after PlaceEvent. Wait for the final stack and cancellation state. */
public final class ChiselDetailHandler {

    private final Map<EntityPlayer, Pending> pending = new IdentityHashMap<>();

    void capture(EntityPlayer player, ItemStack stack) {
        World world = player.worldObj;
        if (!world.captureBlockSnapshots) {
            TinkerChisel.notifyUse(stack, player, false, true);
        } else if (!world.capturedBlockSnapshots.isEmpty()) {
            pending.put(player, new Pending(world.capturedBlockSnapshots.get(0), player.inventory.currentItem));
        }
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.PlaceEvent event) {
        if (event.world.isRemote) return;
        Pending use = pending.get(event.player);
        if (use != null && use.snapshot == event.blockSnapshot) use.placement = event;
    }

    // Multiple uses may arrive in the same tick, and the next use may edit a copy of the stack.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeNextUse(PlayerInteractEvent event) {
        if (event.world.isRemote) return;
        Pending use = pending.remove(event.entityPlayer);
        if (use != null) use.finish();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pending.isEmpty()) return;
        for (Pending use : pending.values()) use.finish();
        pending.clear();
    }

    private static final class Pending {

        final BlockSnapshot snapshot;
        final int slot;
        BlockEvent.PlaceEvent placement;

        Pending(BlockSnapshot snapshot, int slot) {
            this.snapshot = snapshot;
            this.slot = slot;
        }

        void finish() {
            if (placement == null || placement.isCanceled()) return;
            EntityPlayer player = placement.player;
            ItemStack tool = player.inventory.getStackInSlot(slot);
            if (TinkerChisel.isChisel(tool) && ItemStack.areItemStacksEqual(tool, placement.itemInHand)) {
                TinkerChisel.notifyUse(tool, player, false, true);
            }
        }
    }
}
