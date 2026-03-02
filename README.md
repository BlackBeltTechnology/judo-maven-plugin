# JUDO Maven Plugin

A Maven plugin that manages Flutter SDK installation and command execution within Maven builds. It handles downloading, caching, and running Flutter — no pre-installed Flutter required. Maven proxy settings are automatically inherited.

## Plugin Coordinates

```xml
<plugin>
    <groupId>hu.blackbelt.judo</groupId>
    <artifactId>judo-maven-plugin</artifactId>
    <version>1.0.1-SNAPSHOT</version>
</plugin>
```

## Goals

The plugin provides two goals: one to install Flutter, and one to run Flutter commands.

### `install-flutter` — Install Flutter SDK

Downloads and installs Flutter either from a versioned archive or by cloning the Git repository (when using a channel). Archives are cached locally to avoid repeated downloads.

```xml
<execution>
    <id>install-flutter</id>
    <phase>generate-sources</phase>
    <goals>
        <goal>install-flutter</goal>
    </goals>
    <configuration>
        <flutterVersion>1.22.6</flutterVersion>
        <flutterChannel>stable</flutterChannel>
        <workingDirectory>${basedir}</workingDirectory>
        <flutterDownloadRoot>https://storage.googleapis.com/flutter_infra/releases/</flutterDownloadRoot>
        <flutterGitUrl>https://github.com/flutter/flutter.git</flutterGitUrl>
        <skip>false</skip>
        <installDirectory>${basedir}/.flutter</installDirectory>
        <tempDirectory>${basedir}/target/temp</tempDirectory>
        <environmentVariables>
            <TEST_VAR>${project.build.directory}</TEST_VAR>
        </environmentVariables>
    </configuration>
</execution>
```

Command-line execution:

```bash
mvn judo:install-flutter -Dflutter-channel="beta"
```

#### Parameters

| Parameter | CLI Property | Default | Description |
|-----------|-------------|---------|-------------|
| `flutterVersion` | `-Dflutter-version` | — | Specific Flutter version to install from archive. When set, `flutterChannel` is ignored. |
| `flutterChannel` | `-Dflutter-channel` | `stable` | Flutter channel (`stable`, `beta`, `dev`). Uses Git-based installation. Only used when `flutterVersion` is not set. |
| `workingDirectory` | `-Dflutter-working-directory` | `${basedir}` | Base directory for running Flutter commands (usually contains `pubspec.yaml`). |
| `flutterDownloadRoot` | `-Dflutter-download-root` | `https://storage.googleapis.com/flutter_infra/releases/` | Base URL for downloading Flutter archives. |
| `flutterGitUrl` | `-Dflutter-git-url` | `https://github.com/flutter/flutter.git` | Git repository URL for channel-based installation. |
| `skip` | `-Dflutter-install-skip` | `false` | Skip installation entirely. |
| `installDirectory` | `-Dflutter-install-directory` | `${basedir}/.flutter` | Directory where Flutter SDK is installed. |
| `tempDirectory` | `-Dflutter-temp-directory` | `${basedir}/target/temp` | Temporary directory used during installation. |
| `environmentVariables` | — | — | Additional environment variables passed to Flutter. |

### `flutter` — Run Flutter Commands

Executes Flutter CLI commands using the installed SDK. Inherits Maven proxy configuration by default.

```xml
<execution>
    <id>flutter</id>
    <phase>compile</phase>
    <goals>
        <goal>flutter</goal>
    </goals>
    <configuration>
        <arguments>pub get</arguments>
        <workingDirectory>${basedir}</workingDirectory>
        <skip>false</skip>
        <installDirectory>${basedir}/.flutter</installDirectory>
        <environmentVariables>
            <TEST_VAR>${project.build.directory}</TEST_VAR>
        </environmentVariables>
    </configuration>
</execution>
```

Command-line execution:

```bash
mvn judo:flutter -Dflutter-arguments="doctor"
```

#### Parameters

| Parameter | CLI Property | Default | Description |
|-----------|-------------|---------|-------------|
| `arguments` | `-Dflutter-arguments` | `pub get` | Arguments passed to the Flutter CLI. |
| `workingDirectory` | `-Dflutter-working-directory` | `${basedir}` | Base directory for running Flutter commands. |
| `skip` | `-Dflutter-skip` | `false` | Skip execution entirely. |
| `installDirectory` | `-Dflutter-install-directory` | `${basedir}/.flutter` | Base directory of the Flutter installation. |
| `environmentVariables` | — | — | Additional environment variables passed to Flutter. |

