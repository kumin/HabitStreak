package com.example.habitstreak.habit;

import java.util.UUID;

/** No habit with the given id; the API answers 404. */
public class HabitNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public HabitNotFoundException(UUID id) {
		super("No habit with id " + id);
	}

}
