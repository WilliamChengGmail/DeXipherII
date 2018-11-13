package tirc.ma.service.view;

import java.io.File;
import java.time.LocalDateTime;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.stage.DirectoryChooser;
import tirc.ma.service.LogDB;
import tirc.ma.service.MainApp;
import tirc.ma.service.model.License;

public class MainViewController {

	@FXML
    private TableView<License> licenseTable;
	
    @FXML
    private TableColumn<License, String> creatorColumn;
    
    @FXML
    private TableColumn<License, String> companyColumn;

    @FXML
    private TableColumn<License, String> swNameColumn;

    @FXML
    private TableColumn<License, Number> numberColumn;

    @FXML
    private TableColumn<License, String> versionColumn;
    
    @FXML
    private TableColumn<License, String> typeColumn;

    @FXML
    private TableColumn<License, LocalDateTime> createdTimeColumn;

    @FXML
    private Button btn_Add;

    @FXML
    private Button btn_del;
    
    @FXML
    private Button btn_generate;

    @FXML
    private Tab logTab;
    
    private LogViewController logViewController;
    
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
    	
    	init_logTab();
    	
    	this.btn_del.setDisable(true);
    	this.btn_generate.setDisable(true);
    	
    	creatorColumn.setCellValueFactory(cellData -> cellData.getValue().creatorProperty());
    	companyColumn.setCellValueFactory(cellData -> cellData.getValue().companyProperty());
    	swNameColumn.setCellValueFactory(cellData -> cellData.getValue().swNameProperty());
    	versionColumn.setCellValueFactory(cellData -> cellData.getValue().swVersionProperty());
    	typeColumn.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
    	createdTimeColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
    	numberColumn.setCellValueFactory(cellData -> cellData.getValue().numberProperty());
    	
    	TableUtil.makeHeaderWrappable(companyColumn);
    	TableUtil.makeHeaderWrappable(swNameColumn);    
    	TableUtil.makeHeaderWrappable(typeColumn);   
    	TableUtil.makeHeaderWrappable(createdTimeColumn);
    	
    	
    	licenseTable.setRowFactory(tv -> {
    		TableRow<License> row = new TableRow<>();
    		row.setOnMouseClicked(event -> {
    			if(event.getClickCount()==2 && (!row.isEmpty())) {
    				License rowData = row.getItem();
    				mainApp.showLicenseEditDialog(rowData);
    			}
    			
    		});
    		return row;
    	});
    	
    	licenseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
    	    if (newSelection != null) {
    	    	this.btn_del.setDisable(false);
    	    	this.btn_generate.setDisable(false);
    	    } else {
    	    	this.btn_del.setDisable(true);
    	    	this.btn_generate.setDisable(true);
    	    }
    	});
    }
    

    private void init_logTab() {
    	try {
	        FXMLLoader loader = new FXMLLoader();
	        loader.setLocation(MainApp.class.getResource("view/LogView.fxml"));
	        Pane pane = (Pane) loader.load();
	        logViewController = (LogViewController)loader.getController();	        
	        logTab.setContent(pane);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }

	/**
     * Is called by the main application to give a reference back to itself.
     * 
     * @param mainApp
     */
    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        // Add observable list data to the table
        licenseTable.setItems(mainApp.getLicenseData());
    }
    
    /**
     * Called when the user clicks on the delete button.
     */
    @FXML
    private void handleDeleteLicense() {
        int selectedIndex = licenseTable.getSelectionModel().getSelectedIndex();
        if(selectedIndex >= 0)
        	licenseTable.getItems().remove(selectedIndex);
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
    	
    	License lic = licenseTable.getSelectionModel().getSelectedItem();
    	
    	DirectoryChooser dirChooser = new DirectoryChooser();
    	dirChooser.setTitle("Select a directory to generate pre-license files");
    	dirChooser.setInitialDirectory(mainApp.getRecentOuputFolder());
    	File selectedDirectory = dirChooser.showDialog(mainApp.getPrimaryStage());

    	if(selectedDirectory == null){
    	     //No Directory selected
    	}else{
    	     //System.out.println(selectedDirectory.getAbsolutePath());
    	     mainApp.setRecentOutputFolder(selectedDirectory);  
    	     mainApp.saveLicenseDataToFile(selectedDirectory, lic);
    	}
    	    
    }
    
    @FXML
    private void onLogTabSelectionChanged() {
    	if (logTab.isSelected()) {
	    	LogDB logdb = mainApp.getLogDB();
	    	logViewController.setLogData(logdb.getData());
    	}
    }
}
