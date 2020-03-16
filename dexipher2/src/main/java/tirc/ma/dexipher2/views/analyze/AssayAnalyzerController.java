package tirc.ma.dexipher2.views.analyze;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.rxjavafx.sources.Flag;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.plate.PlateScanProgressController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUIEventListener;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.components.specimen.SampleMemoTableController;
import tirc.ma.dexipher2.components.specimen.SampleMemoTableItem;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.BeadConvUtil;
import tirc.ma.dexipher2.tools.DateUtil;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.StatusBarHelper;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.WellDetailController;
import tirc.ma.dexipher2.views.assay.IAssayEditOper;
import tirc.ma.dexipher2.views.StatusBarHelper.MessageLevel;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.report.Assays_reportController;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EExpiredFlag;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone.RBHealthType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.FrameScanResult;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.PlateScanOperator;
import tirc.ma.reader.PlateScanProgress;
import tirc.ma.reader.PlateScanSetting;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.WellScanResult;
import tirc.tool.rdbasst.ObjectConverter;

public class AssayAnalyzerController  {
	
	private static final Logger logger = LoggerFactory.getLogger(AssayAnalyzerController.class);
	
	private static int BEAD_VALID_COUNT = 4;
	
    @FXML
    private AnchorPane rootPane;
    
    @FXML
    private Pane infoPane;
           
    @FXML
    private StackPane sampleDescPane;
        
    @FXML
    private Label assayNameLabel;

    @FXML
    private Label assayTypeLabel;

    @FXML
    private Label assayName;

    @FXML
    private Label assayType;

    @FXML
    private Button btnCtrl;
    
    @FXML
    private Button btnRawData;
        
    @FXML
    private Pane buttonPane;
    
    //#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
    @FXML
    private Button editBtn;
            
    private AnalyzeWorkspaceController workspace;
    private PlateScanLayoutController plateLayoutController;    
    private PlateUI plateUI;
    private PlateScanProgressController progressController;
    private PreviewController previewController;
    private Button previewBtn; 
    private JFXPopup previewPopup;    
    
	private ReaderManager reader;
    private ServerManager server;
    private Assay curAssay;
     
    private HashMap<Integer, AssayWell> wellScanResultHistory = new HashMap<>();
        
	private SampleMemoTableController sampleMemoTableController;
	
    private List<Integer> unscannedWellList = new ArrayList<>();
    private int totalWellCount = 0;
    
    private enum RunButtonType {
    	INIT,
    	RUN,
    	STOP,
    	SUBMIT,
    	FINISHED,
    	UNKNOWN
    }
    
    private ObjectProperty<RunButtonType> runButtonType = new SimpleObjectProperty<>();

    // 當觸發表格事件時，是否要更新plate畫面
	private boolean update_plate_selection = true; 
    
	// 是否需要檢查sample的update事件
	private boolean check_sample_update_event = false;
		
	@FXML
	private void initialize() {
		logger.debug("AssayAnalyzerController initialize");		
		
		reader = UICoordinator.getInstance().getReaderManager();
		server = UICoordinator.getInstance().getServerManager();
		
		//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
		this.btnRawData.setVisible(false);
		
		init_plateLayoutController();
		init_language();				
		init_sampleMemoTable();
    	
		setup_ui_privilege();

		registerAction_plateUI();
		registerAction_btnCtrl();
		registerAction_btnRawData();
		registerAction_sampleMemoTable();
	
		//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
		registerAction_editBtn();
		registerAction_runState();
		
		refreshButtonStatus(null);
		//runButtonType.set(RunButtonType.INIT); //set default button type       	
    		
    	
	}

	private void init_plateLayoutController() {
		this.plateLayoutController =  PlateScanLayoutController.create();
	    this.plateUI = plateLayoutController.getPlateUI();
	    this.progressController = plateLayoutController.getProgressController();
	    this.previewController = plateLayoutController.getPreviewController();
	    this.previewBtn = plateLayoutController.getPreviewBtn(); 
	    this.previewPopup = plateLayoutController.getPreviewPopup();

		Pane plateLayoutPane = plateLayoutController.getRootPane();
		AnchorPane.setTopAnchor(plateLayoutPane, 0.0);
		AnchorPane.setRightAnchor(plateLayoutPane, 0.0);
		AnchorPane.setBottomAnchor(plateLayoutPane, 0.0);
		AnchorPane.setLeftAnchor(plateLayoutPane, 0.0);
		rootPane.getChildren().add(plateLayoutPane);
		
		plateLayoutController.addInfoPane(infoPane);	    
	}
	
