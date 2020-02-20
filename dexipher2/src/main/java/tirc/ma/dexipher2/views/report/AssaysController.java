package tirc.ma.dexipher2.views.report;

import java.io.File;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.controlsfx.control.PropertySheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import com.jfoenix.controls.JFXPopup.PopupHPosition;
import com.jfoenix.controls.JFXPopup.PopupVPosition;
import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import tirc.authority.DataObject;
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.CustomDataProperty;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUIEventListener;
import tirc.ma.dexipher2.components.plate.PlateUITypeInfo;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.SelectionMode;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.AssayIO;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.KitAppFinder;
import tirc.ma.dexipher2.views.ObjectPermissionController;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.WellDetailController;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.assay.IAssayApplyOper;
import tirc.ma.dexipher2.views.report.Assays_applyprotocolController.ApplyProtocolData;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.reader.Plate96Info;
import tirc.tool.rdbasst.ObjectConverter;

public class AssaysController extends WorkspaceController {

	public static String FXML_PATH = "fxml/report/Assays.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(AssaysController.class);
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	// the data as an observable list of Assay Record
	//private ObservableList<AssayHistoryRecord> AssayRecord = FXCollections.observableArrayList();

    private ObservableList<String> Type_list = FXCollections.observableArrayList();
    private ObservableList<String> Owner_list = FXCollections.observableArrayList();
    private ObservableList<String> Group_list = FXCollections.observableArrayList();
    
	private PlateUI plateUI;
	private AnchorPane plate;


	private WellTypeDesc[] wellTypeList = {
		WellTypeDesc.GENERIC_WELL,
		WellTypeDesc.SAMPLE_WELL,
		WellTypeDesc.STANDARD_WELL,
		WellTypeDesc.CONTROL_WELL,
		WellTypeDesc.POSTIVE_CONTROL_WELL,
		WellTypeDesc.NEGATIVE_CONTROL_WELL,
		WellTypeDesc.RAW_WELL,
	};

	//#562 - History畫面中, Assay Type Filter 只需包含 RAW,  Qualitative, Quantitative
	private enum EAssayTypeOptions {
		ALL ("common.select_type"),
		RAW ("assay_type.raw"),
		QUALITATIVE ("assay_type.qualitative"),
		QUANTITATIVE ("assay_type.quantitative");
		
		private String key;
		
		EAssayTypeOptions(String key) {
			this.key = key;
		}
		
	}
	

    @FXML
    private AnchorPane ahpane_root;

    @FXML
    private AnchorPane ahpane_left;

    @FXML
    private Button btn_search;

	@FXML
    private Button btn_reset;
	
    @FXML
    private GridPane gd_left;
    
    @FXML
    private GridPane gp_totalselect;

    @FXML
    private Label lb_date;

    @FXML
    private TextField tf_AssayName;

    @FXML
    private DatePicker dp_datefrom;

    @FXML
    private DatePicker dp_dateto;

    @FXML
    private TextField tf_sampledesc;

    @FXML
    private ChoiceBox<String> cb_type;

    @FXML
    private ChoiceBox<String> cb_owner;

    @FXML
    private ChoiceBox<String> cb_group;

    @FXML
    private GridPane gd_righttotal;

    @FXML
    private GridPane gd_rightup;

    @FXML
    private GridPane gd_assayinfo;

    @FXML
    private VBox vb_ctrlbtn;

    @FXML
    private Button btn_permission;

    @FXML
    private Button btn_export;

    @FXML
    private Button btn_continuerun;

    @FXML
    private Button btn_import;

    @FXML
    private Button btn_applyprotocol;

    @FXML
    private Button btn_report;

    @FXML
    private Button btn_rawdata;

    @FXML
    private Button btn_more;
    
    @FXML
    private StackPane plateRootPane;
    
    @FXML
    private TitledPane assayInfoPane;
    
    @FXML
    private HBox legendPane;
    
    @FXML
    private TitledPane filterPane;
    
    @FXML 
    private ScrollPane propertyScrollPane;
    
    @FXML 
    private PropertySheet assayInfoPropertySheet;
    
    @FXML
    private Label lbNoDisc;
    
    @FXML
    private Label lbCompleted;
 
    @FXML
    private Label lbSelected;
        
    @FXML
    private StackPane tablePane;
    
    private JFXPopup popup;
    private VBox vb_popupbtn;
    
    private List<Button> buttonList = new ArrayList<>();
    private HashMap<Integer, AssayWell> assayWellTable = new HashMap<>();

    private IntegerProperty tableItemUpdateReq = new SimpleIntegerProperty();    
    private CustomDataProperty assayInfoProperty = new CustomDataProperty();

    //#362 - scope setting for protocol 
    //private Protocol curProtocol;
    
    //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    private AssayHistoryTableController assayTableController;
    
    private Assay curAssay; 
    private AssayAbstract curAbsAssay;
    
    /*
    private void setCurAssay(Assay assay) {
    	this.curAssay = assay;
    }
    */
    
	@FXML
	private void initialize() {
		logger.debug("AssaysController initialize");
				
		//
		UI_SearchBar_init();

		//
		UI_Plate_init();

		//
		UI_TableSetting();

		//
		UI_TextLanguage_init();

		//
		UI_Function_Select();

		//
		registTableSelectEvent();
		registSearchBtn();
		registResetBtn();

		registContiRunBtn();
		registImportBtn();
		registExportBtn();
		registApplyProtocolBtn();
		registPermissionBtn();
		registRawDataBtn();
		registReportBtn();
		
		init_popupMenu();		
		buttonAutoLayout();
		registerAction_moreBtn();
		
		registerAction_plate();
		
		setCtrlButtonsDisable(true);

		// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_AssayName, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_sampledesc, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_datefrom, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_dateto, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    	
    	// 註冊一個客制化read-only editor 
    	assayInfoPropertySheet.setPropertyEditorFactory(item->{
    		return new CustomDataProperty.ReadOnlyEditor();
    	});  
    	updateAssayInformation(null);
    	
	}
	
	private void setCtrlButtonsDisable(boolean disable) {
		btn_continuerun.setDisable(disable);
		btn_applyprotocol.setDisable(disable);
		btn_rawdata.setDisable(disable);
		btn_export.setDisable(disable);
		btn_report.setDisable(disable);
		btn_permission.setDisable(disable);
		
	}
	
