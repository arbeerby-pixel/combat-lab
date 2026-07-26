package com.arber.combatlab;

import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.VarPlayer;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.itemstats.Effect;
import net.runelite.client.plugins.itemstats.ItemStatChangesService;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.StatsChanges;

final class CombatReserveCalculator
{
	private final Client client;
	private final ItemManager itemManager;
	private final ItemStatChangesService itemStatChangesService;

	@Inject
	CombatReserveCalculator(Client client, ItemManager itemManager, ItemStatChangesService itemStatChangesService)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.itemStatChangesService = itemStatChangesService;
	}

	CombatReserve calculate()
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		int healing = 0;
		int prayer = 0;
		int foodItems = 0;
		int prayerItems = 0;
		if (inventory != null && inventory.getItems() != null)
		{
			for (Item item : inventory.getItems())
			{
				if (item == null || item.getId() <= 0 || item.getQuantity() <= 0)
				{
					continue;
				}

				Effect effect = itemStatChangesService.getItemStatChanges(item.getId());
				if (effect == null)
				{
					continue;
				}

				try
				{
					StatsChanges changes = effect.calculate(client);
					if (changes == null || changes.getStatChanges() == null)
					{
						continue;
					}

					int itemHealing = 0;
					int itemPrayer = 0;
					for (StatChange change : changes.getStatChanges())
					{
						if (change == null || change.getStat() == null)
						{
							continue;
						}

						String statName = change.getStat().getName();
						if ("Hitpoints".equalsIgnoreCase(statName))
						{
							itemHealing += Math.max(0, change.getTheoretical());
						}
						else if ("Prayer".equalsIgnoreCase(statName))
						{
							itemPrayer += Math.max(0, change.getTheoretical());
						}
					}

					if (itemHealing > 0)
					{
						healing += itemHealing * item.getQuantity();
						foodItems += item.getQuantity();
					}
					if (itemPrayer > 0)
					{
						prayer += itemPrayer * item.getQuantity();
						prayerItems += item.getQuantity();
					}
				}
				catch (RuntimeException ignored)
				{
					// Some context-sensitive effects cannot be calculated outside their activity.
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
}
