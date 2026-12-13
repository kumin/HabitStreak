package com.example.habitstreak.habit;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Habits API. The client says what "today" is ({@code ?today=yyyy-MM-dd}) so streaks
 * follow the phone's calendar, not the server's time zone.
 */
@RestController
@RequestMapping("/api/habits")
public class HabitController {

	private final HabitService service;

	public HabitController(HabitService service) {
		this.service = service;
	}

	@GetMapping
	public List<HabitResponse> list(@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate today) {
		return service.list(today);
	}

}
