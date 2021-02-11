package hu.blackbelt.judo.maven.plugin.api;

import java.io.File;

public interface CacheResolver {
  File resolve(CacheDescriptor cacheDescriptor);
}
