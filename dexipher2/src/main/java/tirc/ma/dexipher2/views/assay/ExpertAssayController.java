package tirc.ma.dexipher2.views.assay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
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
import tirc.ma.dexipher2.components.specimen.SampleMemoTableController;
import tirc.ma.dexipher2.components.specimen.SampleMemoTableItem;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.reader.Plate96Info;

public class ExpertAssayController extends WorkspaceController {

	public static String FXML_PATH = "fxml/assay/ExpertAssay.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(ExpertAssayController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");  
	
	private enum WorkStatus {
		Origin,
		ApplyProtocol,
		Abort
	}
	private WorkStatus pageWorkState =  WorkStatus.Origin;

    //
    private ObservableList<String> ProtocolComboxList;
    private List<ProtocolAbstract> protocolItemList = new ArrayList<ProtocolAbstract>();

    //
    private RawAssay PreSettingAssay = null;
    private Protocol PreSettingProtocol = null;
    private Boolean EdittingFlag = false;
    private List<AssaySample> PreSettingAssaySamples = null;
    
    // Quantitative Process
    private int numControlWell = -1;
    private int numStandardWell = -1;
    private int remainNumofControlWell = 0;
    private int remainNumberofStandardWell = 0;

    //
    private ELicense UI_StartType = ELicense.BASE;

    private WellTypeDesc[] wellTypeList = {
    		WellTypeDesc.GENERIC_WELL,
    		WellTypeDesc.SAMPLE_WELL,
    		WellTypeDesc.STANDARD_WELL,
    		WellTypeDesc.CONTROL_WELL,
    		WellTypeDesc.POSTIVE_CONTROL_WELL,
    		WellTypeDesc.NEGATIVE_CONTROL_WELL,
    		WellTypeDesc.RAW_WELL,
    };

    // 當觸發表格事件時，是否要更新plate畫面
    private Boolean update_plate_selection = true;

    private PlateUI plateUI;
    private AnchorPane plate;
    
    private ToggleGroup Group_Direction = new ToggleGroup();
    private ToggleGroup Group_WellType = new ToggleGroup();

    private Pane toolbar; 
    private PlateToolBarController toolbarController;
    
    private ComboBox<Integer> cb_Renumber;
    private ToggleButton btntg_horizontal;
    private ToggleButton btntg_vertical;
    private ToggleButton btntg_select;
    private ToggleButton btntg_posctrl;
    private ToggleButton btntg_negctrl;
    private Button btn_reset;
    private Button btn_remove;
    
    private ComboBox<String> cb_protocol;
    private Disposable protocolDisposable;
    
    private TextField tf_assayname;
    private Button btn_run;
    private Button btn_create;
    
    private SampleMemoTableController sampleMemoTableController;
    private PlateFuncBlockController plateFuncBlockController;

    @FXML
    private AnchorPane ahpana_root;
    
    @FXML
    private AnchorPane ahpana_left;
    
    @FXML
    private VBox vb_left;
    
    @FXML
    private AnchorPane funcPane;
    
    @FXML
    private StackPane platePane;
    
    @FXML
    private StackPane controlPane;
    
    @FXML
    private StackPane sampleDescPane;

    @FXML
    private void initialize() {

    	logger.debug("QualitativeController initialize");

    	// add the PlateUI
    	UI_Plate_init(initPlateUI(null));

    	//
    	UI_ControlBar_init();
    	
    	//
    	UI_funcPane_init();
    	
    	//
    	UI_PlateLayout_init();

    	//
    	UI_WellType_init();

    	//
    	UI_SampleMemoTable_init();
    	
    	//
    	UI_TextLanguage_init();
    }

    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_remove.textProperty().bind(I18N.createStringBinding("qualitative.remove_btn"));
    	btn_reset.textProperty().bind(I18N.createStringBinding("qualitative.reset_btn"));
    	toolbarController.setBtnText(btntg_select, "U", I18N.createStringBinding("qualitative.sample_btn"));
    
    	WorkspaceID wsId = this.getWorkspaceId();
		if(wsId==WorkspaceID.MD_QUALITATIVE) {
			toolbarController.setBtnText(btntg_posctrl,"PC",I18N.createStringBinding("qualitative.md_pos_ctrl_btn"));
        	toolbarController.setBtnText(btntg_negctrl,"NC",I18N.createStringBinding("qualitative.md_neg_ctrl_btn"));
		}
		else if(wsId==WorkspaceID.MD_QUANTITATIVE) {
			toolbarController.setBtnText(btntg_posctrl,"S",I18N.createStringBinding("quantitative.standard_btn"));
	    	toolbarController.setBtnText(btntg_negctrl,"C",I18N.createStringBinding("quantitative.control_btn"));
		}
		else if(wsId==WorkspaceID.RUO_QUALITATIVE) {
			toolbarController.setBtnText(btntg_posctrl,"PC",I18N.createStringBinding("qualitative.ruo_pos_ctrl_btn"));
        	toolbarController.setBtnText(btntg_negctrl,"NC",I18N.createStringBinding("qualitative.ruo_neg_ctrl_btn"));
		}
		else if(wsId==WorkspaceID.RUO_QUANTITATIVE) {
			toolbarController.setBtnText(btntg_posctrl,"S",I18N.createStringBinding("quantitative.standard_btn"));
	    	toolbarController.setBtnText(btntg_negctrl,"C",I18N.createStringBinding("quantitative.control_btn"));
		}
    }

    private void UI_Plate_init(AnchorPane plate) {
    	
    	this.plate = plate;
    	this.plate.getStyleClass().add("plate");
		platePane.getChildren().add(this.plate);
    	
    	// Insert Type Initial
    	plateUI.setInsertType(WellTypeDesc.SAMPLE_WELL.type());
    }

    private AnchorPane initPlateUI(List<SelectedItem> ItemList) {

    	plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Multi);

    	//setup bg info
    	if(ItemList!=null) setPlateUIBackground(ItemList);
    	else resetPlateUIBackground();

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
				logger.debug("Event onInsert:{}",items);
				sampleMemoTable_add(items);
				autoSelectWellforPreSettingAssay(items);
				if(getWorkspaceId()==WorkspaceID.RUO_QUANTITATIVE)
					selectAddItem_Filter(true);
				
				btnEnableSwitch();
			}

			public void onDelete(List<SelectedItem> items) {
				logger.debug("Event onDelete:{}",items);
				sampleMemoTable_clean(items);
				autoDeleteWellforPreSettingAssay(items);
				if(getWorkspaceId()==WorkspaceID.RUO_QUANTITATIVE)
					selectDeleteItem_Filter(items);
				
				btnEnableSwitch();
			}

			public void onCleanSelection() {
			}

			public void onSelection(List<SelectedItem> items) {
				logger.debug("Event onSelection:{}",items);
				sampleMemoTable_select(items);
			}

    	});

    	return plate;
    }
    
    private void UI_ControlBar_init() {

    		toolbarController = PlateToolBarController.create();
    		toolbar = toolbarController.getRootPane();
    		
    		controlPane.getChildren().add(toolbar);
    	
    		toolbarController.setPlateUI(plateUI);
    		toolbarController.setBtnNum(3);
    		this.btn_remove = toolbarController.getBtnRemove();
    		this.btn_reset = toolbarController.getBtnReset();
    		this.btntg_horizontal = toolbarController.getBtnDirH();
    		this.btntg_vertical = toolbarController.getBtnDirV();
    		this.btntg_select = toolbarController.getBtnT1();
    		this.btntg_posctrl = toolbarController.getBtnT2();
    		this.btntg_negctrl = toolbarController.getBtnT3();
    		this.cb_Renumber = toolbarController.getCbRepNum();
    		this.Group_Direction = toolbarController.getDirGroup();
    		this.Group_WellType = toolbarController.getTypeGroup();
    		
    		cb_Renumber.getSelectionModel().select(0);
        	plateUI.setSelectionRepeatNumber(1);
        	
        	Group_Direction.selectToggle(btntg_horizontal);
        	plateUI.setInsertDirection(InsertDirection.HorizontalFirst);
        	
        	if(this.getWorkspaceId()==WorkspaceID.RUO_QUANTITATIVE)
        		registReplicateNumberCb();
        	
        	//
        	registRemoveBtn();
        	registResetBtn();
    		
    }
    
    private void UI_funcPane_init() {
    	plateFuncBlockController = PlateFuncBlockController.create(this.getWorkspaceId());
    	Pane pane = plateFuncBlockController.getRootPane();
    	funcPane.getChildren().add(pane);  
    	
    	// 
    	btn_run = plateFuncBlockController.getRightBtn();
    	btn_create = plateFuncBlockController.getLeftBtn();
    	tf_assayname = plateFuncBlockController.getAssayNameTF();
    	cb_protocol = plateFuncBlockController.getProtocolCB();
    	ProtocolComboxList = plateFuncBlockController.getProtocolCBList();
    	
    	//
    	tf_assayname.prefWidthProperty().bind(vb_left.widthProperty());
    	cb_protocol.prefWidthProperty().bind(vb_left.widthProperty());
    	
    	AnchorPane.setTopAnchor(pane, 0.0);
    	AnchorPane.setRightAnchor(pane, 0.0);
    	AnchorPane.setLeftAnchor(pane, 0.0);
    	
    	//
    	registAssayNameyTF();
    	registProtocolCb();
    	registerRunBtn();
    	registerCreateBtn();
    	
    	//
    	btnEnableSwitch();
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

    private void UI_WellType_init() {
    	//
    	Group_WellType.selectToggle(btntg_select);

    	// Insert Type Initial
    	plateUI.setInsertType(WellTypeDesc.SAMPLE_WELL.type());

    	//
    	registSelectBtn();
    	registPosCtrlBtn();
    	registNegCtrlBtn();
    }

    private void UI_SampleMemoTable_init() {
    	
    	sampleMemoTableController = SampleMemoTableController.create();
		Pane pane = sampleMemoTableController.getRootPane();
		sampleDescPane.getChildren().add(pane);    			
		
    	registSampleMemoTableEvent();
    	
    }

	private void updateSampleCancerList() {
		Observable.just(1)
		.observeOn(Schedulers.io())
		.map(n->server.getAllCancerType())
		.doOnError(ex->logger.error("failed to get cancer list", ex))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(result->{
			sampleMemoTableController.getCancerItems().setAll(result);
		});		
	}
    
    /******************************************
    private void registerCreateBtnEnable() {
    	// update run button status
    	JavaFxObservable.valuesOf(tf_assayname.textProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(b->{
    		btnEnableSwitch();
    	});
    }
	******************************************/
	
    private boolean showScanningWarning() {
		return UICoordinator.getInstance().showScanningWarning();
    }
    
    private void registerRunBtn() {
    	JavaFxObservable.actionEventsOf(btn_run)
    	.filter(ae->!showScanningWarning())
    	.filter(ae->!tf_assayname.getText().isEmpty())
    	.observeOn(Schedulers.io())
    	.map(ae->{
	    	if(getWorkspaceId()==WorkspaceID.MD_QUALITATIVE) {
	    		return createAssay(tf_assayname.getText(), EAnalyzerType.RAW_ASSAY, "", ECreateType.MD_QUALITATIVE);
	    	}
	    	else if(getWorkspaceId()==WorkspaceID.MD_QUANTITATIVE) {
	    		return createAssay(tf_assayname.getText(), EAnalyzerType.RAW_ASSAY, "", ECreateType.MD_QUANTITATIVE);
	    	}
	    	else if(getWorkspaceId()==WorkspaceID.RUO_QUALITATIVE) {
	    		String analyzerId = getProtocolIDformList(cb_protocol.getValue());
	    		return createAssay(tf_assayname.getText(), EAnalyzerType.QUALITATIVE_PROTOCOL, analyzerId, ECreateType.RUO_QUALITATIVE);	
	    	}
	    	else {
	    		String analyzerId = getProtocolIDformList(cb_protocol.getValue());
	    		return createAssay(tf_assayname.getText(), EAnalyzerType.QUANTITATIVE_PROTOCOL, analyzerId, ECreateType.RUO_QUANTITATIVE);	
	    	}
    	})
    	.filter(assay->(null!=assay))
    	.observeOn(JavaFxScheduler.platform())
    	.filter(resp->{
    		if(pageWorkState==WorkStatus.Origin)
				return true;
			else {
				UICoordinator.getInstance().switchWorkspace(WorkspaceID.REPORT, null);
				ResettoDefault(); 
				return false;
			}
    	})
    	.doOnNext(this::setupRunScanUI)
    	.doOnError(ex->logger.error("failed to create assay", ex))
    	.retry()
		.subscribe();
    }
        
    private void setupRunScanUI(Assay assay) {
		SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
		List<SelectedItem> items = Arrays.asList(data);			
		items = items.stream().filter(item->(item!=null)).collect(Collectors.toList()); // filter out null items
		
		AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_ASSAY_DATA, assay, items);
		UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);

		ResettoDefault(); 
    }

    private void registerCreateBtn() {
    	JavaFxObservable.actionEventsOf(btn_create)
    	.observeOn(Schedulers.io())
    	.map(ae->{
    		String analyzerID = UUID.randomUUID().toString();
    		
    		if(tf_assayname.getText().isEmpty()) {
    			return new Assay();
    		}
    		else {
	    		if(UI_StartType==ELicense.MD) {
	    			return createAssay(tf_assayname.getText(), EAnalyzerType.RAW_ASSAY, analyzerID, ECreateType.MD_QUALITATIVE);
	    		} else {
	    			return Observable.empty();
	    		}  
    		}  		
    	})
    	.retry()
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			UICoordinator.getInstance().switchWorkspace(WorkspaceID.REPORT, null);
			ResettoDefault(); 
		});
    }

    private void registRemoveBtn() {
    	JavaFxObservable.actionEventsOf(btn_remove)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		System.out.println("Remove Button : Set");
    		plateUI.deleteCurrSelection();
    		btnEnableSwitch();
		});
    }

    private void registResetBtn() {
    	JavaFxObservable.actionEventsOf(btn_reset)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		System.out.println("Reset Button : Set");
    		plateUI.deleteAll();
    		
    		btnEnableSwitch();
		});
    }

    private void registSelectBtn() {
    	JavaFxObservable.actionEventsOf(btntg_select)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!btntg_select.isSelected())
    			btntg_select.setSelected(true);

    		WellTypeGroupEventProcess();
		});
    }

    private void registPosCtrlBtn() {
    	JavaFxObservable.actionEventsOf(btntg_posctrl)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!btntg_posctrl.isSelected())
    			btntg_posctrl.setSelected(true);

    		WellTypeGroupEventProcess();
		});
    }

    private void registNegCtrlBtn() {
    	JavaFxObservable.actionEventsOf(btntg_negctrl)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!btntg_negctrl.isSelected())
    			btntg_negctrl.setSelected(true);

    		WellTypeGroupEventProcess();
		});
    }

    private void registReplicateNumberCb() {
    	JavaFxObservable.actionEventsOf(cb_Renumber)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		selectAddItem_Filter(true);
		});
    }
    
    private void registAssayNameyTF() {
    	JavaFxObservable.changesOf(tf_assayname.textProperty())
    	.flatMap(resp->{
    		return server.rxNameExistRawAssay(tf_assayname.getText()).subscribeOn(Schedulers.io());
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(resp -> {
    		if(resp) {
    			if(PreSettingAssay!=null) {
    				tf_assayname.pseudoClassStateChanged(errorCss, false);
    				tf_assayname.setUserData(new Boolean(true));
    			}else {
    				tf_assayname.pseudoClassStateChanged(errorCss, true);
    				tf_assayname.setUserData(new Boolean(false));
    			}
    		}
    		else {
    			if(tf_assayname.getText().isEmpty()) {
    				tf_assayname.pseudoClassStateChanged(errorCss, true);
    				tf_assayname.setUserData(new Boolean(false));
    			}
    			else {
    				tf_assayname.pseudoClassStateChanged(errorCss, false);
    				tf_assayname.setUserData(new Boolean(true));
    			}
    		}
    		
    		//
    		btnEnableSwitch();
    	})
		.subscribe();
    }

    private void registProtocolCb() {
    	JavaFxObservable.actionEventsOf(cb_protocol)
    	.subscribeOn(Schedulers.io())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if((cb_protocol.getValue()==null) || (cb_protocol.getValue().isEmpty())) {
    			cb_protocol.pseudoClassStateChanged(errorCss, true);
    			
    			//TODO Repeat apply the same protocol will happen error
    			if(pageWorkState!=WorkStatus.ApplyProtocol) 
	    			EdittingFlag = false;
    			
    			if(!platePane.isDisable())
    				platePane.setDisable(true);
    		}
    		else {
    			cb_protocol.pseudoClassStateChanged(errorCss, false);
    			setProtocolInfo(getProtocolIDformList(cb_protocol.getValue()));
    			
    			//
    			btnEnableSwitch();
    		}
		})
    	.subscribe();
    }
    
    // Local Function
    private int WellTypeGroupEventProcess() {
    	Toggle tmp = Group_WellType.getSelectedToggle();
    	WorkspaceID wsId = this.getWorkspaceId();
    	int type = 0;
    	if(tmp==btntg_select) {
    		plateUI.setInsertType(WellTypeDesc.SAMPLE_WELL.type());
    		type = WellTypeDesc.SAMPLE_WELL.type();
    		System.out.println("Well Type : Select");
    	}
    	else if(tmp==btntg_posctrl) {
    		if((wsId==WorkspaceID.MD_QUALITATIVE)||(wsId==WorkspaceID.RUO_QUALITATIVE)) {
	    		plateUI.setInsertType(WellTypeDesc.POSTIVE_CONTROL_WELL.type());
	    		type = WellTypeDesc.POSTIVE_CONTROL_WELL.type();
	    		System.out.println("Well Type : Pos Ctrl");
    		}
    		else if((wsId==WorkspaceID.MD_QUANTITATIVE)||(wsId==WorkspaceID.RUO_QUANTITATIVE)) {
    			plateUI.setInsertType(WellTypeDesc.STANDARD_WELL.type());
        		type = WellTypeDesc.STANDARD_WELL.type();
        		System.out.println("Well Type : Standard");
    		}
    	}
    	else if(tmp==btntg_negctrl) {
    		if((wsId==WorkspaceID.MD_QUALITATIVE)||(wsId==WorkspaceID.RUO_QUALITATIVE)) {
	    		plateUI.setInsertType(WellTypeDesc.NEGATIVE_CONTROL_WELL.type());
	    		type = WellTypeDesc.NEGATIVE_CONTROL_WELL.type();
	    		System.out.println("Well Type : Neg Ctrl");
    		}
    		else if((wsId==WorkspaceID.MD_QUANTITATIVE)||(wsId==WorkspaceID.RUO_QUANTITATIVE)) {
    			plateUI.setInsertType(WellTypeDesc.CONTROL_WELL.type());
        		type = WellTypeDesc.CONTROL_WELL.type();
        		System.out.println("Well Type : Control");
    		}
    	}
    	
    	//
    	if((wsId==WorkspaceID.RUO_QUANTITATIVE))
    		selectAddItem_Filter(true);
    	
    	return type;
    }
    
    /**
     * 註冊SampleMemoTable相關事件
     */
    private void registSampleMemoTableEvent() {    	
    	TableView<SampleMemoTableItem> table = this.sampleMemoTableController.getTable();    	
    	JavaFxObservable.valuesOf(table.getSelectionModel().selectedItemProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(item->{
    	    // 是否需要更新plate畫面部份
    		if (update_plate_selection) {
    				plateUI.cancelSelection();    				
    				// Select new item    				
    				for(int idx : item.getWellIdxList()) {
    					plateUI.addSelection(idx);
    				}
    		}     				
    		update_plate_selection = true;  //重設
		})
		.subscribe();
    }

    /**
     * 新增項目在SampleMemoTable中
     * @param items
     */
    private void sampleMemoTable_add(List<SelectedItem> items) {
    	if(btntg_select.isSelected()) {    		
    		items.forEach(sampleMemoTableController::add);     		
    		// 如果有預設的sample存在，更新相關內容 
			if(PreSettingAssaySamples!=null) {
				PreSettingAssaySamples.forEach(sampleMemoTableController::update);
			}
    	}
    }
    
    /**
     * 清除SampleMemoTable
     * @param items
     */
    private void sampleMemoTable_clean(List<SelectedItem> items) {
    	update_plate_selection = false;
    	items.forEach(sampleMemoTableController::remove);    	
    }
    
    /**
     * 選擇SampleMemoTable中的項目
     * @param items
     */
    private void sampleMemoTable_select(List<SelectedItem> items) {
    	// 單選時，才與表格互動
    	if (1 != items.size()) return; 
    	
    	TableView<SampleMemoTableItem> table = this.sampleMemoTableController.getTable();

    	SelectedItem item = items.get(0);    	
    	SampleMemoTableItem result = sampleMemoTableController.findSampleMemo(item);

    	if (null != result) {
    		update_plate_selection = false; //不需要更新plate畫面
	    	table.getSelectionModel().select(result);
		} 
    }

    private Assay createAssay(String assayName, EAnalyzerType type, String analyzerId, ECreateType createType) {
    	
		List<AssaySample> samples = AssayConvUtil.selectedItem2AssaySample(plateUI.getInsertedItemByWellSequence());
		
		for(AssaySample sample : samples) {
			
			if (EAssayWellType.SAMPLE != sample.getWellType()) continue;
			
			SampleMemoTableItem item = sampleMemoTableController.findSampleMemo(sample);
			sample.setSampleDesc(item.descProperty().get());
			sample.setSpecimenId(item.specimenProperty().get());
			sample.setCancerType(item.cancertypeProperty().get());
			sample.setPatientName(item.patientnameProperty().get());
			if(item.dayofbirthProperty().get().length()!=0) {
				String temp = item.dayofbirthProperty().get();
				sample.setPatientDOB(temp);
			}
			else {
				sample.setPatientDOB(null);
			}
			
			//#360 -  dilution for RUO/MD quantitative
			sample.setDilution(item.getDilution());
		}
		
    	if(PreSettingAssay!=null) {    		
    		return server.createAssay(PreSettingAssay.getId(), type, PreSettingProtocol.getId(), samples);
    	} else {    		
    		RawAssay rawAssay = new RawAssay();
    		rawAssay.setAssayName(assayName);
    		//rawAssay.setCategory(category);   
    		rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME); //TODO: CR
    		rawAssay.setCreateType(createType);
    		return server.createAssay(rawAssay, type, analyzerId, samples);
    	}    	
    }
    
    private Boolean isWellInsertStatusReady() {
    	// how many wells be selected
    	SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
    	List<SelectedItem> items = Arrays.asList(data);		
    	items = items.stream().filter(item->(item!=null)).collect(Collectors.toList()); // filter out null items
    	
    	if (items.isEmpty()) 
    		return false; 	
    	else {
    		if(UI_StartType==ELicense.RUO) {
	    		if( (null!=tf_assayname.getUserData()) && (Boolean)tf_assayname.getUserData() && (PreSettingProtocol!=null)) {
	    			if(this.getWorkspaceId()==WorkspaceID.RUO_QUALITATIVE)
	    				return true;
	    			else {
	    				if((remainNumofControlWell==0) && (remainNumberofStandardWell==0)) 	
	    					return true;
		    			else 
		    				return false;
	    			}
	    		}
	    		else 
	    			return false;
    		}
    		else {
    			if( (null!=tf_assayname.getUserData()) && (Boolean)tf_assayname.getUserData())
    				return true;
    			else 
    				return false;
    		}
    	}
    }
    
    private void btnEnableSwitch() {
    	btn_run.setDisable(!isWellInsertStatusReady());
    	if(UI_StartType==ELicense.RUO) {
    		btn_create.setDisable(false);
    	}
    	else {
    		btn_create.setDisable(!isWellInsertStatusReady());
    	}
    }
    
    private void ctrlBarFunctionReset() {
    	
    	//
    	cb_Renumber.setValue(1);
    	plateUI.setSelectionRepeatNumber(1);
    	
    	//
    	Group_WellType.selectToggle(btntg_select);
    	WellTypeGroupEventProcess();
    	
    	//
    	Group_Direction.selectToggle(btntg_horizontal);
    	//DirectionGroupEventProcess();
    }
    
    private void ResettoDefault() {

    	// re-initial plate
    	resetPlateUIBackground();
    	
    	//
    	btn_run.setDisable(true);

    	// clear protocol combo box select, will trigger the handle process
    	if(UI_StartType==ELicense.RUO)
    		cb_protocol.getSelectionModel().clearSelection();

		// clear protocol combo box select, will trigger the handle process
		tf_assayname.setText("");
		tf_assayname.setDisable(false);

		// clear set information
		if(UI_StartType==ELicense.RUO) {
			PreSettingAssay = null;
			PreSettingProtocol = null;
			PreSettingAssaySamples = null;
		}
		
		if(this.getWorkspaceId()==WorkspaceID.RUO_QUANTITATIVE) {
			
			//
			numControlWell = -1;
		    numStandardWell = -1;
		    
		    //
		    plateUI.cancelTypeLimit(WellTypeDesc.STANDARD_WELL.type());
			plateUI.cancelTypeLimit(WellTypeDesc.CONTROL_WELL.type());
			
			//
			updateControlBtnCount(0);
			updateStandardBtnCount(0);
			
			//
			toolbarController.setBtnCountText(btntg_posctrl, false, 0);
			toolbarController.setBtnCountText(btntg_negctrl, false, 0);
		}

		// clear Select table
		this.sampleMemoTableController.clear();
		
		//
		plateUI.setSelectionMode(SelectionMode.Multi);
		
		//
		ctrlBarFunctionReset();
		
		//
		this.sampleMemoTableController.setEditable(true);
		
		//
    	cb_Renumber.setDisable(false);
    	
    	//
    	if(UI_StartType==ELicense.RUO)
    		abortBtnEnable(false);
    	
    	// restore the work status of page
    	pageWorkState = WorkStatus.Origin;
    }
    
    private void abortBtnEnable(Boolean sw) {
    	plateFuncBlockController.enableLeftBtn(sw);
    }

    // protocol list process
    private void getlistProtocols(String protocolName, String ownerID, String dataGroupName) {
    	
    	// initial search type
    	EProtocolType type;
    	if(this.getWorkspaceId()==WorkspaceID.RUO_QUALITATIVE)
    		type = EProtocolType.QUALITATIVE;
    	else
    		type = EProtocolType.QUANTITATIVE;
    	
    	//
    	if (null!=protocolDisposable) protocolDisposable.dispose();

		protocolDisposable = Observable.just(1)
		.observeOn(Schedulers.io())
		.doOnNext(resp->{
    		protocolItemList.clear();
    		ProtocolComboxList.clear();
		})
		.flatMap(n->Observable.fromIterable(server.getProtocolIDList(type, protocolName, ownerID, dataGroupName, null, null)))
		.map(server::findAbstractProtocolByID)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(abstractProtocol->{
			if(abstractProtocol.getStatus()!=EProtocolStatus.EDIT) {
				protocolItemList.add(abstractProtocol);
				ProtocolComboxList.add(abstractProtocol.getName().trim());
			}
		},
		e->{
			e.printStackTrace();
		});
	}
    
    private void updatelistProtocolsandSelect(EProtocolType type, String protocolName, String ownerID, String dataGroupName,ProtocolAbstract protocol_abs) {
    	if (null!=protocolDisposable) protocolDisposable.dispose();

    	//
    	protocolItemList.clear();
		ProtocolComboxList.clear();
    	
		//
		protocolDisposable = Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.fromIterable(server.getProtocolIDList(type, protocolName, ownerID, dataGroupName, null, null)))
		.map(server::findAbstractProtocolByID)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(abstractProtocol->{
			if(abstractProtocol.getStatus()!=EProtocolStatus.EDIT) {
				protocolItemList.add(abstractProtocol);
				ProtocolComboxList.add(abstractProtocol.getName());
			}

			if(abstractProtocol.getName().equals(protocol_abs.getName()))
				cb_protocol.getSelectionModel().select(protocol_abs.getName());
		}
		,e->{
			e.printStackTrace();
		});
	}

    private String getProtocolIDformList(String protocol_name) {
    	for(ProtocolAbstract item : protocolItemList) {
    		if(item.getName().equals(protocol_name)) {
    			return item.getId().trim();
    		}
    	}
    	return null;
    }

    // Function for Apply Protocol
    private void setRawAssayInfo(String assayId) {
    	
    	Assay assay = server.findAssayById(assayId);
    	
    	PreSettingAssay = assay.getRawAssay();
    	PreSettingAssaySamples = assay.getAssaySamples();

    	//
    	tf_assayname.setText(assay.getRawAssay().getAssayName());
    	tf_assayname.setDisable(true);

    	//
    	List<SelectedItem> itemList = AssayConvUtil.assaySample2SelectedItem(assay.getAssaySamples());

    	// re-initial plate
    	setPlateUIBackground(itemList);
    	
    	//
    	plateUI.setSelectionMode(SelectionMode.Single);
    	
    	//
		this.sampleMemoTableController.setEditable(false);

    	//
    	cb_Renumber.setDisable(true);
    	
    	//
    	abortBtnEnable(true);
    }

    private void setProtocolInfo(String ProtocolID) {

    	System.out.println("setProtocolInfo");

    	Observable.just(server.findProtocolByID(ProtocolID))
    	.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(protocol->{

			// Clear PlateUI
			plateUI.deleteAll();

			//
			PreSettingProtocol = protocol;
			EdittingFlag = true;

			//
			if(platePane.isDisable()) {
				platePane.setDisable(false);
			}
			
			// Quantitative process
			if(this.getWorkspaceId()==WorkspaceID.RUO_QUANTITATIVE) {
				List<ProtocolBeadDef> beadList = protocol.getBeadDefs();
				for(ProtocolBeadDef bead : beadList) {
					if(bead.getBeadType()==EBeadType.ANALYTE) {
						numControlWell = bead.getControlConcentration().length;
						numStandardWell = bead.getStandardConcentration().length;

						//
						plateUI.setTypeLimit(WellTypeDesc.STANDARD_WELL.type(),numStandardWell);
						plateUI.setTypeLimit(WellTypeDesc.CONTROL_WELL.type(),numControlWell);

						//
						updateControlBtnCount(numControlWell);
			    		updateStandardBtnCount(numStandardWell);
						System.out.println("Control Well : " + numControlWell);
						System.out.println("Standard Well : " + numStandardWell);

						break;
					}
				}
			}
		},
		e->{
			e.printStackTrace();
		});
    }

    private void setPlateUIBackground(List<SelectedItem> ItemList) {
    	Image wellEmptyBgImg = WellTypeDesc.EMPTY_WELL.image();
		Image wellBgImg = WellTypeDesc.GENERIC_WELL.image();

		Collection<Integer> IdxCollect = new ArrayList<Integer>();
		for(SelectedItem item : ItemList) {
			IdxCollect.add(item.wellIdx);
			System.out.println("Preset Idx : " + item.wellIdx + " " + item.sequenceIdx);
			plateUI.setBackgroundIcon(item.wellIdx, wellBgImg, String.format("%c%s", 'R', String.valueOf(item.sequenceIdx)), true);
		}

		// disable well select for all well
		for(int i = 0;i<PlateUI.plateTotal;i++){
			if(!IdxCollect.contains(i)) {
				plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), false);
			}
    	}
    }

    private void resetPlateUIBackground() {
    	Image wellEmptyBgImg = WellTypeDesc.EMPTY_WELL.image();

    	for(int i = 0;i<PlateUI.plateTotal;i++){
			plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), true);
		}

		//
		plateUI.cancelSelection();
		plateUI.deleteAll();
    }
    
    private void autoSelectWellforPreSettingAssay(List<SelectedItem> items) {
    	if(PreSettingAssaySamples!=null) {
    		for(SelectedItem item : items) {
	    		for(AssaySample sample : PreSettingAssaySamples) {
	    			if(sample.getAssayWells().size()>1) {
	    			
		    			Boolean flag = false;
		    			
		    			// check the sample group
		    			for(AssayWell well : sample.getAssayWells()) {
		    				if(item.wellIdx==well.getWellIdx()) {
		    					flag = true;
		    					break;
		    				}
		    			}
		    			
		    			// Auto Select
		    			if(flag) {
		    				
		    				List<SelectedItem> autoSelectItems = new ArrayList<SelectedItem>();
		    				
		    				// set repeat number for PlateUI
		    				plateUI.setSelectionRepeatNumber(sample.getAssayWells().size());
		    				cb_Renumber.setValue(sample.getAssayWells().size());
		    				
		    				//
		    				for(AssayWell well : sample.getAssayWells()) {
		    					if(plateUI.getInsertedItemByWellIdx(well.getWellIdx())==null) {
		    						plateUI.insertAndBindSize(well.getWellIdx(), WellTypeGroupEventProcess());
		    						autoSelectItems.add(plateUI.getInsertedItemByWellIdx(well.getWellIdx()));
		    					}
		    				}
		    				
		    				// 
		    				sampleMemoTable_add(autoSelectItems);
		    				
		    				break;
		    			}
	    			}
	    		}
    		}
    	}
    }
    
    private void autoDeleteWellforPreSettingAssay(List<SelectedItem> items) {
    	if(PreSettingAssaySamples!=null) {
    		for(SelectedItem item : items) {
    			for(AssaySample sample : PreSettingAssaySamples) {
	    			if(sample.getAssayWells().size()>1) {
	    			
		    			Boolean flag = false;
		    			
		    			// check the sample group
		    			for(AssayWell well : sample.getAssayWells()) {
		    				if(item.wellIdx==well.getWellIdx()) {
		    					flag = true;
		    					break;
		    				}
		    			}
		    			
		    			// Auto Select
		    			if(flag) {
		    				
		    				List<SelectedItem> autoDeleteItems = new ArrayList<SelectedItem>();
		    				for(AssayWell well : sample.getAssayWells()) {
		    					if(plateUI.getInsertedItemByWellIdx(well.getWellIdx())!=null) {
		    						autoDeleteItems.add(plateUI.getInsertedItemByWellIdx(well.getWellIdx()));
		    					}
		    				}
		    				
		    				// 
		    				sampleMemoTable_clean(autoDeleteItems);
		    				
		    				//
		    				for(SelectedItem del_item : autoDeleteItems)
		    					plateUI.deleteByWellIdx(del_item.wellIdx);
		    				
		    				break;
		    			}
	    			}
	    		}
    		}
    	}
    }

    //
    private void updateControlBtnCount(int num) {    
    	if(UI_StartType==ELicense.RUO) {
		    toolbarController.setBtnCountText(btntg_negctrl, true, num);
		    remainNumofControlWell = num;
		    System.out.println("Update Control Count :" + remainNumofControlWell);
    	}
    }

    private void updateStandardBtnCount(int num) {
    	if(UI_StartType==ELicense.RUO) {
	    	toolbarController.setBtnCountText(this.btntg_posctrl, true, num);
		    remainNumberofStandardWell = num;
		    System.out.println("Update Standard Count :" + remainNumberofStandardWell);
    	}
    }
    
    private void selectAddItem_Filter(Boolean limit_flag) {
    	
    	Set<Integer> ctrl_col = new HashSet<Integer>();
    	Set<Integer> std_col = new HashSet<Integer>();
    	
    	if((numControlWell!=-1) || (numStandardWell!=-1)) {
    		if((!limit_flag) || (Group_WellType.getSelectedToggle()==btntg_negctrl)) {
	    		if(plateUI.getInsertedItemByType(WellTypeDesc.CONTROL_WELL.type())!=null) {
		    		for(SelectedItem item : plateUI.getInsertedItemByType(WellTypeDesc.CONTROL_WELL.type())) {
		    			ctrl_col.add(item.sequenceIdx);
		    		}
		    		if(!ctrl_col.isEmpty()) {
			    		int max_squenceidx = Collections.max(ctrl_col);
			    		int maxSquenxe_num = 0;
			    		for(SelectedItem item : plateUI.getInsertedItemByType(WellTypeDesc.CONTROL_WELL.type())) {
			    			if(item.sequenceIdx==max_squenceidx) {
			    				maxSquenxe_num++;
			    			}
			    		}
			    		if(maxSquenxe_num < cb_Renumber.getValue()) {
			    			updateControlBtnCount(numControlWell-ctrl_col.size()+1);
			    		}
			    		else {
			    			updateControlBtnCount(numControlWell-ctrl_col.size());
			    		}
		    		}
	    		}
    		}
    		
    		if((!limit_flag) || (Group_WellType.getSelectedToggle()==btntg_posctrl)) {
	    		if(plateUI.getInsertedItemByType(WellTypeDesc.STANDARD_WELL.type())!=null) {
		    		for(SelectedItem item : plateUI.getInsertedItemByType(WellTypeDesc.STANDARD_WELL.type())) {
		    			std_col.add(item.sequenceIdx);
		    		}
		    		if(!std_col.isEmpty()) {
			    		int max_squenceidx = Collections.max(std_col);
			    		int maxSquenxe_num = 0;
			    		for(SelectedItem item : plateUI.getInsertedItemByType(WellTypeDesc.STANDARD_WELL.type())) {
			    			if(item.sequenceIdx==max_squenceidx) {
			    				maxSquenxe_num++;
			    			}
			    		}
			    		if(maxSquenxe_num<cb_Renumber.getValue()) {
			    			updateStandardBtnCount(numStandardWell-std_col.size()+1);
			    		}
			    		else {
			    			updateStandardBtnCount(numStandardWell-std_col.size());
			    		}
		    		}
	    		}
    		}
    	}
    }

	private void selectDeleteItem_Filter(List<SelectedItem> items) {
	
		List<SelectedItem> remain_items = new ArrayList<SelectedItem>();
		Set<Integer> std_set = new HashSet<Integer>();
		Set<Integer> ctrl_set = new HashSet<Integer>();
		
		// the list for remain item of plateUI
		for(SelectedItem item : plateUI.getInsertedItemByWellSequence()) {
			if(item!=null) {
				if(!items.contains(item)) {
					System.out.println("well idx : " + item.wellIdx + ",sequence type + idx : " + item.type + " "+ item.sequenceIdx);
					remain_items.add(item);
				}
			}
		}
		
		// calculate
		if(!remain_items.isEmpty()) {
			for(SelectedItem item : remain_items) {
				if(item.type==WellTypeDesc.STANDARD_WELL.type()) {
					std_set.add(item.sequenceIdx);
				}
				else if(item.type==WellTypeDesc.CONTROL_WELL.type()) {
					ctrl_set.add(item.sequenceIdx);
				}
			}
			System.out.println("Standard count : " + std_set.size() + " ,Control count : " + ctrl_set.size());
		}
		
		//
		if(!std_set.isEmpty()) {
			int max_squenceidx = Collections.max(std_set);
			int maxSquenxe_num = 0;
			for(SelectedItem item : remain_items) {
				if((item.type==WellTypeDesc.STANDARD_WELL.type()) && (item.sequenceIdx==max_squenceidx)) {
					maxSquenxe_num++;
				}
			}
			if(maxSquenxe_num < cb_Renumber.getValue()) {
				updateStandardBtnCount(numStandardWell-std_set.size()+1);
			}
			else {
				updateStandardBtnCount(numStandardWell-std_set.size());
			}
		}
		else
			updateStandardBtnCount(numStandardWell);
		
		if(!ctrl_set.isEmpty()) {
			int max_squenceidx = Collections.max(ctrl_set);
			int maxSquenxe_num = 0;
			for(SelectedItem item : remain_items) {
				if((item.type==WellTypeDesc.CONTROL_WELL.type()) && (item.sequenceIdx==max_squenceidx)) {
					maxSquenxe_num++;
				}
			}
			if(maxSquenxe_num < cb_Renumber.getValue()) {
				updateControlBtnCount(numControlWell-ctrl_set.size()+1);
			}
			else {
				updateControlBtnCount(numControlWell-ctrl_set.size());
			}
		}
		else
			updateControlBtnCount(numControlWell);
	}
    
    // Public Function
    public void setPreSettingInfo(EProtocolType type, String RawAssayID, String ProtocolID) {

    	//
    	pageWorkState = WorkStatus.ApplyProtocol;
    	
    	// initial the page item
    	ctrlBarFunctionReset();
    	if(plateUI.getInsertedItemByWellSequence()!=null) {
    		plateUI.deleteAll();
    	}
    	
    	// Set Edit Flag
    	EdittingFlag = true;

		//
		ProtocolAbstract protocol_abs = server.findAbstractProtocolByID(ProtocolID);
		updatelistProtocolsandSelect(type, null, null, null, protocol_abs);

    	// Read RawAssay Information
    	setRawAssayInfo(RawAssayID);

    	// wait 100 msec and change page
    	Observable.timer(100, TimeUnit.MILLISECONDS)  //TODO?
		.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			if(type==EProtocolType.QUALITATIVE)
				UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUO_QUALITATIVE, null);
			else if(type==EProtocolType.QUANTITATIVE)
				UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUO_QUANTITATIVE, null);
		});
    }

	@Override
	public void onSelected() {		
		super.onSelected();
				
		//TODO
		if(!EdittingFlag) getlistProtocols(null,null,null);
		
		SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
		List<SelectedItem> items = Arrays.asList(data);			
		items = items.stream().filter(item->(item!=null)).collect(Collectors.toList()); // filter out null items
		if (0==items.size()) {
			updateSampleCancerList();
		}
	}
	
	@Override
	public void onCreated() {
		super.onCreated();
		
		WorkspaceID wsId = this.getWorkspaceId();
		if((wsId==WorkspaceID.MD_QUALITATIVE)||(wsId==WorkspaceID.MD_QUANTITATIVE)) 
			UI_StartType = ELicense.MD;
		else if((wsId==WorkspaceID.RUO_QUALITATIVE)||(wsId==WorkspaceID.RUO_QUANTITATIVE)) 
			UI_StartType = ELicense.RUO;
		
		plateFuncBlockController.modeSelect(wsId);
		UI_TextLanguage_init();
		
		if(UI_StartType==ELicense.RUO) {
    		if(!platePane.isDisable()) {
    			platePane.setDisable(true);
    		}
    	}
		
		//#360 -  dilution for RUO/MD quantitative
		if (WorkspaceID.RUO_QUANTITATIVE==wsId||WorkspaceID.MD_QUANTITATIVE==wsId) {
			this.sampleMemoTableController.setDilutionColumnVisible(true);
		} else {
			this.sampleMemoTableController.setDilutionColumnVisible(false);			
		}
	}
	

}
