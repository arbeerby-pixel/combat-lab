package com.arber.combatlab;

public enum CombatLabPanelMode
{
	SIMPLE("Simple"),
	ANALYST("Analyst");

	private final String displayName;

	CombatLabPanelMode(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
