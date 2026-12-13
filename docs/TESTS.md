# Local verification — 13 December 2026

Compiled using `javac --release 17`. Both test programs passed locally. The reference engine suite checks baseline count, 100 shuffled-input variants, duplicate/circular contacts, duration and radius thresholds, invalid input and repeated runs. The comparison suite verifies baseline/intervention counts, immediate and late isolation, Swing event-thread responsiveness and displayed result labels. See `test-output.txt`.

This release does not use the previous maintenance-patch tests; the results here apply only to the new standalone release. The full original iFogSim application, Windows build, real mobility data and hosted GitHub Actions have not been tested. No clinical validation or performance claims are made.
