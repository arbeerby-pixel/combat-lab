package com.arber.combatlab;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WeaponMasteryTest
{
	@Test
	public void masteryTracksDamageKillsAndSpecies()
	{
		LoadoutSnapshot loadout = new LoadoutSnapshot("4151-a", "Abyssal whip [A]", 4151, "Abyssal whip");
		WeaponMastery mastery = new WeaponMastery(4151, "Abyssal whip");
		FightResult result = new FightResult(
			System.currentTimeMillis(),
			1,
			"Abyssal demon",
			loadout,
			50,
			150,
			0,
			5,
			0,
			42,
			0,
			0,
			0,
			FightOutcome.VICTORY);
		mastery.add(result);

		assertEquals(150L, mastery.getDamage());
		assertEquals(1L, mastery.getKills());
		assertEquals(42, mastery.getMaxHit());
		assertEquals(1, mastery.getUniqueNpcCount());
		assertTrue(mastery.getLevel() >= 1);
	}
}
