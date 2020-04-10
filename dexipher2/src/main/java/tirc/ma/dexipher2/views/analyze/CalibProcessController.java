package tirc.ma.dexipher2.views.analyze;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.PhotoGridPane;
import tirc.ma.dexipher2.components.plate.PlateScanProgressController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.CalibDetail;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.ImageUtil;
import tirc.ma.dexipher2.tools.JsonUtil;
import tirc.ma.dexipher2.tools.CalibDetail.CalibState;
import tirc.ma.dexipher2.tools.DateUtil;
import tirc.ma.dexipher2.views.StatusBarHelper;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.calib.CalibrationEncDecode;
import tirc.ma.dexipher2.views.StatusBarHelper.MessageLevel;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.reader.CalibrationOperator;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.CalibrationProgress;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.PlateScanOperator;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.WellCenterDetInfo;
import tirc.ma.reader.LinearRegression.Coefficient;
import tirc.tool.rdbasst.ObjectConverter;

public class CalibProcessController {

	private static final Logger logger = LoggerFactory.getLogger(CalibProcessController.class);
	
	public static String FXML_PATH = "fxml/analyze/CalibProcess.fxml";
		
    @FXML
    private AnchorPane rootPane;

    @FXML
    private VBox infoPane;

    @FXML
    private Button calibBtn;
    
    @FXML
    private Button backBtn;

    @FXML
    private Button stopBtn;    

    @FXML
    private Label a1CalibStatusLabel;

    @FXML
    private Label a1CalibStatusValue;

    @FXML
    private Label fluorCalibStatusLabel;

    @FXML
    private Label fluorCalibStatusValue;

    @FXML
    private ScrollPane detailScrollPane;

    @FXML
    private VBox detailPane;

    @FXML
    private TitledPane a1CalibTitledPane;

    @FXML
    private Label a1CurValueLabel;

    @FXML
    private Label a1CurXLabel;

    @FXML
    private Label a1CurXValue;

    @FXML
    private Label a1CurYLabel;

    @FXML
    private Label a1CurYValue;

    @FXML
    private Label a1CurZLabel;

    @FXML
    private Label a1CurZValue;

    @FXML
    private Label a1CalibCriteriaLabel;

    @FXML
    private Label a1CalibCriteriaXLabel;

    @FXML
    private Label a1CalibCriteiaXValue;

    @FXML
    private Label a1CalibCriteriaYLabel;

    @FXML
    private Label a1CalibCriteiaYValue;

    @FXML
    private Label a1CalibResult;

    @FXML
    private Label a1CalibResultXOffsetLabel;

    @FXML
    private Label a1CalibResultXOffsetValue;

    @FXML
    private Label a1CalibResultYOffsetLabel;

    @FXML
    private Label a1CalibResultYOffsetValue;

    @FXML
    private Label a1CalibResultXLabel;

    @FXML
    private Label a1CalibResultXValue;

    @FXML
    private Label a1CalibResultYLabel;

    @FXML
    private Label a1CalibResultYValue;
    
    @FXML
    private TitledPane fluorCalibTitledPane;

    @FXML
    private Label fluorCurValueLabel;

    @FXML
    private Label fluorCurSlopeLabel;

    @FXML
    private Label fluorCurSlopeValue;

    @FXML
    private Label fluorCurInterceptLabel;

    @FXML
    private Label fluorCurInterceptValue;

    @FXML
    private Label fluorCurDateLabel;

    @FXML
    private Label fluorCurDateValue;

    @FXML
    private Label fluorCalibKitInfoLabel;

    //@FXML
    //private Label fluorCalibKitNameLabel;

    //@FXML
    //private Label fluorCalibKitNameValue;

    @FXML
    private Label fluorCalibKitLotNoLabel;

    @FXML
    private Label fluorCalibKitLotNoValue;

    @FXML
    private Label fluorCalibKitExpiredLabel;

    @FXML
    private Label fluorCalibKitExpiredValue;

    @FXML
    private Label fluorCalibResultLabel;

    @FXML
    private Label fluorCalibResultNewSlopeLabel;

    @FXML
    private Label fluorCalibResultNewSlopeValue;

    @FXML
    private Label fluorCalibResultNewInterceptLabel;

    @FXML
    private Label fluorCalibResultNewInterceptValue;

    @FXML
    private Label fluorCalibResultNewDateLabel;

    @FXML
    private TableView<FluorCalibLevel> fluorCalibResultTable;
        
    private PlateScanLayoutController plateLayoutController;    
    private PlateUI plateUI;
    private PlateScanProgressController progressController;
    private PreviewController previewController;
    private Button previewBtn; 
    private JFXPopup previewPopup;  
    
	private ReaderManager reader;
    private ServerManager server;
    
    private CalibDetail detail;
        
    private FramePattern pattern;
    private PhotoGridPane photoGrid;
    
    private Pane imagePane;
    
    private int a1CalibCriteriaX = 0;
    private int a1CalibCriteriaY = 0;
    
    private String a1CalibImgPath;
    private String fluorCalibImgPath;
	private CalibrationEnc calibEnc;	
		
