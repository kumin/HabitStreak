package com.example.habitstreak.habit;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.example.habitstreak.TestcontainersConfiguration;

/** End-to-end API tests: MockMvc against a real Postgres in a container. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class HabitApiTest {

	private static final String TODAY = "2026-12-11";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private HabitRepository habits;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void emptyDatabase() {
		jdbc.execute("truncate habit restart identity cascade");
	}

	// --- GET /api/habits ---

	@Test
	void listIsEmpty() throws Exception {
		mvc.perform(get("/api/habits").param("today", TODAY))
			.andExpect(status().isOk())
			.andExpect(content().json("[]"));
	}

	@Test
	void listInCreationOrderWithStreaksForToday() throws Exception {
		Habit read = new Habit("Read", "📚");
		read.markDone(LocalDate.of(2026, 12, 9));
		read.markDone(LocalDate.of(2026, 12, 10));
		habits.save(read);
		habits.save(new Habit("Run", "🏃"));

		mvc.perform(get("/api/habits").param("today", TODAY))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].name").value("Read"))
			.andExpect(jsonPath("$[0].emoji").value("📚"))
			.andExpect(jsonPath("$[0].doneToday").value(false))
			.andExpect(jsonPath("$[0].currentStreak").value(2))
			.andExpect(jsonPath("$[0].bestStreak").value(2))
			.andExpect(jsonPath("$[0].createdAt").isString())
			.andExpect(jsonPath("$[0].lastSevenDays.length()").value(7))
			.andExpect(jsonPath("$[0].lastSevenDays[6].date").value(TODAY))
			.andExpect(jsonPath("$[0].lastSevenDays[5].done").value(true))
			.andExpect(jsonPath("$[1].name").value("Run"))
			.andExpect(jsonPath("$[1].currentStreak").value(0));
	}

	@Test
	void missingTodayIs400() throws Exception {
		mvc.perform(get("/api/habits"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void invalidTodayIs400() throws Exception {
		mvc.perform(get("/api/habits").param("today", "2026-13-40"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	// --- POST /api/habits ---

	private org.springframework.test.web.servlet.ResultActions create(String json) throws Exception {
		return mvc.perform(post("/api/habits").param("today", TODAY)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json));
	}

	@Test
	void createTrimsNameAndReturns201() throws Exception {
		create("""
				{"name":"  Read  ","emoji":"📚"}""")
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", "http://localhost/api/habits/1"))
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Read"))
			.andExpect(jsonPath("$.emoji").value("📚"))
			.andExpect(jsonPath("$.currentStreak").value(0))
			.andExpect(jsonPath("$.doneToday").value(false))
			.andExpect(jsonPath("$.lastSevenDays.length()").value(7));
	}

	@Test
	void blankNameIs400NamingField() throws Exception {
		create("""
				{"name":"   ","emoji":"📚"}""")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.name").isString())
			.andExpect(jsonPath("$.detail").value(containsString("name")));
	}

	@Test
	void nameOver40Is400AndExactly40Is201() throws Exception {
		create("{\"name\":\"" + "a".repeat(41) + "\",\"emoji\":\"📚\"}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name").isString());
		create("{\"name\":\"" + "a".repeat(40) + "\",\"emoji\":\"📚\"}")
			.andExpect(status().isCreated());
	}

	@Test
	void missingEmojiIs400() throws Exception {
		create("""
				{"name":"Read"}""")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.emoji").isString());
	}

	// --- PUT / DELETE /api/habits/{id}/completions/{date} ---

	private long newHabit() {
		return habits.save(new Habit("Read", "📚")).getId();
	}

	private int completionRows() {
		return jdbc.queryForObject("select count(*) from habit_completion", Integer.class);
	}

	@Test
	void markDoneIsIdempotent() throws Exception {
		long id = newHabit();
		for (int i = 0; i < 2; i++) {
			mvc.perform(put("/api/habits/{id}/completions/{date}", id, TODAY).param("today", TODAY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.doneToday").value(true))
				.andExpect(jsonPath("$.currentStreak").value(1))
				.andExpect(jsonPath("$.lastSevenDays[6].done").value(true));
		}
		assertThat(completionRows()).isEqualTo(1);
	}

	@Test
	void undoIsIdempotent() throws Exception {
		long id = newHabit();
		mvc.perform(put("/api/habits/{id}/completions/{date}", id, TODAY).param("today", TODAY))
			.andExpect(status().isOk());
		for (int i = 0; i < 2; i++) {
			mvc.perform(delete("/api/habits/{id}/completions/{date}", id, TODAY).param("today", TODAY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.doneToday").value(false))
				.andExpect(jsonPath("$.currentStreak").value(0));
		}
		assertThat(completionRows()).isZero();
	}

	@Test
	void completionOnUnknownHabitIs404() throws Exception {
		mvc.perform(put("/api/habits/9999/completions/{date}", TODAY).param("today", TODAY))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No habit with id 9999"));
		mvc.perform(delete("/api/habits/9999/completions/{date}", TODAY).param("today", TODAY))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No habit with id 9999"));
	}

	@Test
	void badCompletionDateIs400() throws Exception {
		long id = newHabit();
		mvc.perform(put("/api/habits/{id}/completions/not-a-date", id).param("today", TODAY))
			.andExpect(status().isBadRequest());
	}

	// --- DELETE /api/habits/{id} ---

	@Test
	void deleteRemovesHabitAndCompletions() throws Exception {
		long id = newHabit();
		mvc.perform(put("/api/habits/{id}/completions/{date}", id, TODAY).param("today", TODAY))
			.andExpect(status().isOk());

		mvc.perform(delete("/api/habits/{id}", id)).andExpect(status().isNoContent());

		mvc.perform(get("/api/habits").param("today", TODAY))
			.andExpect(status().isOk())
			.andExpect(content().json("[]"));
		assertThat(completionRows()).isZero();
	}

	@Test
	void deleteUnknownIs404() throws Exception {
		mvc.perform(delete("/api/habits/9999"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.detail").value("No habit with id 9999"));
	}

	// --- verification fixes (JIJI-4136) ---

	@Test
	void emojiOver16Is400() throws Exception {
		create("{\"name\":\"Read\",\"emoji\":\"" + "a".repeat(17) + "\"}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.emoji").isString());
	}

	@Test
	void simultaneousMarkDoneAllSucceedWithOneRow() throws Exception {
		long id = newHabit();
		int requests = 10;
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService pool = Executors.newFixedThreadPool(requests);
		try {
			List<Future<Integer>> statuses = new ArrayList<>();
			for (int i = 0; i < requests; i++) {
				statuses.add(pool.submit(() -> {
					start.await();
					return mvc.perform(put("/api/habits/{id}/completions/{date}", id, TODAY).param("today", TODAY))
						.andReturn()
						.getResponse()
						.getStatus();
				}));
			}
			start.countDown();
			for (Future<Integer> status : statuses) {
				assertThat(status.get()).isEqualTo(200);
			}
		}
		finally {
			pool.shutdownNow();
		}
		assertThat(completionRows()).isEqualTo(1);
	}

}
