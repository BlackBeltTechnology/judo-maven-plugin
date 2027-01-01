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

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
