package pl.ptasidziennik.game;

public final class IdentificationService {
    public Result identify(ObservationPoint point, BirdSpecies selectedSpecies) {
        if (selectedSpecies == point.correctSpecies()) {
            return new Result(true, point.explanation());
        }
        if (point == ObservationPoint.STAW && selectedSpecies == BirdSpecies.LYSKA) {
            return new Result(false, "To łyska. Ma biały dziób i białą płytkę na czole. Poszukaj ptaka z żółtym dziobem.");
        }
        return new Result(false, "Przyjrzyj się barwom głowy i szczegółom upierzenia. Spróbuj ponownie.");
    }

    public record Result(boolean correct, String explanation) {
    }
}
