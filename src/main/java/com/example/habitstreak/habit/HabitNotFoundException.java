package com.example.habitstreak.habit;

/** No habit with the given id; the API answers 404. */
public class HabitNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public HabitNotFoundException(long id) {
		super("No habit with id " + id);
	}

}
