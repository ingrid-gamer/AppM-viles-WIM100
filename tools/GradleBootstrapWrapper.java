package org.gradle.wrapper;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Small, auditable bootstrap launcher used only because the supplied archives omitted
 * Gradle's official wrapper JAR. It downloads the exact distribution pinned in
 * gradle-wrapper.properties, verifies its SHA-256, then delegates to Gradle.
 */
public final class GradleWrapperMain {
    private GradleWrapperMain() {}

    public static void main(String[] args) {
        try {
            Path projectDir = Paths.get(System.getProperty("wim.wrapper.projectDir",
                    System.getProperty("user.dir"))).toAbsolutePath().normalize();
            Path propertiesFile = projectDir.resolve("gradle/wrapper/gradle-wrapper.properties");
            if (!Files.isRegularFile(propertiesFile)) {
                throw new IllegalStateException("No se encontró " + propertiesFile);
            }
            Properties properties = new Properties();
            try (InputStream in = Files.newInputStream(propertiesFile)) { properties.load(in); }

            String distributionUrl = required(properties, "distributionUrl");
            String fileName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
            String distributionName = fileName.endsWith(".zip") ? fileName.substring(0, fileName.length() - 4) : fileName;
            String checksum = properties.getProperty("distributionSha256Sum", "").trim().toLowerCase(Locale.ROOT);

            String gradleUserHomeValue = System.getenv("GRADLE_USER_HOME");
            Path gradleUserHome = gradleUserHomeValue == null || gradleUserHomeValue.isBlank()
                    ? Paths.get(System.getProperty("user.home"), ".gradle")
                    : Paths.get(gradleUserHomeValue);
            Path cache = gradleUserHome.resolve("wrapper/dists").resolve(distributionName).resolve("wim100-bootstrap");
            Path gradleHome = cache.resolve(distributionName);
            Path executable = gradleHome.resolve("bin").resolve(isWindows() ? "gradle.bat" : "gradle");

            if (!Files.isRegularFile(executable)) {
                Files.createDirectories(cache);
                Path archive = cache.resolve(fileName);
                if (!Files.isRegularFile(archive) || (!checksum.isEmpty() && !checksum.equals(sha256(archive)))) {
                    Files.deleteIfExists(archive);
                    Path partial = cache.resolve(fileName + ".part");
                    Files.deleteIfExists(partial);
                    download(distributionUrl, partial);
                    if (!checksum.isEmpty() && !checksum.equals(sha256(partial))) {
                        Files.deleteIfExists(partial);
                        throw new SecurityException("El SHA-256 de Gradle no coincide con el checksum oficial configurado.");
                    }
                    Files.move(partial, archive, StandardCopyOption.REPLACE_EXISTING);
                }
                unzip(archive, cache);
                if (!Files.isRegularFile(executable)) {
                    throw new IOException("No se encontró el ejecutable de Gradle después de extraer " + archive);
                }
            }

            List<String> command = new ArrayList<>();
            if (isWindows()) {
                StringBuilder line = new StringBuilder(quoteCmd(executable.toString()));
                for (String arg : args) line.append(' ').append(quoteCmd(arg));
                command.add("cmd.exe"); command.add("/d"); command.add("/c"); command.add(line.toString());
            } else {
                command.add(executable.toString());
                command.addAll(Arrays.asList(args));
            }
            ProcessBuilder builder = new ProcessBuilder(command).directory(projectDir.toFile()).inheritIO();
            builder.environment().putIfAbsent("GRADLE_USER_HOME", gradleUserHome.toString());
            int exitCode = builder.start().waitFor();
            System.exit(exitCode);
        } catch (Exception e) {
            System.err.println("No se pudo iniciar Gradle: " + e.getMessage());
            System.err.println("Comprueba la conexión a Internet, Java 17 o superior y vuelve a sincronizar el proyecto.");
            System.exit(1);
        }
    }

    private static String required(Properties p, String name) {
        String value = p.getProperty(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Falta la propiedad " + name);
        return value.trim();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static String quoteCmd(String value) {
        return "\"" + value.replace("\"", "\\\"") + "\"";
    }

    private static void download(String address, Path destination) throws IOException {
        URL url = new URL(address);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(120000);
        connection.setRequestProperty("User-Agent", "WIM100-Gradle-Bootstrap/1.0");
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) throw new IOException("Descarga de Gradle respondió HTTP " + status);
        try (InputStream in = new BufferedInputStream(connection.getInputStream());
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(destination))) {
            byte[] buffer = new byte[64 * 1024];
            int n;
            while ((n = in.read(buffer)) >= 0) out.write(buffer, 0, n);
        } finally { connection.disconnect(); }
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[64 * 1024]; int n;
            while ((n = in.read(buffer)) >= 0) digest.update(buffer, 0, n);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        return hex.toString();
    }

    private static void unzip(Path archive, Path target) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(Files.newInputStream(archive)))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                Path out = target.resolve(entry.getName()).normalize();
                if (!out.startsWith(target.normalize())) throw new IOException("Entrada ZIP fuera de destino: " + entry.getName());
                if (entry.isDirectory()) Files.createDirectories(out);
                else {
                    Files.createDirectories(out.getParent());
                    Files.copy(zip, out, StandardCopyOption.REPLACE_EXISTING);
                }
                zip.closeEntry();
            }
        }
    }
}
