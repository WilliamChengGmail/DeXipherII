package tirc.ma.service.view;

import java.io.File;
import java.time.LocalDateTime;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import tirc.ma.service.MainApp;
import tirc.ma.service.model.License;

public class MainViewController {

	@FXML
    private TableView<License> LicenseTable;

    @FXML
    private TableColumn<License, String> LicenseNameColumn;
    
    @FXML
    private TableColumn<License, String> IDColumn;

    @FXML
    private TableColumn<License, String> SwNameColumn;

    @FXML
    private TableColumn<License, String> VersionColumn;
    
    @FXML
    private TableColumn<License, String> TypeColumn;
    
    @FXML
    private TableColumn<License, Number> NumberColumn;
    
    @FXML
    private TableColumn<License, LocalDateTime> LicenseTime;

    @FXML
    private Button btn_Add;

    @FXML
    private Button btn_del;
    
    @FXML
    private Button btn_generate;

    // Reference to the main application.
    private MainApp mainApp;
    
    /**
     * The constructor.
     * The constructor is called before the initialize() method.
     */
    public MainViewController() {
    	
    }
    
    /**
     * Initializes the controller class. This method is automatically called
     * after the fxml file has been loaded.
     */
    @FXML
    private void initialize() {
    	LicenseNameColumn.setCellValueFactory(cellData -> cellData.getValue().LicenseNameProperty());
    	IDColumn.setCellValueFactory(cellData -> cellData.getValue().IDProperty());
    	SwNameColumn.setCellValueFactory(cellData -> cellData.getValue().SwNameProperty());
    	VersionColumn.setCellValueFactory(cellData -> cellData.getValue().SwVersionProperty());
    	TypeColumn.setCellValueFactory(cellData -> cellData.getValue().TypeProperty());
    	LicenseTime.setCellValueFactory(cellData -> cellData.getValue().DateProperty());
    	NumberColumn.setCellValueFactory(cellData -> cellData.getValue().NumberProperty());
    	
    	LicenseTable.setRowFactory(tv -> {
    		TableRow<License> row = new TableRow<>();
    		row.setOnMouseClicked(event -> {
    			if(event.getClickCount()==2 && (!row.isEmpty())) {
    				License rowData = row.getItem();
    				mainApp.showLicenseEditDialog(rowData);
    			}
    		});
    		return row;
    	});
    }
    
    /**
     * Is called by the main application to give a reference back to itself.
     * 
     * @param mainApp
     */
    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        // Add observable list data to the table
        LicenseTable.setItems(mainApp.getLicenseData());
    }
    
    /**
     * Called when the user clicks on the delete button.
     */
    @FXML
    private void handleDeleteLicense() {
        int selectedIndex = LicenseTable.getSelectionModel().getSelectedIndex();
        if(selectedIndex >= 0)
        	LicenseTable.getItems().remove(selectedIndex);
        else {
        	Alert alert = new Alert(AlertType.INFORMATION);
        	alert.setTitle("Error Notification");
        	alert.setHeaderText(null);
        	alert.setContentText("Not Selected License!!");

        	alert.showAndWait();
        }
    }
    
    /**
     * Called when the user clicks the new button. Opens a dialog to edit
     * details for a new License.
     */
    @FXML
    private void handleNewLicense() {
        License tempLicense = new License("","");
        boolean okClicked = mainApp.showLicenseEditDialog(tempLicense);
        if (okClicked) {
            mainApp.getLicenseData().add(tempLicense);
        }
    }
    
    /**
     * Called when the user clicks the Generate button.
     */
    @FXML
    private void handleGenerate() {
    	
    	FileChooser fileChooser = new FileChooser();

        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("License files (*.lic)", "*.lic");      
        fileChooser.getExtensionFilters().add(extFilter);
        
        // Set initial Directory Path
        File defaultDirectory = new File("c:/");
        fileChooser.setInitialDirectory(defaultDirectory);
        
        // Set Title
        fileChooser.setTitle("Select File Save Path");

        // Show save file dialog
        File file = fileChooser.showSaveDialog(mainApp.getPrimaryStage());

        if (file != null) {
            // Make sure it has the correct extension
            if (!file.getPath().endsWith(".lic")) {
                file = new File(file.getPath() + ".lic");
            }
            mainApp.saveLicenseDataToFile(file);
        }
        
    }
}
