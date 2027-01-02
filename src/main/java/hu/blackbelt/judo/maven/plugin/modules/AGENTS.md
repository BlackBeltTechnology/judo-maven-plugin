# AGENTS.md — `src/main/java/hu/blackbelt/judo/maven/plugin/modules`

Module of the judo Maven plugin holding the Maven build environment used to run the generator plugins.

| File | Purpose |
| --- | --- |
| `Environment.java` | Lombok `@Builder` holder of the Maven project, session, plugin manager and generator version fields. `getEpsilonMavenPlugin` builds the Epsilon plugin element. `getPluginDependecies` copies the generator-runner dependencies with Epsilon core and EMF excluded; the method name is misspelled. `setGeneratorGroupAndVersion` logs "setGeneratorGroupAndPermission" and writes four project properties. |
