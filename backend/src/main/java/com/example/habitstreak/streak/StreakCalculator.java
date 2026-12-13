package com.example.habitstreak.streak;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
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
