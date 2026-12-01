package org.blockartistry.mod.DynSurround.client.hud;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.blockartistry.mod.DynSurround.ModOptions;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;

/**
 * Lets players move, resize and hide the potion HUD in Dashboard's HUD editor. The
 * only class using Dashboard, so only call it while Dashboard is loaded.
 */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

	// Named like Dashboard's own status effects
	private static final HudElement POTION_HUD = new HudElement("dsurround:potion_hud",
			"dashboard.element.minecraft.status_effects", DashboardHud::getBounds);

	private static final List<PotionEffect> SAMPLES = Arrays.asList(new PotionEffect(Potion.moveSpeed.id, 2400, 1),
			new PotionEffect(Potion.regeneration.id, 600), new PotionEffect(Potion.poison.id, 160));

	private static final PotionHUD PREVIEW = new PotionHUD();

	private DashboardHud() {
	}

	public static void register() {
		POTION_HUD.setPreview((screenWidth, screenHeight) -> HudRegistry.render(POTION_HUD,
				() -> PREVIEW.drawEffects(getShownEffects())));
		HudRegistry.register(POTION_HUD);
	}

	/** False means the player hid it, so skip drawing it and do not call {@link #endRender()}. */
	static boolean beginRender(final ScaledResolution resolution) {
		return HudRegistry.beginRender(POTION_HUD, resolution);
	}

	static void endRender() {
		HudRegistry.endRender();
	}

	/**
	 * The player's effects, or samples when there are none. The preview shows the
	 * player's too, since the HUD is not drawn in creative mode.
	 */
	private static Collection<PotionEffect> getShownEffects() {
		final EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null || player.getActivePotionEffects().isEmpty())
			return SAMPLES;
		return player.getActivePotionEffects();
	}

	/** Every box, as PotionHUD draws them at its offset and scale. */
	private static HudBounds getBounds(final int screenWidth, final int screenHeight) {
		final int count = getShownEffects().size();
		final float scale = ModOptions.potionHudScale;
		final float left = ModOptions.potionHudLeftOffset + PotionHUD.MARGIN * scale;
		final float top = ModOptions.potionHudTopOffset + PotionHUD.MARGIN * scale;
		final float width = (PotionHUD.BOX_VISIBLE_WIDTH + (count - 1) * PotionHUD.getColumnStep()) * scale;
		final float height = (PotionHUD.BOX_HEIGHT + (count - 1) * PotionHUD.getRowStep(count)) * scale;
		final int x = MathHelper.floor_float(left);
		final int y = MathHelper.floor_float(top);
		return new HudBounds(x, y, MathHelper.ceiling_float_int(left + width) - x,
				MathHelper.ceiling_float_int(top + height) - y);
	}
}
