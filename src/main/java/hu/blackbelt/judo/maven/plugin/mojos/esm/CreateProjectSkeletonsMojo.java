package hu.blackbelt.judo.maven.plugin.mojos.esm;

import hu.blackbelt.judo.maven.plugin.modules.GenerateFlutterFrontendSkeleton;
import hu.blackbelt.judo.maven.plugin.modules.GenerateKarafBackendSkeleton;
import hu.blackbelt.judo.maven.plugin.mojos.esm.AbstractEsmModelMojo;
import hu.blackbelt.judo.maven.plugin.mojos.esm.EsmModelResolver;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.*;

import java.io.File;

@Mojo(
        name = "create-skeletons",
        defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
        requiresDependencyResolution = ResolutionScope.COMPILE_PLUS_RUNTIME
)

public class CreateProjectSkeletonsMojo extends AbstractEsmModelMojo {

    @Parameter(name = "generatedGroupId", defaultValue = "${project.groupId}", property = "generated-group-id", required = false)
    String generatedGroupId;

    @Parameter(name = "generatedVersion", defaultValue = "${project.version}", property = "generated-version", required = false)
    String generatedVersion;


    @Parameter(name = "modelGroupId", defaultValue = "${project.groupId}", property = "model-group-id", required = false)
    String modelGroupId;

    @Parameter(name = "modelVersion", defaultValue = "${project.version}", property = "model-version", required = false)
    String modelVersion;

    @Parameter(name = "modelArtifactId", defaultValue = "${project.artifactId}", property = "model-group-id", required = false)
    String modelArtifactId;

    // Default flutter client
    @Parameter(name = "generateFlutterFrontend", defaultValue = "true", property = "generate-flutter-frontend", required = false)
    Boolean generateFlutterFrontend;

    // SDK based application
    @Parameter(name = "generateKarafBackend", defaultValue = "true", property = "generate-karaf-backend", required = false)
    Boolean generateKarafBackend;

    // The generated root
    @Parameter(name = "generatedRoot", defaultValue = "${project.basedir}", property = "generated-root", required = false)
    File generatedRoot;

    // Default flutter client
    @Parameter(name = "flutterFrontendPostfix", defaultValue = "-frontend", property = "flutter-client-postfix", required = false)
    String flutterFrontendPostfix;

    @Parameter(name = "karafBackendPostfix", defaultValue = "-backend", property = "karaf-backend-postfix", required = false)
    String karafBackendPostfix;

    public void execute() throws MojoExecutionException, MojoFailureException {
        init();
        EsmModelResolver.EsmModelResolverResult esmModelResolverResult = esmModelResolver.resolveEsmModels(esmModelDirectory, esmModel, esmModelNames);

        for (String esmModelName : esmModelResolverResult.getModelNames()) {
            try {
                EsmModelResolver.EsmModelInfo esmModelInfo = EsmModelResolver.getEsmModelInfo(new File(esmModelResolverResult.esmModelDirectory, esmModelName));

                if (generateKarafBackend) {
                    File karafBackendOutput = new File(generatedRoot, esmModelInfo.getModelName() + karafBackendPostfix);
                    if (karafBackendOutput.exists()) {
                        log.error("Could not create: " + karafBackendOutput + " because it's already exists. Please delete it to regenerate");
                    } else {
                        karafBackendOutput.mkdirs();
                        GenerateKarafBackendSkeleton.builder()
                                .artifactHandler(artifactHandler)
                                .environment(environment)
                                .outputDirectory(generatedRoot)

                                .modelName(esmModelName)
                                .modelGroupId(modelGroupId)
                                .modelArtifactId(modelArtifactId)
                                .modelVersion(modelVersion)

                                .artifactId(esmModelInfo.getModelName() + karafBackendPostfix)
                                .groupId(generatedGroupId)
                                .version(generatedVersion)

                                .log(log)
                                .build().execute();
                    }
                }

                if (generateFlutterFrontend) {
                    File flutterFrontendOutput = new File(generatedRoot, esmModelInfo.getModelName() + flutterFrontendPostfix);
                    if (flutterFrontendOutput.exists()) {
                        log.error("Could not create: " + flutterFrontendOutput + " because it's already exists. Please delete it to regenerate");
                    } else {
                        flutterFrontendOutput.mkdirs();
                        GenerateFlutterFrontendSkeleton.builder()
                                .artifactHandler(artifactHandler)
                                .environment(environment)
                                .outputDirectory(generatedRoot)

                                .modelName(esmModelName)
                                .modelGroupId(modelGroupId)
                                .modelArtifactId(modelArtifactId)
                                .modelVersion(modelVersion)

                                .artifactId(esmModelInfo.getModelName() + flutterFrontendPostfix)
                                .groupId(generatedGroupId)
                                .version(generatedVersion)

                                .log(log)
                                .build().execute();
                    }
                }
            } catch (Exception e) {
                throw new MojoFailureException("Could not execute", e);
            }
        }
    }
}
