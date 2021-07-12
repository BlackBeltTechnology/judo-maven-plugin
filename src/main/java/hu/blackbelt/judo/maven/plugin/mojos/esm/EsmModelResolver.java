package hu.blackbelt.judo.maven.plugin.mojos.esm;

import com.vdurmont.semver4j.Semver;
import hu.blackbelt.judo.maven.plugin.api.ArtifactHandler;
import hu.blackbelt.judo.maven.plugin.modules.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.maven.plugin.MojoExecutionException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@AllArgsConstructor
@Builder
public class EsmModelResolver {

    final ArtifactHandler artifactHandler;
    final Environment environment;

    public EsmModelResolverResult resolveEsmModels(final File esmModelDirectory, final String esmModel, final String esmModelNames) throws MojoExecutionException {


        String[] modelNames = new String[0];

        File effectiveEsmDirectory = esmModelDirectory;
        
        if (esmModel == null || esmModel.trim().equals("")) {
            if (!esmModelDirectory.exists()) {
                throw new MojoExecutionException("Could not find model directory: " + esmModelDirectory);
            }

            if (!esmModelDirectory.isDirectory()) {
                throw new MojoExecutionException("Given esm model directory is not a directory: " + esmModelDirectory);
            }
            if (esmModelNames == null || esmModelNames.trim().equals("")) {
                log.info("esmModelNames is not defined as parameter, search for models in: " + esmModelDirectory.getAbsolutePath());

                // Open ESM model and get model name from it.
                FilenameFilter filter = new FilenameFilter() {
                    @Override
                    public boolean accept(File f, String name) {
                        return name.endsWith(".model");
                    }
                };
                modelNames = esmModelDirectory.list(filter);
                if (modelNames == null || modelNames.length == 0) {
                    throw new MojoExecutionException("Could  not find any model in esmModelDirectory: " + esmModelDirectory);
                }
            } else {
                List<String> names = Stream.of(esmModelNames.split(","))
                        .map(s -> s.trim()).filter(s -> !s.equals(""))
                        .collect(Collectors.toList());
                modelNames = names.toArray(new String[names.size()]);
            }
        } else {
            log.info("Resolving ESM model file: " + esmModel);
            File esmModelFile = artifactHandler.getArtifact(esmModel);
            log.info("Using ESM model file: " + esmModelFile.getAbsolutePath());
            effectiveEsmDirectory = esmModelFile.getParentFile();
            modelNames = new String[] { esmModelFile.getName() };
        }

        String modelVersion = environment.getGitHash();
        if (modelVersion != null) {
            log.info("GIT revision: " + modelVersion);
        } else {
            modelVersion = Long.toString(System.currentTimeMillis());
            log.info("As model version using timestamp: " + modelVersion);
        }

        return EsmModelResolverResult.builder()
                .modelNames(modelNames)
                .targetVersion(modelVersion)
                .esmModelDirectory(effectiveEsmDirectory)
                .build();
    }

    @AllArgsConstructor
    @Setter
    @Getter
    @Builder
    public static class EsmModelResolverResult {
        String[] modelNames;
        File esmModelDirectory;
        String targetVersion;
    }

    public static Document getDocument(File file) throws IOException, SAXException, ParserConfigurationException {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(file);
        doc.getDocumentElement().normalize();
        return doc;
    }

    public static File getEsmModelFile(File esmModelDirectoryFile, String modelName) throws MojoExecutionException {
        log.info("- Processing: " + modelName);

        File modelFile = new File(modelName);
        if (!modelFile.exists()) {
            modelFile = new File(esmModelDirectoryFile, modelName);
        }
        if (!modelFile.exists()) {
            modelFile = new File(esmModelDirectoryFile, modelName + ".model");
        }
        if (!modelFile.exists()) {
            throw new MojoExecutionException("Model file does not exists: " + modelFile.getAbsolutePath());
        }
        if (!modelFile.isFile()) {
            throw new MojoExecutionException("Model file is not a file: " + modelFile.getAbsolutePath());
        }

        return modelFile;
    }

    public static EsmModelInfo getEsmModelInfo(File file) throws IOException, SAXException, ParserConfigurationException {
        Document esmModelDocument = getDocument(file);
        Element root = esmModelDocument.getDocumentElement();
        if (!root.hasAttribute("metaVersion")) {
            throw new ParserConfigurationException("Could not get 'metaVersion' attribute");
        }
        if (!root.hasAttribute("name")) {
            throw new ParserConfigurationException("Could not get 'name' attribute");
        }
        return EsmModelInfo.builder()
                .esmMetaModelVersion(new Semver(root.getAttribute("metaVersion"), Semver.SemverType.LOOSE))
                .modelName(root.getAttribute("name"))
                .build();
    }


    @Getter
    @Builder
    public static class EsmModelInfo {
        String modelName;
        Semver esmMetaModelVersion;
    }
}
