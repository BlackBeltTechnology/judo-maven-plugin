# judo-maven-plugin - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-maven-plugin
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.8.x with CI-friendly versioning (`${revision}`)

1. Maven plugin that automates Flutter SDK installation within Maven builds — downloads versioned archives or clones from Git by channel (stable/beta/dev)
2. Executes Flutter CLI commands (pub get, doctor, build, etc.) as Maven goals with automatic proxy inheritance from Maven settings
3. Provides cross-platform support (Windows, macOS, Linux) with platform-specific archive handling and executable detection
4. Caches downloaded Flutter archives locally (directory-based or Maven repository-based) to avoid repeated downloads
5. Integrates with Maven's lifecycle phases so Flutter operations run automatically during builds

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-maven-plugin/
├── src/main/java/hu/blackbelt/judo/maven/plugin/  # Plugin source code
│   ├── *.java                    # Mojos and Maven utilities
│   ├── flutter/                  # Flutter installation, execution, platform detection
│   ├── api/                      # Interfaces, downloaders, extractors, cache, exceptions
│   └── modules/                  # Environment configuration
├── src/main/resources/META-INF/  # Maven plugin metadata and m2e lifecycle mapping
├── .github/workflows/            # CI/CD GitHub Actions
├── .mvn/                         # Maven wrapper and JVM config
├── openspec/                     # Spec-driven development configuration
└── .claude/                      # Claude AI skills
```

## Core Modules

This is a single-module Maven plugin. The code is organized into four packages by responsibility:

### Maven Integration Layer

| Class | Purpose |
|-------|---------|
| `AbstractFlutterMojo` | Abstract base Mojo — handles skip logic, directory management, test-phase detection, and factory creation |
| `FlutterMojo` | `flutter` goal — executes Flutter CLI commands with proxy and environment support |
| `InstallFlutterMojo` | `install-flutter` goal — manages Flutter SDK installation (archive or Git) |
| `MojoUtils` | Maven execution utilities |
| `RepositoryCacheResolver` | Cache resolver backed by Maven's local repository (via Aether) |
| `PropertyResolver`, `ExpansionBuffer`, `CircularDefinitionPreventer` | Maven property expansion utilities |
| `MavenLog`, `Log` | Logging adapter wrapping Maven's logger for SLF4J compatibility |

### Flutter Core (`flutter/` package)

| Class | Purpose |
|-------|---------|
| `FlutterPluginFactory` | Factory — creates FlutterInstaller and FlutterTaskRunner instances with proper configuration |
| `FlutterInstaller` | Orchestrates Flutter SDK installation: archive download + extraction, or Git clone by channel |
| `FlutterExecutor` | Wraps ProcessExecutor to run Flutter commands with proper environment |
| `DefaultFlutterTaskRunner` | Implements `FlutterTaskRunner` — parses arguments, builds proxy env vars, delegates to executor |
| `ProcessExecutor` | Low-level process execution using Apache Commons Exec |
| `Platform` | Platform detection (OS + Architecture) and platform-specific download URL/filename construction |
| `InstallConfig` / `FlutterExecutorConfig` | Configuration interfaces with default implementations |

### API Layer (`api/` package)

| Interface | Implementation | Purpose |
|-----------|---------------|---------|
| `ArchiveExtractor` | `DefaultArchiveExtractor` | Extracts zip, tar.gz, tar.xz, msi archives (Commons Compress) |
| `FileDownloader` | `DefaultFileDownloader` | Downloads files via HTTP/HTTPS with proxy and auth support (HttpClient) |
| `CacheResolver` | `DirectoryCacheResolver` | Directory-based artifact caching |
| `FlutterTaskRunner` | `DefaultFlutterTaskRunner` | Flutter command execution interface |

Exception hierarchy: `FlutterException` (base) → `InstallationException`, `DownloadException`, `ArchiveExtractionException`, `ProcessExecutionException`, `TaskRunnerException`

### Modules (`modules/` package)

| Class | Purpose |
|-------|---------|
| `Environment` | Lombok `@Builder` configuration for Epsilon plugin integration |

## Technology Stack

### Core Technologies
- **Maven Plugin API** 3.1.0 — Plugin development framework (`@Mojo`, `@Parameter`, `@Component`)
- **Eclipse JGit** 5.10.0 — Git operations for channel-based Flutter installation
- **Apache Commons Compress** 1.20 — Archive extraction (zip, tar.gz, tar.xz)
- **Apache Commons Exec** 1.3 — External process execution
- **Apache HttpClient** 4.5.13 — HTTP file downloads with proxy support
- **Mojo Executor** 2.3.1 — Maven plugin execution chaining
- **Lombok** 1.18.48 — Code generation (`@Builder`, `@Getter`, `@NonNull`)
- **SLF4J** 2.0.16 — Logging facade
- **OSGi Core** 6.0.0 — OSGi annotations (provided scope)

### Build & Quality
- **Maven Compiler Plugin** 3.10.1 — Java 21 compilation
- **Maven Plugin Plugin** 3.8.2 — Plugin descriptor and help mojo generation
- **Flatten Maven Plugin** 1.3.0 — CI-friendly `${revision}` version resolution
- **Nexus Staging Maven Plugin** — Deployment to JudoNG Nexus and Maven Central
- **Sign Maven Plugin** — Artifact signing for releases

## Build Commands

```bash
# Full build
mvn clean install

