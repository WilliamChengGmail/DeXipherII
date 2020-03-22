package tirc.ma.dexipher2.views.report;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.PhotoGridPane;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.AssayConvUtil.BeadFilterResult;
import tirc.ma.dexipher2.tools.AssayReportExcel;
import tirc.ma.dexipher2.views.PictureDetailController;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.ReaderManager;
import tirc.tool.rdbasst.ObjectConverter;


public class Assays_reportController implements IChildWindowContent{
	
	public static String FXML_PATH = "fxml/report/Assays_report.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(Assays_reportController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();

	private List<SelectedItem> plateItemList = new ArrayList<SelectedItem>();
	
	private Assays_report_plateUIController plateUIController;

	@FXML
    private AnchorPane ahpane_root;

    @FXML
    private Pane ahpane_show;
	
	@FXML
    private AnchorPane ahpane_assayinfo;
	
	@FXML
    private AnchorPane ahpane_setting;

	@FXML
    private GridPane gd_root;

    @FXML
    private GridPane gd_setting;
    
    @FXML
    private GridPane gd_right;
    
    @FXML
    private GridPane gd_assayinfo;

    @FXML
    private TableView<ReportTableItem> tb_reporttable;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_welltype;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_ncodenumber;

    @FXML
    private TableColumn<ReportTableItem, Number> tc_mficv;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_mddesc;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_mdtype;
    
    @FXML
    private TableColumn<ReportTableItem, Number> tc_mdcount;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_well;
    
    @FXML
    private TableColumn<ReportTableItem, Number> tc_mfisd;
    
    @FXML
    private TableColumn<ReportTableItem, Number> tc_mfi;

    @FXML
    private TableColumn<ReportTableItem, String> tc_sampledesc;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_specID;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_cancertype;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_patname;
    
    @FXML
    private TableColumn<ReportTableItem, LocalDate> tc_patDOB;
    
    //#360 -  dilution for RUO/MD quantitative
    @FXML
    private TableColumn<ReportTableItem, Double> dilutionTableColumn;
    
    //#364 - v6/v7 coexistence
    @FXML
    private TableColumn<ReportTableItem, String> scanTypeTableColumn;
    
    @FXML
    private Button btn_export;

    @FXML
    private Label lb_assayname;
    
    @FXML
    private Label lb_assayname_sol;

    @FXML
    private Label lb_assaytime;
    
    @FXML
    private Label lb_assaytime_sol;
    
    @FXML
    private Label lb_assaytype;

    @FXML
    private Label lb_assaytype_sol;

    @FXML
    private Label lb_samplewell;
    
    @FXML
    private Label lb_samplewell_sol;

    @FXML
    private Label lb_maxreplicate;

    @FXML
    private Label lb_minmdcount;

    @FXML
    private TextField tf_minmdcount;

    @FXML
    private TextField tf_maxreplicate;

    @FXML
    private TableView<ReportTableItem> tb_detail;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_detail_ncodenumber;
        
    @FXML
    private TableColumn<ReportTableItem, Number> tc_detail_mdcount;
    
    @FXML
    private TableColumn<ReportTableItem, String> tc_detail_well;
    
    @FXML
    private TableColumn<ReportTableItem, Number> tc_detail_mfi;

    @FXML
    private TableColumn<ReportTableItem, String> tc_detail_welltype;
    
    @FXML
    private Pane settingPane;
   
    @FXML
    private Button btnSetting;
    
    @FXML
    private Button btnSelectWell;
    
    @FXML
    private Button btnSettingApply;
    
    @FXML
    private Button btnSettingCancel;
    
    @FXML
    private Label lbRadiusGroup;
    
    @FXML
    private RadioButton rbAllFrames;
    
    @FXML
    private RadioButton rbRadius;
    
    @FXML 
    private TextField tfRadius;
    
    @FXML 
    private ToggleGroup radiusGroup;
    
    @FXML
    private VBox wellScopeVBox;
    
    private Label titleLabel;
    
    private JFXPopup settingPopup;
    private JFXPopup platePopup;
    private Disposable wellSubDisp; 
    
    private PhotoGridPane wellPhoto;
    
    private Disposable queryDisposable;
    private Assay assay;
    private FramePattern framePattern; 
    private CalibrationParameter calibParam;
	private Protocol protocol; 
	private HashMap<String, ProtocolBeadDef> beadDefMap = new HashMap<>();
		
	private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");    
    
    private Comparator<ReportTableItem> reportItemComparator = (item1, item2) -> {
		int cmp = 0;
		
		//#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
		final List<EAssayWellType> wellTypeOrder = Arrays.asList(
				EAssayWellType.SAMPLE,
				EAssayWellType.STANDARD,
				EAssayWellType.CONTROL,
				EAssayWellType.POS_CTRL,
				EAssayWellType.NEG_CTRL,
				EAssayWellType.RAW);
		
		AssaySample sample1 = item1.getSample();
		AssaySample sample2 = item2.getSample();
		
		int typeIdx1 = wellTypeOrder.indexOf(sample1.getWellType());		
		int typeIdx2 = wellTypeOrder.indexOf(sample2.getWellType());
		
		cmp = typeIdx1 - typeIdx2;
		if (0!=cmp) return cmp;
		cmp = sample1.getWellSN() - sample2.getWellSN();
		if (0!=cmp) return cmp;
		
		//cmp = item1.getWellType().compareTo(item2.getWellType());
		//if (0!=cmp) return cmp;
		
		cmp = item1.getPiCode().compareTo(item2.getPiCode());
		if (0!=cmp) return cmp;
		
		//cmp = item1.getWellName().compareTo(item2.getWellName());
		//if (0!=cmp) return cmp;
		
		
		return 0;    	
    };

    private ObservableList<ReportTableItem> reportRecords = FXCollections.observableArrayList();
	private FilteredList<ReportTableItem> filteredRecords = new FilteredList<>(reportRecords, p -> true);
	private SortedList<ReportTableItem> sortedRecords = new SortedList<>(filteredRecords, reportItemComparator);
    private ObservableList<ReportTableItem> detailRecords =  FXCollections.observableArrayList();
    
