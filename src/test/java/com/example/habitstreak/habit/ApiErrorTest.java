package com.example.habitstreak.habit;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Unexpected failures must still be problem JSON, without leaking internals. */
@WebMvcTest(HabitController.class)
class ApiErrorTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private HabitService service;

	@Test
	void unexpectedErrorIsGenericProblem500() throws Exception {
		given(service.list(any())).willThrow(new IllegalStateException("db password is hunter2"));

		mvc.perform(get("/api/habits").param("today", "2026-12-11"))
			.andExpect(status().isInternalServerError())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(500))
			.andExpect(jsonPath("$.detail").value("Something went wrong. Please try again."))
			.andExpect(content().string(not(containsString("hunter2"))));
	}

}
