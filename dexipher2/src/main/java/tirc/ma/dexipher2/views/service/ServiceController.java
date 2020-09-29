package tirc.ma.dexipher2.views.service;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.reader.ReaderManager.EnableState;

public class ServiceController extends WorkspaceController {

	public static String FXML_PATH = "fxml/service/Service.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(ServiceController.class);
	
    @FXML
    private TabPane rootPane;
	
    private ServiceBasicController basicController;
    private ServiceWellCenterController wellCenterController;
    private FluorCheckController fluorCheckController;
    
    @FXML
	private void initialize() {
    	logger.debug("ServiceController initialize");    	
    	
    	rootPane.getStyleClass().add("custom-tab-pane");
    	
    	init_basicTab();
    	
    }
    
    //edit by felix sun
    protected void finalize() {
    	
    	
    }
    
	private void init_basicTab() {
		// =================================
		// Basic Tab
		// =================================
		basicController = ServiceBasicController.create();
		Pane pane = basicController.getRootPane();

		Tab tab = new Tab();
		tab.setText("Basic");
		tab.setContent(pane);
		rootPane.getTabs().add(tab);
		tab.getStyleClass().add("custom-tab-pane");
		basicController.setWorkspaceController(this);
		
		// =================================
		// Calib Tab
		// =================================
		wellCenterController = ServiceWellCenterController.create();
		pane = wellCenterController.getRootPane();
		
		tab = new Tab();
		tab.setText("Calib");
		tab.setContent(pane);
		rootPane.getTabs().add(tab);
		tab.getStyleClass().add("custom-tab-pane");
		
		// =================================
		// Fluorescence Tab
		// =================================
		fluorCheckController = UICoordinator.createFXController(FluorCheckController.FXML_PATH);
		pane = fluorCheckController.getRootPane();
		
		tab = new Tab();
		tab.setText("Fluorescence");
		tab.setContent(pane);
		rootPane.getTabs().add(tab);
		tab.getStyleClass().add("custom-tab-pane");
		
	}

	@Override
	public void onCreated() {
		super.onCreated();
		logger.info("SERVICE_MODE ENTER");
	}

	@Override
	public void onClosed() {
		super.onClosed();
		basicController.dispose();
		logger.info("SERVICE_MODE EXIT");
	}
	
	
}
