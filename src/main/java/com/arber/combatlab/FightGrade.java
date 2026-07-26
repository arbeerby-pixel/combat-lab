package com.arber.combatlab;

enum FightGrade
{
	S,
	A,
	B,
	C,
	D;

	static FightGrade fromScore(int score)
	{
		if (score >= 90)
		{
			return S;
		}
		if (score >= 78)
		{
			return A;
		}
		if (score >= 64)
		{
			return B;
		}
		if (score >= 48)
		{
			return C;
		}
		return D;
	}
}
