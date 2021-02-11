package hu.blackbelt.judo.maven.plugin.api;

public class FlutterException extends Exception {

  FlutterException(String message) {
    super(message);
  }

  FlutterException(String message, Throwable cause){
    super(message, cause);
  }
}
