package tirc.ma.dexipher2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.SplashScreen;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.opencv.core.Core;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import it.sauronsoftware.junique.AlreadyLockedException;
import it.sauronsoftware.junique.JUnique;
import it.sauronsoftware.junique.MessageHandler;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.LoginController;
import tirc.ma.dexipher2.views.MainController;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.LoginResult;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.ma.dexipher_model.User;
import tirc.ma.modules.ModuleManager;
import tirc.ma.reader.ReaderManager;

@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
@ImportResource("classpath:bean-config.xml")
public class DeXipher2Application extends Application {
	
	private static final Logger logger = LoggerFactory.getLogger(DeXipher2Application.class);
 
	private static Stage loginStage;
	private static Stage mainStage;
	private static Image appIcon = null;
		
	public DeXipher2Application() {
		UICoordinator.getInstance().setMainApp(this);
	}
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		appIcon = new Image(getClass().getClassLoader().getResource("images/app.png").toString());
		int count = SVGIcons.getInstance().size();
		logger.debug("load svg icons({})", count);
		showLoginView(primaryStage);
	}
	
	public void showLoginView(Stage stage) {
		
		I18N.setLocale(Locale.ENGLISH);

		
		if (null != mainStage) 	mainStage.hide();
		
		if (null == stage) stage = new Stage();
		
		loginStage = stage;
		
		

		LoginController controller = LoginController.create();
		Pane pane = controller.getRootPane();

		Scene scene = new Scene(pane);

		if (null != appIcon)
			loginStage.getIcons().add(appIcon);

		loginStage.initStyle(StageStyle.TRANSPARENT);
		loginStage.setTitle("DeXipher II");
		loginStage.setResizable(false);
		loginStage.setScene(scene);
		// loginStage.setWidth(800.0);
		loginStage.show();
		loginStage.setAlwaysOnTop(true);
		loginStage.setAlwaysOnTop(false);

		
		Rectangle2D primScreenBounds = Screen.getPrimary().getVisualBounds();
		loginStage.setX((primScreenBounds.getWidth() - loginStage.getWidth()) / 2);
		loginStage.setY((primScreenBounds.getHeight() - loginStage.getHeight()) / 2);

		loginStage.addEventHandler(KeyEvent.KEY_RELEASED, (KeyEvent event) -> {
			if (KeyCode.ESCAPE == event.getCode()) {
				loginStage.close();
			}
		});
		
		//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
		UICoordinator.getInstance().getServerManager().stopKeepalive();

	}
	
	public void showMainView(LoginResult launchMode) {
		
		mainStage = new Stage();
		
		Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
		
		logger.debug("bound:{}",visualBounds);
		
		UICoordinator.getInstance().setMainStage(mainStage);
				
		// switch user language		
		if (LoginResult.NORMAL==launchMode) {
			ServerManager server = UICoordinator.getInstance().getServerManager();
			User user = server.getLoginUser();
			String lang = user.getLanguage();
			Locale locale = I18N.findSupportedLocaleFromTag(lang);
			if (null != locale) {
				logger.debug("switch user language to {}", locale);
				I18N.setLocale(locale);
			}
		} 
				
			MainController controller = MainController.create();
			Pane pane = controller.getRootPane();
			
			if (null!=appIcon) mainStage.getIcons().add(appIcon);
			
            mainStage.initStyle(StageStyle.DECORATED);
            mainStage.setResizable(true);
            
            VersionInfo ver = VersionInfo.getInstance();
            String title = String.format("%s v%s", I18N.get("application.title"), ver.getItem(Item.VERSION));            
            mainStage.titleProperty().set(title);
            
			Scene scene = new Scene(pane);
            		
            mainStage.setScene(scene);
            mainStage.setWidth(980.0);
            mainStage.setHeight(750.0);
            
            mainStage.setMinWidth(980.0);
            mainStage.setMinHeight(750.0);
            

			controller.init();
	        controller.applyUserSettings(launchMode);
        
	        if (null != loginStage) loginStage.hide();	        
	        mainStage.show();
	        mainStage.setAlwaysOnTop(true);
	        mainStage.setAlwaysOnTop(false);

	        
	        Rectangle2D primScreenBounds = Screen.getPrimary().getVisualBounds();
	        mainStage.setX((primScreenBounds.getWidth() - mainStage.getWidth()) / 2);
	        mainStage.setY((primScreenBounds.getHeight() - mainStage.getHeight()) / 2);
	        	        
	        mainStage.setOnCloseRequest(e->{
	        	logger.info("exit application");
	    	    boolean scanning = UICoordinator.getInstance().scanningProperty().get();	    	    	
	    	    if (scanning) {
	    			String dialog_title   = I18N.get("dialog.title.confirm");
	    			String dialog_content = I18N.get("dialog.content.exit_warning");
	    			Optional<ButtonType> result = DialogUtil.showConfirmDialog(dialog_title, null, dialog_content);
	    			if (result.isPresent() && ButtonType.CANCEL!=result.get()) {
	    				logger.warn("user forced to exit the application during assay is in progress");
	    			} else {
	    	            e.consume();
	    			}	    				
	    	    } 	    	    
	    	});
	        
	        //#472 - [CR20190417-2.7.2] 新增 計算機畫面，可使用小算盤功能輸入相關運算
	        UICoordinator.getInstance().subscribeFocusOwnerChangedEvent();

        	//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
	        if (LoginResult.NORMAL==launchMode) {
	        	UICoordinator.getInstance().getServerManager().startKeepalive();
	        }
	}
		
	private static SplashScreen showSplashScreen() {
		SplashScreen splash = SplashScreen.getSplashScreen();
		if (splash == null) {
			logger.debug("SplashScreen.getSplashScreen() returned null");
		} else {
			Graphics2D g = splash.createGraphics();
			RenderingHints rh = new RenderingHints(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setRenderingHints(rh);
           
			g.setColor(Color.DARK_GRAY);			 
			g.drawString("System Initializing...", 30, splash.getBounds().height-10);
			
			splash.update();
		}	
		return splash;
	}
	
	private static void hideSplashScreen(SplashScreen splash) {
		if (null!=splash) splash.close();
	}
	
	private static boolean checkOneInstance() {		
		String appId = "tirc.ma.dexipher2.DeXipher2Application";
		boolean alreadyRunning;
		try {
			JUnique.acquireLock(appId, new MessageHandler() {
				public String handle(String message) {
					// A brand new argument received! Handle it!
					logger.info("got msg from another dexipher2: {}", message);
					// delay a little bit, to avoid the side effect of system.exit(0)
					Observable.timer(500, TimeUnit.MILLISECONDS) 
					.observeOn(JavaFxScheduler.platform())
					.subscribe(n->{
						if (null != loginStage && loginStage.isShowing()) {
							loginStage.setAlwaysOnTop(true);
							loginStage.setAlwaysOnTop(false);
						} else if (null != mainStage && mainStage.isShowing()) {
							mainStage.setAlwaysOnTop(true);
							mainStage.setAlwaysOnTop(false);
						}
					});
					return null;
				}
			});
			alreadyRunning = false;
		} catch (AlreadyLockedException e) {
			alreadyRunning = true;
		}
		if (!alreadyRunning) {
			// Start sequence here
			logger.info("no running dexipher2 found, create one.");
		} else {
			logger.info("another dexipher2 already running.");			
			JUnique.sendMessage(appId, "true");
			return true;
		}
		return false;
	}
	
	public static void main(String[] args) throws Exception {		
		
		if (checkOneInstance()) {
			System.exit(0);
		}
		
		// load opencv lib
		System.loadLibrary("./libs/"+Core.NATIVE_LIBRARY_NAME);
		System.loadLibrary("./libs/MemoryShareJNI"); 
		

		final SplashScreen splash = showSplashScreen();
				
		ApplicationContext ctx  = SpringApplication.run(DeXipher2Application.class, args);
		
		ModuleManager moduleManager = (ModuleManager)ctx.getBean("moduleManager");
		ReaderManager readerManager = (ReaderManager)ctx.getBean("readerManager");
		ServerManager serverManager = (ServerManager)ctx.getBean("serverManager");
				
		UICoordinator.getInstance().setReaderManager(readerManager);
		UICoordinator.getInstance().setServerManager(serverManager);

		logger.info(VersionInfo.getInstance().toString());
		
		// set default fl brightness
		/*************************************************************************
		int brightness = DeXipherSettings.getInstance().getReader_fl_brightness();
		readerManager.setDefaultFLBrightness(brightness);
		**************************************************************************/
		
		moduleManager.init();
		readerManager.init();		
				
		I18N.setLocale(Locale.ENGLISH);
		
		List<Double> plateCalibData = DeXipherSettings.getInstance().getReader_plate_calib_data();
		logger.debug("plate calib data ({},{})", plateCalibData.get(0), plateCalibData.get(1));
		readerManager.getPlateInfo().setCalibration(plateCalibData.get(0).floatValue(), plateCalibData.get(1).floatValue());		
				
		// Generate Client ID
		String clientId = DeXipherSettings.getInstance().getDexipher_client_sn();
		if (null==clientId || clientId.isEmpty()) {
			clientId = UUID.randomUUID().toString();
			DeXipherSettings.getInstance().setDexipher_client_sn(clientId);
			DeXipherSettings.getInstance().save();
		}
		// Generate Client Name
		String clientName = DeXipherSettings.getInstance().getDexipher_client_name();
		if (null==clientName || clientName.isEmpty()) {
			clientName = String.format("client-%s", clientId.substring(clientId.length()-4));
			DeXipherSettings.getInstance().setDexipher_client_name(clientName);
			DeXipherSettings.getInstance().save();
		}		
		
		// #387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈
		UICoordinator.getInstance().enableSystemBusyLed(true);
		
		hideSplashScreen(splash);
		
		launch(args);
	
		readerManager.stopStatusEnquiry();
		readerManager.deinit();
		moduleManager.deinit();		
		
	    System.exit(0); //shutdown jre

	}

}
