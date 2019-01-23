package tirc.ma.dexipher2.views.setting;

import java.io.File;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.DirectoryChooser;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.User;

public class SettingSystemController extends WorkspaceController{

	public static String FXML_PATH = "fxml/setting/SettingSystem.fxml";
			
	private static final Logger logger = LoggerFactory.getLogger(SettingSystemController.class);
	
    private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");    

	//private ToggleGroup calibAlretGroup;
	//private ToggleGroup radiusGroup;
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	@FXML
	private AnchorPane ahpane_root;
	
	@FXML
    private GridPane gd_root;
	
	//@FXML
    //private TitledPane reportPane;

    //@FXML
    //private TitledPane systemPane;
    
    @FXML
    private TitledPane dexipherPane;
    
    @FXML
    private TitledPane photoPathPane;
    
    /*
	@FXML
    private TextField tf_radius;
	
    @FXML
    private RadioButton rb_enable;

    @FXML
    private RadioButton rb_disable;
    */
    
    @FXML
    private Button btn_apply;
    
    @FXML
    private Button btn_cancel;
    
    /*
    @FXML
    private Label lb_rdpixel;
        
    @FXML
    private Label lb_calibralert;
    
    @FXML
    private Label lb_serverip;
    
    @FXML
    private Label lb_username;
    */
    
    @FXML
    private HBox hb_btn;
    
    @FXML
    private Label lb_name;
    
    @FXML
    private TextField tf_name;
        
    @FXML
    private TextField tf_photoPath;
    
    @FXML
    private Button btn_selectPhotoPath;
    
    
    @FXML
   	private void initialize() {    	
    	//
    	UI_Background_init();
    	UI_TextLanguage_init();
    	UI_Function_Select();
    	
    	tf_name.getStyleClass().add("input-check");
    	tf_photoPath.getStyleClass().add("input-check");
    	
    	//
    	registerAction_applyBtn();
    	registerAction_cancelBtn();
    	registerAction_textFieldChanged();
    	registerAction_selectPhotoPathBtn();
    	
    	loadSystemSettings();    
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_name, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }
      	
	private void registerAction_selectPhotoPathBtn() {
		JavaFxObservable.actionEventsOf(btn_selectPhotoPath)
		.map(ae->{
			DirectoryChooser chooser = new DirectoryChooser();
			chooser.setTitle(I18N.get("setting.system.photo_location")); //#393: 多國語言修正
			File defaultDirectory = new File(this.tf_photoPath.getText());
			if (!defaultDirectory.exists() ||  !defaultDirectory.isDirectory()) {
				defaultDirectory = new File("\\");
			}		
			chooser.setInitialDirectory(defaultDirectory);
			return Optional.ofNullable( chooser.showDialog(UICoordinator.getInstance().getMainStage()) );
		})
		.filter(o->o.isPresent())
		.map(o->o.get())
		.doOnError(ex->logger.error("failed to set the photo location", ex))
		.retry()
		.subscribe(destDir->{
			if (null != destDir) {
				tf_photoPath.setText(destDir.getCanonicalPath());
			}
		});
		
	}

	private void registerAction_textFieldChanged() {
		Observable.merge(
				JavaFxObservable.changesOf(tf_name.textProperty()),
				JavaFxObservable.changesOf(tf_photoPath.textProperty()))		
		.subscribe(change->{
			dataChanged(true);
		});
	}

	private void dataChanged(boolean changed) {		
    	btn_cancel.setDisable(!changed);
    	
		if (changed) {
	    	boolean applyDisable = false;  
	    	if (!validateNonEmptyInput(tf_name)) {
	    		applyDisable = true;    	    	
	    	}
	    	if (!validateNonEmptyInput(tf_photoPath)) {
	    		applyDisable = true;
	    	}
	    	btn_apply.setDisable(applyDisable);			
		} else {
	    	btn_apply.setDisable(true);
		}
	}

