package pmvf;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// MULTI-THREADING: every rule runs in its own thread
public class RiskEngine {
    private final List<RiskRule> rules = List.of(new OverlappingMarriageRule(), new DivorceRule());

    public RiskFlag assess(Citizen c, List<String> findings) {
        ExecutorService pool = Executors.newFixedThreadPool(rules.size());
        try {
            List<Future<RiskFlag>> results = new ArrayList<>();
            for (RiskRule r : rules) results.add(pool.submit(() -> r.check(c)));   // POLYMORPHISM

            RiskFlag worst = RiskFlag.GREEN;
            for (int i = 0; i < rules.size(); i++) {
                RiskFlag f = results.get(i).get();
                if (f != RiskFlag.GREEN) findings.add(rules.get(i).message(f));
                worst = RiskFlag.worst(worst, f);
            }
            return worst;
        } catch (Exception e) {
            throw new RuntimeException("Risk check failed", e);
        } finally {
            pool.shutdown();
        }
    }
}
