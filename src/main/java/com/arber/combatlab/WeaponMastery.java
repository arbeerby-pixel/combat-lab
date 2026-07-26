package com.arber.combatlab;

import java.util.HashSet;
import java.util.Set;

final class WeaponMastery
{
	private int weaponId;
	private String weaponName;
	private long damage;
	private long kills;
	private int maxHit;
	private Set<Integer> npcIds = new HashSet<>();

	WeaponMastery()
	{
	}

	WeaponMastery(int weaponId, String weaponName)
	{
		this.weaponId = weaponId;
		this.weaponName = weaponName;
	}

	void add(FightResult result)
	{
		damage += result.getDamageDealt();
		if (result.getOutcome() == FightOutcome.VICTORY)
		{
			kills++;
			npcIds.add(result.getNpcId());
		}
		maxHit = Math.max(maxHit, result.getMaxHit());
		weaponName = result.getWeaponName();
	}

	long getMasteryPoints()
	{
		return damage + kills * 100L + npcIds.size() * 500L + maxHit * 20L;
	}

	int getLevel()
	{
		return Math.min(99, 1 + (int) Math.floor(Math.sqrt(getMasteryPoints() / 250d)));
	}

	int getWeaponId()
	{
		return weaponId;
	}

	String getWeaponName()
	{
		return weaponName == null ? "Unknown" : weaponName;
	}

	long getDamage()
	{
		return damage;
	}

	long getKills()
	{
		return kills;
	}

	int getMaxHit()
	{
		return maxHit;
	}

	int getUniqueNpcCount()
	{
		return npcIds == null ? 0 : npcIds.size();
	}

	void sanitize()
	{
		if (npcIds == null)
		{
			npcIds = new HashSet<>();
		}
	}
}
