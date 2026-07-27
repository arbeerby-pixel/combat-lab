package com.arber.combatlab;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.VarPlayer;
import net.runelite.client.game.ItemManager;

final class CombatReserveCalculator
{
	private static final Pattern DOSE_PATTERN = Pattern.compile("\\(([1-4])\\)$");

	private final Client client;
	private final ItemManager itemManager;

	@Inject
	CombatReserveCalculator(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	CombatReserve calculate()
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		int healing = 0;
		int prayer = 0;
		int foodItems = 0;
		int prayerItems = 0;
		int hitpointsLevel = Math.max(1, client.getRealSkillLevel(Skill.HITPOINTS));
		int prayerLevel = Math.max(1, client.getRealSkillLevel(Skill.PRAYER));
		if (inventory != null && inventory.getItems() != null)
		{
			for (Item item : inventory.getItems())
			{
				if (item == null || item.getId() <= 0 || item.getQuantity() <= 0)
				{
					continue;
				}

				String itemName = itemManager.getItemComposition(item.getId()).getName();
				SupplyRestoration restoration = estimateRestoration(itemName, hitpointsLevel, prayerLevel);
				if (restoration.getHealing() > 0)
				{
					healing += restoration.getHealing() * item.getQuantity();
					foodItems += item.getQuantity();
				}
				if (restoration.getPrayer() > 0)
				{
					prayer += restoration.getPrayer() * item.getQuantity();
					prayerItems += item.getQuantity();
				}
			}
		}

		int ammo = 0;
		String ammoName = "";
		ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);
		if (equipment != null && equipment.getItems() != null)
		{
			int slot = EquipmentInventorySlot.AMMO.getSlotIdx();
			Item[] items = equipment.getItems();
			if (slot >= 0 && slot < items.length)
			{
				Item equippedAmmo = items[slot];
				if (equippedAmmo != null && equippedAmmo.getId() > 0 && equippedAmmo.getQuantity() > 0)
				{
					ammo = equippedAmmo.getQuantity();
					ammoName = itemManager.getItemComposition(equippedAmmo.getId()).getName();
				}
			}
		}

		int specialEnergy = client.getVarpValue(VarPlayer.SPECIAL_ATTACK_PERCENT) / 10;
		return new CombatReserve(healing, prayer, foodItems, prayerItems, ammo, ammoName, specialEnergy);
	}

	static SupplyRestoration estimateRestoration(String rawItemName, int hitpointsLevel, int prayerLevel)
	{
		String name = rawItemName == null ? "" : rawItemName.trim().toLowerCase(Locale.ROOT);
		int doses = extractDoses(name);
		int safeHitpoints = Math.max(1, hitpointsLevel);
		int safePrayer = Math.max(1, prayerLevel);

		if (name.contains("saradomin brew"))
		{
			return healing((int) (safeHitpoints * 0.15) + 2, doses);
		}
		if (name.contains("super restore") || name.contains("revitalisation"))
		{
			int healingPerDose = name.contains("mix") ? 6 : 0;
			return new SupplyRestoration(healingPerDose * doses, ((int) (safePrayer * 0.25) + 8) * doses);
		}
		if (name.contains("sanfew serum"))
		{
			return prayer((int) (safePrayer * 0.30) + 4, doses);
		}
		if (name.contains("prayer potion") || name.contains("prayer mix"))
		{
			int healingPerDose = name.contains("mix") ? 6 : 0;
			return new SupplyRestoration(healingPerDose * doses, ((int) (safePrayer * 0.25) + 7) * doses);
		}
		if (name.contains("ancient brew") || name.contains("forgotten brew"))
		{
			return prayer((int) (safePrayer * 0.10) + 2, doses);
		}
		if (name.contains("guthix rest"))
		{
			return healing(5, doses);
		}
		if (name.contains("sunlight moth"))
		{
			return new SupplyRestoration(8 * doses, ((int) (safePrayer * 0.20) + 6) * doses);
		}
		if (name.contains("moonlight moth"))
		{
			return prayer(22, doses);
		}

		String baseName = DOSE_PATTERN.matcher(name).replaceFirst("").trim();
		switch (baseName)
		{
			case "anglerfish":
			case "blighted anglerfish":
				return healing(anglerfishHealing(safeHitpoints), 1);
			case "manta ray":
			case "blighted manta ray":
			case "dark crab":
			case "tuna potato":
				return healing(22, 1);
			case "sea turtle":
				return healing(21, 1);
			case "shark":
			case "blighted shark":
			case "cooked sunfish":
				return healing(20, 1);
			case "cooked karambwan":
			case "blighted karambwan":
				return healing(18, 1);
			case "monkfish":
				return healing(16, 1);
			case "swordfish":
				return healing(14, 1);
			case "bass":
				return healing(13, 1);
			case "lobster":
				return healing(12, 1);
			case "tuna":
				return healing(10, 1);
			case "salmon":
				return healing(9, 1);
			case "trout":
				return healing(7, 1);
			case "summer pie":
			case "wild pie":
				return healing(22, 1);
			case "half a summer pie":
			case "half a wild pie":
				return healing(11, 1);
			case "pineapple pizza":
				return healing(22, 1);
			case "half pineapple pizza":
				return healing(11, 1);
			case "anchovy pizza":
				return healing(18, 1);
			case "half anchovy pizza":
				return healing(9, 1);
			case "meat pizza":
				return healing(16, 1);
			case "half meat pizza":
				return healing(8, 1);
			case "plain pizza":
				return healing(14, 1);
			case "half plain pizza":
				return healing(7, 1);
			case "chocolate cake":
				return healing(15, 1);
			case "2/3 chocolate cake":
				return healing(10, 1);
			case "chocolate slice":
				return healing(5, 1);
			case "cake":
				return healing(12, 1);
			case "2/3 cake":
				return healing(8, 1);
			case "slice of cake":
				return healing(4, 1);
			default:
				return SupplyRestoration.empty();
		}
	}

	private static int extractDoses(String name)
	{
		Matcher matcher = DOSE_PATTERN.matcher(name);
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 1;
	}

	private static int anglerfishHealing(int hitpointsLevel)
	{
		int bonus;
		if (hitpointsLevel <= 24)
		{
			bonus = 2;
		}
		else if (hitpointsLevel <= 49)
		{
			bonus = 4;
		}
		else if (hitpointsLevel <= 74)
		{
			bonus = 6;
		}
		else if (hitpointsLevel <= 92)
		{
			bonus = 8;
		}
		else
		{
			bonus = 13;
		}
		return hitpointsLevel / 10 + bonus;
	}

	private static SupplyRestoration healing(int perPortion, int portions)
	{
		return new SupplyRestoration(perPortion * portions, 0);
	}

	private static SupplyRestoration prayer(int perPortion, int portions)
	{
		return new SupplyRestoration(0, perPortion * portions);
	}

	static final class SupplyRestoration
	{
		private static final SupplyRestoration EMPTY = new SupplyRestoration(0, 0);
		private final int healing;
		private final int prayer;

		SupplyRestoration(int healing, int prayer)
		{
			this.healing = Math.max(0, healing);
			this.prayer = Math.max(0, prayer);
		}

		static SupplyRestoration empty()
		{
			return EMPTY;
		}

		int getHealing()
		{
			return healing;
		}

		int getPrayer()
		{
			return prayer;
		}
	}
}
