package tirc.ma.dexipher2.views.setting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.ServerSettings;


public class SettingPlexbioController  extends WorkspaceController {

	private static final Logger logger = LoggerFactory.getLogger(SettingPlexbioController.class);

	public static final String FXML_PATH = "fxml/setting/SettingPlexbio.fxml";
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");   
	
	//private ToggleGroup mdKitGroup;
	private ToggleGroup mdSuspendGroup;
	private ToggleGroup ruoSuspendGroup;
	
	@FXML
    private AnchorPane ahpane_root;

    @FXML
    private HBox hb_btn;
    
    @FXML
    private GridPane gd_root;

    @FXML
    private JFXButton btn_cancel;

    @FXML
    private JFXButton btn_apply;

    @FXML
    private TitledPane reminderPane;
    
    @FXML
    private TitledPane mdSuspendPane;
    
    @FXML
    private TitledPane ruoSuspendPane;

    @FXML
    private Label lb_ruomsg;
    
    @FXML
    private Label lb_calibraexpdays;
    
    @FXML
    private Label lb_ruohours;
    
    @FXML
    private Label lb_reminderstartdays;

    @FXML
    private Label lb_mdmsg;

    @FXML
    private Label lb_mdhours;
    
    @FXML
    private TextField tf_calibraexpdays;
    
    @FXML
    private TextField tf_mdsuspendyes;
    
    @FXML
    private TextField tf_ruosuspendyes;
    
    @FXML
    private TextField tf_reminderstartdays;

    @FXML
    private RadioButton rb_ruosuspendno;

    @FXML
    private RadioButton rb_ruosuspendyes;

    @FXML
    private RadioButton rb_mdsuspendno;

    @FXML
    private RadioButton rb_mdsuspendyes;
    
    @FXML
    private Label lb_expir_days;
    
    @FXML
    private Label lb_reminder_days;

    //#364 - v6/v7 coexistence
    @FXML
    private TitledPane beadMixedOptionTitledPane;
    @FXML
    private Label beadMixedOptionDescLabel;
    @FXML
    private RadioButton disableBeadMixedOptionRadioButton;
    @FXML
    private RadioButton enableBeadMixedOptionRadioButton;
    @FXML
    private ToggleGroup beadMixedOptionToggleGroup;


    @FXML
   	private void initialize() {    	
    	
    	UI_Background_init();
    	UI_RadioBtn_init();
    	UI_TextField_init();
    	
    	init_language();
    	
    	//
    	registerAction_applyBtn();
    	registerAction_cancelBtn();
    	registerAction_mdSuspendGroup();
    	registerAction_ruoSuspendGroup();
    	registerAction_beadScanOptionGropu(); //#364 - v6/v7 coexistence
    	registerAction_textFieldChanged();
    	registerAction_radiotextFieldChanged();
    	
    	//
    	//loadSystemSettings(); //由上層呼叫
    }
    