# Tests only
mvn clean test

# Using Maven wrapper
./mvnw clean install
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `sign-artifacts` | Sign artifacts with GPG for release |
| `release-judong` | Deploy to JudoNG Nexus (`nexus.judo.technology`) |
| `release-central` | Deploy to Maven Central via OSSRH |
| `generate-github-asciidoc-diagrams` | Generate PNG diagrams from AsciiDoc with PlantUML |
| `update-source-code-license` | Update EPL-2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Single-module POM with CI-friendly versioning, 5 profiles, all dependencies |
| `.mvn/jvm.config` | JVM settings: `-Xms1024m -Xmx2048m -Dfile.encoding=UTF-8` |
| `.mvn/extensions.xml` | Maven extensions: wagon-file, wagon-webdav, buildtime, profile-activator |
| `src/main/resources/META-INF/m2e/lifecycle-mapping-metadata.xml` | Eclipse M2E integration for install-flutter and flutter goals |
| `.github/workflows/build.yml` | Main CI pipeline: build, test, deploy, release |
| `logback-test.xml` | Logback test configuration |

## Development Environment

**Required:**
- Java 21 JDK (Zulu distribution recommended)
- Maven 3.8.x+ (or use included `./mvnw` wrapper)

**IDE Setup:**
- `.vscode/settings.json` and `.zed/settings.json` are provided with Java format/autobuild disabled

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** CI-friendly `${revision}` = `1.0.1-SNAPSHOT`
- **Branching Model:** GitFlow — see [CIFLOW.md](.github/CIFLOW.md) for full details
- **Branch Naming:** `feature/JNG-XXX_description`, `bugfix/JNG-XXX_description`, `support/JNG-XXX_description`
- **Rule:** Every commit must reference a JIRA ticket (`JNG-XXX`)

## Important Notes

1. This is a **single-module** project (no `<modules>` in pom.xml) — all code lives under `src/main/java`
2. The `project-repositoryId` property in pom.xml still references `judo-meta-esm` — this appears to be a copy-paste artifact
3. There are **no tests** in the project currently — Hamcrest is declared as a test dependency but unused
4. Two installation strategies exist: **archive-based** (when `flutterVersion` is set) and **Git-based** (when `flutterChannel` is set, default: `stable`)
5. The plugin prefix is `judo` — goals are invoked as `judo:install-flutter` and `judo:flutter`
6. Proxy configuration is automatically inherited from Maven settings — no manual proxy setup needed
7. The `Platform` class auto-detects OS (Windows/Mac/Linux/SunOS) and architecture (x86/x64/arm64/etc.) to download the correct Flutter archive

## Related Documentation

- [README.md](README.md) — Plugin usage guide with parameter tables and full examples
- [CONTRIBUTING.md](CONTRIBUTING.md) — Build setup, code structure, and submission guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline, branching strategy, and version numbering
