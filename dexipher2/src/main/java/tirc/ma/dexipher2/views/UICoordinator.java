package tirc.ma.dexipher2.views;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.controlsfx.control.MaskerPane;
import org.controlsfx.control.NotificationPane;
import org.controlsfx.control.Notifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.svg.SVGGlyph;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import tirc.ma.dexipher2.DeXipher2Application;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DateUtil;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.LogSummary;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.ReaderManager.EnableState;

public class UICoordinator {
	private static final Logger logger = LoggerFactory.getLogger(UICoordinator.class);
	
	private static UICoordinator instance = null;  

	public enum LoginResult {
		NORMAL,
		SERVICE,
		ERROR
	}
	
	public enum WorkspaceID {
		QUICK_READ,
		REPORT,
		CALIBRATION, 
		PROTOCOL,
		RUN,
		SETTINGS,
		SERVICE_MODE,
		PANEL,
		RUO_QUALITATIVE,
		RUO_QUANTITATIVE,
		MD_QUALITATIVE,
		MD_QUANTITATIVE, 
		NEW_ASSAY, 
		MODULE, 
		NEW_KIT_ASSAY, 
		SYSTEM_INFO, 
		SETTING_SYSTEM,
		SETTING_USER_MANAGER, 
		SETTING_ROLE_MANAGER,
		SETTING_USER,
		SETTING_ENC,
		SETTING_PIMASK,
		SETTING_DATA_TRANSFER,
		SETTING_PLEXBIO
		
	}
	
	public static int normalTextFeildWordLimitSize = 64;
	public static int DateTextFeildWordLimitSize = 8;
	
	private DeXipher2Application mainApp;
	private Stage mainStage;
	private MainController mainController;
	private ReaderManager readerManager;
	private ServerManager serverManager;
	private TabPane menuTabPane;
	
	private NotificationPane notificationBar;	
    private MaskerPane waitingMasker;
    
    //private  DateTimeFormatter formatter = DeXipherUtil.DISPLAY_DATE_FORMATTER;
	
	//private HashMap<WorkspaceID, Pane> workspacePanes = new HashMap<>();
	//private HashMap<WorkspaceID, WorkspaceController> workspaceControllers = new HashMap<>();
	//private HashMap<WorkspaceID, Tab> workspaceTabs = new HashMap<>();
		
	private BooleanProperty readerOccupied = new SimpleBooleanProperty();
    private BooleanProperty scanning = new SimpleBooleanProperty(false);
	
	private LogSummary logSummary;
		
	private UICoordinator() {
	}
	
	public static UICoordinator getInstance() {
		if (null != instance) {
			return instance;
		} else {
			instance = new UICoordinator();
			return instance;
		}
	}

	public DeXipher2Application getMainApp() {
		return mainApp;
	}

	public void setMainApp(DeXipher2Application mainApp) {
		this.mainApp = mainApp;
	}

	public MainController getMainController() {
		return mainController;
	}

	public void setMainController(MainController mainController) {
		this.mainController = mainController;
	}
	/*
	public Pane getWorkspacePane(WorkspaceID wsId) {
		return workspacePanes.get(wsId);
	}
	
	public void setWorkspacePane(WorkspaceID wsId, Pane wsPane) {
		workspacePanes.put(wsId, wsPane);
	}
		
	
	public Tab getWorkspaceTab(WorkspaceID wsId) {
		return workspaceTabs.get(wsId);
	}
	
	public void setWorkspaceTab(WorkspaceID wsId, Tab wsTab) {
		workspaceTabs.put(wsId, wsTab);
	}
	*/
		
	public WorkspaceController getWorkspaceController(WorkspaceID wsId) {
		for (Tab mainTab:menuTabPane.getTabs()) {
			WorkspaceController controller = WorkspaceController.getWorkspaceController(mainTab);
			
			if (null==controller) continue;
			
			if (controller.getWorkspaceId()==wsId) {
				return controller;
			} else {			
				Tab childTab = controller.findChildTab(wsId);
				
				if (null==childTab) continue;
				
				controller = WorkspaceController.getWorkspaceController(childTab);
				return controller;
			}			
		}

		return null;
	}
	
	public void closeAllWorkspaces() {
		for (Tab mainTab:menuTabPane.getTabs()) {
			WorkspaceController controller = WorkspaceController.getWorkspaceController(mainTab);
			
			if (null==controller) continue;
			
			controller.onClosed();
		}

	}
	
