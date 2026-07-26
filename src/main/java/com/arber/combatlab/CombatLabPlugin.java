package com.arber.combatlab;

import com.google.gson.Gson;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.GameState;
import net.runelite.api.Hitsplat;
import net.runelite.api.InventoryID;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.MenuAction;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemVariationMapping;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.QuantityFormatter;
import net.runelite.client.util.Text;
import net.runelite.api.Client;

@PluginDescriptor(
	name = "Combat Lab",
	configName = CombatLabConfig.GROUP,
	description = "Personal combat analytics, fight grades, kill cards, loadout comparisons, combat reserves, and weapon mastery.",
	tags = {"pvm", "combat", "dps", "analytics", "tracker", "loadout", "mastery", "history"},
	enabledByDefault = true
)
public class CombatLabPlugin extends Plugin
{
	private static final String SAVED_DATA_KEY = "savedDataV1";
	private static final int NAVIGATION_PRIORITY = 1;
	private static final int NAVIGATION_ICON_SIZE = 24;
	private static final long RESERVE_FLASH_DURATION_MILLIS = 2_400L;

	@Inject
	private Client client;

	@Inject
	private CombatLabConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private Gson gson;

	@Inject
	private ItemManager itemManager;

	@Inject
	private Notifier notifier;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private CombatLabOverlay combatOverlay;

	@Inject
	private CombatLabAlertOverlay alertOverlay;

	@Inject
	private CombatReserveCalculator reserveCalculator;

	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private ClientToolbar clientToolbar;

	private CombatLabData data = new CombatLabData();
	private FightSession activeSession;
	private NPC activeTarget;
	private FightResult lastResult;
	private long resultVisibleUntilMillis;
	private CombatReserve reserve = CombatReserve.empty();
	private CombatReserveInfoBox reserveInfoBox;
	private CombatLabPanel panel;
	private NavigationButton navigationButton;
	private int startingHealingReserve;
	private boolean lowReserveWarned;
	private long reserveFlashStartedMillis = -1L;
	private int lastReserveSyncTick = Integer.MIN_VALUE;

