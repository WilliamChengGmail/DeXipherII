package tirc.ma.dexipher2.views.report;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.subjects.PublishSubject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUIEventListener;
import tirc.ma.dexipher2.components.plate.PlateUITypeInfo;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.SelectionMode;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.reader.Plate96Info;

public class Assays_report_plateUIController{
	
	public static String FXML_PATH = "fxml/report/Assays_report_plateUI.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(Assays_report_plateUIController.class);

	//private Assays_reportController Parent_Controller;
	
	private PlateUI plateUI;
	private AnchorPane plate;
	//private List<SelectedItem> plateItemList = new ArrayList<SelectedItem>();
	//private boolean wellSelected = false;
	
	private PublishSubject<Integer> wellSubject;
	
	private WellTypeDesc[] wellTypeList = { 
			WellTypeDesc.GENERIC_WELL,
			WellTypeDesc.SAMPLE_WELL,
			WellTypeDesc.STANDARD_WELL,
			WellTypeDesc.CONTROL_WELL,
			WellTypeDesc.POSTIVE_CONTROL_WELL,
			WellTypeDesc.NEGATIVE_CONTROL_WELL,
			WellTypeDesc.RAW_WELL,
		};
	
	
	@FXML
    private AnchorPane ahpane_root;
	
	@FXML
	private void initialize() {
		logger.debug("AssaysReportController initialize");
		
		UI_Plate_init();
		
		wellSubject = PublishSubject.create();
    }
	
	public PublishSubject<Integer> getWellSubject() {
		return wellSubject;
	}
	
	private void UI_Plate_init() {		
		plate = initPlateUI();
		
    	plate.prefWidthProperty().bind(ahpane_root.widthProperty().subtract(15));
    	plate.prefHeightProperty().bind(ahpane_root.widthProperty().subtract(15).multiply(9).divide(13));
    	
    	AnchorPane.setRightAnchor(plate, 0.0);
		AnchorPane.setLeftAnchor(plate, 0.0);
		AnchorPane.setTopAnchor(plate, 0.0);
		AnchorPane.setBottomAnchor(plate, 0.0);		
		
		plate.getStyleClass().add("plate");
				
		ahpane_root.getChildren().add(plate);
		
		// Insert Type Initial
    	plateUI.setInsertType(WellTypeDesc.SAMPLE_WELL.type());
	}
	
	private AnchorPane initPlateUI() {

    	plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Single);
    	
    	//setup bg info
    	Image wellBgImg = WellTypeDesc.EMPTY_WELL.image();
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		plateUI.setBackgroundIcon(i, wellBgImg, Plate96Info.Index2Name(i), true);
    	}
    	
    	//setup front info
    	for (int i=0; i<wellTypeList.length; i++) {
    		WellTypeDesc w = wellTypeList[i];
    		plateUI.setTypeInfo(w.type(), new PlateUITypeInfo(w.prefix(), w.image()));
    	}
    	
    	//initialize ui
    	AnchorPane plate = plateUI.initUI();
    	
    	//event listener
    	plateUI.setEventListener(new PlateUIEventListener(){

			public void onInsert(List<SelectedItem> items) {
				//System.out.println("Event onInsert:" + items);
			}

			public void onDelete(List<SelectedItem> items) {
				//System.out.println("Event onDelete:" + items);
			}

			public void onCleanSelection() {
				//System.out.println("Event onCleanSelection");
			}

			public void onSelection(List<SelectedItem> items) {
				//System.out.println("Event onSelection:" + items);
				wellSubject.onNext(items.get(0).wellIdx);
			}
    	});
    	/*
		JavaFxObservable.eventsOf(plate, MouseEvent.MOUSE_CLICKED)
		.subscribe(e->{
			if (!wellSelected) {
				Parent_Controller.setSelectWell(-1);
				Parent_Controller.clearPlateChildrenNode(ahpane_root);
				ahpane_root.setVisible(false);
			}
			wellSelected = false;
		});
		*/
    	return plate;
    }
	
    public void setSelectItem(List<SelectedItem> itemList) {
    	//plateItemList = itemList;
    	
    	//
    	Image wellEmptyBgImg = WellTypeDesc.EMPTY_WELL.image();
		Collection<Integer> IdxCollect = new ArrayList<Integer>();
		for(SelectedItem item : itemList) {
			IdxCollect.add(item.wellIdx);
		}

		// disable well select for all well
		for(int i = 0;i<PlateUI.plateTotal;i++){
			if(IdxCollect.contains(i)) {
				plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), true);
			}
			else {
				plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), false);
			}
    	}

		//
    	plateUI.reloadSelectedItem(itemList);
    }
 
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static Assays_report_plateUIController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		Assays_report_plateUIController controller = loader.<Assays_report_plateUIController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
