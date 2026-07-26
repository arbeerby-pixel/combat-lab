package com.arber.combatlab;

final class FightSession
{
	private final int npcId;
	private final String npcName;
	private final int startedTick;
	private final LoadoutSnapshot loadout;
	private int lastActivityTick;
	private int damageDealt;
	private int damageTaken;
	private int splats;
	private int zeroSplats;
	private int maxHit;
	private int foodUsed;
	private int potionDoses;
	private long supplyCost;

	FightSession(int npcId, String npcName, int startedTick, LoadoutSnapshot loadout)
	{
		this.npcId = npcId;
		this.npcName = npcName;
		this.startedTick = startedTick;
		this.lastActivityTick = startedTick;
		this.loadout = loadout;
	}

	void recordOutgoing(int amount, int tick)
	{
		damageDealt += Math.max(0, amount);
		splats++;
		if (amount <= 0)
		{
			zeroSplats++;
		}
		maxHit = Math.max(maxHit, amount);
		lastActivityTick = tick;
	}

	void recordIncoming(int amount, int tick)
	{
		damageTaken += Math.max(0, amount);
		lastActivityTick = tick;
	}

	void recordFood(long cost, int tick)
	{
		foodUsed++;
		supplyCost += Math.max(0L, cost);
		lastActivityTick = tick;
	}

	void recordPotion(long cost, int tick)
	{
		potionDoses++;
		supplyCost += Math.max(0L, cost);
		lastActivityTick = tick;
	}

	FightResult finish(int currentTick, FightOutcome outcome)
	{
		return new FightResult(
			System.currentTimeMillis(),
			npcId,
			npcName,
			loadout,
			Math.max(1, currentTick - startedTick + 1),
			damageDealt,
			damageTaken,
			splats,
			zeroSplats,
			maxHit,
			foodUsed,
			potionDoses,
			supplyCost,
			outcome);
	}

	int getNpcId()
	{
		return npcId;
	}

	String getNpcName()
	{
		return npcName;
	}

	int getStartedTick()
	{
		return startedTick;
	}

	int getLastActivityTick()
	{
		return lastActivityTick;
	}

	int getDamageDealt()
	{
		return damageDealt;
	}

	int getDamageTaken()
	{
		return damageTaken;
	}

	int getFoodUsed()
	{
		return foodUsed;
	}

	int getPotionDoses()
	{
		return potionDoses;
	}

	long getSupplyCost()
	{
		return supplyCost;
	}

	LoadoutSnapshot getLoadout()
	{
		return loadout;
	}
}
