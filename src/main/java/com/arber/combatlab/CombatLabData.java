package com.arber.combatlab;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class CombatLabData
{
	private Map<CombatStatsPeriod, CombatStats> stats = new EnumMap<>(CombatStatsPeriod.class);
	private List<FightResult> history = new ArrayList<>();
	private Map<Integer, WeaponMastery> weaponMasteries = new HashMap<>();

	CombatLabData()
	{
		sanitize(LocalDate.now());
	}

	void add(FightResult result, int historyLimit)
	{
		LocalDate today = LocalDate.now();
		sanitize(today);
		for (CombatStatsPeriod period : CombatStatsPeriod.values())
		{
			stats.get(period).add(result);
		}

		history.add(0, result);
		while (history.size() > Math.max(25, historyLimit))
		{
			history.remove(history.size() - 1);
		}

		if (result.getWeaponId() > 0)
		{
			weaponMasteries.computeIfAbsent(
				result.getWeaponId(),
				ignored -> new WeaponMastery(result.getWeaponId(), result.getWeaponName()))
				.add(result);
		}
	}

	void sanitize(LocalDate date)
	{
		if (stats == null)
		{
			stats = new EnumMap<>(CombatStatsPeriod.class);
		}
		if (history == null)
		{
			history = new ArrayList<>();
		}
		if (weaponMasteries == null)
		{
			weaponMasteries = new HashMap<>();
		}

		for (CombatStatsPeriod period : CombatStatsPeriod.values())
		{
			String expectedId = period.getCurrentId(date);
			CombatStats value = stats.get(period);
			if (value == null || !expectedId.equals(value.getPeriodId()))
			{
				stats.put(period, new CombatStats(expectedId));
			}
			else
			{
				value.sanitize();
			}
		}

		for (WeaponMastery mastery : weaponMasteries.values())
		{
			mastery.sanitize();
		}
	}

	CombatStats getStats(CombatStatsPeriod period)
	{
		sanitize(LocalDate.now());
		return stats.get(period);
	}

	EncounterAggregate getAllTimeEncounter(int npcId)
	{
		return getStats(CombatStatsPeriod.ALL_TIME).getEncounter(npcId);
	}

	List<FightResult> getHistory()
	{
		return new ArrayList<>(history);
	}

	List<LoadoutAggregate> getLoadoutsForNpc(int npcId)
	{
		return getStats(CombatStatsPeriod.ALL_TIME).getLoadoutsForNpc(npcId);
	}

	WeaponMastery getWeaponMastery(int weaponId)
	{
		WeaponMastery mastery = weaponMasteries.get(weaponId);
		if (mastery != null)
		{
			mastery.sanitize();
		}
		return mastery;
	}

	Map<Integer, WeaponMastery> getWeaponMasteries()
	{
		return new HashMap<>(weaponMasteries);
	}

	void clearHistory()
	{
		history.clear();
	}

	void resetAll()
	{
		stats.clear();
		history.clear();
		weaponMasteries.clear();
		sanitize(LocalDate.now());
	}
}
