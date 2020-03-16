package tirc.ma.dexipher2.views;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.controlsfx.control.MaskerPane;
import org.controlsfx.control.NotificationPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXTabPane;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.binding.StringBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.SVGIcons.FileSource;
import tirc.ma.dexipher2.components.SVGIcon;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator.LoginResult;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeWorkspaceController;
import tirc.ma.dexipher2.views.assay.KitQlController;
import tirc.ma.dexipher2.views.assay.KitQnController;
import tirc.ma.dexipher2.views.assay.QuickReadController;
import tirc.ma.dexipher2.views.assay.RuoQlController;
import tirc.ma.dexipher2.views.assay.RuoQnController;
import tirc.ma.dexipher2.views.calib.CalibrationController;
import tirc.ma.dexipher2.views.info.SystemLogController;
import tirc.ma.dexipher2.views.panel.PanelController;
import tirc.ma.dexipher2.views.protocol.ProtocolController;
import tirc.ma.dexipher2.views.report.AssaysController;
import tirc.ma.dexipher2.views.service.ServiceController;
import tirc.ma.dexipher2.views.setting.SettingDataTransferController;
import tirc.ma.dexipher2.views.setting.SettingEncController;
import tirc.ma.dexipher2.views.setting.SettingPiCodeMarkController;
import tirc.ma.dexipher2.views.setting.SettingPlexbioController;
import tirc.ma.dexipher2.views.setting.SettingRoleManagerController;
import tirc.ma.dexipher2.views.setting.SettingSystemController;
import tirc.ma.dexipher2.views.setting.SettingUserController;
import tirc.ma.dexipher2.views.setting.SettingUserManagerController;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone.RBHealthType;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone.RBStatusType;
import tirc.ma.reader.ReaderManager;
import org.controlsfx.control.StatusBar;
import tirc.ma.dexipher2.views.StatusBarHelper.MessageLevel;

public class MainController {
	
	public static String FXML_PATH = "fxml/Main.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(MainController.class);	
		
	@FXML
	private Pane rootPane;
	
    @FXML
    private HBox menu_pane;
        
    @FXML
    private Label login_user;
    
    @FXML 
    private Button logoutButton;
    
    @FXML
    private JFXTabPane menuTabPane;	
        
	@FXML
	private NotificationPane notificationBar;
	
	@FXML
	private MaskerPane waitingMasker;
	
	@FXML
	private Button btn_setting;
	
	@FXML
	private Button btn_info;
	    
	//================================================
	//
	// StatusBar Components
	//
	//================================================
    @FXML
    private StatusBar statusBar;
    
    private static int STATUS_IDX_DISABLE = 0;
    private static int STATUS_IDX_ENABLE = 1;
    private static int STATUS_IDX_ERROR = 2;
    
    private static int MENU_ICON_DISABLE = 0;
    private static int MENU_ICON_ENABLE  = 1;
    
    private static int DEFAULT_STATUS_ICON_SIZE = 18;
    private static int DEFAULT_MENU_ICON_SIZE = 24;
    
	// camera status
	private SVGIcon cameraIcon;
	private Label cameraStatus;

	// reader status 
	private SVGIcon readerIcon;
	private Label readerStatus;

	// br led status 
	private SVGIcon brLedIcon;
	private Label brLedStatus;
	
	// flu led status 
	private SVGIcon fluLedIcon;
	private Label fluLedStatus;
	
	// error hint
	Label errorIcon;

	private Map<Tab, SVGIcon> menuIconMap = new HashMap<>();
	
	private List<Disposable> disposableList = new ArrayList<>();
    		
