package com.arber.combatlab;

final class EncounterAggregate
{
	private int npcId;
	private String npcName;
	private long fights;
	private long kills;
	private long deaths;
	private long totalTicks;
	private long totalDamageDealt;
	private long totalDamageTaken;
	private long totalSupplyCost;
	private int bestTicks;
	private int bestScore;
	private int maxHit;

	EncounterAggregate()
	{
	}

	EncounterAggregate(int npcId, String npcName)
	{
		this.npcId = npcId;
		this.npcName = npcName;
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
		else if (result.getOutcome() == FightOutcome.DEATH)
		{
			deaths++;
		}

		totalTicks += result.getDurationTicks();
		totalDamageDealt += result.getDamageDealt();
		totalDamageTaken += result.getDamageTaken();
		totalSupplyCost += result.getSupplyCost();
		bestScore = Math.max(bestScore, result.getScore());
		maxHit = Math.max(maxHit, result.getMaxHit());
		npcName = result.getNpcName();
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
		return totalDamageDealt / Math.max(0.6d, totalTicks * 0.6d);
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

	int getBestScore()
	{
		return bestScore;
	}

	int getMaxHit()
	{
		return maxHit;
	}

	int getNpcId()
	{
		return npcId;
	}

	String getNpcName()
	{
		return npcName == null ? "Unknown" : npcName;
	}
}