	@Provides
	CombatLabConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CombatLabConfig.class);
	}

	@Override
	protected void startUp()
	{
		loadData();
		overlayManager.add(combatOverlay);
		overlayManager.add(alertOverlay);
		panel = new CombatLabPanel(this, config);
		addNavigation();
		if (client.getGameState() == GameState.LOGGED_IN)
		{
			syncReserve();
		}
	}

	@Override
	protected void shutDown()
	{
		if (activeSession != null)
		{
			finishFight(FightOutcome.DISENGAGED);
		}
		persistData();
		removeReserveInfoBox();
		overlayManager.remove(combatOverlay);
		overlayManager.remove(alertOverlay);
		if (navigationButton != null)
		{
			clientToolbar.removeNavigation(navigationButton);
			navigationButton = null;
		}
		panel = null;
		activeSession = null;
		activeTarget = null;
		lastResult = null;
	}

	private void addNavigation()
	{
		BufferedImage icon = loadNavigationIcon();
		panel = panel == null ? new CombatLabPanel(this, config) : panel;
		navigationButton = NavigationButton.builder()
			.tooltip("Combat Lab")
			.icon(icon)
			.priority(NAVIGATION_PRIORITY)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navigationButton);
	}

	private BufferedImage loadNavigationIcon()
	{
		try (InputStream stream = CombatLabPlugin.class.getResourceAsStream("/com/arber/combatlab/icon.png"))
		{
			if (stream != null)
			{
				return ImageUtil.resizeImage(ImageIO.read(stream), NAVIGATION_ICON_SIZE, NAVIGATION_ICON_SIZE);
			}
		}
		catch (IOException ignored)
		{
		}

		BufferedImage fallback = new BufferedImage(NAVIGATION_ICON_SIZE, NAVIGATION_ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
		java.awt.Graphics2D graphics = fallback.createGraphics();
		try
		{
			graphics.setColor(new java.awt.Color(30, 35, 45));
			graphics.fillOval(1, 1, NAVIGATION_ICON_SIZE - 2, NAVIGATION_ICON_SIZE - 2);
			graphics.setColor(new java.awt.Color(80, 230, 170));
			graphics.drawOval(2, 2, NAVIGATION_ICON_SIZE - 5, NAVIGATION_ICON_SIZE - 5);
			graphics.drawLine(7, 17, 17, 7);
			graphics.drawLine(8, 7, 17, 16);
		}
		finally
		{
			graphics.dispose();
		}
		return fallback;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			data.sanitize(LocalDate.now());
			syncReserve();
			refreshPanel();
			return;
		}

		if (event.getGameState() == GameState.LOGIN_SCREEN
			|| event.getGameState() == GameState.HOPPING
			|| event.getGameState() == GameState.CONNECTION_LOST)
		{
			if (activeSession != null)
			{
				finishFight(FightOutcome.DISENGAGED);
			}
			removeReserveInfoBox();
		}
	}

	@Subscribe
	public void onInteractingChanged(InteractingChanged event)
	{
		if (!config.trackFights() || event.getSource() != client.getLocalPlayer())
		{
			return;
		}

		Actor target = event.getTarget();
		if (target instanceof NPC && ((NPC) target).getCombatLevel() > 0)
		{
			NPC npc = (NPC) target;
			if (activeTarget != npc)
			{
				if (activeSession != null)
				{
					finishFight(FightOutcome.DISENGAGED);
				}
				startFight(npc);
			}
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!config.trackFights() || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		Actor actor = event.getActor();
		Hitsplat hitsplat = event.getHitsplat();
		if (actor instanceof NPC && hitsplat.isMine())
		{
			NPC npc = (NPC) actor;
			if (activeSession == null)
			{
				Player player = client.getLocalPlayer();
				if (player != null && player.getInteracting() == npc && npc.getCombatLevel() > 0)
				{
					startFight(npc);
				}
			}

			if (activeSession != null && activeTarget == npc)
			{
				activeSession.recordOutgoing(hitsplat.getAmount(), client.getTickCount());
				refreshPanel();
			}
			return;
		}

		if (actor == client.getLocalPlayer() && activeSession != null && hitsplat.getAmount() > 0)
		{
			activeSession.recordIncoming(hitsplat.getAmount(), client.getTickCount());
			refreshPanel();
		}
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (activeSession == null)
		{
			return;
		}

		if (event.getActor() == activeTarget)
		{
			finishFight(FightOutcome.VICTORY);
		}
		else if (event.getActor() == client.getLocalPlayer())
		{
			finishFight(FightOutcome.DEATH);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (client.getTickCount() - lastReserveSyncTick >= 2)
		{
			syncReserve();
		}

		if (activeSession != null)
		{
			checkLowReserve();
			Player player = client.getLocalPlayer();
			boolean stillInteracting = player != null && player.getInteracting() == activeTarget;
			if (!stillInteracting
				&& client.getTickCount() - activeSession.getLastActivityTick() >= config.disengageTicks())
			{
				finishFight(FightOutcome.DISENGAGED);
			}
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INVENTORY.getId()
			|| event.getContainerId() == InventoryID.EQUIPMENT.getId())
		{
			syncReserve();
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (config.examineStats() && event.getMenuAction() == MenuAction.EXAMINE_NPC)
		{
			showPersonalExamine(event);
		}

		if (!config.trackSupplyCost() || activeSession == null || event.getItemId() <= 0)
		{
			return;
		}

		String option = event.getMenuOption();
		if (option == null)
		{
			return;
		}

		String clean = Text.removeTags(option).toLowerCase(Locale.ENGLISH);
		if ("eat".equals(clean))
		{
			activeSession.recordFood(getItemValue(event.getItemId()), client.getTickCount());
		}
		else if ("drink".equals(clean))
		{
			activeSession.recordPotion(getPotionDoseValue(event.getItemId()), client.getTickCount());
		}
		else
		{
			return;
		}

		refreshPanel();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!CombatLabConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		if ("showReserveInfobox".equals(event.getKey()))
		{
			syncReserve();
		}
		if ("historyLimit".equals(event.getKey()))
		{
			persistData();
		}
		refreshPanel();
	}

	private void startFight(NPC npc)
	{
		ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);
		LoadoutSnapshot loadout = LoadoutSnapshot.capture(equipment, itemManager);
		String name = npc.getName() == null || npc.getName().isBlank() ? "Unknown NPC" : npc.getName();
		activeTarget = npc;
		activeSession = new FightSession(npc.getId(), name, client.getTickCount(), loadout);
		startingHealingReserve = reserve.getHealing();
		lowReserveWarned = false;
		resultVisibleUntilMillis = 0L;
		refreshPanel();
	}

	private void finishFight(FightOutcome outcome)
	{
		FightSession session = activeSession;
		if (session == null)
		{
			return;
		}

		FightResult result = session.finish(client.getTickCount(), outcome);
		activeSession = null;
		activeTarget = null;
		lowReserveWarned = false;
		startingHealingReserve = 0;

		boolean meaningful = result.getDamageDealt() >= config.minimumDamage()
			|| outcome == FightOutcome.DEATH
			|| outcome == FightOutcome.VICTORY;
		boolean store = meaningful && (outcome != FightOutcome.DISENGAGED || config.storeDisengaged());
		if (!store)
		{
			refreshPanel();
			return;
		}

		EncounterAggregate baseline = data.getAllTimeEncounter(result.getNpcId());
		FightAssessment assessment = FightGrader.assess(result, baseline);
		result.assess(assessment.getGrade(), assessment.getScore(), assessment.isPersonalBest());

		WeaponMastery before = data.getWeaponMastery(result.getWeaponId());
		int oldMasteryLevel = before == null ? 1 : before.getLevel();
		data.add(result, config.historyLimit());
		lastResult = result;
		if (outcome != FightOutcome.DISENGAGED || config.showDisengagedCards())
		{
			resultVisibleUntilMillis = System.currentTimeMillis() + config.killCardSeconds() * 1_000L;
		}

		if (result.isPersonalBest() && config.personalBestNotification())
		{
			notifier.notify("Combat Lab: New " + result.getNpcName() + " personal best — " + formatTicks(result.getDurationTicks()) + ".");
		}

		WeaponMastery after = data.getWeaponMastery(result.getWeaponId());
		if (after != null && after.getLevel() > oldMasteryLevel && config.masteryNotification())
		{
			notifier.notify("Combat Lab: " + after.getWeaponName() + " mastery level " + after.getLevel() + ".");
		}

		persistData();
		refreshPanel();
	}

	private void syncReserve()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		lastReserveSyncTick = client.getTickCount();
		reserve = reserveCalculator.calculate();
		if (!config.showReserveInfobox())
		{
			removeReserveInfoBox();
			return;
		}

		if (reserveInfoBox == null)
		{
			reserveInfoBox = new CombatReserveInfoBox(reserve, config.lowHealingThreshold(), this);
			infoBoxManager.addInfoBox(reserveInfoBox);
		}
		else if (reserveInfoBox.update(reserve, config.lowHealingThreshold()))
		{
			infoBoxManager.updateInfoBoxImage(reserveInfoBox);
		}
	}

	private void removeReserveInfoBox()
	{
		if (reserveInfoBox != null)
		{
			infoBoxManager.removeInfoBox(reserveInfoBox);
			reserveInfoBox = null;
		}
	}

	private void checkLowReserve()
	{
		int threshold = config.lowHealingThreshold();
		if (threshold <= 0
			|| lowReserveWarned
			|| startingHealingReserve <= threshold
			|| reserve.getHealing() > threshold)
		{
			return;
		}

		lowReserveWarned = true;
		if (config.reserveWarningFlash())
		{
			reserveFlashStartedMillis = System.currentTimeMillis();
		}
		if (config.reserveNotification())
		{
			notifier.notify("Combat Lab: Healing reserve is down to " + reserve.getHealing() + ".");
		}
	}

	private void showPersonalExamine(MenuOptionClicked event)
	{
		NPC npc = event.getMenuEntry().getNpc();
		if (npc == null)
		{
			return;
		}

		EncounterAggregate record = data.getAllTimeEncounter(npc.getId());
		if (record == null || record.getFights() <= 0)
		{
			return;
		}

		String best = record.getBestTicks() > 0 ? formatTicks(record.getBestTicks()) : "-";
		client.addChatMessage(
			ChatMessageType.GAMEMESSAGE,
			"",
			"Combat Lab: " + record.getNpcName()
				+ " — " + record.getKills() + " kills, "
				+ record.getDeaths() + " deaths, PB " + best
				+ ", avg DPS " + String.format("%.1f", record.getAverageDps())
				+ ", max hit " + record.getMaxHit() + ".",
			null);
	}

	private long getItemValue(int itemId)
	{
		if (itemId == ItemID.COINS_995)
		{
			return 1L;
		}

		int mapped = ItemVariationMapping.map(itemId);
		int price = config.priceSource() == CombatLabPriceSource.RUNELITE
			? itemManager.getItemPrice(mapped)
			: itemManager.getItemPriceWithSource(mapped, false);
		if (price <= 0)
		{
			price = itemManager.getItemComposition(itemId).getPrice();
		}
		return Math.max(0, price);
	}

	private long getPotionDoseValue(int itemId)
	{
		long value = getItemValue(itemId);
		String name = itemManager.getItemComposition(itemId).getName();
		if (name != null && name.matches(".*\\([1-4]\\)$"))
		{
			int doses = Character.digit(name.charAt(name.length() - 2), 10);
			if (doses > 0)
			{
				return Math.max(1L, value / doses);
			}
		}
		return value;
	}

	private void loadData()
	{
		String saved = configManager.getConfiguration(CombatLabConfig.GROUP, SAVED_DATA_KEY);
		if (saved == null || saved.isBlank())
		{
			data = new CombatLabData();
			return;
		}

		try
		{
			CombatLabData restored = gson.fromJson(saved, CombatLabData.class);
			data = restored == null ? new CombatLabData() : restored;
			data.sanitize(LocalDate.now());
		}
		catch (RuntimeException ignored)
		{
			data = new CombatLabData();
		}
	}

	private void persistData()
	{
		data.sanitize(LocalDate.now());
		configManager.setConfiguration(CombatLabConfig.GROUP, SAVED_DATA_KEY, gson.toJson(data));
	}

	void resetAllData()
	{
		data.resetAll();
		lastResult = null;
		resultVisibleUntilMillis = 0L;
		persistData();
		refreshPanel();
	}

	void clearFightHistory()
	{
		data.clearHistory();
		persistData();
		refreshPanel();
	}

	private void refreshPanel()
	{
		if (panel != null)
		{
			SwingUtilities.invokeLater(panel::refresh);
		}
	}

	FightSession getActiveSession()
	{
		return activeSession;
	}

	FightResult getVisibleResult()
	{
		if (lastResult == null || System.currentTimeMillis() > resultVisibleUntilMillis)
		{
			return null;
		}
		return lastResult;
	}

	FightResult getLastResult()
	{
		return lastResult;
	}

	CombatReserve getReserve()
	{
		return reserve;
	}

	int getCurrentTick()
	{
		return client.getTickCount();
	}

	int getReserveFlashAlpha()
	{
		if (!config.reserveWarningFlash() || reserveFlashStartedMillis < 0L)
		{
			return 0;
		}

		long elapsed = System.currentTimeMillis() - reserveFlashStartedMillis;
		if (elapsed < 0L || elapsed >= RESERVE_FLASH_DURATION_MILLIS)
		{
			reserveFlashStartedMillis = -1L;
			return 0;
		}

		double pulse = Math.pow(Math.sin(Math.PI * elapsed / 400d), 2d);
		return (int) Math.round(config.flashIntensity() * pulse);
	}

	CombatStats getStats(CombatStatsPeriod period)
	{
		return data.getStats(period);
	}

	List<FightResult> getHistory()
	{
		return data.getHistory();
	}

	List<LoadoutAggregate> getLoadoutsForNpc(int npcId)
	{
		return data.getLoadoutsForNpc(npcId);
	}

	EncounterAggregate getEncounter(int npcId)
	{
		return data.getAllTimeEncounter(npcId);
	}

	WeaponMastery getWeaponMastery(int weaponId)
	{
		return data.getWeaponMastery(weaponId);
	}

	java.util.Map<Integer, WeaponMastery> getWeaponMasteries()
	{
		return data.getWeaponMasteries();
	}

	String formatTicks(int ticks)
	{
		long totalMillis = Math.max(1, ticks) * 600L;
		long minutes = totalMillis / 60_000L;
		double seconds = (totalMillis % 60_000L) / 1_000d;
		return minutes > 0
			? minutes + ":" + String.format("%04.1f", seconds)
			: String.format("%.1fs", seconds);
	}

	String formatGp(long value)
	{
		return QuantityFormatter.quantityToStackSize(Math.max(0L, value)) + " gp";
	}
}