	@FXML
	private void initialize() {
		logger.debug("MainController initialize");
		
		UICoordinator.getInstance().setMainController(this);
		ReaderManager readerManager = UICoordinator.getInstance().getReaderManager();
		
		init_statusbar();
		registerAction_statusbar();
		
		menuTabPane.getStyleClass().add("menu-tab-pane");
		UICoordinator.getInstance().setMenuTabPane(menuTabPane);
				
		// I18N Setting
		logoutButton.textProperty().bind(I18N.createStringBinding("main.logout_btn"));
		//systemLogButton.textProperty().bind(I18N.createStringBinding("main.system_info_btn"));
		//camera_text.textProperty().bind(I18N.createStringBinding("main.camera_text"));
		//stage_text.textProperty().bind(I18N.createStringBinding("main.stage_text"));
		//bright_field_text.textProperty().bind(I18N.createStringBinding("main.bright_field_text"));		
		//fluorescence_text.textProperty().bind(I18N.createStringBinding("main.fluorescence_text"));
		//temperature_text.textProperty().bind(I18N.createStringBinding("main.temperature_text"));		

		JavaFxObservable.actionEventsOf(logoutButton)
	    	.subscribe(ae->{
	    		boolean bExit = true;
    	    	boolean scanning = UICoordinator.getInstance().scanningProperty().get();	    	    	
    	    	if (scanning) {
    				String dialog_title   = I18N.get("dialog.title.confirm");
    				String dialog_content = I18N.get("dialog.content.logout_warning");
    				Optional<ButtonType> result = DialogUtil.showConfirmDialog(dialog_title, null, dialog_content);
    				if (result.isPresent() && ButtonType.CANCEL!=result.get()) {
    					logger.warn("user forced to logout during an assay is in progress");
    					bExit = true;
    				} else {
    					bExit = false;
    				}
    	    	}
	    		if (bExit) {
	    			this.deinit();
	    			UICoordinator.getInstance().getMainApp().showLoginView(null);
	    		}
	    	});
		
		
		JavaFxObservable.changesOf(menuTabPane.getSelectionModel().selectedItemProperty())
		.subscribe(changes -> {
			
			Tab oldTab = changes.getOldVal();
			if (null!=oldTab) {
				WorkspaceController oldController = WorkspaceController.getWorkspaceController(oldTab);
				if (null != oldController) oldController.onDeselected();
				SVGIcon icon = menuIconMap.get(oldTab);
				if (null != icon) icon.setIconIndex(MENU_ICON_DISABLE);
			}
			
			Tab newTab = changes.getNewVal();
			WorkspaceController newController = WorkspaceController.getWorkspaceController(newTab);
			if (null != newController) newController.onSelected();
			SVGIcon icon = menuIconMap.get(newTab);
			if (null != icon) icon.setIconIndex(MENU_ICON_ENABLE);			
		});	

		// update reader status
		Disposable d = JavaFxObservable.valuesOf(readerManager.connectedProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(connected->{
			if (connected) {
				readerIcon.setIconIndex(STATUS_IDX_ENABLE);				
				fluLedStatus.setText("0 C");	
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				readerStatus.getTooltip().textProperty().bind(I18N.createStringBinding("reader.status.connected"));
				
			} else {
				readerIcon.setIconIndex(STATUS_IDX_DISABLE);
				fluLedStatus.setText("");
				brLedIcon.setIconIndex(STATUS_IDX_DISABLE);
				fluLedIcon.setIconIndex(STATUS_IDX_DISABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				readerStatus.getTooltip().textProperty().bind(I18N.createStringBinding("reader.status.disconnected"));
				

				
			}
		});
		disposableList.add(d);
		
		// camera status
		d = JavaFxObservable.valuesOf(readerManager.cameraOnlineProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(online->{
			if (online) {
				cameraIcon.setIconIndex(STATUS_IDX_ENABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				cameraStatus.getTooltip().textProperty().bind(I18N.createStringBinding("camera.status.online"));		
			} else {
				cameraIcon.setIconIndex(STATUS_IDX_DISABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				cameraStatus.getTooltip().textProperty().bind(I18N.createStringBinding("camera.status.offline"));		
			}
		});
		disposableList.add(d);
		
		d = JavaFxObservable.valuesOf(readerManager.healthProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(value->{	
			if (!readerManager.connectedProperty().get()) return;				
			//if (!readerManager.initializedProperty().get()) return;			
			RBGetHealthDone health = readerManager.healthProperty().get();
			HashMap<RBHealthType, Integer> unhealthItems = health.getAllUnhealthStatus();
			
			// stage status			
			if (unhealthItems.isEmpty()) {
				readerIcon.setIconIndex(STATUS_IDX_ENABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				readerStatus.getTooltip().textProperty().bind(I18N.createStringBinding("reader.status.connected"));				
			} else {
				readerIcon.setIconIndex(STATUS_IDX_ERROR);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				String[] errors = unhealthItems.keySet().stream()
				.map(type->type.name())			
				.toArray(String[]::new);				
				readerStatus.getTooltip().textProperty().bind(I18N.createStringBinding("reader.status.error", String.join(", ", errors)));				
			}
			
			
			RBGetStatusDone status = readerManager.statusProperty().get();			
			// brLed status
			Integer state = status.getStatus(RBStatusType.BRIGHT_LED_STATE);
			if (null != unhealthItems.get(RBHealthType.BRIGHT_LED)) {				
				brLedIcon.setIconIndex(STATUS_IDX_ERROR);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				brLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("brled.status.error"));	
			} else if (0==state.intValue()) {
				brLedIcon.setIconIndex(STATUS_IDX_DISABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				brLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("brled.status.off"));					
			} else {
				brLedIcon.setIconIndex(STATUS_IDX_ENABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				brLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("brled.status.on"));		
			}			
			
			// fluLed status 
			Integer fluState = status.getStatus(RBStatusType.FLUOR_LED_STATE);
			Integer fluShutter = status.getStatus(RBStatusType.FLUOR_SHUTTER_STATE);
			if (null != unhealthItems.get(RBHealthType.FLUOR_LED)) {
				fluLedIcon.setIconIndex(STATUS_IDX_ERROR);

				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.led_error"));

			} else if (null != unhealthItems.get(RBHealthType.FLUOR_SHUTTER)) {
				fluLedIcon.setIconIndex(STATUS_IDX_ERROR);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.shutter_error"));
				
			} else if (null != unhealthItems.get(RBHealthType.FLUOR_LED_ISOLATION)) {
				fluLedIcon.setIconIndex(STATUS_IDX_ERROR);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.isolation_error"));	
				
			} else if (null != unhealthItems.get(RBHealthType.FLUOR_LED_TEMPERATURE)) {
				fluLedIcon.setIconIndex(STATUS_IDX_ERROR);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.temperature_error"));
				
			} else if (0==fluState.intValue() || 0==fluShutter.intValue()) {
				fluLedIcon.setIconIndex(STATUS_IDX_DISABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.off"));
				
			} else {
				fluLedIcon.setIconIndex(STATUS_IDX_ENABLE);
				
				//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
				fluLedStatus.getTooltip().textProperty().bind(I18N.createStringBinding("fluorled.status.on"));	
			}
			
			// fluled temperature status
			Integer temperature = status.getStatus(RBStatusType.FLUOR_LED_TEMPERATURE);
			this.fluLedStatus.setText(String.valueOf(temperature)+" C");
		});
		disposableList.add(d);
		
		//==============================================
		//
		// setup notification bar/waiting masker
		//
		//==============================================
		notificationBar.setContent(menuTabPane);	
		UICoordinator.getInstance().setNotificationBar(notificationBar);
		UICoordinator.getInstance().setWaitingMasker(waitingMasker);
		
		//==============================================
		//
		// adjust layout when size changed
		//
		//==============================================
		/*
		d = JavaFxObservable.valuesOf(rootPane.widthProperty()) 
		.doOnNext(v->{
			UICoordinator.getInstance().adjustLayout(rootPane, v.doubleValue());
		})
		.subscribe();
		disposableList.add(d);
		*/
		
		registerAction_btnSetting();
		registerAction_btnInfo();
		
		//registerAction_testBtn();

	}
	
	private void registerAction_testBtn() {
		Pane pane = (Pane)this.logoutButton.getParent();
		
		Button testBtn1 = new Button("t1");
		Button testBtn2 = new Button("t2");
		Button testBtn3 = new Button("t3");
		Button testBtn4 = new Button("t4");
		
		pane.getChildren().add(0, testBtn4);
		pane.getChildren().add(0, testBtn3);
		pane.getChildren().add(0, testBtn2);
		pane.getChildren().add(0, testBtn1);
				
		//String basicCssPath = getClass().getClassLoader().getResource("css/dexipher2.css").toExternalForm();
 		//String ldpiCssPath = getClass().getClassLoader().getResource("css/dexipher2_ldpi.css").toExternalForm();
 		//String hdpiCssPath = getClass().getClassLoader().getResource("css/dexipher2_hdpi.css").toExternalForm();
 	   
		JavaFxObservable.actionEventsOf(testBtn1)
		.subscribe(ae->{
			logger.info("press btn1 finish");
			UICoordinator.getInstance().getMainStage().setFullScreen(true);
		});

		JavaFxObservable.actionEventsOf(testBtn2)
		.subscribe(ae->{
			logger.info("press test btn2");
			
			UICoordinator.getInstance().getMainStage().setOpacity(0);
			UICoordinator.getInstance().getMainStage().setOpacity(1);
			
		});

		JavaFxObservable.actionEventsOf(testBtn3)
		.subscribe(ae->{
			logger.info("press test btn3");
						
			testBtn4.setOpacity(0);
			
			
		});
		
		JavaFxObservable.actionEventsOf(testBtn4)
		.subscribe(ae->{
			logger.info("press test btn4");
			
			testBtn4.setOpacity(1);
		});

	}
	

	private void registerAction_btnSetting() {
		JavaFxObservable.actionEventsOf(this.btn_setting)
		.subscribe(ae->{
			UICoordinator.getInstance().switchWorkspace(WorkspaceID.SETTINGS, null);
		});
	}

	private void registerAction_btnInfo() {
		JavaFxObservable.actionEventsOf(this.btn_info)
		.subscribe(ae->{
			UICoordinator.getInstance().switchWorkspace(WorkspaceID.SYSTEM_INFO, null);
		});
	}


	private void createCameraStatusIcon() {
		cameraStatus = new Label("");
		cameraStatus.getStyleClass().add("status-icon");
		
		Group icon0 = SVGIcons.getInstance().get(FileSource.CAMERA_OFFLINE);
		Group icon1 = SVGIcons.getInstance().get(FileSource.CAMERA_ONLINE);
		Group icon2 = SVGIcons.getInstance().get(FileSource.CAMERA_ERROR);
		
		cameraIcon = new SVGIcon(icon0,icon1,icon2);
		cameraIcon.setSize(DEFAULT_STATUS_ICON_SIZE);
		cameraStatus.setGraphic(cameraIcon);
		
		//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明	
		Tooltip tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("camera.status.offline"));
		cameraStatus.setTooltip(tooltip);

	}
	
	private void createReaderStatusIcon() {
		readerStatus = new Label("");
		readerStatus.getStyleClass().add("status-icon");
		
		Group icon0 =  SVGIcons.getInstance().get(FileSource.READER_OFFLINE);
		Group icon1 =  SVGIcons.getInstance().get(FileSource.READER_ONLINE);
		Group icon2 =  SVGIcons.getInstance().get(FileSource.READER_ERROR);
		
		readerIcon = new SVGIcon(icon0,icon1,icon2);
		readerIcon.setSize(DEFAULT_STATUS_ICON_SIZE);
		readerStatus.setGraphic(readerIcon);
		
		//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
		Tooltip tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("reader.status.disconnected"));
		readerStatus.setTooltip(tooltip);
		
	}
	
	private void createBrLedStatusIcon() {
		brLedStatus = new Label("");
		brLedStatus.getStyleClass().add("status-icon");
		
		Group icon0 = SVGIcons.getInstance().get(FileSource.BR_LED_OFF);
		Group icon1 = SVGIcons.getInstance().get(FileSource.BR_LED_ON);
		Group icon2 = SVGIcons.getInstance().get(FileSource.BR_LED_ERROR);
		
		brLedIcon = new SVGIcon(icon0,icon1,icon2);
		brLedIcon.setSize(DEFAULT_STATUS_ICON_SIZE);
		brLedStatus.setGraphic(brLedIcon);
		
		//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
		Tooltip tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("brled.status.off"));
		brLedStatus.setTooltip(tooltip);					

	}
	
	private void createFluLedStatusIcon() {
		fluLedStatus = new Label("");
		fluLedStatus.getStyleClass().add("status-icon");
		
		Group icon0 = SVGIcons.getInstance().get(FileSource.FLU_LED_OFF);
		Group icon1 = SVGIcons.getInstance().get(FileSource.FLU_LED_ON);
		Group icon2 = SVGIcons.getInstance().get(FileSource.FLU_LED_ERROR);
		
		fluLedIcon = new SVGIcon(icon0,icon1,icon2);
		fluLedIcon.setSize(DEFAULT_STATUS_ICON_SIZE);
		
		fluLedStatus.setGraphic(fluLedIcon);
		
		//#532 - [MainScreen] 相機、燈泡溫度等圖示加跳出式說明
		Tooltip tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("fluorled.status.off"));
		fluLedStatus.setTooltip(tooltip);

	}
	
	private void createErrorHintIcon() {
		errorIcon = new Label("");
		Group icon = SVGIcons.getInstance().get(FileSource.COMMON_ERROR);
		errorIcon.setGraphic(new Group(icon));
	}
	
	private void init_statusbar() {
		
		createErrorHintIcon();
		
		createCameraStatusIcon();
		createReaderStatusIcon();
		createBrLedStatusIcon();
		createFluLedStatusIcon();
		
		statusBar.getRightItems().add(cameraStatus);
		statusBar.getRightItems().add(readerStatus);
		statusBar.getRightItems().add(brLedStatus);
		statusBar.getRightItems().add(fluLedStatus);
		
		
		Image img = DeXipherUtil.getImage(DeXipherUtil.STATUS_BAR_LOGO_IMAGE_PATH);
		ImageView imgView = new ImageView(img);
		imgView.setPreserveRatio(true);		
		statusBar.getRightItems().add(imgView);
		
		
		//statusBar.getRightItems().add(systemLogButton);
		
		StatusBarHelper.setStatusBar(statusBar);
	}
	
	private void registerAction_statusbar() {
		ReaderManager readerManager = UICoordinator.getInstance().getReaderManager();
		
		Disposable d = Observable.interval(1, TimeUnit.SECONDS)
				.observeOn(JavaFxScheduler.platform())
				.subscribe(n->{
					
					boolean connected = readerManager.connectedProperty().get();
					if (!connected) {
						StatusBarHelper.updateMessage(MessageLevel.Low, "");
						return;
					}

					boolean cameraOnline = readerManager.cameraOnlineProperty().get();
					if (!cameraOnline) {
						String msg = I18N.get("status.msg.camera_not_connected");								
						StatusBarHelper.updateMessage(MessageLevel.Low, msg, errorIcon);
						return;
					}
					
					boolean initialized = readerManager.initializedProperty().get();
					if (!initialized) {
						String msg = I18N.get("status.msg.reader_initializing");
						StatusBarHelper.updateMessage(MessageLevel.Low, msg);
						return;
					}
					
					RBGetHealthDone health = readerManager.healthProperty().get();
					HashMap<RBHealthType, Integer> unhealthItems = health.getAllUnhealthStatus();
					if (!unhealthItems.isEmpty()) {
						List<String> strList = new ArrayList<>();
						unhealthItems.keySet().forEach(item->{
							strList.add(item.name());
						});
						String msg = I18N.get("status.msg.reader_error", String.join(",", strList));
						StatusBarHelper.updateMessage(MessageLevel.Low, msg, errorIcon);
						return;
					}
					
					boolean isHoming = readerManager.motorAutoHomingProperty().get();
					if (isHoming) {
						String msg = I18N.get("status.msg.reader_motor_homing");
						StatusBarHelper.updateMessage(MessageLevel.Low, msg);
						return;
					}
					
					{
						String msg = I18N.get("status.msg.reader_ready");
						StatusBarHelper.updateMessage(MessageLevel.Low, msg);
					}
					return ;
					
				});
		disposableList.add(d);
	}
	
	private StringBinding getWorkspaceTitle(WorkspaceID wid) {
		StringBinding ret;
		switch(wid) {
		case REPORT:
			ret = I18N.createStringBinding("main.report_tab");
			break;
		case CALIBRATION:
			ret = I18N.createStringBinding("main.calib_tab");
			break;
		case PANEL:
			ret = I18N.createStringBinding("main.panel_tab");
			break;
		case PROTOCOL:
			ret = I18N.createStringBinding("main.protocol_tab");
			break;
		case MD_QUALITATIVE:
			ret = I18N.createStringBinding("main.md_qualitative_tab");
			break;
		case MD_QUANTITATIVE:
			ret = I18N.createStringBinding("main.md_quantitative_tab");
			break;
		case RUO_QUALITATIVE:
			ret = I18N.createStringBinding("main.ruo_qualitative_tab");
			break;
		case RUO_QUANTITATIVE:
			ret = I18N.createStringBinding("main.ruo_quantitative_tab");
			break;
		case QUICK_READ:
			ret = I18N.createStringBinding("main.quick_read_tab");
			break;
		case RUN:
			ret = I18N.createStringBinding("main.run_tab");
			break;
		case SERVICE_MODE:
			ret = I18N.createStringBinding("main.service_mode_tab");
			break;
		case SETTINGS:
			ret = I18N.createStringBinding("main.settings_tab");
			break;
		case SETTING_SYSTEM:
			ret = I18N.createStringBinding("setting.system_tab");			
			break;
		case SETTING_USER_MANAGER:
			ret = I18N.createStringBinding("setting.user_manager_tab");
			break;
		case SETTING_ROLE_MANAGER:
			ret = I18N.createStringBinding("setting.role_manager_tab");
			break;
		case SETTING_USER:
			ret = I18N.createStringBinding("setting.user_tab");
			break;
		case SETTING_ENC:
			ret = I18N.createStringBinding("setting.enc_tab");
			break;
		case SETTING_PIMASK:
			ret = I18N.createStringBinding("setting.pi_code_mark_tab");
			break;
		case SETTING_DATA_TRANSFER:
			ret = I18N.createStringBinding("setting.data_transfer_tab");
			break;
		case SETTING_PLEXBIO:
			ret = I18N.createStringBinding("setting.plexbio_tab");
			break;
		case MODULE:
			ret = I18N.createStringBinding("main.module_tab");
			break;
		case NEW_ASSAY:
			ret = I18N.createStringBinding("main.new_assay_tab");
			break;
		case NEW_KIT_ASSAY:
			ret = I18N.createStringBinding("main.kit_assay_tab");
			break;
		case SYSTEM_INFO:
			ret = I18N.createStringBinding("main.info_tab");
			break;
		default:
			ret = null;
			break;
		}
		return ret;
	}
	
	public void applyUserSettings(LoginResult launchMode) {
		
		switch(launchMode) {
		case NORMAL:
			ServerManager server = UICoordinator.getInstance().getServerManager();
			
			//#483 - [CR20190417-2.10.6] 修改 右上角顯示帳號(Account)修改為使用者名稱(User Name)
			String name = server.getLoginUser().getUserName();
			if (null==name || name.isEmpty()) {
				name = server.getLoginUser().getAccount();
			} 
			login_user.setText(name);
			
			buildNewKitAssayMenu();
			buildNewAssayMenu();
			buildAnalyzeMenu();
			buildReportMenu();
			buildModuleMenu();
			buildCalibMenu();
			buildSettingMenu();
			buildInfoMenu();
						
			break;
		case SERVICE:			
			login_user.setText(LoginController.SERVICE_USER);
			buildServiceMenu();
			break;
		}
		
		setDefaultWorkspace();
				
	}


	private void buildNewAssayMenu() {
		
		ServerManager server = UICoordinator.getInstance().getServerManager();
		Tab mainTab = null;
		if (ELicense.BASE == server.getLicenseType()) { //special case - for quick read
			mainTab = createWorkspaceTab(WorkspaceID.NEW_ASSAY, BasicWorkspaceController.FXML_PATH, null);
		} else {
			mainTab = createWorkspaceTab(WorkspaceID.NEW_ASSAY, BasicWorkspaceController.FXML_PATH, EPrivilege.M_New_Assay);
		}		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_NEW_ASSAY);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_NEW_ASSAY_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);
		
		Tab subTab = null;
		
		if (ELicense.MD != server.getLicenseType()) {
			subTab = createWorkspaceTab(WorkspaceID.QUICK_READ,  
					QuickReadController.FXML_PATH, 
					EPrivilege.S_QuickRead);
			if (null !=subTab) addSubMenu(mainTab, subTab);
		}
		
		subTab = createWorkspaceTab(WorkspaceID.RUO_QUALITATIVE, 
				RuoQlController.FXML_PATH,
				EPrivilege.S_RUO_Qualitative);
		if (null !=subTab) addSubMenu(mainTab, subTab);

		subTab = createWorkspaceTab(WorkspaceID.RUO_QUANTITATIVE, 
				RuoQnController.FXML_PATH,
				EPrivilege.S_RUO_Quantitative);	
		if (null !=subTab) addSubMenu(mainTab, subTab);

	}
	
	private void buildNewKitAssayMenu() {
		
		Tab mainTab = createWorkspaceTab(WorkspaceID.NEW_KIT_ASSAY, BasicWorkspaceController.FXML_PATH, EPrivilege.M_IntelliPlexAssayKit);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_NEW_KIT_ASSAY);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_NEW_KIT_ASSAY_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);
		
