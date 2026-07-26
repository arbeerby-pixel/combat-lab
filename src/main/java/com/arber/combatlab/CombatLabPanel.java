package com.arber.combatlab;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.QuantityFormatter;

final class CombatLabPanel extends PluginPanel
{
	private static final Color CARD = new Color(35, 38, 46);
	private static final Color ACCENT = new Color(85, 225, 170);
	private static final Color MUTED = new Color(175, 180, 190);
	private static final Color COST = new Color(255, 105, 105);
	private static final Color PURPLE = new Color(195, 150, 255);
	private static final DateTimeFormatter DATE_FORMAT =
		DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault());

	private final CombatLabPlugin plugin;
	private final CombatLabConfig config;
	private final JPanel content = new JPanel();
	private CombatStatsPeriod selectedPeriod = CombatStatsPeriod.DAY;

	CombatLabPanel(CombatLabPlugin plugin, CombatLabConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);
		content.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
		add(content, BorderLayout.NORTH);
		refresh();
	}

	void refresh()
	{
		content.removeAll();
		addHeader();
		content.add(Box.createVerticalStrut(8));
		addLiveOrLastFight();
		content.add(Box.createVerticalStrut(8));
		addPeriodSelector();
		content.add(Box.createVerticalStrut(8));
		addPeriodStats();
		if (config.panelMode() == CombatLabPanelMode.ANALYST)
		{
			content.add(Box.createVerticalStrut(8));
			addEncounterRecord();
			content.add(Box.createVerticalStrut(8));
			addLoadoutComparison();
			content.add(Box.createVerticalStrut(8));
			addWeaponMastery();
			content.add(Box.createVerticalStrut(8));
			addHistory();
		}
		content.add(Box.createVerticalStrut(8));
		addControls();
		content.revalidate();
		content.repaint();
	}

	private void addHeader()
	{
		JLabel title = new JLabel("COMBAT LAB", SwingConstants.CENTER);
		title.setForeground(ACCENT);
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setAlignmentX(CENTER_ALIGNMENT);
		content.add(title);

		JLabel subtitle = new JLabel("Performance • Loadouts • Mastery", SwingConstants.CENTER);
		subtitle.setForeground(MUTED);
		subtitle.setAlignmentX(CENTER_ALIGNMENT);
		content.add(subtitle);
	}

	private void addLiveOrLastFight()
	{
		FightSession session = plugin.getActiveSession();
		if (session != null)
		{
			JPanel card = card("Live Fight");
			int ticks = Math.max(1, plugin.getCurrentTick() - session.getStartedTick() + 1);
			double dps = session.getDamageDealt() / Math.max(0.6d, ticks * 0.6d);
			addHero(card, session.getNpcName(), ACCENT);
			addMetricGrid(card,
				metric("Time", plugin.formatTicks(ticks), MUTED),
				metric("Damage", Integer.toString(session.getDamageDealt()), ACCENT),
				metric("DPS", String.format("%.1f", dps), ACCENT),
				metric("Taken", Integer.toString(session.getDamageTaken()), COST));
			addRow(card, "Loadout", shorten(session.getLoadout().getLabel(), 24), MUTED);
			addRow(card, "Supplies", plugin.formatGp(session.getSupplyCost()), COST);
			CombatReserve reserve = plugin.getReserve();
			addRow(card, "Reserve", reserve.getHealing() + " hp • " + reserve.getPrayer() + " prayer", MUTED);
			content.add(card);
			return;
		}

		FightResult result = plugin.getLastResult();
		if (result == null)
		{
			List<FightResult> history = plugin.getHistory();
			result = history.isEmpty() ? null : history.get(0);
		}

		JPanel card = card(result == null ? "Ready" : "Last Fight");
		if (result == null)
		{
			addHero(card, "Attack an NPC to begin", MUTED);
			addPlain(card, "Combat Lab records fights automatically.", MUTED);
		}
		else
		{
			addHero(card, result.getNpcName(), CombatLabOverlay.gradeColor(result.getGrade()));
			addMetricGrid(card,
				metric("Grade", result.getGrade() + " • " + result.getScore(), CombatLabOverlay.gradeColor(result.getGrade())),
				metric("Time", plugin.formatTicks(result.getDurationTicks()), MUTED),
				metric("DPS", String.format("%.1f", result.getDps()), ACCENT),
				metric("Taken", Integer.toString(result.getDamageTaken()), COST));
			addRow(card, "Weapon", shorten(result.getWeaponName(), 20), PURPLE);
			addRow(card, "Supplies", plugin.formatGp(result.getSupplyCost()), COST);
			if (result.isPersonalBest())
			{
				addPlain(card, "★ PERSONAL BEST", new Color(255, 205, 55));
			}
		}
		content.add(card);
	}

	private void addPeriodSelector()
	{
		JPanel selector = new JPanel(new GridLayout(0, 2, 4, 4));
		selector.setBackground(ColorScheme.DARK_GRAY_COLOR);
		selector.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
		for (CombatStatsPeriod period : CombatStatsPeriod.values())
		{
			JButton button = new JButton(period.getDisplayName());
			button.setFocusable(false);
			boolean selected = period == selectedPeriod;
			button.setBackground(selected ? ACCENT : ColorScheme.DARKER_GRAY_COLOR);
			button.setForeground(selected ? Color.BLACK : Color.WHITE);
			button.addActionListener(event ->
			{
				selectedPeriod = period;
				refresh();
			});
			selector.add(button);
		}
		content.add(selector);
	}

	private void addPeriodStats()
	{
		CombatStats stats = plugin.getStats(selectedPeriod);
		JPanel card = card(selectedPeriod.getDisplayName() + " Overview");
		addMetricGrid(card,
			metric("Fights", compact(stats.getFights()), MUTED),
			metric("Kills", compact(stats.getKills()), ACCENT),
			metric("Deaths", compact(stats.getDeaths()), COST),
			metric("Avg DPS", String.format("%.1f", stats.getAverageDps()), ACCENT));
		addRow(card, "Damage dealt", compact(stats.getDamageDealt()), ACCENT);
		addRow(card, "Damage taken", compact(stats.getDamageTaken()), COST);
		addRow(card, "Supply cost", plugin.formatGp(stats.getSupplyCost()), COST);
		addRow(card, "Max hit", Integer.toString(stats.getMaxHit()), PURPLE);
		addRow(card, "Best score", stats.getBestScore() + "/100", MUTED);
		content.add(card);
	}

	private void addEncounterRecord()
	{
		FightResult focus = focusResult();
		JPanel card = card("Encounter Record");
		if (focus == null)
		{
			addPlain(card, "No encounter data yet.", MUTED);
			content.add(card);
			return;
		}

		EncounterAggregate record = plugin.getEncounter(focus.getNpcId());
		if (record == null)
		{
			addPlain(card, "No encounter data yet.", MUTED);
			content.add(card);
			return;
		}

		addHero(card, record.getNpcName(), ACCENT);
		addMetricGrid(card,
			metric("Kills", compact(record.getKills()), ACCENT),
			metric("Deaths", compact(record.getDeaths()), COST),
			metric("PB", record.getBestTicks() > 0 ? plugin.formatTicks(record.getBestTicks()) : "-", MUTED),
			metric("Avg DPS", String.format("%.1f", record.getAverageDps()), ACCENT));
		addRow(card, "Avg damage taken", compact(record.getAverageDamageTaken()), COST);
		addRow(card, "Avg supply cost", plugin.formatGp(record.getAverageSupplyCost()), COST);
		addRow(card, "Max hit", Integer.toString(record.getMaxHit()), PURPLE);
		content.add(card);
	}

	private void addLoadoutComparison()
	{
		JPanel card = card("Loadout A/B");
		FightResult focus = focusResult();
		if (focus == null)
		{
			addPlain(card, "Fight with two equipment setups to compare them.", MUTED);
			content.add(card);
			return;
		}

		List<LoadoutAggregate> loadouts = plugin.getLoadoutsForNpc(focus.getNpcId());
		if (loadouts.size() < 2)
		{
			addPlain(card, "One loadout recorded for " + focus.getNpcName() + ".", MUTED);
			addPlain(card, "Change equipment and complete another fight.", MUTED);
			if (!loadouts.isEmpty())
			{
				addLoadoutBlock(card, "A", loadouts.get(0));
			}
			content.add(card);
			return;
		}

		LoadoutAggregate first = loadouts.get(0);
		LoadoutAggregate second = loadouts.get(1);
		addLoadoutBlock(card, "A", first);
		addLoadoutBlock(card, "B", second);
		String verdict;
		Color verdictColor;
		if (first.getAverageDps() > second.getAverageDps() * 1.03d)
		{
			verdict = "A leads DPS by " + String.format("%.1f", first.getAverageDps() - second.getAverageDps());
			verdictColor = ACCENT;
		}
		else if (second.getAverageDps() > first.getAverageDps() * 1.03d)
		{
			verdict = "B leads DPS by " + String.format("%.1f", second.getAverageDps() - first.getAverageDps());
			verdictColor = ACCENT;
		}
		else
		{
			verdict = "DPS is effectively tied";
			verdictColor = MUTED;
		}
		addPlain(card, verdict, verdictColor);
		content.add(card);
	}

	private void addLoadoutBlock(JPanel card, String prefix, LoadoutAggregate loadout)
	{
		addPlain(card, prefix + " • " + shorten(loadout.getLabel(), 23), PURPLE);
		addRow(card, "Fights / kills", loadout.getFights() + " / " + loadout.getKills(), MUTED);
		addRow(card, "Avg time", plugin.formatTicks((int) Math.round(loadout.getAverageTicks())), MUTED);
		addRow(card, "DPS / taken", String.format("%.1f", loadout.getAverageDps()) + " / " + loadout.getAverageDamageTaken(), ACCENT);
		addRow(card, "Cost / fight", plugin.formatGp(loadout.getAverageSupplyCost()), COST);
	}

	private void addWeaponMastery()
	{
		JPanel card = card("Weapon Mastery");
		List<WeaponMastery> masteries = new ArrayList<>(plugin.getWeaponMasteries().values());
		masteries.sort(Comparator.comparingLong(WeaponMastery::getMasteryPoints).reversed());
		if (masteries.isEmpty())
		{
			addPlain(card, "Weapon progression begins with your first fight.", MUTED);
			content.add(card);
			return;
		}

		for (int i = 0; i < Math.min(3, masteries.size()); i++)
		{
			WeaponMastery mastery = masteries.get(i);
			addPlain(card, (i + 1) + ". " + shorten(mastery.getWeaponName(), 20) + " • Lv " + mastery.getLevel(), PURPLE);
			addRow(card, "Damage / kills", compact(mastery.getDamage()) + " / " + compact(mastery.getKills()), MUTED);
			addRow(card, "Max hit / species", mastery.getMaxHit() + " / " + mastery.getUniqueNpcCount(), MUTED);
		}
		content.add(card);
	}

	private void addHistory()
	{
		JPanel card = card("Recent Fights");
		List<FightResult> history = plugin.getHistory();
		if (history.isEmpty())
		{
			addPlain(card, "No completed fights yet.", MUTED);
			content.add(card);
			return;
		}

		for (int i = 0; i < Math.min(8, history.size()); i++)
		{
			FightResult result = history.get(i);
			Color color = CombatLabOverlay.gradeColor(result.getGrade());
			addPlain(card,
				result.getGrade() + " • " + shorten(result.getNpcName(), 15)
					+ " • " + plugin.formatTicks(result.getDurationTicks())
					+ " • " + String.format("%.1f DPS", result.getDps()),
				color);
			addRow(card, DATE_FORMAT.format(Instant.ofEpochMilli(result.getFinishedAt())),
				shorten(result.getWeaponName(), 17), MUTED);
		}
		content.add(card);
	}

	private void addControls()
	{
		JPanel card = card("Controls");
		JPanel buttons = new JPanel(new GridLayout(0, 1, 4, 4));
		buttons.setBackground(CARD);

		JButton copy = new JButton("Copy last fight");
		copy.setFocusable(false);
		copy.addActionListener(event -> copyLastFight());
		buttons.add(copy);

		JButton clearHistory = new JButton("Clear fight history");
		clearHistory.setFocusable(false);
		clearHistory.addActionListener(event ->
		{
			int result = JOptionPane.showConfirmDialog(
				this,
				"Clear individual fight history? Aggregate records and mastery remain.",
				"Combat Lab",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);
			if (result == JOptionPane.YES_OPTION)
			{
				plugin.clearFightHistory();
			}
		});
		buttons.add(clearHistory);

		JButton reset = new JButton("Reset all Combat Lab data");
		reset.setFocusable(false);
		reset.setBackground(new Color(105, 42, 42));
		reset.setForeground(Color.WHITE);
		reset.addActionListener(event ->
		{
			int result = JOptionPane.showConfirmDialog(
				this,
				"Permanently reset every fight, record, loadout, and mastery?",
				"Reset Combat Lab",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);
			if (result == JOptionPane.YES_OPTION)
			{
				plugin.resetAllData();
			}
		});
		buttons.add(reset);
		card.add(buttons);
		content.add(card);
	}

	private void copyLastFight()
	{
		FightResult result = focusResult();
		if (result == null)
		{
			return;
		}

		String text = "Combat Lab — " + result.getNpcName()
			+ " | Grade " + result.getGrade() + " (" + result.getScore() + "/100)"
			+ " | " + plugin.formatTicks(result.getDurationTicks())
			+ " | " + result.getDamageDealt() + " damage"
			+ " | " + String.format("%.1f DPS", result.getDps())
			+ " | " + result.getDamageTaken() + " taken"
			+ " | " + plugin.formatGp(result.getSupplyCost())
			+ " | " + result.getWeaponName();
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
	}

	private FightResult focusResult()
	{
		FightResult result = plugin.getLastResult();
		if (result != null)
		{
			return result;
		}
		List<FightResult> history = plugin.getHistory();
		return history.isEmpty() ? null : history.get(0);
	}

	private JPanel card(String title)
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(ColorScheme.DARKER_GRAY_COLOR),
			BorderFactory.createEmptyBorder(7, 7, 7, 7)));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		JLabel label = new JLabel(title);
		label.setForeground(Color.WHITE);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setAlignmentX(LEFT_ALIGNMENT);
		card.add(label);
		card.add(Box.createVerticalStrut(5));
		return card;
	}

	private void addHero(JPanel card, String text, Color color)
	{
		JLabel label = new JLabel(text, SwingConstants.CENTER);
		label.setForeground(color);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setAlignmentX(CENTER_ALIGNMENT);
		card.add(label);
		card.add(Box.createVerticalStrut(5));
	}

	private void addMetricGrid(JPanel card, Metric... metrics)
	{
		JPanel grid = new JPanel(new GridLayout(0, 2, 4, 4));
		grid.setBackground(CARD);
		for (Metric metric : metrics)
		{
			JPanel tile = new JPanel(new BorderLayout());
			tile.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			tile.setBorder(BorderFactory.createEmptyBorder(4, 3, 4, 3));
			JLabel value = new JLabel(metric.value, SwingConstants.CENTER);
			value.setForeground(metric.color);
			value.setFont(FontManager.getRunescapeBoldFont());
			JLabel label = new JLabel(metric.label, SwingConstants.CENTER);
			label.setForeground(MUTED);
			tile.add(value, BorderLayout.CENTER);
			tile.add(label, BorderLayout.SOUTH);
			grid.add(tile);
		}
		card.add(grid);
	}

	private void addRow(JPanel card, String labelText, String valueText, Color valueColor)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(CARD);
		row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		JLabel label = new JLabel(labelText);
		label.setForeground(MUTED);
		JLabel value = new JLabel(valueText, SwingConstants.RIGHT);
		value.setForeground(valueColor);
		row.add(label, BorderLayout.WEST);
		row.add(value, BorderLayout.EAST);
		card.add(row);
	}

	private void addPlain(JPanel card, String text, Color color)
	{
		JLabel label = new JLabel(text);
		label.setForeground(color);
		label.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		card.add(label);
	}

	private static Metric metric(String label, String value, Color color)
	{
		return new Metric(label, value, color);
	}

	private static String compact(long value)
	{
		return QuantityFormatter.quantityToStackSize(Math.max(0L, value));
	}

	private static String shorten(String text, int max)
	{
		if (text == null || text.length() <= max)
		{
			return text == null ? "" : text;
		}
		return text.substring(0, max - 1) + "…";
	}

	private static final class Metric
	{
		private final String label;
		private final String value;
		private final Color color;

		private Metric(String label, String value, Color color)
		{
			this.label = label;
			this.value = value;
			this.color = color;
		}
	}
}
