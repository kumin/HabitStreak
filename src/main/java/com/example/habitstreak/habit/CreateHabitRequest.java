package com.example.habitstreak.habit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of {@code POST /api/habits}. The name is trimmed before it is validated. */
public record CreateHabitRequest(@NotBlank @Size(max = 40) String name, @NotBlank @Size(max = 16) String emoji) {

	public CreateHabitRequest {
		name = name == null ? null : name.strip();
	}

}
