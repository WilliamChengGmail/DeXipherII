package tirc.ma.service.view;

import java.time.LocalDateTime;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tirc.ma.service.model.License;

public class LicenseEditDialogController {

	@FXML
    private TextField creatorTextField;
	
	@FXML
    private TextField companyTextField;
	
    @FXML
    private ComboBox<String> softwareComboBox;

    @FXML
    private ComboBox<String> typeComboBox;
    
    @FXML
    private ComboBox<Integer> numberComboBox;

    @FXML
    private Button btn_ok;

    @FXML
    private Button btn_cancel;
    
    @FXML
    private ComboBox<String> cb_ver0;
    
    @FXML
    private ComboBox<String> cb_ver1;

    @FXML
    private ComboBox<String> cb_ver2;

    @FXML
    private ComboBox<String> cb_ver3;

    private Stage dialogStage;
    private boolean okClicked = false;
    private License license_context;
    
    
    /**
     * Initializes the controller class. This method is automatically called
     * after the fxml file has been loaded.
     */
    @FXML
    private void initialize() {
    	
    	this.btn_ok.setDisable(true);
    	
    	softwareComboBox.setItems(FXCollections.observableArrayList(License.SOFTWARE_NAMES));
    	typeComboBox.setItems(FXCollections.observableArrayList(License.LICENSE_TYPES));
    	
    	init_cb_ver(cb_ver0, false, false, "1");
    	init_cb_ver(cb_ver1, true, true, "*");
    	init_cb_ver(cb_ver2, true, true, "*");
    	init_cb_ver(cb_ver3, true, true, "*");
    	
    	init_numberComboBox();	
    	
    	this.creatorTextField.textProperty().addListener((observable, oldValue, newValue) -> {
    		this.btn_ok.setDisable(!isInputValid()); 
    	});
    	this.companyTextField.textProperty().addListener((observable, oldValue, newValue) -> {
    		this.btn_ok.setDisable(!isInputValid()); 
    	});
    	
    	isInputValid();
    }
    
    private void init_cb_ver(ComboBox<String> cb, boolean bUseWildcard, boolean bFromZero, String defaultValue) {
    	if (bUseWildcard) {
    		cb.getItems().add("*");
    	}
    	
    	for (int i=0; i<100; i++) {
    		if (i==0 && !bFromZero) continue;
    		cb.getItems().add(String.valueOf(i));
    	}
    	
    	cb.setValue(defaultValue);
    	
    	cb.setVisibleRowCount(10);
    	
    }
    
    private void init_numberComboBox() {
    	
    	for (int i=1; i<=100; i++) {
    		numberComboBox.getItems().add(i);
    	}
    	
    	numberComboBox.setValue(1);
    	numberComboBox.setVisibleRowCount(10);
    }
    
    private String getVersion() {
    	
    	String szVer = String.format("%s.%s.%s.%s", 
    			cb_ver0.getValue(),
    			cb_ver1.getValue(), 
    			cb_ver2.getValue(), 
    			cb_ver3.getValue());
    	
    	return szVer;
    }
    
    /**
     * Sets the stage of this dialog.
     * 
     * @param dialogStage
     */
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    /**
     * Returns true if the user clicked OK, false otherwise.
     * 
     * @return
     */
    public boolean isOkClicked() {
        return okClicked;
    }
    
    /**
     * Sets the person to be edited in the dialog.
     * 
     * @param context
     */
    public void setLicense(License context) {
    	
    	this.license_context = context;
    	
    	creatorTextField.setText(context.getCreator());
    	companyTextField.setText(context.getCompany());
    	numberComboBox.setValue(context.getNumber());
    	softwareComboBox.setValue(context.getSwName());
    	typeComboBox.setValue(context.getType());
    		
    	String[] verList = context.getSwVersion().split("\\.");
    	cb_ver0.setValue(verList[0]);
    	cb_ver1.setValue(verList[1]);
    	cb_ver2.setValue(verList[2]);
    	cb_ver3.setValue(verList[3]);

    }
    
    /**
     * Called when the user clicks ok.
     */
    @FXML
    private void handleOk() {
        if (isInputValid()) {

        	license_context.setCreator(creatorTextField.getText());
        	license_context.setCompany(companyTextField.getText());
            license_context.setNumber(numberComboBox.getValue());
        	
            license_context.setSwName(softwareComboBox.getValue());
            license_context.setSwVersion(getVersion());
            license_context.setType(typeComboBox.getValue());
            license_context.setDate(LocalDateTime.now());

            okClicked = true;
            dialogStage.close();
        }
    }

    /**
     * Called when the user clicks cancel.
     */
    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
    
    /**
     * Validates the user input in the text fields.
     * 
     * @return true if the input is valid
     */
    
    private boolean isInputValid() {
        boolean valid = true;
        
        if ( (creatorTextField.getText() == null) 
        		|| (creatorTextField.getText().trim().isEmpty())
        		|| (!creatorTextField.getText().matches("^[^\\\\/:*?\"<>|]{1,32}")) )  {
        	valid = false; 
        	creatorTextField.setStyle("-fx-control-inner-background: lightcoral;");
        } else {
        	creatorTextField.setStyle("");
        }
        if ( (companyTextField.getText() == null) 
        		|| (companyTextField.getText().trim().isEmpty())
        		|| (!companyTextField.getText().matches("^[^\\\\/:*?\"<>|]{1,32}")) ) {
            valid = false; 
            companyTextField.setStyle("-fx-control-inner-background: lightcoral;");
        } else {
        	companyTextField.setStyle("");
        }
                
        return valid;
    }
}
