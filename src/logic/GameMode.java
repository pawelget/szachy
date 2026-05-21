package logic;

public enum GameMode {
    BULLET(60, "Bullet (1 min)"), // 1 min
    BLITZ(300, "Blitz (5 min)"), // 5 min
    QUICK(600, "Quick (10 min)"),
    CLASSIC(3600, "Classic (60 min)");
    // 10 min
    private final String displayName;

    private final int time;

    GameMode(int time, String displayName) {
        this.time = time;
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getTime() {
        return time;
    }
}