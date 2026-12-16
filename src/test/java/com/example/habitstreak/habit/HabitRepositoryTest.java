package com.example.habitstreak.habit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.habitstreak.TestcontainersConfiguration;

import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class HabitRepositoryTest {

	private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);

	private static final LocalDate DEC_11 = LocalDate.of(2026, 12, 11);

	@Autowired
	private HabitRepository habits;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void savesAndReloadsCompletions() {
		Habit habit = new Habit("Read", "📚");
		habit.markDone(DEC_10);
		habit.markDone(DEC_11);
		Long id = habits.save(habit).getId();
		entityManager.flush();
		entityManager.clear();

		Habit reloaded = habits.findById(id).orElseThrow();

		assertThat(reloaded.getName()).isEqualTo("Read");
		assertThat(reloaded.getEmoji()).isEqualTo("📚");
		assertThat(reloaded.getCreatedAt()).isEqualTo(habit.getCreatedAt());
		assertThat(reloaded.getCompletions()).containsExactlyInAnyOrder(DEC_10, DEC_11);
	}

	@Test
	void listsInCreationOrderWithCompletions() {
		Habit first = habits.save(new Habit("Read", "📚"));
		first.markDone(DEC_11);
		habits.save(new Habit("Run", "🏃"));
		habits.save(new Habit("Water", "💧"));
		entityManager.flush();
		entityManager.clear();

		List<Habit> all = habits.findAllByOrderByCreatedAtAscIdAsc();

		assertThat(all).extracting(Habit::getName).containsExactly("Read", "Run", "Water");
		assertThat(all.get(0).getCompletions()).containsExactly(DEC_11);
	}

	@Test
	void deletingHabitCascadesInDatabase() {
		Long id = jdbc.queryForObject("insert into habit (name, emoji) values ('Read', '📚') returning id", Long.class);
		jdbc.update("insert into habit_completion (habit_id, day) values (?, ?), (?, ?)", id, DEC_10, id, DEC_11);

		jdbc.update("delete from habit where id = ?", id);

		assertThat(jdbc.queryForObject("select count(*) from habit_completion", Integer.class)).isZero();
	}

	@Test
	void habitIdIsAnIdentityColumn() {
		String identity = jdbc.queryForObject(
				"select is_identity from information_schema.columns where table_name = 'habit' and column_name = 'id'",
				String.class);
		assertThat(identity).isEqualTo("YES");
	}

}
