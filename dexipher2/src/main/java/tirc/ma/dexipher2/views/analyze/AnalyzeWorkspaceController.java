package tirc.ma.dexipher2.views.analyze;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.wm.WorkspaceController;

public class AnalyzeWorkspaceController extends WorkspaceController {
	private static final Logger logger = LoggerFactory.getLogger(AnalyzeWorkspaceController.class);

	public static String FXML_PATH = "fxml/analyze/AnalyzeWorkspace.fxml";

	@FXML
    private StackPane rootPane;
	
	private AssayAnalyzerController assayController;
	private CalibAnalyzerController calibController;
	
//	private CalibFluorescenceController calibController;
//	private CalibA1HomeController a1CalibController;
	
	private Pane assayPane;
	private Pane calibPane;
	
//	private Pane calibPane;
//	private Pane a1CalibPane;
	
	@FXML
	private void initialize() {
		logger.debug("AnalyzeWorkspaceController initialize");
	}
	
	private void setPaneVisible(Pane targetPane) {
		Pane pane = assayPane;
		if (null!=pane) {
			if (pane==targetPane) pane.setVisible(true);
			else pane.setVisible(false);
		}
		pane = calibPane;
		if (null!=pane) {
			if (pane==targetPane) pane.setVisible(true);
			else pane.setVisible(false);
		}
	}
	
	@Override
	public void onCreated() {
		super.onCreated();
		
		assayController = AssayAnalyzerController.create();
		assayController.setWorkspace(this);
		assayPane = assayController.getRootPane();
		
		calibController = CalibAnalyzerController.create();
		calibPane = calibController.getRootPane();
				
		rootPane.getChildren().add(assayPane);
		rootPane.getChildren().add(calibPane);
				
		setPaneVisible(assayPane);
	}	
	
	@Override
	public void onReceived(Object data) {
		super.onReceived(data);		
		if (data instanceof AnalyzeViewData) {
			AnalyzeViewData analyzeData = (AnalyzeViewData)data;
			switch(analyzeData.getType()) {
			case PREPARE_ASSAY_DATA:
				prepareAssayData(analyzeData);
				break;
			case PREPARE_CALIB:
				prepareCalib();
				break;
			case PREPARE_A1_HOME:
				prepareCalibA1Home();
				break;
			default:
				break;			
			}
		}		
	}
	
	private void prepareCalibA1Home() {		
		setPaneVisible(calibPane);
		calibController.prepareCalibA1();
	}

	private void prepareCalib() {		
		setPaneVisible(calibPane);
		calibController.reset();
	}

	private void prepareAssayData(AnalyzeViewData data) {
		setPaneVisible(assayPane);
		assayController.setupScanData(
				data.getAssay(), 
				data.getPlateSelectedItems(),
				data.isWritable());
		
	}
	
}