    //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    private int viewScope;
    //#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    private int lowBeadCount;
    
    
    @FXML
	private void initialize() {
		logger.debug("AssaysReportController initialize");

		UI_Table_init();
		
		UI_TextLanguage_init();
		
		//
		init_platePopup();
    	init_settingPopup();
		init_wellPhoto();
				
    	registExportBtn();
    	
    	//registerAction_minMDCountTF();
    	//registerAction_maxReplicateTF();
    	
		registerAction_wellPhoto();
    	registerAction_platePopup();
    	
    	//registerAction_btnSetting();
    	registerAction_btnSelectWell();
    	
		registerAction_masterTable();
		registerAction_detailTable();
		
		//registerAction_btnSettingApply();
		//registerAction_btnSettingCancel();
		//registerAction_radiusSetting();
		
		// limit length for text field
		//UICoordinator.getInstance().registTextFeildWordLimit(tf_minmdcount, UICoordinator.getInstance().normalTextFeildWordLimitSize);
		//UICoordinator.getInstance().registTextFeildWordLimit(tf_maxreplicate, UICoordinator.getInstance().normalTextFeildWordLimitSize);
		
		//#415 - [CR20190417-1.4.1] 修改 Processing Workspace-Data畫面, 移除 Setting 按鍵
		((Pane)btnSetting.getParent()).getChildren().remove(btnSetting);
    }
    /***
    private void registerAction_radiusSetting() {
    	
    	tfRadius.getStyleClass().add("input-check");
    	
    	JavaFxObservable.valuesOf(rbAllFrames.selectedProperty())
    	.filter(selected->selected)
    	.doOnNext(selected->tfRadius.setDisable(true))
    	.subscribe();

    	JavaFxObservable.valuesOf(rbRadius.selectedProperty())
    	.filter(selected->selected)
    	.doOnNext(selected->tfRadius.setDisable(false))
    	.subscribe();
    	
		JavaFxObservable.valuesOf(tfRadius.textProperty())
		.doOnNext(value->{
			try {
				Integer.valueOf(value);
				tfRadius.pseudoClassStateChanged(errorCss, false);
			} catch (Exception e) {
				tfRadius.pseudoClassStateChanged(errorCss, true);
			}
		})
		.subscribe();	

	}
	***/
    /***
	private void registerAction_btnSettingCancel() {
    	JavaFxObservable.actionEventsOf(btnSettingCancel)
		.doOnNext(ae->{			
			this.loadDefaultSetting();	
			this.settingPopup.hide();
		})
		.subscribe();
	}
	***/
	/***
	private void registerAction_btnSettingApply() {
		
		//檢查設定欄位更新事件
		List<Observable<?>> obCheckTasks = new ArrayList<>();
		obCheckTasks.add(JavaFxObservable.valuesOf(tf_minmdcount.textProperty()));
		obCheckTasks.add(JavaFxObservable.valuesOf(tf_maxreplicate.textProperty()));
		obCheckTasks.add(JavaFxObservable.valuesOf(rbAllFrames.selectedProperty()));
		obCheckTasks.add(JavaFxObservable.valuesOf(rbRadius.selectedProperty()));
		obCheckTasks.add(JavaFxObservable.valuesOf(tfRadius.textProperty()));
		
		Observable.merge(obCheckTasks)
		.doOnNext(v->{
			try {
				Integer.parseInt(tf_minmdcount.getText()); 
				Integer.parseInt(tf_maxreplicate.getText());
				
				if (rbRadius.isSelected()) Integer.parseInt(tfRadius.getText());
				
				this.btnSettingApply.setDisable(false);
			} catch (Exception e) {
				this.btnSettingApply.setDisable(true);
			}
		})		
		.subscribe();
		
		//註冊apply按鈕事件
		JavaFxObservable.actionEventsOf(btnSettingApply)
		.flatMap(n->applyUserSetting()
				.observeOn(JavaFxScheduler.platform())
				.doOnSubscribe(d->{
					UICoordinator.getInstance().showWaitingMasker(null, -1);
					this.settingPopup.hide();
				})
				.doFinally(()->{
					UICoordinator.getInstance().hideWaitingMasker();
				}))
		.doOnError(ex->logger.error(ex.getMessage(),ex))
		.retry()
		.subscribe();
		
	}	
	
	private boolean isUserRadiusChanged(EViewType viewType, int radius) {				
		User user = server.getLoginUser();
		if (user.getViewType() != viewType) return true;		
		if (EViewType.RADIUS==user.getViewType() && user.getRadius()!=radius) return true;
		return false;
	}
	***/
	
	/**
	 * 簡易版半徑 (-1:all frame, >=0: radius)
	 * @return 簡易版半徑 (-1:all frame, >=0: radius)
	 */
    /***
	private int getSimpleRadius(EViewType viewType, int radius) {
		int result = -1;
		if (EViewType.RADIUS==viewType) { 
			result = radius; 
		}
		return result;
	}
	//#362 - scope setting for protocol 
	private int getSimpleRadius(EWellScope viewType, int radius) {
		int result = -1;
		if (EWellScope.RADIUS==viewType) { 
			result = radius; 
		}
		return result;
	}
	***/
	
