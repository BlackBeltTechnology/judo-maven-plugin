package hu.blackbelt.judo.maven.plugin.mojos.esm;

import hu.blackbelt.judo.maven.plugin.*;
import hu.blackbelt.judo.maven.plugin.api.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.api.PropertyResolver;
import hu.blackbelt.judo.maven.plugin.modules.Environment;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.*;
import org.apache.maven.project.MavenProject;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;

import java.io.File;
import java.util.List;

public abstract class AbstractEsmModelMojo extends AbstractMojo {

    @Parameter(name = "esmModelDirectory", defaultValue = "${project.basedir}/model", property = "esm-model-directory", required = false)
    protected File esmModelDirectory;

    @Parameter(name = "esmModel", defaultValue = "", property = "esm-model", required = false)
    protected String esmModel;

    @Parameter(name = "esmModelNames", property = "esm-model-names", required = false)
    protected String esmModelNames;

    @Parameter(defaultValue = "${project}", readonly = true)
    public MavenProject project;

    @Component
    public RepositorySystem repoSystem;

    @Parameter(defaultValue = "${repositorySystemSession}", readonly = true, required = true)
    public RepositorySystemSession repoSession;

    @Parameter(defaultValue = "${project.remoteProjectRepositories}", readonly = true, required = true)
    public List<RemoteRepository> repositories;

    @Parameter(defaultValue = "${session}", readonly = true)
    protected MavenSession mavenSession;

    @Component
    protected BuildPluginManager pluginManager;

    protected final PropertyResolver propertyResolver = new PropertyResolver();

    protected Log log;


    protected ArtifactHandler artifactHandler;
    protected Environment environment;
    protected EsmModelResolver esmModelResolver;


    public void init() throws MojoExecutionException {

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

        esmModelResolver = EsmModelResolver.builder()
                .artifactHandler(artifactHandler)
                .environment(environment)
                .build();
    };

}
