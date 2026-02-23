# CloudSim Task Offloading — quick setup

This repository contains the CloudSim-based CPOATOM simulation project.

What the scripts do
- `setup.ps1`: checks Java, downloads Apache Maven 3.9.12 into `tools/` (if missing), prefetches dependencies and builds the shaded JAR.
- `run.ps1`: finds the built shaded JAR in `target/` and runs it with `java -jar`.

How to run
- `powershell -ExecutionPolicy Bypass -File setup.ps1`
- `powershell -ExecutionPolicy Bypass -File run.ps1`

Notes
- `tools/` is ignored by `.gitignore`. The scripts use the local Maven so you don't need Maven on PATH.