	private enum CalibPhase {
		NONE,
		SCANNING
	}
	private SimpleObjectProperty<CalibPhase> calibPhase = new SimpleObjectProperty<>(CalibPhase.NONE);
	private PublishSubject<Boolean> cancelSubject = PublishSubject.create(); 
	
	@FXML
	private void initialize() {
		reader = UICoordinator.getInstance().getReaderManager();
		server = UICoordinator.getInstance().getServerManager();

		setFramePattern();
		init_plateLayoutController();					
		init_photoGrid();
		init_fluorCalibResultTable();
				
		registerAction_imagePane();
		registerAction_calibPhase();

		registerAction_calibBtn();
		registerAction_backBtn();
		registerAction_stopBtn();
		
		init_language();
	}

	private void init_language() {
		calibBtn.textProperty().bind(I18N.createStringBinding("common.calibrate"));
		backBtn.textProperty().bind(I18N.createStringBinding("common.back"));
		a1CalibStatusLabel.textProperty().bind(I18N.createStringBinding("calib.a1.status"));
		fluorCalibStatusLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.status"));
		//#602 - 視窗多國語系修改
		stopBtn.textProperty().bind(I18N.createStringBinding("run.calib_stop_button"));
		
		a1CalibTitledPane.textProperty().bind(I18N.createStringBinding("calib.a1.title"));
		
		a1CurValueLabel.textProperty().bind(I18N.createStringBinding("calib.a1.cur_values"));
		a1CurXLabel.textProperty().bind(I18N.createStringBinding("calib.a1.cur.x"));
		a1CurYLabel.textProperty().bind(I18N.createStringBinding("calib.a1.cur.y"));
		a1CurZLabel.textProperty().bind(I18N.createStringBinding("calib.a1.cur.z"));
		
		a1CalibCriteriaLabel.textProperty().bind(I18N.createStringBinding("calib.a1.criteria"));
		a1CalibCriteriaXLabel.textProperty().bind(I18N.createStringBinding("calib.a1.criterion.x"));
		a1CalibCriteriaYLabel.textProperty().bind(I18N.createStringBinding("calib.a1.criterion.y"));
		
		a1CalibResult.textProperty().bind(I18N.createStringBinding("calib.a1.result"));
		a1CalibResultXOffsetLabel.textProperty().bind(I18N.createStringBinding("calib.a1.result.offset_x"));
		a1CalibResultYOffsetLabel.textProperty().bind(I18N.createStringBinding("calib.a1.result.offset_y"));
		a1CalibResultXLabel.textProperty().bind(I18N.createStringBinding("calib.a1.result.x"));
		a1CalibResultYLabel.textProperty().bind(I18N.createStringBinding("calib.a1.result.y"));
		//
		fluorCalibTitledPane.textProperty().bind(I18N.createStringBinding("calib.fluor.title"));
		fluorCurValueLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.cur_values"));
		fluorCurSlopeLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.slope"));
		fluorCurInterceptLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.interception"));
		fluorCurDateLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.date"));
		
		fluorCalibKitInfoLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.kit_info"));
		//fluorCalibKitNameLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.kit.name"));
		fluorCalibKitLotNoLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.kit.lotno"));
		fluorCalibKitExpiredLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.kit.expired_date"));
		
		fluorCalibResultLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.result"));
		fluorCalibResultNewSlopeLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.result.slope"));
		fluorCalibResultNewInterceptLabel.textProperty().bind(I18N.createStringBinding("calib.fluor.result.interception"));
				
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
		
    	//detailPane.prefWidthProperty().bind(detailScrollPane.widthProperty().subtract(25));
    	
    	plateLayoutController.getAssayLegendPane().setVisible(false);    	
    	//set a1 image pane
    	imagePane = this.plateLayoutController.getExtraPane();    	    	
    	//set fluor calib plate layout
    	setFluorPlateLayout();

	}
	
	
	private void updateA1CurValues(int x, int y, int z) {

		this.a1CurXValue.setText( (x!=Integer.MIN_VALUE)?String.valueOf(x):"" );		
		this.a1CurYValue.setText( (y!=Integer.MIN_VALUE)?String.valueOf(y):"" );		
		this.a1CurZValue.setText( (z!=Integer.MIN_VALUE)?String.valueOf(z):"" );
	}
	
	private void updateA1CalibCriteria(int x, int y) {
		
		this.a1CalibCriteiaXValue.setText( (x!=Integer.MIN_VALUE)?String.valueOf(x):"" );
		this.a1CalibCriteiaYValue.setText( (y!=Integer.MIN_VALUE)?String.valueOf(y):"" );
	}
	
	private void updateA1CalibResult(int offsetX, int offsetY, int x, int y) {
	
		this.a1CalibResultXOffsetValue.setText( (offsetX!=Integer.MIN_VALUE)?String.valueOf(offsetX):"");
		this.a1CalibResultYOffsetValue.setText( (offsetY!=Integer.MIN_VALUE)?String.valueOf(offsetY):"");
		this.a1CalibResultXValue.setText( (x!=Integer.MIN_VALUE)?String.valueOf(x):"");
		this.a1CalibResultYValue.setText( (y!=Integer.MIN_VALUE)?String.valueOf(y):"");
		
		if (null != detail) {
			detail.setA1HomeX(x);
			detail.setA1HomeY(y);
			detail.setOffsetX(offsetX);
			detail.setOffsetY(offsetY);
			
			RBMotorStepInfoResp a1home = reader.a1HomeProeprty().get();
			detail.setA1HomeZ(a1home.getValue(Type.A1Home_Z));
		}
	}
	
