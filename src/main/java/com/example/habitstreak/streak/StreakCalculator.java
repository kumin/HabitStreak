package com.example.habitstreak.streak;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Streak maths over the days a habit was done. Pure logic: no Spring, no database.
 * Days after {@code today} are ignored everywhere, so the numbers never disagree.
 */
public final class StreakCalculator {

	/**
	 * Days done in a row, ending today. If today isn't done yet the streak is still
	 * alive, so counting starts from yesterday.
	 */
	public int currentStreak(Collection<LocalDate> days, LocalDate today) {
		Set<LocalDate> done = upTo(days, today);
		LocalDate day = done.contains(today) ? today : today.minusDays(1);
		int count = 0;
		while (done.contains(day)) {
			count++;
			day = day.minusDays(1);
		}
		return count;
	}

	/** Longest run of consecutive days ever done (up to today). */
	public int bestStreak(Collection<LocalDate> days, LocalDate today) {
		int best = 0;
		int run = 0;
		LocalDate previous = null;
		for (LocalDate day : new TreeSet<>(upTo(days, today))) {
			run = (previous != null && previous.plusDays(1).equals(day)) ? run + 1 : 1;
			best = Math.max(best, run);
			previous = day;
		}
		return best;
	}

	/** The 7 days ending today, oldest first, each marked done or not. */
	public List<DayStatus> lastSevenDays(Collection<LocalDate> days, LocalDate today) {
		Set<LocalDate> done = upTo(days, today);
		List<DayStatus> week = new ArrayList<>(7);
		for (int ago = 6; ago >= 0; ago--) {
			LocalDate day = today.minusDays(ago);
			week.add(new DayStatus(day, done.contains(day)));
		}
		return week;
	}

	/** All the numbers the API reports for a habit, as of {@code today}. */
	public HabitStats stats(Collection<LocalDate> days, LocalDate today) {
		return new HabitStats(days.contains(today), currentStreak(days, today), bestStreak(days, today),
				lastSevenDays(days, today));
	}

	private static Set<LocalDate> upTo(Collection<LocalDate> days, LocalDate today) {
		Set<LocalDate> result = new HashSet<>();
		for (LocalDate day : days) {
			if (!day.isAfter(today)) {
				result.add(day);
			}
		}
		return result;
	}

}
