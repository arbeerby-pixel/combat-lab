package com.arber.combatlab;

final class FightAssessment
{
	private final FightGrade grade;
	private final int score;
	private final boolean personalBest;

	FightAssessment(FightGrade grade, int score, boolean personalBest)
	{
		this.grade = grade;
		this.score = score;
		this.personalBest = personalBest;
	}

	FightGrade getGrade()
	{
		return grade;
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
