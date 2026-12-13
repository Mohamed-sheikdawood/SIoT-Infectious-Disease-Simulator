package SIotPackage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CancellationException;

/** New AI-assisted reference implementation of the 2022 project's contact model.
 * Deliberately uses a simple exhaustive search rather than the later maintenance patch.
 */
public final class ContactEngine {
    private final int duration;
    private final double radius;
    private static final Comparator<Session> SESSION_ORDER = Comparator
            .comparingInt((Session s) -> s.timeFrom).thenComparingInt(s -> s.timeTo)
            .thenComparingInt(s -> s.of).thenComparingInt(s -> s.inX).thenComparingInt(s -> s.inY);
    public ContactEngine(int duration, double radius) {
        if (duration <= 0 || !Double.isFinite(radius) || radius < 0)
            throw new IllegalArgumentException("Duration must be positive and radius finite and non-negative");
        this.duration = duration;
        this.radius = radius;
    }
    public static List<Session> loadSessions(String path) {
        try {
            List<Session> result = new ArrayList<>();
            try (var reader = Files.newBufferedReader(Path.of(path))) {
                String header = reader.readLine();
                if (header != null && header.startsWith("\uFEFF")) header = header.substring(1);
                if (header != null && header.startsWith("sep=")) header = reader.readLine();
                if (header == null || header.split(",", -1).length != 5)
                    throw new IllegalArgumentException("Expected a five-column CSV header");
                int row = 1;
                for (String line; (line = reader.readLine()) != null;) {
                    row++;
                    if (line.isBlank()) continue;
                    try {
                        String[] fields = line.split(",", -1);
                        if (fields.length != 5) throw new IllegalArgumentException("Expected five columns");
                        for (int i = 0; i < fields.length; i++) {
                            double v = Double.parseDouble(fields[i]);
                            double scaled = i < 3 ? v : v * 1e7;
                            if (!Double.isFinite(v) || scaled < Integer.MIN_VALUE || scaled > Integer.MAX_VALUE
                                    || (i < 3 && (v < 0 || v != Math.floor(v))))
                                throw new IllegalArgumentException("Unsupported value");
                        }
                        Session s = new Session(Arrays.asList(fields));
                        if (s.timeTo < s.timeFrom) throw new IllegalArgumentException("Reversed interval");
                        result.add(s);
                    } catch (RuntimeException ex) {
                        throw new IllegalArgumentException("Invalid data row " + row + ": " + ex.getMessage(), ex);
                    }
                }
            }
            if (result.isEmpty()) throw new IllegalArgumentException("No data rows");
            return result;
        } catch (IOException e) { throw new UncheckedIOException("Cannot read dataset", e); }
    }
    private record Reach(int user, long time, ContactPoint via) {}
    public List<ContactPoint> trackDevice(List<Session> sessions, int root, int initialTime) {
        List<Session> ordered = new ArrayList<>(sessions);
        ordered.sort(SESSION_ORDER);
        if (ordered.stream().noneMatch(s -> s.of == root)) throw new IllegalArgumentException("Unknown initial user: " + root);
        Map<Integer, Long> reached = new HashMap<>();
        reached.put(root, (long) initialTime);
        List<ContactPoint> result = new ArrayList<>();
        // Repeatedly find the earliest feasible edge from any reached user to an unreached user.
        // The strict target-start rule follows the original academic prototype.
        for (;;) {
            if (Thread.currentThread().isInterrupted()) throw new CancellationException();
            Reach best = null;
            for (Session source : ordered) {
                Long sourceTime = reached.get(source.of);
                if (sourceTime == null) continue;
                for (Session target : ordered) {
                    if (Thread.currentThread().isInterrupted()) throw new CancellationException();
                    if (reached.containsKey(target.of) || target.timeFrom <= sourceTime) continue;
                    if (!ContactPoint.isContact(source, target, duration, radius)) continue;
                    ContactPoint contact = new ContactPoint(source, target);
                    long time = (long) contact.timeFrom + duration;
                    if (best == null || time < best.time || (time == best.time && target.of < best.user))
                        best = new Reach(target.of, time, contact);
                }
            }
            if (best == null) return result;
            reached.put(best.user, best.time);
            result.add(best.via);
        }
    }
}