	private void registerAction_plate() {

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
				
				SelectedItem item = items.get(0);

				AssayWell well = assayWellTable.get(item.wellIdx);				
				EAssayWellStatus wellStatus = well.getStatus();
				
				if (null != well && wellStatus.getHasPic()) {
					showWellDetailDialog(well);					
				}				
			}

    	});	
    }

	private void showWellDetailDialog(AssayWell well) {
		WellDetailController wellDetailController = WellDetailController.create();

		wellDetailController.reset();

		int wellIdx = well.getWellIdx();
		
		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		wellDetailController.setWellData(curAssay, well);

		ChildWindow childWindow = new ChildWindow(this);
		
		//#413- [CR20190417-1.3.2] 移除 顯示Bead 資訊的Version 列欄位
		String desc = String.format("%s", Plate96Info.Index2Name(wellIdx));
		childWindow.getTitleLabel().setText(I18N.get("well_detail.title", desc));


		childWindow.setContent(wellDetailController);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.WIDTH_HEIGHT_RATIO, 1.55);

		addChildWindow(childWindow);

	}

	private void registerAction_moreBtn() {
		JavaFxObservable.actionEventsOf(btn_more)
    	.doOnNext(ae->{
    		vb_popupbtn.getChildren().get(0).requestFocus();
    		popup.show(btn_more,  
    				PopupVPosition.TOP,
                    PopupHPosition.RIGHT,
                    -30,
                    15);    		
    	})
    	.subscribe();
	}

	private void init_popupMenu() {
		popup = new JFXPopup();
		StackPane pane = new StackPane();	
		pane.setPrefWidth(130);
		vb_popupbtn = new VBox();
		pane.getChildren().add(vb_popupbtn);
		vb_popupbtn.setSpacing(5);
		StackPane.setMargin(vb_popupbtn, new Insets(5));
		popup.setPopupContent(pane);
		pane.getStyleClass().add("popup-dialog");
	}

	private void buttonAutoLayout() {
		JavaFxObservable.valuesOf(assayInfoPane.heightProperty())
		.subscribe(v->{
			double btnHeight = 32;
			double paneHeight = assayInfoPane.getHeight();
			int btnNum = (int) (paneHeight/(btnHeight+5));			
			
			vb_ctrlbtn.getChildren().clear();
			vb_popupbtn.getChildren().clear();
			
			if (btnNum>=buttonList.size()) {
				vb_ctrlbtn.getChildren().addAll(buttonList);
				return;				
			}
			
			for (int i=0; i<buttonList.size(); i++) {
				Button btn = buttonList.get(i);
				btn.setPrefHeight(btnHeight);
				if (i<btnNum-1) {					 
					vb_ctrlbtn.getChildren().add(btn);
				} else {
					vb_popupbtn.getChildren().add(btn);
				}
			}
			
			btn_more.setPrefHeight(btnHeight);
			vb_ctrlbtn.getChildren().add(btn_more);
			
			//as default focus object
			Button dummybtn = new Button("");
			dummybtn.setMaxSize(0, 0);
			dummybtn.setMinSize(0, 0);
			dummybtn.setPrefSize(0, 0);
			vb_popupbtn.getChildren().add(0,dummybtn);						
		});
		
	}

	private void UI_TextLanguage_init() {

		// I18N Setting
    	btn_search.textProperty().bind(I18N.createStringBinding("assays.search_btn"));
    	btn_reset.textProperty().bind(I18N.createStringBinding("assays.reset_btn"));
    	//#541 - [History] 搜尋功能 ”(Begin Date窗格) To (End Date窗格)” 改成 ”Date: (From窗格) (To窗格)”
    	lb_date.textProperty().bind(I18N.createStringBinding("assays.date_label"));
    	
        btn_continuerun.textProperty().bind(I18N.createStringBinding("assays.continue_run_btn"));
        btn_import.textProperty().bind(I18N.createStringBinding("assays.import_btn"));
        btn_export.textProperty().bind(I18N.createStringBinding("assays.export_btn"));
        btn_applyprotocol.textProperty().bind(I18N.createStringBinding("assays.apply_protocol_btn"));
        btn_permission.textProperty().bind(I18N.createStringBinding("assays.permission_btn"));
        btn_rawdata.textProperty().bind(I18N.createStringBinding("assays.raw_data_btn"));
        btn_report.textProperty().bind(I18N.createStringBinding("assays.report_btn"));

        tf_AssayName.promptTextProperty().bind(I18N.createStringBinding("assays.filter_assay_name_textfield"));
    	dp_datefrom.promptTextProperty().bind(I18N.createStringBinding("assays.filter_date_from_textfield"));
    	dp_dateto.promptTextProperty().bind(I18N.createStringBinding("assays.filter_date_to_textfield"));
    	tf_sampledesc.promptTextProperty().bind(I18N.createStringBinding("assays.filter_sample_description_textfield"));
   
	    lbNoDisc.textProperty().bind(I18N.createStringBinding("plate.legend.no_disc"));  //#393: 多國語言修正	    
	    lbCompleted.textProperty().bind(I18N.createStringBinding("plate.legend.completed"));  //#393: 多國語言修正
	    lbSelected.textProperty().bind(I18N.createStringBinding("plate.legend.selected"));  //#393: 多國語言修正
	    assayInfoPane.textProperty().bind(I18N.createStringBinding("assays.assay_information_border")); //#393: 多國語言修正
	    btn_more.textProperty().bind(I18N.createStringBinding("assays.more_btn")); //#393: 多國語言修正
	}
    
	//#393: 多國語言修正
	private enum AssayInfoCacheEnum {
		E_ASSAY_NAME,
		E_SAMPLE_NUM,
		E_PROTOCOL_NAME,
		E_OWNER_NAME,
		E_GROUP_NAME,
		E_STATUS
	}
	//#393: 多國語言修正
	private HashMap<AssayInfoCacheEnum, String> assayInfoCacheMap = new HashMap<>();
	
	//#393: 多國語言修正
    private void updateAssayInformationFromCache() {

		String assayName = assayInfoCacheMap.get(AssayInfoCacheEnum.E_ASSAY_NAME);
		String szSampleNum = assayInfoCacheMap.get(AssayInfoCacheEnum.E_SAMPLE_NUM);
		String protocolName = assayInfoCacheMap.get(AssayInfoCacheEnum.E_PROTOCOL_NAME);
		String ownerName = assayInfoCacheMap.get(AssayInfoCacheEnum.E_OWNER_NAME);
		String groupName = assayInfoCacheMap.get(AssayInfoCacheEnum.E_GROUP_NAME);
		String status = assayInfoCacheMap.get(AssayInfoCacheEnum.E_STATUS);

       	this.assayInfoProperty.clear();
       	assayInfoProperty.put(I18N.get("assays.assay_name_label"), assayName);
       	assayInfoProperty.put(I18N.get("assays.sample_wells_label"), szSampleNum);
       	assayInfoProperty.put(I18N.get("assays.assay_protocol_label"), protocolName);
       	assayInfoProperty.put(I18N.get("assays.assay_owner_label"), ownerName);
       	assayInfoProperty.put(I18N.get("assays.assay_group_label"), groupName);
       	assayInfoProperty.put(I18N.get("assays.assay_status_label"), status);

       	assayInfoPropertySheet.getItems().setAll(this.assayInfoProperty.getItems());
       	
    }
	
    private void updateAssayInformation(AssayHistoryRecord item) {
    	    	
    	String assayName = (null==item)?"":item.getAssayName();
    	String szSampleNum = (null==item)?"":String.valueOf(item.getSampleNumber());
    	String protocolName = (null==item)?"":item.getProtocolName();
    	String ownerName = (null==item)?"":item.getOwner();
    	String groupName = (null==item)?"":item.getGroup();
    	String status = (null==item)?"": item.getAssayStatus().name();
    	
    	//#393: 多國語言修正
    	//暫存結果，更新語系時，可用此刷新畫面
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_ASSAY_NAME, assayName);
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_SAMPLE_NUM, szSampleNum);
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_PROTOCOL_NAME, protocolName);
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_OWNER_NAME, ownerName);
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_GROUP_NAME, groupName);
    	assayInfoCacheMap.put(AssayInfoCacheEnum.E_STATUS, status);

       	this.assayInfoProperty.clear();
       	assayInfoProperty.put(I18N.get("assays.assay_name_label"), assayName);
       	assayInfoProperty.put(I18N.get("assays.sample_wells_label"), szSampleNum);
       	assayInfoProperty.put(I18N.get("assays.assay_protocol_label"), protocolName);
       	assayInfoProperty.put(I18N.get("assays.assay_owner_label"), ownerName);
       	assayInfoProperty.put(I18N.get("assays.assay_group_label"), groupName);
       	assayInfoProperty.put(I18N.get("assays.assay_status_label"), status);

       	assayInfoPropertySheet.getItems().setAll(this.assayInfoProperty.getItems());
       	
    }
    
	private void UI_Function_Select() {
		
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_Run)) {
    		buttonList.add(btn_continuerun);
    	}

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_ApplyProtocol)) {
    		buttonList.add(btn_applyprotocol);
    	}
    	
    	//
    	buttonList.add(btn_rawdata);

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_Report)) {
    		buttonList.add(btn_report);
    	}

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_Permission)) {
    		buttonList.add(btn_permission);
    	}

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_Import)) {
    		buttonList.add(btn_import);
    	}

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_Report_Export)) {
    		buttonList.add(btn_export);
    	}

    	vb_ctrlbtn.getChildren().clear();
    	vb_ctrlbtn.getChildren().addAll(buttonList);
	}

	private void UI_SearchBar_init() {
		
		filterPane.textProperty().bind(I18N.createStringBinding("assays.filter_border"));

    	//
    	tf_AssayName.getStyleClass().add("input-check");
    	tf_AssayName.pseudoClassStateChanged(errorCss, false);
    	tf_sampledesc.getStyleClass().add("input-check");
    	tf_sampledesc.pseudoClassStateChanged(errorCss, false);
    	
    	//
    	dp_datefrom.getStyleClass().add("input-check");
    	dp_datefrom.pseudoClassStateChanged(errorCss, false);
    	dp_dateto.getStyleClass().add("input-check");
    	dp_dateto.pseudoClassStateChanged(errorCss, false);
    	
    	dp_datefrom.setConverter(new StringConverter<LocalDate>() {
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
    		@Override 
    	     public String toString(LocalDate date) {
    	         if (date != null) {
    	             return formatter.format(date);
    	         } else {
    	             return "";
    	         }
    	     }

    	     @Override 
    	     public LocalDate fromString(String string) {
    	         if (string != null && !string.isEmpty()) {
    	             return LocalDate.parse(string, formatter);
    	         } else {
    	             return null;
    	         }
    	     }
    	});
    	
    	dp_dateto.setConverter(new StringConverter<LocalDate>() {
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
    		@Override 
    	     public String toString(LocalDate date) {
    	         if (date != null) {
    	             return formatter.format(date);
    	         } else {
    	             return "";
    	         }
    	     }

    	     @Override 
    	     public LocalDate fromString(String string) {
    	         if (string != null && !string.isEmpty()) {
    	             return LocalDate.parse(string, formatter);
    	         } else {
    	             return null;
    	         }
    	     }
    	});
    	
    	//
    	cb_type.setItems(Type_list);
    	cb_owner.setItems(Owner_list);
    	cb_group.setItems(Group_list);

    	//
    	initialTypeBox();
	}

	private void UI_Plate_init() {

		plate = initPlateUI();
		plate.getStyleClass().add("plate");
		
		plateRootPane.getChildren().add(plate);

		plateRootPane.widthProperty().addListener(
			    (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
			    	calculatePlateSize();
			});

		plateRootPane.heightProperty().addListener(
			    (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
			    	calculatePlateSize();
			    });

	}
	
	private void calculatePlateSize() {
    	double plateWidth = plateRootPane.getWidth();
    	double plateHeight = plateRootPane.getWidth() / (1.44);
    	if (plateHeight > plateRootPane.getHeight()) {
    		plateWidth = plateRootPane.getHeight() * 1.44;
    	}
    	
    	plate.setMaxSize(plateWidth, plateHeight);
    	
    	//System.out.println("plate widith:"+plateWidth+", height:"+plateHeight);		
    	
    	double ty = (plateRootPane.getHeight()-plateHeight)/2;
    	if (ty < 0) ty = 0;
    	legendPane.setTranslateY(ty);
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

    	return plate;
    }

    private void UI_TableSetting() {
    	
    	assayTableController = UICoordinator.createFXController(AssayHistoryTableController.FXML_PATH);
    	
    	tablePane.getChildren().add(assayTableController.getRootPane());
    	
    }

	//
    private void initialTypeBox() {
    	
    	if(!Type_list.isEmpty())
    		Type_list.clear();
    	/*
    	//
    	Type_list.add(I18N.get("common.select_type")); //#393: 多國語言修正
 
    	//#539 - History - Type下拉選單中的”Raw Data(V5/V8)”選項隱藏或移除
    	Type_list.add(AssayConvUtil.getAnalyzerTypeName(EAnalyzerType.RAW_ASSAY));
    	Type_list.add(AssayConvUtil.getAnalyzerTypeName(EAnalyzerType.QUALITATIVE_PROTOCOL));
    	Type_list.add(AssayConvUtil.getAnalyzerTypeName(EAnalyzerType.QUANTITATIVE_PROTOCOL));
    	Type_list.add(AssayConvUtil.getAnalyzerTypeName(EAnalyzerType.QUALITATIVE_KIT));
    	Type_list.add(AssayConvUtil.getAnalyzerTypeName(EAnalyzerType.QUANTITATIVE_KIT));
    	
    	//
    	*/
    	
    	// #562 - History畫面中, Assay Type Filter 只需包含 RAW,  Qualitative, Quantitative
    	EAssayTypeOptions[] options = EAssayTypeOptions.values();
    	for (int i=0; i<options.length; i++) {
    		Type_list.add(I18N.get(options[i].key));
    	}
    	
    	
    	cb_type.setValue(Type_list.get(0));
    }

    private void initialOwnerBox() {
    	if(!Owner_list.isEmpty())
    		Owner_list.clear();

    	Owner_list.add(I18N.get("common.select_owner")); //#393: 多國語言修正

    	Observable.fromIterable(server.findAllUsers())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			Owner_list.add(user.getAccount());
		});

    	cb_owner.setValue(Owner_list.get(0));
    }

    private void initialGroupBox() {
    	if(!Group_list.isEmpty())
    		Group_list.clear();

    	Group_list.add(I18N.get("common.select_group"));  //#393: 多國語言修正
    	
    	Observable.fromIterable(server.findUsedDataGroups())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(group->{
			Group_list.add(group);
		});

    	cb_group.setValue(Group_list.get(0));
    }
    
    private void updateAssayButtonsState(AssayHistoryRecord item) {
		setCtrlButtonsDisable(true);
		
		//#599 - 未Confirm的定性定量Assay在修改group後會發生錯誤
		if (EAssayStatus.FINISHED==item.getAssayStatus()) {
			btn_permission.setDisable(false);
		}
		
		//#544 - History Assay狀態為"Edit_Complete"時，”Data”改為不可點擊(目前為點進去頁面空白)
		if (EAssayStatus.EDIT_COMPLETED!=item.getAssayStatus()) {
			btn_rawdata.setDisable(false);			
		}
		
		// run button is enabled when assay type is raw.
		if (item.getAnalyzerType()==EAnalyzerType.RAW_ASSAY) { 
    		btn_continuerun.setDisable(false);
		}
		
		// apply/export button is enabled when assay type is raw and assay status is finished.
		if(item.getAnalyzerType()==EAnalyzerType.RAW_ASSAY && item.getAssayStatus()==EAssayStatus.FINISHED) {
			btn_applyprotocol.setDisable(false);
			this.btn_export.setDisable(false);
		}
		
		if (EAnalyzerType.QUALITATIVE_KIT==item.getAnalyzerType()||
			EAnalyzerType.QUANTITATIVE_KIT==item.getAnalyzerType()||
			// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO App
			EAnalyzerType.QUANTITATIVE_PROTOCOL==item.getAnalyzerType() || 
			EAnalyzerType.QUALITATIVE_PROTOCOL==item.getAnalyzerType() ) {
			if (EAssayStatus.FINISHED==item.getAssayStatus()) {
				
				this.btn_report.setDisable(false);
				
				// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO App				
				switch (item.getAnalyzerType()) {
				case QUANTITATIVE_PROTOCOL:
					String qn_app_path = StringUtils.defaultIfBlank(DeXipherSettings.getInstance().getDexipher_ruo_quantitative_app(),"");
					if (qn_app_path.isEmpty()) this.btn_report.setDisable(true);
					break;
				case QUALITATIVE_PROTOCOL:
					String ql_app_path = StringUtils.defaultIfBlank(DeXipherSettings.getInstance().getDexipher_ruo_qualitative_app(),"");
					if (ql_app_path.isEmpty()) this.btn_report.setDisable(true);					
					break;
				}				
			}
		}  
		
		
		
		//#364 - v6/v7 coexistence
		if (item.getAnalyzerType()==EAnalyzerType.RAW_ASSAY_MIX) { 
    		btn_continuerun.setDisable(false);
		}
		if(item.getAnalyzerType()==EAnalyzerType.RAW_ASSAY_MIX && item.getAssayStatus()==EAssayStatus.FINISHED) {
			this.btn_export.setDisable(false);
		}
		
		
    }
	
    /**
     * 根據assay內容，更新plate元件
     * @param assay 
     */
    private void updatePlateUI(Assay assay) {
    	
		assayWellTable.clear();

		//int numberwell = 0;
		List<SelectedItem> items = null;
		List<AssaySample> samples = assay.getAssaySamples();
		if(null != samples) {
			//numberwell = samples.size();
			items = AssayConvUtil.assaySample2SelectedItem(samples); 
			//tb_DataList.getSelectionModel().getSelectedItem().setSelectedWellNumber(numberwell);
							
			for (AssaySample sample: samples) {					
				for (AssayWell well: sample.getAssayWells()) {
					//logger.debug("***well{} status:{}", well.getWellIdx(), well.getStatus());
					assayWellTable.put(well.getWellIdx(), well);						
				}
			}
		}

		// reload the plate UI            
		plateUI.reloadSelectedItem(items);
	
		// render well status
		this.assayWellTable.forEach((key,well)->{
			EAssayWellStatus status = well.getStatus();
			if (EAssayWellStatus.PREPARE != status) {
				if (status.getHasPic()) {
					plateUI.setSuperFront(well.getWellIdx(), WellTypeDesc.SCANNED_WELL.image());
				} else {
					plateUI.setSuperFront(well.getWellIdx(), WellTypeDesc.FAILED_WELL.image());
				}
			}
		});   
    }
    
	private Observable<?> refreshSelectedAssayRx(AssayHistoryRecord item) {
			return Observable.just(1)
				.observeOn(Schedulers.io())
				// 從server取回最新的摘要資訊
				.doOnNext(n->{
					ServerSettings serverSetting = server.getServerSetting();
					this.curAbsAssay = null;
					this.curAssay = null;
					this.curAbsAssay = server.findAbstractAssayById(item.getAssayID());
					this.curAssay = server.findAssayResult(item.getAssayID(),-1, serverSetting.getLowBeadCount());
				})
				.observeOn(JavaFxScheduler.platform())
				.doOnNext(n->{
					// 用最新的摘要資訊更新表格物件
					updateAssayHistoryRecord(item, this.curAbsAssay);
					// 刷新表格，更新狀態圖示
					// #468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
					assayTableController.refresh();
					// 更新按鈕的狀態
					updateAssayButtonsState(item);
					// 更新資訊視窗
					updateAssayInformation(item);					
					//更新plate元件
	    	    	updatePlateUI(this.curAssay);
				});
	}
    
    /**
     * register handler for table item selected & updated event
     */
    private void registTableSelectEvent() {

    	Observable.merge(
    			JavaFxObservable.valuesOf(tableItemUpdateReq),
    			assayTableController.rxItemSelected())  //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納   	
    	// 取得目前選擇的表格項目
    	.map(n->Optional.ofNullable(assayTableController.getSelectedValue())) //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.filter(optional->optional.isPresent())
    	.map(optional->optional.get())    	
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.flatMap(this::refreshSelectedAssayRx)   	
    	.doOnError(e->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		
    		DialogUtil.showErrorDialog(
    				I18N.get("dialog.title.error"),
    				null, 
    				I18N.get("dialog.content.assay_modified"), 
    				e);
    		
    		logger.error("failed to refresh the selected assay", e);
    				    		
    		assayTableController.clearSelection(); //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納    		
    		clearAssayHistoryTableSelection();
			
    	})    	
    	.retry()    	
    	.doOnNext(ae->UICoordinator.getInstance().hideWaitingMasker())    	
    	.subscribe();
       
    }

    private void registSearchBtn() {
    	JavaFxObservable.actionEventsOf(btn_search)
    	.flatMap(ae->getAssayAbstracts()
    			.doOnSubscribe(d->UICoordinator.getInstance().showWaitingMasker(null, -1))
    			.doFinally(()->{
    				UICoordinator.getInstance().hideWaitingMasker();
    			}))
		.observeOn(JavaFxScheduler.platform())
    	//#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.doOnNext(assayAbstract->{

    		if (assayAbstract instanceof AssayAbstractEnd) {
    			//#367 - Report搜尋assay時，保留上次的排序規則
    			assayTableController.applyOrigSortingRule();
    		} else {
    			// #538 - History - "Kit MeteData"的檔案類型隱藏
    			if (EAnalyzerType.LAYOUT_KIT != assayAbstract.getAnalyzerType()) {
	    			AssayHistoryRecord data = new AssayHistoryRecord();    			
	    			updateAssayHistoryRecord(data, assayAbstract);
	    			assayTableController.add(data);
    			}
    		}
    	})
    	.doOnError(ex->{    		
        	DeXipherUtil.logAndShowErrorDialog(logger,null,ex);
    	})
    	.retry()
    	.subscribe();
    }

    private void registResetBtn() {
    	JavaFxObservable.actionEventsOf(btn_reset)
    	.doOnNext((ae)->{
    		tf_AssayName.setText("");
    		tf_sampledesc.setText("");
    		
    		dp_datefrom.setValue(null);
    		dp_dateto.setValue(null);

    		cb_type.setValue(cb_type.getItems().get(0));
    		cb_owner.setValue(cb_owner.getItems().get(0));
    		cb_group.setValue(cb_group.getItems().get(0));
		})
		.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }
    
    private void hidePopupMenu() {
    	if (popup.isShowing()) {
    		popup.hide();
    	}
    }
    
    private void registContiRunBtn() {
    	JavaFxObservable.actionEventsOf(btn_continuerun)
    	.doOnNext(ae->hidePopupMenu())
    	.filter(ae->{
    		boolean warning = UICoordinator.getInstance().showScanningWarning();
    		return !warning;
    	})
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.map(ae->assayTableController.getSelectedValue()) //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.observeOn(Schedulers.io())
    	.map(record->prepareRunData(curAssay, record))
    	.observeOn(JavaFxScheduler.platform())    	
    	.doOnNext(this::setupRunScanUI)
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger,null,ex);
    	})
    	.retry()
    	.doOnNext(n->UICoordinator.getInstance().hideWaitingMasker())
		.subscribe();
    }
    
    /**
     * 取得最新的assay物件，如果此raw assay是由ruo建立，取得對應的ruo assay
     * @param assay
     * @param record
     * @return
     */
    private Object[] prepareRunData(Assay assay, AssayHistoryRecord record) {
    	
		ECreateType createType = assay.getRawAssay().getCreateType();		
		logger.debug("assay:{} create type:{}", assay.getRawAssay().getAssayName(), createType);
		
		//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
		ServerSettings serverSetting = server.getServerSetting();
		int lowBeadCount = serverSetting.getLowBeadCount();
		
		Assay runAssay = null;
		
	    // 針對CreateType為RUO的Assay，試著嘗試以版號為1的assay，當成顯示的參考
		if (EAnalyzerType.RAW_ASSAY==assay.getAnalyzerType() && null!=createType) {			
			switch (createType) {
			case RUO_QUALITATIVE:
			case RUO_QUANTITATIVE:
			case MD_QUANTITATIVE:  //#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
			case MD_QUALITATIVE:   //#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
				String assayName = assay.getRawAssay().getAssayName();
				List<AssayAbstract> list = server.getAssayAbstracts(assayName, null, null, null, null, null, null);
				for (AssayAbstract absAssay: list) {
					//#559 - 兩個名稱類似的MD Assay排列在一起時，按下resume時有時會顯示跳至另一類似名稱的MD Assay
					if (!assayName.equals(absAssay.getAssayName())) continue;
					
					if (1==absAssay.getAssaySN()) { 
						String ruoAssayId = absAssay.getAssayID();
						runAssay = server.findAssayResult(ruoAssayId,-1, lowBeadCount);   //#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
						break;
					}
				}
			}
		}
		
		if (null==runAssay) {
			// 取得最新的記錄
			runAssay =  server.findAssayResult(assay.getId(), -1, lowBeadCount); //#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
		}
		
		List<SelectedItem> plateUiItems = AssayConvUtil.assaySample2SelectedItem(runAssay.getAssaySamples());		

		return new Object[]{runAssay, plateUiItems, record.isWritable()};
		
    }
	/**
	 * 設定Run畫面資料，並切換到Run畫面
	 * @param params
	 */
    private void setupRunScanUI(Object[] params) {
    	Assay assay = (Assay)params[0];    	
		List<SelectedItem> items = (List<SelectedItem>)params[1];
		boolean writable = (boolean)params[2];
				
		AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_ASSAY_DATA, assay, items, writable);
		UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
    }
    
    private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)
    	.doOnNext(ae->hidePopupMenu())
		// check server storage capacity
		.observeOn(Schedulers.io()) 
		.map(n->server.isStorageCapacityWarning())
		.observeOn(JavaFxScheduler.platform())
		.filter(warning->{
			if (warning) {
				logger.error("server storage capacity is low");
				String title = I18N.get("dialog.title.error");
				String content = I18N.get("dialog.content.server_storage_capacity_low");
				DialogUtil.showErrorDialog(title, null, content, null);				
			}
			return !warning;
		})
		// import zip
    	.doOnNext((ae)->{
    		File file = FileDirPathWindow_Open(
    				I18N.get("filedialog.title.import_assay"), //#393: 多國語言修正
    				"*.zip", "Import files (*.zip)");
    		if(file!=null) {
	    		AssayIO assayIO = new AssayIO();
	    		assayIO.importAssayFile(file);
    		}
    	})
    	.doOnError(ex->{
    		DeXipherUtil.logAndShowErrorDialog(logger,null,ex);
    	})
    	.retry()
		.subscribe();
    }

    private void registExportBtn() {
    	JavaFxObservable.actionEventsOf(btn_export)
    	.doOnNext(ae->hidePopupMenu())
    	.doOnNext((ae)->{
    		if(!assayTableController.isEmpty()) {  //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    			openExportSubPage();
    		}
    	})
    	.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }

    private void registApplyProtocolBtn() {
    	JavaFxObservable.actionEventsOf(btn_applyprotocol)
    	.doOnNext(ae->hidePopupMenu())
    	.doOnNext((ae)->{
    		if(!assayTableController.isEmpty()) {
    			AssayHistoryRecord selectitem = assayTableController.getSelectedValue(); //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    			if(selectitem.getAnalyzerType()==EAnalyzerType.RAW_ASSAY)
    				openApplyProtocolSubPage();
    		}
    	})
    	.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }

    private void registPermissionBtn() {
    	JavaFxObservable.actionEventsOf(btn_permission)
    	.doOnNext(ae->hidePopupMenu())
    	.doOnNext((ae)->{
    		if(!assayTableController.isEmpty()) { //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    			openPremissionSubPage();
    		}
    	})
    	.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }

    private void registRawDataBtn() {
    	JavaFxObservable.actionEventsOf(btn_rawdata)
    	.doOnNext(ae->hidePopupMenu())
    	.filter(ae->!assayTableController.isEmpty())  //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.map(ae->assayTableController.getSelectedValue())  //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
		.subscribe(this::openReportSubPage);
    }

    private void registReportBtn() {
    	JavaFxObservable.actionEventsOf(btn_report)
    	.doOnNext(ae->hidePopupMenu())
    	.map(ae->assayTableController.getSelectedValue()) //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.filter(item->{
			if (null==item) return false;			
			if (EAnalyzerType.QUALITATIVE_KIT==item.getAnalyzerType() || 
				EAnalyzerType.QUANTITATIVE_KIT==item.getAnalyzerType() ||
				// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO Quantitative Application
				EAnalyzerType.QUANTITATIVE_PROTOCOL==item.getAnalyzerType() ||
				EAnalyzerType.QUALITATIVE_PROTOCOL==item.getAnalyzerType() ) {
				return true;
			}
			return false;
    	})
    	// #385: [CR20190104-8#1] Report Wokspace中按下Report按鍵後，需顯示等待畫面提示使用者正在呼叫kit App程式
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1)) 
    	.observeOn(Schedulers.io())
    	.doOnNext(item->{
    		File kitAppFile = null;
    		
    		switch (item.getAnalyzerType()) {
			case QUALITATIVE_KIT:
			case QUANTITATIVE_KIT:
				EAnalyzerType kitType = item.getAnalyzerType();
				String kitId = item.getAnalyzerID();
				logger.debug("kit type:{} id:{}", kitType, kitId);
				KitEnc kitEnc = server.findKitEnc(kitId);
				if (null==kitEnc) {
					DeXipherException ex = new DeXipherException(Reason.KITENC_NOT_FOUND, kitId);
					throw ex;
				}
				kitAppFile = findInstalledAppPath(kitEnc);
				if (null==kitAppFile) {
					String appName = kitEnc.getAppName();
					String appVer = String.join(".", 
										String.valueOf(kitEnc.getAppMajor1()), 
										String.valueOf(kitEnc.getAppMinor1()),
										String.valueOf(kitEnc.getAppMinor2()),
										String.valueOf(kitEnc.getAppBranch()));
					DeXipherException ex = new DeXipherException(Reason.KITAPP_NOT_FOUND,appName,appVer);
					throw ex;
				}
				break;
			// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO Quantitative Application
			case QUANTITATIVE_PROTOCOL:
			{
				String path = DeXipherSettings.getInstance().getDexipher_ruo_quantitative_app();
				kitAppFile = new File(path);
			}
				break;
			case QUALITATIVE_PROTOCOL:
			{
				String path = DeXipherSettings.getInstance().getDexipher_ruo_qualitative_app();
				kitAppFile = new File(path);
			}
				break;
    		}
			
			runKitApp(kitAppFile, server.getServerAddress(), server.getLoginUserSession().getId(), item.getAssayID());
    	})
     	.observeOn(JavaFxScheduler.platform())
     	// #385: [CR20190104-8#1] Report Workspace中按下Report按鍵後，需顯示等待畫面提示使用者正在呼叫kit App程式
     	.doOnNext(n->UICoordinator.getInstance().hideWaitingMasker())
     	.doOnError(ex->{
     		// #385: [CR20190104-8#1] Report Workspace中按下Report按鍵後，需顯示等待畫面提示使用者正在呼叫kit App程式
     		UICoordinator.getInstance().hideWaitingMasker();
     		DeXipherUtil.logAndShowErrorDialog(logger, null, ex);
     	})
     	.retry()
     	.subscribe();    	
    }
    
    //
    private LocalDate StrtoLocalDate(String Str_date) {
    	if(!Str_date.isEmpty()) {
    		try {
	    		return LocalDate.of(Integer.parseInt(Str_date.substring(0, 4)),
	        			Integer.parseInt(Str_date.substring(4, 6)),
	        			Integer.parseInt(Str_date.substring(6, 8)));
    		}
    		catch(NumberFormatException e) {
    			return null;
    		}
    	}
    	else
    		return null;
    }

    private Boolean DateFormatCheck(String Str_date) {
    	if(Str_date.length()==0) {
    		return true;
    	}
    	else if(Str_date.length()!=8) {
    		return false;
    	}
    	else {
    		try {
    			StrtoLocalDate(Str_date);
    			return true;
    		}
    		catch (DateTimeException e) {
    			return false;
    		}
    	}
    }
    
    private Boolean DateFormatCheck(LocalDate temp) {
    	return true;
    }
    
    /**
     * 使用assay摘要資訊，更新表格項目
     * @param item 待更新的表格項目
     * @param info 新的assay摘要資訊
     */
    private void updateAssayHistoryRecord(AssayHistoryRecord item, AssayAbstract info) {
    	item.setAssayName(info.getAssayName());
    	item.setSN(info.getAssaySN());
    	item.setTypeDesc(AssayConvUtil.getAnalyzerTypeName(info.getAnalyzerType()));
    	item.setOwner(info.getOwner());
    	item.setGroup(info.getDataGroup());
    	
    	/*
    	String szTime = info.getCreatedTS();
    	int pos = szTime.lastIndexOf('.');
    	szTime = szTime.substring(0, pos);    	
    	item.setCreatedTime(szTime);
    	*/
    	
    	//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	item.createdTimeProperty().set(ObjectConverter.convert(info.getCreatedTS(), LocalDateTime.class));
    	
    	item.setAssayID(info.getAssayID());
    	item.setAnalyzerType(info.getAnalyzerType());
    	item.setAssayStatus(info.getStatus());    	

		if((info.getAnalyzerType()==EAnalyzerType.QUALITATIVE_PROTOCOL) || (info.getAnalyzerType()==EAnalyzerType.QUANTITATIVE_PROTOCOL)) {
			item.setProtocolName(info.getProtocolName());
			item.setAnalyzerID(info.getProtocolID());
    	}
    	else if((info.getAnalyzerType()==EAnalyzerType.QUALITATIVE_KIT) || (info.getAnalyzerType()==EAnalyzerType.QUANTITATIVE_KIT)) {
    		item.setProtocolName(info.getKitName());
    		item.setAnalyzerID(info.getKitID());
    	}
		
		item.setWritable(info.isWritable());  
		item.setSampleNumber(info.getSampleNumber());
		
    }
    
    private Observable<AssayAbstract> getAssayAbstracts() {
    	return Observable.defer(()->{
    		if(!DateFormatCheck(dp_datefrom.getValue())) {
    			dp_datefrom.pseudoClassStateChanged(errorCss, true);
    			if(!DateFormatCheck(dp_dateto.getValue()))
    				dp_dateto.pseudoClassStateChanged(errorCss, true);
    		}
    		else if(!DateFormatCheck(dp_dateto.getValue())) {
    			dp_dateto.pseudoClassStateChanged(errorCss, true);
    		}
    		else {
    			// clear
    			dp_datefrom.pseudoClassStateChanged(errorCss, false);
    			dp_dateto.pseudoClassStateChanged(errorCss, false);

    			//
    			String assay_name = tf_AssayName.getText().isEmpty()?null:tf_AssayName.getText();
    			//String type =  (cb_type.getSelectionModel().getSelectedIndex()==0)?null:cb_type.getValue();
    			String owner = (cb_owner.getSelectionModel().getSelectedIndex()==0)?null:cb_owner.getValue();
    			String group = (cb_group.getSelectionModel().getSelectedIndex()==0)?null:cb_group.getValue();
    			String desc = tf_sampledesc.getText().isEmpty()?null:tf_sampledesc.getText();
    			
    			// Clear Assay Table
    			assayTableController.clear();  //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    			clearAssayHistoryTableSelection();
    			
        		return Observable.just(1)
        		.observeOn(Schedulers.io())
        		.flatMap(n->{
        			List<AssayAbstract> list = server.getAssayAbstracts(assay_name,
        					dp_datefrom.getValue(),
        					dp_dateto.getValue(),					
        					null,  
							owner,
							group,
							desc);
        			
        			//#562 - History畫面中, Assay Type Filter 只需包含 RAW,  Qualitative, Quantitative
        			EAssayTypeOptions typeCond = EAssayTypeOptions.values()[cb_type.getSelectionModel().getSelectedIndex()];        			
        			list = list.stream()
        			.filter(assayAbstract->{
        				switch (typeCond) {
						case ALL:
							return true;
						case RAW:							
							return (EAnalyzerType.RAW_ASSAY==assayAbstract.getAnalyzerType() || EAnalyzerType.RAW_ASSAY_MIX==assayAbstract.getAnalyzerType());
						case QUALITATIVE:
							return (EAnalyzerType.QUALITATIVE_KIT==assayAbstract.getAnalyzerType() || EAnalyzerType.QUALITATIVE_PROTOCOL==assayAbstract.getAnalyzerType());
						case QUANTITATIVE:
							return (EAnalyzerType.QUANTITATIVE_KIT==assayAbstract.getAnalyzerType() || EAnalyzerType.QUANTITATIVE_PROTOCOL==assayAbstract.getAnalyzerType());
						default:
							break;        				
        				}
        				return false;
        			})
        			.collect(Collectors.toList());
        			
        			
        			//#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
        			list.add(new AssayAbstractEnd());
        			
        			return Observable.fromIterable(list);
        		});
    		}
    	   	return Observable.empty();
    	});
    	
    }
    
    private void clearAssayHistoryTableSelection() {		
    	
		plateUI.deleteAll();
		setCtrlButtonsDisable(true);
		updateAssayInformation(null);
		
		this.curAbsAssay = null;
		this.curAssay = null;
    }

    private void openApplyProtocolSubPage() {
    	Assays_applyprotocolController controller = Assays_applyprotocolController.create();
		StringBinding sb = I18N.createStringBinding("assays.apply_protocol_btn"); //#393: 多國語言修正
		ChildWindow childWindow = showChildWindow(sb, controller);
		childWindow.setEventListener((event, msg)->{
			ApplyProtocolData data = (ApplyProtocolData)msg;			
    		WorkspaceID wsId = (EProtocolType.QUALITATIVE==data.type)?WorkspaceID.RUO_QUALITATIVE:WorkspaceID.RUO_QUANTITATIVE;    		    		
    		applySelectedProtocol(wsId, data.protocolId);			
		});
		
    }

    private void openPremissionSubPage() {
			ObjectPermissionController controller = ObjectPermissionController.create();
    		    		
    		AssayHistoryRecord selectitem = assayTableController.getSelectedValue(); //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    		if(selectitem.getAnalyzerType()==EAnalyzerType.RAW_ASSAY)
    			controller.setObjecInfo(selectitem.getAssayName(), selectitem.getAssayID(), ObjectPermissionController.Type.Raw_Assay);
    		else
    			controller.setObjecInfo(selectitem.getAssayName(), selectitem.getAssayID(), ObjectPermissionController.Type.Assay);

			StringBinding sb;
			
			if (selectitem.isWritable()) {
				sb = I18N.createStringBinding("objectpermission.title");
				controller.setEditable(true);
			} else {
				sb = I18N.createStringBinding("objectpermission.title.readonly");
				controller.setEditable(false);
			}
			
			registerAction_permissionWindow(controller);
			
			showChildWindow(sb, controller);
			
    }

    private Disposable permApplyDisp = null;
    private void registerAction_permissionWindow(ObjectPermissionController controller) {
    	if (null != permApplyDisp && !permApplyDisp.isDisposed()) permApplyDisp.dispose();
    	
    	permApplyDisp = controller.getApplySubject()
    	.subscribe(obj->{
    		selectedRowItemupdate();
    	});
		
	}

	private void openExportSubPage() {
		Assays_exportController controller = Assays_exportController.create();
		controller.setParentController(this);

		if (!assayTableController.isEmpty()) { // #468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw
												// Data為基準)以樹狀結構收納
			AssayHistoryRecord select_item = assayTableController.getSelectedValue(); // #468 - [CR20190417-2.5.1] 修改
																						// Assay table
																						// 欄位顯示，將同一筆Assay(以Raw
																						// Data為基準)以樹狀結構收納

			if (null==this.curAssay) { 
				return;
			}
			if (select_item.getAnalyzerType() != EAnalyzerType.RAW_ASSAY) {
				return;
			}

			// #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) // LayoutKit is required 
			controller.setAssayInfo(select_item, this.curAssay.getRawAssay().getCreateType());

			//從server上查詢最新的資料
			List<AssayAbstract> abstracts = server.getAssayAbstracts(select_item.getAssayName(), null, null, null, null,
					null, null);
			
			for (int i = 0; i < abstracts.size(); i++) {
				if (EAnalyzerType.RAW_ASSAY == abstracts.get(i).getAnalyzerType())
					continue;
				AssayHistoryRecord item = new AssayHistoryRecord();
				updateAssayHistoryRecord(item, abstracts.get(i));
				controller.addProtocolInfo(item, true);
			}
			
			// List<AssayHistoryRecord> children =
			// assayTableController.getChildren(select_item); //#468 - [CR20190417-2.5.1] 修改
			// Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
			// for (int i=0; i<children.size(); i++) {
			// controller.addProtocolInfo(children.get(i),true);
			// }

			StringBinding sb = I18N.createStringBinding("assays.export_assay_title"); // #393: 多國語言修正
			showChildWindow(sb, controller);
		}
	}

    private void openReportSubPage(AssayHistoryRecord assay_info) {
    	Assays_reportController.showChildWindow(this, assay_info.getAssayID(), assay_info.getAssayName());
    }
    
    private ChildWindow showChildWindow(StringBinding binding, IChildWindowContent content) {
		ChildWindow childWindow = new ChildWindow(this);
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.05);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.05);
		this.addChildWindow(childWindow);	
		return childWindow;
	}

    private File FileDirPathWindow_Open(String Title_Name,String FileType,String FileType_Describe) {

    	FileChooser fileChooser = new FileChooser();

        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(FileType_Describe, FileType);
        fileChooser.getExtensionFilters().add(extFilter);

        // Set initial Directory Path
        fileChooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());

        // Set Title
        fileChooser.setTitle(Title_Name);

        // Show save file dialog
        File file = fileChooser.showOpenDialog(UICoordinator.getInstance().getMainStage());

        if (file != null) {
            //System.out.println("Open File Name : " + file.getName());
            DeXipherPrefs.setRecentFolder(file.getParent());
            return file;
        }
        else
        	return null;
    }
   
    private File findInstalledAppPath(KitEnc kitEnc) {
    	
    	if (null==kitEnc) return null; 
    		
    	List<String> installedFolders = DeXipherSettings.getInstance().getDexipher_app_folders();
    	
    	List<String> appNames = new ArrayList<>();
    	
    	// kit_app name, example: HCP_APP
    	String appName = kitEnc.getAppName();
    	appNames.add(appName);
    	// following old kit_app name, example: APP_HCPKit
    	if (appName.toLowerCase().endsWith("_app")) {
	    	int pos = appName.toLowerCase().lastIndexOf("_app");
	    	if (pos>1) {
	    		appName = String.format("APP_%sKit",appName.substring(0, pos));
	        	appNames.add(appName);    		
	    	}
    	}
    	
    	int major1 = kitEnc.getAppMajor1();  
    	int major2  = kitEnc.getAppMinor1();
    	
    	for (int i=0; i<appNames.size(); i++) {
    		appName = appNames.get(i);
    		
	    	logger.info("find kit app:{}, major:{}.{}", appName, major1, major2);
	    	//find app folder
	    	File appFolder = null;
	    	for (String folder: installedFolders) {
	    		File f = KitAppFinder.findInstalledAppPath(folder, appName, major1, major2);
	    		if (null != f) {
	    			appFolder = f;
	    			break;
	    		}
	    	}
	    	
	    	// find app execution file
	    	if (null != appFolder) {
	    		File app = new File(appFolder, appName+".bat");
	    		if (app.exists()) return app;
	    		app = new File(appFolder, appName+".exe");
	    		if (app.exists()) return app;
	    	}
    	
    	}
    	    	
    	return null;
    }
        
    private void runKitApp(File app, String server, String session,  String assayId) throws IOException {
		//try {
			ProcessBuilder pb = new ProcessBuilder(app.getCanonicalPath(),server, session, assayId); 
			pb.directory(app.getParentFile());
			
			pb.start();
						
		//} catch (IOException e) {
			//logger.error("failed to run kit app", e);
		//}
    }
    
    
    private void applySelectedProtocol(WorkspaceID wsId, String protocolId) {
    	Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->UICoordinator.getInstance().showWaitingMasker(null,-1))
    	.filter(e->!assayTableController.isEmpty()) //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.map(e->Optional.ofNullable(assayTableController.getSelectedValue())) //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
    	.filter(opt->opt.isPresent())
    	.map(opt->opt.get())
    	.filter(item->(EAnalyzerType.RAW_ASSAY==item.getAnalyzerType()))
    	.flatMap(item->{
    		IAssayApplyOper editor = (IAssayApplyOper)UICoordinator.getInstance().getWorkspaceController(wsId);
    		return editor.applyRx(item.getAssayID(), protocolId);
    	})
    	.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->UICoordinator.getInstance().switchWorkspace(wsId, null))	
    	.doOnNext(e->UICoordinator.getInstance().hideWaitingMasker())
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to edit assay", ex);
		})
    	.subscribe();
    	
    }
    
    
    private void selectedRowItemupdate() {
    	if(!assayTableController.isEmpty()) { //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
	    	AssayHistoryRecord selectitem = assayTableController.getSelectedValue(); //#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
	    	DataObject obj = server.findDataObjectbyId(selectitem.getAssayID());
	    	
	    	selectitem.setOwner(obj.getAccount());
	    	selectitem.setGroup(obj.getGroupName());
	    	
	    	//AssayRecord.set(tb_DataList.getSelectionModel().getSelectedIndex(), selectitem);
    	}
    }
    

	@Override
	public void onSelected() {
		super.onSelected();
		
		initialTypeBox();
		initialOwnerBox();
		initialGroupBox();

		tableItemUpdateReq.set(tableItemUpdateReq.get()+1);		
		
		//#393: 多國語言修正
		updateAssayInformationFromCache();
	}
	
	//#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
	class AssayAbstractEnd extends AssayAbstract { }
}
