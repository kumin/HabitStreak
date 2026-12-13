package com.example.habitstreak.habit;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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

}
