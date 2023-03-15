package hu.blackbelt.judo.maven.plugin.modules;

/*-
 * #%L
 * judo-maven-plugin
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 * 
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 * 
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.maven.plugin.Log;
import lombok.Builder;
import lombok.NonNull;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Exclusion;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.project.MavenProject;
import org.twdata.maven.mojoexecutor.MojoExecutor;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

import static org.twdata.maven.mojoexecutor.MojoExecutor.artifactId;
import static org.twdata.maven.mojoexecutor.MojoExecutor.executionEnvironment;
import static org.twdata.maven.mojoexecutor.MojoExecutor.groupId;
import static org.twdata.maven.mojoexecutor.MojoExecutor.plugin;
import static org.twdata.maven.mojoexecutor.MojoExecutor.version;

@Builder
public class Environment {

    MavenProject project;
    MavenSession mavenSession;
    BuildPluginManager pluginManager;
    Log log;
    @NonNull final String generatorVersion;
    @NonNull final String generatorGroupId;
    @NonNull final String epsilonPluginVersion;
    @NonNull final String previousModelVersion;


    public Plugin getEpsilonMavenPlugin() {
        return plugin(
                groupId("hu.blackbelt.epsilon"),
                artifactId("epsilon-maven-plugin"),
                version((String)project.getProperties().get("epsilon.plugin.version")),
                getPluginDependecies()
        );
    }

    /*
    public List<Dependency> getPluginDependecies(){
        List<Dependency> ret = new ArrayList<Dependency>();
        List<Plugin> plugins = project.getBuild().getPlugins();
        for (Plugin plugin : plugins) {
            if (plugin.getArtifactId().equals("generator-runner-maven-plugin")) {
                List<Dependency> dependencies = plugin.getDependencies();
                for (Dependency dependency : dependencies) {
                    ret.add(dependency);
                }
            }
        }
        return ret;
    }
    */

    public List<Dependency> getPluginDependecies(){
        List<Dependency> ret = new ArrayList<Dependency>();
        List<Plugin> plugins = project.getBuild().getPlugins();
        for (Plugin plugin : plugins) {
            if (plugin.getArtifactId().equals("generator-runner-maven-plugin")) {
                List<Dependency> dependencies = plugin.getDependencies();
                Exclusion epsilonCoreExclusion = new Exclusion();
                epsilonCoreExclusion.setGroupId("org.eclipse.epsilon");
                epsilonCoreExclusion.setArtifactId("epsilon-core");

                Exclusion epsilonEmfExclusion = new Exclusion();
                epsilonEmfExclusion.setGroupId("org.eclipse.epsilon");
                epsilonEmfExclusion.setArtifactId("epsilon-emf");

                for (Dependency dependency : dependencies) {
                    Dependency dep = dependency.clone();
                    dep.addExclusion(epsilonCoreExclusion);
                    dep.addExclusion(epsilonEmfExclusion);
                    ret.add(dep);
                }
            }
        }
        return ret;
    }

    public MojoExecutor.ExecutionEnvironment getExecutionEnvironment() {
        return executionEnvironment(
                project,
                mavenSession,
                pluginManager
        );
    }

    public void setGeneratorGroupAndVersion() throws MojoExecutionException {
        log.info("setGeneratorGroupAndPermission");
        project.getProperties().put("generator.version", generatorVersion);
        project.getProperties().put("generator.groupId", generatorGroupId);
        project.getProperties().put("epsilon.plugin.version", epsilonPluginVersion);
        project.getProperties().put("model.previousVersion", previousModelVersion);
    }

}
