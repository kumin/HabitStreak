package com.example.habitstreak.habit;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HabitRepository extends JpaRepository<Habit, Long> {

	/** All habits in creation order, with their completions loaded in the same query. */
	@EntityGraph(attributePaths = "completions")
	List<Habit> findAllByOrderByCreatedAtAscIdAsc();

}
