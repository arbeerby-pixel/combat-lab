package com.arber.combatlab;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FightGraderTest
{
	private static final LoadoutSnapshot LOADOUT =
		new LoadoutSnapshot("4151-abcd", "Abyssal whip [ABCD]", 4151, "Abyssal whip");

	@Test
	public void firstVictoryIsPersonalBest()
	{
		FightResult result = result(100, 10, 0, FightOutcome.VICTORY);
		FightAssessment assessment = FightGrader.assess(result, null);

		assertTrue(assessment.isPersonalBest());
		assertTrue(assessment.getScore() >= 78);
	}

	@Test
	public void deathIsHeavilyPenalized()
	{
		FightResult result = result(150, 200, 5, FightOutcome.DEATH);
		FightAssessment assessment = FightGrader.assess(result, null);

		assertEquals(FightGrade.D, assessment.getGrade());
	}

	@Test
	public void fasterFightBeatsPersonalBaseline()
	{
		FightResult old = result(120, 30, 1, FightOutcome.VICTORY);
		old.assess(FightGrade.B, 70, true);
		EncounterAggregate baseline = new EncounterAggregate(old.getNpcId(), old.getNpcName());
		baseline.add(old);

		FightResult improved = result(80, 15, 0, FightOutcome.VICTORY);
		FightAssessment assessment = FightGrader.assess(improved, baseline);
		assertTrue(assessment.isPersonalBest());
	}

	private FightResult result(int ticks, int taken, int food, FightOutcome outcome)
	{
		return new FightResult(
			System.currentTimeMillis(),
			8061,
			"Vorkath",
			LOADOUT,
			ticks,
			750,
			taken,
			25,
			5,
			48,
			food,
			1,
			food * 1_000L,
			outcome);
	}
}
