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

	private HabitResponse toResponse(Habit habit, LocalDate today) {
		return HabitResponse.of(habit, calculator.stats(habit.getCompletions(), today));
	}

}
