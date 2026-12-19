package com.example.habitstreak.habit;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface HabitRepository extends JpaRepository<Habit, UUID> {

	/** All habits in creation order, with their completions loaded in the same query. */
	@EntityGraph(attributePaths = "completions")
	List<Habit> findAllByOrderByCreatedAtAscIdAsc();

	/**
	 * Marks a day done in one statement. Safe when two requests for the same day race:
	 * the second one finds the row and does nothing, instead of failing on the primary key.
	 */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = "insert into habit_completion (habit_id, day) values (:habitId, :day) on conflict do nothing",
			nativeQuery = true)
	void insertCompletion(UUID habitId, LocalDate day);

	/** Undoes a day in one statement; deleting a day that isn't there changes nothing. */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = "delete from habit_completion where habit_id = :habitId and day = :day", nativeQuery = true)
	void deleteCompletion(UUID habitId, LocalDate day);

}
