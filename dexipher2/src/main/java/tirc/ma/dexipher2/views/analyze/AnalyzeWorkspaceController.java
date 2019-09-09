package tirc.ma.dexipher2.views.analyze;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;

public class AnalyzeWorkspaceController extends WorkspaceController {
	private static final Logger logger = LoggerFactory.getLogger(AnalyzeWorkspaceController.class);

	public static String FXML_PATH = "fxml/analyze/AnalyzeWorkspace.fxml";

	@FXML
    private StackPane rootPane;
	
	private AssayAnalyzerController assayController;
	private CalibProcessController calibController;
	
	private Pane assayPane;
	private Pane calibPane;
		
	@FXML
	private void initialize() {
		logger.debug("AnalyzeWorkspaceController initialize");
	}
	
	/*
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
	*/
	
	@Override
	public void onCreated() {
		super.onCreated();
		
		assayController = AssayAnalyzerController.create();
		assayController.setWorkspace(this);
		assayPane = assayController.getRootPane();
						
		rootPane.getChildren().add(assayPane);
				
		//setPaneVisible(assayPane);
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
			default:
				break;			
			}
		}		
	}
	
	@Override
	public void onSelected() {
		super.onSelected();
		if (assayPane.isVisible()) {
			assayController.onSelected();
		}
	}

	private void removeCalibPane() {
		if (null != calibPane) {
			rootPane.getChildren().remove(calibPane);
			calibPane = null; 
		}		
	}
	
	private void prepareCalib() {
		removeCalibPane();
		
		calibController = UICoordinator.createFXController(CalibProcessController.FXML_PATH);
		calibPane = calibController.getRootPane();
		rootPane.getChildren().add(calibPane);
				
		calibController.prepare();
	}

	private void prepareAssayData(AnalyzeViewData data) {
		removeCalibPane();
		
		assayController.setupScanData(
				data.getAssay(), 
				data.getPlateSelectedItems(),
				data.isWritable());
		assayController.onSelected();		
	}
	
}
