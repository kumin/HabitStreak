package com.example.habitstreak.streak;

import java.time.LocalDate;

/** One day in the last-7-days row and whether the habit was done that day. */
public record DayStatus(LocalDate date, boolean done) {
}
