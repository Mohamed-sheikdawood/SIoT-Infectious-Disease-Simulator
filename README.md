# SIoT Infectious Disease Tracking Simulator

**Mohamed Sheik Dawood — MSc Computer Science, University of Greenwich (2022)**  
Standalone portfolio edition, December 2026. Original academic research with disclosed AI-assisted redevelopment.

This project explores the use of Social Internet of Things (SIoT) relationships and mobility sessions to model contact cascades. The original academic prototype used Java Swing and iFogSim-related components. This review edition runs an independent, simplified baseline-versus-root-isolation comparison on synthetic data. It is not the original complete iFogSim application, a live contact-tracing service, or a clinically validated prediction tool.

## Run locally

Requires JDK 17 or newer. No third-party Java libraries, network access or database are required. On Linux/macOS or Git Bash on Windows, run:

```sh
bash test.sh
bash run.sh
```

On Windows PowerShell, from the extracted folder:

```powershell
New-Item -ItemType Directory -Force build/classes | Out-Null
javac --release 17 -d build/classes (Get-ChildItem src/SIotPackage/*.java).FullName
java -cp build/classes SIotPackage.PortfolioApp
```

Select Run comparison. The default synthetic fixture produces four newly reached users in the baseline and three in the root-isolation scenario. These counts are toy model outputs, not measured disease-prevention effectiveness.

## Architecture

```mermaid
flowchart TD
  A[Synthetic CSV sessions] --> B[Validated session parser]
  B --> C[Reference contact engine]
  B --> D[Clip root sessions at cutoff]
  D --> E[Same reference contact engine]
  C --> F[Baseline tree]
  E --> G[Intervention tree]
  F --> H[Swing interface]
  G --> H
```

- `Session` and `ContactPoint`: adapted from the supplied 2022 source.
- `ContactEngine`: new AI-assisted reference implementation of the original academic contact rule, with input validation and deterministic exhaustive search.
- `ScenarioComparison`: new AI-assisted comparison; truncates only the initial user's sessions at the cutoff.
- `PortfolioApp`: new AI-assisted Swing interface; executes computation off the event dispatch thread.
- `tests`: new reference engine and comparison/UI smoke tests.

## Model limitations

Sessions contain start/end times (integer seconds relative to simulation start), user ID and x/y coordinates. Radius is expressed in scaled coordinate units (coordinates multiplied by 10^7 and truncated), not metres. The legacy strict rule requiring a target session to start after the source's infection time is retained. Each person is reached at most once; the engine chooses the earliest qualifying contact and a single parent. The initial user is assumed infected at time zero. This simplified deterministic model does not include probabilities, incubation, recovery, realistic epidemiology, real devices, or the original fog infrastructure. The intervention changes only the initial user's contact availability; it is not a recreation of the original SIoT engine.

## Verification and attribution

See [test evidence](docs/TESTS.md), [provenance and AI disclosure](docs/PROVENANCE.md) and [publication review](docs/PUBLICATION.md). The GitHub Actions workflow has not yet run on GitHub. The reference implementation favours clarity over speed and is intended for small synthetic datasets. No open-source licence has been selected; public visibility does not grant general redistribution rights.
