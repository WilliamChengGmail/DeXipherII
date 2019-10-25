package tirc.ma.dexipher2.views.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.PictureDetailController;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeDone;
import tirc.ma.modules.reader.bmb.intf.RBMotorSensorStatusResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStatusResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone.RBStatusType;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.AutoFocusProgress;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.ImageUtil;
import tirc.ma.reader.LocationInPlate;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.ReaderManager.EnableState;
import tirc.ma.reader.ReaderManager.OpenState;
import tirc.memoryshare.ImageListener;
import tirc.memoryshare.ImageMemoryReader;

public class ServiceBasicController{

	public static String FXML_PATH = "fxml/service/ServiceBasic.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(ServiceBasicController.class);
	
	private enum LabelStyle {
		NONE ("-fx-background-color: WHITE; -fx-text-fill: BLACK;"),
		HIGHLIGHT ("-fx-background-color: ROYALBLUE; -fx-text-fill: WHITE;"),
		NORMAL ("-fx-background-color: GREEN; -fx-text-fill: WHITE;"), 
		ERROR ("-fx-background-color: RED; -fx-text-fill: WHITE;");
		
		private String style = "";
		private LabelStyle(String style) {
			this.style = style;
		}
		public String getStyle() {
			return style;
		}
	}
	
	private static float UM_PER_STEP = 0.3125f; //um  //TODO
	
	@FXML
    private ComboBox<String> cbWellNum;
	
    @FXML
    private Button btnRefreshStep;

    @FXML
    private Label curStepX;

    @FXML
    private Label curStepY;

    @FXML
    private Label curStepZ;

    @FXML
    private TextField offsetStepX;

    @FXML
    private Button btnIncY;

    @FXML
    private Button btnDecX;

    @FXML
    private Button btnIncX;

    @FXML
    private Button btnDecY;

    @FXML
    private TextField offsetStepY;

    @FXML
    private Button btnDecZ;

    @FXML
    private Button btnIncZ;

    @FXML
    private TextField offsetStepZ;

    @FXML
    private TextField distStepX;

    @FXML
    private TextField distStepY;

    @FXML
    private TextField distStepZ;

    @FXML
    private Button btnClearStep;
    
    @FXML
    private Button btnMotorGo;

    @FXML
    private Button btnGoHome;

    @FXML
    private Button btnGoA1Home;

    @FXML
    private Button btnLoadA1Home;

    @FXML
    private Button btnSetA1Home;

    @FXML
    private Button btnHoming;

    @FXML
    private Button btnSearchMax;

    @FXML
    private Label lbBMBReady;
    
    @FXML
    private Label lbCameraReady;
    
    @FXML
    private Label lbSystemInit;

    @FXML
    private Label lbServiceMode;

    @FXML
    private Label lbLidState;

    @FXML
    private Label lbCameraPower;

    @FXML
    private Label lbModelType;

    @FXML
    private Label lbBLState;

    @FXML
    private Label lbFLState;

    @FXML
    private Label lbFLBrightness;

    @FXML
    private Label lbFLShutterState;

    @FXML
    private Label lbFLTemp;

    @FXML
    private Label lbFLOperHour;

    @FXML
    private Label lbSystemTemp;
	
    @FXML
    private Label lbBLSensorState;

    @FXML
    private Label lbBLSensorValue;

    @FXML
    private Label lbFLSensorState;

    @FXML
    private Label lbFLSensorValue;

    @FXML
    private Label lbMasterStatus;

    @FXML
    private Label lbStandbyLed;

    @FXML
    private Label lbWarningLed;    
    
    @FXML
    private Label lbMotorMaxStepX;

    @FXML
    private Label lbMotorMaxStepY;

    @FXML
    private Label lbMotorMaxStepZ;

    @FXML
    private Label lbMotorOperLifeX;

    @FXML
    private Label lbMotorOperLifeY;

    @FXML
    private Label lbMotorOperLifeZ;
    
    @FXML
    private Label lbShutterOperLife;
    
    @FXML
    private Label lbMotorRunningStatusX;
    
    @FXML
    private Label lbMotorRunningStatusY;
    
    @FXML
    private Label lbMotorRunningStatusZ;

    @FXML
    private Label lbLidRunningStatus;

    @FXML
    private Label lbShutterRunningStatus;
        
    @FXML
    private Label lbMotorEdgeX0;

    @FXML
    private Label lbMotorEdgeY0;

    @FXML
    private Label lbMotorEdgeZ0;

    @FXML
    private Label lbLidEdge0;

    @FXML
    private Label lbShutterEdge0;

    @FXML
    private Label lbMotorEdgeX1;

    @FXML
    private Label lbMotorEdgeY1;

    @FXML
    private Label lbMotorEdgeZ1;

    @FXML
    private Label lbLidEdge1;

    @FXML
    private Label lbShutterEdge1;
    
    
    @FXML
    private Label lbHealthMotorY;

    @FXML
    private Label lbHealthMotorZ;

    @FXML
    private Label lbHealthBL;

    @FXML
    private Label lbHealthFLShutter;

    @FXML
    private Label lbHealthMotorX;

    @FXML
    private Label lbHealthLid;

    @FXML
    private Label lbHealthFL;

    @FXML
    private Label lbHealthFan;

    @FXML
    private Label lbHealthFLIso;

    @FXML
    private Label lbHealthFLTemp;

    @FXML
    private Label lbHealthHeatSink;

    @FXML
    private Label lbHealthMemory;

    @FXML
    private Label lbHealthLightGuide;

    @FXML    
    private Button btnServiceModeOn;

    @FXML    
    private Button btnServiceModeOff;    

    @FXML
    private Button btnLidOpen;

    @FXML
    private Button btnLidClose;

    @FXML
    private Button btnBLOn;

    @FXML
    private Button btnBLOff;

    @FXML
    private Button btnFLOn;

    @FXML
    private Button btnFLOff;

    @FXML
    private TextField fLBrightSetting;

    @FXML
    private Button btnFLShutterOpen;

    @FXML
    private Button btnFLShutterClose;

    @FXML
    private Button btnCameraOn;

    @FXML
    private Button btnCameraOff;

    @FXML
    private TextField bLExpSetting;
    
    @FXML
    private TextField fL1ExpSetting;

    @FXML
    private TextField fL2ExpSetting;
    
    @FXML
    private Button btnLoadExposure;

    @FXML
    private Button btnSaveExposure;

    @FXML
    private TextField calibFactor;
    
    @FXML
    private TextField calibBlank;

    @FXML
    private Label calibDate;
    
    @FXML
    private Button btnCalibLoad;

    @FXML
    private Button btnCalibSave;
    
    @FXML
    private TextField tfSN1;
    @FXML
    private TextField tfSN2;
    @FXML
    private TextField tfSN3;
    @FXML
    private TextField tfSN4;
    @FXML
    private TextField tfSN5;
    @FXML
    private TextField tfSN6;    
    @FXML
    private Button btnLoadSN;
    @FXML
    private Button btnSaveSN;
    @FXML
    private Button btnClearSN;
    

    @FXML
    private Button btnCamPreviewOn;

    @FXML
    private Button btnCamPreviewOff;

    @FXML
    private TextField tfCamExposure;

    @FXML
    private Button btnSetCamExposure;

    @FXML
    private Button btnCamTake;

    @FXML
    private TextField tfAutoFocusInitPos;

    @FXML
    private TextField tfAutoFocusExposure;

    @FXML
    private TextField tfAutoFocusRange;
    
    @FXML
    private TextField tfAutoFocusResult;

