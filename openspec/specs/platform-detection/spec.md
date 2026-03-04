# platform-detection Specification

## Purpose

Detects the current operating system and CPU architecture to determine the correct Flutter SDK download URL, archive format, and executable path.

## Architecture

The `Platform` class encapsulates platform information with two inner enums: `OS` (Windows, Mac, Linux, SunOS) and `Architecture` (x86, x64, ppc64le, s390x, arm64, armv7l). The static `guess()` method inspects Java system properties (`os.name`, `os.arch`) to construct the platform instance. This information drives archive filename construction, download URL generation, and executable path resolution.

Key classes:
- `Platform` — Main platform information holder with `flutterDownloadRoot`, `flutterGitUrl`, `os`, `architecture`, `classifier`, `channel`
- `Platform.OS` — Operating system enum with `guess()`, `getArchiveExtension()`, `getCodename()`
- `Platform.Architecture` — CPU architecture enum with `guess()`
- `Platform.Channel` — Flutter channel enum (`stable`, `beta`, `dev`)

## Requirements

### Requirement: Operating system detection

The `OS.guess()` method SHALL detect the operating system from the `os.name` Java system property.

#### Scenario: Windows detection
- **GIVEN** `os.name` contains `Windows`
- **WHEN** `OS.guess()` is called
- **THEN** `OS.Windows` is returned

#### Scenario: macOS detection
- **GIVEN** `os.name` contains `Mac`
- **WHEN** `OS.guess()` is called
- **THEN** `OS.Mac` is returned

#### Scenario: Linux detection
- **GIVEN** `os.name` contains `Linux`
- **WHEN** `OS.guess()` is called
- **THEN** `OS.Linux` is returned

#### Scenario: SunOS detection
- **GIVEN** `os.name` contains `SunOS`
- **WHEN** `OS.guess()` is called
- **THEN** `OS.SunOS` is returned

### Requirement: Architecture detection

The `Architecture.guess()` method SHALL detect the CPU architecture from the `os.arch` Java system property.

#### Scenario: x64 detection
- **GIVEN** `os.arch` is `amd64` or `x86_64`
- **WHEN** `Architecture.guess()` is called
- **THEN** `Architecture.x64` is returned

#### Scenario: ARM64 detection
- **GIVEN** `os.arch` is `aarch64`
- **WHEN** `Architecture.guess()` is called
- **THEN** `Architecture.arm64` is returned

### Requirement: Archive extension selection

The OS SHALL determine the correct archive extension for Flutter downloads.

#### Scenario: Windows archive
- **WHEN** the OS is Windows
- **THEN** `getArchiveExtension()` returns `zip`

#### Scenario: Linux/macOS archive
- **WHEN** the OS is Linux or Mac
- **THEN** `getArchiveExtension()` returns `tar.xz`

### Requirement: Download URL construction

The `Platform` SHALL construct the correct Flutter archive download URL from the OS codename, architecture, channel, and version.

#### Scenario: Linux x64 stable download
- **GIVEN** OS is Linux, architecture is x64, channel is stable, version is `1.22.6`
- **WHEN** `getFlutterDownloadFilename("1.22.6")` is called
- **THEN** the URL includes `stable/linux/flutter_linux_1.22.6-stable.tar.xz`

### Requirement: OS codename mapping

Each OS SHALL provide a codename used in Flutter download URLs.

#### Scenario: Codename values
- **WHEN** `getCodename()` is called
- **THEN** Windows returns `windows`, Mac returns `macos`, Linux returns `linux`
