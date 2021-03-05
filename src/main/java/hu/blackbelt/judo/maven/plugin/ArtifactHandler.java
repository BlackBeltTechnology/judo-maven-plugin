package hu.blackbelt.judo.maven.plugin;

import com.vdurmont.semver4j.Semver;
import hu.blackbelt.judo.maven.plugin.modules.Environment;
import hu.blackbelt.judo.maven.plugin.modules.EsmModelInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.compressors.CompressorInputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.project.MavenProject;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static hu.blackbelt.judo.maven.plugin.Constants.ARTIFACT;
import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@AllArgsConstructor
@Builder
public class ArtifactHandler {

    final int BUFFER_SIZE = 4096;

    MavenProject project;
    RepositorySystem repositorySystem;
    List<RemoteRepository> repositories;
    RepositorySystemSession repositorySystemSession;

    /*
    @Getter
    String unpackedSourcesDirectory;
    @Getter
    String overridedSourcesDirectory;
    @Getter
    String generatedSourcesDirectory;
    */


    PropertyResolver propertyResolver;
    Environment environment;

    Log log;

    /*
    public MojoExecutor.Element prepareEolSourceDir(String artifact, String directory) throws MojoExecutionException {
        return prepareEolSourceDir(artifact, directory, true);
    }

    public MojoExecutor.Element prepareEolSourceDir(String artifact, String directory, boolean delete) throws MojoExecutionException {
        unpackEpsilonArtifact(artifact, directory, true);
        return element("sourceDirectory", unpackedSourcesDirectory + File.separator + directory);
    }

    public void unpackEpsilonArtifact(String url, String directory, boolean delete) throws MojoExecutionException {
        File artifact = getArtifact(propertyResolver.substitutePropertyValue(url, project.getProperties(), System.getProperties()));

        File targetDir = new File(unpackedSourcesDirectory + File.separator + directory);
        File sourceDir = new File(overridedSourcesDirectory + File.separator + directory);

        Path targetFile = Paths.get(targetDir.getAbsolutePath()).resolve(artifact.getName());

        try {
            copyDirectory(sourceDir.getAbsolutePath(), targetDir.getAbsolutePath(), delete);

            if (artifact.getName().toLowerCase().endsWith("zip") || artifact.getName().toLowerCase().endsWith("jar") ) {
                unzipFile(artifact, targetDir);
            } else if (!Files.exists(targetFile)) {
                Files.copy(Paths.get(artifact.getAbsolutePath()), targetFile);
            }
        } catch (IOException e) {
            throw new MojoExecutionException("Could not unpack artifact", e);
        }
    } */

    /**
     * Get the artifact file from the given url.
     * @param url
     * @return
     * @throws MojoExecutionException
     */
    public File getArtifact(String url) throws MojoExecutionException {
        if (url.startsWith("mvn:")) {
            String mvnUrl = url;
            String subUrl = "";
            if (mvnUrl.contains("!")) {
                subUrl = mvnUrl.substring(mvnUrl.lastIndexOf("!") + 1);
                mvnUrl = mvnUrl.substring(0, mvnUrl.lastIndexOf("!"));
            }
            ArtifactResult resolutionResult = getArtifactResult(mvnUrl);
            // The file should exists, but we never know.
            File file = resolutionResult.getArtifact().getFile();
            if (file == null || !file.exists()) {
                log.warn("Artifact " + url.toString() + " has no attached file. Its content will not be copied in the target model directory.");
            }

            if (subUrl.equals("")) {
                return file;
            } else {
                // Extract file from JAR or ZIP
                File fileFromArchive = null;
                try {
                    fileFromArchive = getFileFromArchive(file, subUrl);
                } catch (IOException e) {
                    throw new MojoExecutionException("Could not decompress: " + fileFromArchive.getAbsolutePath() + " file: " + fileFromArchive);
                }
                if (fileFromArchive == null || !fileFromArchive.exists()) {
                    throw new MojoExecutionException("File " + subUrl + " does not exists in " + file.getAbsolutePath());
                }
                return fileFromArchive;
            }
        } else {
            File file = new File(url);
            if (file == null || !file.exists()) {
                log.warn("File " + url.toString() + " does not exists.");
            }
            return file;
        }
    }