	/**
	 * 按下apply按鈕後，需要執行的工作
	 * @return
	 */
	/***
	private Observable<?> applyUserSetting() {		
		// 儲存設定
		Observable<Boolean> obStoreSetting = Observable.fromCallable(()->{
			User user = server.getLoginUser();		
			int minBeadCount = 0;
			try {minBeadCount = Integer.parseInt(tf_minmdcount.getText());} catch (Exception ex) {}
			int maxRepMfiCv = 0;
			try {maxRepMfiCv = Integer.parseInt(tf_maxreplicate.getText());} catch (Exception ex) {}
			
			user.setMinBeadCount(minBeadCount);
			user.setMaxRepMfiCv(maxRepMfiCv);
			
			boolean userRadiusChanged = false;
			
	    	//#362 - scope setting for protocol 
	    	if (null == this.protocol) {
				EViewType newViewType = (rbAllFrames.isSelected())?EViewType.TWENTY_ONE_FRAME:EViewType.RADIUS;
				int newRadius = 0;
				try { newRadius = Integer.parseInt(tfRadius.getText()); } catch (Exception ex) {}			
				// 檢查使用者半徑設定是否變更
				userRadiusChanged = isUserRadiusChanged(newViewType, newRadius);			
				
				if (userRadiusChanged) {
					user.setViewType(newViewType);
					user.setRadius(newRadius);				
				}	
	    	}
			// 上傳使用者設定
			server.updateUser(user);
			
			return userRadiusChanged;			
		});
		
		// 根據半徑設定，重新整理表格
		Observable<?> obRefreshReportTable = Observable.just(1)
				.doOnNext(n->reportRecords.clear())
				.map(n->{
					User user = server.getLoginUser();	
					int radius = getSimpleRadius(user.getViewType(), user.getRadius());
					return radius;
				})
		    	.flatMap(radius->buildAssayReportItems(assay, radius))
		    	.observeOn(JavaFxScheduler.platform())		    	
		    	.doOnNext(reportRecords::add)
		    	.doOnComplete(()->{
		    		if (!reportRecords.isEmpty()) {
		    			tb_reporttable.getSelectionModel().select(0);
		    		} else {
		    			detailRecords.clear();
		    		}
		    		updateTitleMessage();
		    	});
					
		return Observable.just(1)
			.observeOn(Schedulers.io())
			.flatMap(n->obStoreSetting)
			// 檢查半徑設定是否有改變
			.filter(userRadiusChanged->userRadiusChanged)
			.flatMap(b->obRefreshReportTable)
			.doOnComplete(()->{
				this.tb_reporttable.refresh();
				this.tb_detail.refresh();				
			});
	}
	***/
	
	private void UI_TextLanguage_init() {
    	
		// I18N Setting
    	tc_welltype.textProperty().bind(I18N.createStringBinding("assays.report.well_type_tablecolumn"));
    	tc_ncodenumber.textProperty().bind(I18N.createStringBinding("assays.report.ncode_number_tablecolumn"));
    	tc_well.textProperty().bind(I18N.createStringBinding("assays.report.well_tablecolumn"));
    	tc_mdtype.textProperty().bind(I18N.createStringBinding("assays.report.microdisc_type_tablecolumn"));
    	tc_mddesc.textProperty().bind(I18N.createStringBinding("assays.report.microdisc_description_tablecolumn"));
    	tc_sampledesc.textProperty().bind(I18N.createStringBinding("assays.report.sample_description_tablecolumn"));
    	tc_mdcount.textProperty().bind(I18N.createStringBinding("assays.report.microdisc_count_tablecolumn"));
    	tc_mfi.textProperty().bind(I18N.createStringBinding("assays.report.mfi_tablecolumn"));
    	tc_mfisd.textProperty().bind(I18N.createStringBinding("assays.report.mfi_sd_tablecolumn"));
    	tc_mficv.textProperty().bind(I18N.createStringBinding("assays.report.mfi_cv_tablecolumn"));
    	//#360 -  dilution for RUO/MD quantitative
    	dilutionTableColumn.textProperty().bind(I18N.createStringBinding("assays.report.dilution_tablecolumn"));
    	//#364 - v6/v7 coexistence  
    	scanTypeTableColumn.textProperty().bind(I18N.createStringBinding("assays.report.scan_type_tablecolumn"));
    	
    	//#393: 多國語言修正
        tc_specID.textProperty().bind(I18N.createStringBinding("run.sample_table_specimen_id"));
        tc_cancertype.textProperty().bind(I18N.createStringBinding("run.sample_table_cancer_type"));
        tc_patname.textProperty().bind(I18N.createStringBinding("run.sample_table_col_patient_name"));
        tc_patDOB.textProperty().bind(I18N.createStringBinding("run.sample_table_col_dob"));
        //#393: 多國語言修正
        tc_detail_welltype.textProperty().bind(I18N.createStringBinding("assays.report.well_type_tablecolumn"));
        tc_detail_ncodenumber.textProperty().bind(I18N.createStringBinding("assays.report.ncode_number_tablecolumn"));
        tc_detail_well.textProperty().bind(I18N.createStringBinding("assays.report.well_tablecolumn"));
        tc_detail_mdcount.textProperty().bind(I18N.createStringBinding("assays.report.microdisc_count_tablecolumn"));
        tc_detail_mfi.textProperty().bind(I18N.createStringBinding("assays.report.mfi_tablecolumn"));
    	
        lb_minmdcount.textProperty().bind(I18N.createStringBinding("assays.report.min_microdisc_count_per_n_code_label"));
        lb_maxreplicate.textProperty().bind(I18N.createStringBinding("assays.report.maxreplicate_mfi_cv_label"));
        
        //#393: 多國語言修正
        lbRadiusGroup.textProperty().bind(I18N.createStringBinding("setting.system.radius_pixels_label"));
        rbAllFrames.textProperty().bind(I18N.createStringBinding("common.all_frame"));
        rbRadius.textProperty().bind(I18N.createStringBinding("common.radius"));
        
        btn_export.textProperty().bind(I18N.createStringBinding("assays.report.export_btn"));
        //#393: 多國語言修正
        btnSetting.textProperty().bind(I18N.createStringBinding("assays.report.setting_btn"));
        btnSelectWell.textProperty().bind(I18N.createStringBinding("assays.report.select_well_btn"));
        this.btnSettingApply.textProperty().bind(I18N.createStringBinding("common.apply"));
        this.btnSettingCancel.textProperty().bind(I18N.createStringBinding("common.cancel"));
	}
    
	
    private void init_settingPopup() {
    	ahpane_root.getChildren().remove(settingPane);
    	/*
    	settingPopup = new JFXPopup();
    	settingPopup.setPopupContent(settingPane);
    	
    	loadDefaultSetting();
    	*/
	}
	
