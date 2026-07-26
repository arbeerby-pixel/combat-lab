package com.arber.combatlab;

enum FightOutcome
{
	VICTORY("Victory"),
	DEATH("Death"),
	DISENGAGED("Disengaged");

	private final String displayName;

	FightOutcome(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