    private void init_language() {
    	ruoSuspendPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.generic_suspend"));
    	mdSuspendPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.md_suspend"));
    	reminderPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.calib_reminder"));
    	beadMixedOptionTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.bead_scan_option"));
    	//#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
    	beadMixedOptionDescLabel.textProperty().bind(I18N.createStringBinding("quickread.bead_mixed_mode"));
    	
    	//#376: "Cancel" Typo
    	btn_apply.textProperty().bind(I18N.createStringBinding("setting.system.apply_btn"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.system.cancel_btn"));
    	
    	//#393: 多國語言修正
    	lb_calibraexpdays.textProperty().bind(I18N.createStringBinding("setting.plexbio.calib_expir_days"));
    	lb_reminderstartdays.textProperty().bind(I18N.createStringBinding("setting.plexbio.calib_reminder_days"));
    	lb_expir_days.textProperty().bind(I18N.createStringBinding("common.days"));
    	lb_reminder_days.textProperty().bind(I18N.createStringBinding("common.days"));
    	//#393: 多國語言修正
    	disableBeadMixedOptionRadioButton.textProperty().bind(I18N.createStringBinding("common.no"));
    	enableBeadMixedOptionRadioButton.textProperty().bind(I18N.createStringBinding("common.yes"));
    	//#393: 多國語言修正
    	lb_mdmsg.textProperty().bind(I18N.createStringBinding("setting.plexbio.suspend_option_desc"));
    	rb_mdsuspendno.textProperty().bind(I18N.createStringBinding("common.no"));
    	rb_mdsuspendyes.textProperty().bind(I18N.createStringBinding("setting.plexbio.suspend_option_yes"));
    	lb_mdhours.textProperty().bind(I18N.createStringBinding("common.hours"));
    	//#393: 多國語言修正
    	lb_ruomsg.textProperty().bind(I18N.createStringBinding("setting.plexbio.suspend_option_desc"));
    	rb_ruosuspendno.textProperty().bind(I18N.createStringBinding("common.no"));
    	rb_ruosuspendyes.textProperty().bind(I18N.createStringBinding("setting.plexbio.suspend_option_yes"));
    	lb_ruohours.textProperty().bind(I18N.createStringBinding("common.hours"));
    	
	}

	//
    private void UI_Background_init() {
    	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
    	
    	//ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    } 
    
    private void UI_RadioBtn_init() {
    	
    	//
    	mdSuspendGroup = new ToggleGroup();
    	rb_mdsuspendno.setToggleGroup(mdSuspendGroup);
    	rb_mdsuspendyes.setToggleGroup(mdSuspendGroup);
    	
    	//
    	ruoSuspendGroup = new ToggleGroup();
    	rb_ruosuspendno.setToggleGroup(ruoSuspendGroup);
    	rb_ruosuspendyes.setToggleGroup(ruoSuspendGroup);
    }
    
    private void UI_TextField_init() {
    	tf_calibraexpdays.getStyleClass().add("input-check");
    	tf_reminderstartdays.getStyleClass().add("input-check");
    	tf_ruosuspendyes.getStyleClass().add("input-check");
    	tf_mdsuspendyes.getStyleClass().add("input-check");
    }
    
    public void loadSystemSettings() {    	
    	
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.map(n->server.getServerSetting())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->logger.error("failed to load plexbio settings", ex))
    	.subscribe(settings->{
	    	    	
	    	// reminder textfield value initial
	    	tf_calibraexpdays.setText(String.valueOf(settings.getCalibrationExpirationDays()));
	    	tf_reminderstartdays.setText(String.valueOf(settings.getReminderStartDays()));
	    	
	    	// MD Suspend
	    	if(settings.isAllowMDSuspend()) {
	    		mdSuspendGroup.selectToggle(rb_mdsuspendyes);
	    	}
	    	else {
	    		mdSuspendGroup.selectToggle(rb_mdsuspendno);
	    	}
    		tf_mdsuspendyes.setText(String.valueOf(settings.getMdExpiredHours()));
	    	
	    	// RUO Suspend
	    	if(settings.isAllowRUOSuspend()) {
	    		ruoSuspendGroup.selectToggle(rb_ruosuspendyes);
	    	}
	    	else {
	    		ruoSuspendGroup.selectToggle(rb_ruosuspendno);
	    	}
    		tf_ruosuspendyes.setText(String.valueOf(settings.getRuoExpiredHours()));
	    	
    		
    		 //#364 - v6/v7 coexistence
    		if (settings.isAllowMixedScan()) {
    			this.beadMixedOptionToggleGroup.selectToggle(enableBeadMixedOptionRadioButton);
    		} else {
    			this.beadMixedOptionToggleGroup.selectToggle(disableBeadMixedOptionRadioButton);
    		}
    		
			dataChanged(false);
    	});
	}

    //
    private void registerAction_applyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
		.subscribe(ae->{
			setSettingstoServer();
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
    
    private void registerAction_mdSuspendGroup() {
    	JavaFxObservable.valuesOf(mdSuspendGroup.selectedToggleProperty())
    	.subscribe(toggle->{
    		if (rb_mdsuspendno.isSelected()) tf_mdsuspendyes.setDisable(true);
    		if (rb_mdsuspendyes.isSelected()) tf_mdsuspendyes.setDisable(false);
			dataChanged(true);
    	});
	}
    
    private void registerAction_ruoSuspendGroup() {
    	JavaFxObservable.valuesOf(ruoSuspendGroup.selectedToggleProperty())
    	.subscribe(toggle->{
    		if (rb_ruosuspendno.isSelected()) tf_ruosuspendyes.setDisable(true);
    		if (rb_ruosuspendyes.isSelected()) tf_ruosuspendyes.setDisable(false);
			dataChanged(true);
    	});
	}
    //#364 - v6/v7 coexistence
    private void registerAction_beadScanOptionGropu() {
    	JavaFxObservable.valuesOf(beadMixedOptionToggleGroup.selectedToggleProperty())
    	.subscribe(toggle->{
			dataChanged(true);
    	});
    }
    
    private void registerAction_textFieldChanged() {
		Observable.merge(
				JavaFxObservable.changesOf(tf_calibraexpdays.textProperty()),
				JavaFxObservable.changesOf(tf_reminderstartdays.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
    
    private void registerAction_radiotextFieldChanged() {
		Observable.merge(
				JavaFxObservable.changesOf(tf_mdsuspendyes.textProperty()),
				JavaFxObservable.changesOf(tf_ruosuspendyes.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
    
    //
    private void dataChanged(Boolean changed) {
    	btn_cancel.setDisable(!changed);
		if (changed) {
	    	boolean applyDisable = false;    	    	
	    	if (!validateNumberInput(tf_calibraexpdays)) applyDisable = true;
	    	if (!validateNumberInput(tf_reminderstartdays)) applyDisable = true;
	    	if (rb_mdsuspendyes.isSelected() && !validateNumberInput(tf_mdsuspendyes)) applyDisable = true;
	    	if (rb_ruosuspendyes.isSelected() && !validateNumberInput(tf_ruosuspendyes)) applyDisable = true;
	    	btn_apply.setDisable(applyDisable);			
		} else {
	    	btn_apply.setDisable(true);
		}
    }
    
    private void setSettingstoServer() {
    	ServerSettings settings = server.getServerSetting();
    	
    	settings.setCalibrationExpirationDays(Integer.valueOf(tf_calibraexpdays.getText()));
    	settings.setReminderStartDays(Integer.valueOf(tf_reminderstartdays.getText()));
    	
    	if(mdSuspendGroup.getSelectedToggle()==rb_mdsuspendyes) {
    		settings.setAllowMDSuspend(true);
    		settings.setMdExpiredHours(Integer.valueOf(tf_mdsuspendyes.getText()));
    	}
    	else
    		settings.setAllowMDSuspend(false);
    	
    	if(ruoSuspendGroup.getSelectedToggle()==rb_ruosuspendyes) {
    		settings.setAllowRUOSuspend(true);
    		settings.setRuoExpiredHours(Integer.valueOf(tf_ruosuspendyes.getText()));
    	}
    	else
    		settings.setAllowRUOSuspend(false);
    	
    	//#364 - v6/v7 coexistence
    	if (enableBeadMixedOptionRadioButton.isSelected()) {
    		settings.setAllowMixedScan(true);
    	} else {
    		settings.setAllowMixedScan(false);
    	}
    	
    	server.setServerSetting(settings);
    	dataChanged(false);	
    }
    
    private boolean validateNonEmptyInput(TextField node) {
    	String input = node.getText();
    	if (input.isEmpty()) {
			node.pseudoClassStateChanged(errorCss, true);
    		return false;
    	}
    	else {
			node.pseudoClassStateChanged(errorCss, false);
	    	return true;
    	}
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

	@Override
	public void onSelected() {
		super.onSelected();
		loadSystemSettings();
	}
}
