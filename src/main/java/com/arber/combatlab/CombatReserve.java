package com.arber.combatlab;

final class CombatReserve
{
	private final int healing;
	private final int prayer;
	private final int foodItems;
	private final int prayerItems;
	private final int ammo;
	private final String ammoName;
	private final int specialEnergy;

	CombatReserve(
		int healing,
		int prayer,
		int foodItems,
		int prayerItems,
		int ammo,
		String ammoName,
		int specialEnergy)
	{
		this.healing = Math.max(0, healing);
		this.prayer = Math.max(0, prayer);
		this.foodItems = Math.max(0, foodItems);
		this.prayerItems = Math.max(0, prayerItems);
		this.ammo = Math.max(0, ammo);
		this.ammoName = ammoName == null ? "" : ammoName;
		this.specialEnergy = Math.max(0, Math.min(100, specialEnergy));
	}

	static CombatReserve empty()
	{
		return new CombatReserve(0, 0, 0, 0, 0, "", 0);
	}

	int getHealing()
	{
		return healing;
	}

	int getPrayer()
	{
		return prayer;
	}

	int getFoodItems()
	{
		return foodItems;
	}

	int getPrayerItems()
	{
		return prayerItems;
	}

	int getAmmo()
	{
		return ammo;
	}

	String getAmmoName()
	{
		return ammoName;
	}

	int getSpecialEnergy()
	{
		return specialEnergy;
	}
}
