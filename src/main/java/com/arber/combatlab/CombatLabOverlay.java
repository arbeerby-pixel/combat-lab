package com.arber.combatlab;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

final class CombatLabOverlay extends OverlayPanel
{
	private static final Color ACCENT = new Color(85, 225, 170);
	private static final Color MUTED = new Color(190, 190, 190);
	private static final Color DANGER = new Color(255, 90, 90);

	private final CombatLabPlugin plugin;
	private final CombatLabConfig config;

	@Inject
	CombatLabOverlay(CombatLabPlugin plugin, CombatLabConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		panelComponent.getChildren().clear();
		FightSession session = plugin.getActiveSession();
		FightResult result = plugin.getVisibleResult();
		if (session != null && config.showLiveHud())
		{
			renderLive(session);
		}
		else if (result != null && config.showKillCards())
		{
			renderResult(result);
		}
		else
		{
			return null;
		}

		panelComponent.setPreferredSize(new Dimension(235, 0));
		return super.render(graphics);
	}

	private void renderLive(FightSession session)
	{
		int ticks = Math.max(1, plugin.getCurrentTick() - session.getStartedTick() + 1);
		double dps = session.getDamageDealt() / Math.max(0.6d, ticks * 0.6d);
		CombatReserve reserve = plugin.getReserve();
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("COMBAT LAB • LIVE")
			.color(ACCENT)
			.build());
		addLine(session.getNpcName(), plugin.formatTicks(ticks), Color.WHITE);
		addLine("Damage / DPS", session.getDamageDealt() + " / " + String.format("%.1f", dps), ACCENT);
		addLine("Damage taken", Integer.toString(session.getDamageTaken()), session.getDamageTaken() > 0 ? DANGER : ACCENT);
		addLine("Food / doses", session.getFoodUsed() + " / " + session.getPotionDoses(), MUTED);
		addLine("Supply cost", plugin.formatGp(session.getSupplyCost()), MUTED);
		addLine("Healing / prayer", reserve.getHealing() + " / " + reserve.getPrayer(), reserve.getHealing() <= config.lowHealingThreshold() ? DANGER : MUTED);
		addLine("Special energy", reserve.getSpecialEnergy() + "%", MUTED);
		if (config.showLoadoutInHud())
		{
			addLine("Loadout", shorten(session.getLoadout().getLabel(), 22), MUTED);
		}
	}

	private void renderResult(FightResult result)
	{
		Color gradeColor = gradeColor(result.getGrade());
		String title = result.isPersonalBest() ? "NEW PERSONAL BEST!" : "FIGHT COMPLETE";
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(title)
			.color(result.isPersonalBest() ? new Color(255, 205, 55) : gradeColor)
			.build());
		addLine(result.getNpcName(), result.getOutcome().toString(), Color.WHITE);
		addLine("Grade", result.getGrade() + " • " + result.getScore() + "/100", gradeColor);
		addLine("Time", plugin.formatTicks(result.getDurationTicks()), MUTED);
		addLine("Damage / DPS", result.getDamageDealt() + " / " + String.format("%.1f", result.getDps()), ACCENT);
		addLine("Taken / max hit", result.getDamageTaken() + " / " + result.getMaxHit(), MUTED);
		addLine("Non-zero splats", String.format("%.0f%%", result.getNonZeroRate()), MUTED);
		addLine("Supplies", plugin.formatGp(result.getSupplyCost()), MUTED);
		WeaponMastery mastery = plugin.getWeaponMastery(result.getWeaponId());
		if (mastery != null)
		{
			addLine("Weapon mastery", "Lv " + mastery.getLevel(), new Color(190, 145, 255));
		}
	}

	private void addLine(String left, String right, Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left)
			.leftColor(MUTED)
			.right(right)
			.rightColor(rightColor)
			.build());
	}

	static Color gradeColor(FightGrade grade)
	{
		switch (grade)
		{
			case S:
				return new Color(255, 205, 55);
			case A:
				return new Color(95, 235, 155);
			case B:
				return new Color(90, 185, 255);
			case C:
				return new Color(255, 165, 70);
			case D:
			default:
				return new Color(255, 85, 85);
		}
	}

	private static String shorten(String text, int max)
	{
		if (text == null || text.length() <= max)
		{
			return text == null ? "" : text;
		}
		return text.substring(0, max - 1) + "…";
	}
}
