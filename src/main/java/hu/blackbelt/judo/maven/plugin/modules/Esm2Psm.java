package hu.blackbelt.judo.maven.plugin.modules;

import hu.blackbelt.judo.maven.plugin.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.MojoExecutionException;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class Esm2Psm {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;
    @NonNull final Log log;

    @NonNull final String modelName;
    @NonNull final String esmModel;
    @NonNull final String modelTargetDirectory;

    public Dependency esm2PsmDependency() throws MojoExecutionException {
        return dependency(
                "hu.blackbelt.judo.tatami",
                "judo-tatami-esm2psm",
                environment.getTatamiVersion().toString()
        );
    }

    public File getPsmModelFile() {
        return new File(modelTargetDirectory, modelName + "-psm.model");
    }

    public void execute() throws MojoExecutionException {

        File esmModelFile = artifactHandler.getArtifact(esmModel);

        File modelTargetDirectoryFile = new File(modelTargetDirectory);
        if (modelTargetDirectoryFile.exists() && modelTargetDirectoryFile.isFile()) {
            throw new MojoExecutionException("Mode target directory exists, but its a file: " + modelTargetDirectoryFile.getAbsolutePath());
        }
        File psmModelFile = getPsmModelFile();
        if (psmModelFile.exists()) {
            if (psmModelFile.isDirectory()) {
                throw new MojoExecutionException("PSM model file is a directory: " + modelTargetDirectoryFile.getAbsolutePath());
            }
            log.warn("PSM model file already exists, overwriting: " + psmModelFile.getAbsolutePath());
            if (psmModelFile.delete()) {
                throw new MojoExecutionException("Could not delete PSM model file: " + psmModelFile.getAbsolutePath());
            }
        }

        executeMojo(
                environment.getMavenExecPlugin(Arrays.asList(esm2PsmDependency())),
                goal("java"),
                configuration(
                        element("mainClass", "hu.blackbelt.judo.tatami.esm2psm.Esm2PsmWork"),
                        element("arguments",
                                element("argument", esmModelFile.getAbsolutePath()),
                                element("argument", modelName),
                                element("argument", psmModelFile.getAbsolutePath())

                        ),
                        element("cleanupDaemonThreads", "false"),
                        element("includePluginDependencies", "true")

                ),
                environment.getExecutionEnvironment()
        );
    }
}
