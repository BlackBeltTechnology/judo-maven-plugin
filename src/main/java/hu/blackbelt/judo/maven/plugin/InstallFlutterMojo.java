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
import hu.blackbelt.judo.maven.plugin.flutter.FlutterPluginFactory;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.settings.crypto.SettingsDecrypter;
import org.apache.maven.settings.Server;

@Mojo(name="install-flutter", defaultPhase = LifecyclePhase.GENERATE_RESOURCES, threadSafe = true)
public final class InstallFlutterMojo extends AbstractFlutterMojo {

    /**
     * Where to download Flutter binary from. Defaults to https://storage.googleapis.com/flutter_infra/releases/
     */
    @Parameter(property = "flutter-download-root", required = false, defaultValue = "https://storage.googleapis.com/flutter_infra/releases/")
    private String flutterDownloadRoot;

    /**
     * Where to download Flutter git from. Defaults to https://github.com/flutter/flutter.git
     */
    @Parameter(property = "flutter-git-url", required = false, defaultValue = "https://github.com/flutter/flutter.git")
    private String flutterGitUrl;

    /**
     * The version of Flutter to install.
     */
    @Parameter(property="flutter-version", required = false)
    private String flutterVersion;

    /**
     * The channel of Flutter to install.
     */
    @Parameter(property="flutter-channel", defaultValue = "stable", required = false)
    private String flutterChannel;

    /**
     * Server Id for download username and password
     */
    @Parameter(property = "serverId", defaultValue = "")
    private String serverId;

    @Parameter(property = "session", defaultValue = "${session}", readonly = true)
    private MavenSession session;

    /**
     * Skips execution of this mojo.
     */
    @Parameter(property = "flutter-install-skip", defaultValue = "${flutter-install-skip}")
    private boolean skip;

    @Component(role = SettingsDecrypter.class)
    private SettingsDecrypter decrypter;

    @Override
    protected boolean skipExecution() {
        return this.skip;
    }

    @Override
    public void execute(FlutterPluginFactory factory) throws InstallationException {
        ProxyConfig proxyConfig = MojoUtils.getProxyConfig(session, decrypter);
        String flutterDownloadRoot = getFlutterDownloadRoot();
        String flutterGitUrl = getFlutterGitUrl();
        Server server = MojoUtils.decryptServer(serverId, session, decrypter);
        if (null != server) {
            factory.getFlutterInstaller(proxyConfig)
                .setFlutterVersion(flutterVersion)
                .setFlutterChannel(flutterChannel)
                .setFlutterDownloadRoot(flutterDownloadRoot)
                .setFlutterGitUrl(flutterGitUrl)
                .setUserName(server.getUsername())
                .setPassword(server.getPassword())
                .install();
        } else {
            factory.getFlutterInstaller(proxyConfig)
                .setFlutterVersion(flutterVersion)
                .setFlutterChannel(flutterChannel)
                .setFlutterDownloadRoot(flutterDownloadRoot)
                .setFlutterGitUrl(flutterGitUrl)
                .install();
        }
    }

    private String getFlutterDownloadRoot() {
        return flutterDownloadRoot;
    }

    private String getFlutterGitUrl() {
        return flutterGitUrl;
    }

}
