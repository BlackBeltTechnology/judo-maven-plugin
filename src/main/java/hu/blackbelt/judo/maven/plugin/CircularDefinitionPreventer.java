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
