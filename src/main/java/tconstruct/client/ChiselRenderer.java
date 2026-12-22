package tconstruct.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import tconstruct.plugins.chisel.TinkerChisel;

public final class ChiselRenderer extends FlexibleToolRenderer {

    private final RenderItem preview = new RenderItem();

    @Override
    public void renderInventory(int count, IIcon[] icons, ItemStack item) {
        super.renderInventory(count, icons, item);
        ItemStack target = TinkerChisel.getStoredBlock(item);
        if (target == null || target.stackSize <= 0) return;

        Minecraft mc = Minecraft.getMinecraft();
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
        try {
            // GUI origin is the upper left. Draw the variant without a count or durability overlay.
            GL11.glTranslatef(0, 0, 10);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glColor4f(1, 1, 1, 1);
            preview.renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, target, 0, 0);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }
}