	private void updateFluorCurValue(double slope, double intercept, long timestamp) {
		
		this.fluorCurSlopeValue.setText( (slope!=Double.MIN_VALUE)?String.valueOf(slope):"" );
		this.fluorCurInterceptValue.setText( (intercept!=Double.MIN_VALUE)?String.valueOf(intercept):"" );
		this.fluorCurDateValue.setText( (timestamp!=Long.MIN_VALUE)?DateUtil.Date2String(timestamp):"" );		
	}
	
	private void updateFluorCalibKitInfo(String name, String lotNo, String timestamp) {
		
		//this.fluorCalibKitNameValue.setText( name );		
		this.fluorCalibKitLotNoValue.setText( DeXipherUtil.getCalibEncSn(lotNo) );  //#528 - Go to Calibrate頁面左邊資訊欄，"Kit Name"項目去掉，"Lot ID"項目改為"SN","CAL-00172”, 顯示"00172"
		if (!timestamp.isEmpty()) {
			timestamp = timestamp.substring(0, timestamp.indexOf(" "));
		}
		this.fluorCalibKitExpiredValue.setText(timestamp);
	}

	private void updateFluorCalibResult(double slope, double intercept) {
		
		this.fluorCalibResultNewSlopeValue.setText( (slope!=Double.MIN_VALUE)?String.valueOf(slope):"");
		this.fluorCalibResultNewInterceptValue.setText( (intercept!=Double.MIN_VALUE)?String.valueOf(intercept):"" );
	}
		
	private String getCalibStateText(CalibState state) {
		String value = "";
		switch (state) {
		case FAIL:
			value = I18N.get("calib.state.fail");
			break;
		case PROCESSING:
			value = I18N.get("calib.state.processing");
			break;
		case SUCCESS:
			value = I18N.get("calib.state.success");
			break;
		case CANCEL:
			value = I18N.get("calib.state.cancel");
			break;
		default:
			value = "";
			break;		
		}
		return value;
	}
	
	private void updateA1CalibState(CalibState state) {
		this.a1CalibStatusValue.setText(getCalibStateText(state));	
		if (null != this.detail) this.detail.setA1CalibState(state);
	}

	private void updateFluorCalibState(CalibState state) {
		this.fluorCalibStatusValue.setText(getCalibStateText(state));		
		if (null != this.detail) this.detail.setFluorCalibState(state);
	}