	private void setup_ui_privilege() {
		if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Run_Run)) {
    		buttonPane.getChildren().remove(this.btnCtrl);    	
    	}
	}
	
	private void init_language() {
		assayNameLabel.textProperty().bind(I18N.createStringBinding("run.assay_name_label"));
		assayTypeLabel.textProperty().bind(I18N.createStringBinding("run.assay_type_label"));
		btnRawData.textProperty().bind(I18N.createStringBinding("run.raw_button"));
		//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
		editBtn.textProperty().bind(I18N.createStringBinding("run.edit_button"));
	}
	
	private void init_sampleMemoTable() {
		sampleMemoTableController = SampleMemoTableController.create();
		Pane pane = sampleMemoTableController.getRootPane();
		sampleDescPane.getChildren().add(pane);
	}
	
	private void updateSampleCancerList() {
		Observable.just(1)
		.observeOn(Schedulers.io())
		.map(n->server.getAllCancerType())
		.doOnError(ex->logger.error("failed to get cancer list", ex))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(result->{
			//#581 - Assay編輯畫面，Cancel Type不允許使用者輸入
			List<String> data = new ArrayList<>();
			data.add("");
			data.addAll(result);
			//使用combox.setAll, combox.addAll似乎有Bug
			sampleMemoTableController.getCancerItems().setAll(data); 
			
		});		
	}
	
	private void registerAction_sampleMemoTable() {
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
		
		JavaFxObservable.changesOf(sampleMemoTableController.getTableModel())
		.doOnNext(changes->{
			
			//不需檢查sample update,例如table初使化時
			if (!check_sample_update_event) return;
			
			if (Flag.UPDATED!=changes.getFlag()) return;
			
			SampleMemoTableItem item = changes.getValue();
			
			//檢查內容是否有變更			
			if (!item.isChanged()) return;
			
			//內容變更，上傳sample description
			try {
				AssaySample sample = new AssaySample();
				sample.setAssayId(curAssay.getId());
				sample.setId(item.getSampleId());
				sample.setSampleDesc(item.descProperty().get());
				sample.setSpecimenId(item.specimenProperty().get());
				sample.setCancerType(item.cancertypeProperty().get());
				sample.setPatientName(item.patientnameProperty().get());
				
				//#551 - 所有時區統一美式顯示:”月/日/年,時間				
				if (null!=item.dayofbirthProperty().get()) {
					LocalDate date = item.dayofbirthProperty().get();
					sample.setPatientDOB(ObjectConverter.convert(date, String.class));
				} else {
					sample.setPatientDOB(null);
				}

				sample.setDilution(item.dilutionProperty().get());	//#360 -  dilution for RUO/MD quantitative			
				server.updateAssaySampleDesc(sample);
				item.commit(); //確認變更
			} catch (Exception ex) {
				item.restore(); //發生例外，還原上一次的內容
				throw ex;
			}			
		})
    	.doOnError(ex->{
			ErrorMessage msg = ErrorDefTable.getMessage(ex);			
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex);
			} else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}
    	})
    	.retry()
		.subscribe();		
	}

	
	
	private void resetBackgroundIcon() {
    	Image wellBgImg = WellTypeDesc.EMPTY_WELL.image();
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		plateUI.setBackgroundIcon(i, wellBgImg, Plate96Info.Index2Name(i), true);
    	}		
	}
		
	private List<SelectedItem> lastSelectedItems = null;
	
	private void registerAction_plateUI() {
		plateUI.setEventListener(new PlateUIEventListener() {
			public void onInsert(List<SelectedItem> items) {
			}

			public void onDelete(List<SelectedItem> items) {
			}

			public void onCleanSelection() {
			}

			public void onSelection(List<SelectedItem> items) {
				if (1 != items.size()) {
					Platform.runLater(() -> {
						plateUI.cancelSelection();
						if (lastSelectedItems != null && lastSelectedItems.size() == 1 && items.size() == 2) {
							for (int i = 0; i < items.size(); i++) {
								if (items.get(i).wellIdx == lastSelectedItems.get(0).wellIdx) {
									items.remove(i);
									break;
								}
							}
							plateUI.addSelection(items.get(0).wellIdx);
							doOnSelection(items);
						}
					});
				} else {
					doOnSelection(items);
				}
			}
		});
	}	
    
    private void doOnSelection(List<SelectedItem> items) {
    	lastSelectedItems = new ArrayList<SelectedItem>(items);
    	
    	SelectedItem item = items.get(0);
		
		//根據選擇的well，選擇table項目
    	TableView<SampleMemoTableItem> table = sampleMemoTableController.getTable();
    	SampleMemoTableItem result = sampleMemoTableController.findSampleMemo(item);
    	if (null != result) {
    		update_plate_selection = false; //不需要更新plate畫面
	    	table.getSelectionModel().select(result);
		} 
		
		AssayWell well = wellScanResultHistory.get(item.wellIdx);
		EAssayWellStatus wellStatus = well.getStatus();
						
		if (null!=well && wellStatus.getHasPic()) {
			showWellDetailDialog(well);
		}
    }
		
	/**
	 * 取得校正參數
	 * @param rawAssay 參考的rawAssay物件
	 * @return 若rawAssay不為null，傳回rawAssay儲存的校正參數值; 若為rawAssay為null，傳回機器內建參數值 
	 */
	private CalibrationParameter getCalibParameter(RawAssay rawAssay) {
		if (null==rawAssay) {
			return reader.calibrationProeprty().get();
		} else {
			CalibrationParameter param = new CalibrationParameter();
			param.setSlope(rawAssay.getCalibrationFactor());
			param.setIntercept(rawAssay.getCalibrationBlank());
			return param;
		}
	}

	private void showWellDetailDialog(AssayWell well) {

		WellDetailController wellDetailController = WellDetailController.create();

		wellDetailController.reset();

		int wellIdx = well.getWellIdx();

		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		wellDetailController.setWellData(curAssay, well);

		ChildWindow childWindow = new ChildWindow(this.workspace);
		//#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		//#413- [CR20190417-1.3.2] 移除 顯示Bead 資訊的Version 列欄位
		String desc = String.format("%s", Plate96Info.Index2Name(wellIdx));
		childWindow.getTitleLabel().textProperty().bind(I18N.createStringBinding("well_detail.title", desc));
		
		childWindow.setContent(wellDetailController);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.WIDTH_HEIGHT_RATIO, 1.55);
		workspace.addChildWindow(childWindow);
				
	}
	
	
	private void registerAction_runState() {
		//update button state		
		JavaFxObservable.valuesOf(runButtonType)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(type->{
			switch(type) {
			case INIT:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.run_button"));
				this.btnCtrl.setDisable(true);	
				this.btnRawData.setDisable(true);				
				break;				
			case RUN:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.run_button"));
				this.btnCtrl.setDisable(false);
				this.sampleMemoTableController.setEditable(true);
				this.btnRawData.setDisable(true);
				break;
			case STOP:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.stop_button"));
				this.btnCtrl.setDisable(false);				
				this.sampleMemoTableController.setEditable(true);
				this.btnRawData.setDisable(true);
				this.editBtn.setDisable(true);
				break;
			case SUBMIT:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.submit_button"));
				this.btnCtrl.setDisable(false);				
				this.sampleMemoTableController.setEditable(true);
				this.btnRawData.setDisable(false);
				break;
			case FINISHED:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.finish_button"));
				this.btnCtrl.setDisable(true);
				this.sampleMemoTableController.setEditable(false);
				this.btnRawData.setDisable(false);
				break;
			case UNKNOWN:
				this.btnCtrl.textProperty().unbind();
				this.btnCtrl.textProperty().bind(I18N.createStringBinding("run.run_button"));
				this.btnCtrl.setDisable(true);
				this.sampleMemoTableController.setEditable(false);
				this.btnRawData.setDisable(true);
				break;
			}
		});
	}
	
			
	//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
	private void registerAction_editBtn() {
		JavaFxObservable.actionEventsOf(editBtn)
		.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.flatMap(ae->{		
			WorkspaceID wsId = AssayConvUtil.getWorkspaceId(curAssay.getRawAssay().getCreateType());
			WorkspaceController workspace = UICoordinator.getInstance().getWorkspaceController(wsId);
			IAssayEditOper editor = (IAssayEditOper)workspace;
			return editor.editRx(curAssay.getId(), curAssay.getAnalyzerID())
					.observeOn(JavaFxScheduler.platform())
					.doOnNext(e->this.clear())
					.doOnNext(e->UICoordinator.getInstance().switchWorkspace(wsId, null));
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->UICoordinator.getInstance().hideWaitingMasker())
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to edit assay", ex);
		})
		.retry()
		.subscribe();

	}

	
	//====================================================
	// Scan Plate
	private void registerAction_btnRawData() {
		JavaFxObservable.actionEventsOf(btnRawData)
		.subscribe(ae->{
			
	    	Assays_reportController.showChildWindow(workspace, 
	    			curAssay.getId(), 
	    			curAssay.getRawAssay().getAssayName());
              	    						
		});
	}
	
	private void registerAction_btnCtrl() {

		
				
		JavaFxObservable.actionEventsOf(this.btnCtrl)
    	.flatMap(ae->{    		
    		switch(runButtonType.get()) {
			case RUN:
				return analyzeAssay();
			case STOP:
				return stopAnalyzing();
			case SUBMIT:
				return submitAssay();
			default:
				return Observable.empty();
    		}    		    		
    	})
		.retry()
		.subscribe();		
	}

	//assay執行條件暫存值
	private boolean assayParam_calibExpired = false;
	private int assayParam_calibExpiredDays = 0;  //#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時
	
	/**
	 * 檢查目前的assay,狀態是否允許執行
	 */
	private Observable<Boolean> checkAssayRunStatus() {
		
		return refreshAssayStatus()
		.doOnNext(n->logger.debug("checkAssayRunStatus"))
		.observeOn(JavaFxScheduler.platform())
		.map(assay->{
			switch(assay.getStatus()) {
			case EDIT_COMPLETED:
			case SUSPEND:
				return true;
			default:
				logger.error("assay({}) disallowed to run due to incorrect state({})", assay.getRawAssay().getAssayName(), assay.getStatus().name());
				String title = I18N.get("dialog.title.error");
				String content = "Failed to analyze due to the incorrect state."; //I18N.get("dialog.content.assay_expired"); //TODO
				DialogUtil.showErrorDialog(title, null, content, null);
				return false;			
			}
		})
		.filter(allowRun->allowRun);
	}
	
	private Observable<?> showPlateReadyDialog() {
		return Observable.just(1)		
		.map(n->{
			String title = I18N.get("dialog.title.confirm");
			String content = I18N.get("dialog.content.prepare_processing"); 
			return DialogUtil.showConfirmDialog(title, null, content);				
		})
		.filter(opt->(opt.isPresent() && ButtonType.CANCEL!=opt.get()));
	}
	
	/**
	 * 檢查是否分析儀已接上且就緒
	 */
	private Observable<Boolean> checkReaderReady () {
		return Observable.just(1)		
		.doOnNext(n->logger.debug("checkReaderReady"))
		.observeOn(Schedulers.io())		
		.map(n->UICoordinator.getInstance().isReaderBusy())
		.observeOn(JavaFxScheduler.platform())
		.filter(readerBusy->{
			if (readerBusy) {
				logger.warn("reader is not available to analyze");
				String title = I18N.get("dialog.title.warn");
				String content = I18N.get("dialog.content.reader_not_ready");
				DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content);				
			}
			return !readerBusy;
		});
	}
	
	/**
	 * 檢查本機的儲存空間是否足夠
	 */
	private Observable<Boolean> checkLocalStorageCapacity() {
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkLocalStorageCapacity"))				
		.observeOn(Schedulers.io()) 
		.map(n->{
			DeXipherSettings setting = DeXipherSettings.getInstance();
			File root = DeXipherUtil.getRootFolder(setting.getReader_image_location());
			return DeXipherUtil.isStorageCapacityWarning(root, setting.getDexipher_storage_capacity_warning());
		})
		.observeOn(JavaFxScheduler.platform())
		.filter(warning->{
			if (warning) {
				logger.error("local storage capacity is low");
				String title = I18N.get("dialog.title.error");
				String content = I18N.get("dialog.content.local_storage_capacity_low");
				DialogUtil.showErrorDialog(title, null, content, null);				
			}
			return !warning;
		});		
	}

	/**
	 * 檢查伺服器的儲存空間是否足夠
	 */
	private Observable<Boolean> checkServerStorageCapacity() {
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkServerStorageCapacity"))				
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
		});		
	}

	/**
	 * 檢查使用者是否對assay有寫入的權限
	 */
	private Observable<Boolean> checkWritePermission() {
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkWritePermission"))				
		.observeOn(Schedulers.io())
		.map(n->server.hasWritePermission(curAssay.getId()))
		.observeOn(JavaFxScheduler.platform())
		.filter(writePerm->{
			if (!writePerm) {
				logger.error("user has no write permission to run the assay");
				String title = I18N.get("dialog.title.error");
				String content = I18N.get("dialog.content.no_write_permission");
				DialogUtil.showErrorDialog(title, null, content, null);				
			}
			return writePerm;
		});
	}
	
	/**
	 * 檢查目前連接的儀器，與assay記綠的儀器是否一致
	 */
	private Observable<Boolean> checkReaderSn() {
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkReaderSn"))				
		.observeOn(Schedulers.io())
		.map(n->{
			RBGetInformationDone info = reader.informationProperty().get();
			String curInstrumentSn = info.getInfo(RBInfoGetType.SERIAL_NUMBER);
			if (null==curInstrumentSn) curInstrumentSn = "";
			curInstrumentSn = curInstrumentSn.trim();
			logger.debug("reader sn:{}", curInstrumentSn);
			
			RawAssay rawAssay = curAssay.getRawAssay();			
			String origInstrumentSn = rawAssay.getInstrumentSN();
			if (null==origInstrumentSn) origInstrumentSn = "";
			origInstrumentSn = origInstrumentSn.trim();
			
			logger.debug("assay reader sn:{}", origInstrumentSn);
			
			//new report, ignore checking
			if (EAssayStatus.EDIT_COMPLETED==curAssay.getStatus()) return true;
		
			// check if the sn is the same
			return origInstrumentSn.equals(curInstrumentSn);
		})
		.observeOn(JavaFxScheduler.platform())
		.filter(sameSn->{
			if (!sameSn) {
				logger.error("reader sn mismatch");
				String title = I18N.get("dialog.title.error");
				String content = I18N.get("error.app.reader_mismatch");  //TODO
				DialogUtil.showErrorDialog(title, null, content, null);				
			}
			return sameSn;
		});		
	}
	
	/**
	 * 檢查目前儀器的校正值，是否與assay記綠的校正值一致
	 */
	private Observable<Boolean> checkCalibParam() {		
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkCalibParam"))								
		.observeOn(Schedulers.io())
		.map(n->{
			CalibrationParameter calibParam = reader.calibrationProeprty().get();
			double curCalibFactor = calibParam.getSlope();
			int curCalibBlank = (int)calibParam.getIntercept();	
			logger.debug("reader caib info - calib_factor:{}, calib_blank:{}",curCalibFactor,curCalibBlank);
			
			RawAssay rawAssay = curAssay.getRawAssay();			
			double origCalibFactor = rawAssay.getCalibrationFactor();
			int origCalibBlank = rawAssay.getCalibrationBlank();	
			logger.debug("assay calib info - calib_factor:{}, calib_blank:{}",origCalibFactor,origCalibBlank);
			//如果是新的assay，忽略檢查
			if (EAssayStatus.EDIT_COMPLETED==curAssay.getStatus()) return true;
			
			if (origCalibFactor!=curCalibFactor || origCalibBlank!=curCalibBlank) return false;
			
			return true;
		})
		.observeOn(JavaFxScheduler.platform())
		.filter(sameCalib->{
			if (!sameCalib) {
				logger.error("calibration parameter mismatch");
				String title = I18N.get("dialog.title.error");
				String content = I18N.get("error.app.calib_param_mismatch"); //TODO
				DialogUtil.showErrorDialog(title, null, content, null);
			}
			return sameCalib;
		});		
	}
	/**
	 * 檢查校正參數是否逾期
	 * 	
	 */
	private Observable<Boolean> checkCalibExpired() {
		return Observable.just(1)
		.doOnNext(n->logger.debug("checkCalibExpired"))								
		.observeOn(Schedulers.io())
		.map(n->{
			assayParam_calibExpired = false;	
			assayParam_calibExpiredDays = 0; //#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時
			ServerSettings serverSetting = server.getServerSetting();
			int reminderDays = serverSetting.getReminderStartDays();
			int expiredDays = serverSetting.getCalibrationExpirationDays();
			logger.info("calib reminder days:{}, expired days:{}", reminderDays, expiredDays);
			CalibrationParameter calibParam = reader.calibrationProeprty().get();		
			long calibTime = calibParam.getTimestamp();  //上次校正日期 (ms)		
			long elapsedTime = System.currentTimeMillis()-calibTime; //距上次校正的時間 (ms)		
			int  elapsedDays = (int)TimeUnit.MILLISECONDS.toDays(elapsedTime); //距上次校正的時間 (day)		
			logger.info("calib elapsed days:{}", elapsedDays);						
			int[] params = new int[3];
			params[0] = expiredDays;
			params[1] = reminderDays;
			params[2] = elapsedDays;
			return params;
		})
		.observeOn(JavaFxScheduler.platform())
		.map(params->{
			int expiredDays = params[0];
			int reminderDays = params[1];
			int elapsedDays = params[2];			
			if (elapsedDays<expiredDays && elapsedDays<reminderDays) return true;			
			if (elapsedDays>=expiredDays) {
				int days = elapsedDays-expiredDays;
				logger.warn("calibration has been overdue for {} days",days);
				String title   = I18N.get("dialog.title.confirm");
				String content = I18N.get("dialog.content.calib_expired", days);
				
				//#460 - [CR20190417-2.3.2] 新增 Processing Workspace執行Run功能按鍵時，若偵測儀器已超過預設之校正最大日期，跳出提示畫面時，新增Calibrate Now功能按鍵
				ButtonType okButtonType = new ButtonType(I18N.get("common.ok"));
				ButtonType calibButtonType = new ButtonType(I18N.get("common.calibrate_now"));
				ButtonType cancelButtonType = new ButtonType(I18N.get("common.cancel"), ButtonData.CANCEL_CLOSE);				
				ButtonType[] buttons = {okButtonType, calibButtonType, cancelButtonType };
				
				//#459 - [CR20190417-2.3.1] 修改 Processing Workspace執行Run功能按鍵時，若偵測儀器已超過預設之校正最大日期，跳出提示畫面之顯示字樣，增加一行警示標語-以紅色字體顯
				Label label = new Label(I18N.get("run.assay.calib.warn"));
				label.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
				
				Optional<ButtonType> result = DialogUtil.showCustomDialog(AlertType.CONFIRMATION, title, null, content, label ,buttons, okButtonType);
				if (!result.isPresent() || cancelButtonType==result.get() || calibButtonType==result.get()) {
					logger.warn("calibration is overdue, user abort to run the assay");
					
					//#460 - [CR20190417-2.3.2] 新增 Processing Workspace執行Run功能按鍵時，若偵測儀器已超過預設之校正最大日期，跳出提示畫面時，新增Calibrate Now功能按鍵
					if (calibButtonType==result.get()) {
				    	AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_CALIB);
				    	UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
					}
					return false;
				} 
				//校正值逾期，但使用者仍想繼續執行
				assayParam_calibExpired = true; //標註校正值為逾期
				assayParam_calibExpiredDays = days; //#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時
				return true;
			} else {
				int days = expiredDays-elapsedDays;
				logger.warn("calibration will be overdue after {} days",days);
				String title   = I18N.get("dialog.title.confirm");
				String content = I18N.get("dialog.content.calib_expire_reminder", days);
				Optional<ButtonType> result = DialogUtil.showConfirmDialog(title, null, content);
				if (!result.isPresent() || ButtonType.CANCEL==result.get()) {
					logger.warn("user abort to run the assay");
					return false;
				} 
				return true;				
			}
		})
		.filter(runAssay->runAssay);
	}

	
	private Observable<?> analyzeAssay() {		
		return Observable.just(1)
		.flatMap(n->showPlateReadyDialog())
		.flatMap(n->checkReaderReady())
		.flatMap(n->checkAssayRunStatus())
		.flatMap(n->checkWritePermission())
		.flatMap(n->checkLocalStorageCapacity())
		.flatMap(n->checkServerStorageCapacity())
		.flatMap(n->checkReaderSn())
		.flatMap(n->checkCalibParam())
		.flatMap(n->checkCalibExpired())
		.flatMap(n->scanPlate())
		.doOnError(ex->{			
			ErrorMessage msg = ErrorDefTable.getMessage(ex);
			// Log
			ELogType logType = (ErrorType.Hardware==msg.getDef().getType())?ELogType.HARDWARE_ERR:ELogType.SOFTWARE_ERR;		
			UICoordinator.getInstance().getLogSummary().runErrorLog(curAssay, msg.getDefaultMessage(), logType);
			
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to analyze", ex);
		});	
	}
	
	private Observable<?> stopAnalyzing() {
		
		btnCtrl.setDisable(true);		

		cancelMonitor.cancel();
				
		// Log
		logger.info("user press the stop button");
		UICoordinator.getInstance().getLogSummary().runPauseLog(curAssay);
		
		return Observable.empty();
	}
	
	
	private Observable<?> submitAssay() {
		ECreateType createType = curAssay.getRawAssay().getCreateType();
		
		if (null==createType) createType = ECreateType.QUICK_READ;
				
		switch (createType) {
		case MD_QUALITATIVE:
		case MD_QUANTITATIVE:
			return submitKitAssay();
		default:
			return submitGeneralAssay();		
		}
	}
	
	//#379: [CR20190104-7#1] Analyze Workspace畫面-MD type Assay，程式檢查specimen id欄位是否輸入
	private List<String> getSampleNamesWithoutSpecimenId() {
		List<String> sampleNames = this.sampleMemoTableController.getTableModel().stream()
		.filter(item->(null==item.getSpecimenID())||(0==item.getSpecimenID().trim().length()))
		.map(item->item.nameProperty().get())
		.collect(Collectors.toList());
		
		return sampleNames;
	}
	//#379: [CR20190104-7#1] Analyze Workspace畫面-MD type Assay，程式檢查specimen id欄位是否輸入
	private boolean isAllSpecimenIdWithValue() {
		List<String> sampleNames = getSampleNamesWithoutSpecimenId();
		if (sampleNames.size()>0) {
			logger.error("failed to submit the assay(specimenId(sample:{}) not inputed)", sampleNames);
			String title = I18N.get("dialog.title.error");
			String names = sampleNames.stream().map(name->I18N.get("run.sample_table_col_name")+": "+name).collect(Collectors.joining("\n","\n","\n"));
			String content = I18N.get("dialog.content.specimen_not_input", names);
			DialogUtil.showErrorDialog(title, null, content, null);		
			return false;
		} else {
			return true;
		}	
	}
	
	private Observable<?> submitKitAssay() {
		return Observable.just(1)
			//#379: [CR20190104-7#1] Analyze Workspace畫面-MD type Assay，程式檢查specimen id欄位是否輸入
			.filter(n->isAllSpecimenIdWithValue()) 
			.observeOn(Schedulers.io())
			//#596 - CR20200206 - enhance kit mapping check
			.map(n->{
				EAnalyzerType analyzerType = getAnalyzerType(curAssay.getRawAssay().getCreateType());
				return server.checkKitAssayExisted(curAssay.getId(),analyzerType);
			})
			.observeOn(JavaFxScheduler.platform())
			.doOnNext(this::showKitEncConfirmDialog)
			// fix issue - add error handling for submitting a kit assay
			.doOnError(ex->{ 				
				DeXipherUtil.logAndShowErrorDialog(logger, "failed to submit a kit assay", ex);
			});
	}
	
	private Observable<?> submitGeneralAssay() {
		return Observable.just(1)
		.observeOn(Schedulers.io())
		.doOnNext(n->server.updateAssayStatus(curAssay.getId(), EAssayStatus.FINISHED))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(n->runButtonType.set(RunButtonType.FINISHED))
		.doOnError(ex->{			
			ErrorMessage msg = ErrorDefTable.getMessage(ex);
			
			// Log
			logger.error("failed to submit, "+msg.getDefaultMessage(), ex);
			UICoordinator.getInstance().getLogSummary().runErrorLog(curAssay, msg.getDefaultMessage(), ELogType.SOFTWARE_ERR);
			
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex);
			}else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}
		});
		
	}
	
	private  List<Integer> checkHistoricalWellResult(Assay assay) {
		
		logger.debug("check history well result, assay id:{}", assay.getId());
		
		wellScanResultHistory.clear();
				
		List <Integer> historicalWells = new ArrayList<>();		
		List<AssaySample> samples = assay.getAssaySamples();
		
 		String patternName = DeXipherSettings.getInstance().getReader_frame_pattern();
		FramePattern pattern = reader.getFramePatternFactory().get(patternName);	
		
		for (int si=0; si<samples.size(); si++) {
			AssaySample sample = samples.get(si);
			List<AssayWell> wells = sample.getAssayWells();
			for (int wi=0; wi<wells.size(); wi++) {
				AssayWell well = wells.get(wi);
				EAssayWellStatus status = well.getStatus(); 
				logger.info("well:{}, status:{}, version:{}", well.getWellIdx(), status, well.getVersion());
								
				if (EAssayWellStatus.PREPARE!=status) {
					//將掃描過的well加入歷史結果中
					wellScanResultHistory.put(well.getWellIdx(), well);

					if (status.getHasPic()) {
						historicalWells.add(well.getWellIdx());
						plateUI.setSuperFront(well.getWellIdx(), WellTypeDesc.SCANNED_WELL.image());										
					} else {
						historicalWells.add(well.getWellIdx());
						plateUI.setSuperFront(well.getWellIdx(), WellTypeDesc.FAILED_WELL.image());					
					}
				}
			}
		}
		return historicalWells;
	}
	
	/**
	 * 清除資料並重設畫面初始狀態
	 */
	private void clear() {
		unscannedWellList.clear();
		curAssay = null;
		resetBackgroundIcon();
		sampleMemoTableController.clear();
		assayName.setText("");
		assayType.setText("");
		progressController.clearAllText();
		progressController.setProgress(0, false);
		plateLayoutController.setPlateGuide(true);
		refreshButtonStatus(null);
	}
	
	private void load(Assay assay, List<SelectedItem> items) {
		
		unscannedWellList.clear();
		
		this.curAssay = assay;		
		
		ECreateType createType = assay.getRawAssay().getCreateType();
		if (null==createType) createType = ECreateType.QUICK_READ;
				
		String name = assay.getRawAssay().getAssayName();		
		String type = createType.name();		
		
		//#563 - Processing畫面中, assay type 顯示Qualitative, Quantitative時不需要RUO,MD前置詞
		switch(createType) {
		case MD_QUALITATIVE:
		case RUO_QUALITATIVE:
			type = I18N.get("assay_type.qualitative");
			break;
		case MD_QUANTITATIVE:
		case RUO_QUANTITATIVE:
			type = I18N.get("assay_type.quantitative");
			break;
		case QUICK_READ:
		default:
			type = I18N.get("assay_type.raw");
			break;
		
		}
    	
		resetBackgroundIcon();
		plateUI.reloadSelectedItem(items);
		
		updateSampleDescTable(assay);

		List<Integer> wellList = new ArrayList<>();
		for (SelectedItem item: items) {
			wellList.add(item.wellIdx); 
		}			
		logger.debug("default scanned wells:{}", wellList);

		List<Integer> historicalWells = checkHistoricalWellResult(assay);
		logger.debug("historical wells:{}", historicalWells);
		
		// remove historical wells
		wellList.removeAll(historicalWells);
		logger.debug("final scanned wells:{}", wellList);
		
		unscannedWellList.addAll(wellList);
		
		assayName.setText(name);
		assayType.setText(type);
		
		
		switch (assay.getStatus()) {
		case EDIT_COMPLETED:
		case SUSPEND:
			progressController.initAssayText(wellList.size());
			break;
		default:
			progressController.clearAllText();
			break;
		}	
		progressController.setProgress(0, false);

	}
	
	public void setupScanData(Assay assay, List<SelectedItem> items) {
		setupScanData(assay, items, true);		
	}
	
	public void setupScanData(Assay assay, List<SelectedItem> items, boolean writable) {
		
		load(assay, items);
		
		// fix issue - the child windows not closed
		if (null!=this.workspace) {
			this.workspace.removeAllChildWindows();
		}
		
		UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, null);
		
		logger.debug("assay status:{}", assay.getStatus());
		
		refreshButtonStatus(assay);
		
		switch(assay.getStatus()) {
		case EDIT_COMPLETED:
		case SUSPEND:
			this.plateLayoutController.setPlateGuide(true);
			break;
		default:
			this.plateLayoutController.setPlateGuide(false);
			break;		
		}
				
		if (!btnCtrl.isDisable() && !writable) {
			this.btnCtrl.setDisable(true);
			
			sampleMemoTableController.setEditable(false);			
			
			UICoordinator.getInstance().showInfoNotification(
					I18N.get("dialog.title.info"), 
					I18N.get("dialog.content.no_write_permission"), 
					Pos.CENTER);
		}
		
	}

	/**
	 * 此複製拍照模版用於計算bead與圓心的距離
	 */
	private FramePattern patternClone;
	
	/**
	 * 複製拍照的模版，並初使化
	 * @param pattern 來源模版
	 * @return 複製的模版
	 * @throws CloneNotSupportedException
	 */
	private FramePattern cloneFramePattern(FramePattern pattern) throws CloneNotSupportedException {
		FramePattern clone = (FramePattern)pattern.clone();
		clone.setCx(0);
		clone.setCy(0);
		clone.calculate();
		return clone;
	}
	
	/**
	 * 計算並更新bead中的額外資訊，包括 
	 * <ol>
	 * <li>bead中心與well中心的距離
	 * </ol>
	 * 
	 * @param pattern 拍照模版
	 * @param frmIdx 照片索引值
	 * @param bead 
	 */
	private void updateBeadExtraInfo(FramePattern pattern, int frmIdx, BeadInfo bead) {
		int dist = (int)pattern.getDistanceFromCenter(frmIdx, bead.getCx(), bead.getCy());

		bead.setDistance(dist);
		
		logger.trace("frame idx:{} bead pos:{} dist:{}", frmIdx, bead.getPos(), bead.getDistance());

	}	
	
	/**
	 * 檢查及上傳掃盤狀態
	 * <br>
	 * 檢查掃盤期間，硬体是否正常運作，並上傳目前掃盤執行資訊至伺服器端
	 * <br>
	 * 伺服器可根據此資訊，執行必要維護工作
	 * 
	 * @return
	 */
	private Observable<Boolean> checkRunningStatus() {
		return Observable.interval(0, 10, TimeUnit.SECONDS)		
		.observeOn(Schedulers.io())
		.map(n->{
			if (unscannedWellList.isEmpty()) {
				return true;  
			} else {
				RBGetHealthDone health = reader.healthProperty().get();
				
				//如果偵測到硬体錯誤，丟出例外
				HashMap<RBHealthType, Integer> unhealthItems = health.getAllUnhealthStatus();
				if (!unhealthItems.isEmpty()) {
					List<String> strList = new ArrayList<>();
					unhealthItems.keySet().forEach(item->{
						strList.add(item.name());
					});
					throw new DeXipherException(Reason.READER_HARDWARE_ERROR,String.join(",", strList));
				}				
				updateRunningStatus2Server(RunningStatus.Running);				
				return false;
			}
		})
		.takeUntil(stop->(true==stop))  //設定終止條件
		.doFinally(()->{
			logger.debug("checkRunningStatus doFinally:{}", unscannedWellList.size());
			if (unscannedWellList.isEmpty()) {				
				updateRunningStatus2Server(RunningStatus.Completed);
			} else {
				updateRunningStatus2Server(RunningStatus.Stop);
			}
		});
	}
	
	/**
	 * 準備掃盤操作設定
	 * 
	 * @param wellList well list
	 * @return 掃盤設定
	 * @throws CloneNotSupportedException 
	 * @throws IOException 
	 */
	private PlateScanSetting prepareScanSetting(List<Integer> wellList) throws CloneNotSupportedException, IOException {
 		DeXipherSettings settings = DeXipherSettings.getInstance();
 		
 		String patternName = settings.getReader_frame_pattern();
		FramePattern pattern = reader.getFramePatternFactory().get(patternName);
		String imgFolderPath = curAssay.getRawAssayId(); //#391: 不合法的檔案字元，導致client端圖片路經錯誤
		
		//複製使用中的pattern，稍後計算圓心距離使用
		this.patternClone = cloneFramePattern(pattern);				

		// for UI progress
 		framePatternSize = pattern.size();
 		frameProgress = 0;
	 			 		
 		RBMotorStepInfoResp a1home = reader.a1HomeProeprty().get();
 		int af_base = a1home.getValue(RBMotorStepInfoResp.Type.A1Home_Z);
 		int af_range = settings.getReader_af_range();
 		int af_adj_range = settings.getReader_af_adj_range();
 		int std_exposure_time = settings.getReader_bl_exposure_time();
 		int fl1_exposure_time = settings.getReader_fl1_exposure_time();
 		int fl2_exposure_time = settings.getReader_fl2_exposure_time();
 		File image_loc = new File(settings.getReader_image_location(), imgFolderPath);
 		int jpgQuality = settings.getDexipher_jpg_quality(); 
 		boolean deleteRawImage = settings.isDexipher_delete_raw_image(); 
 		
		PlateScanSetting setting = new PlateScanSetting();
		setting.setPattern(pattern);
		setting.setBaseZ(af_base);
		setting.setRangeZ(af_range);
		setting.setAdjRangeZ(af_adj_range);
		setting.setExposureTime(std_exposure_time, fl1_exposure_time,fl2_exposure_time);
		setting.setWellList(wellList);
		setting.setImageFolder(image_loc.getCanonicalPath());
		setting.setJpgQuality(jpgQuality);
		setting.setDeleteRawImage(deleteRawImage);
		
		//#364 - v6/v7 coexistence
		if (EAnalyzerType.RAW_ASSAY_MIX==this.curAssay.getAnalyzerType()) {
			setting.setBeadVersion(BeadVersionEnum.MIXED);
		}
		
		return setting;
	}
	
	/**
	 * 進行掃盤操作
	 * 
	 * @return 掃描進度
	 */
	private Observable<PlateScanProgress> scanPlate() {
						
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(i->{
			this.plateLayoutController.setPlateGuide(false);
			
			totalWellCount = unscannedWellList.size();
			progressController.initAssayText(unscannedWellList.size());
			progressController.setProgress(ProgressBar.INDETERMINATE_PROGRESS, false);
						
			StatusBarHelper.setMessageLevel(MessageLevel.High); //調高訊息等級 
			
			String msg = I18N.get("status.msg.route_planning");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
		})
		.observeOn(Schedulers.io())
		.doOnNext(i->{
			//log
			if(wellScanResultHistory.isEmpty()) {
				logger.info("start to scan: {}", curAssay.getRawAssay().getAssayName());
				UICoordinator.getInstance().getLogSummary().runStartLog(curAssay);
			} else {
				logger.info("resume to scan: {}", curAssay.getRawAssay().getAssayName());
				UICoordinator.getInstance().getLogSummary().runResumeLog(curAssay);
			}			
		})
		.map(i->{
			DeXipherSettings settings = DeXipherSettings.getInstance();
			String assayName = curAssay.getRawAssay().getAssayName();
			
			//#391: 不合法的檔案字元，導致client端圖片路經錯誤
			String rawAssayId = curAssay.getRawAssayId();
			File assayFolder = new File(settings.getReader_image_location(), rawAssayId); 
			assayFolder.mkdirs();

			//#391: 建立一個 assayname.txt識別檔
			File assayNameFile = new File(assayFolder, DeXipherUtil.normalizeFilename(assayName)+".txt");
			assayNameFile.createNewFile();
			
			String timestamp = DateUtil.Date2String("yyyyMMddHHmmss", System.currentTimeMillis());
			String routeFileName = String.format("route_%s.png", timestamp);
			File routeFile = new File(assayFolder, routeFileName);
			String routeTitle = String.format("scanning route - %s, %s", assayName, timestamp);
			return PlateScanOperator.analyzeScanPath(unscannedWellList, routeFile.getCanonicalPath(), routeTitle);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(list->{	
			logger.info("scan well list:" + list);
			plateUI.startAnimation(list.get(0));
			int time = PlateScanOperator.getRemainingTime(list, -1);
			progressController.setProgress(0.0, false);
			progressController.updateRemaingTime(time);	
			progressController.startTimer();	
			
			String msg = I18N.get("status.msg.goto_well", Plate96Info.Index2Name(list.get(0)));
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
		})
		.observeOn(Schedulers.io())
		.doOnNext(list->updateAssayExtraData())
		.flatMap(list->{
			//準備掃盤設定
			PlateScanSetting scanSetting = this.prepareScanSetting(list);			
			logger.debug(scanSetting.toString());

			//工作1 - 掃盤
			Observable<PlateScanProgress> obScanTask = reader.scanPlate(scanSetting)
				.observeOn(Schedulers.io())  
				.doOnNext(this::uploadResult2Server)
				.observeOn(JavaFxScheduler.platform())
				.doOnNext(this::updateResult2UI);
			//工作2 - 檢查掃描狀態 
			Observable<Boolean> obCheckTask = checkRunningStatus();
			
			//工作3 - 檢查使用者取消操作
			Observable<?> obCancelMonitorTask = cancelMonitor.startRx();
			
			//平行執行上述工作
			return Observable.merge(obScanTask, obCheckTask, obCancelMonitorTask)
					.filter(item->item instanceof PlateScanProgress)
					.cast(PlateScanProgress.class);
			
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnSubscribe(d->{
			//標註目前Reader被佔據使用中
			UICoordinator.getInstance().readerOccupiedProperty().set(true);
			//標註掃盤工作執行中
			UICoordinator.getInstance().scanningProperty().set(true);			
			
			//this.previewController.start(); //remove
			
			runButtonType.set(RunButtonType.STOP);			
		})
		.onErrorResumeNext(ex->{
			if (unscannedWellList.isEmpty()) {
				return Observable.empty();
			}
			return Observable.error(ex);
		})
		.doOnError(ex-> {
			//若錯誤發生時，強制要求馬達歸位，原因如下:
			//1. 錯誤來自掃盤工作會自動啟動馬達歸位行為
			//2. 但若錯誤來自其它程序，不會啟動馬達歸位行為，因此在此強制設定馬達歸位
			reader.raiseMotorAutoHomingReq(); 			
			plateUI.stopAnimation();
			progressController.stopTimer();			
		})
		.doOnComplete(()->{
			plateUI.stopAnimation();
			progressController.stopTimer();
			progressController.setRemainingTimeText("00:00:00");
			
			// disable preview button
			//this.previewBtn.setDisable(true);			
			// Log
			UICoordinator.getInstance().getLogSummary().runCompleteLog(curAssay);			
		})
		.doFinally(()->{
			//還原訊息等級
			StatusBarHelper.setMessageLevel(MessageLevel.Low); 
			//移除Reader佔據標註
			UICoordinator.getInstance().readerOccupiedProperty().set(false);
			//移除掃盤工作標註
			UICoordinator.getInstance().scanningProperty().set(false);			

			//this.previewController.stop(); //remove
			
			plateUI.stopAnimation();
			progressController.stopTimer();
			
			logger.debug("scanPlate doFinally");
			
			//取得最新的assay status, 並更新ui相關元件
			refreshAssayStatus().subscribe();
			
			//#481 - [CR20190417-2.10.3]新增 上傳後刪除 Image File
			deleteTempAssayImages();
		});		
	}

	
	//#481 - [CR20190417-2.10.3]新增 上傳後刪除 Image File
	private void deleteTempAssayImages() {
		
		DeXipherSettings settings = DeXipherSettings.getInstance();
		
		if (!settings.getDexipher_delete_image_after_uploading()) {
			return;
		}
		
		Observable.just(1) 
		.observeOn(Schedulers.io())		
		.subscribe(s->{
			try {
			//#391: 不合法的檔案字元，導致client端圖片路經錯誤
			String imgFolderPath = curAssay.getRawAssayId(); 
			File imgFolder = new File(settings.getReader_image_location(), imgFolderPath);
			FileUtils.deleteDirectory(imgFolder);
			} catch (Exception ex) {
				logger.error("failed to delete assay images",ex);
			}
		});				
	}
	
	private Assay refreshAndFindAssay() {
		server.refreshRawAssayStatus(curAssay.getRawAssay().getId());
		return server.findAssayById(curAssay.getId());
	}

	private Observable<Assay> refreshAssayStatus() {
		return Observable.just(1)
		.observeOn(Schedulers.io())
		.map(n->this.refreshAndFindAssay())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::refreshButtonStatus)
		.doOnNext(this::refreshWellStatus)
		.doOnError(ex->logger.error("failed to refresh assay status", ex));		
	}

	/**
	 * 根據assay狀態，更新畫面上按鈕狀態
	 * @param assay
	 */
	private void refreshButtonStatus(Assay assay) {
		
		//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
		editBtn.setDisable(true);
		
		if (null==assay) {
			runButtonType.set(RunButtonType.INIT);
			return;
		}
		
		switch(assay.getStatus()) {
		case EDIT_COMPLETED:
			editBtn.setDisable(false); //#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
			runButtonType.set(RunButtonType.RUN);			
			break;
		case SUSPEND:
			runButtonType.set(RunButtonType.RUN);
			break;
		case ASSAYED:			
			runButtonType.set(RunButtonType.SUBMIT);
			break;
		case FINISHED:
			runButtonType.set(RunButtonType.FINISHED);
			break;
		default: //incorrect status
			runButtonType.set(RunButtonType.UNKNOWN);
			break;
		}
	}
	private void refreshWellStatus(Assay assay) {
		for (AssaySample sample:assay.getAssaySamples()) {
			List<AssayWell> wells = sample.getAssayWells();
			for (int wi=0; wi<wells.size(); wi++) {
				AssayWell well = wells.get(wi);
				EAssayWellStatus status = well.getStatus(); 
				logger.info("well:{} status:{}, version:{}", well.getWellIdx(), status, well.getVersion());
								
				if (EAssayWellStatus.PREPARE!=status) {				
					if (!status.getHasPic()) {
						plateUI.setSuperFront(well.getWellIdx(), WellTypeDesc.FAILED_WELL.image());					
					}
				}
			}			
		}
	}
	
	
	/**
	 * 記錄實驗執行時環境境變數
	 * 
	 */
	private void updateAssayExtraData() {
		DeXipherSettings settings = DeXipherSettings.getInstance();
		
		EAssayStatus status = curAssay.getStatus();
		RawAssay rawAssay = curAssay.getRawAssay();

		if (EAssayStatus.EDIT_COMPLETED==status) {  //new assay
			logger.debug("new assay({}), update assay extra data", rawAssay.getAssayName());
			
			RBGetInformationDone info = reader.informationProperty().get();
			String curInstrumentSn = info.getInfo(RBInfoGetType.SERIAL_NUMBER);
			if (null==curInstrumentSn) curInstrumentSn = "";
			curInstrumentSn = curInstrumentSn.trim();
					
			CalibrationParameter calibParam = reader.calibrationProeprty().get();
			double curCalibFactor = calibParam.getSlope();
			int curCalibBlank = (int)calibParam.getIntercept();
			LocalDateTime curCalibTS = DateUtil.long2LocalDateTime(calibParam.getTimestamp());
			
			logger.debug("current instrument info - sn:{}, calib_factor:{}, calib_blank:{}, calib_ts:{}",
					curInstrumentSn,
					curCalibFactor,
					curCalibBlank,
					curCalibTS);	
	
			rawAssay.setCalibrationFactor(curCalibFactor);
			rawAssay.setCalibrationBlank(curCalibBlank);
			rawAssay.setCalibrationTS(ObjectConverter.convert(curCalibTS, String.class));

			ReaderModel model = reader.informationProperty().get().getInfo(RBInfoGetType.READER_MODEL);			
			VersionInfo ver = VersionInfo.getInstance();
			
			rawAssay.setInstrumentSN(curInstrumentSn);
			rawAssay.setInstrumentModel(model.getDesc());
			
			rawAssay.setSoftwareVersion(ver.getItem(Item.VERSION));
			rawAssay.setImageLibVersion(ReaderManager.PICODE_RECOG_LIB_VER);
			
			String patternName = settings.getReader_frame_pattern();
			rawAssay.setFramePattern(patternName);
			
			//校正已經過期，但使用者仍要執行
			if (this.assayParam_calibExpired) {
				rawAssay.setExpiredFlag(EExpiredFlag.EXPIRED);
				rawAssay.setExpiredDay(assayParam_calibExpiredDays); //#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時
			}
			server.updateRawAssay(rawAssay);
		} else {
			//校正已經過期，但使用者仍要執行
			if (this.assayParam_calibExpired) {
				rawAssay.setExpiredFlag(EExpiredFlag.EXPIRED);
				rawAssay.setExpiredDay(assayParam_calibExpiredDays); //#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時
				server.updateRawAssay(rawAssay);
			}			
		}
		
	}
	
	private Observable<Boolean> uploadImage(String rawAssayId, int wellIdx, int frameIdx, EFrameType type, String path) {
		return Observable.fromCallable(()-> {
			InputStream is = new FileInputStream(path);	
			server.uploadFrameImage(rawAssayId, wellIdx, frameIdx, type, is);
			is.close(); // bug fix - stream should be closed.
			return true;
		});
	}

	private Observable<Boolean> uploadFrameImages(String rawAssayId, FrameScanResult frameResult) {
		
		int wellIdx = frameResult.getWellIdx();
		int frameIdx =  frameResult.getIdx();
		
		List<Observable<Boolean>> obTasks = new ArrayList<>();
		// BL
		String path = frameResult.getStdImgPath();
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.WL, path).subscribeOn(Schedulers.io()));			
		// FL1
		path = frameResult.getFluImgPath().get(0);
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.F1, path).subscribeOn(Schedulers.io()));
		// FL2
		path = frameResult.getFluImgPath().get(1);
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.F2, path).subscribeOn(Schedulers.io()));
			
		return Observable.merge(obTasks)
					.subscribeOn(Schedulers.io());
	}

	// upload well images (multiple thread version)	
	private Observable<Boolean> uploadWellImages(PlateScanProgress progress) {
		
		if (PlateScanProgress.Type.WELL_RESULT==progress.getType()) {
			int wellIdx = progress.getWellIdx();
			WellScanResult wellResult = progress.getWellResult();
			logger.debug("upload well images (rawAssay:{} well:{}, status:{})",curAssay.getRawAssay().getAssayName(), wellIdx, wellResult.getStatus().name());			
			if (WellScanResult.Status.NORMAL==wellResult.getStatus()) {
				
				return Observable.fromIterable(wellResult.getFrameList())
					.flatMap(frameResult->{
						String rawAssayId = curAssay.getRawAssayId();
						return uploadFrameImages(rawAssayId, frameResult)
								.subscribeOn(Schedulers.io());
					},3);  //limit upload thread to 3
			}
		}		
		return Observable.just(true);
	}
	
	private void buildBeadMap(Map<String, List<Bead>> beadMap, Bead bead) {
		String beadId = bead.getBeadCode();
		List<Bead> beads = beadMap.get(beadId);
		if (null==beads) {
			beads = new ArrayList<>();
			beadMap.put(beadId, beads);
		}
		beads.add(bead);
	}

	private void uploadResult2Server(PlateScanProgress progress)  {
		List<Bead> beadList = new ArrayList<>();
		
		//建立本地端的AssayWell快取物件，減少對server的查詢
		AssayWell assayWell = new AssayWell();
		Map<String, List<Bead>> beadMap = new HashMap<>();
		assayWell.setBeads(beadMap);
		
		if (PlateScanProgress.Type.WELL_RESULT==progress.getType()) {
						
			int wellIdx = progress.getWellIdx();
			WellScanResult wellResult = progress.getWellResult();
			logger.debug("upload well result (rawAssay:{} well:{}, status:{})",curAssay.getRawAssay().getAssayName(), wellIdx, wellResult.getStatus().name());			
						
			assayWell.setWellIdx(wellIdx);
			
			if (WellScanResult.Status.NORMAL==wellResult.getStatus()) {
								
				logger.debug("prepare bead data");
				for (FrameScanResult frameResult:wellResult.getFrameList()) {
					int frmIdx = frameResult.getIdx();					
					//logger.debug("prepare beads in frame({})", frameId);
					for (BeadInfo rawBead: frameResult.getResult()) {
						
						//更新額外資訊(圓心距離)
						updateBeadExtraInfo(patternClone, frmIdx, rawBead);
						
						Bead bead = BeadConvUtil.convert(wellIdx, frmIdx, rawBead);
						//轉換bead格式，準備上傳
						beadList.add(bead);
						//logger.debug("bead idx:{}", beadIdx);
						
						buildBeadMap(beadMap, bead);
					}
				}

				logger.info("well info - well:{}, bead count:{}, bead version:{}", wellIdx, beadList.size(), wellResult.getBeadVersion());
				
				if (beadList.size() > BEAD_VALID_COUNT) { //過濾一些誤判情境
					logger.debug("begin to upload frame images");
					uploadWellImages(progress).blockingLast();			
					logger.debug("finish to upload frame images");
					 
					ERecognitionVersion recogVersion = ERecognitionVersion.NONE;
					EAssayWellStatus wellStatus = EAssayWellStatus.RECOGNITION_SUCCESS;
					
					BeadVersionEnum beadVersion = wellResult.getBeadVersion();
					switch (beadVersion) {
					case V6:
						recogVersion = ERecognitionVersion.V6;
						break;
					case V7:
						recogVersion = ERecognitionVersion.V7;
						break;
					//#364 - v6/v7 coexistence
					case MIXED:
						recogVersion = ERecognitionVersion.MIXED;
						break;
					default:
						recogVersion = ERecognitionVersion.NONE;
						break;
					}		
					
					assayWell.setStatus(wellStatus);
					assayWell.setVersion(recogVersion);
					assayWell.setBeads(beadMap);
					
					//#394 - update well beads with retry
					updateWellBeadsAndRetry(curAssay.getRawAssayId(), wellIdx, wellStatus, beadList, recogVersion);
				} else {
					// no bead found
					ERecognitionVersion recogVersion = ERecognitionVersion.NONE;
					EAssayWellStatus wellStatus = EAssayWellStatus.RECOGNITION_ERROR;
					
					assayWell.setStatus(wellStatus);
					assayWell.setVersion(recogVersion);				
					
					//#394 - update well beads with retry
					updateWellBeadsAndRetry(curAssay.getRawAssayId(), wellIdx, wellStatus, beadList, recogVersion);
				}
			} else { 
				ERecognitionVersion recogVersion = ERecognitionVersion.NONE;
				EAssayWellStatus wellStatus = EAssayWellStatus.FOCUS_ERROR;
				
				assayWell.setStatus(wellStatus);
				assayWell.setVersion(recogVersion);				
				
				//#394 - update well beads with retry
				updateWellBeadsAndRetry(curAssay.getRawAssayId(), wellIdx, wellStatus, beadList, recogVersion);
			}
			
			// update well result history and remove it form unscanned list
			unscannedWellList.removeIf(i->(i==wellIdx));		
			logger.debug("unscannedWellList size:{}", unscannedWellList.size());
			wellScanResultHistory.put(wellIdx, assayWell);
			
		} 
	}
	
	//#394 - update well beads with retry
	private void updateWellBeadsAndRetry(String rawAssayId, int wellIdx, EAssayWellStatus status, List<Bead> beads, ERecognitionVersion version) {
		final int retryCount = 3;		
		for (int i=0; i<retryCount; i++) {
			try {
				server.updateWellBeads(rawAssayId, wellIdx, status, beads, version);
				return;
			} catch (DexipherModelException ex) {				
				if (DexipherModelException.Reason.DATABASE_ERROR==ex.getReason() && (i+1)<retryCount ) {
					logger.warn("failed to update well beads({}), retry({})", ex.getMessage(), i);
				} else {
					throw ex;
				}
			} catch (Exception ex) {				
				 	throw ex;
			}
		}		
	}
		

	private int frameProgress = 0;
	private int framePatternSize = 0;
	private void updateResult2UI(PlateScanProgress progress) {

		switch(progress.getType()){
		case WELL_READY:							
			logger.debug("well("+progress.getWellIdx()+") scanning");				
			break;

		case FRAME_RESULT:
			logger.debug("*** FRAME_RESULT ***");
			logger.debug("well idx:{}", progress.getWellIdx());
			
			FrameScanResult frameResult = progress.getFrameResult();

			logger.debug("frame idx:{}", frameResult.getIdx());
			logger.debug("frame path:{}", frameResult.getStdImgPath());		
			logger.debug("frame bead count:{}", frameResult.getResult().size());
			
			updateFrameProgress(progress.getWellIdx());
			
			// enable preview button if disabled 
			/*
			if (this.previewBtn.isDisabled()) {
				this.previewController.addImage(frameResult.getStdImgPath());
				this.previewBtn.setDisable(false);
			}
			
			// send image to preview window if preview window is opened
			if (previewPopup.isShowing()) {				
				this.previewController.addImage(frameResult.getStdImgPath());
				for (String path: frameResult.getFluImgPath()) {
					this.previewController.addImage(path);
				}
			}
			*/
						
			break;

		case WELL_RESULT:
			logger.debug("*** WELL_RESULT ***");
			
			int wellIdx = progress.getWellIdx();
			
			WellScanResult wellResult = progress.getWellResult();			
			AssayWell assayWell = wellScanResultHistory.get(wellIdx);
			EAssayWellStatus status = assayWell.getStatus();
			
			logger.debug("well idx:{}", wellIdx);
			logger.debug("frame size:{}", wellResult.getFrameList().size());
			logger.debug("status:{}", status);
			
			if (EAssayWellStatus.PREPARE!=status) {				
				if (status.getHasPic()) {
					plateUI.setSuperFront(wellIdx, WellTypeDesc.SCANNED_WELL.image());										
				} else {
					plateUI.setSuperFront(wellIdx, WellTypeDesc.FAILED_WELL.image());					
				}
			}
			
			updateWellProgressAndAnimation(progress.getWellIdx());
			
			if (this.unscannedWellList.isEmpty()) {
				this.btnCtrl.setDisable(true);
				String title   = I18N.get("dialog.title.info");
				String content = I18N.get("dialog.content.scan_complete");
								
				cancelMonitor.stop();
				
				DialogUtil.showGenericDialog(AlertType.INFORMATION, title, null, content, false);
			}
			
			break;		
		}		
	}
	
	private void updateFrameProgress(int wellId) {
		List<Integer> wellList = reader.getPlateScanContext().getWellList();
		int idx = wellList.lastIndexOf(new Integer(wellId));
		
		double value = (double)idx+(double)frameProgress/(double)framePatternSize;	
		frameProgress++;
		
		//System.out.println("frame progress:"+ value +", frameProgress:"+frameProgress+ "framePattern:"+framePatternSize);
		
		progressController.setProgress(value/(double)wellList.size(), true);	
		
		String szProgress = String.format("%s(%d/%d)", Plate96Info.Index2Name(wellId), frameProgress, framePatternSize); 
		String msg = I18N.get("status.msg.recognizing", szProgress);
		StatusBarHelper.updateMessage(MessageLevel.High, msg);
	}
	
	private void updateWellProgressAndAnimation(int wellId) {
		frameProgress = 0; // reset 
		List<Integer> wellList = reader.getPlateScanContext().getWellList();
		int idx = wellList.lastIndexOf(new Integer(wellId));
		
		if ((idx+1)<wellList.size()) {
			int wellNextId = wellList.get(idx+1);
			plateUI.stopAnimation();
			plateUI.startAnimation(wellNextId);
			int time = PlateScanOperator.getRemainingTime(wellList, wellId);
			progressController.updateRemaingTime(time);	
			
			String msg = I18N.get("status.msg.goto_well", Plate96Info.Index2Name(wellNextId));
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
		} else {
			progressController.setRemainingTimeText("< 1min");
			plateUI.stopAnimation();

			String msg = I18N.get("status.msg.reader_motor_homing");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
		}
		
		progressController.setWellText((idx+1), wellList.size());		
		double value = (double)(idx+1)/(double)wellList.size();	
		progressController.setProgress(value, false);
		
		//System.out.println("well progress:"+ value );

	}

    /**
     * 根據Assay內容，更新SampleDescTable
     * @param assay
     */
    private void updateSampleDescTable(Assay assay) {
    	//暫停檢查更新事件
    	check_sample_update_event = false;
    	
    	sampleMemoTableController.clear();	
    	
    	updateSampleCancerList();
    
		assay.getAssaySamples().stream()
		.filter(sample->EAssayWellType.RAW==sample.getWellType()||EAssayWellType.SAMPLE==sample.getWellType())
		.forEach(sample->{
			sampleMemoTableController.add(sample);
		});
		
    	//啟動檢查更新事件    	
		check_sample_update_event = true;
		
		//#360 -  dilution for RUO/MD quantitative
		ECreateType createType = assay.getRawAssay().getCreateType();
		if (null==createType) createType = ECreateType.QUICK_READ;
		switch(createType) {
		case QUICK_READ:
		case MD_QUANTITATIVE:
		case RUO_QUANTITATIVE:
			this.sampleMemoTableController.setDilutionColumnVisible(true);
			break;
		default:
			this.sampleMemoTableController.setDilutionColumnVisible(false);
			break;
		
		}
		
    }
    
