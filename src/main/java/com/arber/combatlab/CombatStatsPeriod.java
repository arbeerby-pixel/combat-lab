package com.arber.combatlab;

import java.time.LocalDate;
import java.time.temporal.WeekFields;

enum CombatStatsPeriod
{
	DAY("Day"),
	WEEK("Week"),
	MONTH("Month"),
	YEAR("Year"),
	ALL_TIME("All-time");

	private final String displayName;

	CombatStatsPeriod(String displayName)
	{
		this.displayName = displayName;
	}

	String getDisplayName()
	{
		return displayName;
	}

	String getCurrentId(LocalDate date)
	{
		switch (this)
		{
			case DAY:
				return date.toString();
			case WEEK:
				WeekFields fields = WeekFields.ISO;
				return date.get(fields.weekBasedYear()) + "-W" + date.get(fields.weekOfWeekBasedYear());
			case MONTH:
				return date.getYear() + "-" + date.getMonthValue();
			case YEAR:
				return Integer.toString(date.getYear());
			case ALL_TIME:
			default:
				return "all";
		}
	}
}