	private void clearUI() {
		
		updateA1CalibState(CalibState.NONE);
		updateFluorCalibState(CalibState.NONE);
		
		updateA1CurValues(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
		updateA1CalibCriteria(Integer.MIN_VALUE, Integer.MIN_VALUE);
		updateA1CalibResult(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
		
		updateFluorCurValue(Double.MIN_VALUE, Double.MIN_VALUE, Long.MIN_VALUE);
		updateFluorCalibKitInfo("", "", "");
		updateFluorCalibResult(Double.MIN_VALUE, Double.MIN_VALUE);
		
		imagePane.setVisible(true);
		
		fluorCalibResultTable.getItems().clear();		
		plateUI.deleteAll();
		setFluorPlateLayout();
				
	}
	
	public Pane getRootPane() {
		return this.rootPane;
	}
			
	public void prepare() {
		clearUI();		
	}
	
	private void registerAction_calibPhase() {
		JavaFxObservable.valuesOf(calibPhase)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(phase->{
			switch(phase) {
			case NONE:
				this.calibBtn.setVisible(true);
				this.stopBtn.setVisible(false);
				this.backBtn.setDisable(false);
				break;
			case SCANNING:
				this.calibBtn.setVisible(false);
				this.stopBtn.setVisible(true);
				this.stopBtn.setDisable(false);
				this.backBtn.setDisable(true);				
				break;
			default:
				break;			
			}
		});
	}
	
	private void registerAction_calibBtn() {
		
		UICoordinator.getInstance().rxGetReaderBusyStatus()
		.observeOn(JavaFxScheduler.platform())
		.subscribe(e->{
			this.calibBtn.setDisable(UICoordinator.getInstance().isReaderBusy());
		});		
		
		JavaFxObservable.actionEventsOf(calibBtn)
		.flatMap(e->UICoordinator.getInstance().showReaderNotReadyRx())
		.flatMap(e->showCalibWarningDialogRx())		
		.doOnNext(e->this.calibBtn.setDisable(true))
		.observeOn(Schedulers.io())
		.map(e->server.getServerSetting())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::initCalibInfo)
		.flatMap(e->executeCalibRx())		
		.retry()
		.subscribe();		
	}
	
	private void registerAction_stopBtn() {
		JavaFxObservable.actionEventsOf(stopBtn)
		.subscribe(ae->{
			this.stopBtn.setDisable(false);
			this.cancelSubject.onNext(true);
		});		
	}


	private void registerAction_backBtn() {
		JavaFxObservable.actionEventsOf(backBtn)
		.subscribe(ae->{
			this.closeCalibPage();
			//#608 - 請修正為回到 Caibration頁
			UICoordinator.getInstance().switchWorkspace(WorkspaceID.CALIBRATION, null);
		});
	}

	private Observable<?> showCalibWarningDialogRx() {
		return Observable.just(1)
		.map(n->{
			String title = I18N.get("dialog.title.confirm");
			String content = I18N.get("dialog.content.prepare_calibration"); 
			return DialogUtil.showConfirmDialog(title, null, content);							
		})
		.filter(opt->(opt.isPresent() && ButtonType.CANCEL!=opt.get()) );
	}
	
    private void showCalibErrorDialog(Throwable ex) {
    	
        ButtonType cancelBtn = new ButtonType(I18N.get("common.cancel"), ButtonData.CANCEL_CLOSE);
        ButtonType ignoreBtn = new ButtonType(I18N.get("common.ignore"), ButtonData.BACK_PREVIOUS);
        ButtonType[] buttons = {ignoreBtn, cancelBtn};

		Optional<ButtonType> opt =  DeXipherUtil.logAndShowErrorDialog(logger, "failed to calibrate", ex, buttons);
    	
		if (opt.isPresent()) {
			if (ignoreBtn==opt.get()) {
				closeCalibPage();
			}
		}		        
    }
    
    private void showCalibFailedDialog() {
        ButtonType cancelBtn = new ButtonType(I18N.get("common.cancel"), ButtonData.CANCEL_CLOSE);
        ButtonType ignoreBtn = new ButtonType(I18N.get("common.ignore"), ButtonData.BACK_PREVIOUS);
        ButtonType[] buttons = {ignoreBtn, cancelBtn};
        
        String title = I18N.get("dialog.title.error");  
        String content = I18N.get("dialog.content.calib_failed");  
		Optional<ButtonType> opt =  DialogUtil.showGenericDialog(AlertType.ERROR, title, "", content, buttons);    	
		if (opt.isPresent()) {
			if (ignoreBtn==opt.get()) {
				closeCalibPage();
			}
		}		            	
    }

    private void showCalibSuccessDialog() {
        ButtonType cancelBtn = new ButtonType(I18N.get("common.cancel"), ButtonData.CANCEL_CLOSE);
        ButtonType backBtn = new ButtonType(I18N.get("common.back"), ButtonData.BACK_PREVIOUS);
        ButtonType[] buttons = {backBtn, cancelBtn};
        
        String title = I18N.get("dialog.title.info");
        String content = I18N.get("dialog.content.calib_success");          
        Optional<ButtonType> opt =  DialogUtil.showGenericDialog(AlertType.INFORMATION, title, "", content, buttons);    	
		if (opt.isPresent()) {
			if (backBtn==opt.get()) {
				closeCalibPage();
			}
		}	
    }
    
    
	
	private void initCalibInfo(ServerSettings setting) {
		
		this.clearUI();
		
		updateA1CalibState(CalibState.NONE);
		updateFluorCalibState(CalibState.NONE);
		
		//a1 calib
		RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();
		updateA1CurValues(a1Home.getValue(Type.A1Home_X), a1Home.getValue(Type.A1Home_Y), a1Home.getValue(Type.A1Home_Z));
		
		a1CalibCriteriaX = setting.getA1CalibOffsetX();
		a1CalibCriteriaY = setting.getA1CalibOffsetY();
		updateA1CalibCriteria(a1CalibCriteriaX, a1CalibCriteriaY);
		 
		updateA1CalibResult(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
		
		//fluor calib
		CalibrationParameter calib = reader.calibrationProeprty().get();
		updateFluorCurValue(calib.getSlope(), calib.getIntercept(), calib.getTimestamp());
		
		updateFluorCalibKitInfo("", "", "");
		
		updateFluorCalibResult(Double.MIN_VALUE, Double.MIN_VALUE);

		this.calibEnc = null; 

		this.detail = new CalibDetail();
		VersionInfo ver = VersionInfo.getInstance();
		detail.setDexipherVer(ver.getItem(Item.VERSION));
		detail.setCalibSwVer(ReaderManager.WELL_CENTER_DET_LIB_VER);
							
	}
	
    private Observable<?> executeCalibRx() {    	
    	
    	List<Observable<?>> obList = new ArrayList<>();    	
    	obList.add(calibrateA1HomeRx());
    	obList.add(writeA1CalibResultRx());
    	obList.add(calibrateFluorRx());
    	obList.add(writeFluorCalibResultRx());
    	obList.add(showCalibResultDialogRx());
    	obList.add(terminateCancelCalibRx());
    	Observable<?> calibWorks = Observable.concat(obList); 
    	    	
    	return Observable.just(1)
    	.flatMap(e->Observable.merge(
    			calibWorks, 
    			cancelCalibRx()))
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(this::processCalibException)
    	.doOnSubscribe(d->{
			UICoordinator.getInstance().readerOccupiedProperty().set(true);
			UICoordinator.getInstance().scanningProperty().set(true);
			StatusBarHelper.setMessageLevel(MessageLevel.High); //調高訊息等級     
			calibPhase.set(CalibPhase.SCANNING);
			
			//this.previewController.start(); //remove 
    	})
    	.doFinally(()->{
			UICoordinator.getInstance().readerOccupiedProperty().set(false);
			UICoordinator.getInstance().scanningProperty().set(false);    
			StatusBarHelper.setMessageLevel(MessageLevel.Low); //還原訊息等級 
			calibPhase.set(CalibPhase.NONE);
			
			//this.previewController.stop(); //remove
			
			uploadCalibRecord2Server();			
			deleteCalibImages(); //#481 - [CR20190417-2.10.3]新增 上傳後刪除 Image File
    	});
    }
    
    private Observable<?> terminateCancelCalibRx() {
    	return Observable.just(1).doOnNext(d->cancelSubject.onNext(false));
    }
    
    private Observable<?> cancelCalibRx() {
    	
    	return cancelSubject
    	.doOnNext(b->{		
    		throw new DeXipherException(Reason.USER_CANCEL);
    	})
    	.takeUntil(b->(b==false));
    	
    }
    
    private Observable<?> showCalibResultDialogRx() {
    	return Observable.just(1)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(e->{
    		boolean calibResult = true;
    		if (CalibState.NONE!=detail.getA1CalibState() && CalibState.SUCCESS!=detail.getA1CalibState()) {
    			calibResult &= false;
    		}
    		if (CalibState.NONE!=detail.getFluorCalibState() && CalibState.SUCCESS!=detail.getFluorCalibState()) {
    			calibResult &= false;
    		}
    		
    		if (calibResult) {
    			this.showCalibSuccessDialog();
    		} else {
    			this.showCalibFailedDialog();
    		}
    	});
    }
    
    private void processCalibException(Throwable ex) {
		//若錯誤發生時，強制要求馬達歸位，原因如下:
		//1. 錯誤來自掃盤工作會自動啟動馬達歸位行為
		//2. 但若錯誤來自其它程序，不會啟動馬達歸位行為，因此在此強制設定馬達歸位
    	reader.raiseMotorAutoHomingReq();

		StatusBarHelper.setMessageLevel(MessageLevel.Low); //還原訊息等級
		
		if (ex instanceof DeXipherException) {
			DeXipherException dexipherEx = (DeXipherException)ex;
			if (Reason.USER_CANCEL == dexipherEx.getReason()) {
				if (CalibState.PROCESSING==detail.getA1CalibState()) {
					updateA1CalibState(CalibState.CANCEL);
				}
				if (CalibState.PROCESSING==detail.getFluorCalibState()) {
					updateFluorCalibState(CalibState.CANCEL);
				}
				return;
			}
		}
        
		ErrorMessage msg = ErrorDefTable.getMessage(ex);		
		// Log
		logger.error("failed to calibrate, "+msg.getDefaultMessage(), ex);			
		ELogType logType = (ErrorType.Hardware==msg.getDef().getType())?ELogType.HARDWARE_ERR:ELogType.OPERATION;
		UICoordinator.getInstance().getLogSummary().calibrationErrorLog(msg.getDefaultMessage(), logType);				
		
		//keep error message in detail
		detail.setErrorMessage(msg.getDefaultMessage());
		
		showCalibErrorDialog(ex);		
		
    }
        
    private void closeCalibPage() {
    	Pane parent = (Pane)this.rootPane.getParent();
		parent.getChildren().remove(rootPane);
    }
	
    
	private void uploadCalibRecord2Server() {
		Observable.just(1)
		.observeOn(Schedulers.io())
		.subscribe(e->{
			CalibrationOperator calibOp = reader.getCalibrationOperator();
			
			String modelName = CalibrationEncDecode.Plex100_v1_5;
			
			String sn = (String)reader.informationProperty().get().getInfo(RBInfoGetType.SERIAL_NUMBER);
			logger.debug("Model SN:{}", sn);
	
			ReaderModel model = reader.informationProperty().get().getInfo(RBInfoGetType.READER_MODEL);
			if (ReaderModel.VER_1_0 == model) {
				modelName = CalibrationEncDecode.Plex100_v1;
			}
					
			Calibration record = new Calibration();		
			record.setId(UUID.randomUUID().toString());
			record.setInstrumentModel(modelName);
			record.setInstrumentSN(sn);
			
			if (CalibState.SUCCESS==detail.getFluorCalibState()||CalibState.FAIL==detail.getFluorCalibState()) {			
				Coefficient coef = calibOp.getCoefficient();
				if (null != coef) {
					record.setCalibrationFactor((float)coef.getSlope());
					record.setCalibrationBlank((int)coef.getIntercept());
				}
				if (null != calibEnc) {
					record.setKitId(calibEnc.getKitId());
					record.setLotId(calibEnc.getLotNumber());
				}
			}
			
			//update detail filed
			if (null!=this.calibEnc) {
				detail.setCalibKitExpiredDate(calibEnc.getExpirationDate());
			}
			
			
			String jsonDetail = JsonUtil.toJsonString(detail);
			//System.out.println("--->%>>>>>%"+jsonDetail);
			record.setDetail(jsonDetail);	
			
			//update data to server
			logger.debug("upload calibration record to server");
			server.createCalibration(record);
		});				
	}    
    
	//#481 - [CR20190417-2.10.3]新增 上傳後刪除 Image File
	private void deleteCalibImages() {
		
		DeXipherSettings settings = DeXipherSettings.getInstance();
		
		if (!settings.getDexipher_delete_image_after_uploading()) {
			return;
		}
		
		Observable.just(1) 
		.observeOn(Schedulers.io())		
		.subscribe(s->{
			try {
				if (null != a1CalibImgPath) {
						FileUtils.deleteDirectory(new File(a1CalibImgPath));
				}
			} catch (Exception ex) {
				logger.error("failed to delete a1 calib images",ex);
			}
			try {
				if (null != fluorCalibImgPath) {
						FileUtils.deleteDirectory(new File(fluorCalibImgPath));
				}
			} catch (Exception ex) {
				logger.error("failed to delete fluor calib images",ex);
			}
		});				
	}	
    //==================================================
    //
    // A1 Home Calibration Functions
    //
    //==================================================    
    private String getWellCalibImagePath() {
    	try {
    		String path = DeXipherSettings.getInstance().getReader_image_location();
		    Date date = new Date();
		    String pattern = "yyyyMMddHHmmss";	
		    SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		    File file = new File(path, String.format("wellcalib_%s",sdf.format(date)));
		    return file.getCanonicalPath();
    	} catch (Exception ex) {
    		logger.error("set well calib path error", ex);
    	}
    	return "";
    }
    
	private void setFramePattern() {
		pattern = reader.getFramePatternFactory().get("take35");		
	}
	
	private void init_photoGrid() {

		photoGrid = new PhotoGridPane();		
				
		imagePane.getChildren().add(photoGrid);
				
		photoGrid.init(pattern.getRowNum(), pattern.getColNum());		
	}
	
	private void registerAction_imagePane() {
		
		Observable.merge(
				JavaFxObservable.valuesOf(imagePane.widthProperty()),
				JavaFxObservable.valuesOf(imagePane.heightProperty()))
		.subscribe(v->resizePhotoGrid());
		
	}

	private void resizePhotoGrid() {
		final double margin = 0;
		final double ratio = ((double)4/3) * ((double)pattern.getColNum()/pattern.getRowNum()); // width|height ratio
					
		double w = imagePane.getWidth()-2*margin;
		double h = imagePane.getHeight()-2*margin;
		
		if (w<=0||h<=0) return;
		
		double new_w = w*0.7;
		double new_h = h*0.7;
		
		if ( new_w/ratio > new_h) new_w = new_h*ratio;
		else new_h = new_w/ratio;
		
		//photoGrid.setGridLinesVisible(true);		
		
		photoGrid.setPrefSize(new_w, new_h);
		photoGrid.setTranslateX((imagePane.getWidth()-new_w)/2+margin);
		photoGrid.setTranslateY((imagePane.getHeight()-new_h)/2+margin);

		/*
		StackPane.setMargin(photoGrid, new Insets(
				(h-new_h)/2+margin,
				(w-new_w)/2+margin,
				(h-new_h)/2+margin,
				(w-new_w)/2+margin
				));
				*/
				
	}
    
    private Observable<?> calibrateA1HomeRx() {
    	return Observable.just(1)
    	.observeOn(JavaFxScheduler.platform())    	
    	.doOnNext(n->{
			String msg = I18N.get("status.msg.a1_calibrating");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);			
    	})    	
    	.doOnNext(n->{
    		photoGrid.reset();
    		imagePane.setVisible(true);
    	})
    	.doOnNext(n->updateA1CalibState(CalibState.PROCESSING))
    	.flatMap(n->{
    		// get image location
    		a1CalibImgPath = getWellCalibImagePath();
    		logger.debug("calib image path: {}", a1CalibImgPath);
    		
    		RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();
    		reader.setWellCenterParams(
    				a1Home.getValue(Type.A1Home_X),
    				a1Home.getValue(Type.A1Home_Y),
    				a1Home.getValue(Type.A1Home_Z),
    				0,
    				a1CalibImgPath,
    				pattern,
    				null);

    		return reader.detectWellCenter();		
    	})
    	.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::processWellCenterDetEvent)
		.doOnComplete(()->updateA1CalibState(CalibState.SUCCESS))
    	.doOnError(ex->updateA1CalibState(CalibState.FAIL));
    }
    

