package tirc.ma.dexipher2.views.quickread;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.plate.InsertDirection;
import tirc.ma.dexipher2.components.plate.PlateToolBarController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUIEventListener;
import tirc.ma.dexipher2.components.plate.PlateUITypeInfo;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.SelectionMode;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.assay.PlateFuncBlockController;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.reader.Plate96Info;

public class QuickReadController extends WorkspaceController {

	public static String FXML_PATH = "fxml/quickread/QuickRead.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(QuickReadController.class);

	private ServerManager server = UICoordinator.getInstance().getServerManager();

	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");    

    private PlateUI plateUI;
    private AnchorPane plate;

    private ToggleGroup Group_Direction;
    private ToggleGroup Group_WellType;
    private ToggleButton btntg_horizontal;
    private ToggleButton btntg_vertical;
    private ToggleButton btntg_select;
    private Button btn_reset;
    private Button btn_remove;

    private Button btn_run;
    private Button btn_sameas;
    private TextField tf_assayname;
    
    private Boolean SameAsOperating = false;
    private List<String> subAssays = new ArrayList<String>();

    @FXML
    private VBox vb_left;
    
    @FXML
    private StackPane platePane;
    
    @FXML
    private StackPane controlPane;
    
    @FXML
    private AnchorPane funcPane;
    
    @FXML
    private ComboBox<Integer> cb_Renumber;

    @FXML
    private AnchorPane ahpana_left;

    @FXML
    private AnchorPane ahpana_root;

    @FXML
    private AnchorPane SameAsPane;

    @FXML
    private GridPane gdpana_right;

    @FXML
    private GridPane gdpane_left1;

    @FXML
    private GridPane gdpane_left2;

    private Pane toolbar; 
    private PlateToolBarController toolbarController;
    private PlateFuncBlockController plateFuncBlockController;

    //#364 - v6/v7 coexistence
    private CheckBox beadMixedModeCheckBox = new CheckBox();
    
    private WellTypeDesc[] wellTypeList = {
    	WellTypeDesc.RAW_WELL,
	};

    private IntegerProperty runBtnStatusChanged = new SimpleIntegerProperty();
    
    @FXML
    private void initialize() {
    	logger.debug("QuickReadController initialize");

    	// add the PlateUI
    	UI_Plate_init();
    	
    	//
    	UI_ControlBar_init();

    	//
    	UI_PlateLayout_init();
    	
    	// 
    	UI_funcPane_init();

    	// set parameter for button
    	UI_Button_init();

    	//
    	UI_WellType_init();

    	//
    	UI_TextLanguage_init();
    	
    	resetBeadMixedModeCheckBox(); //#364 - v6/v7 coexistence
    }
    
    //#364 - v6/v7 coexistence
    private void resetBeadMixedModeCheckBox() {
    	this.beadMixedModeCheckBox.setSelected(false);
    }
    
    private void UI_TextLanguage_init() {
    	toolbarController.setBtnText(btntg_select, "R", I18N.createStringBinding("quickread.select_btn"));
    	
    	btn_remove.textProperty().bind(I18N.createStringBinding("quickread.remove_btn"));
    	btn_reset.textProperty().bind(I18N.createStringBinding("quickread.reset_btn"));
    	
    	//#364 - v6/v7 coexistence
    	beadMixedModeCheckBox.textProperty().bind(I18N.createStringBinding("quickread.bead_mixed_mode"));
    }

    private void UI_Button_init() {

    	// Button Event Handle
    	registerRunBtn();
    	registRemoveBtn();
    	registResetBtn();
    	registSameAsBtn();
    }

    private void UI_Plate_init() {
    	plate = initPlateUI();
    	plate.getStyleClass().add("plate");
		platePane.getChildren().add(plate);
    }
    
    private void UI_PlateLayout_init() {
		Observable.merge(
				JavaFxObservable.valuesOf(platePane.widthProperty()),
    			JavaFxObservable.valuesOf(platePane.heightProperty()))
		.delay(1, TimeUnit.MILLISECONDS)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(v->{
			calculatePlateSize();
		});
    }

