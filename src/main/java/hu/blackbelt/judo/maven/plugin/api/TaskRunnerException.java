package hu.blackbelt.judo.maven.plugin.api;

public class TaskRunnerException extends FlutterException {
    TaskRunnerException(String message) {
        super(message);
    }

    TaskRunnerException(String message, Throwable cause){
        super(message, cause);
    }
}