    private Observable<?> writeA1CalibResultRx() {
    	return Observable.just(1)
    	.filter(n->(CalibState.SUCCESS==detail.getA1CalibState()))
    	.flatMap(n->{
    		logger.info("write a1 calib result:{},{},{}", detail.getA1HomeX(),detail.getA1HomeY(), detail.getA1HomeZ());
    		return reader.setA1Home(detail.getA1HomeX(),detail.getA1HomeY(), detail.getA1HomeZ());
    	});    	
    }
    
    private void processWellCenterDetEvent(WellCenterDetInfo info) {
		switch(info.getState()) {
		case DET_INIT:
			logger.debug("*** INITIAL ***");
			break;
			
		case PHOTO_CAPTURE:
			logger.debug("*** PHOTO CAPTURE ***");
			logger.debug("frame idx:{}", info.getFrameIdx());
			logger.debug("frame path:{}", info.getphotoPath());
			
			if(info.getphotoSaveFlag()) {
				Image img = ImageUtil.getImage(info.getphotoPath());
				photoGrid.setImage(info.getFrameIdx(),img);
			}
			
			break;
			
		case DET_RESULT:			
			int offsetX = (int)info.getrealWellCenterX();
			int offsetY = (int)info.getrealWellCenterY();

			RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();
			
			int newX = a1Home.getValue(Type.A1Home_X) + offsetX;
			int newY = a1Home.getValue(Type.A1Home_Y) + offsetY;

			updateA1CalibResult(offsetX, offsetY, newX, newY);
			
			//check criteria			
			if ((Math.abs(offsetX) >= Math.abs(a1CalibCriteriaX)) ||
				(Math.abs(offsetY) >= Math.abs(a1CalibCriteriaY)) ) {
				throw new DeXipherException(Reason.WELL_CALIB_OFFSET_OUT_OF_RANGE);
			}
			break;
			
		default:
			logger.error("UNKNOWN WELL CALIB EVENT({})", info.getState());
			break;	
		}
    }        
    