		Tab subTab = null;
		
		ServerManager server = UICoordinator.getInstance().getServerManager();		

		subTab = createWorkspaceTab(WorkspaceID.MD_QUALITATIVE, 
				KitQlController.FXML_PATH,
				EPrivilege.S_MD_Qualitative);
		if (null !=subTab) addSubMenu(mainTab, subTab);
	
		subTab = createWorkspaceTab(WorkspaceID.MD_QUANTITATIVE, 
				KitQnController.FXML_PATH,
				EPrivilege.S_MD_Quantitative);	
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		// #536 - MD版本，目前預設登入畫面為Quick Read，改為Quick Read移到最後，預設登入畫面為IntelliPlex Qualitative
		if (ELicense.MD == server.getLicenseType()) {
			subTab = createWorkspaceTab(WorkspaceID.QUICK_READ,  
					QuickReadController.FXML_PATH, 
					EPrivilege.S_QuickRead);
			if (null !=subTab) addSubMenu(mainTab, subTab);
		}

	}
	
	
	private void buildAnalyzeMenu() {
				
		Tab mainTab = createWorkspaceTab(WorkspaceID.RUN,  AnalyzeWorkspaceController.FXML_PATH,  EPrivilege.M_Analyze);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);

		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_ANALYZE);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_ANALYZE_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);
	}	
	private void buildReportMenu() {

		Tab mainTab = createWorkspaceTab(WorkspaceID.REPORT, 
				AssaysController.FXML_PATH, 
				EPrivilege.M_Report);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_REPORT);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_REPORT_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);

		
	}
	private void buildModuleMenu() {
		
		Tab mainTab = createWorkspaceTab(WorkspaceID.MODULE, BasicWorkspaceController.FXML_PATH, EPrivilege.M_Module);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_MODULE);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_MODULE_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);

		Tab subTab = createWorkspaceTab(WorkspaceID.PANEL,  
				PanelController.FXML_PATH, 
				EPrivilege.S_Panel);
		if (null !=subTab) addSubMenu(mainTab, subTab);

		subTab = createWorkspaceTab(WorkspaceID.PROTOCOL, 
				ProtocolController.FXML_PATH, 
				EPrivilege.S_Protocol);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		
		
	}
	private void buildCalibMenu() {
		Tab mainTab = createWorkspaceTab(WorkspaceID.CALIBRATION, 
				CalibrationController.FXML_PATH, 
				EPrivilege.M_Calibration);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_CALIB);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_CALIB_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);

		
	}
	private void buildSettingMenu() {
		
		Tab mainTab = createWorkspaceTab(WorkspaceID.SETTINGS, BasicWorkspaceController.FXML_PATH, EPrivilege.M_Setting);
				
		if (null == mainTab) return;
		
		//將setting tab虛擬化
		mainTab.textProperty().unbind();
		mainTab.setText("");		      
		mainTab.getStyleClass().add("menu-tab-null");		        	
		
		addMainMenu(mainTab);
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_SETTING);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_SETTING_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		btn_setting.setGraphic(icon);		
		this.menuIconMap.put(mainTab, icon);
		
		Tab subTab = createWorkspaceTab(WorkspaceID.SETTING_SYSTEM, 
				SettingSystemController.FXML_PATH, 
				EPrivilege.S_SystemSetting);
		if (null !=subTab) addSubMenu(mainTab, subTab);

		subTab = createWorkspaceTab(WorkspaceID.SETTING_USER_MANAGER, 
				SettingUserManagerController.FXML_PATH, 
				EPrivilege.S_UserManager);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		subTab = createWorkspaceTab(WorkspaceID.SETTING_ROLE_MANAGER, 
				SettingRoleManagerController.FXML_PATH, 
				EPrivilege.S_RoleManager);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		subTab = createWorkspaceTab(WorkspaceID.SETTING_USER, 
				SettingUserController.FXML_PATH, 
				EPrivilege.S_User);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		subTab = createWorkspaceTab(WorkspaceID.SETTING_ENC, 
				SettingEncController.FXML_PATH, 
				EPrivilege.S_ENC);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		subTab = createWorkspaceTab(WorkspaceID.SETTING_PIMASK, 
				SettingPiCodeMarkController.FXML_PATH, 
				EPrivilege.S_PiCodeMark);
		if (null !=subTab) addSubMenu(mainTab, subTab);
		
		subTab = createWorkspaceTab(WorkspaceID.SETTING_DATA_TRANSFER, 
				SettingDataTransferController.FXML_PATH, 
				EPrivilege.S_DataTransfer);
		if (null !=subTab) addSubMenu(mainTab, subTab);

		subTab = createWorkspaceTab(WorkspaceID.SETTING_PLEXBIO, 
				SettingPlexbioController.FXML_PATH, 
				EPrivilege.S_Plexbio);
		if (null !=subTab) addSubMenu(mainTab, subTab);

	
	}
	
	private void buildInfoMenu() {
		Tab mainTab = createWorkspaceTab(WorkspaceID.SYSTEM_INFO,  
				SystemLogController.FXML_PATH, 
				EPrivilege.M_SystemInfo);
		
		if (null == mainTab) return;
		
		//將setting tab虛擬化
		mainTab.textProperty().unbind();
		mainTab.setText("");		      
		mainTab.getStyleClass().add("menu-tab-null");		        	
		
		addMainMenu(mainTab);
				
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_INFO);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_INFO_ENABLE);
		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		btn_info.setGraphic(icon);		
		this.menuIconMap.put(mainTab, icon);
		
	}
	
	private void buildServiceMenu() {
		Tab mainTab = createWorkspaceTab(WorkspaceID.SERVICE_MODE,  
				ServiceController.FXML_PATH, 
				null);
		
		if (null == mainTab) return;
		
		addMainMenu(mainTab);		
		
		//設定圖示
		Group icon0 = SVGIcons.getInstance().get(FileSource.MENU_SERVICE);		
		Group icon1 = SVGIcons.getInstance().get(FileSource.MENU_SERVICE_ENABLE);		
		SVGIcon icon = new SVGIcon(icon0,icon1);
		icon.setSize(DEFAULT_MENU_ICON_SIZE);		
		mainTab.setGraphic(icon);		
		menuIconMap.put(mainTab, icon);

	}

	
	private void setDefaultWorkspace() {
		
		if (0==menuTabPane.getTabs().size()) return;

		Tab tab = menuTabPane.getTabs().get(0);
		SVGIcon icon = this.menuIconMap.get(tab);
		icon.setIconIndex(MENU_ICON_ENABLE);
		
		// trigger first selected event
		WorkspaceController controller = WorkspaceController.getWorkspaceController(tab);
		if (null != controller) controller.onSelected();
		
	}
		
	private void addMainMenu(Tab tab) {
    	tab.getStyleClass().add("menu-tab");
		menuTabPane.getTabs().add(tab);
	}
	
	private void addSubMenu(Tab mainTab, Tab subTab) {
		WorkspaceController mainController = WorkspaceController.getWorkspaceController(mainTab);		
		mainController.initChildTabPane();		
		mainController.addChildTab(subTab);
	}
		
	private Tab createWorkspaceTab(WorkspaceID wsId, String fxmlpath, EPrivilege privilege) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		if (null != privilege && !server.isLoginUserPrivilegeEnabled(privilege)) return null;
		
		WorkspaceController controller = WorkspaceController.create(wsId, fxmlpath);		
		StringBinding binding = this.getWorkspaceTitle(wsId);
		
        Tab tab = new Tab();
        if (null != binding) tab.textProperty().bind(binding);
    	tab.setContent(controller.getWorkspaceRootPane());
		tab.setClosable(false);
		controller.setOwnerTab(tab);
    	return tab;
	}
		
	public void init() {
		
		ReaderManager readerManager = UICoordinator.getInstance().getReaderManager();
		readerManager.startStatusEnquiry(1000);
		readerManager.setMotorAutoHoming(true);
	
	}
	
	public void deinit() {
		
		UICoordinator.getInstance().clear();
		
		for (Disposable d : disposableList) d.dispose();		
		
		ReaderManager readerManager = UICoordinator.getInstance().getReaderManager();
		readerManager.stopStatusEnquiry();
		
				
	}
	
    public Pane getRootPane() {
    	return rootPane;
    }
    
    public static MainController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		MainController controller = loader.<MainController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	
}
