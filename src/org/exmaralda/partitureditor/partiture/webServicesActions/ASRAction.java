/*
 * NewAction.java
 *
 * Created on 16. Juni 2003, 16:23
 */

package org.exmaralda.partitureditor.partiture.webServicesActions;

import java.io.IOException;
import java.util.HashMap;
import org.exmaralda.partitureditor.fsm.FSMException;
import org.exmaralda.partitureditor.jexmaralda.JexmaraldaException;
import org.exmaralda.partitureditor.partiture.PartitureTableEvent;
import org.exmaralda.partitureditor.partiture.PartitureTableWithActions;
import org.exmaralda.webservices.ASRBroker;
import org.exmaralda.webservices.swing.ASRParameterDialog;
import org.jdom.JDOMException;
import org.xml.sax.SAXException;



/**
 * Creates a new transcription
 * Menu: File --> New
 * @author  thomas
 */
public class ASRAction extends org.exmaralda.partitureditor.partiture.AbstractTableAction {
    
    

    /** Creates a new instance of NewAction
     * @param t
     * @param icon */
    public ASRAction(PartitureTableWithActions t, javax.swing.ImageIcon icon) {
        super("Automatic Speech Recognition...", icon, t);
    }
    
    @Override
    public void actionPerformed(java.awt.event.ActionEvent actionEvent) {
        try {
            table.commitEdit(true);
            System.out.println("ASRAction!");
            asr();
            table.transcriptionChanged = false;
            table.clearUndo();
            table.clearSearchResult();
            table.setFrameEndPosition(-2);
            
            PartitureTableEvent event = new PartitureTableEvent(this, PartitureTableEvent.WHISPER_PARAMETERS_CHANGED, null);
            table.fireEvent(event);
            
            
        } catch (JexmaraldaException | IOException | JDOMException | SAXException | FSMException ex) {
            System.out.println(ex.getLocalizedMessage());
            javax.swing.JOptionPane.showMessageDialog(table.getParent(), ex.getLocalizedMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //List<Tier> resultTiers;
    //List<Tier> languageTiers;
    
    
    private void asr() throws JexmaraldaException, IOException, JDOMException, SAXException, FSMException{
        
        
        // let the user define parameters
        ASRParameterDialog whisperParameterDialog = new ASRParameterDialog(table.parent, true);
        java.util.prefs.Preferences settings = java.util.prefs.Preferences.userRoot().node("org.sfb538.exmaralda.PartiturEditor");
        
        // retrieve values from preferences
        String apiKey = settings.get("WHISPER-API-KEY", "");
        String prompt = settings.get("WHISPER-PROMPT", "");
        String language = settings.get("WHISPER-LANGUAGE", "--");

        String whisperCPPExecutable = settings.get("WHISPER-CPP-EXECUTABLE", "");
        String whisperCPPModel = settings.get("WHISPER-CPP-MODEL", "");
        
        String asrMethod = settings.get("ASR-ACTIVATED-SERVICE", "");
        ASRBroker.ASR_METHODS method = ASRBroker.ASR_METHODS.WHISPER_CPP_LOCAL;
        if (asrMethod.length()>0){
            method = ASRBroker.ASR_METHODS.valueOf(asrMethod);
        }
        
        
        whisperParameterDialog.setParameters(apiKey, prompt, language, whisperCPPExecutable, whisperCPPModel, method);
        
        whisperParameterDialog.setLocationRelativeTo(table);
        whisperParameterDialog.setVisible(true);
        if (!whisperParameterDialog.approved) return;
        final HashMap<String, Object> allParameters = whisperParameterDialog.getAllParameters();
        
        // write the parameters to the preferences
        String apiKeyInput = (String) allParameters.get("API-KEY");
        settings.put("WHISPER-API-KEY", apiKeyInput);        
        String promptInput = (String)allParameters.get("PROMPT");
        settings.put("WHISPER-PROMPT", promptInput);        
        String languageInput = (String)allParameters.get("SOURCE-LANGUAGE");
        settings.put("WHISPER-LANGUAGE", languageInput);        
        
        String whisperCPPExecutableInput = (String) allParameters.get("WHISPER-CPP-EXECUTABLE");
        settings.put("WHISPER-CPP-EXECUTABLE", whisperCPPExecutableInput);        
        String whisperCPPModelInput = (String) allParameters.get("WHISPER-CPP-MODEL");
        settings.put("WHISPER-CPP-MODEL", whisperCPPModelInput);        
        
        ASRBroker.ASR_METHODS methodInput = (ASRBroker.ASR_METHODS) allParameters.get("ASR-ACTIVATED-SERVICE");
        settings.put("ASR-ACTIVATED-SERVICE", methodInput.toString());
        
    }
    
}



