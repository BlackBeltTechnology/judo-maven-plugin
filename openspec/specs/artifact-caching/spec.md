# artifact-caching Specification

## Purpose

Caches downloaded Flutter SDK archives to avoid repeated downloads across builds. Supports both directory-based caching and Maven local repository-based caching.

## Architecture

The `CacheResolver` interface defines a single `resolve(CacheDescriptor)` method that returns a `File` pointing to the cached artifact. Two implementations exist: `DirectoryCacheResolver` (stores files in a flat directory) and `RepositoryCacheResolver` (stores files in the Maven local repository using Aether). The `CacheDescriptor` describes an artifact by name, version, and classifier.

Key classes:
- `CacheResolver` — Interface with `resolve(CacheDescriptor)` method
- `DirectoryCacheResolver` — Simple directory-based cache implementation
- `RepositoryCacheResolver` — Maven local repository cache using Aether's `RepositorySystemSession`
- `CacheDescriptor` — Descriptor holding `name`, `version`, and `classifier` for cache key construction

## Requirements

### Requirement: Cache resolution interface

The `CacheResolver` interface SHALL provide a `resolve(CacheDescriptor)` method that returns a `File` path where the cached artifact is (or should be) stored.

#### Scenario: Resolve cache path
- **GIVEN** a `CacheDescriptor` with name `flutter`, version `1.22.6`, classifier `linux-x64`
- **WHEN** `resolve(descriptor)` is called
- **THEN** a `File` path is returned representing where this artifact should be cached

### Requirement: Directory-based caching

`DirectoryCacheResolver` SHALL store cached artifacts in a configured directory using the cache descriptor to construct the filename.

#### Scenario: Cache hit
- **GIVEN** a `DirectoryCacheResolver` with cache directory `/tmp/cache` and a previously downloaded archive
- **WHEN** `resolve(descriptor)` returns a path and the file exists
- **THEN** the download is skipped and the cached file is used

#### Scenario: Cache miss
- **GIVEN** a `DirectoryCacheResolver` with cache directory `/tmp/cache`
- **WHEN** `resolve(descriptor)` returns a path and the file does not exist
- **THEN** the archive is downloaded to the resolved path

### Requirement: Maven repository-based caching

`RepositoryCacheResolver` SHALL store cached artifacts in the Maven local repository using Aether coordinates.

#### Scenario: Repository cache resolution
- **GIVEN** a `RepositoryCacheResolver` configured with a `RepositorySystemSession`
- **WHEN** `resolve(descriptor)` is called
- **THEN** the artifact path is resolved within the Maven local repository structure

### Requirement: Cache descriptor construction

`CacheDescriptor` SHALL uniquely identify a cached artifact by its name, version, and platform classifier.

#### Scenario: Unique identification
- **GIVEN** two descriptors with different classifiers (`linux-x64` vs `windows-x64`)
- **WHEN** both are resolved
- **THEN** they map to different cache paths
