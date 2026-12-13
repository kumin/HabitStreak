package com.example.habitstreak.streak;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StreakCalculatorTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

	private final StreakCalculator calculator = new StreakCalculator();

	private static LocalDate daysAgo(int n) {
		return TODAY.minusDays(n);
	}

	// --- current streak ---

	@Test
	void noCompletionsMeansZero() {
		assertThat(calculator.currentStreak(Set.of(), TODAY)).isZero();
	}

	@Test
	void todayYesterdayAndDayBeforeIsThree() {
		assertThat(calculator.currentStreak(Set.of(TODAY, daysAgo(1), daysAgo(2)), TODAY)).isEqualTo(3);
	}

	@Test
	void notDoneTodayButYesterdayKeepsStreakAlive() {
		assertThat(calculator.currentStreak(Set.of(daysAgo(1), daysAgo(2)), TODAY)).isEqualTo(2);
	}

	@Test
	void lastDoneTwoDaysAgoIsZero() {
		assertThat(calculator.currentStreak(Set.of(daysAgo(2)), TODAY)).isZero();
	}

	@Test
	void streakCrossesMonthAndYear() {
		LocalDate today = LocalDate.of(2027, 1, 2);
		Set<LocalDate> days = Set.of(LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31),
				LocalDate.of(2027, 1, 1), today);
		assertThat(calculator.currentStreak(days, today)).isEqualTo(4);
	}

	@Test
	void futureDaysAreIgnored() {
		Set<LocalDate> days = Set.of(TODAY, TODAY.plusDays(1), TODAY.plusDays(2));
		assertThat(calculator.currentStreak(days, TODAY)).isEqualTo(1);
	}

}