//    public boolean showScanningWarning() {
//   		// check if the run page is executing another mission 				
//		if (UICoordinator.getInstance().scanningProperty().get()) {
//			String title = I18N.get("dialog.title.warn");
//			String content = I18N.get("dialog.content.assay_running");
//			DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content);
//			return true;
//		}
//		return false;
//    }
 	
    /**
     * 更新目前掃描進度至Server端
     * 
     * @param status 掃描狀態描述
     */
    private void updateRunningStatus2Server(ClientInfo.RunningStatus status) {
    	    	
		int cur = totalWellCount - this.unscannedWellList.size();
				
		String message = MessageFormat.format("{0}%", cur*100/totalWellCount);
				
    	ClientInfo client = new ClientInfo();
    	client.setClientId(DeXipherSettings.getInstance().getDexipher_client_sn());
    	client.setClientName(DeXipherSettings.getInstance().getDexipher_client_name());
    	String sn = (String)reader.informationProperty().get().getInfo(RBInfoGetType.SERIAL_NUMBER);
    	client.setInstrumentSN(sn);
    	client.setUser(server.getLoginUser().getAccount());
    	client.setMessage(message);
    	
    	client.setRawAssayId(this.curAssay.getRawAssayId());
    	client.setRawAssayName(this.curAssay.getRawAssay().getAssayName());
    	
    	client.setTimestamp(System.currentTimeMillis());	
    	client.setRunningStatus(status);
    	
    	logger.debug("update assay running status:{},{},{}", 
    			client.getRawAssayName(),    			
    			client.getRunningStatus().name(),
    			client.getMessage());
    	
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.doOnNext(n->server.updateClientInfo(client))
    	.subscribe();
    }
    
    private Disposable kitEncConfirmResultDisp = null;
	//#596 - CR20200206 - enhance kit mapping check
	private void showKitEncConfirmDialog(KitEncMappingSummary summary) {

		if (null != kitEncConfirmResultDisp && !kitEncConfirmResultDisp.isDisposed()) kitEncConfirmResultDisp.dispose();
		
		KitEncConfirmController controller = KitEncConfirmController.create();
		EAnalyzerType analyzerType = getAnalyzerType(curAssay.getRawAssay().getCreateType()); //TODO
		
		controller.load(curAssay.getId(), analyzerType, summary);
		
		// register result subject 
		kitEncConfirmResultDisp = controller.getResultSubject()
		.subscribe(result->{
			//取得最新的assay status, 並更新ui相關元件
			refreshAssayStatus().subscribe();
		});		
		
		ChildWindow childWindow = new ChildWindow(workspace);
		childWindow.getTitleLabel().textProperty().bind(I18N.createStringBinding("kit_confirm.title"));
		childWindow.setContent(controller);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.1);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.1);
		workspace.addChildWindow(childWindow);	

	}
	
	private EAnalyzerType getAnalyzerType(ECreateType createType) {
		switch(createType) {
		case MD_QUALITATIVE:
			return EAnalyzerType.QUALITATIVE_KIT;
		case MD_QUANTITATIVE:
			return EAnalyzerType.QUANTITATIVE_KIT;
		case RUO_QUALITATIVE:
			return EAnalyzerType.QUALITATIVE_PROTOCOL;
		case RUO_QUANTITATIVE:
			return EAnalyzerType.QUANTITATIVE_PROTOCOL;
		default:
			return EAnalyzerType.RAW_ASSAY;
		}
	}
	
	public static AssayAnalyzerController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/AssayAnalyzer.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		AssayAnalyzerController controller = loader.<AssayAnalyzerController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	public Pane getRootPane() {
		return this.rootPane;
	}
	


	public void setWorkspace(AnalyzeWorkspaceController workspace) {
		this.workspace = workspace;
	}



	public void onSelected() {
		//#481 - [CR20190417-2.10.4]  新增 Activate Portal Service欄位
		DeXipherSettings setting = DeXipherSettings.getInstance();
		if (setting.getDexipher_show_all_sample_columns()) {
			sampleMemoTableController.setCompactMode(false);			
		} else {
			sampleMemoTableController.setCompactMode(true);
		}
		//#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
		//#360 -  dilution for RUO/MD quantitative
		if (null!=curAssay) {
			ECreateType createType = curAssay.getRawAssay().getCreateType();
			
			if (ECreateType.MD_QUANTITATIVE==createType||ECreateType.RUO_QUANTITATIVE==createType) {
				this.sampleMemoTableController.setDilutionColumnVisible(true);
			} else {
				this.sampleMemoTableController.setDilutionColumnVisible(false);			
			}
		}

		
	}

	
	private CancelMonitor cancelMonitor = new CancelMonitor(); 

	/**
	 * Cancel Monitor
	 * monitor user cancel operation, generating a cancel exception to stop ongoing process. 
	 */
    class CancelMonitor{
    	private PublishSubject<Boolean> cancelSubject = PublishSubject.create(); 
    	
    	public CancelMonitor() {}
    	
        public  Observable<?> startRx() {        	
        	return cancelSubject
        	.doOnNext(b->{		
        		throw new DeXipherException(Reason.USER_CANCEL);
        	})
        	.takeUntil(b->(b==false));	
        }
        
        public void stop() {
        	cancelSubject.onNext(false);
        }
        
        public void cancel() {
        	cancelSubject.onNext(true);
        }
        
    }
    
}