	private void calculatePlateSize() {
    	double plateWidth = platePane.getWidth();
    	double plateHeight = platePane.getWidth() / (1.44);
    	
    	if (plateHeight > platePane.getHeight()) {
    		plateWidth = platePane.getHeight() * 1.44;
    	}
    	
    	plate.setMaxSize(plateWidth, plateHeight);
    	
    	this.toolbar.setMaxWidth(plateWidth);
    	
	}
	
    private void UI_ControlBar_init() {

    	toolbarController = PlateToolBarController.create();
    		toolbar = toolbarController.getRootPane();
    		
    		controlPane.getChildren().add(toolbar);
    	
    		toolbarController.setPlateUI(plateUI);
    		toolbarController.setBtnNum(1);
    		this.btn_remove = toolbarController.getBtnRemove();
    		this.btn_reset = toolbarController.getBtnReset();
    		this.btntg_horizontal = toolbarController.getBtnDirH();
    		this.btntg_vertical = toolbarController.getBtnDirV();
    		this.btntg_select = toolbarController.getBtnT1();
    		this.cb_Renumber = toolbarController.getCbRepNum();
    		this.Group_Direction = toolbarController.getDirGroup();
    		this.Group_WellType = toolbarController.getTypeGroup();
    		
    		//
    		cb_Renumber.getSelectionModel().select(0);
        	plateUI.setSelectionRepeatNumber(1);
        	
        	//
        	Group_Direction.selectToggle(btntg_horizontal);
        	plateUI.setInsertDirection(InsertDirection.HorizontalFirst);
    		
    }
    
    private void UI_funcPane_init() {
    	plateFuncBlockController = PlateFuncBlockController.create(this.getWorkspaceId());
    	Pane pane = plateFuncBlockController.getRootPane();
    	funcPane.getChildren().add(pane);  
    	
    	// for QuickRead
    	btn_run = plateFuncBlockController.getRightBtn();
    	btn_sameas = plateFuncBlockController.getLeftBtn();
    	tf_assayname = plateFuncBlockController.getAssayNameTF();
    	
    	//
    	tf_assayname.prefWidthProperty().bind(vb_left.widthProperty());
    	
    	AnchorPane.setTopAnchor(pane, 0.0);
    	AnchorPane.setRightAnchor(pane, 0.0);
    	AnchorPane.setLeftAnchor(pane, 0.0);
    	
    	//
    	registAssayNameyTF();
    }
    
    private void UI_WellType_init() {
 
    	Group_WellType.selectToggle(btntg_select);
    	plateUI.setInsertType(wellTypeList[0].type());
    	
    	//
    	registSelectBtn();
    }
    
    private AnchorPane initPlateUI() {

    	plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Multi);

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
    	
    	//set plate event listener
    	plateUI.setEventListener(new PlateUIEventListener(){
			public void onInsert(List<SelectedItem> items) {
				runBtnStatusChanged.set(runBtnStatusChanged.get()+1);
			}
			public void onDelete(List<SelectedItem> items) {
				runBtnStatusChanged.set(runBtnStatusChanged.get()+1);
			}
			public void onCleanSelection() {
				runBtnStatusChanged.set(runBtnStatusChanged.get()+1);
			}
			public void onSelection(List<SelectedItem> items) {
				runBtnStatusChanged.set(runBtnStatusChanged.get()+1);
			}
    	});

