package tirc.ma.dexipher2.views;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.DeXipher2Application;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.CpuID;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.LocalLicenseCheck;
import tirc.ma.dexipher2.views.UICoordinator.LoginResult;
import tirc.ma.dexipher_adapter.AccountAdapterModelImpl;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.ma.dexipher_model.ELicense;


public class LoginController {
	
	public static String FXML_PATH = "fxml/Login.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
	
	private static String licensePath = File.separator+"license"+File.separator+"dexipher2.lic";
	
	public static String SERVICE_USER = "service";
	private static String SERVICE_PASSWORD = "Pa$$w0rd";
		
    @FXML
    private AnchorPane root_pane;
       
    @FXML
    private ComboBox<String> cb_server_input;
    
    @FXML
    private TextField user_id_input;

    @FXML
    private PasswordField password_input;

    @FXML
    private Button login_button;

    @FXML
    private Button close_button;
    
    @FXML
    private Label login_status;
              
    @FXML
    private Label lb_version;
    
    private LocalLicenseCheck license; //#363 - new pre-license flow
     
	@FXML
	private void initialize() {
		logger.debug("LoginController initialize");
				
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		UICoordinator.getInstance().initLogSummary();
						
		close_button.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.Close));
		
		//show version info
		VersionInfo ver = VersionInfo.getInstance();
        String swVer = String.format("%s", ver.getItem(Item.VERSION));
		lb_version.setText(swVer);
		
		//check whether using remote or local adapter
		if (!(server.getAccountModel() instanceof AccountAdapterModelImpl)) {
			cb_server_input.setVisible(false);
		}
		
		List<String> servers = DeXipherPrefs.getServers();
		cb_server_input.getItems().addAll(servers);
		cb_server_input.getSelectionModel().select(0);
		
		// set the beginning focus
		
	    Platform.runLater(new Runnable() {
	        @Override
	        public void run() {
	    		user_id_input.requestFocus();
	        }
	    });
		
	    Observable.merge(
	    		JavaFxObservable.valuesOf(user_id_input.textProperty()),
	    		JavaFxObservable.valuesOf(password_input.textProperty()),
	    		JavaFxObservable.valuesOf(cb_server_input.getEditor().textProperty())
		)
	    .map(v->!isAllInputReady())
		.subscribe(login_button::setDisable);
	    
		
		JavaFxObservable.actionEventsOf(close_button) 
		.subscribe(ae->{
			Platform.exit();
		});
		
		// login
		List<Observable<?>> obLoginInputCheck = new ArrayList<>();
		obLoginInputCheck.add(JavaFxObservable.actionEventsOf(user_id_input).filter(ae->isAllInputReady()));
		obLoginInputCheck.add(JavaFxObservable.actionEventsOf(password_input).filter(ae->isAllInputReady()));
		obLoginInputCheck.add(JavaFxObservable.actionEventsOf(login_button));
		obLoginInputCheck.add(JavaFxObservable.eventsOf(login_button, KeyEvent.KEY_RELEASED).filter(ke->ke.getCode()==KeyCode.ENTER));	
		
		Observable.merge(obLoginInputCheck)
		.doOnNext(ae->disableInput(true))		
		.doOnNext(ae->login_status.setText("checking license"))
		.delay(50, TimeUnit.MILLISECONDS)
		
		.map(ae->loadLicense())
		
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(licenseType->login_status.setText("connecting to server"))
		.delay(50, TimeUnit.MILLISECONDS)		
		
		.map(this::login)
		.flatMap(this::checkLoginResult)
		
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			ErrorMessage msg = ErrorDefTable.getMessage(e);
			logger.error("login error:"+msg.getDefaultMessage(),e);
			login_status.setText("login error: "+ msg.getDefaultMessage());
			disableInput(false);
		})
		.retry()  //re-subscribe observable if an exception happened. 
		.subscribe();

	}
	
	private boolean isAllInputReady() {
		if (user_id_input.getText().isEmpty()) return false;
		if (password_input.getText().isEmpty()) return false;
		if (cb_server_input.getEditor().getText().isEmpty()) return false;
		
		return true;
	}
	
	private void disableInput(boolean disable) {
		user_id_input.setDisable(disable);
		password_input.setDisable(disable);
		cb_server_input.setDisable(disable);
		login_button.setDisable(disable);	
		close_button.setDisable(disable);
	}
	
	private ELicense loadLicense() {
		
		license = null;  //#363 - new pre-license flow
		
		ELicense licenseType = ELicense.BASE;		

		String path = DeXipherSettings.HOME_PATH + licensePath;		
		logger.info("license file:{}", path);		
		File file = new File(path);
		if (!file.exists()) {		
			path = System.getProperty("user.dir")+licensePath;		
			logger.info("license file:{}", path);		
			file = new File(path);
		}
		
		if (file.exists())  {		
			license = new LocalLicenseCheck();  //#363 - new pre-license flow
			try {
				license.loadLocalLicense(file);				
				boolean hwCheck = license.validateHardwareInfo();
				logger.info("check license hw info: {}", hwCheck);
				boolean swCheck = license.validateSoftwareInfo("DeXipherII", VersionInfo.getInstance().getItem(Item.VERSION));
				logger.info("check license sw info: {}", swCheck);
				if (hwCheck && swCheck) {
					String type = license.getType();
					if (type.equals("RUO")) {
						licenseType = ELicense.RUO;
					} else if (type.equals("MD"))	{
						licenseType = ELicense.MD;
					}
				}
			} catch (Exception ex) {
				logger.error("incorrect license file", ex);
			}
		} else {
			logger.error("license not found");
		}
		logger.info("license type:{}", licenseType);
		return licenseType;		
	}
	
	private LoginResult login(ELicense licenseType) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		String account = user_id_input.getText();
		String passwd = password_input.getText();
			
		// login to server
		logger.info("login user:{}", account);
				
		if (0==SERVICE_USER.compareTo(account) && 0==SERVICE_PASSWORD.compareTo(passwd)) {
			return LoginResult.SERVICE;
		} 
		
		DeXipherSettings settings = DeXipherSettings.getInstance();
		
		// apply server address 
		if (server.getAccountModel() instanceof AccountAdapterModelImpl) {
			String addr = this.cb_server_input.getEditor().getText().trim();
			logger.info("use https protocol, server address:{}", addr);
			AccountAdapterModelImpl accountImpl = (AccountAdapterModelImpl)server.getAccountModel();
			accountImpl.setUrl(addr);
			server.setServerAddress(addr);
		}
		
		//#363 - new pre-license flow
		boolean result = false;
		if (null!=this.license && ELicense.BASE!=licenseType) {  
			result = server.login(account, passwd, licenseType, settings.getDexipher_client_sn(), this.license.getLicenseId(), CpuID.getCPU());
		} else {
			result = server.login(account, passwd, ELicense.BASE, settings.getDexipher_client_sn());
		}
		if (result) {
			server.setNickname(settings.getDexipher_client_sn(), settings.getDexipher_client_name()); //link id to nickname
			return LoginResult.NORMAL;
		}
			
		return LoginResult.ERROR; 
	}
	
	private Observable<LoginResult> checkLoginResult(LoginResult result) {
		switch (result) {
			case NORMAL:
				return launchNormalMode();
			case SERVICE:
				return launchServiceMode();
			default:
				return loginFailed();
			}
	}
	
	
	private Observable<LoginResult> launchNormalMode() {
		ServerManager server = UICoordinator.getInstance().getServerManager();	
		DeXipher2Application app = UICoordinator.getInstance().getMainApp();

		logger.info("login success");
		UICoordinator.getInstance().getLogSummary().loginSuccess(server.getLoginUser());
		
		// save server address
		String new_addr = cb_server_input.getEditor().getText().trim();
		DeXipherPrefs.addServer(new_addr);
				
		return Observable.just(LoginResult.NORMAL)
		
			.observeOn(JavaFxScheduler.platform())
			.doOnNext(result->login_status.setText("loading system setting"))
			.delay(50, TimeUnit.MILLISECONDS)
			.doOnNext(result->server.loadOperPrivilege())		
			.doOnNext(result->loadPiMasks())

			.observeOn(JavaFxScheduler.platform())
			.doOnNext(result->login_status.setText("preparing user data"))
			.delay(50, TimeUnit.MILLISECONDS)
			
			.observeOn(JavaFxScheduler.platform())
			.doOnNext(app::showMainView);
	}
	
	private void loadPiMasks() {
		ServerManager server = UICoordinator.getInstance().getServerManager();	
		Observable.just(1)
		.observeOn(Schedulers.io())
		.doOnNext(e->server.refreshPiMasks())
		.subscribe();
	}
	
	private  Observable<LoginResult> launchServiceMode() {
		DeXipher2Application app = UICoordinator.getInstance().getMainApp();

		logger.info("launch service mode", user_id_input.getText());
		
		return Observable.just(LoginResult.SERVICE)
			.observeOn(JavaFxScheduler.platform())
			.doOnNext(app::showMainView);
	}
	
	private Observable<LoginResult> loginFailed() {

		logger.info("login failed", user_id_input.getText());
		//UICoordinator.getInstance().getLogSummary().loginFail(user_id_input.getText());

		return Observable.just(LoginResult.ERROR)
			.observeOn(JavaFxScheduler.platform())
			.doOnNext(result->{
				login_status.setText("login failed");				
				disableInput(false);
			});
		
	}
	
    
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static LoginController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		LoginController controller = loader.<LoginController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
