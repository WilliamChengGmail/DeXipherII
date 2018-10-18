package tirc.ma.dexipher_crypto;

import java.io.File;
import java.util.prefs.Preferences;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MainLayoutController {
	
	private static String RECENT_FOLDER = "RECENT_FOLDER";
	
    @FXML
    private TextField tf_src;

    @FXML
    private Button btn_select;

    @FXML
    private Button btn_enc;

    @FXML
    private Button btn_dec;
    
    @FXML
    private Label lb_status;
    
	private Preferences prefs;

	private Stage stage;
	
	public void setStage(Stage stage) {
		this.stage = stage;
	}
    @FXML
    public void initialize() {
    	btn_enc.setDisable(true);
    	btn_dec.setDisable(true);
		prefs = Preferences.userNodeForPackage(CryptoApp.class);
		registerAction();
    }
    
	private void registerAction() {
		JavaFxObservable.actionEventsOf(btn_select)
		.subscribe(ae->{
			File file = showFileChooser("Select File", true);
	        if (file != null) {	
	        	tf_src.setText(file.getCanonicalPath());
	        }
	        else {
	        	tf_src.setText("");
	        }			
		});
		
		JavaFxObservable.valuesOf(tf_src.textProperty())
		.subscribe(v->{
			btn_enc.setDisable(v.isEmpty());
			btn_dec.setDisable(v.isEmpty());
		});
		
		JavaFxObservable.actionEventsOf(btn_enc)
		.subscribe(ae->{
        	lb_status.setText("");			
			File dest_file = showFileChooser("Encrypt Data", false);
			File src_file = new File(tf_src.getText());
	        if (dest_file != null && src_file.exists()) {
	        	try {
	        		CryptoUtil.encryptFile(src_file.getCanonicalPath(), dest_file.getCanonicalPath());
	        		Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        		alert.setTitle("Information");
	        		alert.setHeaderText(null);
	        		alert.setContentText("encrypt done");
	        		alert.showAndWait();
	        	} catch (Exception ex) {
	        		lb_status.setText("error: "+ex.getMessage());
	        	}
	        }
		});
		
		JavaFxObservable.actionEventsOf(btn_dec)
		.subscribe(ae->{
        	lb_status.setText("");			
			File dest_file = showFileChooser("Decrypt Data", false);
			File src_file = new File(tf_src.getText());
	        if (dest_file != null && src_file.exists()) {
	        	try {
		        	CryptoUtil.decryptFile(src_file.getCanonicalPath(), dest_file.getCanonicalPath());
	        		Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        		alert.setTitle("Information");
	        		alert.setHeaderText(null);
	        		alert.setContentText("decrypt done");
	        		alert.showAndWait();	        		
	        	} catch (Exception ex) {
	        		lb_status.setText("error: "+ex.getMessage());
	        	}
	        }
		});
	}
	
	private File showFileChooser(String title, boolean bOpenDialog) {
		FileChooser fileChooser = new FileChooser();

		String sz_dir = prefs.get(RECENT_FOLDER, "c:\\");
		
        File defaultDirectory = new File(sz_dir); 
        if (!defaultDirectory.exists()) defaultDirectory = new File("c:\\");
		
		fileChooser.setInitialDirectory(defaultDirectory);
		
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("All files (*.*)", "*.*");
		fileChooser.getExtensionFilters().add(extFilter);

		/*
		extFilter = new FileChooser.ExtensionFilter("d2x files (*.d2x)", "*.d2x");
		fileChooser.getExtensionFilters().add(extFilter);
		*/
		
        // Set Title
        fileChooser.setTitle(title);
        
        // Show save file dialog
        File file;
        if (bOpenDialog)   file = fileChooser.showOpenDialog(stage);
        else file = fileChooser.showSaveDialog(stage);
        
        if (null!=file) {
        	prefs.put(RECENT_FOLDER, file.getParent());
        }
        
        return file;
	}
}
