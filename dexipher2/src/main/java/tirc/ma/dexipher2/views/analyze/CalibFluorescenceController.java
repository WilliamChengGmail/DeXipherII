package tirc.ma.dexipher2.views.analyze;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.components.plate.PlateScanProgressController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.StatusBarHelper;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.StatusBarHelper.MessageLevel;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.calib.CalibrationEncDecode;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.CalibrationOperator;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.CalibrationProgress;
import tirc.ma.reader.LinearRegression.Coefficient;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.PlateScanOperator;
import tirc.ma.reader.ReaderException;
import tirc.ma.reader.ReaderManager;
import tirc.tool.rdbasst.ObjectConverter;

public class CalibFluorescenceController {
	
	private static final Logger logger = LoggerFactory.getLogger(CalibFluorescenceController.class);

	public enum CalibStatus {
		NONE,
		SCANNING,
		SUCCESS,
		FAILED
	}
	
    @FXML
    private AnchorPane rootPane;

    @FXML
    private Pane infoPane;

    @FXML
    private Button calibStopButton;

    @FXML
    private Label calibStatusText;

    @FXML
    private Label kitNameTitle;
    @FXML
    private Label kitNameValue;
    @FXML
    private Label kitLotNoTitle;
    @FXML    
    private Label kitLotNoValue;
    @FXML
    private Label kitExpiredDateTitle;    
    @FXML
    private Label kitExpiredDateValue;
    
    @FXML
    private TableView<CalibDataItem> calibDataTable;
	
    @FXML
    private GridPane curCalibDataPane;    

    @FXML
    private Label curSlopeTitle;
    @FXML
    private Label curSlopeValue;
    @FXML
    private Label curInterceptTitle;
    @FXML
    private Label curInterceptValue;
    @FXML
    private Label curCalibDateTitle;
    @FXML 
    private Label curCalibDate;
    
    @FXML
    private GridPane newCalibDataPane;

    @FXML
    private AnchorPane calibDetailPane;
    
    @FXML 
    private VBox summaryPane;
    
    @FXML 
    TitledPane summaryTitledPane;

    @FXML 
    TitledPane detailTitledPane;

    CalibStatus status = CalibStatus.NONE;
    
    private AnalyzeWorkspaceController workspace;
    private PlateScanLayoutController plateLayoutController;    
    private PlateUI plateUI;
    private PlateScanProgressController progressController;
    private PreviewController previewController;
    private Button previewBtn; 
    private JFXPopup previewPopup;  

	private ReaderManager reader;
    private ServerManager server;

    private CalibA1HomeController calibA1HomeController = null;
    
    private Disposable calibParamDisp = null;
    