    /***
    //#362 - scope setting for protocol 
    private void loadWellScopeSetting(User user) {
    	
    	wellScopeVBox.setDisable(false);
    	
    	tfRadius.setText(String.valueOf(user.getRadius()));	
    	switch(user.getViewType()) {
		case TWENTY_ONE_FRAME:
			rbAllFrames.setSelected(true);
			tfRadius.setDisable(true);
			break;
		case RADIUS:
			rbRadius.setSelected(true);
			tfRadius.setDisable(false);
			break;
    	}  	
    }
    //#362 - scope setting for protocol 
    private void loadWellScopeSetting(Protocol protocol) {
    	
    	wellScopeVBox.setDisable(true);
    	
    	tfRadius.setText(String.valueOf(protocol.getRadius()));
    	
    	EWellScope wellScope = protocol.getWellScope();
    	if (null==wellScope) wellScope = EWellScope.TWENTY_ONE_FRAME;
    	
    	switch(wellScope) {
		case TWENTY_ONE_FRAME:
			rbAllFrames.setSelected(true);
			tfRadius.setDisable(true);
			break;
		case RADIUS:
			rbRadius.setSelected(true);
			tfRadius.setDisable(false);
			break;
    	}    	
    	
    }
    ***/
    /***
    private void loadDefaultSetting() {	    	
    	User user = server.getLoginUser();
    	tf_minmdcount.setText(String.valueOf(user.getMinBeadCount()));
    	tf_maxreplicate.setText(String.valueOf(user.getMaxRepMfiCv()));    	
    	
    	//#362 - scope setting for protocol 
    	if ( null == this.protocol ) {
			loadWellScopeSetting(user);    		
    	} else {
			loadWellScopeSetting(protocol);    		
    	}
    }
    ***/
    /***
	private void registerAction_btnSetting() {
		JavaFxObservable.actionEventsOf(btnSetting)
		.subscribe(ae->{
			//#362 - scope setting for protocol 
			loadDefaultSetting();
			settingPopup.show(btnSetting,PopupVPosition.BOTTOM, PopupHPosition.RIGHT, -30, -15);
		});
	}
    ***/
    
    private void init_wellPhoto() {
    	
    	DeXipherSettings settings = DeXipherSettings.getInstance();
 		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
 		String patternName = settings.getReader_frame_pattern();
 		framePattern = reader.getFramePatternFactory().get(patternName); 
 		    	
    	wellPhoto = new PhotoGridPane();
    	wellPhoto.init(framePattern.getRowNum(), framePattern.getColNum());
    	wellPhoto.setPadding(new Insets(2.0));
    	wellPhoto.setVgap(2.0);
    	wellPhoto.setHgap(2.0);
    	
    	wellPhoto.setValignment(VPos.CENTER);
    	wellPhoto.setLabelFont(11);
    	
    	wellPhoto.setVisible(false);
    	
    	ahpane_show.getChildren().add(wellPhoto);
    }

    private void resizeWellPhotoGrid() {
		final double margin = 5;
		final double ratio = 1.33718; // width|height ratio

		double w = ahpane_show.getWidth();
		double h = ahpane_show.getHeight();
				
		if (w<=0||h<=0) return;
		
		double new_w = w-margin*2;
		double new_h = h-margin*2;
		
		if ( new_w/ratio > new_h) new_w = new_h*ratio;
		else new_h = new_w/ratio;
		
		wellPhoto.setPrefSize(new_w, new_h);
		
		wellPhoto.relocate((w-new_w)/2, (h-new_h)/2);
		
    	
    }
    
    private void registerAction_wellPhoto() {
    	JavaFxObservable.valuesOf(ahpane_show.widthProperty())
    	.subscribe(v->{
    		resizeWellPhotoGrid();
    	});
    	JavaFxObservable.valuesOf(ahpane_show.heightProperty())
    	.subscribe(v->{
    		resizeWellPhotoGrid();
    	});
    	
    	wellPhoto.observeImageClick()
        .observeOn(JavaFxScheduler.platform())
        .subscribe(frameIdx->{
        	ReportTableItem item = tb_detail.getSelectionModel().selectedItemProperty().get();
        	if (null!=item) {
        		showPictureDetailDialog(item, frameIdx);
        	}
        });
    }

