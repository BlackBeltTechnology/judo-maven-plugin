package hu.blackbelt.judo.maven.plugin;

import hu.blackbelt.judo.maven.plugin.modules.Environment;
import hu.blackbelt.judo.maven.plugin.modules.EsmModelPipeline;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;

import java.io.File;
import java.io.FilenameFilter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;
import static org.twdata.maven.mojoexecutor.MojoExecutor.element;

@Mojo(
        name = "transform-esm",
        defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
        requiresDependencyResolution = ResolutionScope.COMPILE_PLUS_RUNTIME
)
public class TransformEsmMojo extends AbstractMojo {

    /*
    static {
        SysOutOverSLF4J.sendSystemOutAndErrToSLF4J();
    } */

    @Parameter(name = "esmModelDirectory", defaultValue = "${project.basedir}/model", property = "esm-model-directory", required = false)
    String esmModelDirectory;

    @Parameter(name = "esmModel", defaultValue = "", property = "esm-model", required = false)
    String esmModel;

    @Parameter(name = "esmModelNames", property = "esm-model-names", required = false)
    String esmModelNames;

    @Parameter(name = "modelTargetDirectory", defaultValue = "${project.build.directory}/classes/model", property = "esm-model-directory", required = false)
    String modelTargetDirectory;

    @Parameter(name = "rdbmsDialects", defaultValue = "hsqldb,postgresql,oracle", property = "rdbms-dialects", required = false)
    String rdbmsDialects;


    // Default flutter client
    @Parameter(name = "generateFlutterClient", defaultValue = "true", property = "generate-flutter-client", required = false)
    Boolean generateFlutterClient;

    @Parameter(name = "flutterClientDirectory", defaultValue = "${project.build.directory}/classes/flutter-client", property = "flutter-client-directory", required = false)
    String flutterClientDirectory;

    // SDK based application
    @Parameter(name = "generateApp", defaultValue = "true", property = "generate-app", required = false)
    Boolean generateApp;

    @Parameter(name = "applicationDirectory", defaultValue = "${project.build.directory}/classes/app", property = "app-directory", required = false)
    String applicationDirectory;

    @Parameter(name = "log4jConfig", defaultValue = "${project.basedir}/log4j.properties", property = "log4j-config", required = false)
    String log4jConfig;


    @Parameter(defaultValue = "${project}", readonly = true)
    public MavenProject project;

    @Component
    public RepositorySystem repoSystem;

    @Parameter(defaultValue = "${repositorySystemSession}", readonly = true, required = true)
    public RepositorySystemSession repoSession;

    @Parameter(defaultValue = "${project.remoteProjectRepositories}", readonly = true, required = true)
    public List<RemoteRepository> repositories;

    @Parameter(defaultValue = "${session}", readonly = true)
    private MavenSession mavenSession;

    @Component
    private BuildPluginManager pluginManager;

    private final PropertyResolver propertyResolver = new PropertyResolver();

    private Log log;


    private ArtifactHandler artifactHandler;
    private Environment environment;


    public void init() throws MojoExecutionException {
        //System.setProperty("log4j.configuration", log4jConfig);
//        PropertyConfigurator

                //.configure(thi.class.getClassLoader().getResource("basic/log4j.properties"));

        log = new MavenLog(getLog());

        environment = Environment.builder()
                .project(project)
                .mavenSession(mavenSession)
                .pluginManager(pluginManager)
                .log(log)
                .build();


        artifactHandler = ArtifactHandler.builder()
                .project(project)
                .repositories(repositories)
                .repositorySystem(repoSystem)
                .repositorySystemSession(repoSession)
                .environment(environment)
                .propertyResolver(propertyResolver)
                .log(log)
                .build();
    };

    public void execute() throws MojoExecutionException, MojoFailureException {
        init();

        File esmModelDirectoryFile = new File(esmModelDirectory);
        String[] modelNames;

        if (esmModel == null || esmModel.trim().equals("")) {
            if (!esmModelDirectoryFile.exists()) {
                throw new MojoExecutionException("Could not find model directory: " + esmModelDirectory);
            }

            if (!esmModelDirectoryFile.isDirectory()) {
                throw new MojoExecutionException("Given esm model directory is not a directory: " + esmModelDirectory);
            }
            if (esmModelNames == null || esmModelNames.trim().equals("")) {
                log.info("esmModelNames is not defined as parameter, search for models in: " + esmModelDirectoryFile.getAbsolutePath());

                // Open ESM model and get model name from it.
                FilenameFilter filter = new FilenameFilter() {
                    @Override
                    public boolean accept(File f, String name) {
                        return name.endsWith(".model");
                    }
                };
                modelNames = new File(esmModelDirectory).list(filter);
                if (modelNames == null || modelNames.length == 0) {
                    throw new MojoExecutionException("Could  not find any model in esmModelDirectory: " + esmModelDirectory);
                }
            } else {
                List<String> names = Stream.of(esmModelNames.split(","))
                        .map(s -> s.trim()).filter(s -> !s.equals(""))
                        .collect(Collectors.toList());
                modelNames = names.toArray(new String[names.size()]);
            }
        } else {
            log.info("Resolving ESM model file: " + esmModel);
            File esmModelFile = artifactHandler.getArtifact(esmModel);
            log.info("Using ESM model file: " + esmModelFile.getAbsolutePath());
            esmModelDirectory = esmModelFile.getParent();
            modelNames = new String[] { esmModelFile.getName() };
        }

        String modelVersion = environment.getGitHash();
        if (modelVersion != null) {
            log.info("GIT revision: " + modelVersion);
        } else {
            modelVersion = Long.toString(System.currentTimeMillis());
            log.info("As model version using timestamp: " + modelVersion);
        }

        EsmModelPipeline esmModelPipeline = EsmModelPipeline.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .log(log)

                .esmModelDirectory(esmModelDirectory)
                .modelTargetDirectory(modelTargetDirectory)
                .esmModelNames(modelNames)
                .rdbmsDialects(rdbmsDialects)
                .build();


        esmModelPipeline.executeAll();

        String modelNamesHeader = esmModelPipeline.getProcessedModelNames().stream().map(s -> "name=" + s).collect(Collectors.joining(","));

        executeMojo(
                environment.getBundlePlugin(),
                goal("manifest"),
                configuration(
                        element("instructions",
                                element("Include-Resource", "{maven-resources}, target/classes"),
                                element("Judo-Models", modelNamesHeader),
                                element("Judo-Model-Version", modelVersion),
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
    }
}
