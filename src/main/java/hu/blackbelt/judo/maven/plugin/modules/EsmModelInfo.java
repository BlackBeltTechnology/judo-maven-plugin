package hu.blackbelt.judo.maven.plugin.modules;

import com.vdurmont.semver4j.Semver;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EsmModelInfo {
    String modelName;
    Semver esmMetaModelVersion;
}
