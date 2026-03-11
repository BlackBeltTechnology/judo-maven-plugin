# flutter-execution Specification

## Purpose

Executes Flutter CLI commands as a Maven build goal, with support for custom arguments, environment variables, and automatic proxy configuration inheritance from Maven settings.

## Architecture

The execution capability flows from `FlutterMojo` (Maven goal) through `FlutterPluginFactory` to `DefaultFlutterTaskRunner`, which parses arguments and builds the execution environment. `FlutterExecutor` wraps `ProcessExecutor` to run the Flutter binary with proper PATH and environment configuration. `Platform` determines the correct Flutter executable path per OS.

Key classes:
- `FlutterMojo` — Maven Mojo (`flutter` goal, default phase: `GENERATE_RESOURCES`)
- `FlutterTaskRunner` / `DefaultFlutterTaskRunner` — Parses arguments, builds proxy env vars, delegates execution
- `FlutterExecutor` — Wraps process execution with Flutter-specific config
- `ProcessExecutor` — Low-level process execution (Commons Exec)
- `FlutterExecutorConfig` — Configuration: Flutter path, install dir, working dir, platform
- `ArgumentsParser` — Splits argument strings into token lists

## Requirements

### Requirement: Execute Flutter CLI commands

The plugin SHALL execute arbitrary Flutter CLI commands specified via the `arguments` parameter.

#### Scenario: Default pub get
- **GIVEN** no `arguments` parameter is configured
- **WHEN** the `flutter` goal executes
- **THEN** `flutter pub get` is run in the `workingDirectory`

#### Scenario: Custom arguments
- **GIVEN** `arguments` is set to `build web --release`
- **WHEN** the `flutter` goal executes
- **THEN** `flutter build web --release` is run in the `workingDirectory`

#### Scenario: Command-line override
- **GIVEN** `-Dflutter-arguments="doctor"` is passed on the command line
- **WHEN** the `flutter` goal executes
- **THEN** `flutter doctor` is run instead of the POM-configured arguments

### Requirement: Proxy environment variables

The plugin SHALL convert Maven proxy settings to `HTTP_PROXY` and `HTTPS_PROXY` environment variables when `flutterInheritsProxyConfigFromMaven` is `true`.

#### Scenario: Proxy inheritance enabled
- **GIVEN** Maven settings contain proxy `http://proxy:8080` and `flutterInheritsProxyConfigFromMaven` is `true`
- **WHEN** the Flutter command is executed
- **THEN** `HTTP_PROXY` and `HTTPS_PROXY` environment variables are set to the Maven proxy URL

#### Scenario: Proxy inheritance disabled
- **GIVEN** `flutterInheritsProxyConfigFromMaven` is `false`
- **WHEN** the Flutter command is executed
- **THEN** no proxy environment variables are injected

### Requirement: Custom environment variables

The plugin SHALL pass user-configured environment variables to the Flutter process.

#### Scenario: Environment variable injection
- **GIVEN** `environmentVariables` contains `<MY_VAR>my_value</MY_VAR>`
- **WHEN** the Flutter command is executed
- **THEN** the process environment includes `MY_VAR=my_value`

### Requirement: Platform-specific executable resolution

The plugin SHALL use the correct Flutter executable path based on the detected operating system.

#### Scenario: Windows
- **WHEN** running on Windows
- **THEN** the Flutter executable is resolved as `<installDirectory>\bin\flutter.bat`

#### Scenario: Unix-like systems
- **WHEN** running on macOS or Linux
- **THEN** the Flutter executable is resolved as `<installDirectory>/bin/flutter`

### Requirement: Skip execution

The plugin SHALL skip execution when the `skip` parameter is `true` or during test phases with `skipTests` enabled.

#### Scenario: Explicit skip
- **GIVEN** `skip` is `true`
- **WHEN** the `flutter` goal executes
- **THEN** no Flutter command is run and the build continues

### Requirement: Output redirection

The plugin SHALL redirect Flutter command output to the Maven logger.

#### Scenario: Standard output
- **WHEN** a Flutter command produces output
- **THEN** stdout and stderr are redirected to the Maven build log
