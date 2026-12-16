package com.example.habitstreak.streak;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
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

	// --- best streak ---

	@Test
	void bestOfNothingIsZero() {
		assertThat(calculator.bestStreak(Set.of(), TODAY)).isZero();
	}

	@Test
	void gapResetsTheRun() {
		Set<LocalDate> days = Set.of(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 3),
				LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 6));
		assertThat(calculator.bestStreak(days, TODAY)).isEqualTo(3);
	}

	@Test
	void bestIgnoresFutureDays() {
		Set<LocalDate> days = Set.of(daysAgo(1), TODAY, TODAY.plusDays(1), TODAY.plusDays(2));
		assertThat(calculator.bestStreak(days, TODAY)).isEqualTo(2);
	}

	@Test
	void duplicateDaysCountOnce() {
		assertThat(calculator.bestStreak(List.of(daysAgo(1), daysAgo(1), TODAY), TODAY)).isEqualTo(2);
	}

	// --- last seven days and stats ---

	@Test
	void lastSevenDaysOldestFirstEndingToday() {
		List<DayStatus> week = calculator.lastSevenDays(Set.of(TODAY, daysAgo(3)), TODAY);

		assertThat(week).hasSize(7);
		assertThat(week.get(0).date()).isEqualTo(daysAgo(6));
		assertThat(week.get(6).date()).isEqualTo(TODAY);
		assertThat(week).filteredOn(DayStatus::done).extracting(DayStatus::date)
			.containsExactly(daysAgo(3), TODAY);
	}

	@Test
	void lastSevenDaysIgnoresFuture() {
		List<DayStatus> week = calculator.lastSevenDays(Set.of(TODAY.plusDays(1)), TODAY);

		assertThat(week).extracting(DayStatus::date).doesNotContain(TODAY.plusDays(1));
		assertThat(week).noneMatch(DayStatus::done);
	}

	@Test
	void statsBundlesEverything() {
		Set<LocalDate> days = Set.of(daysAgo(10), daysAgo(9), daysAgo(8), daysAgo(1), TODAY);

		HabitStats stats = calculator.stats(days, TODAY);

		assertThat(stats.doneToday()).isTrue();
		assertThat(stats.currentStreak()).isEqualTo(calculator.currentStreak(days, TODAY)).isEqualTo(2);
		assertThat(stats.bestStreak()).isEqualTo(calculator.bestStreak(days, TODAY)).isEqualTo(3);
		assertThat(stats.lastSevenDays()).isEqualTo(calculator.lastSevenDays(days, TODAY));
	}

	@Test
	void statsNotDoneToday() {
		assertThat(calculator.stats(Set.of(daysAgo(1)), TODAY).doneToday()).isFalse();
	}

}
