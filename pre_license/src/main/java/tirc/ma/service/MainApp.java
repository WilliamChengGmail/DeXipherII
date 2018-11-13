package tirc.ma.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.prefs.Preferences;

import com.google.gson.Gson;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import tirc.ma.dexipher_crypto.CryptoUtil;
import tirc.ma.service.VersionInfo.Item;
import tirc.ma.service.model.License;
import tirc.ma.service.model.PreLicense;
import tirc.ma.service.view.LicenseEditDialogController;
import tirc.ma.service.view.MainViewController;

public class MainApp extends Application {

	private static Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
	private static String PREF_KEY_RECENT_FOLDER = "RECENT_FOLDER";
	
    private Stage primaryStage;
    private AnchorPane rootLayout;
    
    // the data as an observable list of License
    private ObservableList<License> LicenseDate = FXCollections.observableArrayList();
    private LogDB logDB = new LogDB();
    
    @Override
    public void start(Stage primaryStage) {
    	String ver = VersionInfo.getInstance().getItem(Item.VERSION);
    	
    	this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Pre-License Generator v"+ver);
        
        initRootLayout();
        
        try {
			logDB.load();
		} catch (IOException e) {
			e.printStackTrace();
		}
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
            Pane page = (Pane) loader.load();

            // Create the dialog Stage.
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit License");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            dialogStage.setResizable(false);
            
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
    public void saveLicenseDataToFile(File dir, License lic) {
    	GeneratePreLicTask task = new GeneratePreLicTask(dir, lic, logDB);
        Alert alert = DialogUtil.createProgressAlert(task);
        executeTask(task);
        alert.show();   	
    }
    
    // executes task on a separate, daemon thread
    private void executeTask(Task<?> task) {
        Thread t = new Thread(task, "gen-thread");
        t.setDaemon(true);
        t.start();
    }

    public File getRecentOuputFolder() {
    	String path = prefs.get(PREF_KEY_RECENT_FOLDER, "c:\\");
		File file = new File(path);
		if (!file.exists() || !file.isDirectory()) {
			file = new File("C:\\");
		}
		return file;
    }
    
    public void setRecentOutputFolder(File file) {
        if (file != null) {
            prefs.put(PREF_KEY_RECENT_FOLDER, file.getPath());
        } else {
            prefs.remove(PREF_KEY_RECENT_FOLDER);
        }
    }
    
    public LogDB getLogDB() {
    	return this.logDB;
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
    
    private static class GeneratePreLicTask extends Task<Void> {

        private final File dir;
        private final License lic;
        private final LogDB logdb;
        
        private GeneratePreLicTask(File dir, License lic, LogDB logdb) {
        	this.dir = dir;
        	this.lic = lic;
        	this.logdb = logdb;
            updateTitle("Generate Pre-Licenses");
        }
        @Override
        protected Void call() throws Exception {
            updateMessage("Generating pre-licenses: ");
            
            saveLicenseDataToFile();
            
            updateMessage("Completed to generate pre-license files.");
            
            return null;
        }
        @Override
        protected void running() {}
        @Override
        protected void succeeded() {}
        @Override
        protected void failed() { 
        	updateMessage("Failed to generate pre-license files.("+getException().getMessage()+")");
        }
        
        private PreLicense createPreLicense(License lic, int index) {
        	PreLicense preLic = new PreLicense();
        	preLic.setCreator(lic.getCreator());
        	preLic.setCompany(lic.getCompany());
        	preLic.setSwName(lic.getSwName());
        	preLic.setIndex(index);
        	preLic.setNumber(lic.getNumber());
        	preLic.setUuid(UUID.randomUUID().toString());
        	preLic.setSwVersion(lic.getSwVersion());
        	preLic.setType(lic.getType());
        	preLic.setDate(LocalDateTime.now());
        	return preLic;
        }
        
		private void saveLicenseDataToFile() throws IOException {
			int number = lic.getNumber();
			updateProgress(0, number);
			for (int index = 1; index <= number; index++) {
				String fileName = String.format("%s_%s_%s_%d_%d.plic", 
						lic.getCompany(), 
						lic.getSwName(), 
						lic.getType(),
						index, number);
				//System.out.println("==>" + fileName);
				
				updateMessage("Generating pre-licenses: "+fileName);
				
				PreLicense preLic = createPreLicense(lic, index);
				Gson gson = new Gson();
				String szJson = gson.toJson(preLic);
				//System.out.println(szJson);

				File file = new File(dir, fileName);

				CryptoUtil.encrypt(szJson, file.getCanonicalPath());

				logdb.update(preLic);

				updateProgress(index, number);
			}

		}
        
    }
}