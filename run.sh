#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/classes
javac --release 17 -d build/classes src/SIotPackage/*.java
java -cp build/classes SIotPackage.PortfolioApp
