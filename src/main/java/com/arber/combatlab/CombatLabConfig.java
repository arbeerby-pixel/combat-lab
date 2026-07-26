package com.arber.combatlab;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(CombatLabConfig.GROUP)
public interface CombatLabConfig extends Config
{
	String GROUP = "combatLab";

	@ConfigSection(
		name = "Tracking",
		description = "Configure automatic fight tracking.",
		position = 0
	)
	String trackingSection = "tracking";

	@ConfigSection(
		name = "Live HUD",
		description = "Configure the live combat overlay.",
		position = 1
	)
	String hudSection = "hud";

	@ConfigSection(
		name = "Kill cards",
		description = "Configure post-fight result cards.",
		position = 2
	)
	String killCardSection = "killCards";

	@ConfigSection(
		name = "Combat reserve",
		description = "Configure healing and prayer reserve helpers.",
		position = 3
	)
	String reserveSection = "reserve";

	@ConfigSection(
		name = "Alerts",
		description = "Configure record and reserve alerts.",
		position = 4
	)
	String alertSection = "alerts";

	@ConfigSection(
		name = "Panel and data",
		description = "Configure history and statistics.",
		position = 5
	)
	String dataSection = "data";

	@ConfigItem(
		keyName = "trackFights",
		name = "Track fights",
		description = "Automatically track combat with NPCs.",
		section = trackingSection,
		position = 0
	)
	default boolean trackFights()
	{
		return true;
	}

	@Range(min = 1, max = 200)
	@ConfigItem(
		keyName = "minimumDamage",
		name = "Minimum damage",
		description = "Ignore disengaged encounters below this amount of damage.",
		section = trackingSection,
		position = 1
	)
	default int minimumDamage()
	{
		return 10;
	}

	@Range(min = 5, max = 50)
	@ConfigItem(
		keyName = "disengageTicks",
		name = "Disengage delay",
		description = "End a fight after this many inactive game ticks.",
		section = trackingSection,
		position = 2
	)
	default int disengageTicks()
	{
		return 12;
	}

	@ConfigItem(
		keyName = "storeDisengaged",
		name = "Store disengaged fights",
		description = "Keep meaningful fights that end without a kill or death.",
		section = trackingSection,
		position = 3
	)
	default boolean storeDisengaged()
	{
		return false;
	}

	@ConfigItem(
		keyName = "trackSupplyCost",
		name = "Track supply cost",
		description = "Count food and potion doses consumed during the active fight.",
		section = trackingSection,
		position = 4
	)
	default boolean trackSupplyCost()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showLiveHud",
		name = "Live combat HUD",
		description = "Show fight time, damage, DPS, supplies, reserve, and special energy.",
		section = hudSection,
		position = 0
	)
	default boolean showLiveHud()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showLoadoutInHud",
		name = "Show loadout",
		description = "Show the detected weapon and equipment signature in the live HUD.",
		section = hudSection,
		position = 1
	)
	default boolean showLoadoutInHud()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showKillCards",
		name = "Kill cards",
		description = "Show a result card after kills and deaths.",
		section = killCardSection,
		position = 0
	)
	default boolean showKillCards()
	{
		return true;
	}

	@Range(min = 3, max = 30)
	@ConfigItem(
		keyName = "killCardSeconds",
		name = "Card duration",
		description = "How long a result card remains visible.",
		section = killCardSection,
		position = 1
	)
	default int killCardSeconds()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "showDisengagedCards",
		name = "Disengaged cards",
		description = "Also show cards for stored fights that ended without a kill.",
		section = killCardSection,
		position = 2
	)
	default boolean showDisengagedCards()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showReserveInfobox",
		name = "Combat reserve",
		description = "Show estimated healing and prayer restoration remaining in inventory.",
		section = reserveSection,
		position = 0
	)
	default boolean showReserveInfobox()
	{
		return true;
	}

	@Range(min = 0, max = 500)
	@ConfigItem(
		keyName = "lowHealingThreshold",
		name = "Low healing threshold",
		description = "Warn when a fight consumes your healing reserve below this value. Set 0 to disable.",
		section = reserveSection,
		position = 1
	)
	default int lowHealingThreshold()
	{
		return 40;
	}

	@ConfigItem(
		keyName = "reserveWarningFlash",
		name = "Reserve screen flash",
		description = "Flash the viewport when healing reserve crosses the configured threshold.",
		section = alertSection,
		position = 0
	)
	default boolean reserveWarningFlash()
	{
		return true;
	}

	@Range(min = 10, max = 120)
	@ConfigItem(
		keyName = "flashIntensity",
		name = "Flash intensity",
		description = "Opacity of the low-reserve screen flash.",
		section = alertSection,
		position = 1
	)
	default int flashIntensity()
	{
		return 55;
	}

	@ConfigItem(
		keyName = "reserveNotification",
		name = "Reserve notification",
		description = "Send a RuneLite notification when healing reserve becomes low.",
		section = alertSection,
		position = 2
	)
	default boolean reserveNotification()
	{
		return false;
	}

	@ConfigItem(
		keyName = "personalBestNotification",
		name = "Personal best alert",
		description = "Notify when a victorious fight sets a new personal best.",
		section = alertSection,
		position = 3
	)
	default boolean personalBestNotification()
	{
		return true;
	}

	@ConfigItem(
		keyName = "masteryNotification",
		name = "Mastery level alert",
		description = "Notify when the equipped weapon gains a mastery level.",
		section = alertSection,
		position = 4
	)
	default boolean masteryNotification()
	{
		return true;
	}

	@ConfigItem(
		keyName = "examineStats",
		name = "Personal examine stats",
		description = "Add your combat record to chat when examining an NPC you have fought.",
		section = dataSection,
		position = 0
	)
	default boolean examineStats()
	{
		return true;
	}

	@ConfigItem(
		keyName = "panelMode",
		name = "Panel mode",
		description = "Analyst mode shows detailed loadout comparisons and encounter history.",
		section = dataSection,
		position = 1
	)
	default CombatLabPanelMode panelMode()
	{
		return CombatLabPanelMode.ANALYST;
	}

	@Range(min = 25, max = 500)
	@ConfigItem(
		keyName = "historyLimit",
		name = "History limit",
		description = "Maximum number of individual fights kept in local history.",
		section = dataSection,
		position = 2
	)
	default int historyLimit()
	{
		return 250;
	}

	@ConfigItem(
		keyName = "priceSource",
		name = "Price source",
		description = "Choose the price source used for combat supply costs.",
		section = dataSection,
		position = 3
	)
	default CombatLabPriceSource priceSource()
	{
		return CombatLabPriceSource.GE_GUIDE;
	}

	@ConfigItem(
		keyName = "savedDataV1",
		name = "",
		description = "",
		hidden = true
	)
	default String savedData()
	{
		return "";
	}
}
