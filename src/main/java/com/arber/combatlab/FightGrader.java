package com.arber.combatlab;

final class FightGrader
{
	private FightGrader()
	{
	}

	static FightAssessment assess(FightResult result, EncounterAggregate baseline)
	{
		boolean personalBest = result.getOutcome() == FightOutcome.VICTORY
			&& (baseline == null || baseline.getBestTicks() <= 0 || result.getDurationTicks() < baseline.getBestTicks());

		int score = 55;
		if (result.getOutcome() == FightOutcome.VICTORY)
		{
			score += 18;
		}
		else if (result.getOutcome() == FightOutcome.DEATH)
		{
			score -= 35;
		}

		if (result.getDamageTaken() == 0)
		{
			score += 8;
		}
		else if (result.getDamageDealt() > 0)
		{
			double takenRatio = result.getDamageTaken() / (double) result.getDamageDealt();
			if (takenRatio <= 0.15d)
			{
				score += 5;
			}
			else if (takenRatio >= 0.75d)
			{
				score -= 8;
			}
		}

		if (result.getSupplyCost() == 0L)
		{
			score += 4;
		}
		else if (result.getFoodUsed() >= 5)
		{
			score -= 5;
		}

		double nonZeroRate = result.getNonZeroRate();
		if (result.getSplats() >= 3 && nonZeroRate >= 75d)
		{
			score += 4;
		}
		else if (result.getSplats() >= 3 && nonZeroRate < 35d)
		{
			score -= 4;
		}

		if (baseline != null && baseline.getFights() >= 3)
		{
			double historicalDps = baseline.getAverageDps();
			if (historicalDps > 0d && result.getDps() >= historicalDps * 1.15d)
			{
				score += 8;
			}
			else if (historicalDps > 0d && result.getDps() < historicalDps * 0.75d)
			{
				score -= 8;
			}

			if (result.getDamageTaken() < baseline.getAverageDamageTaken())
			{
				score += 3;
			}
			if (result.getSupplyCost() < baseline.getAverageSupplyCost())
			{
				score += 3;
			}
		}

		if (personalBest)
		{
			score += 8;
		}

		score = Math.max(0, Math.min(100, score));
		return new FightAssessment(FightGrade.fromScore(score), score, personalBest);
	}
}
