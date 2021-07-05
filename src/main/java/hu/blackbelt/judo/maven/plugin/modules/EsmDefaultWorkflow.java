package hu.blackbelt.judo.maven.plugin.modules;

import com.vdurmont.semver4j.Semver;
import hu.blackbelt.judo.maven.plugin.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Parameter;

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


//    final Semver tatamiVersion;

    @Builder.Default
    private Boolean runInParallel = true;

    @Builder.Default
    private Boolean enableMetrics = true;

    @Builder.Default
    private Boolean ignoreEsm2Psm = false;

    @Builder.Default
    private Boolean ignoreEsm2Ui = false;

    @Builder.Default
    private Boolean ignorePsm2Asm = false;

    @Builder.Default
    private Boolean ignorePsm2Measure = false;

    @Builder.Default
    private Boolean ignoreAsm2Openapi = false;

    @Builder.Default
    private Boolean ignoreAsm2Rdbms = false;

    @Builder.Default
    private Boolean ignoreAsm2Keycloak = false;

    @Builder.Default
    private Boolean ignoreRdbms2Liquibase = false;

    @Builder.Default
    private Boolean ignoreAsm2sdk = false;

    @Builder.Default
    private Boolean ignoreAsm2jaxrsapi = false;

    @Builder.Default
    private Boolean ignoreAsm2Expression = false;

    @Builder.Default
    private Boolean ignoreAsm2Script = false;

    @Builder.Default
    private Boolean ignoreScript2Operation = false;

    @Builder.Default
    private Boolean validateModels = false;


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
                environment.getTatamiWorkflowMavenPlugin(null),
                goal("esm-default-workflow"),
                configuration(
                        element("modelName", modelName),
                        element("destination", modelTargetDirectory),
                        element("esmModelFile", esmModelFile.getAbsolutePath()),
                        element("dialectList", dialectList),
                        element("runInParallel", runInParallel.toString()),
                        element("enableMetrics", enableMetrics.toString()),
                        element("ignoreEsm2Psm", ignoreEsm2Psm.toString()),
                        element("ignoreEsm2Ui", ignoreEsm2Ui.toString()),
                        element("ignorePsm2Asm", ignorePsm2Asm.toString()),
                        element("ignorePsm2Measure", ignorePsm2Measure.toString()),
                        element("ignoreAsm2Openapi", ignoreAsm2Openapi.toString()),
                        element("ignoreAsm2Rdbms", ignoreAsm2Rdbms.toString()),
                        element("ignoreAsm2Openapi", ignoreAsm2Openapi.toString()),
                        element("ignoreAsm2Keycloak", ignoreAsm2Keycloak.toString()),
                        element("ignoreRdbms2Liquibase", ignoreRdbms2Liquibase.toString()),
                        element("ignoreAsm2sdk", ignoreAsm2sdk.toString()),
                        element("ignoreAsm2jaxrsapi", ignoreAsm2jaxrsapi.toString()),
                        element("ignoreAsm2Expression", ignoreAsm2Expression.toString()),
                        element("ignoreAsm2Script", ignoreAsm2Script.toString()),
                        element("ignoreScript2Operation", ignoreScript2Operation.toString()),
                        element("validateModels", validateModels.toString())
                ),
                environment.getExecutionEnvironment()
        );
    }
}
