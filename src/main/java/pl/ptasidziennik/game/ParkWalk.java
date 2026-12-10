package pl.ptasidziennik.game;

public final class ParkWalk {
    public static final int WIDTH = 720;
    public static final int HEIGHT = 342;
    public static final int PLAYER_RADIUS = 18;
    public static final int POND_X = 243;
    public static final int POND_Y = 255;
    public static final int ZONE_RADIUS = 34;
    private static final int HIGHLIGHT_RADIUS = 96;

    private int x = 423;
    private int y = POND_Y;

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public boolean moveBy(int dx, int dy) {
        boolean wasInside = distanceToPond() <= ZONE_RADIUS;
        x = Math.clamp(x + dx, PLAYER_RADIUS, WIDTH - PLAYER_RADIUS);
        y = Math.clamp(y + dy, PLAYER_RADIUS, HEIGHT - PLAYER_RADIUS);
        return !wasInside && distanceToPond() <= ZONE_RADIUS;
    }

    public boolean isNearPond() {
        return distanceToPond() <= HIGHLIGHT_RADIUS;
    }

    private double distanceToPond() {
        return Math.hypot(x - POND_X, y - POND_Y);
    }
}
