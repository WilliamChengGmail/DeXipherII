package tirc.ma.service;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.util.prefs.Preferences;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import tirc.ma.dexipher_crypto.CryptoUtil;
import tirc.ma.service.VersionInfo.Item;
import tirc.ma.service.model.License;
import tirc.ma.service.model.LicenseListWrapper;
import tirc.ma.service.view.LicenseEditDialogController;
import tirc.ma.service.view.MainViewController;

public class MainApp extends Application {

    private Stage primaryStage;
    private AnchorPane rootLayout;
    
    // the data as an observable list of License
    private ObservableList<License> LicenseDate = FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
    	String ver = VersionInfo.getInstance().getItem(Item.VERSION);
    	
    	this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Pre-License Generator v"+ver);
        
        initRootLayout();
    }
    
    /**
     * Constructor
     */
    public MainApp() {
    	
    }

    /**
     * Initializes the root layout.
     */
    public void initRootLayout() {
        try {
        	// Load root layout from fxml file.
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/MainView.fxml"));
            rootLayout = (AnchorPane)loader.load();

            // Show the scene containing the root layout.
            Scene scene = new Scene(rootLayout);
            primaryStage.setScene(scene);
            
            // Give the controller access to the main app
            MainViewController controller = loader.getController();
            controller.setMainApp(this);
            
            primaryStage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Opens a dialog to edit details for the specified License. If the user
     * clicks OK, the changes are saved into the provided person object and true
     * is returned.
     * 
     * @param License_Context the License object to be edited
     * @return true if the user clicked OK, false otherwise.
     */
    public boolean showLicenseEditDialog(License License_Context) {
        try {
            // Load the fxml file and create a new stage for the popup dialog.
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/LicenseEditDialog.fxml"));
            AnchorPane page = (AnchorPane) loader.load();

            // Create the dialog Stage.
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit License");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            // Set the person into the controller.
            LicenseEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setLicense(License_Context);

            // Show the dialog and wait until the user closes it
            dialogStage.showAndWait();

            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Saves the current Licenses data to the specified file.
     * 
     * @param file
     */
    public void saveLicenseDataToFile(File file) {
        try {
            JAXBContext context = JAXBContext.newInstance(LicenseListWrapper.class);
            Marshaller m = context.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

            // Wrapping our person data.
            LicenseListWrapper wrapper = new LicenseListWrapper();
            wrapper.setLicenses(LicenseDate);

            // Marshalling and saving XML to the file.
            //m.marshal(wrapper, file);
            
            StringWriter out = new StringWriter();
            m.marshal(wrapper, out);
            String outputText = out.toString();
            
            //writeLicenseFile(file,OutputText);
            CryptoUtil.encrypt(outputText, file.getCanonicalPath());
            
            // Save the file path to the registry.
            //setLicenseFilePath(file);
            
        	DialogUtil.showGenericDialog(AlertType.INFORMATION, "Information", null, "save completed");
            
        } catch (Exception ex) { // catches ANY exception
           	String errmsg = String.format("failed to save the license file(%s)", file.getPath());
        	DialogUtil.showErrorDialog("Error", null, errmsg, ex);
        }
    }

    /**
     * Sets the file path of the currently loaded file. The path is persisted in
     * the OS specific registry.
     * 
     * @param file the file or null to remove the path
     */
    public void setLicenseFilePath(File file) {
        Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
        if (file != null) {
            prefs.put("filePath", file.getPath());
        } else {
            prefs.remove("filePath");
        }
    }
    
    
    /**
     * Returns the data as an observable list of License. 
     * @return
     */
    public ObservableList<License> getLicenseData() {
        return LicenseDate;
    }

    /**
     * Returns the main stage.
     * @return
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}