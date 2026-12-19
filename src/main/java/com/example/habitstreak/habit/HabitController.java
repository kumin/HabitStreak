package com.example.habitstreak.habit;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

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

	@PostMapping
	public ResponseEntity<HabitResponse> create(@Valid @RequestBody CreateHabitRequest request,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate today) {
		HabitResponse created = service.create(request, today);
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
			.replaceQuery(null)
			.path("/{id}")
			.buildAndExpand(created.id())
			.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}/completions/{date}")
	public HabitResponse markDone(@PathVariable UUID id, @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate date,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate today) {
		return service.markDone(id, date, today);
	}

	@DeleteMapping("/{id}/completions/{date}")
	public HabitResponse unmark(@PathVariable UUID id, @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate date,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate today) {
		return service.unmark(id, date, today);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable UUID id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}

}
