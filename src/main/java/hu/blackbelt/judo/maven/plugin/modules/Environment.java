package hu.blackbelt.judo.maven.plugin.modules;

import com.vdurmont.semver4j.Semver;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.plugin.*;
import org.apache.maven.plugin.descriptor.PluginDescriptor;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.component.repository.ComponentDependency;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.RepositoryBuilder;
import org.eclipse.jgit.revwalk.RevCommit;
import org.twdata.maven.mojoexecutor.MavenCompatibilityHelper;
import org.twdata.maven.mojoexecutor.MojoExecutor;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class Environment {

    public static final String MAVEN_RESOURCES_PLUGIN_VERSION = "3.2.0";
    public static final String MAVEN_EXEC_PLUGIN_VERSION = "3.0.0";
    public static final String MAVEN_BUNDLE_PLUGIN_VERSION = "3.5.1";
    public static final String MAVEN_ARCHETYPE_PLUGIN_VERSION = "3.2.0";
    public static final String SLF4J_API_VERSION = "1.6.2";

    MavenProject project;
    MavenSession mavenSession;
    BuildPluginManager pluginManager;
    Log log;

    public Plugin getMavenExecPlugin(List<Dependency> dependencies) {
        return plugin(
                groupId("org.codehaus.mojo"),
                artifactId("exec-maven-plugin"),
                version(MAVEN_EXEC_PLUGIN_VERSION),
                dependencies);
    }

    public Plugin getMavenArchetypePlugin(List<Dependency> dependencies) {
        return plugin(
                groupId("org.apache.maven.plugins"),
                artifactId("maven-archetype-plugin"),
                version(MAVEN_ARCHETYPE_PLUGIN_VERSION),
                dependencies);
    }

    public Plugin getMavenResourcesPlugin() {
        return plugin(
                groupId("org.apache.maven.plugins"),
                artifactId("maven-resources-plugin"),
                version(MAVEN_RESOURCES_PLUGIN_VERSION)
        );
    }

    public File getProjectRoot() {
        MavenProject project = mavenSession.getCurrentProject();
        while (project.hasParent()) {
            project = project.getParent();
        }
        return project.getFile().getParentFile();
    }


    public Git getProjectGitRepository() throws IOException, GitAPIException {
        File gitMarker = new File(getProjectRoot(), ".git");
        log.info("Checking git: " + getProjectRoot());
        if (gitMarker.exists()) {
            Repository repo =
                    new RepositoryBuilder().findGitDir(getProjectRoot())
                            .build();
            Git git = Git.open(repo.getDirectory());
            return git;
            /*
            Git git = Git.open(getProjectRoot());
            if (!git.status().call().isClean()) {
                log.info("GIT state is dirty");
                git.stashCreate().call();
            }
            return git; */
        } else {
            log.warn("No git version");
        }
        return null;
    }

    public String getGitHash() {
        Git git = null;
        try {
            git = getProjectGitRepository();
        } catch (IOException | GitAPIException e) {
            log.warn("Could not determinate git: " + e.getMessage());
        }
        if (git != null) {

            /*
            RevWalk walk = new RevWalk(git);
            ObjectId head = null;
            try {
                head = git.resolve( "HEAD" );
                if ( head != null ) {
                    RevCommit lastCommit = walk.parseCommit( head );
                    return lastCommit.getId().getName();
                }
            } catch (IOException e) {
            }
            */
            RevCommit latestCommit = null;
            try {
                latestCommit = git.log().setMaxCount(1).call().iterator().next();
                if (!git.status().call().isClean()) {
                    return latestCommit.getName() + "-dirty-" + System.currentTimeMillis();
                } else {
                    return latestCommit.getName();
                }
            } catch (GitAPIException e) {
                log.warn("GIT error: " + e.getMessage());
            }
        }
        return null;
    }

    public Semver getTatamiWorkflowPluginVersion() throws MojoExecutionException {
        Semver semver = new Semver(getTatamiWorkflowMavenPlugin().getVersion(), Semver.SemverType.LOOSE);
        return semver;
    }

    public Semver getTatamiClientVersion() throws MojoExecutionException {
        String tatamiClientVersion = project.getProperties().getProperty("judo-tatami-client-version");
        if (tatamiClientVersion == null) {
            MavenProject currentProject = mavenSession.getCurrentProject();

            if (currentProject != null) {
                for (Dependency d : currentProject.getDependencies()) {
                    if ("hu.blackbelt.judo.tatami".equals(d.getGroupId()) && "judo-tatami-esm2ui".equals(d.getArtifactId())) {
                        tatamiClientVersion = d.getVersion();
                        break;
                    }
                }

                if (tatamiClientVersion == null || tatamiClientVersion.trim().equals("")) {
                    DependencyManagement dm = currentProject.getDependencyManagement();
                    if (dm != null && currentProject != null) {
                        for (Dependency d : dm.getDependencies()) {
                            if ("hu.blackbelt.judo.tatami".equals(d.getGroupId()) && "judo-tatami-esm2ui".equals(d.getArtifactId())) {
                                tatamiClientVersion = d.getVersion();
                                break;
                            }
                        }
                    }
                }
            }
        }
        Semver semver = new Semver(tatamiClientVersion, Semver.SemverType.LOOSE);
        return semver;
    }

    public String getTatamiVersionFromPom() throws MojoExecutionException {
        String tatamiVersion = project.getProperties().getProperty("judo-tatami-version");
        // If property not set trying to determinate plugin version.
        if (tatamiVersion == null) {
            MavenProject currentProject = mavenSession.getCurrentProject();
            PluginManagement pm = currentProject.getPluginManagement();
            if (pm != null && currentProject != null) {
                for (Plugin p : pm.getPlugins()) {
                    if ("hu.blackbelt.judo.tatami".equals(p.getGroupId()) && "judo-tatami-workflow-maven-plugin".equals(p.getArtifactId())) {
                        tatamiVersion = p.getVersion();
                        break;
                    }
                }
            }
        }
        return tatamiVersion;
    }

    public Plugin getTatamiWorkflowMavenPlugin() throws MojoExecutionException {
        return getTatamiWorkflowMavenPlugin(null);
    }

    public Plugin getTatamiWorkflowMavenPlugin(Semver tatamiVersionGiven) throws MojoExecutionException {
        String tatamiVersion = null;
        if (tatamiVersionGiven == null) {
            tatamiVersion = getTatamiVersionFromPom();
        } else {
            tatamiVersion = tatamiVersionGiven.toString();
        }

        if (tatamiVersion == null || tatamiVersion.trim().equals("")) {
            throw new MojoExecutionException("Tatami version is not provided. Please provide it in pom.xml \n" +
                    "with '<judo-tatami-version>version<judo-tatami-version>' \n" +
                    "or provide with as system parameter with '-Djudo-tatami-version=version' argument. ");
        }

        return plugin(
                groupId("hu.blackbelt.judo.tatami"),
                artifactId("judo-tatami-workflow-maven-plugin"),
                version(tatamiVersion.toString()),
                slf4jDependencies()
            );
    }

    public Plugin getBundlePlugin() {
        return plugin(
                groupId("org.apache.felix"),
                artifactId("maven-bundle-plugin"),
                version(MAVEN_BUNDLE_PLUGIN_VERSION));
    }


    public List<Dependency> slf4jDependencies() throws MojoExecutionException {
        return Arrays.asList(
                dependency(
                        "org.slf4j",
                        "slf4j-api",
                        "1.7.30"
                ),
                dependency(
                        "org.slf4j",
                        "slf4j-simple",
                        "1.7.30"
                )

                /*
                dependency(
                        "org.apache.logging.log4j",
                        "log4j-api",
                        "2.7"
                ),
                dependency(
                        "org.apache.logging.log4j",
                        "log4j-core",
                        "2.7"
                ),
                dependency(
                        "org.apache.logging.log4j",
                        "log4j-slf4j-impl",
                        "2.7"
                ) */

                /*
                dependency(
                        "org.slf4j",
                        "slf4j-log4j12",
                        "1.7.30"
                ) */

                /*
                dependency(
                        "org.slf4j",
                        "slf4j-api",
                        "1.7.30"
                ),

                dependency(
                        "org.slf4j",
                        "slf4j-log4j12",
                        "1.7.30"
                ) */

                );

    }


    /*
    @NonNull final String generatorVersion;
    @NonNull final String generatorGroupId;
    @NonNull final String epsilonPluginVersion;
    @NonNull final String previousModelVersion;


    public Plugin getEpsilonMavenPlugin() {
        return plugin(
                groupId("hu.blackbelt.epsilon"),
                artifactId("epsilon-maven-plugin"),
                version((String)project.getProperties().get("epsilon.plugin.version")),
                getPluginDependencies()
        );
    }

    public List<Dependency> getPluginDependencies(){
        List<Dependency> ret = new ArrayList<Dependency>();
        List<Plugin> plugins = project.getBuild().getPlugins();
        for (Plugin plugin : plugins) {
            if (plugin.getArtifactId().equals("judo-maven-plugin")) {
                List<Dependency> dependencies = plugin.getDependencies();
                Exclusion epsilonCoreExclusion = new Exclusion();
                epsilonCoreExclusion.setGroupId("org.eclipse.epsilon");
                epsilonCoreExclusion.setArtifactId("epsilon-core");

                Exclusion epsilonEmfExclusion = new Exclusion();
                epsilonEmfExclusion.setGroupId("org.eclipse.epsilon");
                epsilonEmfExclusion.setArtifactId("epsilon-emf");

                for (Dependency dependency : dependencies) {
                    Dependency dep = dependency.clone();
                    dep.addExclusion(epsilonCoreExclusion);
                    dep.addExclusion(epsilonEmfExclusion);
                    ret.add(dep);
                }
            }
        }
        return ret;
    }

     */

    public MojoExecutor.ExecutionEnvironment getExecutionEnvironment() {
        return executionEnvironment(
                project,
                mavenSession,
                pluginManager
        );
    }

    /*
    public void setGeneratorGroupAndVersion() throws MojoExecutionException {
        log.info("setGeneratorGroupAndPermission");
        project.getProperties().put("generator.version", generatorVersion);
        project.getProperties().put("generator.groupId", generatorGroupId);
        project.getProperties().put("epsilon.plugin.version", epsilonPluginVersion);
        project.getProperties().put("model.previousVersion", previousModelVersion);
    }

     */

    public Semver getDependencyVersionFromTatami(String groupId, String artifactId) throws InvalidPluginDescriptorException, PluginNotFoundException, PluginDescriptorParsingException, MojoExecutionException, PluginResolutionException {
        Plugin plugin = getTatamiWorkflowMavenPlugin();
        MavenProject currentProject = mavenSession.getCurrentProject();
        PluginDescriptor pluginDescriptor = MavenCompatibilityHelper.loadPluginDescriptor(plugin, getExecutionEnvironment(), mavenSession);
        for (ComponentDependency dependency : pluginDescriptor.getDependencies()) {
            if (dependency.getGroupId().equals(groupId) &&
                    dependency.getArtifactId().equals(artifactId)) {
                return new Semver(dependency.getVersion());
            }
        }
        return null;
    }

    public Semver getEsmVersionFromTatami() throws InvalidPluginDescriptorException, PluginResolutionException, PluginDescriptorParsingException, MojoExecutionException, PluginNotFoundException {
        return getDependencyVersionFromTatami(
                "hu.blackbelt.judo.meta",
                "hu.blackbelt.judo.meta.esm.model");
    }

}
