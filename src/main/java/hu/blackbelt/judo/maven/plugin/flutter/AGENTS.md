# AGENTS.md — `src/main/java/hu/blackbelt/judo/maven/plugin/flutter`

Flutter support of the judo Maven plugin: installing the Flutter SDK (archive or git), locating its binary, and running `flutter` commands with proxy settings.

| File | Purpose |
| --- | --- |
| `DefaultFlutterTaskRunner.java` | Runs a Flutter task through `execute(args, environment)`. `buildProxyVariables` overwrites the `noproxy` key in its loop, keeping only the last host. The computed `absoluteTaskLocation` is never passed to `FlutterExecutor`. `maskPassword` masks passwords only in printed task arguments that contain `proxy=`. |
| `FlutterExecutor.java` | Runs the binary from `config.getFlutterPath()`, placed first in `arguments`, through `ProcessExecutor`. `executeAndGetResult` and `executeAndRedirectOutput` are the entry points. The binary's parent directory is added to PATH. |
| `FlutterExecutorConfig.java` | Interface `FlutterExecutorConfig` with `getFlutterPath`, `getInstallDirectory`, `getWorkingDirectory`, `getPlatform`. Package-private `DefaultFlutterExecutorConfig` resolves `\bin\flutter.bat` on Windows and `/bin/flutter` elsewhere. |
| `FlutterInstaller.java` | Installs Flutter from an archive or from git. `install()` is `synchronized` on a static lock and skips when `flutterIsAlreadyInstalled` matches the version or channel. `setupGitProxy` sets the global `ProxySelector` and reads `proxy.host` even when `getProxyForUrl` returns null. The text "Set remote to" logs without changing the remote. Several `InstallationException`s drop the cause. |
| `FlutterPluginFactory.java` | Builds the installer and the task runner through `getFlutterInstaller(ProxyConfig)` and `getFlutterExecutor(ProxyConfig)`. The default cache directory is `cache` under the install directory. `getFlutterExecutor` returns a `FlutterTaskRunner`. |
| `FlutterTaskRunner.java` | Interface with `execute(args, environment)` throwing `TaskRunnerException`. |
| `InstallConfig.java` | Interface for install, temp and working directories, `CacheResolver` and `Platform`. Package-private `DefaultInstallConfig` stores them as given. |
| `Platform.java` | Package-private `Architecture`, `OS` and `Channel` enums and class `Platform`. `guess` reads `os.arch`, `os.version` and `os.name`. `OS.getCodename` maps `SunOS` to `linux`. `getFlutterDownloadFilename` builds the download path from `channel`, `getCodename` and `getArchiveExtension`. |
| `ProcessExecutor.java` | Package-private wrapper around Apache Commons Exec. `executeAndGetResult` returns trimmed UTF-8 stdout on exit 0. `executeAndRedirectOutput` logs each line at info. `extendPathVariable` always appends a separator, which leaves an empty PATH entry (the current directory on POSIX). |
