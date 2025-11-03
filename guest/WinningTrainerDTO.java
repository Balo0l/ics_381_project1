package org.example.horse_race_database_system;

import java.time.LocalDate;

public record WinningTrainerDTO(String trainerName, String horseName, String raceName, String trackName, LocalDate raceDate) {}


