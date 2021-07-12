package hu.blackbelt.judo.maven.plugin.mojos.psm;

import hu.blackbelt.judo.maven.plugin.modules.PsmDefaultWorkflow;
import hu.blackbelt.judo.maven.plugin.mojos.psm.AbstractPsmModelMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

import java.io.File;
import java.util.stream.Collectors;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Mojo(
        name = "transform-psm-model",
        defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
        requiresDependencyResolution = ResolutionScope.COMPILE_PLUS_RUNTIME
)
public class TransformPsmMojo extends AbstractPsmModelMojo {

    @Parameter(name = "modelTargetDirectory", defaultValue = "${project.build.directory}/classes/model", property = "psm-model-directory", required = false)
    File modelTargetDirectory;

    @Parameter(name = "rdbmsDialects", defaultValue = "hsqldb,postgresql,oracle", property = "rdbms-dialects", required = false)
    String rdbmsDialects;

    public void execute() throws MojoExecutionException, MojoFailureException {
        init();
/*
        PsmDefaultWorkflow psmDefaultWorkflow = PsmDefaultWorkflow.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)
                .psmModel(psmModel)
                .build();

        psmDefaultWorkflow.execute();

        String modelNamesHeader = esmModelPipeline.getProcessedModelNames().stream().map(s -> "name=" + s).collect(Collectors.joining(","));

        executeMojo(
                environment.getBundlePlugin(),
                goal("manifest"),
                configuration(
                        element("instructions",
                                element("Include-Resource", "{maven-resources}, target/classes"),
                                element("Judo-Models", modelNamesHeader),
                                element("Judo-Model-Version", esmModelResolverResult.getTargetVersion()),
                                element("Judo-Tatami-Version", environment.getTatamiWorkflowPluginVersion().toString())
                        )
                ),
                environment.getExecutionEnvironment()
        );

        for (String modelName : esmModelPipeline.getProcessedModelNames()) {
            File sdkFile = new File(modelTargetDirectory, modelName +"-asm2sdk.jar");
            File sdkInternalFile = new File(modelTargetDirectory, modelName +"-asm2sdk-internal.jar");
            File uiModelFile = new File(modelTargetDirectory, modelName +"-ui.model");

            if (!sdkFile.exists()) {
                throw new MojoExecutionException("SDK file is not generated: " + sdkFile.getAbsolutePath());
            }
            if (!sdkInternalFile.exists()) {
                throw new MojoExecutionException("SDK file is not generated: " + sdkInternalFile.getAbsolutePath());
            }
            if (!uiModelFile.exists()) {
                throw new MojoExecutionException("UI model is not generated: " + uiModelFile.getAbsolutePath());
            }

            String classifier = "sdk";
            String classifierInternal = "sdk-internal";
            String classifierUi = "ui";

            if (esmModelPipeline.getProcessedModelNames().size() > 1) {
                classifier = "sdk-" + modelName;
                classifierInternal = "sdk-internal-" + modelName;
                classifierUi = "ui-" + modelName;
            }
            artifactHandler.attachArtifact(sdkFile.getAbsolutePath(), "jar", classifier);
            artifactHandler.attachArtifact(sdkInternalFile.getAbsolutePath(), "jar", classifierInternal);
            artifactHandler.attachArtifact(uiModelFile.getAbsolutePath(), "model", classifierUi);
        }

 */
    }
}