	public void sendData(WorkspaceID wsId, Object data) {
		WorkspaceController controller = getWorkspaceController(wsId);
		if (null==controller) return;
		controller.onReceived(data);		
	}
	
	public void switchWorkspace(WorkspaceID wsId, Object data) {
		
		for (Tab mainTab:menuTabPane.getTabs()) {
			WorkspaceController controller = WorkspaceController.getWorkspaceController(mainTab);
			
			if (null==controller) continue;
			
			if (controller.getWorkspaceId()==wsId) {
				mainTab.getTabPane().getSelectionModel().select(mainTab);
				controller.onReceived(data);
			} else {			
				Tab childTab = controller.findChildTab(wsId);
				if (null==childTab) continue;
				
				childTab.getTabPane().getSelectionModel().select(childTab);
				mainTab.getTabPane().getSelectionModel().select(mainTab);
				
				controller = WorkspaceController.getWorkspaceController(childTab);
				if (null!=controller) controller.onReceived(data);
			}			
		}
		
		/*		
		Tab target = workspaceTabs.get(wsId);
		if (null==target) return;
		menuTabPane.getSelectionModel().select(target);
		
		WorkspaceController controller = workspaceControllers.get(wsId);
		if (null==controller) return;
		controller.onReceived(data);
		*/
	}

	public ReaderManager getReaderManager() {
		return readerManager;
	}

	public void setReaderManager(ReaderManager readerManager) {
		this.readerManager = readerManager;
	}

	public Stage getMainStage() {
		return mainStage;
	}

	public void setMainStage(Stage mainStage) {
		this.mainStage = mainStage;
	}

	public ServerManager getServerManager() {
		return serverManager;
	}

	public void setServerManager(ServerManager serverManager) {
		this.serverManager = serverManager;
	}
	
 	public FXMLLoader createFXMLoader(String fxmlpath) {
		URL url = getClass().getClassLoader().getResource(fxmlpath);
		if(url == null){
			logger.debug("cannot find the resource file({})", fxmlpath);
			return null;
		}
			
		FXMLLoader loader = new FXMLLoader(url);			
		return loader;			
	}	
 	
 	public BooleanProperty readerOccupiedProperty() {
 		return readerOccupied;
 	}
 	
 	public Observable<Boolean> rxGetReaderBusyStatus() {
 		
    	return Observable.merge(
    			JavaFxObservable.valuesOf(readerManager.initializedProperty()),
    			JavaFxObservable.valuesOf(readerManager.motorAutoHomingProperty()),
    			JavaFxObservable.valuesOf(readerManager.cameraOnlineProperty()),
    			JavaFxObservable.valuesOf(readerOccupiedProperty()))
    	.map(b->{
    		return isReaderBusy();
    	}); 		
 	}
 	
 	public boolean isReaderBusy() {
		if (!readerManager.initializedProperty().get()) return true;		
		if (!readerManager.cameraOnlineProperty().get()) return true;
		if (readerManager.motorAutoHomingProperty().get()) return true;
		if (readerOccupiedProperty().get()) return true;
		
		return false;				
 	}
 	
 	public Observable<Boolean> rxGetReaderMotorBusyStatus() {
 		
    	return Observable.merge(
    			JavaFxObservable.valuesOf(readerManager.initializedProperty()),
    			JavaFxObservable.valuesOf(readerManager.motorAutoHomingProperty()),
    			JavaFxObservable.valuesOf(readerOccupiedProperty()))
    	.map(b->{
    		return isReaderMotorBusy();
    	}); 		
 	}
 	
 	public boolean isReaderMotorBusy() {
		if (!readerManager.initializedProperty().get()) return true;		
		if (readerManager.motorAutoHomingProperty().get()) return true;
		if (readerOccupiedProperty().get()) return true;
		
		return false;				 		
 	}

	public TabPane getMenuTabPane() {
		return menuTabPane;
	}

	public void setMenuTabPane(TabPane menuTabPane) {
		this.menuTabPane = menuTabPane;
	}

	public NotificationPane getNotificationBar() {
		return notificationBar;
	}

	public void setNotificationBar(NotificationPane pane) {
		notificationBar = pane;
	}
	
	public void showNotificationBar(String message) {
    	notificationBar.show(message);	
	}
	