## Architecture

The plugin is organized into three packages with clear separation of concerns:

```mermaid
graph TD
    subgraph "Maven Integration"
        AM[AbstractFlutterMojo]
        FM[FlutterMojo<br/>flutter goal]
        IM[InstallFlutterMojo<br/>install-flutter goal]
    end

    subgraph "Flutter Core"
        FPF[FlutterPluginFactory]
        FI[FlutterInstaller]
        FE[FlutterExecutor]
        PE[ProcessExecutor]
        PL[Platform]
    end

    subgraph "API Layer"
        AE[ArchiveExtractor]
        FD[FileDownloader]
        CR[CacheResolver]
        PC[ProxyConfig]
    end

    FM --> AM
    IM --> AM
    AM --> FPF
    FPF --> FI
    FPF --> FE
    FI --> AE
    FI --> FD
    FI --> CR
    FI --> PL
    FE --> PE
    PE --> PL
```

### Installation Flow

Two installation strategies are supported depending on configuration:

```mermaid
sequenceDiagram
    participant Maven
    participant InstallMojo
    participant Factory as FlutterPluginFactory
    participant Installer as FlutterInstaller
    participant Cache as CacheResolver
    participant Downloader as FileDownloader

    Maven->>InstallMojo: execute()
    InstallMojo->>Factory: getFlutterInstaller(proxyConfig)
    Factory-->>InstallMojo: FlutterInstaller
    InstallMojo->>Installer: install()

    alt Version specified (archive mode)
        Installer->>Cache: resolve(descriptor)
        alt Cache miss
            Installer->>Downloader: download(url, dest)
            Downloader-->>Installer: archive file
            Installer->>Installer: extract archive
        end
    else Channel specified (git mode)
        Installer->>Installer: git clone / checkout channel
    end

    Installer->>Installer: flutter doctor (verify)
```

### Execution Flow

```mermaid
sequenceDiagram
    participant Maven
    participant FlutterMojo
    participant TaskRunner as DefaultFlutterTaskRunner
    participant Executor as FlutterExecutor
    participant Process as ProcessExecutor

    Maven->>FlutterMojo: execute()
    FlutterMojo->>TaskRunner: execute(args, env)
    TaskRunner->>TaskRunner: parse arguments
    TaskRunner->>TaskRunner: build proxy env vars
    TaskRunner->>Executor: executeAndRedirectOutput(logger)
    Executor->>Process: run flutter command
    Process-->>Maven: output to logger
```

### Dependency Graph

```mermaid
graph LR
    subgraph External
        JGit[Eclipse JGit<br/>Git operations]
        CC[Commons Compress<br/>Archive extraction]
        CE[Commons Exec<br/>Process execution]
        HC[Apache HttpClient<br/>File downloads]
        ME[Mojo Executor<br/>Plugin chaining]
        SLF4J[SLF4J<br/>Logging]
    end

    subgraph Plugin
        Install[FlutterInstaller] --> JGit
        Install --> CC
        Install --> HC
        Execute[ProcessExecutor] --> CE
        Mojo[AbstractFlutterMojo] --> ME
        Mojo --> SLF4J
    end
```

## Full Example

A complete POM that installs Flutter (beta channel), enables web, runs `pub get`, and launches in Chrome:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>hu.blackbelt.judo</groupId>
    <version>1.0.0-SNAPSHOT</version>
    <artifactId>judo-maven-plugin-test</artifactId>

    <build>
        <plugins>
            <plugin>
                <groupId>hu.blackbelt.judo</groupId>
                <artifactId>judo-maven-plugin</artifactId>
                <version>1.0.0-SNAPSHOT</version>
                <executions>
                    <execution>
                        <id>install-flutter</id>
                        <phase>generate-sources</phase>
                        <goals>
                            <goal>install-flutter</goal>
                        </goals>
                        <configuration>
                            <flutterChannel>beta</flutterChannel>
                        </configuration>
                    </execution>

                    <execution>
                        <id>flutter-config-enable-web</id>
                        <phase>compile</phase>
                        <goals><goal>flutter</goal></goals>
                        <configuration>
                            <arguments>config --enable-web</arguments>
                        </configuration>
                    </execution>

                    <execution>
                        <id>flutter-pub-get</id>
                        <phase>compile</phase>
                        <goals><goal>flutter</goal></goals>
                    </execution>

                    <execution>
                        <id>run-chrome</id>
                        <phase>compile</phase>
                        <goals><goal>flutter</goal></goals>
                        <configuration>
                            <arguments>run -d chrome</arguments>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```
