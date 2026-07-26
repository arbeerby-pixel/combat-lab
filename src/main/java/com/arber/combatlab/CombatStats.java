package com.arber.combatlab;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class CombatStats
{
	private String periodId;
	private long fights;
	private long kills;
	private long deaths;
	private long totalTicks;
	private long damageDealt;
	private long damageTaken;
	private long supplyCost;
	private int bestScore;
	private int maxHit;
	private Map<Integer, EncounterAggregate> encounters = new HashMap<>();
	private Map<String, LoadoutAggregate> loadouts = new HashMap<>();

	CombatStats()
	{
	}

	CombatStats(String periodId)
	{
		this.periodId = periodId;
	}

	void add(FightResult result)
	{
		fights++;
		if (result.getOutcome() == FightOutcome.VICTORY)
		{
			kills++;
		}
		else if (result.getOutcome() == FightOutcome.DEATH)
		{
			deaths++;
		}

		totalTicks += result.getDurationTicks();
		damageDealt += result.getDamageDealt();
		damageTaken += result.getDamageTaken();
		supplyCost += result.getSupplyCost();
		bestScore = Math.max(bestScore, result.getScore());
		maxHit = Math.max(maxHit, result.getMaxHit());

		encounters.computeIfAbsent(
			result.getNpcId(),
			ignored -> new EncounterAggregate(result.getNpcId(), result.getNpcName()))
			.add(result);
		String loadoutMapKey = loadoutMapKey(result.getNpcId(), result.getLoadoutKey());
		loadouts.computeIfAbsent(loadoutMapKey, ignored -> new LoadoutAggregate(result)).add(result);
	}

	EncounterAggregate getEncounter(int npcId)
	{
		return encounters.get(npcId);
	}

	List<LoadoutAggregate> getLoadoutsForNpc(int npcId)
	{
		String prefix = npcId + "|";
		List<LoadoutAggregate> result = new ArrayList<>();
		for (Map.Entry<String, LoadoutAggregate> entry : loadouts.entrySet())
		{
			if (entry.getKey().startsWith(prefix))
			{
				result.add(entry.getValue());
			}
		}
		result.sort(Comparator.comparingLong(LoadoutAggregate::getFights).reversed());
		return result;
	}

	private static String loadoutMapKey(int npcId, String loadoutKey)
	{
		return npcId + "|" + loadoutKey;
	}

	String getPeriodId()
	{
		return periodId;
	}

	long getFights()
	{
		return fights;
	}

	long getKills()
	{
		return kills;
	}

	long getDeaths()
	{
		return deaths;
	}

	double getAverageDps()
	{
		return damageDealt / Math.max(0.6d, totalTicks * 0.6d);
	}

	long getDamageDealt()
	{
		return damageDealt;
	}

	long getDamageTaken()
	{
		return damageTaken;
	}

	long getSupplyCost()
	{
		return supplyCost;
	}

	int getBestScore()
	{
		return bestScore;
	}

	int getMaxHit()
	{
		return maxHit;
	}

	void sanitize()
	{
		if (encounters == null)
		{
			encounters = new HashMap<>();
		}
		if (loadouts == null)
		{
			loadouts = new HashMap<>();
		}
	}
}
