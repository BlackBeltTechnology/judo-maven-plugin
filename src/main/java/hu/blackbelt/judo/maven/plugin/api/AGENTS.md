# AGENTS.md — `src/main/java/hu/blackbelt/judo/maven/plugin/api`

Shared API of the judo Maven plugin: download, archive extraction, cache, proxy and argument parsing, plus the exception hierarchy used by the Flutter tasks.

| File | Purpose |
| --- | --- |
| `ArchiveExtractionException.java` | Checked exception for archive extraction. Both constructors, `(String)` and `(String, Throwable)`, are package-private. |
| `ArchiveExtractor.java` | Interface with `extract(archive, destinationDirectory)` throwing `ArchiveExtractionException`. The file imports tar, gzip, zip and IO classes that it does not use. |
| `ArgumentsParser.java` | `parse(String)` splits on whitespace and keeps quoted phrases together. Returns an empty list for `null`, `"null"` or empty input, without appending `additionalArguments`. Otherwise appends `additionalArguments` and drops duplicates through `contains`. |
| `CacheDescriptor.java` | Immutable holder of `name`, `version` and `extension` with getters. Values are not validated. |
| `CacheResolver.java` | Interface `resolve(CacheDescriptor)` returning a `File`. |
| `DefaultArchiveExtractor.java` | `extract` for `msi` (runs `msiexec /a` via `Runtime.exec` with an unquoted path), `zip` (no canonical-path check), `xz` and gzip tar (canonical-path check through `startsWithPath`). |
| `DefaultFileDownloader.java` | Apache HttpClient implementation of `FileDownloader`. `download` sets `https.protocols` to `TLSv1.2` on every call, copies `file:` URLs, and never closes the HTTP response; closes the output stream only after a successful write, not in a `finally`. |
| `DirectoryCacheResolver.java` | `CacheResolver` that creates the cache directory if missing and returns `<name>-<version>.<extension>` inside it. The `mkdirs()` result is ignored. |
| `DownloadException.java` | Final checked exception for downloads. `(String)` is public; `(String, Throwable)` is package-private. |
| `FileDownloader.java` | Interface `download(downloadUrl, destination, userName, password)` throwing `DownloadException`. |
| `FlutterException.java` | Base checked exception of the Flutter tasks with public `(String)` and `(String, Throwable)` constructors. `InstallationException` and `TaskRunnerException` extend it. |
| `InstallationException.java` | Final `FlutterException` subclass, raised on installation failures, with two public constructors. |
| `ProcessExecutionException.java` | Checked exception for process execution, with `(String)` and `(Throwable)` constructors. It extends `Exception`, not `FlutterException`. |
| `ProxyConfig.java` | Holds `Proxy` entries. `getProxyForUrl` returns the first proxy whose `nonProxyHosts` does not match the host. `getSecureProxy` and `getInsecureProxy` pick by protocol. `Proxy.getUri` puts username and password into the URI. `toString` says "passport". |
| `TaskRunnerException.java` | Checked exception for task runs, extending `FlutterException`, with public `(String)` and `(String, Throwable)` constructors. |
| `Utils.java` | Static helpers `merge`, `prepend`, `normalize` (replaces `/` with the file separator), `implode` and `isRelative`. `implode` ignores its `separator` parameter and always joins with a space. |