	private void UI_Table_init() {
		
		// master table
		tb_reporttable.setPlaceholder(new Label(""));
		tb_reporttable.setItems(sortedRecords);

    	//
		tc_welltype.setCellValueFactory(cellData -> cellData.getValue().wellTypeProperty());
		tc_ncodenumber.setCellValueFactory(cellData ->cellData.getValue().piCodeProperty());
		tc_well.setCellValueFactory(cellData -> cellData.getValue().wellNameProperty());
		tc_mdtype.setCellValueFactory(cellData -> cellData.getValue().beadTypeProperty());
		tc_mddesc.setCellValueFactory(cellData -> cellData.getValue().beadDescProperty());
		tc_sampledesc.setCellValueFactory(cellData -> cellData.getValue().SampleDescProperty());
		tc_mdcount.setCellValueFactory(cellData -> cellData.getValue().beadCountProperty());
		tc_mfi.setCellValueFactory(cellData -> cellData.getValue().mfiProperty());
		tc_mfisd.setCellValueFactory(cellData -> cellData.getValue().mfiSDProperty());
		tc_mficv.setCellValueFactory(cellData -> cellData.getValue().mfiCVProperty());
				
		tc_mdcount.setCellFactory(col->new ReportFieldCheckTableCell(ReportFieldType.BeadCount, tf_minmdcount.textProperty()));
		tc_mficv.setCellFactory(col ->new ReportFieldCheckTableCell(ReportFieldType.MfiCV, tf_maxreplicate.textProperty()));
		
		tc_specID.setCellValueFactory(cellData -> cellData.getValue().SpecimenIDProperty());
		tc_cancertype.setCellValueFactory(cellData -> cellData.getValue().CancerTypeProperty());
		tc_patname.setCellValueFactory(cellData -> cellData.getValue().PatientNameProperty());
		tc_patDOB.setCellValueFactory(cellData -> cellData.getValue().patientDOBProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_patDOB.setCellFactory(tc-> new TableCell<ReportTableItem , LocalDate>(){
    		@Override
			protected void updateItem(LocalDate date, boolean empty) {
				super.updateItem(date, empty);
				if (date == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
					setText(date.format(formatter));
				}
			}  	
    	});
		
		//#360 -  dilution for RUO/MD quantitative
		this.dilutionTableColumn.setCellValueFactory(cellData -> (new SimpleDoubleProperty(cellData.getValue().getSample().getDilution()).asObject()));
		//#364 - v6/v7 coexistence 
		this.scanTypeTableColumn.setCellValueFactory(cellData -> {
			Bead bead = cellData.getValue().getBeads().get(0);
			return new SimpleStringProperty(AssayConvUtil.getMicroDiscVersion(bead.getVersion())); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		});
		
		// detail table
		tb_detail.setPlaceholder(new Label(""));
		tb_detail.setItems(detailRecords);
		tc_detail_welltype.setCellValueFactory(cellData -> cellData.getValue().wellTypeProperty());
		tc_detail_ncodenumber.setCellValueFactory(cellData -> cellData.getValue().piCodeProperty());
		tc_detail_well.setCellValueFactory(cellData -> cellData.getValue().wellNameProperty());
		tc_detail_mdcount.setCellValueFactory(cellData -> cellData.getValue().beadCountProperty());
		tc_detail_mfi.setCellValueFactory(cellData -> cellData.getValue().mfiProperty());
		
		tc_detail_mdcount.setCellFactory(col->new ReportFieldCheckTableCell(ReportFieldType.BeadCount, tf_minmdcount.textProperty()));	
	}
	
    private void updateWellImage(ReportTableItem item) {
    	
    	for (int frameIdx: framePattern.getSequence()) {
    		updateFrameImage(item, frameIdx);
    	}    	
    }
        
	private void updateFrameImage(ReportTableItem item, int frameIdx) {
		
		int wellIdx = item.getAssayWell().getWellIdx();
		
		Observable<Optional<Image>> obGetImageTask = Observable.fromCallable(()->{
			Image img = null;
			try {
				InputStream is = server.getFrameImage(assay.getRawAssayId(), wellIdx, frameIdx, EFrameType.WL);
				img = new Image(is);
			} catch (Exception ex) {
				// do nothing
			}
			return Optional.ofNullable(img);
		});
		
		Observable<Integer> obGetFrameBeadCount = Observable.fromCallable(()->{
			List<Bead> frameBeads = new ArrayList<>();		
			for (Bead bead: item.getBeads()) {
				if (bead.getFrameIdx() == frameIdx) {
					frameBeads.add(bead);
				}
			}
			return frameBeads.size();
		});
		
		Observable.merge(
				obGetImageTask.subscribeOn(Schedulers.io()),
				obGetFrameBeadCount.subscribeOn(Schedulers.io()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(data->{
			if (data instanceof Optional) {
				Optional<Image> image = (Optional<Image>)data;				
				if (image.isPresent()) {
					wellPhoto.setImage(frameIdx, image.get());
				}
			}
			if (data instanceof Integer) {
				wellPhoto.setLable(frameIdx, String.valueOf(data));
				wellPhoto.setLabelVisible(frameIdx, true);
			}
		});
	}

    private void registExportBtn() {
    	// fix issue:#319 - Excel產生時間較長(約10秒)，使用者容易誤會，已加入等待畫面
    	JavaFxObservable.actionEventsOf(btn_export)
    	.map(ae->{
    		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    		LocalDateTime now = LocalDateTime.now();
    		File file = selectFilePath(I18N.get("filedialog.title.export_excel"), //#393: 多國語言修正
    				assay.getRawAssay().getAssayName() + "-Report-" + dtf.format(now) + ".xlsx");
    		return Optional.ofNullable(file);
    	})
    	.filter(file->file.isPresent())
    	.doOnNext(file->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	.doOnNext(file->{
    		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    		AssayReportExcel obj_report = new AssayReportExcel(file.get(), this.viewScope);
    		obj_report.setDateTimeFormatter(
    				DeXipherSettings.getInstance().getDateTimeFormatter(), 
    				DeXipherSettings.getInstance().getDateFormatter());
    		obj_report.setfullColumnMode(DeXipherSettings.getInstance().getDexipher_show_all_sample_columns());	    		
    		//#474 - [CR20190417-2.7.7] 增Export Excel-Summary Result Tab formula欄位，若為定性Assay資訊
    		obj_report.setProtocol(this.protocol);
    		
			obj_report.Report_Create(assay, this.sortedRecords,  // #381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
					Integer.parseInt(tf_minmdcount.getText().isEmpty()?"0":tf_minmdcount.getText()), 
					Float.parseFloat(tf_maxreplicate.getText().isEmpty()?"0":tf_maxreplicate.getText()));
			
			UICoordinator.getInstance().getLogSummary().assayExportExcelLog(assay);
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(file->UICoordinator.getInstance().hideWaitingMasker())
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to export assay xlsx", ex);
    	})
    	.retry()
    	.subscribe();
    }
    
    private void registerAction_masterTable() {
		JavaFxObservable.valuesOf(tb_reporttable.getSelectionModel().selectedItemProperty())		
		.subscribe(item->{
			//plate.setVisible(true);
			wellPhoto.setVisible(false);
			detailRecords.clear();
			detailRecords.addAll(item.getChildItems());
			
			if (!item.getChildItems().isEmpty()) tb_detail.getSelectionModel().select(0);
		});
		
	}
	
    private void registerAction_detailTable() {
		JavaFxObservable.valuesOf(tb_detail.getSelectionModel().selectedItemProperty())
		.doOnNext(item->{
			wellPhoto.reset();
			wellPhoto.setVisible(true);			
		})
		.doOnNext(this::updateWellImage)
		.subscribe();
		
		
		JavaFxObservable.valuesOf(tb_detail.focusedProperty())
		.subscribe(focused->{
			if (focused && tb_detail.getSelectionModel().getSelectedIndex()>=0) {
				wellPhoto.setVisible(true);
			}
		});

	}
    /***
    private void registerAction_maxReplicateTF() {
    	
    	tf_maxreplicate.getStyleClass().add("input-check");
    	
    	JavaFxObservable.changesOf(tf_maxreplicate.textProperty())
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			String text = resp.getNewVal();
			//System.out.println("Max Replicate MFI CV : " + text);
			if(text.isEmpty()) {
				//double num = 0;				
				tf_maxreplicate.pseudoClassStateChanged(errorCss, false);
			}
			else {
				try {					
					//double num = Double.parseDouble(text);
					Integer.parseInt(text);
					tf_maxreplicate.pseudoClassStateChanged(errorCss, false);
				}
				catch(Exception NumberFormatException) {
					tf_maxreplicate.pseudoClassStateChanged(errorCss, true);
				}
			}
			
			//this.tb_reporttable.refresh();

		});
    }
    ***/
    /***
    private void registerAction_minMDCountTF() {
    	
    	tf_minmdcount.getStyleClass().add("input-check");
    	
    	JavaFxObservable.changesOf(tf_minmdcount.textProperty())
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			String text = resp.getNewVal();
			//System.out.println("Min MD Count : " + text);
			if(text.isEmpty()) {
				int num = 0;
				tf_minmdcount.pseudoClassStateChanged(errorCss, false);
			}
			else {
				try {
					int num = Integer.parseInt(text);				
					tf_minmdcount.pseudoClassStateChanged(errorCss, false);

				}
				catch(Exception NumberFormatException) {
					tf_minmdcount.pseudoClassStateChanged(errorCss, true);
				}
			}			
		});
    }
    ***/
    private void registerAction_btnSelectWell() {
    	
    	JavaFxObservable.actionEventsOf(btnSelectWell)
    	.subscribe(ae->{
    		platePopup.show(btnSelectWell,PopupVPosition.BOTTOM, PopupHPosition.RIGHT, -30, -15);
    	});
    }
    
    public Label getTitleLabel() {
		return titleLabel;
	}

	public void setTitleLabel(Label titleLabel) {
		this.titleLabel = titleLabel;
	}
	
	private void updateTitleMessage() {
		if (null==titleLabel) return;
		if (null==assay) return;
		
		//#362 - scope setting for protocol 
		//String msg = "";
		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		//if (this.viewScope<0) {
		//	msg = I18N.get("assays.report.title_all_frame", assay.getRawAssay().getAssayName()); //#393: 多國語言修正
		//} else {
		//	msg = I18N.get("assays.report.title_radius", assay.getRawAssay().getAssayName(), String.valueOf(this.viewScope)); //#393: 多國語言修正
		//}
		
		//#583 - Assay Report畫面，移除well scope資訊，多重覆表格，欄位自動填滿寬度
		//#602 - 視窗多國語系修改
		//msg = I18N.get("assays.report.title_all_frame", assay.getRawAssay().getAssayName()); //#393: 多國語言修正
		titleLabel.textProperty().bind(I18N.createStringBinding("assays.report.title_all_frame", assay.getRawAssay().getAssayName())); //#393: 多國語言修正		
	}
	
	/**
	 * 根據assay id, 從server端下載完整資料
	 * @param assayId
	 */
	private void readAssayDataformServer(String assayId) {
    	
    	if (null != queryDisposable) queryDisposable.dispose();
    	
    	// init. frame pattern object
    	/*
 		DeXipherSettings settings = DeXipherSettings.getInstance();
 		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
 		String patternName = settings.getReader_frame_pattern();
 		framePattern = reader.getFramePatternFactory().get(patternName); 
		//set well center to (0,0)
		framePattern.setCx(0);
		framePattern.setCy(0);
		//calculate each frame's position
		framePattern.calculate();
		*/
		
    	queryDisposable = Observable.just(assayId)
    	.observeOn(Schedulers.io())
    	.map(id->{
        	ServerSettings serverSetting = server.getServerSetting();
        	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    		this.lowBeadCount = serverSetting.getLowBeadCount();
    		
    		Assay assay = server.findAssayResult(id,-1,lowBeadCount);    		
    		
        	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定    		
    		this.viewScope = server.getViewScope(serverSetting, assay.getAnalyzerType());    		
    		logger.debug("view scope:{}, bead valid count:{}", this.viewScope, this.lowBeadCount);
    		    		
    		String patternName = assay.getRawAssay().getFramePattern();
    		if (null==patternName||patternName.isEmpty()) {
    	 		DeXipherSettings settings = DeXipherSettings.getInstance();    	 		
    	 		patternName = settings.getReader_frame_pattern();
    		}
    		logger.debug("pattern name:{}", patternName);
    		
    		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
    		this.framePattern = reader.getFramePatternFactory().get(patternName); 
    		//set well center to (0,0)
    		this.framePattern.setCx(0);
    		this.framePattern.setCy(0);
    		//calculate each frame's position
    		this.framePattern.calculate();
    		
    		return assay;
    	})
    	.doOnNext(this::updateAssayInfo)  
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(this::updateSamplesOnPlateUI)
    	.observeOn(Schedulers.io())
    	.flatMap(assay->buildAssayReportItemsRx(assay)) //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    	.observeOn(JavaFxScheduler.platform())
    	.doOnSubscribe(d->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	//#560  - 在assay history中，查看某一筆ruo assay的data，若相關的protocol無權限，可以導致等待畫面無法退出
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to load assay details", ex);
    	})
    	.doOnComplete(()->{
    		if (!reportRecords.isEmpty()) {
    			tb_reporttable.getSelectionModel().select(0);
    		} else {
    			this.detailRecords.clear();
    		}
    		
    		updateTitleMessage();
    		//#360 -  dilution for RUO/MD quantitative
    		showReportTableColumn();
    		UICoordinator.getInstance().hideWaitingMasker();
    	})
    	.subscribe(reportRecords::add); 			
    }
    
    private Protocol findAssayProtocol(Assay assay) {
    	String protocolId = "";
    	Protocol protocol = null;
    	switch(assay.getAnalyzerType()) {
		case QUALITATIVE_PROTOCOL:
		case QUANTITATIVE_PROTOCOL:
			protocolId = assay.getAnalyzerID();
	    	protocol = server.findProtocolByID(protocolId);			
			break;
    	}
    	return protocol;
    }
    
    private void updateAssayInfo(Assay assay) {
    	this.assay = assay;
    	this.calibParam = new CalibrationParameter();
    	this.calibParam.setSlope(assay.getRawAssay().getCalibrationFactor());
    	this.calibParam.setIntercept(assay.getRawAssay().getCalibrationBlank());
    	logger.debug("calib param:{}, {}", this.calibParam.getSlope(), this.calibParam.getIntercept());
    	this.protocol = findAssayProtocol(assay);
    	// build a map for searching
    	if (protocol != null) {
    		protocol.getBeadDefs().forEach(beadDef->{
				beadDefMap.put(beadDef.getMaskId(), beadDef);
    		});
    	}
    }
    
    private void updateSamplesOnPlateUI(Assay assay) {
		List<AssaySample> sampleList = assay.getAssaySamples();
		if(null != sampleList) {
			plateItemList = AssayConvUtil.assaySample2SelectedItem(sampleList);
    		//plateUI.reloadSelectedItem(plateItemList);
			plateUIController.setSelectItem(plateItemList);
		}
    }    
    
    private Observable<ReportTableItem> buildAssayReportItemsRx(Assay assay) {    	
    	return Observable.fromIterable(assay.getAssaySamples())
    	.flatMap(this::buildSampleReportItemsRx,2);
    }
    
    //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    private Map<String, ReportTableItem> buildSampleReportItem(AssaySample sample, List<BeadFilterResult> resultList) {
    	
    	Map<String, ReportTableItem> records = new HashMap<>();  
    	
    	for (BeadFilterResult result: resultList) {
    		AssayWell well = result.getWell();
    		String beadCode = result.getCode();
    		ERecognitionVersion ver = result.getVersion();
    		List<Bead> list = result.getData();
    		
			//#364 - v6/v7 coexistence, 用bead和version建立key
			String key = AssayConvUtil.buildBeadVersionKey(beadCode, ver);
			//檢查此bead號碼的項目，是否已經存在
			ReportTableItem record = records.get(key); //#364 - v6/v7 coexistence
			//若此項目不存在，建立一個主報告項目，並加入查詢表中
			if (null==record) {
				record = new ReportTableItem();
				records.put(key, record); //加入查詢表中  //#364 - v6/v7 coexistence
				record.setSample(sample);
				record.setSampleDesc(sample.getSampleDesc());
				record.setBeadCode(beadCode);
				String picode = server.bead2PiCode(beadCode, ver); //#364 - v6/v7 coexistence
				record.setPiCode(picode); //#364 - v6/v7 coexistence
				record.setWellType(sample.getWellType().name()+" "+sample.getWellSN());
				record.SampleDescProperty().set(sample.getSampleDesc());
				ProtocolBeadDef beadDef = beadDefMap.get(picode); //#364 - v6/v7 coexistence
				if (null != beadDef) {
					record.setBeadType(beadDef.getBeadType().name());
					record.setBeadDesc(beadDef.getBeadDesc());
				}
				record.setSpecimenID(sample.getSpecimenId());
				record.setCancerType(sample.getCancerType());
				record.setPatientName(sample.getPatientName());
				record.patientDOBProperty().set(ObjectConverter.convert(sample.getPatientDOB(), LocalDate.class));
			}
			//將此bead號碼出現的well、beads的資訊，儲存至項目中，供子表顯示細節
			record.addChildItem(well, list); //#364 - v6/v7 coexistence    		
    	}
    	
    	return records;
    	   	
    }
    
    //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    /**
     * 建立sample的報告項目,  每一種bead號碼代表報告上一個項目(row item)
     * <br>
     * sample可能包含多個well(多重覆)，需一併統計
     * 
     * @param sample
     * @return
     */
    private Observable<ReportTableItem> buildSampleReportItemsRx(AssaySample sample) {    	
    	return Observable.just(1)
    	.observeOn(Schedulers.io()) 
    	.map(e->{
			logger.debug("assay {},{}", sample.getWellType(), sample.getWellSN());		
			
	    	FramePattern pattern = this.framePattern;
	    	int range = this.viewScope;
	    	int count = this.lowBeadCount; 
			
	    	List<BeadFilterResult> assayBeadsResult = new ArrayList<>();     	
	    	for (AssayWell well: sample.getAssayWells()) {
	    		List<BeadFilterResult> wellBeadsResult = AssayConvUtil.filterWellBeads(well, pattern, range, count);
	    		assayBeadsResult.addAll(wellBeadsResult);
	    	}
	    	
	    	return buildSampleReportItem(sample, assayBeadsResult);
    	})
    	// 計算項目欄位，並發射出去
    	.flatMap(records->Observable.fromIterable(records.values()))
    	.doOnNext(item->item.calculate(this.calibParam));
    }
    

    private void init_platePopup() {

    	this.platePopup = new JFXPopup();
    	
    	plateUIController = Assays_report_plateUIController.create();
    	Pane plateUIPane = plateUIController.getRootPane();

    	platePopup.setPopupContent(plateUIPane);
    }
    
    private void registerAction_platePopup() {
    	if (null != plateUIController) {
			wellSubDisp = plateUIController.getWellSubject()
			.subscribe(wellIdx->{
				platePopup.hide();
				if (wellIdx>=0) {
					logger.debug("select well:"+wellIdx);
					setSelectWell(wellIdx);
				}
			});
    	}
    }
    
    public void showPictureDetailDialog(ReportTableItem item, int frameIdx) {
    	String rawAssayId = assay.getRawAssayId();
		int wellIdx = item.getAssayWell().getWellIdx();
		ERecognitionVersion beadVersion = item.getAssayWell().getVersion();
		Map<String, List<Bead>> beadData = new HashMap<>();		
		beadData.put(String.valueOf(item.getBeadCode()), item.getBeads());		
		
		PictureDetailController pictureDetailController = PictureDetailController.create();
		// pictureDetailController.setParenet(this.Parent_Controller);
		pictureDetailController.setFrameData(rawAssayId, wellIdx, frameIdx, calibParam, beadVersion, beadData);

		ChildWindow childWindow = new ChildWindow(workspace);

		//String title = MessageFormat.format("Frame #{0}", frameIdx);
		//childWindow.getTitleLabel().textProperty().set(title);
		//#602 - 視窗多國語系修改
		childWindow.getTitleLabel().textProperty().bind(I18N.createStringBinding("common.frame_title", frameIdx));


		childWindow.setContent(pictureDetailController);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.WIDTH_HEIGHT_RATIO, 1.55);
		workspace.addChildWindow(childWindow);

	}

    private File selectFilePath(String Title_Name, String DefaultName) {
    	FileChooser fileChooser = new FileChooser();
    	
    	//
    	fileChooser.setTitle(Title_Name);
    	fileChooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	fileChooser.setInitialFileName(DefaultName);
    	fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel files (*.xlsx)", "*.xlsx"));
    	
    	//
    	File file = fileChooser.showSaveDialog(UICoordinator.getInstance().getMainStage());
        if (file != null) {
        	logger.debug("export excel file: {}", file.getPath());
        	DeXipherPrefs.setRecentFolder(file.getParent());
            return file;
        } else {
        	return null;
        }
    } 
    
    //
    public void setAssayInfo(String assayId) {
		readAssayDataformServer(assayId);
    }
    
    public void clearPlateChildrenNode(Node page) {
    	gd_root.setDisable(false);
    }
    
    public void setSelectWell(int wellIdx) {
    	
    	this.tb_reporttable.getSelectionModel().clearSelection();
    	this.detailRecords.clear();
    	
		wellPhoto.setVisible(false);
    	
		logger.debug("well({}) selected", wellIdx);
		
		Optional<ReportTableItem> optionalItem = sortedRecords
		.stream()
		.filter(record->{
			for (ReportTableItem item: record.getChildItems()) {
				if (item.getAssayWell().getWellIdx()==wellIdx) {
					return true;
				}
			}
			return false;
		})
		.findFirst();
		
		if (optionalItem.isPresent()) {
			ReportTableItem item = optionalItem.get();
			this.tb_reporttable.getSelectionModel().select(item);
			this.tb_reporttable.scrollTo(item);
			Platform.runLater(() -> tb_reporttable.requestFocus());
		}
    }
    
    public void showReportTableColumn() {

    	/*
    	ReportDataField obj = server.getLoginUser().getReportDataField();		
    	if(obj==null) {
    		obj = new ReportDataField();
    		obj.setSampleDesc(true);
	    	obj.setMicroDiscType(true);
	    	obj.setMicroDiscDesc(true);
	    	obj.setMfi_cv(true);
	    	obj.setMfi_sd(true);
	    	obj.setPatientName(true);
	    	obj.setPatientDOB(true);
	    	obj.setCancerType(true);
	    	obj.setSpecimenID(true);
	    	obj.setDilution(false); //#360 -  dilution for RUO/MD quantitative
	    	obj.setScanType(true);  //#364 - v6/v7 coexistence 
    	}
    	*/
    	
    	// #545 - 點擊”Data”，出現的Assay訊息視窗中，表格中Portal功能相關的欄位，應與System中Portal選項開啟與否同步顯現或隱藏
    	// #548 - 增加欄位”πCode Analyte”顯示”Blank, Analyte…”，並增加欄位”πCode Description”，拿掉欄位”Scan type”(V8)，Portal功能相關的欄位，與system中Portal選項開啟與否同步顯現或隱藏    	
    	scanTypeTableColumn.setVisible(false);  //#364 - v6/v7 coexistence 
    	if (DeXipherSettings.getInstance().getDexipher_show_all_sample_columns()) {
        	tc_cancertype.setVisible(true);
        	tc_patname.setVisible(true);
        	tc_patDOB.setVisible(true);        	
    	} else {
        	tc_cancertype.setVisible(false);
        	tc_patname.setVisible(false);
        	tc_patDOB.setVisible(false);        	
        	//#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
	    	//dilutionTableColumn.setVisible(false);
    	}
    	
    	//#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
    	//#360 -  dilution for RUO/MD quantitative
    	if (null!=this.assay) {
    		EAnalyzerType type = this.assay.getAnalyzerType();
    		switch(type) {
			case QUANTITATIVE_KIT:
			case QUANTITATIVE_PROTOCOL:
				dilutionTableColumn.setVisible(true);
				break;
			default:
		    	dilutionTableColumn.setVisible(false);
				break;        		
    		}
    	}    		

    }
    
	//====================================================
	//
	// implement IChildWindowContent interface
	//
	//====================================================
    private Workspace workspace;
//	@Override
//	public void setWorkspace(Workspace workspace) {
//		this.workspace = workspace;
//
//		showReportTableColumn();
//	}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {	
		this.workspace = workspace;

		showReportTableColumn();
	}

