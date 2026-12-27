package org.exmaralda.webservices;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author bernd
 */
public class LocalWhisperCPPConnector {

    File whisperCPPExecutable;
    File modelFile;
    File audioFile;
    String language;
    String prompt = null;
    
    double startTime = -1.0;
    double endTime = -1.0;


    public LocalWhisperCPPConnector(File whisperCPPExecutable,
            File modelFile, File audioFile, String language) {

        this.whisperCPPExecutable = whisperCPPExecutable;
        this.modelFile = modelFile;
        this.audioFile = audioFile;
        this.language = language;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public void setInterval(double startTime, double endTime) {
        if (startTime < 0 || endTime <= startTime) {
            throw new IllegalArgumentException("Invalid interval");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }    
    
    public String recognize() throws IOException {

        File outputPath = File.createTempFile("WhisperCPP_", ".tmp");
        File jsonFile = new File(outputPath.getAbsolutePath() + ".json");

        List<String> command = new ArrayList<>(Arrays.asList(
                whisperCPPExecutable.getAbsolutePath(),
                "-m", modelFile.getAbsolutePath(),
                "-f", audioFile.getAbsolutePath(),
                "-l", language,
                "-ojf",
                "-of", outputPath.getAbsolutePath()
        ));

        if (prompt != null && !prompt.isBlank()) {
            command.add("--prompt");
            command.add(prompt);
        }
        
        if (startTime >= 0 && endTime > startTime) {
            command.add("-ot");
            command.add(Long.toString(Math.round(startTime * 1000)));

            command.add("-d");
            command.add(Long.toString(
                    Math.round((endTime - startTime) * 1000)));
        }        

        ProcessBuilder pb = new ProcessBuilder(command);

        pb.directory(whisperCPPExecutable.getAbsoluteFile().getParentFile());
        pb.redirectErrorStream(true);
        pb.inheritIO();

        Process process = null;

        try {
            process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new IOException("WhisperCPP exited with code " + exitCode);
            }

            if (!jsonFile.isFile()) {
                throw new IOException("WhisperCPP did not produce a JSON file.");
            }

            return Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8);

        } catch (InterruptedException ex) {
            if (process != null) {
                process.destroyForcibly();
            }
            Thread.currentThread().interrupt();
            throw new IOException("WhisperCPP was interrupted.", ex);

        } finally {
            Files.deleteIfExists(jsonFile.toPath());
            Files.deleteIfExists(outputPath.toPath());
        }
    }
}