package hu.blackbelt.judo.maven.plugin.flutter;

import hu.blackbelt.judo.maven.plugin.api.TaskRunnerException;

import java.util.Map;

public interface FlutterTaskRunner {
    void execute(String args, Map<String,String> environment) throws TaskRunnerException;
}
