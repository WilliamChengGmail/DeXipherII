package tirc.ma.dexipher2.views.analyze;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.reader.Plate96Info;

public class KitMappingWarningController {

	private static final Logger logger = LoggerFactory.getLogger(KitMappingWarningController.class);

	public static String FXML_PATH = "fxml/analyze/KitMappingWarning.fxml";

	@FXML
	private Pane rootPane;

	@FXML
	private TableView<KitItem> kitsTable;

	@FXML
	private TableColumn<KitItem, String> statusTabCol;

	@FXML
	private TableColumn<KitItem, String> nameTabCol;

	@FXML
	private TableColumn<KitItem, String> detailsTabCol;

	@FXML
	private Label unknownWellsTitle;

	@FXML
	private Label unknownWellsValue;

	@FXML
	private Label errorWellsTitle;

	@FXML
	private Label errorWellsValue;
	
    @FXML
    private Button okBtn;

    @FXML
    private Button cancelBtn;

	private Stage stage;
	private boolean result = false;
	
    @FXML
    void onBtnAction(ActionEvent event) {
    	if (okBtn==event.getSource()) {
    		result = true;
    	} else {
    		result = false;
    	}
    	stage.hide();
    }
    
    public boolean getResult() {
    	return result;
    }
    
    
	@FXML
	private void initialize() {
		kitsTable.setPlaceholder(new Label(""));
		unknownWellsTitle.setText(I18N.get("kit_warning.unknown_wells"));
		errorWellsTitle.setText(I18N.get("kit_warning.error_wells"));
		
		statusTabCol.setText(I18N.get("kit_mapping.col.status"));
		nameTabCol.setText(I18N.get("kit_mapping.col.name"));
		detailsTabCol.setText(I18N.get("kit_mapping.col.details"));
		
		okBtn.setText(I18N.get("kit_confirm.confirm_btn"));	
		cancelBtn.setText(I18N.get("kit_confirm.cancel_btn"));	

		
		statusTabCol.setCellValueFactory(v->v.getValue().statusProperty());
		nameTabCol.setCellValueFactory(v->v.getValue().nameProperty());
		detailsTabCol.setCellValueFactory(v->v.getValue().detailsProperty());				
	}
	
	public void setOwner(Stage stage, boolean confirmMode) {
		this.stage = stage;
		if (!confirmMode) {
			((Pane)cancelBtn.getParent()).getChildren().remove(cancelBtn);
		}
	}
	public Pane getRootPane() {
		return rootPane;
	}

	public void setUnknownWells(List<String> wellNames) {
		unknownWellsValue.setText(String.join(", ", wellNames.toArray(new String[0])));		
	}

	public void setErrorWells(List<String> wellNames) {		
		errorWellsValue.setText(String.join(", ", wellNames.toArray(new String[0])));		
	}

	public void setKitMapingData(EAnalyzerType type, List<KitEncAnalysis> data) {
				
		for (KitEncAnalysis analysis: data) {
			KitItem kit = new KitItem();
			kit.nameProperty().set(analysis.getKitEnc().getKitName());
			
			String details = getDetails(type, analysis);
			kit.detailsProperty().set(details);
			
			String kitStatus = I18N.get("kit_mapping.incomplete");
			if (analysis.isComplete()) {
				kitStatus = I18N.get("kit_mapping.complete");
				if (details.contains("*")) { //means auto_mapping
					kitStatus += "*";
				}
			}			
			kit.statusProperty().set(kitStatus);
			kitsTable.getItems().add(kit);
		}		
	}
	
	private String getDetails(EAnalyzerType type, KitEncAnalysis analysis) {
		String details = "";
		List<String> wellList = new ArrayList<>();
		for (int idx: analysis.getWellIdxSet()) {
			String wellName = Plate96Info.Index2Name(idx);
			if (analysis.getAutoMappingWellIdxSet().contains(idx)) {
				wellName+="*";
			} 
			wellList.add(wellName);			
		}
		String wellInfo = String.join(", ", wellList.toArray(new String[0])) + "\n";
		details += wellInfo;
		if (type==EAnalyzerType.QUALITATIVE_KIT) {
			//#602 - 視窗多國語系修改
			details += I18N.get("kit_mappin.ql_kit_details", 
					analysis.getSampleCount(),
					analysis.getPcCount(),
					analysis.getNcCount());
		} 
		if (type==EAnalyzerType.QUANTITATIVE_KIT) {
			details += I18N.get("kit_mappin.qn_kit_details", 
					analysis.getSampleCount(),
					analysis.getStandardCount(),
					analysis.getControlCount());			
		}
		return details;
		
	}
	
	class KitItem {
		private StringProperty status = new SimpleStringProperty();
		private StringProperty name = new SimpleStringProperty();
		private StringProperty details = new SimpleStringProperty();
		
		public StringProperty statusProperty() {
			return status;
		}

		public StringProperty nameProperty() {
			return name;
		}
		
		public StringProperty detailsProperty() {
			return details;
		}

	}
		
}
