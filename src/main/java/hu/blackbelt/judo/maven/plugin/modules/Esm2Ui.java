package hu.blackbelt.judo.maven.plugin.modules;

import hu.blackbelt.judo.maven.plugin.api.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.MojoExecutionException;

import java.io.File;
import java.util.Arrays;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class  Esm2Ui {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;
    @NonNull final Log log;

    @NonNull final String modelName;
    @NonNull final String esmModel;
    @NonNull final File modelTargetDirectory;

    public Dependency esm2UiDependency() throws MojoExecutionException {
        return dependency(
                "hu.blackbelt.judo.tatami",
                "judo-tatami-esm2ui",
                environment.getTatamitatamiClientVersion().toString()
        );
    }

    public File getUiModelFile() {
        return new File(modelTargetDirectory, modelName + "-ui.model");
    }

    public void execute() throws MojoExecutionException {

        File esmModelFile = artifactHandler.getArtifact(esmModel);

        if (modelTargetDirectory.exists() && modelTargetDirectory.isFile()) {
            throw new MojoExecutionException("Mode target directory exists, but its a file: " + modelTargetDirectory.getAbsolutePath());
        }
        File uiModelFile = getUiModelFile();
        if (uiModelFile.exists()) {
            if (uiModelFile.isDirectory()) {
                throw new MojoExecutionException("UI model file is a directory: " + modelTargetDirectory.getAbsolutePath());
            }
            log.warn("UI model file already exists, overwriting: " + uiModelFile.getAbsolutePath());
            if (uiModelFile.delete()) {
                throw new MojoExecutionException("Could not delete UI model file: " + uiModelFile.getAbsolutePath());
            }
        }

        executeMojo(
                environment.getMavenExecPlugin(Arrays.asList(esm2UiDependency())),
                goal("java"),
                configuration(
                        element("mainClass", "hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork"),
                        element("arguments",
                                element("argument", esmModelFile.getAbsolutePath()),
                                element("argument", modelName),
                                element("argument", uiModelFile.getAbsolutePath())

                        ),
                        element("cleanupDaemonThreads", "false"),
                        element("includePluginDependencies", "true")

                ),
                environment.getExecutionEnvironment()
        );
    }
}
