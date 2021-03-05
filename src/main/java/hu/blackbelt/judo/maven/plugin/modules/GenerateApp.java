package hu.blackbelt.judo.maven.plugin.modules;

import hu.blackbelt.judo.maven.plugin.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.MojoExecutionException;

import javax.swing.plaf.basic.BasicDesktopIconUI;
import java.io.File;
import java.util.Collections;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class GenerateApp {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;
    @NonNull final Log log;

    @NonNull final String modelName;
    @NonNull final String groupId;
    @NonNull final String version;
    @NonNull final String artifactId;

    @NonNull final String modelGroupId;
    @NonNull final String modelArtifactId;
    @NonNull final String modelVersion;


    public void execute() throws MojoExecutionException {

        // Set maven properties
        environment.mavenSession.getSystemProperties().setProperty("groupId", groupId);
        environment.mavenSession.getSystemProperties().setProperty("artifactId", artifactId);
        environment.mavenSession.getSystemProperties().setProperty("version", version);
        environment.mavenSession.getSystemProperties().setProperty("modelGroupId", modelGroupId);
        environment.mavenSession.getSystemProperties().setProperty("modelArtifactId", modelArtifactId);
        environment.mavenSession.getSystemProperties().setProperty("modelVersion", modelVersion);

        executeMojo(
                environment.getMavenArchetypePlugin(Collections.EMPTY_LIST),
                goal("generate"),
                configuration(
                        element("archetypeGroupId", "hu.blackbelt.judo"),
                        element("archetypeArtifactId", "judo-sdk-archetype"),
                        element("archetypeVersion", environment.getTatamiVersion().toString()),
                        element("interactiveMode", "false")
                ),
                environment.getExecutionEnvironment()
        );
    }
}
