package tirc.ma.service.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import tirc.ma.service.model.DateUtil;
import tirc.ma.service.model.License;

public class LicenseEditDialogController {

	@FXML
    private TextField tf_number;
	
	@FXML
    private TextField tf_ID;
	
	@FXML
	private TextField tf_LicenseName;

    @FXML
    private ComboBox<String> cb_swname;

    @FXML
    private ComboBox<String> cb_type;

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
    
    /*
    ObservableList<String> Version_list = FXCollections.observableArrayList(
    		"1.0",
    		"2.0"
    	);
    */
    
    ObservableList<String> Type_list = FXCollections.observableArrayList(
			"MD",
			"RUO"
		);
    
    ObservableList<String> Name_list = FXCollections.observableArrayList(
			"DeXipher"
		);
    
    /**
     * Initializes the controller class. This method is automatically called
     * after the fxml file has been loaded.
     */
    @FXML
    private void initialize() {
    	//cb_version.setItems(Version_list);
    	cb_swname.setItems(Name_list);
    	cb_type.setItems(Type_list);
    	
    	init_cb_ver(cb_ver0, false, false, "1");
    	init_cb_ver(cb_ver1, true, true, "*");
    	init_cb_ver(cb_ver2, true, true, "*");
    	init_cb_ver(cb_ver3, true, true, "*");
    	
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
     * @param Context
     */
    public void setLicense(License Context) {
    	
    	this.license_context = Context;

    	tf_LicenseName.setText(Context.getLicenseName());
    	tf_ID.setText(Context.getID());
    	tf_number.setText(Integer.toString(Context.getNumber()));
        
    	//cb_version.setValue(Context.getSwVersion());
    	cb_swname.setValue(Context.getSWName());
    	cb_type.setValue(Context.getType());
    		
    	String[] verList = Context.getSwVersion().split("\\.");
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
            
            license_context.setLicenseName(tf_LicenseName.getText());
            license_context.setID(tf_ID.getText());
            license_context.setSWName(cb_swname.getValue());
            license_context.setSwVersion(getVersion());
            license_context.setNumber(Integer.parseInt(tf_number.getText()));
            license_context.setType(cb_type.getValue());
            license_context.setDate(DateUtil.getLocalTime());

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
        String errorMessage = "";

        if (tf_LicenseName.getText() == null || tf_LicenseName.getText().length() == 0) {
            errorMessage += "No valid License!\n"; 
        }
        if (tf_ID.getText() == null || tf_ID.getText().length() == 0) {
            errorMessage += "No valid ID!\n"; 
        }
        if (tf_number.getText() == null || tf_number.getText().length() == 0) {
            errorMessage += "No valid Number!\n"; 
        }
/*
        if (postalCodeField.getText() == null || postalCodeField.getText().length() == 0) {
            errorMessage += "No valid postal code!\n"; 
        } else {
            // try to parse the postal code into an int.
            try {
                Integer.parseInt(postalCodeField.getText());
            } catch (NumberFormatException e) {
                errorMessage += "No valid postal code (must be an integer)!\n"; 
            }
        }

        if (cityField.getText() == null || cityField.getText().length() == 0) {
            errorMessage += "No valid city!\n"; 
        }
*/
        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(AlertType.INFORMATION);
        	alert.setTitle("Invalid Fields");
        	alert.setHeaderText(null);
        	alert.setContentText("Please correct invalid fields");

        	alert.showAndWait();
            
            return false;
        }
    }
}
