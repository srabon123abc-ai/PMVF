package pmvf;

// POLYMORPHISM: same interface, its own logic
public class OverlappingMarriageRule implements RiskRule {
    @Override
    public RiskFlag check(Citizen c) {
        long active = c.activeCount();
        if (active > 1) return RiskFlag.RED;
        if (active == 1) return RiskFlag.YELLOW;
        return RiskFlag.GREEN;
    }

    @Override
    public String message(RiskFlag flag) {
        return flag == RiskFlag.RED ? "More than one active marriage (legal violation)."
                                    : "Person is currently married.";
    }
}
