package pl.ptasidziennik.journal;

import java.time.LocalDate;

public record Observation(LocalDate date, String place, String species) {
}
