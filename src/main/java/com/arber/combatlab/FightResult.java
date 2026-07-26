package com.arber.combatlab;

final class FightResult
{
	private long finishedAt;
	private int npcId;
	private String npcName;
	private String loadoutKey;
	private String loadoutLabel;
	private int weaponId;
	private String weaponName;
	private int durationTicks;
	private int damageDealt;
	private int damageTaken;
	private int splats;
	private int zeroSplats;
	private int maxHit;
	private int foodUsed;
	private int potionDoses;
	private long supplyCost;
	private FightOutcome outcome;
	private FightGrade grade;
	private int score;
	private boolean personalBest;

	FightResult()
	{
	}

	FightResult(
		long finishedAt,
		int npcId,
		String npcName,
		LoadoutSnapshot loadout,
		int durationTicks,
		int damageDealt,
		int damageTaken,
		int splats,
		int zeroSplats,
		int maxHit,
		int foodUsed,
		int potionDoses,
		long supplyCost,
		FightOutcome outcome)
	{
		this.finishedAt = finishedAt;
		this.npcId = npcId;
		this.npcName = npcName;
		this.loadoutKey = loadout.getKey();
		this.loadoutLabel = loadout.getLabel();
		this.weaponId = loadout.getWeaponId();
		this.weaponName = loadout.getWeaponName();
		this.durationTicks = Math.max(1, durationTicks);
		this.damageDealt = Math.max(0, damageDealt);
		this.damageTaken = Math.max(0, damageTaken);
		this.splats = Math.max(0, splats);
		this.zeroSplats = Math.max(0, zeroSplats);
		this.maxHit = Math.max(0, maxHit);
		this.foodUsed = Math.max(0, foodUsed);
		this.potionDoses = Math.max(0, potionDoses);
		this.supplyCost = Math.max(0L, supplyCost);
		this.outcome = outcome;
		this.grade = FightGrade.C;
	}

	void assess(FightGrade grade, int score, boolean personalBest)
	{
		this.grade = grade;
		this.score = score;
		this.personalBest = personalBest;
	}

	double getDps()
	{
		return damageDealt / Math.max(0.6d, durationTicks * 0.6d);
	}

	double getNonZeroRate()
	{
		return splats <= 0 ? 0d : (splats - zeroSplats) * 100d / splats;
	}

	long getFinishedAt()
	{
		return finishedAt;
	}

	int getNpcId()
	{
		return npcId;
	}

	String getNpcName()
	{
		return npcName == null ? "Unknown" : npcName;
	}

	String getLoadoutKey()
	{
		return loadoutKey == null ? "unknown" : loadoutKey;
	}

	String getLoadoutLabel()
	{
		return loadoutLabel == null ? "Unknown loadout" : loadoutLabel;
	}

	int getWeaponId()
	{
		return weaponId;
	}

	String getWeaponName()
	{
		return weaponName == null ? "Unknown" : weaponName;
	}

	int getDurationTicks()
	{
		return durationTicks;
	}

	int getDamageDealt()
	{
		return damageDealt;
	}

	int getDamageTaken()
	{
		return damageTaken;
	}

	int getSplats()
	{
		return splats;
	}

	int getZeroSplats()
	{
		return zeroSplats;
	}

	int getMaxHit()
	{
		return maxHit;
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

	FightOutcome getOutcome()
	{
		return outcome == null ? FightOutcome.DISENGAGED : outcome;
	}

	FightGrade getGrade()
	{
		return grade == null ? FightGrade.C : grade;
	}

	int getScore()
	{
		return score;
	}

	boolean isPersonalBest()
	{
		return personalBest;
	}
}
