package pmvf;

// GREEN < YELLOW < RED
public enum RiskFlag {
    GREEN, YELLOW, RED;

    public static RiskFlag worst(RiskFlag a, RiskFlag b) {
        return a.ordinal() >= b.ordinal() ? a : b;
    }
}
