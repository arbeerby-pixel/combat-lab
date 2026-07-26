package com.arber.combatlab;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class CombatLabAlertOverlay extends Overlay
{
	private final Client client;
	private final CombatLabPlugin plugin;

	@Inject
	CombatLabAlertOverlay(Client client, CombatLabPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		int alpha = plugin.getReserveFlashAlpha();
		if (alpha <= 0)
		{
			return null;
		}

		graphics.setColor(new Color(255, 95, 20, alpha));
		graphics.fillRect(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		return null;
	}
}
