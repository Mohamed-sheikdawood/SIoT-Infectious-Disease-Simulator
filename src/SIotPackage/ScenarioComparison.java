package SIotPackage;

import java.util.*;

/** AI-assisted 2026 demo: common engine for both scenarios, not original SIoT engine. */
public final class ScenarioComparison {
    public record Result(List<ContactPoint> baseline, List<ContactPoint> intervention) {}
    private ScenarioComparison() {}
    public static Result run(String path, int root, int duration, double radius, int cutoff) {
        if (cutoff < 0) throw new IllegalArgumentException("Cutoff must be non-negative");
        ContactEngine engine = new ContactEngine(duration, radius);
        List<Session> rows = ContactEngine.loadSessions(path);
        List<ContactPoint> baseline = engine.trackDevice(rows, root, 0);
        // Model isolation by clipping the initially infected user's sessions at cutoff.
        // Unlike the legacy SIoT engine, do not remove unrelated users' later contacts.
        List<Session> isolated = new ArrayList<>();
        for (Session s : rows) {
            if (s.of != root) isolated.add(s);
            else if (s.timeFrom < cutoff) {
                if (s.timeTo <= cutoff) isolated.add(s);
                else isolated.add(new Session(s, cutoff));
            }
        }
        List<ContactPoint> intervention = isolated.stream().noneMatch(s -> s.of == root)
                ? List.of() : engine.trackDevice(isolated, root, 0);
        return new Result(List.copyOf(baseline), List.copyOf(intervention));
    }
}