	@Override
	public int onWindowRemoved() {
		if (null!=wellSubDisp && !wellSubDisp.isDisposed()) {
			wellSubDisp.dispose();
		}
		return 0;
	}

	//====================================================
	//
	// ReportFieldCheckTableCell
	//
	//====================================================
	private enum ReportFieldType {
		BeadCount,
		MfiCV
	};
	
	class ReportFieldCheckTableCell extends TableCell<ReportTableItem, Number> {

		private ReportFieldType type;
		private StringProperty check;

		public ReportFieldCheckTableCell(ReportFieldType type, StringProperty check) {
			this.getStyleClass().add("input-check");
			this.type = type;
			this.check = check;
		}

		@Override
		public void updateItem(Number item, boolean empty) {
			super.updateItem(item, empty);
			//setText(empty ? null : item.toString());
			setText(empty ? null : String.valueOf(item.intValue()));

			if (!empty) {
				ReportTableItem reportItem = (ReportTableItem) this.getTableRow().getItem();
				if (null != reportItem) {					
					boolean error = false;
					try {
						switch (type) {
						case BeadCount: {
							int threshold = Integer.parseInt(check.getValue());
							if (this.getTableView()==tb_reporttable) {
			                    List<ReportTableItem> childItems = reportItem.getChildItems();
			                    Optional<ReportTableItem> result = childItems.stream()
			                    		.filter(childItem->(childItem.getBeadCount()<threshold))
			                    		.findFirst();
			                    if (result.isPresent()) error = true;
							} else {
								if (reportItem.getBeadCount() < threshold) error = true;								
							}							
						}
							break;
						case MfiCV: {
							double threshold = Double.parseDouble(check.getValue());
							//fix issue: #263, if (MaxMFICV > threshold) show red 
							if ( (0!=threshold) && (reportItem.getMfiCV()>threshold) ) error = true;
						}						
							break;
						}
					} catch (Exception e) {
						//logger.error(e.getMessage(), e);
					}

					this.pseudoClassStateChanged(errorCss, error);
				}
			}
		}
	}
	
    public static void showChildWindow(Workspace ws, String assayId, String assayName) {
    	
    	Assays_reportController controller = Assays_reportController.create();
    	controller.setAssayInfo(assayId);
			
		ChildWindow childWindow = new ChildWindow(ws);

		controller.setTitleLabel(childWindow.getTitleLabel());
			
		childWindow.setContent(controller);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.05);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.05);
		ws.addChildWindow(childWindow);		
			
    }
	
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static Assays_reportController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		Assays_reportController controller = loader.<Assays_reportController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
