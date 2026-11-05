/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.exmaralda.webservices;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.jdom.JDOMException;

/**
 *
 * @author bernd
 */
public class G2PLookup {


    /**
     * @param args the command line arguments
     * @throws java.io.IOException
     * @throws org.jdom.JDOMException
     */

    G2PConnector g2pConnector = new G2PConnector();

    // returns [pho-uk, pho-us]
    public String lookupForm(String form, String language) throws IOException, JDOMException {

        File inFile = File.createTempFile("TEMP", ".txt");
        inFile.deleteOnExit();
        Writer out = new BufferedWriter(new OutputStreamWriter(
            new FileOutputStream(inFile), "UTF-8"));
            out.write(form);
        out.close();

        String[][] parameters = {
            {"lng",language},
            {"iform","list"},
            {"oform","tab"},
            {"outsym","x-sampa"},
            {"syl","yes"},
            {"stress","yes"}
        };
        HashMap<String, Object> otherParameters = new HashMap<>();
        for (String[] s : parameters){
            otherParameters.put(s[0], s[1]);
        }        
        String callG2PResult = g2pConnector.callG2P(inFile, otherParameters);
        if (callG2PResult.split(";").length <2){            
            return null;
        }
        String pho = callG2PResult.split(";")[1].replaceAll("\\u000A", "");

        return pho;
    }
    
    public List<String> lookupForms(List<String> forms, String language) throws IOException, JDOMException{
        File inFile = File.createTempFile("TEMP", ".txt");
        inFile.deleteOnExit();
        Writer out = new BufferedWriter(new OutputStreamWriter(
            new FileOutputStream(inFile), "UTF-8"));
            for (String form : forms){
                out.write(form + "\n");
            }
        out.close();

        String[][] parameters = {
            {"lng",language},
            {"iform","list"},
            {"oform","tab"},
            {"outsym","x-sampa"},
            {"syl","yes"},
            {"stress","yes"}
        };
        HashMap<String, Object> otherParameters = new HashMap<>();
        for (String[] s : parameters){
            otherParameters.put(s[0], s[1]);
        }        
        String callG2PResult = g2pConnector.callG2P(inFile, otherParameters);
        
        /* This comes back as 
            eins;? ' aI n s
            zwei;ts v ' aI
            drei;d r ' aI
        */
        
        System.out.println(callG2PResult);

        List<String> resultList = new ArrayList<>();
        
        String[] lines = callG2PResult.split("\\n");
        for (String line : lines){
            String pho = line.split(";")[1];
            resultList.add(pho);
        }
        
        return resultList;
    }
    
}
