package com.arber.combatlab;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.ui.overlay.infobox.InfoBoxPriority;

final class CombatReserveInfoBox extends InfoBox
{
	private static final int SIZE = 32;
	private CombatReserve reserve;
	private int lowThreshold;

	CombatReserveInfoBox(CombatReserve reserve, int lowThreshold, Plugin plugin)
	{
		super(renderImage(reserve, lowThreshold), plugin);
		this.reserve = reserve;
		this.lowThreshold = lowThreshold;
		setPriority(InfoBoxPriority.MED);
	}

	boolean update(CombatReserve reserve, int lowThreshold)
	{
		if (this.reserve.getHealing() == reserve.getHealing()
			&& this.reserve.getPrayer() == reserve.getPrayer()
			&& this.reserve.getAmmo() == reserve.getAmmo()
			&& this.reserve.getSpecialEnergy() == reserve.getSpecialEnergy()
			&& this.lowThreshold == lowThreshold)
		{
			return false;
		}

		this.reserve = reserve;
		this.lowThreshold = lowThreshold;
		setImage(renderImage(reserve, lowThreshold));
		return true;
	}

	@Override
	public String getText()
	{
		return "";
	}

	@Override
	public Color getTextColor()
	{
		return Color.WHITE;
	}

	@Override
	public String getName()
	{
		return "COMBAT_RESERVE";
	}

	@Override
	public String getTooltip()
	{
		String ammo = reserve.getAmmo() > 0
			? "<br>Ammo: " + reserve.getAmmo() + " " + reserve.getAmmoName()
			: "";
		return "<html><b>Combat reserve</b>"
			+ "<br>Healing: " + reserve.getHealing() + " (" + reserve.getFoodItems() + " items)"
			+ "<br>Prayer restore: " + reserve.getPrayer() + " (" + reserve.getPrayerItems() + " items)"
			+ ammo
			+ "<br>Special energy: " + reserve.getSpecialEnergy() + "%"
			+ "</html>";
	}

	private static BufferedImage renderImage(CombatReserve reserve, int lowThreshold)
	{
		BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			Color color = reserve.getHealing() <= 0
				? new Color(235, 55, 55)
				: lowThreshold > 0 && reserve.getHealing() <= lowThreshold
					? new Color(255, 190, 55)
					: new Color(82, 220, 130);
			graphics.setColor(new Color(18, 20, 25, 225));
			graphics.fillOval(1, 1, SIZE - 2, SIZE - 2);
			graphics.setColor(color);
			graphics.drawOval(2, 2, SIZE - 5, SIZE - 5);

			String text = compact(reserve.getHealing());
			Font font = new Font("Arial", Font.BOLD, text.length() > 3 ? 13 : 16);
			graphics.setFont(font);
			FontMetrics metrics = graphics.getFontMetrics();
			int x = (SIZE - metrics.stringWidth(text)) / 2;
			int y = (SIZE - metrics.getHeight()) / 2 + metrics.getAscent();
			graphics.setColor(Color.BLACK);
			graphics.drawString(text, x + 1, y + 1);
			graphics.setColor(color);
			graphics.drawString(text, x, y);
		}
		finally
		{
			graphics.dispose();
		}
		return image;
	}

	private static String compact(int value)
	{
		if (value >= 1_000)
		{
			return (value / 1_000) + "k";
		}
		return Integer.toString(value);
	}
}
