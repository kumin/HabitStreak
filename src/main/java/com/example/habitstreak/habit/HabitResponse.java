package com.example.habitstreak.habit;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.example.habitstreak.streak.DayStatus;
import com.example.habitstreak.streak.HabitStats;

/** A habit as the API returns it, with its streaks worked out for the client's "today". */
public record HabitResponse(UUID id, String name, String emoji, Instant createdAt, boolean doneToday,
		int currentStreak, int bestStreak, List<DayStatus> lastSevenDays) {

	static HabitResponse of(Habit habit, HabitStats stats) {
		return new HabitResponse(habit.getId(), habit.getName(), habit.getEmoji(), habit.getCreatedAt(),
				stats.doneToday(), stats.currentStreak(), stats.bestStreak(), stats.lastSevenDays());
	}

}
