package hu.blackbelt.judo.maven.plugin.modules;

import hu.blackbelt.judo.maven.plugin.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.plugin.MojoExecutionException;

import java.io.File;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Builder
public class EsmDefaultWorkflow {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;
    @NonNull final Log log;

    @NonNull final String modelName;
    @NonNull final String esmModel;
    @NonNull final String modelTargetDirectory;
    @NonNull final String dialectList;

    public void execute() throws MojoExecutionException {

        File esmModelFile = artifactHandler.getArtifact(esmModel);

        File modelTargetDirectoryFile = new File(modelTargetDirectory);
        if (modelTargetDirectoryFile.exists() && modelTargetDirectoryFile.isFile()) {
            throw new MojoExecutionException("Mode target directory exists, but its a file: " + modelTargetDirectoryFile.getAbsolutePath());
        }
        if (!esmModelFile.exists()) {
            throw new MojoExecutionException("PSM model file does not exists: " + esmModelFile.getAbsolutePath());
        }
        if (esmModelFile.isDirectory()) {
            throw new MojoExecutionException("PSM model file is a directory: " + modelTargetDirectoryFile.getAbsolutePath());
        }

        executeMojo(
                environment.getTatamiWorkflowMavenPlugin(),
                goal("esm-default-workflow"),
                configuration(
                        element("modelName", modelName),
                        element("destination", modelTargetDirectory),
                        element("esmModelFile", esmModelFile.getAbsolutePath()),
                        element("dialectList", dialectList)
                ),
                environment.getExecutionEnvironment()
        );
    }
}
