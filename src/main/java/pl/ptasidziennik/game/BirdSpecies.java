package pl.ptasidziennik.game;

public enum BirdSpecies {
    KRZYZOWKA("Krzyżówka"),
    LYSKA("Łyska"),
    KOKOSZKA("Kokoszka"),
    MODRASZKA("Modraszka"),
    BOGATKA("Bogatka"),
    MAZUREK("Mazurek");

    private final String displayName;

    BirdSpecies(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