    //==================================================
    //
    // Fluorescence Calibration Functions
    //
    //==================================================         
    private String getFluorCalibImagePath() {
    	try {
    		String path = DeXipherSettings.getInstance().getReader_image_location();
		    Date date = new Date();
		    String pattern = "yyyyMMddHHmmss";	
		    SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		    File file = new File(path, String.format("calib_%s",sdf.format(date)));
		    return file.getCanonicalPath();
    	} catch (Exception ex) {
    		logger.error("set fluor calib path error", ex);
    	}
    	return "";
    }    
    
	private void setFluorPlateLayout() {
		CalibrationOperator calibOp = reader.getCalibrationOperator();
		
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
	
	private void init_fluorCalibResultTable() {
		//level
		TableColumn<FluorCalibLevel, String> levelCol = new TableColumn<>();
		//#602 - 視窗多國語系修改
		levelCol.textProperty().bind(I18N.createStringBinding("common.level"));
		levelCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().index)));
		//current
		TableColumn<FluorCalibLevel, String> currentCol = new TableColumn<>();
		//#602 - 視窗多國語系修改
		currentCol.textProperty().bind(I18N.createStringBinding("calib.current_value"));
		currentCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().currentValue)));
		//expected
		TableColumn<FluorCalibLevel, String> expectedCol = new TableColumn<>();
		//#602 - 視窗多國語系修改
		//expectedCol.textProperty().setValue("Expected");
		expectedCol.textProperty().bind(I18N.createStringBinding("calib.expected_value"));
		expectedCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().expectedValue)));
		//calibrate
		TableColumn<FluorCalibLevel, String> calibrateCol = new TableColumn<>();
		//#602 - 視窗多國語系修改
		//calibrateCol.textProperty().setValue("Calibrated");
		calibrateCol.textProperty().bind(I18N.createStringBinding("calib.calibrated_value"));
		calibrateCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().calibValue)));
		//cv
		TableColumn<FluorCalibLevel, String> cvCol = new TableColumn<>();
		//#602 - 視窗多國語系修改
		//cvCol.textProperty().setValue("CV(%)");
		cvCol.textProperty().bind(I18N.createStringBinding("calib.cv"));
		cvCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().cv)));
		
		fluorCalibResultTable.setPlaceholder(new Label(""));
		
		fluorCalibResultTable.getColumns().addAll(
				levelCol,
				currentCol,
				expectedCol,
				calibrateCol,
				cvCol
				);		
	}
    
	private void fluorCalib_onInit() {
		imagePane.setVisible(false);
		
 		CalibrationOperator caliOp = reader.getCalibrationOperator();
		int wellnum = caliOp.getLotWells().size()+caliOp.getControlWells().size();	

		progressController.initAssayText(wellnum);
		progressController.setProgress(ProgressBar.INDETERMINATE_PROGRESS, false);	

		// Log
		UICoordinator.getInstance().getLogSummary().calibrationStartLog();
		
		String msg = I18N.get("status.msg.calibrating");
		StatusBarHelper.updateMessage(MessageLevel.High, msg);					
	}
	
	private void fluorCalib_onStart() {
		CalibrationOperator caliOp = reader.getCalibrationOperator();		
		plateUI.startAnimation(caliOp.getLotWells().get(0));
		
		progressController.setProgress(0.0, false);
		progressController.updateRemaingTime(150);
		progressController.startTimer();		
	}
	
	private void fluorCalib_onComplete() {
		
		CalibrationOperator calibOp = reader.getCalibrationOperator();
		
		if (calibOp.isResultValid()) {
			updateFluorCalibState(CalibState.SUCCESS);
		} else {
			updateFluorCalibState(CalibState.FAIL);
		}
		
		plateUI.stopAnimation();
		progressController.stopTimer();
		progressController.setRemainingTimeText("00:00:00");
		progressController.setProgress(1.0, false);

		// Log
		logger.info("calibration finished");
		UICoordinator.getInstance().getLogSummary().calibrationCompleteLog();
				
	}
	
	private void fluorCalib_onError(Throwable ex) {

		logger.error("calibration failed", ex);

		updateFluorCalibState(CalibState.FAIL);		
		
		plateUI.stopAnimation();
		progressController.stopTimer();

					
	}
	
	private void fluorCalib_onFinal() {
		plateUI.stopAnimation();
		progressController.stopTimer();
	}
	
	private Observable<?> calibrateFluorRx() {
		
 		DeXipherSettings settings = DeXipherSettings.getInstance();
 		CalibrationOperator caliOp = reader.getCalibrationOperator();
		
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(i->fluorCalib_onInit())
		.doOnNext(n->updateFluorCalibState(CalibState.PROCESSING))
		.observeOn(Schedulers.io())
		.doOnNext(i->analyzeCalibScanPath())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(i->fluorCalib_onStart())
		.observeOn(Schedulers.io())		
		.flatMap(i->{
	 		this.fluorCalibImgPath = getFluorCalibImagePath();
	 		int exposure_time = settings.getReader_fl2_exposure_time();	
	 		caliOp.setJpgQuality(settings.getDexipher_jpg_quality());
	 		caliOp.setDeleteRawImage(settings.isDexipher_delete_raw_image());
	 		return reader.calibrate(exposure_time, fluorCalibImgPath, false);
		})
		.observeOn(Schedulers.io())
		.doOnNext(this::processFluorCalibEvent)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::refreshFluorCalibUI)
		.doOnComplete(()->fluorCalib_onComplete())
		.doOnError(this::fluorCalib_onError)	
		.doFinally(()->fluorCalib_onFinal());
	}
    
	private void processFluorCalibEvent(CalibrationProgress progress) {
		switch(progress.getType()) {
		case LotWell_Done:
			this.calibEnc = findCalibrationEnc(progress);
			break;
		default:
			break;
		}
	}
	
	private void refreshFluorCalibUI(CalibrationProgress progress) {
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
			
			String msg = I18N.get("status.msg.goto_well", Plate96Info.Index2Name(progress.getWellIdx()));
			StatusBarHelper.updateMessage(MessageLevel.High, msg);

			plateUI.stopAnimation();
			plateUI.startAnimation(progress.getWellIdx());
			break;
		case LotWell:			
			logger.debug("lot well:{}, raw:{} value:{}", progress.getWellIdx(), progress.getRawValue(), progress.getValue());			
			logger.debug("image:{}", progress.getImgPath());
			
			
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
		case ControlWell_Done:
			plateUI.stopAnimation();
			break;
		case LotWell_Done:
			updateFluorCalibKitInfo(this.calibEnc.getKitId(), 
					this.calibEnc.getLotNumber(), 
					this.calibEnc.getExpirationDate());
			break;
		case Calculate_Done:
			refreshFluorCalibResult();
			checkFluorCalibResultValid();
			break;
		default:
			break;
		}    				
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
		
	private void refreshFluorCalibResult() {
		CalibrationOperator calibOp = reader.getCalibrationOperator();
		
		Coefficient coeff = calibOp.getCoefficient();
		
		this.updateFluorCalibResult(coeff.getSlope(), coeff.getIntercept());

		double[] currentValues = calibOp.getResults();
		double[] expectedValues = calibOp.getStandards();
		double[] calibResults = calibOp.getCalibResults();
		double[] cvResults = calibOp.getCvResults();
		
		for (int i=0; i<expectedValues.length; i++) {
			FluorCalibLevel item = new FluorCalibLevel();
			item.index = i;
			item.currentValue = currentValues[i];
			item.expectedValue = expectedValues[i];
			item.calibValue = floor(calibResults[i],2);
			item.cv = floor(cvResults[i],4)*100;
			this.fluorCalibResultTable.getItems().add(item);
		}	
		
		List<Integer> wells = calibOp.getIncorrectControlWells();
		for (int i=0; i<wells.size(); i++) {
			int idx = wells.get(i);						
			plateUI.setBackgroundIcon(idx, WellTypeDesc.CALIB_ERROR.image(), Plate96Info.Index2Name(idx), true);
		}
		
		detail.setCurrentValues(currentValues);
		detail.setExpectedValues(expectedValues);
		detail.setCalibResults(calibResults);
		detail.setCvResults(cvResults);

	}
		
	private void checkFluorCalibResultValid() {
		CalibrationOperator calibOp = reader.getCalibrationOperator();		
		if (!calibOp.isResultValid()) throw new DeXipherException(Reason.CALIB_CV_INCORRECT);
	}

	
	public double floor(double value, int numAfterPoint) {
		return (int)(Math.floor(value*Math.pow(10, numAfterPoint)))/Math.pow(10, numAfterPoint);
	}
	
    private Observable<?> writeFluorCalibResultRx() {
    	return Observable.just(1)
    	.filter(e->(CalibState.SUCCESS==detail.getFluorCalibState()))
    	.flatMap(e->{
    		CalibrationOperator calibOp = reader.getCalibrationOperator();
    		Coefficient coef = calibOp.getCoefficient();
    		logger.info("write fluor calib result:{},{}", coef.getSlope(), coef.getIntercept());
    		CalibrationParameter calibRecord = new CalibrationParameter(
    				coef.getSlope(), 
    				coef.getIntercept(), 
    				System.currentTimeMillis());		
    		return reader.setCalibrationData(calibRecord);    		
    	});
    }
}
