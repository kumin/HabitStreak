package com.example.habitstreak.streak;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class StreakConfig {

	@Bean
	StreakCalculator streakCalculator() {
		return new StreakCalculator();
	}

}
