package hu.blackbelt.judo.maven.plugin.modules;

import hu.blackbelt.judo.maven.plugin.api.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.plugin.MojoExecutionException;

import java.io.File;
import java.util.Collections;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class GenerateFlutterFrontendSkeleton {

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

    @NonNull final File outputDirectory;

    public void execute() throws MojoExecutionException {

        /*
         mvn archetype:generate
            -DarchetypeGroupId=hu.blackbelt.judo
            -DarchetypeArtifactId=judo-frontend-archetype
            -DarchetypeVersion=1.0.0-SNAPSHOT
            -DmodelGroupId=com.example
            -DmodelArtifactId=Judo_Default_Project
            -DmodelVersion=1.0.0-SNAPSHOT
            -DgroupId=com.example.app
            -DartifactId=my-judo-app
            -Dversion=1.0.0-SNAPSHOT
            -DarchetypeCatalog=local -B
         */

        if (!outputDirectory.exists()) {
            throw new MojoExecutionException("Could not find output directory: " + outputDirectory);
        }

        // Set maven properties
        String oldGroupId = (String) environment.mavenSession.getUserProperties().get("groupId");
        String oldArtifactId = (String) environment.mavenSession.getUserProperties().get("artifactId");
        String oldVersion = (String) environment.mavenSession.getUserProperties().get("version");
        String oldModelGroupId = (String) environment.mavenSession.getUserProperties().get("modelGroupId");
        String oldModelArtifactId = (String) environment.mavenSession.getUserProperties().get("modelArtifactId");
        String oldModelVersion = (String) environment.mavenSession.getUserProperties().get("modelVersion");

        environment.mavenSession.getUserProperties().put("groupId", groupId);
        environment.mavenSession.getUserProperties().put("artifactId", artifactId);
        environment.mavenSession.getUserProperties().put("version", version);
        environment.mavenSession.getUserProperties().put("modelGroupId", modelGroupId);
        environment.mavenSession.getUserProperties().put("modelArtifactId", modelArtifactId);
        environment.mavenSession.getUserProperties().put("modelVersion", modelVersion);

        try {
            String archetypeCatalog = "remote";
            String archetypeVersion = environment.getKarafbackendArchetypeVersion().toString();
            if (archetypeVersion.endsWith("-SNAPSHOT")) {
                archetypeCatalog = "local";
            }
            log.info("Archetype catalog used: " + archetypeCatalog);

            executeMojo(
                    environment.getMavenArchetypePlugin(Collections.EMPTY_LIST),
                    goal("generate"),
                    configuration(
                            element("archetypeCatalog", archetypeCatalog),
                            element("archetypeGroupId", "hu.blackbelt.judo"),
                            element("archetypeArtifactId", "judo-flutter-frontend-archetype"),
                            element("archetypeVersion", archetypeVersion),
                            element("interactiveMode", "false"),
                            element("outputDirectory", outputDirectory.getAbsolutePath())
                    ),
                    environment.getExecutionEnvironment()
            );
        } finally {
            if (oldGroupId != null) environment.mavenSession.getUserProperties().put("groupId", oldGroupId); else environment.mavenSession.getUserProperties().remove("groupId");
            if (oldArtifactId != null) environment.mavenSession.getUserProperties().put("artifactId", oldArtifactId); else environment.mavenSession.getUserProperties().remove("artifactId");
            if (oldVersion != null) environment.mavenSession.getUserProperties().put("version", oldVersion); else environment.mavenSession.getUserProperties().remove("version");
            if (oldModelGroupId != null) environment.mavenSession.getUserProperties().put("modelGroupId", oldModelGroupId); else environment.mavenSession.getUserProperties().remove("modelGroupId");
            if (oldModelArtifactId != null) environment.mavenSession.getUserProperties().put("modelArtifactId", oldModelArtifactId); else environment.mavenSession.getUserProperties().remove("modelArtifactId");
            if (oldModelVersion != null) environment.mavenSession.getUserProperties().put("modelVersion", oldModelVersion); else environment.mavenSession.getUserProperties().remove("modelVersion");
        }
    }
}
