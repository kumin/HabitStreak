package com.example.habitstreak.habit;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "habit")
public class Habit {

	/** UUIDv7, made by Hibernate before the INSERT: hard to guess, and ordered by creation time. */
	@Id
	@GeneratedValue
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Column(nullable = false, length = 40)
	private String name;

	@Column(nullable = false, length = 16)
	private String emoji;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	/** The days this habit was done; the table's primary key keeps each day once. */
	@ElementCollection
	@CollectionTable(name = "habit_completion", joinColumns = @JoinColumn(name = "habit_id"))
	@Column(name = "day", nullable = false)
	private Set<LocalDate> completions = new HashSet<>();

	protected Habit() {
		// for JPA
	}

	public Habit(String name, String emoji) {
		this.name = name;
		this.emoji = emoji;
		// Postgres keeps microseconds; truncate so the saved value equals the in-memory one.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmoji() {
		return emoji;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Set<LocalDate> getCompletions() {
		return Collections.unmodifiableSet(completions);
	}

	public void markDone(LocalDate day) {
		completions.add(day);
	}

	public void unmark(LocalDate day) {
		completions.remove(day);
	}

}
