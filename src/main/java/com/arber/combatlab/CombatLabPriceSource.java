package com.arber.combatlab;

public enum CombatLabPriceSource
{
	GE_GUIDE("GE guide prices"),
	RUNELITE("RuneLite prices");

	private final String displayName;

	CombatLabPriceSource(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
