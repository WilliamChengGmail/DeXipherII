package tirc.ma.dexipher2.views.analyze;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.UICoordinator;

public class CalibAnalyzerController{
	private static final Logger logger = LoggerFactory.getLogger(CalibAnalyzerController.class);

	@FXML
    private StackPane rootPane;
	
    @FXML
    private TabPane tabPane;

    @FXML
    private Tab tabCalibFluor;

    @FXML
    private Tab tabCalibA1;
    
    private CalibFluorescenceController calibFluorController;
    private CalibA1HomeController calibA1Controller;
	
	@FXML
	private void initialize() {
		logger.debug("CalibAnalyzerController initialize");	
		
		calibFluorController = CalibFluorescenceController.create();
		calibA1Controller = CalibA1HomeController.create();
		
		calibFluorController.setCalibA1HomeController(calibA1Controller);
		
		tabCalibFluor.setContent(calibFluorController.getRootPane());
		tabCalibA1.setContent(calibA1Controller.getRootPane());
		
	}
	
	public void reset() {
		calibFluorController.setupCalibData();
		calibA1Controller.clearResult();
		tabPane.getSelectionModel().select(tabCalibFluor);
	}
	
	public void prepareCalibA1() {
		//calibA1Controller.calibrateA1Home().subscribe();
		calibA1Controller.clearResult();
		tabPane.getSelectionModel().select(tabCalibA1);
	}
	
	public Pane getRootPane() {
		return rootPane;
	}
		
	public static CalibAnalyzerController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/CalibAnalyzer.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		CalibAnalyzerController controller = loader.<CalibAnalyzerController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	
}