	@FXML
	private void initialize() {
		logger.debug("CalibFluorescenceController.initialize()");
		
		reader = UICoordinator.getInstance().getReaderManager();
		server = UICoordinator.getInstance().getServerManager();
		
		init_plateLayoutController();
		
		reset();
				
		TitleBorder tb = new TitleBorder();
		tb.titleProperty().set("Current Parameters");
		tb.setContent(curCalibDataPane, 0);	
		//TitleBorder.setMargin(curCalibDataPane, new Insets(10.0));		
		summaryPane.getChildren().add(tb);
		
		tb = new TitleBorder();
		tb.titleProperty().set("Calibration Information");
		tb.setContent(newCalibDataPane, 0);		
		//TitleBorder.setMargin(newCalibDataPane, new Insets(10.0));		
		summaryPane.getChildren().add(tb);
		
		
		summaryTitledPane.setExpanded(true);
		detailTitledPane.setExpanded(false);
		
		//level
		TableColumn<CalibDataItem, String> levelCol = new TableColumn<>();
		levelCol.textProperty().setValue("Level");
		levelCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().index)));
		//current
		TableColumn<CalibDataItem, String> currentCol = new TableColumn<>();
		currentCol.textProperty().setValue("Current");
		currentCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().currentValue)));
		//expected
		TableColumn<CalibDataItem, String> expectedCol = new TableColumn<>();
		expectedCol.textProperty().setValue("Expected");
		expectedCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().expectedValue)));
		//calibrate
		TableColumn<CalibDataItem, String> calibrateCol = new TableColumn<>();
		calibrateCol.textProperty().setValue("Calibrated");
		calibrateCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().calibValue)));
		//cv
		TableColumn<CalibDataItem, String> cvCol = new TableColumn<>();
		cvCol.textProperty().setValue("CV(%)");
		cvCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().cv)));
		
		calibDataTable.setPlaceholder(new Label(""));
		
		calibDataTable.getColumns().addAll(
				levelCol,
				currentCol,
				expectedCol,
				calibrateCol,
				cvCol
				);

		registerAction_btnCalib();   
		
		registerAction_calibrationProeprty(); //開始監視校正值，如果開始時，儀器尚未接上，可用此更新最新狀態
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

    private void registerAction_btnCalib() {
    	
    	JavaFxObservable.actionEventsOf(calibStopButton)
    	.flatMap(ae->{
    		if (CalibStatus.SCANNING==this.status) { // stop
    			logger.info("user stop the calibration");
    			reader.cancelCalibration();
    			return Observable.empty();	
    		} else {  // run
    			logger.debug("run calibration");
    			
    			// reader should be ready
    			if (UICoordinator.getInstance().isReaderBusy()) {
    				logger.warn("reader is not available to run calibration");
    				String title   = I18N.get("dialog.title.warn");
    				String content = I18N.get("dialog.content.reader_not_ready");
    				DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content);
    				return Observable.empty();
    			} 
    			
    			List<Observable<?>> obTasks = new ArrayList<>();
    			obTasks.add(runCalibration());
    			obTasks.add(runA1HomeCalibration());    			
    			return Observable.concat(obTasks)
    					.doOnSubscribe(d->{
    						UICoordinator.getInstance().readerOccupiedProperty().set(true);
    						UICoordinator.getInstance().scanningProperty().set(true);
    						StatusBarHelper.setMessageLevel(MessageLevel.High); //調高訊息等級 
    					})
    					.doFinally(()->{
    						UICoordinator.getInstance().readerOccupiedProperty().set(false);
    						UICoordinator.getInstance().scanningProperty().set(false);    
    						StatusBarHelper.setMessageLevel(MessageLevel.Low); //還原訊息等級 
    					});    			
    		} 
    	})
    	.retry()
    	.subscribe();    	
    }

    
	private void resetCalibBackgroundIcon() {
		CalibrationOperator calibOp = UICoordinator.getInstance().getReaderManager().getCalibrationOperator();
		
    	Image wellBgImg = WellTypeDesc.EMPTY_WELL.image();
    	Image calibBgImg = WellTypeDesc.CALIB_WELL.image();
    	
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		if (calibOp.getLotWells().contains(i)|| calibOp.getControlWells().contains(i)) {
    			plateUI.setBackgroundIcon(i, calibBgImg, Plate96Info.Index2Name(i), true);
    		} else {
    			plateUI.setBackgroundIcon(i, wellBgImg, Plate96Info.Index2Name(i), true);
    		}
    	}		
	}
 
	private Observable<Optional<ButtonType>> showA1HomeDialog() {
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.map(n->{
			String msg = I18N.get("status.msg.reader_motor_homing");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
			
			String title   = I18N.get("dialog.title.info");
			String content = I18N.get("dialog.content.calib_complete");
			Optional<ButtonType> result = DialogUtil.showConfirmDialog(title, null, content);
			if (result.isPresent() && ButtonType.CANCEL!=result.get()) {
				logger.debug("switch a1 home calibration"); //先切換到a1校正畫面
				AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_A1_HOME);
				WorkspaceController controller = UICoordinator.getInstance().getWorkspaceController(WorkspaceID.RUN);
				controller.onReceived(analyzeData);
				
				msg = I18N.get("status.msg.prepare_a1_calib");
				StatusBarHelper.updateMessage(MessageLevel.High, msg);
			} 
			return result;
		});
	}
	
	private Observable<?> gotoMotorHome() {
		return Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->reader.goHome());
	}
	
	private Observable<?> runA1HomeCalibration() {
		return Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.merge(showA1HomeDialog(), gotoMotorHome()).toList().toObservable())
		.flatMap(list->{ // wait user response & home completed
			if (2!=list.size()) return Observable.empty();  //應該收到二個回應，否則停止			
			for (int i=0; i<list.size(); i++) {
				Object obj = list.get(i);
				if (obj instanceof Optional) {
					Optional<ButtonType> result = (Optional<ButtonType>)obj;
					if (result.isPresent() && ButtonType.CANCEL!=result.get()){
						return calibA1HomeController.calibrateA1Home();  //開始執行a1校正
					}
				}
			}			
			return Observable.empty();			
		});
	}
		
	private Observable<CalibrationProgress> runCalibration() {
		
 		DeXipherSettings settings = DeXipherSettings.getInstance();
 		CalibrationOperator caliOp = reader.getCalibrationOperator();
		int wellnum = caliOp.getLotWells().size()+caliOp.getControlWells().size();
		SimpleObjectProperty<CalibrationEnc> calibEnc = new SimpleObjectProperty<>();		
		
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(i->{			
			plateUI.deleteAll();
			resetCalibBackgroundIcon();

			progressController.initAssayText(wellnum);
			progressController.setProgress(ProgressBar.INDETERMINATE_PROGRESS, false);			
			
			reset();
			setStatus(CalibStatus.SCANNING);
			updateCurrentParam();
			
			// Log
			UICoordinator.getInstance().getLogSummary().calibrationStartLog();
			
			String msg = I18N.get("status.msg.calibrating");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
			
		})
		.observeOn(Schedulers.io())
		.doOnNext(i->{
			analyzeCalibScanPath();	
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(i->{
			progressController.setProgress(0.0, false);
			progressController.updateRemaingTime(150);
			progressController.startTimer();	
		})
		.observeOn(Schedulers.io())		
		.flatMap(i->{
	 		int exposure_time = settings.getReader_fl2_exposure_time();	
	 		String imagePath = getCalibImagePath(settings.getReader_image_location());
	 		caliOp.setJpgQuality(settings.getDexipher_jpg_quality());
	 		caliOp.setDeleteRawImage(settings.isDexipher_delete_raw_image());
	 		return reader.calibrate(exposure_time, imagePath, false);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::updateCalibWellStatus)
		.observeOn(Schedulers.io())
		.doOnNext(progress->{
			switch(progress.getType()) {
			case LotWell_Done:
				CalibrationEnc enc = findCalibrationEnc(progress);
				calibEnc.set(enc);
				break;
			case Calculate_Done:				
				uploadCalibrationResult(progress, calibEnc.get());
				break;
			}
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(progress->updateCalibInfoPane(progress, calibEnc.get()))
		.doOnSubscribe(d->{
			//UICoordinator.getInstance().readerOccupiedProperty().set(true);
			//UICoordinator.getInstance().scanningProperty().set(true);
			this.calibStopButton.textProperty().unbind();
			this.calibStopButton.textProperty().bind(I18N.createStringBinding("run.calib_stop_button"));
		})
		.doOnComplete(()->{
			plateUI.stopAnimation();
			progressController.stopTimer();
			progressController.setRemainingTimeText("00:00:00");
			progressController.setProgress(1.0, false);

			// Log
			logger.info("calibration success");
			UICoordinator.getInstance().getLogSummary().calibrationCompleteLog();

			setStatus(CalibStatus.SUCCESS);
						
		})
		.doOnError(e->{
			reader.raiseMotorAutoHomingReq();
			
			plateUI.stopAnimation();
			progressController.stopTimer();

			logger.error("calibration failed", e);
			
			if (e instanceof ReaderException) {
				ReaderException readerExcep = (ReaderException)e;
				switch (readerExcep.getReason()) {
				case CALIB_RESULT_OUT_OF_RANGE:
				case CALIB_CV_INCORRECT:
					List<Integer> wells = caliOp.getIncorrectControlWells();
					for (int i=0; i<wells.size(); i++) {
						int idx = wells.get(i);						
						plateUI.setBackgroundIcon(idx, WellTypeDesc.CALIB_ERROR.image(), Plate96Info.Index2Name(idx), true);
					}
					break;
				}				
			}
						
			setStatus(CalibStatus.FAILED);
			
			ErrorMessage msg = ErrorDefTable.getMessage(e);			
			// Log
			logger.error("failed to calibrate, "+msg.getDefaultMessage(), e);			
			ELogType logType = (ErrorType.Hardware==msg.getDef().getType())?ELogType.HARDWARE_ERR:ELogType.OPERATION;
			UICoordinator.getInstance().getLogSummary().calibrationErrorLog(msg.getDefaultMessage(), logType);				
			
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), e);
			}else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}			
		})		
		.doFinally(()->{
			//UICoordinator.getInstance().readerOccupiedProperty().set(false);
			//UICoordinator.getInstance().scanningProperty().set(false);
			
			plateUI.stopAnimation();
			progressController.stopTimer();
			
			calibStopButton.textProperty().unbind();
			calibStopButton.textProperty().bind(I18N.createStringBinding("run.calib_run_button"));
			
		});
		
	}

    private String getCalibImagePath(String path) {
    	try {
		    Date date = new Date();
		    String pattern = "yyyyMMddHHmmss";	
		    SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		    File file = new File(path, String.format("calib_%s",sdf.format(date)));
		    return file.getCanonicalPath();
    	} catch (Exception ex) {
    		logger.error("calib path error({},{})", path, ex.toString());
    	}
    	return "";
    }
	
	private void analyzeCalibScanPath() {

		CalibrationOperator calibOp = reader.getCalibrationOperator();

		List<Integer> lotWells = calibOp.getLotWells();
		List<Integer> controlWells = calibOp.getControlWells();
		lotWells = PlateScanOperator.analyzeScanPath(lotWells);
		controlWells = PlateScanOperator.analyzeScanPath(controlWells);	
		
		calibOp.setLotWells(lotWells);
		calibOp.setControlWells(controlWells);
		
	}

	private void uploadCalibrationResult(CalibrationProgress progress, CalibrationEnc enc) {

		if (CalibrationProgress.Type.Calculate_Done != progress.getType()) return;

		String modelName = CalibrationEncDecode.Plex100_v1_5;
		
		String sn = (String)reader.informationProperty().get().getInfo(RBInfoGetType.SERIAL_NUMBER);
		logger.debug("Model SN:{}", sn);

		ReaderModel model = reader.informationProperty().get().getInfo(RBInfoGetType.READER_MODEL);
		if (ReaderModel.VER_1_0 == model) {
			modelName = CalibrationEncDecode.Plex100_v1;
		}
		
		Coefficient coef = progress.getCoefficient();
		
		Calibration calibration = new Calibration();		
		calibration.setCalibrationFactor((float)coef.getSlope());
		calibration.setCalibrationBlank((int)coef.getIntercept());
		calibration.setId(UUID.randomUUID().toString());
		calibration.setInstrumentModel(modelName);
		calibration.setInstrumentSN(sn);
		calibration.setKitId(enc.getKitId());
		calibration.setLotId(enc.getLotNumber());
		
		// update data to server
		logger.debug("upload calibration data to server");
		server.createCalibration(calibration);
		
		// update data to setting
		logger.debug("update calibration timestamp to setting");		
		long calibTime = System.currentTimeMillis(); //記錄校正時間
		CalibrationParameter calibRecord = new CalibrationParameter(coef.getSlope(), coef.getIntercept(), calibTime);
		reader.setCalibrationData(calibRecord).blockingSubscribe();
		
	}

	private CalibrationEnc findCalibrationEnc(CalibrationProgress progress) {
		
		if (CalibrationProgress.Type.LotWell_Done != progress.getType()) return null;

		CalibrationOperator calibOp = reader.getCalibrationOperator();
		
		int lot_id_1 = 1;
		int lot_id_2 = calibOp.getLotNo();
		String modelName = CalibrationEncDecode.Plex100_v1_5;
		
		ReaderModel model = reader.informationProperty().get().getInfo(RBInfoGetType.READER_MODEL);
		if (ReaderModel.VER_1_0 == model) {
			lot_id_1 = 0;
			modelName = CalibrationEncDecode.Plex100_v1;
		}
		logger.debug("Model Name:{}, Lot_1:{}, Lot_2:{}", modelName, lot_id_1, lot_id_2);
		
		CalibrationEnc enc = server.findCalibrationEnc(modelName, lot_id_1, lot_id_2);
		
		if (null==enc)  {
			throw new DeXipherException(Reason.CALIB_KIT_NOT_FOUND, modelName, String.valueOf(lot_id_1), String.valueOf(lot_id_2));
		}
		logger.debug("CalibrationKit ID:{} Expiration:{}", enc.getKitId(), enc.getExpirationDate());
		String expiration = enc.getExpirationDate();
		LocalDateTime expiredDate = ObjectConverter.convert(expiration, LocalDateTime.class);
		if (expiredDate.isBefore(LocalDateTime.now())) {
			throw new DeXipherException(Reason.CALIB_KIT_EXPIRED,enc.getKitId(),enc.getLotNumber());
		}
		//logger.debug("signal values: " + enc.getSignalValue());
		//logger.debug("upperbound values: " + enc.getUpperLimit());
		//logger.debug("lowerbound values: " + enc.getLowerLimit());
		
		calibOp.setCalibrationData(enc.getSignalValue(), enc.getUpperLimit(), enc.getLowerLimit());
		return enc;
	}
	
	private void updateCalibWellStatus(CalibrationProgress progress) {
		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		CalibrationOperator caliOp = reader.getCalibrationOperator();
		Image img = null;			
		int wellnum = caliOp.getLotWells().size()+caliOp.getControlWells().size();
		int scanIdx = 0;
		double percent = 0;
		
		logger.debug("progress type: {}", progress.getType().name());
		switch (progress.getType()) {
		case GotoWell:
			logger.debug("goto well:{}", progress.getWellIdx());
			plateUI.stopAnimation();
			plateUI.startAnimation(progress.getWellIdx());
			break;
		case LotWell:			
			logger.debug("lot well:{}, raw:{} value:{}", progress.getWellIdx(), progress.getRawValue(), progress.getValue());			
			logger.debug("image:{}", progress.getImgPath());
			
			// enable preview button if disabled 
			if (this.previewBtn.isDisabled()) {
				this.previewController.addImage(progress.getImgPath());
				this.previewBtn.setDisable(false);
			}
			
			// send image to preview window if preview window is opened
			if (previewPopup.isShowing()) {				
				this.previewController.addImage(progress.getImgPath());
			}
			
			img = WellTypeDesc.CALIB_SUCCESS.image();			
			if (0==progress.getValue()) img = WellTypeDesc.CALIB_DARK.image();
			plateUI.setBackgroundIcon(progress.getWellIdx(), img, Plate96Info.Index2Name(progress.getWellIdx()), true);
			
			// update progress bar
			scanIdx = caliOp.getLotWells().indexOf(progress.getWellIdx())+1;
			progressController.setWellText(scanIdx, wellnum);
			percent = (double)scanIdx/(double)wellnum;
			progressController.setProgress(percent, true);
			
			break;
		case ControlWell:
			logger.debug("control well:{}, raw:{} value:{}", progress.getWellIdx(), progress.getRawValue(), progress.getValue());
			logger.debug("image:{}", progress.getImgPath());
			img = WellTypeDesc.CALIB_SUCCESS.image();	
			plateUI.setBackgroundIcon(progress.getWellIdx(), img, Plate96Info.Index2Name(progress.getWellIdx()), true);
			
			// update progress bar
			scanIdx = caliOp.getLotWells().size()+caliOp.getControlWells().indexOf(progress.getWellIdx())+1;
			progressController.setWellText(scanIdx, wellnum);
			percent = (double)scanIdx/(double)wellnum;
			progressController.setProgress(percent, true);
			
			break;
		case LotWell_Done:
			break;
		case ControlWell_Done:
			plateUI.stopAnimation();
			break;
		}    				
	}	
	private void updateCalibInfoPane(CalibrationProgress progress, CalibrationEnc enc) {
		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		CalibrationOperator calibOp = reader.getCalibrationOperator();
		switch(progress.getType()) {
		case LotWell_Done:
			setKitName(enc.getKitId());
			setLotNo(enc.getLotNumber());
			setExpiredDate(enc.getExpirationDate());
			break;
		case Calculate_Done:				
			updateCalibData();
			break;
		}		
	}

	public void reset() {
		curSlopeValue.setText("");
		curInterceptValue.setText("");
		curCalibDate.setText("");
		
		calibStatusText.setText("");
		kitNameValue.setText("");
		kitLotNoValue.setText("");
		kitExpiredDateValue.setText("");
		calibDataTable.getItems().clear();	
		
		summaryTitledPane.setExpanded(true);
		detailTitledPane.setExpanded(false);
	}
	
	public void setStatus(CalibStatus status) {
		this.status = status;		
		calibStatusText.setText(status.name());
	}
	
	public void setLotNo(String lotNo) {
		this.kitLotNoValue.setText(lotNo);
	}
	
	public void setKitName(String kitName) {
		this.kitNameValue.setText(kitName);
	}
	
	public void setExpiredDate(String date) {
		this.kitExpiredDateValue.setText(date);
	}
	
	public void updateCurrentParam() {
		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		CalibrationParameter calibParam = reader.calibrationProeprty().get();
		if (null != calibParam) {
			this.curSlopeValue.setText(String.valueOf(calibParam.getSlope()));
			this.curInterceptValue.setText(String.valueOf(calibParam.getIntercept()));
			this.curCalibDate.setText(DeXipherUtil.Date2String(calibParam.getTimestamp()));
		}
	}
	
	public void updateCalibData() {
		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		CalibrationOperator calibOp = reader.getCalibrationOperator();
		
		Coefficient coeff = calibOp.getCoefficient();
		
		//this.slopeValue.setText(String.valueOf(coeff.getSlope()));
		//this.interceptValue.setText(String.valueOf(coeff.getIntercept()));		

		double[] currentValues = calibOp.getResults();
		double[] expectedValues = calibOp.getStandards();
		double[] calibResults = calibOp.getCalibResults();
		double[] cvResults = calibOp.getCvResults();
		
		for (int i=0; i<expectedValues.length; i++) {
			CalibDataItem item = new CalibDataItem();
			item.index = i;
			item.currentValue = currentValues[i];
			item.expectedValue = expectedValues[i];
			item.calibValue = floor(calibResults[i],2);
			item.cv = floor(cvResults[i],4)*100;
			calibDataTable.getItems().add(item);
		}		
	}
		
	public double floor(double value, int numAfterPoint) {
		return (int)(Math.floor(value*Math.pow(10, numAfterPoint)))/Math.pow(10, numAfterPoint);
	}
	

    public void setupCalibData() {    	
    	CalibrationOperator caliOp = reader.getCalibrationOperator();
    	int wellnum = caliOp.getLotWells().size()+caliOp.getControlWells().size();
    	
    	plateUI.deleteAll();

    	resetCalibBackgroundIcon();   
		
		reset();
		
		progressController.initAssayText(wellnum);
		progressController.setProgress(0, false);
		
		calibStopButton.textProperty().unbind();
		calibStopButton.textProperty().bind(I18N.createStringBinding("run.calib_run_button"));
						
		updateCurrentParam();
		this.previewController.clear();
		this.plateLayoutController.getAssayLegendPane().setVisible(false);
    }
    
    private void registerAction_calibrationProeprty() {
    	if (null !=calibParamDisp) {
    		if (!calibParamDisp.isDisposed()) calibParamDisp.dispose();
    		calibParamDisp = null;
    	}
    	
    	calibParamDisp= JavaFxObservable.valuesOf(reader.calibrationProeprty())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(calibParam->{
    		updateCurrentParam();
    	});
    }
	
	public AnchorPane getRootPane() {
		return rootPane;
	}
	
	public static CalibFluorescenceController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/CalibFluorescence.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		CalibFluorescenceController controller = loader.<CalibFluorescenceController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	public class CalibDataItem {
		public int index;
		public double currentValue;
		public double expectedValue;
		public double calibValue;
		public double cv;				
	}

	public void setWorkspace(AnalyzeWorkspaceController workspace) {
		this.workspace = workspace;		
	}

	public CalibA1HomeController getCalibA1HomeController() {
		return calibA1HomeController;
	}

	public void setCalibA1HomeController(CalibA1HomeController calibA1HomeController) {
		this.calibA1HomeController = calibA1HomeController;
	}
	

    
}
