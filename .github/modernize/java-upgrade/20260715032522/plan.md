# Upgrade Plan: Demonxin/hospital-management (20260715032522)

- **Generated**: 2026-07-15 03:25:22
- **HEAD Branch**: main
- **HEAD Commit ID**: 85354a47e2e929f92a60eb10df251938609a9142

## Available Tools

**JDKs**
- JDK 1.8: project target (pom.xml: maven.compiler.source=1.8)
- JDK 17: C:\Program Files\Java\jdk-17.0.1\bin (installed)
- JDK 21: **<TO_BE_INSTALLED>** (required by Step 1 and final validation)

**Build Tools**
- Maven: **<TO_BE_INSTALLED>** (no system Maven found; no Maven wrapper detected)

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: appmod/java-upgrade-20260715032522
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java: upgrade from 8 to 21

## Technology Stack

| Technology/Dependency    | Current | Min Compatible | Why Incompatible                               |
| ------------------------ | ------- | -------------- | ---------------------------------------------- |
| Java                     | 1.8     | 21             | User requested upgrade to latest LTS (21)     |
| Maven (system/wrapper)   | none    | 3.9+ (recommended) | No Maven found locally; wrapper not present |
| maven-compiler-plugin    | 3.11.0  | 3.11.0         | OK; plugin version supports modern source/target |
| maven-surefire-plugin    | 3.1.2   | 3.1.2+         | OK for JDK 17/21 in most cases                 |

## Derived Upgrades

- Install JDK 21 and a compatible Maven (or install Maven 3.9+) before final validation (Step 1).
- No Kotlin detected; Kotlin-specific upgrades not required.

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|-----------|---------|--------|--------|--------|
| pom.xml | maven.compiler.source | 1.8 | upgrade | 21 | Target Java 21 requested |
| pom.xml | maven.compiler.target | 1.8 | upgrade | 21 | Target Java 21 requested |

### Source Code Changes

| File | Location | Current | Required Change | Reason |
|------|----------|---------|----------------|--------|
| (all) | code base | uses Java 8 language level | no immediate source changes required | Java 21 is backward compatible; runtime issues may appear for reflective access or removed APIs |

### Configuration Changes

No `application.properties` or container JDK pin detected in repository roots; update CI/CD files if present in external pipelines.

### CI/CD Changes

No Dockerfile or CI files detected under repository root during quick scan; if present in remote CI, update JDK version to 21.

### Risks & Warnings

- Reflection/internal API usage may compile but fail at runtime under JDK 21 (strong encapsulation). Mitigation: run full test suite and address any InaccessibleObjectException by using `--add-opens` as temporary mitigation or refactor to supported APIs.
- No Maven wrapper detected: plan will install/require Maven on the runner or instruct the user to install it.

## Upgrade Steps

- Step 1: Setup Environment — Install JDK 21 and Maven
  - **Rationale**: JDK 21 and Maven are required to compile and run tests targeting Java 21.
  - **Changes to Make**: Ensure JDK 21 available on PATH or specify path; install Maven 3.9+ or configure wrapper.
  - **Verification**: `#appmod-list-jdks` and `#appmod-list-mavens` show JDK 21 and Maven installed.

- Step 2: Baseline (skipped if base JDK missing)
  - **Rationale**: Capture current test pass rate for comparison. Base JDK (1.8) not present locally — will be skipped.
  - **Verification**: `mvn -v` and `mvn -DskipTests=false clean test` when baseline JDK is available.

- Step 3: Update `pom.xml` Java properties to 21
  - **Rationale**: Change compiler source/target properties to compile with Java 21.
  - **Changes to Make**: Edit `pom.xml` properties `maven.compiler.source` and `maven.compiler.target` to `21`.
  - **Verification**: `mvn -DskipTests=true clean test-compile` with JDK 21 returns SUCCESS.

- Step 4: Compile & Run Tests, fix failures
  - **Rationale**: Ensure source compiles and tests pass under Java 21.
  - **Changes to Make**: Address compilation/test failures (API removals, module access, test framework compatibility).
  - **Verification**: `mvn -q clean test` with JDK 21 — expect 100% pass rate.

- Step 5: CVE Validation & Fix
  - **Rationale**: Scan direct dependencies and upgrade any with known CVEs.
  - **Changes to Make**: Upgrade vulnerable dependencies or BOM versions.
  - **Verification**: `#appmod-validate-cves-for-java` reports resolved CVEs.

- Step 6: Final Validation & Summary
  - **Rationale**: Confirm all upgrade goals met and produce `summary.md`.
  - **Verification**: `mvn -q clean test` succeeds; create `summary.md` in session dir.


*** End of Plan ***
