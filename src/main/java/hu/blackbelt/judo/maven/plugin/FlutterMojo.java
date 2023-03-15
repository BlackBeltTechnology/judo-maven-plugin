package hu.blackbelt.judo.maven.plugin;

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

import hu.blackbelt.judo.maven.plugin.api.InstallationException;
import hu.blackbelt.judo.maven.plugin.api.ProxyConfig;
import hu.blackbelt.judo.maven.plugin.api.TaskRunnerException;
import hu.blackbelt.judo.maven.plugin.flutter.FlutterPluginFactory;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.settings.Server;
import org.apache.maven.settings.crypto.SettingsDecrypter;
import org.sonatype.plexus.build.incremental.BuildContext;

import java.io.File;
import java.util.Collections;

@Mojo(name="flutter", defaultPhase = LifecyclePhase.GENERATE_RESOURCES, threadSafe = true)
public final class FlutterMojo extends AbstractFlutterMojo {

    /**
     * flutter arguments. Default is "pub get".
     */
    @Parameter(defaultValue = "pub get", property = "flutter.arguments", required = false)
    private String arguments;


    @Parameter(property = "flutter.flutterInheritsProxyConfigFromMaven", required = false, defaultValue = "true")
    private boolean flutterInheritsProxyConfigFromMaven;

    /**
     * Server Id for download username and password
     */
    @Parameter(property = "serverId", defaultValue = "")
    private String serverId;

    @Parameter(property = "session", defaultValue = "${session}", readonly = true)
    private MavenSession session;

    @Component
    private BuildContext buildContext;

    /**
     * Skips execution of this mojo.
     */
    @Parameter(property = "flutter-skip", defaultValue = "${flutter-skip}")
    private boolean skip;

    @Component(role = SettingsDecrypter.class)
    private SettingsDecrypter decrypter;

    @Override
    protected boolean skipExecution() {
        return this.skip;
    }

    private ProxyConfig getProxyConfig() {
        if (flutterInheritsProxyConfigFromMaven) {
            return MojoUtils.getProxyConfig(session, decrypter);
        } else {
            getLog().info("flutter not inheriting proxy config from Maven");
            return new ProxyConfig(Collections.<ProxyConfig.Proxy>emptyList());
        }
    }
    @Override
    public void execute(FlutterPluginFactory factory) throws TaskRunnerException {
        File pubspec = new File(workingDirectory, "pubspec.yaml");
        if (buildContext == null || buildContext.hasDelta(pubspec) || !buildContext.isIncremental()) {
            ProxyConfig proxyConfig = getProxyConfig();
            factory.getFlutterExecutor(proxyConfig).execute(arguments, environmentVariables);
        } else {
            getLog().info("Skipping flutter pub get as pubspec.yaml unchanged");
        }
    }
}
