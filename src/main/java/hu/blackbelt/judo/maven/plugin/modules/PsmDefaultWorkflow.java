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
public class PsmDefaultWorkflow {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;
    @NonNull final Log log;

    @NonNull final String modelName;
    @NonNull final String psmModel;
    @NonNull final String modelTargetDirectory;
    @NonNull final String dialectList;

    public void execute() throws MojoExecutionException {

        File psmModelFile = artifactHandler.getArtifact(psmModel);

        File modelTargetDirectoryFile = new File(modelTargetDirectory);
        if (modelTargetDirectoryFile.exists() && modelTargetDirectoryFile.isFile()) {
            throw new MojoExecutionException("Mode target directory exists, but its a file: " + modelTargetDirectoryFile.getAbsolutePath());
        }
        if (!psmModelFile.exists()) {
            throw new MojoExecutionException("PSM model file does not exists: " + psmModelFile.getAbsolutePath());
        }
        if (psmModelFile.isDirectory()) {
            throw new MojoExecutionException("PSM model file is a directory: " + modelTargetDirectoryFile.getAbsolutePath());
        }

        executeMojo(
                environment.getTatamiMavenPlugin(),
                goal("psm-default-workflow"),
                configuration(
                        element("modelName", modelName),
                        element("destination", modelTargetDirectory),
                        element("psmModelFile", psmModelFile.getAbsolutePath()),
                        element("dialectList", dialectList)
                ),
                environment.getExecutionEnvironment()
        );
    }
}
