package com.example.habitstreak.streak;

import java.util.List;

/** Everything the API reports about a habit's history, as of a given day. */
public record HabitStats(boolean doneToday, int currentStreak, int bestStreak, List<DayStatus> lastSevenDays) {

	public HabitStats {
		lastSevenDays = List.copyOf(lastSevenDays);
	}

}
