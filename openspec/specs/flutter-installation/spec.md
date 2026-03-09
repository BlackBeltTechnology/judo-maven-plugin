# flutter-installation Specification

## Purpose

Manages the automated installation of Flutter SDK within Maven builds, supporting both versioned archive downloads and Git-based channel installations with proxy support, caching, and cross-platform compatibility.

## Architecture

The installation capability is centered around `InstallFlutterMojo` (Maven goal entry point), which delegates to `FlutterPluginFactory` to create a `FlutterInstaller`. The installer uses `FileDownloader` for HTTP downloads, `ArchiveExtractor` for archive extraction, `CacheResolver` for caching, and JGit for Git-based installations. `Platform` provides OS/architecture detection to select the correct download artifact.

Key classes:
- `InstallFlutterMojo` — Maven Mojo (`install-flutter` goal)
- `FlutterInstaller` — Orchestrates installation logic
- `FlutterPluginFactory` — Factory for creating installer with dependencies
- `DefaultFileDownloader` — HTTP/HTTPS file download with proxy/auth
- `DefaultArchiveExtractor` — Extracts zip, tar.gz, tar.xz, msi
- `DirectoryCacheResolver` / `RepositoryCacheResolver` — Artifact caching

## Requirements

### Requirement: Archive-based installation when version is specified

The plugin SHALL install Flutter from a versioned archive download when `flutterVersion` is configured.

#### Scenario: Install specific Flutter version
- **GIVEN** `flutterVersion` is set to `1.22.6` and `flutterChannel` is also set
- **WHEN** the `install-flutter` goal executes
- **THEN** the installer downloads the platform-specific archive from `flutterDownloadRoot`, extracts it to `installDirectory`, and ignores the channel setting

#### Scenario: Cached archive
- **GIVEN** `flutterVersion` is set and the archive already exists in the cache
- **WHEN** the `install-flutter` goal executes
- **THEN** the installer skips the download and extracts from the cached archive

### Requirement: Git-based installation when channel is specified

The plugin SHALL install Flutter by cloning the Git repository when `flutterChannel` is configured and `flutterVersion` is not set.

#### Scenario: Install from stable channel
- **GIVEN** `flutterChannel` is `stable` and `flutterVersion` is not set
- **WHEN** the `install-flutter` goal executes
- **THEN** the installer clones `flutterGitUrl` and checks out the `stable` branch

#### Scenario: Install from beta channel
- **GIVEN** `flutterChannel` is `beta`
- **WHEN** the `install-flutter` goal executes
- **THEN** the installer clones `flutterGitUrl` and checks out the `beta` branch

### Requirement: Proxy support

The plugin SHALL inherit proxy configuration from Maven settings for both HTTP downloads and Git operations.

#### Scenario: HTTP proxy for archive download
- **GIVEN** Maven settings contain an HTTP proxy configuration
- **WHEN** `FileDownloader.download()` is called
- **THEN** the download uses the configured proxy host, port, and credentials

#### Scenario: Git proxy for channel installation
- **GIVEN** Maven settings contain a proxy configuration and Git-based installation is used
- **WHEN** `FlutterInstaller.setupGitProxy()` is called
- **THEN** JGit is configured with the proxy settings

### Requirement: Skip installation

The plugin SHALL skip installation entirely when the `skip` parameter is `true` or when running in a test phase with `skipTests` enabled.

#### Scenario: Explicit skip
- **GIVEN** `skip` is set to `true`
- **WHEN** the `install-flutter` goal executes
- **THEN** no installation occurs and the build continues

### Requirement: Installation verification

The plugin SHALL verify a successful installation by running `flutter doctor`.

#### Scenario: Successful installation
- **WHEN** Flutter is installed (by either method)
- **THEN** `flutter doctor` is executed to verify the installation is functional

### Requirement: Upgrade detection

The plugin SHALL detect an existing Flutter installation and skip reinstallation if the correct version is already present.

#### Scenario: Already installed
- **GIVEN** Flutter is already installed at `installDirectory` with the requested version
- **WHEN** the `install-flutter` goal executes
- **THEN** the installer skips download/clone and reports the existing installation
