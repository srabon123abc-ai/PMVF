package pmvf;

// POLYMORPHISM: RED if a divorce has no notice document, or the notice period was under 90 days
public class DivorceRule implements RiskRule {
    @Override
    public RiskFlag check(Citizen c) {
        for (MarriageRecord m : c.getMarriages()) {
            if (m.isActive()) continue;
            if (!m.hasNotice() || m.noticeDays() < 90) return RiskFlag.RED;
        }
        return RiskFlag.GREEN;
    }

    @Override
    public String message(RiskFlag flag) {
        return "A past divorce has a missing notice document or less than 90 days notice.";
    }
}