	public Notifications createNotification(String title, String message, Pos pos) {
        Node graphic = null; //custom icon
        
        Notifications notificationBuilder = Notifications.create()
                .title((null==title||title.isEmpty())?"":title)
                .text(message)
                .graphic(graphic)
                .hideAfter(Duration.seconds(5))
                .position(pos);
        
        notificationBuilder.darkStyle();        
        notificationBuilder.owner(mainStage);
        
        return notificationBuilder;
	}
	
	public void showNotification(String title, String message) {
		createNotification(title, message, Pos.TOP_RIGHT).show();
	}
	
	public void showInfoNotification(String title, String message, Pos pos) {
		createNotification(title, message, pos).showInformation();
	}
	public void showWarnNotification(String title, String message, Pos pos) {
		createNotification(title, message, pos).showWarning();
	}
	public void showConfirmNotification(String title, String message, Pos pos) {
		createNotification(title, message, pos).showConfirm();
	}
	public void showErrorNotification(String title, String message, Pos pos) {
		createNotification(title, message, pos).showError();
	}
	
	public void initLogSummary() {
		logSummary = new LogSummary();
	}
	
	public LogSummary getLogSummary() {
		return logSummary;
	}
	
	public void registTextFeildWordLimit(TextField tf,int limit_num) {
    	JavaFxObservable.changesOf(tf.lengthProperty())
    	.filter(resp->{
    		if(tf.getText().length()>limit_num)
    			return true;
    		else
    			return false;
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		String s = tf.getText().substring(0, limit_num);
    		tf.setText(s);
    	});
	}
	
	
    public File openFileChooser(String Title_Name,String FileType,String FileType_Describe) {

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
            DeXipherPrefs.setRecentFolder(file.getParent());
            return file;
        }
        else
        	return null;
    }
	
    public File openDirectoryChooser(String Title_Name) {
    	
    	DirectoryChooser chooser = new DirectoryChooser(); 
    	
    	chooser.setTitle(Title_Name);
    	chooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());    	
    	
    	File dir = chooser.showDialog(UICoordinator.getInstance().getMainStage());
        if (dir != null) {
            DeXipherPrefs.setRecentFolder(dir.getAbsolutePath());
            return dir;
        } else {
        	return null;
        }
    }
 
    public enum E_RESOLUTION {
    	UNKNOWN (-1, "", -1),
    	LDPI (0, "css/dexipher2_ldpi.css", 0),
    	MDPI (1280, "css/dexipher2_mdpi.css", 1),
    	HDPI (1600, "css/dexipher2_hdpi.css", 2);
    	
    	private int resolution;
    	private String css;
    	private int iconIdx;
    	
    	private E_RESOLUTION(int resolution, String css, int iconIdx) {
    		this.resolution = resolution;
    		this.css = css;
    		this.iconIdx = iconIdx;
    	}
    	public int getResolution() {
    		return resolution;
    	}
    	public String getCssFilePath() {
    		return getClass().getClassLoader().getResource(css).toExternalForm();
    	}
    	public int getIconIdx() {
    		return iconIdx;
    	}
    }

    private E_RESOLUTION curResolution = E_RESOLUTION.UNKNOWN;

    //需要自動調整圖示的物件
	private List<IconResizeOption> iconResizeOptions = new ArrayList<>();  
	 
	public List<IconResizeOption> getIconResizeOptions() {
		return iconResizeOptions;
	}
	
    public void adjustLayout(Pane root, double width) {
    	
    	if (0==width) return ;
    	
    	E_RESOLUTION oldResolution = this.curResolution;
    	
    	boolean changed = false;
		if ( width > E_RESOLUTION.HDPI.getResolution()) {
			if (E_RESOLUTION.HDPI != curResolution) {
				curResolution = E_RESOLUTION.HDPI;
				changed = true;
			}

		} else if (width > E_RESOLUTION.MDPI.getResolution()){
			if (E_RESOLUTION.MDPI != curResolution) {
				curResolution = E_RESOLUTION.MDPI;
				changed = true;
			}
		} else {
			if (E_RESOLUTION.LDPI != curResolution) {
				curResolution = E_RESOLUTION.LDPI;
				changed = true;
			}
		}
		
		if (changed) {
			
			if (E_RESOLUTION.UNKNOWN != oldResolution) {
				root.getStylesheets().remove(oldResolution.getCssFilePath());
			}
			
			root.getStylesheets().add(curResolution.getCssFilePath());
			
			// 調整圖示大小
			for (IconResizeOption option : iconResizeOptions) {
				Region target = option.getTarget();
				if (target instanceof SVGGlyph) {
					int size = option.getSizeOptions().get(curResolution.getIconIdx());
					((SVGGlyph)target).setSize(size);
				}
			}
					
		}		
    }
    
	public void setWaitingMasker(MaskerPane waitingMasker) {
		this.waitingMasker = waitingMasker;
	}
	
	public MaskerPane getWaitingMasker() {
		return this.waitingMasker;
	}
	
	public void showWaitingMasker(String text, double progress) {
		if (null==this.waitingMasker) return;		
		waitingMasker.setVisible(true);
		//#602 - 視窗多國語系修改
		//if (null==text) text = "Please Wait...";
		if (null==text) text = I18N.get("common.please_wait");
		waitingMasker.setText(text);
		waitingMasker.setProgress(progress);
	}
	
	public void hideWaitingMasker() {
		waitingMasker.setVisible(false);
	}
	public BooleanProperty scanningProperty() {
		return scanning;
	}
    public boolean showScanningWarning() {
   		// check if the run page is executing another mission 
		if (scanning.get()) {
			String title = I18N.get("dialog.title.warn");
			String content = I18N.get("dialog.content.assay_running");
			DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content);
			return true;
		}
		return false;
    }

	public void clear() {		
		this.curResolution = E_RESOLUTION.UNKNOWN;
		iconResizeOptions.clear();
		closeAllWorkspaces();
	}
	
	/*
	public DateTimeFormatter getGeneralDateTimeFormat() {
		return formatter;
	}
	*/
	
	// #387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈號
	private Disposable dispSystemBusyLed = null;
	public void enableSystemBusyLed(boolean enable) {
		if (!enable) {
			if (null!=dispSystemBusyLed) dispSystemBusyLed.dispose();
			dispSystemBusyLed = null;
			return;
		}
		
		if (null != dispSystemBusyLed) return;
		
		dispSystemBusyLed = Observable.merge(
		    			JavaFxObservable.valuesOf(readerManager.motorAutoHomingProperty()),
		    			JavaFxObservable.valuesOf(readerOccupiedProperty()))
		.observeOn(Schedulers.io())
		.filter(i->readerManager.initializedProperty().get() && readerManager.connectedProperty().get())
		.map(i->{
			return (readerManager.motorAutoHomingProperty().get() || readerOccupiedProperty().get());
		})
		.doOnNext(busy->{
			//#395 - retry to update system led
			for (int count=0; count<3; count++) {
				try {
					logger.info("update system led(busy:{})", busy);
					if (busy) {
						readerManager.setSystemLed(EnableState.ENABLE).blockingSubscribe();					
					} else {
						readerManager.setSystemLed(EnableState.DISABLE).blockingSubscribe();		
					}
					break;
				}catch(Exception e) {
					logger.warn("failed to set system led", e);
				}
			}
		})
		.subscribe();
	}
	
	
	public static <T> T createFXController(String fxmlPath) {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(fxmlPath);    	
        if (null != loader) {
        	try {
        		loader.load();
        		T controller = loader.<T>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}
        return null;		    		
	}
	
	//#472 - [CR20190417-2.7.2] 新增 計算機畫面，可使用小算盤功能輸入相關運算
	private Disposable focusOwnerChangedListener = null;
	private Node prevFocusNode = null;
	private Node curFocusNode = null;
	public void subscribeFocusOwnerChangedEvent() {
		
		if (null != focusOwnerChangedListener) {
			focusOwnerChangedListener.dispose();
			focusOwnerChangedListener = null;
			prevFocusNode = null;
			curFocusNode = null;
		}
		
		focusOwnerChangedListener = JavaFxObservable.changesOf(mainStage.getScene().focusOwnerProperty())
		.subscribe(changes->{			
			prevFocusNode = changes.getOldVal();
			curFocusNode = changes.getNewVal();
		});		

	}
	public Node getPrevFocusNode() {
		return prevFocusNode;
	}
	public Node getCurFocusNode() {
		return curFocusNode;
	}
	
	
	/**
	 * 檢查是否分析儀已接上且就緒, 假如未就緒，彈跳出警告視窗，並消化事件流
	 */
	public Observable<?> showReaderNotReadyRx () {
		return Observable.just(1)		
		.map(e->isReaderBusy())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(busy->{
			if (busy) {
				String title = I18N.get("dialog.title.warn");
				String content = I18N.get("dialog.content.reader_not_ready");
				DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content);				
			}
		})
		.filter(busy->!busy);
	}
}
