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

import hu.blackbelt.judo.maven.plugin.api.Utils;

import java.io.File;

public interface FlutterExecutorConfig {
  File getFlutterPath();
  File getInstallDirectory();
  File getWorkingDirectory();
  Platform getPlatform();
}

final class DefaultFlutterExecutorConfig implements FlutterExecutorConfig {

  private static final String FLUTTER_WINDOWS = "\\bin\\flutter.bat";
  private static final String FLUTTER_DEFAULT = "/bin/flutter";

  private final InstallConfig installConfig;

  public DefaultFlutterExecutorConfig(InstallConfig installConfig) {
    this.installConfig = installConfig;
  }

  @Override
  public File getFlutterPath() {
    String flutterExecutable = getPlatform().isWindows() ? FLUTTER_WINDOWS : FLUTTER_DEFAULT;
    return new File(installConfig.getInstallDirectory() + flutterExecutable);
  }

  @Override
  public File getInstallDirectory() {
    return installConfig.getInstallDirectory();
  }
  
  @Override
  public File getWorkingDirectory() {
    return installConfig.getWorkingDirectory();
  }

  @Override
  public Platform getPlatform() {
    return installConfig.getPlatform();
  }
}
