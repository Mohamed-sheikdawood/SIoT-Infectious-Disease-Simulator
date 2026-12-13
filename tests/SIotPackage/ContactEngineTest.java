package SIotPackage;
import java.nio.file.*;
import java.util.*;
public final class ContactEngineTest {
    static void check(boolean condition, String label) { if (!condition) throw new AssertionError(label); }
    static Session s(String row) { return new Session(Arrays.asList(row.split(","))); }
    static void reject(Runnable action) {
        try { action.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException expected) { }
    }
    static String signature(List<ContactPoint> contacts) {
        return contacts.stream().map(ContactPoint::getCSV).toList().toString();
    }
    public static void main(String[] args) throws Exception {
        var engine = new ContactEngine(2, 0);
        var rows = ContactEngine.loadSessions("data/synthetic.csv");
        var baseline = engine.trackDevice(rows, 1, 0);
        check(baseline.size() == 4, "baseline");
        for (int i = 0; i < 100; i++) {
            var copy = new ArrayList<>(rows); Collections.shuffle(copy, new Random(i));
            check(signature(engine.trackDevice(copy, 1, 0)).equals(signature(baseline)), "shuffle " + i);
        }
        var cycle = List.of(s("0,10,1,0,0"), s("1,10,2,0,0"), s("4,10,1,0,0"), s("4,10,3,0,0"), s("4,10,3,0,0"));
        var contacts = engine.trackDevice(cycle, 1, 0);
        check(contacts.size() == 2, "duplicate and cycle");
        check(engine.trackDevice(List.of(s("0,10,1,0,0"), s("1,2,2,0,0")),1,0).isEmpty(), "short encounter");
        check(engine.trackDevice(List.of(s("0,10,1,0,0"), s("1,10,2,0.01,0")),1,0).isEmpty(), "radius");
        reject(() -> engine.trackDevice(rows, 999, 0));
        reject(() -> new ContactEngine(0,0));
        reject(() -> new ContactEngine(1,Double.NaN));
        Path invalid=Files.createTempFile("siot-invalid-", ".csv");
        try { Files.writeString(invalid,"start,end,id,x,y\n10,1,2,0,0\n"); reject(() -> ContactEngine.loadSessions(invalid.toString())); }
        finally { Files.deleteIfExists(invalid); }
        check(signature(engine.trackDevice(rows,1,0)).equals(signature(baseline)), "repeat");
        System.out.println("PASS: 100 shuffled fixtures, baseline, cycles, duplicates, duration/radius, invalid inputs, repeated runs");
    }
}