    /**
     * Get the artifact result from the given url.
     * @param url
     * @return
     * @throws MojoExecutionException
     */
    public ArtifactResult getArtifactResult(String url) throws MojoExecutionException {
        Artifact artifact = new DefaultArtifact(url.toString().substring(4));
        ArtifactRequest req = new ArtifactRequest().setRepositories(this.repositories).setArtifact(artifact);
        ArtifactResult resolutionResult;
        try {
            resolutionResult = repositorySystem.resolveArtifact(repositorySystemSession, req);

        } catch (ArtifactResolutionException e) {
            throw new MojoExecutionException("Artifact " + url.toString() + " could not be resolved.", e);
        }
        return resolutionResult;
    }

    /**
     * Unzip a given ZIP file to given directory. If the given Src directory contains the file it is skipped.
     * @param zipFile
     * @param toDirectory
     * @return
     * @throws IOException
     */
    public void unzipFile(File zipFile, File toDirectory) throws IOException, MojoExecutionException {
        log.info("Unzipping: " + zipFile + " to " + toDirectory);

        toDirectory.mkdirs();

        byte[] buffer = new byte[1024];
        ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile));

        ZipEntry zipEntry = zis.getNextEntry();
        while (zipEntry != null){

            if (zipEntry.isDirectory()) {
                new File(toDirectory, zipEntry.getName()).mkdirs();
            } else {
                new File(toDirectory, zipEntry.getName()).getParentFile().mkdirs();

                String fileName = zipEntry.getName();

                File newFile = new File(toDirectory, fileName);

                // Test if file presented that case copy from source directory
                if (!newFile.exists()) {
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                    fos.close();
                }
            }

            zipEntry = zis.getNextEntry();
        }
        zis.closeEntry();
        zis.close();
    }



    public void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
    }

    public void copyDirectory(String source, String target, boolean delete) throws IOException {
        final Path targetPath = Paths.get(target);
        final Path sourcePath = Paths.get(source);
        if (!Files.exists(sourcePath)) {
            return;
        }
        if (delete) {
            deleteDirectory(targetPath);
        }
        Files.createDirectories(targetPath);

        Files.walkFileTree(sourcePath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(final Path dir,
                                                     final BasicFileAttributes attrs) throws IOException {
                Files.createDirectories(targetPath.resolve(sourcePath
                        .relativize(dir)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(final Path file,
                                             final BasicFileAttributes attrs) throws IOException {
                Files.copy(file,
                        targetPath.resolve(sourcePath.relativize(file)));
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public void createAndAttachArticact(String basePath, String classifier, boolean useClassifiererInSourcePath) throws MojoExecutionException {
        try {
            String p = createZipFile(basePath, classifier, useClassifiererInSourcePath);
            attachArtifact(p, "zip", classifier);
        } catch (IOException e) {
            throw new MojoExecutionException("Zip file creation failed", e);
        }
    }

    public String createZipFile(String basePath, String classifier, boolean useClassifier) throws MojoExecutionException, IOException{
        Files.createDirectories(Paths.get(project.getBuild().getOutputDirectory()));

        String path = basePath.replace("/", File.separator); // project.getBasedir().getAbsolutePath() + basePath.replace("/", File.separator);
        String zipFilePath = project.getBuild().getOutputDirectory() + File.separator + classifier + ".zip";

        String sourceDirPath = path;
        if (useClassifier) {
            sourceDirPath += File.separator + classifier;
        }
        pack(sourceDirPath, zipFilePath);
        return zipFilePath;
    }

    public void pack(String sourceDirPath, String zipFilePath) throws IOException {
        log.info("Crating zip from: " + sourceDirPath );
        log.info("Wrintig zip file to:  " + zipFilePath );
        Path zipPath = Paths.get(zipFilePath);
        try {
            Files.createFile(zipPath);
        } catch (FileAlreadyExistsException e) {
            Files.delete(zipPath);
            Files.createFile(zipPath);
        }
        try (ZipOutputStream zs = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            Path pp = Paths.get(sourceDirPath);
            Files.walk(pp)
                    .filter(path -> !Files.isDirectory(path))
                    .forEach(path -> {
                        ZipEntry zipEntry = new ZipEntry(pp.relativize(path).toString());
                        try {
                            zs.putNextEntry(zipEntry);
                            Files.copy(path, zs);
                            zs.closeEntry();
                        } catch (IOException e) {
                            log.error(e);
                        }
                    });
        }
    }


    public void attachArtifact(String file, String type, String classifier) throws MojoExecutionException{
        log.info("attachArtifact [" + file + " :: " + type + " :: " + classifier + "]");
        executeMojo(
                plugin(
                        groupId("org.codehaus.mojo"),
                        artifactId("build-helper-maven-plugin"),
                        version("3.0.0")
                ),
                goal("attach-artifact"),
                configuration(
                        element(
                                name("artifacts"),
                                element(
                                        name(ARTIFACT),
                                        element("file", file),
                                        element("type", type),
                                        element("classifier", classifier)))),
                environment.getExecutionEnvironment()
        );
    }

    public Document getDocument(File file) throws IOException, SAXException, ParserConfigurationException {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(file);
        doc.getDocumentElement().normalize();
        return doc;
    }

    public EsmModelInfo getEsmModelInfo(File file) throws IOException, SAXException, ParserConfigurationException {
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


    /*
    public void createChecksum() throws MojoExecutionException{
        log.info("createChecksum");
        executeMojo(
                plugin(
                        groupId("net.nicoulaj.maven.plugins"),
                        artifactId("checksum-maven-plugin"),
                        version("1.6")
                ),
                goal("artifacts"),
                configuration(
                        element("csvSummary",  "true"),
                        element("csvSummaryFile", "artifacts-checksums.csv"),
                        element("xmlSummary",  "true"),
                        element("xmlSummaryFile", "artifacts-checksums.xml")),
                environment.getExecutionEnvironment()
        );
    } */

    public File getFileFromArchive(File archive, String path) throws IOException {
        CompressorInputStream compressorInputStream = null;
        ArchiveInputStream archiveInputStream = null;
        File outFile = null;
        try {
            if (archive.getName().toLowerCase().endsWith(".tgz") || archive.getName().toLowerCase().endsWith(".tar.gz")) {
                compressorInputStream = new GzipCompressorInputStream(new FileInputStream(archive));
                archiveInputStream = new TarArchiveInputStream(compressorInputStream);
            } else if (archive.getName().toLowerCase().endsWith(".zip") || archive.getName().toLowerCase().endsWith(".jar")) {
                archiveInputStream = new ZipArchiveInputStream(new FileInputStream(archive));
            } else if (archive.getName().toLowerCase().endsWith(".bz2") || archive.getName().toLowerCase().endsWith(".tar.bzip2")) {
                compressorInputStream = new BZip2CompressorInputStream(new FileInputStream(archive));
                archiveInputStream = new TarArchiveInputStream(compressorInputStream);
            }

            if (archiveInputStream == null) {
                throw new IOException("Could not open: " + archive.getAbsolutePath());
            }
            if (archiveInputStream != null) {
                ArchiveEntry entry;
                while ((entry = archiveInputStream.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().equals(path)) {
                        FileNameUtils.getExtension(path);
                        outFile = File.createTempFile("artifacthandler", entry.getName().replaceAll("/","_"));
                        int count;
                        byte data[] = new byte[BUFFER_SIZE];
                        FileOutputStream fos = new FileOutputStream(outFile, false);
                        try (BufferedOutputStream dest = new BufferedOutputStream(fos, BUFFER_SIZE)) {
                            while ((count = archiveInputStream.read(data, 0, BUFFER_SIZE)) != -1) {
                                dest.write(data, 0, count);
                            }
                        }
                        return outFile;
                    }
                }
            }
        } finally {
            if (compressorInputStream != null) {
                try {
                    compressorInputStream.close();
                } catch (Exception e) {
                }
            }

            if (archiveInputStream != null) {
                try {
                    archiveInputStream.close();
                } catch (Exception e) {
                }
            }
        }
        return null;
    }
}