    	return plate;
    }

    private boolean isRunStatusReady() {
    	
		// assay name field
    	if (null==tf_assayname.getUserData()) {
    		return false;
    	} else {
    		boolean nameValid = (Boolean)tf_assayname.getUserData();
    		if (!nameValid) return false;
    	}
    	
    	// how many wells be selected
		SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
		List<SelectedItem> items = Arrays.asList(data);		
		items = items.stream().filter(item->(item!=null)).collect(Collectors.toList()); // filter out null items
		if (items.isEmpty()) return false;
		// all conditions okay		
    	return true;
    }
    
    private void setupRunScanUI(Assay assay) {
	    btn_run.setDisable(true);
    	
		SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
		List<SelectedItem> items = Arrays.asList(data);			
		items = items.stream().filter(item->(item!=null)).collect(Collectors.toList()); // filter out null items
			
		//RunController runController = (RunController)UICoordinator.getInstance().getWorkspaceController(WorkspaceID.RUN);				
		//runController.setupScanData(assay, items);
		
		AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_ASSAY_DATA, assay, items);
		UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
		

		clearAllInputs(); 
    }

    private Assay createAssay() {
    	
    	RawAssay rawAssay = new RawAssay();
	    rawAssay.setAssayName(tf_assayname.getText());
	    rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME); //TODO: CR
	    rawAssay.setCreateType(ECreateType.QUICK_READ);
	    
		List<AssaySample> samples = AssayConvUtil.selectedItem2AssaySample(plateUI.getInsertedItemByWellSequence()); 

		//#364 - v6/v7 coexistence
		EAnalyzerType analyzerType = EAnalyzerType.RAW_ASSAY;
		
		//#364 - v6/v7 coexistence
		if (this.beadMixedModeCheckBox.isVisible() && this.beadMixedModeCheckBox.isSelected()) {
			analyzerType = EAnalyzerType.RAW_ASSAY_MIX;
		}
		
    	Assay assay =  server.createAssay(rawAssay, analyzerType, "", samples);  //#364 - v6/v7 coexistence
    	
		if(SameAsOperating) {
			createSubAssays(assay);
			SameAsOperating = false;
		}		
		return assay;
    }

    private void createSubAssays(Assay mainAssay) {
    	
    	String refRawAssayId = mainAssay.getRawAssayId();
    	
    	for (String subAssayId: subAssays) {
    		Assay subAssay = server.findAssayById(subAssayId);

			//
    		List<AssaySample> assaySamples = subAssay.getAssaySamples();
			server.createAssay(refRawAssayId, subAssay.getAnalyzerType(), subAssay.getAnalyzerID(), assaySamples);
    	}
    }
    
    private boolean showScanningWarning() {
    	//RunController runController = (RunController)UICoordinator.getInstance().getWorkspaceController(WorkspaceID.RUN);  
    	//return runController.showScanningWarning();
    	return UICoordinator.getInstance().showScanningWarning();
    }
    
    //
    private void registAssayNameyTF() {
    	
    	JavaFxObservable.changesOf(tf_assayname.textProperty())
    	.flatMap(resp->{
    		return server.rxNameExistRawAssay(tf_assayname.getText()).subscribeOn(Schedulers.io());
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(resp -> {
    		if(resp) {
    			tf_assayname.pseudoClassStateChanged(errorCss, true);
    			tf_assayname.setUserData(new Boolean(false)); // name duplicated
    		}
    		else {
    			if(tf_assayname.getText().isEmpty()) {
    				tf_assayname.pseudoClassStateChanged(errorCss, true); 
        			tf_assayname.setUserData(new Boolean(false)); // name is empty
    			} else {
    				tf_assayname.pseudoClassStateChanged(errorCss, false); 
        			tf_assayname.setUserData(new Boolean(true)); // name is valid
    			}
    		}
    		
    		btn_run.setDisable(!isRunStatusReady());
    	})
    	.retry()
		.subscribe();
    }
    
    private void registerRunBtn() {
       	// update run button status
    	Observable.merge(
    			JavaFxObservable.valuesOf(runBtnStatusChanged),
    			JavaFxObservable.valuesOf(tf_assayname.textProperty())  			
    	)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(b->{
    		btn_run.setDisable(!isRunStatusReady());
    	});
    	
    	// run button action event
    	JavaFxObservable.actionEventsOf(btn_run)
    	.filter(ae->!showScanningWarning())
    	.filter(ae->isRunStatusReady())    	
    	.observeOn(Schedulers.io())
    	.map(ae->createAssay())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(o->this.resetBeadMixedModeCheckBox())  //#364 - v6/v7 coexistence 
    	.doOnNext(this::setupRunScanUI)
    	.doOnError(ex->logger.debug(ex.getMessage(),ex))
    	.retry()
    	.subscribe();
    }

    private void registRemoveBtn() {
    	JavaFxObservable.actionEventsOf(btn_remove)
    	.doOnNext((ae)->{
    		//System.out.println("Remove Button : Set");
    		plateUI.deleteCurrSelection();
		})
		.subscribe();
    }

    private void registResetBtn() {
    	JavaFxObservable.actionEventsOf(btn_reset)
    	.doOnNext((ae)->{
    		//System.out.println("Reset Button : Set");
    		plateUI.deleteAll();

    		if(SameAsOperating) {
    			SameAsOperating = false;
        		plate.setDisable(false);
        		plateFuncBlockController.setProtocolLableContent("");
    		}
		})
		.subscribe();
    }

	private void registSelectBtn() {
		JavaFxObservable.actionEventsOf(btntg_select).doOnNext((ae) -> {
			WellTypeGroupEventProcess();
		}).subscribe();
	}

    private void registSameAsBtn() {
    	JavaFxObservable.actionEventsOf(btn_sameas)
    	.doOnNext((ae)->{
    		openSameAsSubPage();
		})
		.subscribe();
    }

    // Public Function
    public void setSameAsRawAssay(String assayId) {
    	
    	Assay assay = server.findAssayById(assayId);

		List<SelectedItem> items = AssayConvUtil.assaySample2SelectedItem(assay.getAssaySamples());
		
		for(SelectedItem item : items) {
			item.type = wellTypeList[0].type();
		}

		plateUI.reloadSelectedItem(items);

		SameAsOperating = true;
		plate.setDisable(true);

		plateFuncBlockController.setProtocolLableContent("refer to " + assay.getRawAssay().getAssayName());
    }

    public void setSubAssays(List<String> subAssays) {
    	this.subAssays = subAssays;
    }

    // Local Function
    private void WellTypeGroupEventProcess() {
    	Toggle tmp = Group_WellType.getSelectedToggle();
    	if(tmp==btntg_select) {
    		plateUI.setInsertType(wellTypeList[0].type());
    		System.out.println("Well Type : Select");
    	}
    }

    private void openSameAsSubPage() {    	
    	QuickRead_SameAsController controller = QuickRead_SameAsController.create();
		controller.setParentController(this);
		StringBinding sb = I18N.createStringBinding("quickread.same_as_btn"); //#393: 多國語言修正
		showChildWindow(sb, controller);
    }
    
    private void showChildWindow(StringBinding binding, IChildWindowContent content) {
		ChildWindow childWindow = new ChildWindow(this);
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.TOP, 20);
		childWindow.setMarginRule(MarginRule.BOTTOM, 20);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.1);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.1);
		this.addChildWindow(childWindow);
	}

    private void clearAllInputs() {
    	tf_assayname.setText("");
    	plateFuncBlockController.setProtocolLableContent("");
    	plateUI.deleteAll();
		plate.setDisable(false);
    }
    
    @Override
	public void onSelected() {	
    	super.onSelected();
    	
    	//#364 - v6/v7 coexistence
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.map(n->server.getServerSetting())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(serverSetting->{
    		if (serverSetting.isAllowMixedScan()) {
    			if (!this.vb_left.getChildren().contains(this.beadMixedModeCheckBox)) {
    				this.vb_left.getChildren().add(0,this.beadMixedModeCheckBox);
    			}
    		} else {
    			this.vb_left.getChildren().remove(this.beadMixedModeCheckBox);
    		}
    	});
    	
    }
    
    @Override
	public void onCreated() {
    	super.onCreated();
    	
    	plateFuncBlockController.modeSelect(this.getWorkspaceId());
    }
}

