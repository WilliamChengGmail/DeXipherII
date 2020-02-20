package tirc.ma.dexipher2.views.analyze;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEncAnalysis;

//#595 - Kit Confirm畫面, 若有well沒有對到ENC時,跳出一個dialog提示User,避免若是well落在顯示範圍外時, User會沒有注意到
public class KitMappingWarnDialog {
	
	private static final Logger logger = LoggerFactory.getLogger(KitMappingWarnDialog.class);

	private KitMappingWarningController controller;
	private Pane rootPane;
	private boolean confirmMode = false;
	
	private Stage dialog;
	
	public KitMappingWarnDialog() {
	}
	
	public KitMappingWarnDialog(boolean confirmMode) {
		this.confirmMode = confirmMode;
	}
	
	//#596 - CR20200206 - enhance kit mapping check
	public void init(EAnalyzerType type, List<KitEncAnalysis> kitMappingList, List<String> unknownWellNames, List<String> errorWellNames) {
		dialog = new Stage();
		
		// Set the button types.
		if (confirmMode) {
			dialog.setTitle(I18N.get("dialog.title.kit_mapping_confirmation"));
			
		} else {
			dialog.setTitle(I18N.get("dialog.title.kit_mapping_summary"));
		}
		
		this.controller = UICoordinator.createFXController(KitMappingWarningController.FXML_PATH);
		this.rootPane = controller.getRootPane();
		
		this.rootPane.setPrefSize(800, 500);
		this.controller.setUnknownWells(unknownWellNames);
		this.controller.setErrorWells(errorWellNames);	
		this.controller.setKitMapingData(type, kitMappingList);
		this.controller.setOwner(dialog, confirmMode);

		Scene scene = new Scene(rootPane);
		dialog.setScene(scene);
		
	}
	
	public boolean show() {
		dialog.setResizable(false);
		dialog.initOwner(UICoordinator.getInstance().getMainStage());
		dialog.initModality(Modality.APPLICATION_MODAL); 
		dialog.centerOnScreen();
		dialog.showAndWait();
		return controller.getResult();
	}

}
