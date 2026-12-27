/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package org.exmaralda.webservices;

import java.io.File;
import java.io.IOException;

/**
 *
 * @author bernd
 */
public class TestLocalWhisperCPPConnector {

    
    static File EXECUTABLE = new File("C:\\whispercpp\\whisper-cli.exe");
    static File MODEL = new File("C:\\whispercpp\\ggml-base.bin");
    static File AUDIO = new File("C:\\exmaralda-demo-corpus\\src\\main\\java\\data\\corpora\\EXMARaLDA-DemoKorpus\\AnneWill\\AnneWill.wav");
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {
        LocalWhisperCPPConnector connector = new LocalWhisperCPPConnector(EXECUTABLE, MODEL, AUDIO, "DE");
        connector.setInterval(33.16, 41.08);
        String json = connector.recognize();
        System.out.println(json);
    }
    
}