    @FXML
    private Button btnAutoFocusRun;

    @FXML
    private Label lbAutoFocusDesc;
    
    @FXML 
    private ComboBox<String> cbPixelFormat;
    
    @FXML
    private Canvas preview_canvas;
    
    
    //============================================================
    // recognize 
    @FXML
    private RadioButton v5RadioBtn;

    @FXML
    private ToggleGroup beadTypeToggleGroup;

    @FXML
    private RadioButton v8RadioBtn;

    @FXML
    private CheckBox recogImgChkBox;

    @FXML
    private HBox recogImgInfoPane;

    @FXML
    private TextField recogImgTextField;

    @FXML
    private Button recogImgSelectBtn;

    @FXML
    private Label recogBeadCountLabel;

    @FXML
    private Button recogBtn;

    @FXML
    private Button recogDetailBtn;
    
    //============================================================
    // recognize 
    private List<BeadInfo> recogResult;
    private WorkspaceController workspaceController;
    private String recogImgPath; 
    
    private ReaderManager reader;
    
	private ArrayList<Disposable> disposableList = new ArrayList<Disposable>();
    
    @FXML
	private void initialize() {
    	logger.debug("ServiceBasicController initialize");    	
    	
    	reader = UICoordinator.getInstance().getReaderManager();
    	
    	init_wellNumCombo();
    	init_cbCameraPixel();
    	    	
    	registerAction_readerStatus();
    	
    	registerAction_btnRefreshStep();
    	registerAction_wellNumCombo();
    	registerAction_motorMoveButtons();
    	registerAction_btnMotorGo();
    	registerAction_btnClearStep();
    	registerAction_btnGoHome(); 
    	registerAction_btnGoA1Home();
    	registerAction_btnHoming();
    	registerAction_btnSearchMax();
    	registerAction_btnLoadA1Home();
    	registerAction_btnSetA1Home();	
    	
    	registerAction_serviceModeButtons();
    	registerAction_lidButtons();
    	registerAction_cameraPowerButtons();
    	registerAction_bLButtons();
    	registerAction_fLButtons();
    	registerAction_flShutterButtons();
    	
    	registerAction_expSettingButtons();
    	registerAction_calibButtons();
    	
    	registerAction_snButtons();
    	
    	registerAction_cameraPreviewButtons();
    	registerAction_btnSetCamExposure();
    	registerAction_btnCamTake();
    	registerAction_btnAutoFocusRun();
    	
    	registerAction_recognize();
    	
    	
		ImageMemoryReader.getInstance().setImageListener(new ImageListener() {
			@Override
			public void onUpdate(Image image) {
				//#566 - 掃描約10~14個well後，掃盤的動作就停止，最後camera斷線
				 Platform.runLater(()->{
					 GraphicsContext g = preview_canvas.getGraphicsContext2D();
					 g.drawImage(image, 0, 0, preview_canvas.getWidth(), preview_canvas.getHeight());
				 });
			}			
		});

    }
    

	private void init_cbCameraPixel() {
		cbPixelFormat.getItems().add(PixelFormat.Mono8.name());
		cbPixelFormat.getItems().add(PixelFormat.Mono12.name());
		
		cbPixelFormat.getSelectionModel().select(1);		
	}


	private void init_wellNumCombo() {
		for (int i=0; i<96; i++) {
			cbWellNum.getItems().add(Plate96Info.Index2Name(i));
		}
	}
	
	private void registerAction_wellNumCombo() {
		JavaFxObservable.actionEventsOf(cbWellNum)
		.subscribe(ae->{
			String value = cbWellNum.getValue();			
			int num = -1;
			
			try {
				num = Integer.valueOf(value);
			} catch (Exception e) {
			}
			
			if (num < 0) {
				num = Plate96Info.Name2Index(value);
			}
			
			if (num >= 0 && num <96) {
				ReaderManager reader = UICoordinator.getInstance().getReaderManager();
				
				Plate96Info plateInfo = reader.getPlateInfo();
								
				int a1_stepX = 0;
				int a1_stepY = 0;
				int a1_stepZ = 0;
				RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();				
				if (null != a1Home) {
					a1_stepX = a1Home.getValue(Type.A1Home_X);
					a1_stepY = a1Home.getValue(Type.A1Home_Y);
					a1_stepZ = a1Home.getValue(Type.A1Home_Z);					
				}
				
				LocationInPlate location = plateInfo.getWell(num);
				int stepX = (int) (a1_stepX + location.getX()/UM_PER_STEP);
				int stepY = (int) (a1_stepY + location.getY()/UM_PER_STEP);
				int stepZ = a1_stepZ;
				
				distStepX.setText(String.valueOf(stepX));
				distStepY.setText(String.valueOf(stepY));
				distStepZ.setText(String.valueOf(stepZ));
												
				logger.debug("num is {}", num);
			} else {
				logger.debug("unknown input:{}", num);
				distStepX.setText("");
				distStepY.setText("");
				distStepZ.setText("");
			}
			
		});		
	}    
    
	private void registerAction_btnClearStep() {
		JavaFxObservable.actionEventsOf(btnClearStep)
		.subscribe(ae->{
			distStepX.setText("0");
			distStepY.setText("0");
			distStepZ.setText("0");
		});
	}    
	
