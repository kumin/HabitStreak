package com.example.habitstreak.habit;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.habitstreak.streak.StreakCalculator;

@Service
public class HabitService {

	private final HabitRepository habits;

	private final StreakCalculator calculator;

	public HabitService(HabitRepository habits, StreakCalculator calculator) {
		this.habits = habits;
		this.calculator = calculator;
	}

	@Transactional(readOnly = true)
	public List<HabitResponse> list(LocalDate today) {
		return habits.findAllByOrderByCreatedAtAscIdAsc().stream().map(habit -> toResponse(habit, today)).toList();
	}

	@Transactional
	public HabitResponse create(CreateHabitRequest request, LocalDate today) {
		Habit habit = habits.save(new Habit(request.name(), request.emoji()));
		return toResponse(habit, today);
	}

	/** Marks {@code day} done. Doing it twice changes nothing. */
	@Transactional
	public HabitResponse markDone(long id, LocalDate day, LocalDate today) {
		requireExists(id);
		habits.insertCompletion(id, day);
		return toResponse(find(id), today);
	}

	/** Undoes {@code day}. Undoing a day that isn't done changes nothing. */
	@Transactional
	public HabitResponse unmark(long id, LocalDate day, LocalDate today) {
		requireExists(id);
		habits.deleteCompletion(id, day);
		return toResponse(find(id), today);
	}

	/** Deletes the habit; its completions go with it (database cascade). */
	@Transactional
	public void delete(long id) {
		habits.delete(find(id));
	}

	private void requireExists(long id) {
		if (!habits.existsById(id)) {
			throw new HabitNotFoundException(id);
		}
	}

	private Habit find(long id) {
		return habits.findById(id).orElseThrow(() -> new HabitNotFoundException(id));
	}

	private HabitResponse toResponse(Habit habit, LocalDate today) {
		return HabitResponse.of(habit, calculator.stats(habit.getCompletions(), today));
	}

}
