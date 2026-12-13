package pmvf;

// ABSTRACTION: interface. A new rule only needs to implement these two methods.
public interface RiskRule {
    RiskFlag check(Citizen c);
    String message(RiskFlag flag);
}
