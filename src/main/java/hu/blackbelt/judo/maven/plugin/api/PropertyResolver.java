package hu.blackbelt.judo.maven.plugin.api;

import java.util.Properties;

public class PropertyResolver {

    /**
     * Retrieves a property value, replacing values like ${token} using the Properties to look them up. Shamelessly
     * adapted from:
     * http://maven.apache.org/plugins/maven-war-plugin/xref/org/apache/maven/plugin/war/PropertyUtils.html It will
     * leave unresolved properties alone, trying for System properties, and environment variables and implements
     * reparsing (in the case that the value of a property contains a key), and will not loop endlessly on a pair like
     * test = ${test}
     *
     * @param key property key
     * @param properties project properties
     * @param environment environment variables
     * @return resolved property value
     * @throws IllegalArgumentException when properties are circularly defined
     */
    public String getPropertyValue(String key, Properties properties, Properties environment) {
        String value = properties.getProperty(key);
        return processBuffer(new ExpansionBuffer(value), new CircularDefinitionPreventer().visited(key, value), properties, environment);
    }

    /**
     * Substitute property value, replacing values like ${token} using the Properties to look them up. Shamelessly
     * adapted from:
     * http://maven.apache.org/plugins/maven-war-plugin/xref/org/apache/maven/plugin/war/PropertyUtils.html It will
     * leave unresolved properties alone, trying for System properties, and environment variables and implements
     * reparsing (in the case that the value of a property contains a key), and will not loop endlessly on a pair like
     * test = ${test}
     *
     * @param properties project properties
     * @param environment environment variables
     * @return resolved property value
     * @throws IllegalArgumentException when properties are circularly defined
     */
    public String substitutePropertyValue(String value, Properties properties, Properties environment) {
        return processBuffer(new ExpansionBuffer(value), new CircularDefinitionPreventer(), properties, environment);
    }

    private String processBuffer(ExpansionBuffer buffer, CircularDefinitionPreventer circularDefinitionPreventer, Properties properties, Properties environment) {
        while (buffer.hasMoreLegalPlaceholders()) {
            String newKey = buffer.extractPropertyKey();
            String newValue = fromPropertiesThenSystemThenEnvironment(newKey, properties, environment);

            circularDefinitionPreventer.visited(newKey, newValue);

            buffer.add(newKey, newValue);
        }
        return buffer.toString();
    }

    private String fromPropertiesThenSystemThenEnvironment(String key, Properties properties, Properties environment) {
        String value = properties.getProperty(key);

        // try global environment
        if (value == null) {
            value = System.getProperty( key );
        }

        // try environment variable
        if (value == null && key.startsWith("env.") && environment != null) {
            value = environment.getProperty(key.substring(4));
        }

        return value;
    }
}
