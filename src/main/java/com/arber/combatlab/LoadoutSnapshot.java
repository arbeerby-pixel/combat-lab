package com.arber.combatlab;

import java.util.Arrays;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.client.game.ItemManager;

final class LoadoutSnapshot
{
	private final String key;
	private final String label;
	private final int weaponId;
	private final String weaponName;

	LoadoutSnapshot(String key, String label, int weaponId, String weaponName)
	{
		this.key = key;
		this.label = label;
		this.weaponId = weaponId;
		this.weaponName = weaponName;
	}

	static LoadoutSnapshot capture(ItemContainer equipment, ItemManager itemManager)
	{
		if (equipment == null || equipment.getItems() == null)
		{
			return new LoadoutSnapshot("unarmed", "Unarmed", -1, "Unarmed");
		}

		Item[] items = equipment.getItems();
		int[] ids = new int[items.length];
		Arrays.fill(ids, -1);
		for (int i = 0; i < items.length; i++)
		{
			Item item = items[i];
			if (item != null && item.getId() > 0 && item.getQuantity() > 0)
			{
				ids[i] = itemManager.canonicalize(item.getId());
			}
		}

		int weaponSlot = EquipmentInventorySlot.WEAPON.getSlotIdx();
		int weaponId = weaponSlot >= 0 && weaponSlot < ids.length ? ids[weaponSlot] : -1;
		String weaponName = weaponId > 0
			? itemManager.getItemComposition(weaponId).getName()
			: "Unarmed";
		int hash = Arrays.hashCode(ids);
		String key = weaponId + "-" + Integer.toUnsignedString(hash, 36);
		String suffix = Integer.toUnsignedString(hash, 36).toUpperCase();
		if (suffix.length() > 4)
		{
			suffix = suffix.substring(suffix.length() - 4);
		}
		return new LoadoutSnapshot(key, weaponName + " [" + suffix + "]", weaponId, weaponName);
	}

	String getKey()
	{
		return key;
	}

	String getLabel()
	{
		return label;
	}

	int getWeaponId()
	{
		return weaponId;
	}

	String getWeaponName()
	{
		return weaponName;
	}
}