	private void registerAction_btnRefreshStep() {
    	
    	JavaFxObservable.actionEventsOf(btnRefreshStep)
    	.flatMap(ae->updateCurMotorStep()
    			.doOnComplete(()->UICoordinator.getInstance().showNotification("INFO", "Refresh Completed"))
    	)
		.observeOn(JavaFxScheduler.platform())
    	.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());    		
    	})
    	.retry()
    	.subscribe();
	}
    
	private void registerAction_motorMoveButtons() {
	
		List<Observable<ActionEvent>> obButtonActions = new ArrayList<>();
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnIncX));
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnDecX));
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnIncY));
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnDecY));
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnIncZ));
		obButtonActions.add(JavaFxObservable.actionEventsOf(btnDecZ));
		
		Observable.merge(obButtonActions)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();
			
			int step = 0;						

			if (ae.getSource()==btnIncX || ae.getSource()==btnDecX) {
				step = Integer.valueOf(offsetStepX.getText());
				if (ae.getSource() == btnDecX) { step *= -1; }
				obTasks.add(reader.moveStep(step, 0, 0));							
			} 
			else if (ae.getSource()==btnIncY || ae.getSource()==btnDecY) {
				step = Integer.valueOf(offsetStepY.getText());
				if (ae.getSource() == btnDecY) { step *= -1; }
				obTasks.add(reader.moveStep(0, step, 0));							
			}
			else if (ae.getSource()==btnIncZ || ae.getSource()==btnDecZ) {
				step = Integer.valueOf(offsetStepZ.getText());
				if (ae.getSource() == btnDecZ) { step *= -1; }
				obTasks.add(reader.moveStep(0, 0, step));							
			}				
			
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			}
		})
		.retry()
		.subscribe();				
	}
	
    private void registerAction_btnMotorGo() {

    	JavaFxObservable.actionEventsOf(btnMotorGo)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();

			int step_x = 0;
			int step_y = 0;
			int step_z = 0;
				
			step_x = Integer.valueOf(distStepX.getText());
			step_y = Integer.valueOf(distStepY.getText());
			step_z = Integer.valueOf(distStepZ.getText());
			
			if (step_x<0 || step_y<0 || step_z<0) {
				throw new RuntimeException("Please input a positive value.");		
			}

			obTasks.add(reader.gotoPosition(step_x, step_y, step_z));						
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())
    	.doOnError(e->{
    		if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			}
    	})
    	.retry()
    	.subscribe();
	}
  
	private void registerAction_btnGoHome() {
				
    	JavaFxObservable.actionEventsOf(btnGoHome)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();
			
			obTasks.add(reader.goHome());
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});
		})
		.observeOn(JavaFxScheduler.platform())    	
    	.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
    	})
    	.retry()
    	.subscribe();	
	}

	private void registerAction_btnGoA1Home() {

    	JavaFxObservable.actionEventsOf(this.btnGoA1Home)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();

			obTasks.add(reader.gotoA1Home());
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())
    	.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());    		
    	})
    	.retry()
    	.subscribe();		
	}
	
	private void registerAction_btnHoming() {

		JavaFxObservable.actionEventsOf(this.btnHoming)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();

			obTasks.add(reader.motorHoming());
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())    	
    	.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());    		
    	})
    	.retry()
    	.subscribe();			
	}
	private void registerAction_btnSearchMax() {

    	JavaFxObservable.actionEventsOf(this.btnSearchMax)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();

			obTasks.add(reader.searchMaxSteps());
			obTasks.add(updateMaxMotorStep());
			obTasks.add(updateCurMotorStep());
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Motor Operation Completed");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())    	
    	.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());    		
    	})
    	.retry()
    	.subscribe();		
	}
	
	private void registerAction_btnLoadA1Home() {
    	JavaFxObservable.actionEventsOf(btnLoadA1Home)    	
    	.subscribe(ae->{
    		int x = reader.a1HomeProeprty().get().getValue(Type.A1Home_X);
    		int y = reader.a1HomeProeprty().get().getValue(Type.A1Home_Y);
    		int z = reader.a1HomeProeprty().get().getValue(Type.A1Home_Z);
    		this.distStepX.setText(String.valueOf(x));
    		this.distStepY.setText(String.valueOf(y));
    		this.distStepZ.setText(String.valueOf(z));
			UICoordinator.getInstance().showNotification("INFO", "Load A1Home Completed");
			logger.info("LOAD A1 HOME - {},{},{}", x, y, z);
    	});		
	}
	
	private void registerAction_btnSetA1Home() {
		JavaFxObservable.actionEventsOf(btnSetA1Home)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();
			
			int step_x = 0;
			int step_y = 0;
			int step_z = 0;
				
			step_x = Integer.valueOf(distStepX.getText());
			step_y = Integer.valueOf(distStepY.getText());
			step_z = Integer.valueOf(distStepZ.getText());
				
			if (step_x<0 || step_y<0 || step_z<0) {
				throw new RuntimeException("Please input a positive value");					
			}
				
			obTasks.add(reader.setA1Home(step_x, step_y, step_z));				

			logger.info("SET A1 HOME - {},{},{}", step_x, step_y, step_z);

			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Set A1Home Completed");
						logger.info("SET A1 HOME - COMPLETED");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});
		})
		.observeOn(JavaFxScheduler.platform())		
		.doOnError(e->{
    		if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
				logger.error("SET A1 HOME - FAILED", e);
			}
		})
		.retry()
		.subscribe();
	}
	
	
	private void registerAction_serviceModeButtons() {
    	
    	JavaFxObservable.actionEventsOf(btnServiceModeOn)
    	.flatMap(ae->reader.setServiceMode(EnableState.ENABLE)
				.observeOn(JavaFxScheduler.platform())
    			.doOnComplete(()->{
    				UICoordinator.getInstance().showNotification("INFO", "ServiceMode ON");
    				logger.info("SET SERVICE_MODE ON - COMPLETED");
    			})
    	)
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET SERVICE_MODE ON - FAILED", e);
		})
    	.retry()
    	.subscribe();

    	JavaFxObservable.actionEventsOf(btnServiceModeOff)
    	.flatMap(ae->reader.setServiceMode(EnableState.DISABLE)
				.observeOn(JavaFxScheduler.platform())
    			.doOnComplete(()->{
   					UICoordinator.getInstance().showNotification("INFO", "ServiceMode OFF");
    				logger.info("SET SERVICE_MODE OFF - COMPLETED");
    			})
    	)
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET SERVICE_MODE OFF - FAILED", e);
		})
    	.retry()
    	.subscribe();	
	}
		
	private void registerAction_lidButtons() {
		
	   	JavaFxObservable.actionEventsOf(this.btnLidOpen)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			
			obTasks.add(reader.setLid(OpenState.OPEN, 50));				
			
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Lid Open Completed");
						logger.info("SET LID OPEN - COMPLETED");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});

		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET LID OPEN - FAILED", e);
		})
    	.retry()    	
    	.subscribe();		

	   	JavaFxObservable.actionEventsOf(this.btnLidClose)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			

			int orig_service = reader.statusProperty().get().getStatus(RBStatusType.SERVICE_MODE);
    			
   			// lid close only work when service mode is on
   			// check current service mode. enable service if service is disable 
   			if (0==orig_service) {
   				obTasks.add(reader.setServiceMode(EnableState.ENABLE));
   				obTasks.add(Observable.timer(1, TimeUnit.SECONDS));
   			}
    				
			obTasks.add(reader.setLid(OpenState.CLOSE, 50));			
				
			// restore orig. service mode status 
   			if (0==orig_service) {
   				obTasks.add(reader.setServiceMode(EnableState.DISABLE));
   			}

			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Lid Close Completed");
						logger.info("SET LID CLOSE - COMPLETED");
					})
					.doOnSubscribe(d->{
						UICoordinator.getInstance().readerOccupiedProperty().set(true);
					})
					.doFinally(()->{
						UICoordinator.getInstance().readerOccupiedProperty().set(false);						
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET LID CLOSE - FAILED", e);
		})
    	.retry() 
    	.subscribe();		

	
	}
	private void registerAction_cameraPowerButtons() {
		
	   	JavaFxObservable.actionEventsOf(this.btnCameraOn)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setCameraPower(EnableState.ENABLE));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Camera Power ON");
						logger.info("SET CAMERA POWER ON - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());	
			logger.error("SET CAMERA POWER ON - FAILED", e);			
		})
    	.retry()     	
    	.subscribe();	
	   	
	   	JavaFxObservable.actionEventsOf(this.btnCameraOff)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setCameraPower(EnableState.DISABLE));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Camera Power OFF");
						logger.info("SET CAMERA POWER OFF - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET CAMERA POWER OFF - FAILED", e);			
		})
    	.retry()    	
    	.subscribe();
	}
	
	private void registerAction_bLButtons() {
		
	   	JavaFxObservable.actionEventsOf(this.btnBLOn)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setBL(EnableState.ENABLE));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "BL ON");
						logger.info("SET BRIGHT_LED ON - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET BRIGHT_LED ON - FAILED", e);
		})
    	.retry()    	
    	.subscribe();	
	   	
	   	JavaFxObservable.actionEventsOf(this.btnBLOff)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setBL(EnableState.DISABLE));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "BL OFF");
						logger.info("SET BRIGHT_LED OFF - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());			
			logger.error("SET BRIGHT_LED OFF - FAILED", e);
		})
    	.retry()    	
    	.subscribe();
	}
	private void registerAction_fLButtons() {
		
		JavaFxObservable.actionEventsOf(this.btnFLOn)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();   			
			int power = 0;
   			power = Integer.valueOf(fLBrightSetting.getText());	
   			
			if (power<0 || power>100) {
				throw new RuntimeException("Please input a value between (0-100)");
			}
			
			logger.info("SET FLU_LED POWER:{}", power);
			
			obTasks.add(reader.setFL(EnableState.ENABLE, power));	
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "FL ON");
						logger.info("SET FLU_LED ON - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
    		if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
				logger.error("SET FLU_LED ON - FAILED", e);
			}
		})
    	.retry()  
    	.subscribe();	
	   	
	   	JavaFxObservable.actionEventsOf(this.btnFLOff)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setFL(EnableState.DISABLE, 0));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "FL OFF");
						logger.info("SET FLU_LED OFF - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET FLU_LED OFF - FAILED", e);
		})
    	.retry()      	
    	.subscribe();
		
	}

	private void registerAction_flShutterButtons() {
	
		JavaFxObservable.actionEventsOf(this.btnFLShutterOpen)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();
			obTasks.add(reader.setFLShutter(OpenState.OPEN));	
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "FL Shutter Opened");
						logger.info("SET FL SHUTTER OPEN - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET FL SHUTTER OPEN - FAILED", e);
		})
    	.retry()    	
    	.subscribe();	
	   	
	   	JavaFxObservable.actionEventsOf(this.btnFLShutterClose)
    	.flatMap(ae->{    				
			List<Observable<?>> obTasks = new ArrayList<>();			
			obTasks.add(reader.setFLShutter(OpenState.CLOSE));				
			return Observable.concat(obTasks)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "FL Shutter Closed");
						logger.info("SET FL SHUTTER CLOSE - COMPLETED");
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET FL SHUTTER CLOSE - FAILED", e);
		})
    	.retry()    	
    	.subscribe();
		
	}	
	
	private void registerAction_expSettingButtons() {
		
		JavaFxObservable.actionEventsOf(btnLoadExposure)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(ae->{
			bLExpSetting.setText(String.valueOf(DeXipherSettings.getInstance().getReader_bl_exposure_time()));
			fL1ExpSetting.setText(String.valueOf(DeXipherSettings.getInstance().getReader_fl1_exposure_time()));
			fL2ExpSetting.setText(String.valueOf(DeXipherSettings.getInstance().getReader_fl2_exposure_time()));
			
			UICoordinator.getInstance().showNotification("INFO", "Load Exposure Setting Done");
			
			logger.info("LOAD EXPOSURE SETTING - BL:{} FL1:{} FL2:{}", 
					DeXipherSettings.getInstance().getReader_bl_exposure_time(),
					DeXipherSettings.getInstance().getReader_fl1_exposure_time(),
					DeXipherSettings.getInstance().getReader_fl2_exposure_time());					
		});
		
		JavaFxObservable.actionEventsOf(btnSaveExposure)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(ae->{
			try {
				int bLSetting = Integer.valueOf(bLExpSetting.getText());
				int fL1Setting = Integer.valueOf(fL1ExpSetting.getText());
				int fL2Setting = Integer.valueOf(fL2ExpSetting.getText());
				if (bLSetting<0 || fL1Setting<0 || fL2Setting<0) {
					UICoordinator.getInstance().showNotification("ERROR", "Please input a positive value.");
					return;
				}
				DeXipherSettings.getInstance().setReader_bl_exposure_time(bLSetting);
				DeXipherSettings.getInstance().setReader_fl1_exposure_time(fL1Setting);
				DeXipherSettings.getInstance().setReader_fl2_exposure_time(fL2Setting);
				DeXipherSettings.getInstance().save();

				UICoordinator.getInstance().showNotification("INFO", "Save Exposure Setting Done");

				logger.info("SAVE EXPOSURE SETTING - BL:{} FL1:{} FL2:{}", 
						bLSetting, fL1Setting, fL2Setting);
				
			} catch (Exception e) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			}
		});
		
	}
	
	private void registerAction_calibButtons() {
		
		JavaFxObservable.actionEventsOf(btnCalibLoad)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(ae->{
			try {
				CalibrationParameter calibParam = reader.calibrationProeprty().get();
				calibFactor.setText("");
				calibFactor.insertText(0, String.valueOf(calibParam.getSlope()));
				calibBlank.setText(String.valueOf(calibParam.getIntercept()));
				
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");    
				String dateStr = sdf.format(new Date(calibParam.getTimestamp()));
				
				calibDate.setText(dateStr);
				
				UICoordinator.getInstance().showNotification("INFO", "Load Calibration Setting Done");
				
				logger.info("LOAD CALIB SETTING - SLOPE:{}, INTERCEPT:{}, DATE:{}", 
						calibParam.getSlope(), 
						calibParam.getIntercept(),
						dateStr);
				
			} catch (Exception e) {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			}
		});
		
		JavaFxObservable.actionEventsOf(btnCalibSave)
		.observeOn(JavaFxScheduler.platform())
		.flatMap(ae->{
			CalibrationParameter calibParam = new CalibrationParameter();			

			double factor = Double.valueOf(calibFactor.getText());
			int blank = Integer.valueOf(calibBlank.getText());
			long time = System.currentTimeMillis();
				
			calibParam.setSlope(factor);
			calibParam.setIntercept(blank);
			calibParam.setTimestamp(time);

			return reader.setCalibrationData(calibParam)
					.observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Save Calibration Setting Done");
						
						logger.info("SAVE CALIB SETTING - SLOPE:{}, INTERCEPT:{}", factor, blank);
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
				
				logger.info("SAVE CALIB SETTING - FAILED", e);
				
			}
		})
    	.retry()
		.subscribe();
		
	}

	private void registerAction_snButtons() {
		AtomicBoolean successFlag = new AtomicBoolean(true); 
		
		setSNTextFieldMaxLength(tfSN1, 4);
		setSNTextFieldMaxLength(tfSN2, 4);
		setSNTextFieldMaxLength(tfSN3, 4);
		setSNTextFieldMaxLength(tfSN4, 4);
		setSNTextFieldMaxLength(tfSN5, 4);
		setSNTextFieldMaxLength(tfSN6, 4);
		
		JavaFxObservable.actionEventsOf(btnLoadSN)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(ae->{
			RBGetInformationDone readerInfo = reader.informationProperty().get();
			String sn = readerInfo.getInfo(RBInfoGetType.SERIAL_NUMBER);			
			tfSN1.setText(sn);  // other field should be filled automatically.			
			UICoordinator.getInstance().showNotification("INFO", "Load Reader S/N Done");
			logger.info("LOAD READER S/N - {}", sn);
		});
		
		JavaFxObservable.actionEventsOf(btnSaveSN) 
		.flatMap(ae->{
			String sn = String.format("%-4s%-4s%-4s%-4s%-4s%-4s",tfSN1.getText(),tfSN2.getText(),tfSN3.getText(),tfSN4.getText(),tfSN5.getText(),tfSN6.getText());
			logger.debug("serial number:{}", sn);

			return reader.setSerialNumber(sn).observeOn(JavaFxScheduler.platform())
					.doOnComplete(()->{
						UICoordinator.getInstance().showNotification("INFO", "Save Reader S/N Done");
						logger.info("SAVE READER S/N - {}", sn);
					});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SAVE READER S/N - FAILED", e);
		})
    	.retry()		
		.subscribe();
		
		JavaFxObservable.actionEventsOf(btnClearSN) 
		.subscribe(ae->{
			this.tfSN1.setText("");
			this.tfSN2.setText("");
			this.tfSN3.setText("");
			this.tfSN4.setText("");
			this.tfSN5.setText("");
			this.tfSN6.setText("");
		});				
	}
		
	private void registerAction_btnAutoFocusRun() {

		AtomicLong startTime = new AtomicLong(0);
		
		JavaFxObservable.actionEventsOf(btnAutoFocusRun)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();
    			
   			tfAutoFocusResult.setText("");
   			lbAutoFocusDesc.setText("");
    			
   			int initPos = Integer.valueOf(tfAutoFocusInitPos.getText());
   			int exposure = Integer.valueOf(tfAutoFocusExposure.getText());
   			int range = Integer.valueOf(tfAutoFocusRange.getText());
    			
   			if (initPos<=0) {
   				throw new RuntimeException("Please input a postive initial position value.");
   			}
			if ( exposure<=0 ) {
   				throw new RuntimeException("Please input a postive exposure value.");
			}
   			if (range<=0) {
   				throw new RuntimeException("Please input a postive range value.");
   			}
			obTasks.add(reader.doAutoFocus(initPos, range, exposure));	
				
    		return Observable.concat(obTasks)
      				.observeOn(JavaFxScheduler.platform())
      				.filter(resp->resp instanceof AutoFocusProgress)
      				.cast(AutoFocusProgress.class)
    				.doOnNext(progress->{
    					switch(progress.getType()) {
						case FAILED:
    						UICoordinator.getInstance().showNotification("ERROR", "AutoFocus Failed");
							tfAutoFocusResult.setText("FAILED");
    						logger.info("DO AUTOFOCUS - FAILED");
							break;
						case SEARCHING:
							tfAutoFocusResult.setText("SEARCHING");
							lbAutoFocusDesc.setText(String.valueOf(progress.getPos()));
							break;
						case SUCCESS:
    						UICoordinator.getInstance().showNotification("INFO", "AutoFocus Success");
							tfAutoFocusResult.setText(String.valueOf(progress.getPos()));							
    						long executeTime = System.currentTimeMillis() - startTime.get();
    						lbAutoFocusDesc.setText(String.valueOf(executeTime)+"(ms)");
    						logger.info("DO AUTOFOCUS - COMPLETED, POS:{}, TIME:{}", progress.getPos(), executeTime);
							break;
    					}
    				})
    				.doOnSubscribe(d->{    		
    					startTime.set(System.currentTimeMillis());
    					UICoordinator.getInstance().readerOccupiedProperty().set(true);
    				})
    				.doFinally(()->{
    					UICoordinator.getInstance().readerOccupiedProperty().set(false);						
    				});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
				logger.error("DO AUTOFOCUS - FAILED", e);
			}
		})
    	.retry()		
		.subscribe();
	}

	private void registerAction_btnCamTake() {
		
		JavaFxObservable.actionEventsOf(btnCamTake)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();
			
			String path = DeXipherSettings.getInstance().getReader_image_location();
			File folder = new File(path, "snapshot");
			logger.debug("still image path:{}", folder.getCanonicalPath());

			String pixelFmt = cbPixelFormat.getSelectionModel().getSelectedItem();
						
			obTasks.add(reader.setCameraImagePath(folder));
			obTasks.add(reader.takeCameraImage(PixelFormat.valueOf(pixelFmt)));
			
    		return Observable.concat(obTasks)
    				.filter(resp->resp instanceof String)
    				.cast(String.class)
    				.observeOn(JavaFxScheduler.platform())
    				.doOnNext(imgPath->{
						UICoordinator.getInstance().showNotification("INFO", "Save image to " + imgPath);    					
						logger.info("TAKE IMAGE - COMPLETED, PATH:{}", imgPath);
    				});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("TAKE IMAGE - FAILED", e);
		})
    	.retry()		
		.subscribe();
	}

	private void registerAction_btnSetCamExposure() {
				
		JavaFxObservable.actionEventsOf(btnSetCamExposure)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();

			int exposure = Integer.valueOf(tfCamExposure.getText());
    		
			logger.debug("camera exposure:{}", exposure);
			if ( exposure<=0 ) {
				throw new RuntimeException("Please input a postive exposure value.");
			}
			
			obTasks.add(reader.setCameraExposure(exposure));	

			return Observable.concat(obTasks)
    				.observeOn(JavaFxScheduler.platform())
    				.doOnComplete(()->{
   						UICoordinator.getInstance().showNotification("INFO", "Set Camera Exposure Done");
						logger.info("SET CAMERA EXPOSURE - COMPLETED, VALUE:{}", exposure);
    				});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			if (e instanceof NumberFormatException) {
				UICoordinator.getInstance().showNotification("ERROR", "Incorrect Format:"+e.getMessage());
			} else {
				UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
				UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
				logger.error("SET CAMERA EXPOSURE - FAILED", e);
			}
		})
    	.retry()		
		.subscribe();
				
	}

	private void registerAction_cameraPreviewButtons() {
		
		JavaFxObservable.actionEventsOf(btnCamPreviewOn)
		.flatMap(ae->reader.setCameraPreview(EnableState.ENABLE)
				.observeOn(JavaFxScheduler.platform())
				.doOnComplete(()->{
					UICoordinator.getInstance().showNotification("INFO", "Camera Preview ON");
					logger.info("SET CAMERA PREVIEW ON - COMPLETED");
				})
		)
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET CAMERA PREVIEW ON - FAILED", e);
		})
    	.retry()		
		.subscribe();
		
		JavaFxObservable.actionEventsOf(btnCamPreviewOff)
		.flatMap(ae->reader.setCameraPreview(EnableState.DISABLE)
				.observeOn(JavaFxScheduler.platform())
				.doOnComplete(()->{
					UICoordinator.getInstance().showNotification("INFO", "Camera Preview OFF");
					logger.info("SET CAMERA PREVIEW OFF - COMPLETED");
				})
		)
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			UICoordinator.getInstance().showNotification("ERROR", e.getMessage());
			UICoordinator.getInstance().showNotificationBar("ERROR: "+e.getMessage());
			logger.error("SET CAMERA PREVIEW OFF - FAILED", e);
		})
    	.retry()	
		.subscribe();
		
	}

	
	private void registerAction_readerStatus() {
		// monitor initial status
		Disposable d = JavaFxObservable.valuesOf(reader.initializedProperty())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::updateButtonStatusByInitFlag)
		.flatMap(init->{			
			if (init.booleanValue()) { return updateMaxMotorStep(); } 
			else { return Observable.empty(); }
		})
		.subscribe();			
		disposableList.add(d);

		// monitor reader busy property
		d = UICoordinator.getInstance().rxGetReaderBusyStatus()
		.observeOn(JavaFxScheduler.platform())
		.subscribe(busy->{	
			updateButtonStatusByReaderStatus(busy);
			initAutoFocusInitPosition(busy);
		});			
		disposableList.add(d);

		
		// monitor motor busy property
		d = UICoordinator.getInstance().rxGetReaderMotorBusyStatus()
		.observeOn(JavaFxScheduler.platform())
		.subscribe(busy->{	
			updateButtonStatusByReaderMotorStatus(busy);
			
		});			
		disposableList.add(d);
		
		//============================================			
		// update (motor/FL) operation life 
		d = Observable.interval(10, TimeUnit.SECONDS)
		.flatMap(t->reader.getComponentOperLife())
		.cast(RBGetOperatingLifeDone.class)
		.observeOn(JavaFxScheduler.platform())
		.retry()
		.subscribe(this::refreshComponentOperLife);
		
		disposableList.add(d);
		
		//============================================			
		// update motor running status (idle or busy)
		d = Observable.interval(1, TimeUnit.SECONDS)
		.flatMap(t->reader.getMotorStatus())
		.cast(RBMotorStatusResp.class)
		.observeOn(JavaFxScheduler.platform())
		.retry()
		.subscribe(this::refreshMotorRunningStatus);		
		
		disposableList.add(d);
		
		//============================================			
		// update motor edge sensor status (idle or busy)
		d = Observable.interval(1, TimeUnit.SECONDS)
		.flatMap(t->reader.getMotorSensorStatus())
		.cast(RBMotorSensorStatusResp.class)
		.observeOn(JavaFxScheduler.platform())
		.retry()
		.subscribe(this::refreshMotorSensorStatus);
		
		disposableList.add(d);
		
		//============================================			
		// update system status 
		d = JavaFxObservable.valuesOf(reader.statusProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(this::refreshSystemStatus);
		
		disposableList.add(d);
		
		//============================================			
		// update health status 
		d = JavaFxObservable.valuesOf(reader.healthProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(this::refreshHealthStatus);
		
		disposableList.add(d);
		
		//============================================			
		// update connect status 
		d = JavaFxObservable.valuesOf(reader.connectedProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(connect->{
			if (connect) {
				setLabelText(lbBMBReady, "ONLINE", LabelStyle.NORMAL);
			} else {
				setLabelText(lbBMBReady, "OFFLINE", LabelStyle.ERROR);
			}
		});
		
		disposableList.add(d);	

		//============================================			
		// update camera status 
		d = JavaFxObservable.valuesOf(reader.cameraOnlineProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(online->{
			if (online) {
				setLabelText(lbCameraReady, "ONLINE", LabelStyle.NORMAL);
			} else {
				setLabelText(lbCameraReady, "OFFLINE", LabelStyle.ERROR);
			}
			updateButtonStatusByCameraOnline(online);
			initCamSetting(online);
		});
		
		disposableList.add(d);	
		
		//============================================
		// update reader information
		d = JavaFxObservable.valuesOf(reader.informationProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(info->{
			ReaderModel model = info.getInfo(RBInfoGetType.READER_MODEL);
			setLabelText(lbModelType, model.getDesc(), LabelStyle.NONE);
		});
		
		disposableList.add(d);	
		
		
	}
	
	private void initAutoFocusInitPosition(boolean busy) {
		if (!busy) {
			if (tfAutoFocusInitPos.getText().isEmpty()) {
				int zpos = reader.a1HomeProeprty().get().getValue(Type.A1Home_Z);
				tfAutoFocusInitPos.setText(String.valueOf(zpos));
			}
		}
	}
	
	private void initCamSetting(boolean cameraOnline) {
		if (cameraOnline) {
			int exposure = DeXipherSettings.getInstance().getReader_bl_exposure_time();
			if (tfCamExposure.getText().isEmpty()) {
				tfCamExposure.setText(String.valueOf(exposure));
			}
			
			if (tfAutoFocusExposure.getText().isEmpty()) {
				tfAutoFocusExposure.setText(String.valueOf(exposure));				
			}	
			
			int range = DeXipherSettings.getInstance().getReader_af_range();			
			if (tfAutoFocusRange.getText().isEmpty()) {
				tfAutoFocusRange.setText(String.valueOf(range));
			}
			
		}
	}
	
	private void updateButtonStatusByReaderStatus(boolean busy) {
		btnAutoFocusRun.setDisable(busy);		
	}
	
	private void updateButtonStatusByReaderMotorStatus(boolean busy) {
		btnRefreshStep.setDisable(busy);
		
		btnIncX.setDisable(busy);
		btnIncY.setDisable(busy);
		btnIncZ.setDisable(busy);

		btnDecX.setDisable(busy);
		btnDecY.setDisable(busy);
		btnDecZ.setDisable(busy);
		
		btnMotorGo.setDisable(busy);
		
		btnGoHome.setDisable(busy);
		btnGoA1Home.setDisable(busy);
		btnHoming.setDisable(busy);
		btnSearchMax.setDisable(busy);
		btnLoadA1Home.setDisable(busy);
		btnSetA1Home.setDisable(busy);
		
	}
	
	private void updateButtonStatusByCameraOnline(boolean online) {
		btnCamPreviewOn.setDisable(!online);
		btnCamPreviewOff.setDisable(!online);
		btnSetCamExposure.setDisable(!online);
		btnCamTake.setDisable(!online);
	}
	
	private void updateButtonStatusByInitFlag(boolean init) {
	    
		btnServiceModeOn.setDisable(!init);
		btnServiceModeOff.setDisable(!init);
	    
		btnLidOpen.setDisable(!init);
		btnLidClose.setDisable(!init);

	    btnCameraOn.setDisable(!init);
	    btnCameraOff.setDisable(!init);

	    btnBLOn.setDisable(!init);
	    btnBLOff.setDisable(!init);

	    btnFLOn.setDisable(!init);
	    btnFLOff.setDisable(!init);

	    btnFLShutterOpen.setDisable(!init);
	    btnFLShutterClose.setDisable(!init);
	    
	    btnCalibLoad.setDisable(!init);
	    btnCalibSave.setDisable(!init);
	    
	    btnLoadSN.setDisable(!init);
	    btnSaveSN.setDisable(!init);
	    
	}
	
	private Observable<ModuleResponse> updateCurMotorStep() {
    	return reader.getCurStep()
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(m->{
    		if (m instanceof RBMotorStepInfoResp) {
    			RBMotorStepInfoResp resp = (RBMotorStepInfoResp)m;
    			int x = resp.getValue(Type.CurPos_X_fromHome);
    			int y = resp.getValue(Type.CurPos_Y_fromHome);
    			int z = resp.getValue(Type.CurPos_Z_fromHome);
    			
    			curStepX.setText(String.valueOf(x));
    			curStepY.setText(String.valueOf(y));
    			curStepZ.setText(String.valueOf(z));
    		}
    	});
    }
	
	private Observable<ModuleResponse> updateMaxMotorStep() {
    	return reader.getMaxSteps()
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(m->{
    		if (m instanceof RBMotorStepInfoResp) {
    			RBMotorStepInfoResp resp = (RBMotorStepInfoResp)m;
    			int x = resp.getValue(Type.MotorMaxStep_X);
    			int y = resp.getValue(Type.MotorMaxStep_Y);
    			int z = resp.getValue(Type.MotorMaxStep_Z);
    			
    			lbMotorMaxStepX.setText(String.valueOf(x));
    			lbMotorMaxStepY.setText(String.valueOf(y));
    			lbMotorMaxStepZ.setText(String.valueOf(z));
    		}
    	});
	}
	
	private void refreshComponentOperLife(RBGetOperatingLifeDone operLife) {

		operLife.getAllLifeInfo().forEach((type, value)->{
			switch(type) {
			case FLUOR_LED:
				lbFLOperHour.setText(String.valueOf(value));
				break;
			case FLUOR_SHUTTER:
				lbShutterOperLife.setText(String.valueOf(value));
				break;
			case MOTOR_X:
				lbMotorOperLifeX.setText(String.valueOf(value));
				break;
			case MOTOR_Y:
				lbMotorOperLifeY.setText(String.valueOf(value));
				break;
			case MOTOR_Z:
				lbMotorOperLifeZ.setText(String.valueOf(value));
				break;
			default:
				break;			
			}
		});
	}
	
	private void refreshMotorRunningStatus(RBMotorStatusResp motorStatus) {
						
		if (motorStatus.getMotorStatusX()) {
			setLabelText(lbMotorRunningStatusX, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorRunningStatusX, "0", LabelStyle.NONE);
		}

		if (motorStatus.getMotorStatusY()) {
			setLabelText(lbMotorRunningStatusY, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorRunningStatusY, "0", LabelStyle.NONE);
		}

		if (motorStatus.getMotorStatusZ()) {
			setLabelText(lbMotorRunningStatusZ, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorRunningStatusZ, "0", LabelStyle.NONE);			
		}
		
		if (motorStatus.getMotorStatusDC()) {
			setLabelText(lbLidRunningStatus, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbLidRunningStatus, "0", LabelStyle.NONE);
		}

		if (motorStatus.getMotorStatusS()) {
			setLabelText(lbShutterRunningStatus, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbShutterRunningStatus, "0", LabelStyle.NONE);
		}
				
	}
	
	private void refreshMotorSensorStatus(RBMotorSensorStatusResp status) {
				
		if (status.getValue(RBMotorSensorStatusResp.Type.HomeSensor_X)) {
			setLabelText(lbMotorEdgeX0, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeX0, "0", LabelStyle.NONE);
		}
		if (status.getValue(RBMotorSensorStatusResp.Type.EndSensor_X)) {
			setLabelText(lbMotorEdgeX1, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeX1, "0", LabelStyle.NONE);
		}

		if (status.getValue(RBMotorSensorStatusResp.Type.HomeSensor_Y)) {
			setLabelText(lbMotorEdgeY0, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeY0, "0", LabelStyle.NONE);
		}
		if (status.getValue(RBMotorSensorStatusResp.Type.EndSensor_Y)) {
			setLabelText(lbMotorEdgeY1, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeY1, "0", LabelStyle.NONE);
		}

		if (status.getValue(RBMotorSensorStatusResp.Type.HomeSensor_Z)) {
			setLabelText(lbMotorEdgeZ0, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeZ0, "0", LabelStyle.NONE);
		}
		if (status.getValue(RBMotorSensorStatusResp.Type.EndSensor_Z)) {
			setLabelText(lbMotorEdgeZ1, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbMotorEdgeZ1, "0", LabelStyle.NONE);
		}
		
		if (status.getValue(RBMotorSensorStatusResp.Type.HomeSensor_DC)) {
			setLabelText(lbLidEdge0, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbLidEdge0, "0", LabelStyle.NONE);
		}
		if (status.getValue(RBMotorSensorStatusResp.Type.EndSensor_DC)) {
			setLabelText(lbLidEdge1, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbLidEdge1, "0", LabelStyle.NONE);
		}	
		
		if (status.getValue(RBMotorSensorStatusResp.Type.HomeSensor_S)) {
			setLabelText(lbShutterEdge0, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbShutterEdge0, "0", LabelStyle.NONE);
		}
		if (status.getValue(RBMotorSensorStatusResp.Type.EndSensor_S)) {
			setLabelText(lbShutterEdge1, "1", LabelStyle.HIGHLIGHT);
		} else {
			setLabelText(lbShutterEdge1, "0", LabelStyle.NONE);
		}	
	}
	
	private void refreshSystemStatus(RBGetStatusDone status) {
		status.getAllStatus().forEach((type, value)->{
			switch(type) {
			case SYSTEM_INITIALIZED:
				if ((int)value > 0) {
					setLabelText(lbSystemInit, "DONE", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbSystemInit, "WAITING", LabelStyle.NONE);
				}
				break;
				
			case SERVICE_MODE:
				if ((int)value > 0) {
					setLabelText(lbServiceMode, "ON", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbServiceMode, "OFF", LabelStyle.NONE);
				}
				break;

			case LID_STATE:
				if ((int)value > 0) {
					setLabelText(lbLidState, "OPEN", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbLidState, "CLOSE", LabelStyle.NONE);
				}
				break;
				
			case CAMERA_STATE:
				if ((int)value > 0) {
					setLabelText(lbCameraPower, "ON", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbCameraPower, "OFF", LabelStyle.NONE);
				}
				break;
				
			case BRIGHT_LED_STATE:
				if ((int)value > 0) {
					setLabelText(lbBLState, "ON", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbBLState, "OFF", LabelStyle.NONE);
				}
				break;
				
			case FLUOR_LED_STATE:
				if ((int)value > 0) {
					setLabelText(lbFLState, "ON", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbFLState, "OFF", LabelStyle.NONE);
				}
				break;
				
			case FLUOR_LED_BRIGHTNESS:
				setLabelText(lbFLBrightness, String.valueOf((int)value), LabelStyle.NONE);
				break;
				
			case FLUOR_SHUTTER_STATE:
				if ((int)value > 0) {
					setLabelText(lbFLShutterState, "OPEN", LabelStyle.HIGHLIGHT);
				} else {
					setLabelText(lbFLShutterState, "CLOSE", LabelStyle.NONE);
				}
				break;

			case FLUOR_LED_TEMPERATURE:
				setLabelText(lbFLTemp, String.valueOf((int)value), LabelStyle.NONE);
				break;

			case SYSTEM_TEMPERATURE:
				if ((int)value > 0) {
					setLabelText(lbSystemTemp, ">70", LabelStyle.ERROR);
				} else {
					setLabelText(lbSystemTemp, "<70", LabelStyle.NONE);
				}
				break;

			case BRIGHT_LIGHT_SENSOR_STATE:
				setLabelText(lbBLSensorState, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case BRIGHT_LIGHT_SENSOR_VALUE:
				setLabelText(lbBLSensorValue, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case FLUOR_LIGHT_SENSOR_STATE:
				setLabelText(lbFLSensorState, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case FLUOR_LIGHT_SENSOR_VALUE:
				setLabelText(lbFLSensorValue, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case MASTER_SYSTEM:
				setLabelText(lbMasterStatus, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case STANDBY_LED_STATE:
				setLabelText(lbStandbyLed, String.valueOf((int)value), LabelStyle.NONE);
				break;
			case WARNING_LED_STATE:							
				setLabelText(lbWarningLed, String.valueOf((int)value), LabelStyle.NONE);
				break;
			default:
				break;
			}
		});		
	}

	private void refreshHealthStatus(RBGetHealthDone  status) {
		status.getAllStatus().forEach((type, value)->{
			switch(type) {
			case MOTOR_X:
				if ((int)value > 0) {
					setLabelText(lbHealthMotorX, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthMotorX, "OK", LabelStyle.NORMAL);
				}
				break;

			case MOTOR_Y:
				if ((int)value > 0) {
					setLabelText(lbHealthMotorY, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthMotorY, "OK", LabelStyle.NORMAL);
				}
				break;

			case MOTOR_Z:
				if ((int)value > 0) {
					setLabelText(lbHealthMotorZ, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthMotorZ, "OK", LabelStyle.NORMAL);
				}
				break;

			case MOTOR_DC:
				//System.out.println("moto dc-->"+lbHealthLid);
				if ((int)value > 0) {
					setLabelText(lbHealthLid, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthLid, "OK", LabelStyle.NORMAL);
				}
				break;

			case BRIGHT_LED:
				if ((int)value > 0) {
					setLabelText(lbHealthBL, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthBL, "OK", LabelStyle.NORMAL);
				}
				break;

			case FLUOR_LED:
				if ((int)value > 0) {
					setLabelText(lbHealthFL, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthFL, "OK", LabelStyle.NORMAL);
				}
				break;

			case FLUOR_SHUTTER:
				if ((int)value > 0) {
					setLabelText(lbHealthFLShutter, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthFLShutter, "OK", LabelStyle.NORMAL);
				}
				break;

			case FLUOR_LED_TEMPERATURE:
				if ((int)value > 0) {
					setLabelText(lbHealthFLTemp, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthFLTemp, "OK", LabelStyle.NORMAL);
				}
				break;

			case FLUOR_LED_ISOLATION:
				if ((int)value > 0) {
					setLabelText(lbHealthFLIso, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthFLIso, "OK", LabelStyle.NORMAL);
				}
				break;

			case HEAT_SINK_ISOLATION:
				if ((int)value > 0) {
					setLabelText(lbHealthHeatSink, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthHeatSink, "OK", LabelStyle.NORMAL);
				}
				break;

			case MEMORY:
				if ((int)value > 0) {
					setLabelText(lbHealthMemory, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthMemory, "OK", LabelStyle.NORMAL);
				}
				break;
				
			case FAN:
				if ((int)value > 0) {
					setLabelText(lbHealthFan, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthFan, "OK", LabelStyle.NORMAL);
				}
				break;
				
			case LIGHT_GUIDE:
				if ((int)value > 0) {
					setLabelText(lbHealthLightGuide, "ERROR", LabelStyle.ERROR);
				} else {
					setLabelText(lbHealthLightGuide, "OK", LabelStyle.NORMAL);
				}
				break;
				
			default:
				break;
			}
		});		
	}
	
	private void setLabelText(Label lb, String text, LabelStyle style) {
		lb.setText(text);
		lb.setStyle(style.getStyle());
	}
	
	private void setSNTextFieldMaxLength(TextField input, int maxLength) {
		JavaFxObservable.changesOf(input.textProperty())
		.subscribe(change->{
			 if (change.getNewVal().length() == maxLength) {
				 if (input == tfSN1) tfSN2.requestFocus();
				 if (input == tfSN2) tfSN3.requestFocus();
				 if (input == tfSN3) tfSN4.requestFocus();					 
				 if (input == tfSN4) tfSN5.requestFocus();
				 if (input == tfSN5) tfSN6.requestFocus();
			 }
			 
			 if (change.getNewVal().length() > maxLength) {
				 String sn = change.getNewVal();				 				 
				 input.setText(sn.substring(0, maxLength));				 
				 if (input == tfSN1)  tfSN2.setText(sn.substring(maxLength));
				 if (input == tfSN2)  tfSN3.setText(sn.substring(maxLength));
				 if (input == tfSN3)  tfSN4.setText(sn.substring(maxLength));
				 if (input == tfSN4)  tfSN5.setText(sn.substring(maxLength));
				 if (input == tfSN5)  tfSN6.setText(sn.substring(maxLength));				 
	         }
		});		
	}

	
	public void dispose() {
		//System.out.println("dispose!!!!");
		disposableList.forEach(d->{
			if (!d.isDisposed()) d.dispose();
		});
		
		// close preview window
		reader.setCameraPreview(EnableState.DISABLE)
		.subscribe();
		
		ImageMemoryReader.getInstance().setImageListener(null);
	}
	
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static ServiceBasicController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ServiceBasicController controller = loader.<ServiceBasicController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
    
    
    //============================================================
    // recognize 
    
	private void registerAction_recognize() {
		
		this.recogDetailBtn.setDisable(true);

		JavaFxObservable.valuesOf(this.recogImgChkBox.selectedProperty())
		.subscribe(bEnabled->{
			this.recogImgInfoPane.setDisable(!bEnabled);
		});
		
		JavaFxObservable.actionEventsOf(this.recogImgSelectBtn)
		.subscribe(ae->{
			Optional<File> opt = DialogUtil.openFileChooser("Select an image", "*.tiff", "image files(*.tiff)");
			if (opt.isPresent()) {
				this.recogImgTextField.setText(opt.get().getAbsolutePath());
			}
		});
		
		JavaFxObservable.actionEventsOf(this.recogBtn)
		.doOnNext(ae->{
			this.recogBeadCountLabel.setText("");
			this.recogDetailBtn.setDisable(true);
			this.recogImgPath = null;
			this.recogResult = null;
			
		})
		.flatMap(ae->getRecogImageRx())
		.flatMap(path->{
			this.recogImgPath = path;
			BeadVersionEnum version = this.v8RadioBtn.isSelected()?BeadVersionEnum.V7:BeadVersionEnum.V6;
			return reader.recognize(version, path);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(progress->{
			switch(progress.getType()) {
			case FAILED:
				this.recogBeadCountLabel.setText("failed");
				this.recogDetailBtn.setDisable(true);
				break;
			case SUCCES:
				this.recogResult = progress.getResult();
				this.recogBeadCountLabel.setText(String.valueOf(recogResult.size()));
				this.recogDetailBtn.setDisable(false);
				logRecogResult();
				break;
			default:
				break;
			}
		})
		.doOnError(ex->{
			this.recogBeadCountLabel.setText("failed");
			DialogUtil.showErrorDialog("Error", null, "failed to recognize the image", ex);
		})
		.retry()
		.subscribe();
		
		JavaFxObservable.actionEventsOf(this.recogDetailBtn)
		.doOnNext(ae->{
			Image img = getImage(this.recogImgPath);
			this.showPictureDetailDialog(img, this.recogResult);
		})
		.doOnError(ex->{
			DialogUtil.showErrorDialog("Error", null, "failed to show the result", ex);
		})
		.retry()
		.subscribe();
		
	}
	
	private Image getImage(String path) throws FileNotFoundException {
		String jpgPath = ImageUtil.tiff2Jpg(path, false, 60);
		Image img = new Image( new FileInputStream(jpgPath));
		return img;
	}
	
	private void logRecogResult() {
		StringBuilder sb = new StringBuilder();
		for (int i=0; i<this.recogResult.size(); i++) {
			BeadInfo bead = recogResult.get(i);
			sb.append(String.format("%d,%d,%d.%d\n", bead.getPos(), bead.getId(), bead.getCx(), bead.getCy()));
		}
		logger.info("### RECOG RESULT (count:{}) ###\n{}", this.recogResult.size(), sb.toString());
	}
	
	
	private Observable<String> getRecogImageRx() {
		return Observable.just(1)
		.flatMap(n->{
			if (this.recogImgChkBox.isSelected()) {
				return Observable.just(this.recogImgTextField.getText());
			} else {
				return takeBLImageRx(18000);
			}
		});
	}

	private Observable<String> takeBLImageRx(int expTime) {
		return Observable.just(1)
		.flatMap(ae->{
			List<Observable<?>> obTasks = new ArrayList<>();
			
			String path = DeXipherSettings.getInstance().getReader_image_location();
			File folder = new File(path, "snapshot");
			logger.debug("still image path:{}", folder.getCanonicalPath());
			
			obTasks.add(reader.setBL(EnableState.ENABLE));	
			obTasks.add(reader.setCameraExposure(expTime));
			obTasks.add(reader.setCameraImagePath(folder));
			obTasks.add(reader.takeCameraImage(PixelFormat.Mono12));
			
    		return Observable.concat(obTasks)
    				.filter(resp->resp instanceof String)
    				.cast(String.class)
    				.delay(500, TimeUnit.MILLISECONDS);
 		});
	}
	
	
	private void showPictureDetailDialog(Image img, List<BeadInfo> beadResult) {

		PictureDetailController pictureDetailController = PictureDetailController.create();
		
		pictureDetailController.setFrameData(img, beadResult);

		ChildWindow childWindow = new ChildWindow(workspaceController);


		String title ="Recognition Result";
		childWindow.getTitleLabel().textProperty().set(title);

		childWindow.setContent(pictureDetailController);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.WIDTH_HEIGHT_RATIO, 1.55);
		workspaceController.addChildWindow(childWindow);	
				
		
	}


	public void setWorkspaceController(WorkspaceController workspaceController) {
		this.workspaceController = workspaceController;
	}

}
