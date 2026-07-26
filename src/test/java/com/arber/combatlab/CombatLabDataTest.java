package com.arber.combatlab;

import com.google.gson.Gson;
import java.time.LocalDate;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CombatLabDataTest
{
	private static final LoadoutSnapshot LOADOUT =
		new LoadoutSnapshot("12926-xyz", "Toxic blowpipe [XYZ]", 12926, "Toxic blowpipe");

	@Test
	public void dataSurvivesJsonRoundTrip()
	{
		CombatLabData data = new CombatLabData();
		FightResult result = result(FightOutcome.VICTORY, 90, 450);
		result.assess(FightGrade.S, 94, true);
		data.add(result, 250);

		String json = new Gson().toJson(data);
		CombatLabData restored = new Gson().fromJson(json, CombatLabData.class);
		restored.sanitize(LocalDate.now());

		assertEquals(1, restored.getHistory().size());
		assertEquals(1L, restored.getStats(CombatStatsPeriod.ALL_TIME).getKills());
		assertEquals(450L, restored.getStats(CombatStatsPeriod.ALL_TIME).getDamageDealt());
		assertNotNull(restored.getWeaponMastery(12926));
	}

	@Test
	public void historyLimitIsEnforced()
	{
		CombatLabData data = new CombatLabData();
		for (int i = 0; i < 40; i++)
		{
			FightResult result = result(FightOutcome.VICTORY, 100 + i, 300);
			result.assess(FightGrade.B, 70, false);
			data.add(result, 25);
		}

		assertEquals(25, data.getHistory().size());
		assertEquals(40L, data.getStats(CombatStatsPeriod.ALL_TIME).getKills());
	}

	@Test
	public void loadoutsAreGroupedPerNpc()
	{
		CombatLabData data = new CombatLabData();
		FightResult first = result(FightOutcome.VICTORY, 100, 400);
		first.assess(FightGrade.A, 82, true);
		data.add(first, 250);

		LoadoutSnapshot other = new LoadoutSnapshot("20997-other", "Twisted bow [OTHR]", 20997, "Twisted bow");
		FightResult second = new FightResult(
			System.currentTimeMillis(),
			8061,
			"Vorkath",
			other,
			80,
			400,
			10,
			20,
			2,
			70,
			1,
			0,
			500,
			FightOutcome.VICTORY);
		second.assess(FightGrade.S, 92, true);
		data.add(second, 250);

		assertEquals(2, data.getLoadoutsForNpc(8061).size());
		assertTrue(data.getLoadoutsForNpc(8061).get(0).getFights() >= 1);
	}

	private FightResult result(FightOutcome outcome, int ticks, int damage)
	{
		return new FightResult(
			System.currentTimeMillis(),
			8061,
			"Vorkath",
			LOADOUT,
			ticks,
			damage,
			20,
			20,
			3,
			50,
			1,
			1,
			2_000,
			outcome);
	}
}
