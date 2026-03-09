# Contributing to judo-maven-plugin

## Development Environment

### Required Tools

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 21 | [Zulu JDK](https://www.azul.com/downloads/?package=jdk) recommended |
| Maven | 3.8.x+ | [Download](https://maven.apache.org/download.cgi) |

Verify your setup:

```bash
java -version    # Should show Java 21
mvn -version     # Should show Maven 3.8.x or newer
```

> **Note:** The Maven wrapper (`./mvnw`) is included in the repository and can be used instead of a global Maven installation.

### JVM Configuration

The repository includes `.mvn/jvm.config` with pre-configured JVM settings:
- Heap: 1024 MB initial, 2048 MB max
- File encoding: UTF-8

## Build Commands

```bash
# Full build
mvn clean install

# Run tests only
mvn clean test

# Using Maven wrapper
./mvnw clean install
```

### Maven Profiles

| Profile | Command | Purpose |
|---------|---------|---------|
| `sign-artifacts` | `mvn clean install -Psign-artifacts` | Sign artifacts with GPG for release |
| `release-judong` | `mvn clean deploy -Prelease-judong` | Deploy to JudoNG Nexus repository |
| `release-central` | `mvn clean deploy -Prelease-central` | Deploy to Maven Central via OSSRH |
| `generate-github-asciidoc-diagrams` | `mvn clean install -Pgenerate-github-asciidoc-diagrams` | Generate PNG diagrams from AsciiDoc sources |
| `update-source-code-license` | `mvn clean install -Pupdate-source-code-license` | Update EPL-2.0 license headers in source files |

## Build Lifecycle

The plugin uses several Maven plugins in its build:

```mermaid
flowchart LR
    clean --> process-resources
    process-resources -->|flatten-maven-plugin| process-classes
    process-classes -->|maven-plugin-plugin<br/>descriptor + helpmojo| compile
    compile -->|maven-compiler-plugin<br/>Java 21| test
    test --> package
    package -->|maven-source-plugin<br/>jar-no-fork| install
    install --> deploy
```

## Code Structure

This is a single-module Maven plugin project. The source code is organized into four packages:

```mermaid
graph TD
    subgraph "hu.blackbelt.judo.maven.plugin"
        root[Root Package<br/>Mojos, Maven utilities]
    end

    subgraph "hu.blackbelt.judo.maven.plugin.flutter"
        flutter[Flutter Package<br/>Installation, execution, platform detection]
    end

    subgraph "hu.blackbelt.judo.maven.plugin.api"
        api[API Package<br/>Interfaces, downloaders, extractors, cache]
    end

    subgraph "hu.blackbelt.judo.maven.plugin.modules"
        modules[Modules Package<br/>Environment configuration]
    end

    root --> flutter
    root --> api
    flutter --> api
    root --> modules
```

### Key Classes

```mermaid
classDiagram
    class AbstractFlutterMojo {
        <<abstract>>
        +execute()
        #execute(FlutterPluginFactory)*
        #skipExecution()* boolean
    }
    class FlutterMojo {
        +arguments: String
        +execute(FlutterPluginFactory)
    }
    class InstallFlutterMojo {
        +flutterVersion: String
        +flutterChannel: String
        +execute(FlutterPluginFactory)
    }
    class FlutterPluginFactory {
        +getFlutterInstaller(ProxyConfig) FlutterInstaller
        +getFlutterExecutor(ProxyConfig) FlutterTaskRunner
    }
    class FlutterInstaller {
        +install()
        +setFlutterVersion(String)
        +setFlutterChannel(String)
    }
    class FlutterTaskRunner {
        <<interface>>
        +execute(String, Map)
    }
    class DefaultFlutterTaskRunner {
        +execute(String, Map)
    }

    AbstractFlutterMojo <|-- FlutterMojo
    AbstractFlutterMojo <|-- InstallFlutterMojo
    AbstractFlutterMojo --> FlutterPluginFactory
    FlutterPluginFactory --> FlutterInstaller
    FlutterPluginFactory --> DefaultFlutterTaskRunner
    FlutterTaskRunner <|.. DefaultFlutterTaskRunner
```

## Submitting Issues

Before submitting, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-maven-plugin/issues) — your problem may already be reported or resolved.

When filing a bug, include:
- Output of `java -version` and `mvn -version`
- Your `pom.xml` or `.flattened-pom.xml` (when relevant)
- A minimal reproduction case that demonstrates the failure

File new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-maven-plugin/issues/new/choose).

## Submitting Pull Requests

This project uses [GitHub's forking model](https://guides.github.com/activities/forking/). Fork the repository and submit pull requests from your fork.

For details on the CI/CD pipeline and branch conventions, see [CI Flow](.github/CIFLOW.md).
