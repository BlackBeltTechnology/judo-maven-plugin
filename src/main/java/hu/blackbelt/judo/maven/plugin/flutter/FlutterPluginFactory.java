package hu.blackbelt.judo.maven.plugin.flutter;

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

import hu.blackbelt.judo.maven.plugin.api.*;

import java.io.File;

public final class FlutterPluginFactory {
    
    private static final Platform defaultPlatform = Platform.guess();
    private static final String DEFAULT_CACHE_PATH = "cache";

    private final File workingDirectory;
    private final File installDirectory;
    private final File tempDirectory;

    private final CacheResolver cacheResolver;

    public FlutterPluginFactory(File workingDirectory, File installDirectory, File tempDirectory){
        this(workingDirectory, installDirectory, tempDirectory, getDefaultCacheResolver(installDirectory));
    }

    public FlutterPluginFactory(File workingDirectory, File installDirectory, File tempDirectory, CacheResolver cacheResolver){
        this.workingDirectory = workingDirectory;
        this.installDirectory = installDirectory;
        this.tempDirectory = tempDirectory;
        this.cacheResolver = cacheResolver;
    }

    public FlutterInstaller getFlutterInstaller(ProxyConfig proxy) {
        return new FlutterInstaller(getInstallConfig(), proxy, new DefaultArchiveExtractor(), new DefaultFileDownloader(proxy));
    }

    public FlutterTaskRunner getFlutterExecutor(ProxyConfig proxy) {
        return new DefaultFlutterTaskRunner(getExecutorConfig(), proxy);
    }

    private FlutterExecutorConfig getExecutorConfig() {
        return new DefaultFlutterExecutorConfig(getInstallConfig());
    }

    private InstallConfig getInstallConfig() {
        return new DefaultInstallConfig(installDirectory, tempDirectory, workingDirectory, cacheResolver, defaultPlatform);
    }

    private static final CacheResolver getDefaultCacheResolver(File root) {
        return new DirectoryCacheResolver(new File(root, DEFAULT_CACHE_PATH));
    }
}
