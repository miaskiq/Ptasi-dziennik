package pl.ptasidziennik.game;

import java.util.List;

import static pl.ptasidziennik.game.BirdSpecies.*;

public enum ObservationPoint {
    STAW(
            "Brzeg stawu",
            "Ptak pływa przy pasie trzcin na parkowym stawie.",
            "Ptak ma ciemnozieloną głowę i żółty dziób",
            List.of(LYSKA, KRZYZOWKA),
            KRZYZOWKA,
            "To samiec krzyżówki. W szacie godowej ma zieloną głowę, żółty dziób i wąską białą obrożę."
    ),
    ALEJA(
            "Aleja lipowa",
            "Mały ptak przeskakuje po gałęziach lip przy parkowej alejce.",
            "Ma czarną głowę, białe policzki i żółty spód, przez który biegnie czarny pas.",
            List.of(MODRASZKA, MAZUREK, BOGATKA),
            BOGATKA,
            "Bogatkę rozpoznasz po zestawie trzech cech: czarnej głowie, białych policzkach i czarnym pasie na żółtym spodzie."
    );

    public static final String PARK = "Park Miejski";

    private final String name;
    private final String habitat;
    private final String appearance;
    private final List<BirdSpecies> choices;
    private final BirdSpecies correctSpecies;
    private final String explanation;

    ObservationPoint(String name, String habitat, String appearance, List<BirdSpecies> choices,
                     BirdSpecies correctSpecies, String explanation) {
        this.name = name;
        this.habitat = habitat;
        this.appearance = appearance;
        this.choices = choices;
        this.correctSpecies = correctSpecies;
        this.explanation = explanation;
    }

    public String displayName() {
        return name;
    }

    public String habitat() {
        return habitat;
    }

    public String appearance() {
        return appearance;
    }

    public List<BirdSpecies> choices() {
        return choices;
    }

    public BirdSpecies correctSpecies() {
        return correctSpecies;
    }

    public String explanation() {
        return explanation;
    }
}
