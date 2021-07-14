package hu.blackbelt.judo.maven.plugin.api;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

class CircularDefinitionPreventer {
    private static class VisitedProperty {
        private final String key;

        private final String value;

        private VisitedProperty(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private final List<VisitedProperty> entriesVisited = new LinkedList<VisitedProperty>();

    private final Set<String> keysUsed = new HashSet<String>();

    /**
     * @param key The key.
     * @param value The values.
     * @return {@link CircularDefinitionPreventer}
     */
    public CircularDefinitionPreventer visited(String key, String value) {
        entriesVisited.add(new VisitedProperty(key, value));
        if (keysUsed.contains(key)) {
            circularDefinition();
        } else {
            keysUsed.add(key);
        }
        return this;
    }

    private void circularDefinition() {
        StringBuilder buffer = new StringBuilder("Circular property definition: ");
        for (Iterator<?> iterator = entriesVisited.iterator(); iterator.hasNext();) {
            VisitedProperty visited = (VisitedProperty) iterator.next();
            buffer.append(visited.key).append("=").append(visited.value);
            if (iterator.hasNext()) {
                buffer.append(" -> ");
            }
        }
        throw new IllegalArgumentException( buffer.toString() );
    }
}