    private void loadSystemSettings() {    	    	
    	DeXipherSettings setting = DeXipherSettings.getInstance();
        	
    	String clientName = setting.getDexipher_client_name();
    	tf_name.setText(clientName);
    	
    	String path = setting.getReader_image_location();
    	tf_photoPath.setText(path);
    	
		dataChanged(false);
    	    	
	}

	//
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	//lb_rdpixel.textProperty().bind(I18N.createStringBinding("setting.system.radius_pixels_label"));
    	//lb_alertcount.textProperty().bind(I18N.createStringBinding("setting.system.count_of_low_microdisc_alert_label"));
    	//lb_serverip.textProperty().bind(I18N.createStringBinding("setting.system.server_ip_label"));
    	//lb_calibralert.textProperty().bind(I18N.createStringBinding("setting.system.calibration_expiration_alert_label"));
    	lb_name.textProperty().bind(I18N.createStringBinding("setting.system.name_label"));
    	
    	//cb_mficv.textProperty().bind(I18N.createStringBinding("setting.system.mfi_cv_checkbox"));
    	//cb_mfisv.textProperty().bind(I18N.createStringBinding("setting.system.mfi_sv_checkbox"));
    	
    	//rb_enable.textProperty().bind(I18N.createStringBinding("setting.system.enable_radiobtn"));
    	//rb_disable.textProperty().bind(I18N.createStringBinding("setting.system.disable_radiobtn"));
    	
    	btn_apply.textProperty().bind(I18N.createStringBinding("setting.system.apply_btn"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.system.cancel_btn"));
    	
    	//reportPane.textProperty().bind(I18N.createStringBinding("setting.system.quick_read_report_border"));
    	//systemPane.textProperty().bind(I18N.createStringBinding("setting.system.system_border"));
    	dexipherPane.textProperty().bind(I18N.createStringBinding("setting.system.dexipher_border"));
    	photoPathPane.textProperty().bind(I18N.createStringBinding("setting.system.photo_location"));  //#393: 多國語言修正
    	btn_selectPhotoPath.textProperty().bind(I18N.createStringBinding("common.select"));  //#393: 多國語言修正
    	
    }
    
    //
    private void UI_Function_Select() {
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_SystemSetting_Apply)) {
    		dexipherPane.setDisable(true);
    		hb_btn.setDisable(true);
    	}
    }
    
    //
    private void UI_Background_init() {	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
    } 
    
    //
    private void registerAction_applyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
		.subscribe(ae->{
			DeXipherSettings setting = DeXipherSettings.getInstance();
			
			String clientName = tf_name.getText();
			setting.setDexipher_client_name(clientName);
			
			// fix issue - photo path not save
			String photoPath = tf_photoPath.getText();
			setting.setReader_image_location(photoPath);
			
			setting.save();
			
			// update client name to server
			server.setNickname(setting.getDexipher_client_sn(), setting.getDexipher_client_name()); 

			// reset dirty flag
			dataChanged(false);
		});
    }
    
    private void registerAction_cancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.doOnNext((ae)->{
    		loadSystemSettings();
		})
		.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }

    private boolean validateNumberInput(TextField node) {
    	try {
        	if (node.getText().isEmpty()) {
    			node.pseudoClassStateChanged(errorCss, true);
        		return false;
        	}        	
    		int radius = Integer.valueOf(node.getText());
    		if (radius<=0) {
    			node.pseudoClassStateChanged(errorCss, true);
    			return false;
    		}
    		node.pseudoClassStateChanged(errorCss, false);
    		return true;
    	} catch (Exception ex) {
    		logger.error("incorrect radius input value:{} error:{}", node.getText(), ex.getMessage());
    		node.pseudoClassStateChanged(errorCss, true);    		
    	}
		return false;
    }
    
    private boolean validateNonEmptyInput(TextField node) {
    	String input = node.getText();
    	if (input.isEmpty()) {
			node.pseudoClassStateChanged(errorCss, true);
    		return false;
    	}
		node.pseudoClassStateChanged(errorCss, false);
    	return true;
    			
    }
    
    
}
