package com.arber.combatlab;

final class LoadoutAggregate
{
	private String key;
	private String label;
	private String weaponName;
	private long fights;
	private long kills;
	private long totalTicks;
	private long totalDamage;
	private long totalDamageTaken;
	private long totalSupplyCost;
	private int bestTicks;

	LoadoutAggregate()
	{
	}

	LoadoutAggregate(FightResult result)
	{
		this.key = result.getLoadoutKey();
		this.label = result.getLoadoutLabel();
		this.weaponName = result.getWeaponName();
	}

	void add(FightResult result)
	{
		fights++;
		if (result.getOutcome() == FightOutcome.VICTORY)
		{
			kills++;
			if (bestTicks <= 0 || result.getDurationTicks() < bestTicks)
			{
				bestTicks = result.getDurationTicks();
			}
		}
		totalTicks += result.getDurationTicks();
		totalDamage += result.getDamageDealt();
		totalDamageTaken += result.getDamageTaken();
		totalSupplyCost += result.getSupplyCost();
		label = result.getLoadoutLabel();
		weaponName = result.getWeaponName();
	}

	String getKey()
	{
		return key == null ? "unknown" : key;
	}

	String getLabel()
	{
		return label == null ? "Unknown loadout" : label;
	}

	String getWeaponName()
	{
		return weaponName == null ? "Unknown" : weaponName;
	}

	long getFights()
	{
		return fights;
	}

	long getKills()
	{
		return kills;
	}

	double getAverageDps()
	{
		return totalDamage / Math.max(0.6d, totalTicks * 0.6d);
	}

	double getAverageTicks()
	{
		return fights <= 0 ? 0d : (double) totalTicks / fights;
	}

	long getAverageDamageTaken()
	{
		return fights <= 0 ? 0L : totalDamageTaken / fights;
	}

	long getAverageSupplyCost()
	{
		return fights <= 0 ? 0L : totalSupplyCost / fights;
	}

	int getBestTicks()
	{
		return bestTicks;
	}
}
