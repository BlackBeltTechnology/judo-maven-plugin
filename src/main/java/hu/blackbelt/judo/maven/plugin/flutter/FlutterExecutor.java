package hu.blackbelt.judo.maven.plugin.flutter;

import hu.blackbelt.judo.maven.plugin.api.ProcessExecutionException;
import hu.blackbelt.judo.maven.plugin.api.Utils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class FlutterExecutor {
    private final ProcessExecutor executor;

    public FlutterExecutor(FlutterExecutorConfig config, List<String> arguments, Map<String, String> additionalEnvironment){
        String flutter = config.getFlutterPath().getAbsolutePath();
        //if (config.getPlatform().isWindows()) {
        //    flutter = "cmd.exe /C '" + flutter + "'";
        //}

        List<String> localPaths = new ArrayList<String>();
        localPaths.add(config.getFlutterPath().getParent());
        this.executor = new ProcessExecutor(
            config.getWorkingDirectory(),
            localPaths,
            Utils.prepend(flutter, arguments),
            config.getPlatform(),
            additionalEnvironment);
    }

    public String executeAndGetResult(final Logger logger) throws ProcessExecutionException {
        return executor.executeAndGetResult(logger);
    }

    public int executeAndRedirectOutput(final Logger logger) throws ProcessExecutionException {
        return executor.executeAndRedirectOutput(logger);
    }
}
