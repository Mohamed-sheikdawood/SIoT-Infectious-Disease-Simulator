#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/classes
javac --release 17 -d build/classes src/SIotPackage/*.java tests/SIotPackage/*.java
java -Djava.awt.headless=true -cp build/classes SIotPackage.ContactEngineTest
java -Djava.awt.headless=true -cp build/classes SIotPackage.PortfolioTest
