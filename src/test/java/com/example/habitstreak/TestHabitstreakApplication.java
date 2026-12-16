package com.example.habitstreak;

import org.springframework.boot.SpringApplication;

public class TestHabitstreakApplication {

	public static void main(String[] args) {
		SpringApplication.from(HabitstreakApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
