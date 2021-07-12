package hu.blackbelt.judo.maven.plugin.modules;

import com.vdurmont.semver4j.Semver;
import hu.blackbelt.judo.maven.plugin.api.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.mojos.esm.EsmModelResolver;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import org.apache.maven.plugin.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Builder
public class EsmModelPipeline {

    @NonNull final Environment environment;
    @NonNull final ArtifactHandler artifactHandler;

    @NonNull final Log log;

    @NonNull final String[] esmModelNames;
    @NonNull final File esmModelDirectory;
    @NonNull final File modelTargetDirectory;
    @NonNull final String rdbmsDialects;

    @Getter
    private List<String> processedModelNames;

    public void executeAll() throws MojoExecutionException {

        File esmModelDirectoryFile = esmModelDirectory; //new File(esmModelDirectory);
        if (!esmModelDirectoryFile.exists()) {
            throw new MojoExecutionException("Could not find model directory: " + esmModelDirectory);
        }

        if (!esmModelDirectoryFile.isDirectory()) {
            throw new MojoExecutionException("Given esm model directory is not a directory: " + esmModelDirectory);
        }

        // Copy models to target
        for (String modelName : esmModelNames) {
            executeModelFull(esmModelDirectoryFile, modelName);
        }

    }

    public EsmModelResolver.EsmModelInfo prepareEsmModel(File modelFile) throws MojoExecutionException {
        EsmModelResolver.EsmModelInfo esmModelInfo;
        try {
            esmModelInfo = EsmModelResolver.getEsmModelInfo(modelFile);
        } catch (IOException | SAXException | ParserConfigurationException e) {
            throw new MojoExecutionException("Could not parse ESM model: " + modelFile.getAbsolutePath());
        }

        File esmModelTargetFile =  new File(modelTargetDirectory, esmModelInfo.getModelName() + "-esm.model");

        if (!esmModelTargetFile.getParentFile().exists()) {
            log.info("Target directory does not exists, creating: " + esmModelTargetFile.getParentFile().getAbsolutePath());
            esmModelTargetFile.getParentFile().mkdirs();
        }

        try {
            log.info("Copy ESM model " + modelFile.toPath() + " to " + esmModelTargetFile.toPath());
            Files.copy(modelFile.toPath(), esmModelTargetFile.toPath());
        } catch (IOException e) {
            throw new MojoExecutionException("Could not copy ESM model: " + modelFile.getAbsolutePath() + " to " + esmModelTargetFile.getAbsolutePath());
        }
        return esmModelInfo;
    }

    public Semver getTatamiEsmVersion(EsmModelResolver.EsmModelInfo esmModelInfo) throws MojoExecutionException {
        Semver tatamiEsmVersion = null;
        try {
            tatamiEsmVersion = environment.getEsmVersionFromTatami();
        } catch (InvalidPluginDescriptorException | PluginResolutionException | PluginDescriptorParsingException | PluginNotFoundException | MojoExecutionException e) {
            throw new MojoExecutionException("Could not determinate ESM version from tatami");
        }

        if (tatamiEsmVersion == null) {
            throw new MojoExecutionException("Could not determinate ESM model version");
        }

        if (tatamiEsmVersion.isLowerThan(esmModelInfo.getEsmMetaModelVersion())) {
            log.warn("Tatami ESM meta version (" +
                    tatamiEsmVersion.toString() + ") is older than the model's meta version (" +
                    esmModelInfo.getEsmMetaModelVersion().toString()+ ")");
        }
        if (tatamiEsmVersion.isGreaterThan(esmModelInfo.getEsmMetaModelVersion())) {
            log.warn("Tatami ESM meta version (" +
                    tatamiEsmVersion.toString() + ") is newer than the model's meta version (" +
                    esmModelInfo.getEsmMetaModelVersion().toString()+ ")");
        }
        return tatamiEsmVersion;
    }

    public void executeModelFull(File esmModelDirectoryFile, String modelName) throws MojoExecutionException {

        File esmModelFile = EsmModelResolver.getEsmModelFile(esmModelDirectoryFile, modelName);
        EsmModelResolver.EsmModelInfo esmModelInfo = prepareEsmModel(esmModelFile);
        Semver esmVersion = getTatamiEsmVersion(esmModelInfo);

        EsmDefaultWorkflow.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)
                .esmModel(esmModelFile.getAbsolutePath())
                .modelName(esmModelInfo.getModelName())
                .modelTargetDirectory(modelTargetDirectory)
                .dialectList(rdbmsDialects)
                .build()
                .execute();

        Esm2Ui esm2Ui = Esm2Ui.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)
                .esmModel(esmModelFile.getAbsolutePath())
                .modelName(esmModelInfo.getModelName())
                .modelTargetDirectory(modelTargetDirectory)
                .build();

        esm2Ui.execute();


        if (processedModelNames == null) {
            processedModelNames = new ArrayList<>();
        }
        processedModelNames.add(esmModelInfo.getModelName());
    }


    public void executeModelBackend(File esmModelDirectoryFile, String modelName) throws MojoExecutionException {

        File esnModelFile = EsmModelResolver.getEsmModelFile(esmModelDirectoryFile, modelName);
        EsmModelResolver.EsmModelInfo esmModelInfo = prepareEsmModel(esnModelFile);
        Semver esmVersion = getTatamiEsmVersion(esmModelInfo);

        EsmDefaultWorkflow.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)
                .esmModel(esnModelFile.getAbsolutePath())
                .modelName(esmModelInfo.getModelName())
                .modelTargetDirectory(modelTargetDirectory)
                .dialectList(rdbmsDialects)
                .build()
                .execute();

        Esm2Ui esm2Ui = Esm2Ui.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)
                .esmModel(esnModelFile.getAbsolutePath())
                .modelName(esmModelInfo.getModelName())
                .modelTargetDirectory(modelTargetDirectory)
                .build();

        esm2Ui.execute();


        if (processedModelNames == null) {
            processedModelNames = new ArrayList<>();
        }
        processedModelNames.add(esmModelInfo.getModelName());
    }

}
