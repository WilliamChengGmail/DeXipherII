package tirc.ma.dexipher2.views.setting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ui.controls.InputHelper;
import tirc.ui.controls.InputHelper.InputMode;


public class SettingPlexbioController  extends WorkspaceController {

	private static final Logger logger = LoggerFactory.getLogger(SettingPlexbioController.class);

	public static final String FXML_PATH = "fxml/setting/SettingPlexbio.fxml";
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();  
	
	private ToggleGroup suspensionGroup;
	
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
    private Label lb_calibraexpdays;
        
    @FXML
    private Label lb_reminderstartdays;

    @FXML
    private TextField tf_calibraexpdays;
    
    @FXML
    private TextField tf_reminderstartdays;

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

    //#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    @FXML
    private TitledPane suspensionTitledPane;
    @FXML
    private Label suspensionMsgLable;
    @FXML
    private RadioButton suspensionNoRadioBtn;
    @FXML
    private RadioButton suspensionYesRadioBtn;
    @FXML
    private HBox mdSuspensionPane;
    @FXML
    private HBox genericSuspensionPane;
    @FXML
    private Label mdAssayLabel;
    @FXML
    private Label genericAssayLabel;
    @FXML
    private TextField mdSuspensionTimeoutTextField;
    @FXML
    private TextField genericSuspensionTimeoutTextField;
    @FXML
    private Label mdSuspensionHourLabel;
    @FXML
    private Label genericSuspensionHourLabel;
    
    //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    @FXML
    private TitledPane radiusTitledPane;
    @FXML
    private Label genericRadiusLabel;
    @FXML
    private Label quantitativeRadiusLabel;
    @FXML
    private Label genericRadiusUnitLabel;
    @FXML
    private Label quantitativeRadiusUnitLabel;
    @FXML
    private TextField genericRadiusTextField;
    @FXML
    private TextField quantitativeRadiusTextField;
    
    //#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
    @FXML
    private TitledPane a1CalibTitledPane;
    @FXML
    private Label a1CalibXMsgLabel;
    @FXML
    private TextField a1CalibXTextField;
    @FXML
    private Label a1CalibXUnitLabel;
    @FXML
    private Label a1CalibYMsgLabel;
    @FXML
    private TextField a1CalibYTextField;
    @FXML
    private Label a1CalibYUnitLabel;
    
    //#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
    @FXML
    private TitledPane repoPathTitledPane;
    @FXML
    private Label repoPathMsgLabel;
    @FXML
    private TextField imgPathTextField;
    
    //#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度
    @FXML
    private TitledPane beadCombTitledPane;
    @FXML
    private Label beadCombMsgLabel;
    @FXML
    private TextField beadCombRateTextField;

    @FXML 
    private Pane optionPane;
    @FXML
    private ScrollPane scrollPane;
    
    @FXML
    private Label a1CalibXUmValue;
    @FXML
    private Label a1CalibYUmValue;

    //#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    @FXML
    private Label lowBeadCountLabel;
    @FXML
    private TextField lowBeadCountTextField;
    
    @FXML
   	private void initialize() {    	
    	
    	UI_Background_init();
    	UI_RadioBtn_init();
    	UI_TextField_init();
    	
    	init_language();
    	
    	//
    	registerAction_applyBtn();
    	registerAction_cancelBtn();
    	registerAction_suspensionGroup();
    	registerAction_beadScanOptionGropu(); //#364 - v6/v7 coexistence
    	registerAction_calibReminderChanged();
    	registerAction_suspensionChanged();
    	 //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    	registerAction_radiusChanged(); 
    	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
    	registerAction_a1CalibChanged();
    	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
    	registerAction_imgPathChanged();
    	//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
    	registerAction_matchRateChanged();
    	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    	registerAction_lowBeadCountChanged();
    	
    	//optionPane.prefWidthProperty().bind(scrollPane.widthProperty().subtract(30));

    }



	private void init_language() {
    	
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

    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    	suspensionTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.assay_suspension"));
    	suspensionMsgLable.textProperty().bind(I18N.createStringBinding("setting.plexbio.suspend_option_desc"));
    	suspensionNoRadioBtn.textProperty().bind(I18N.createStringBinding("common.no"));
    	suspensionYesRadioBtn.textProperty().bind(I18N.createStringBinding("common.yes"));
        mdAssayLabel.textProperty().bind(I18N.createStringBinding("common.intelliplex_assays"));
        genericAssayLabel.textProperty().bind(I18N.createStringBinding("common.generic_assays"));
        mdSuspensionHourLabel.textProperty().bind(I18N.createStringBinding("common.hours"));
        genericSuspensionHourLabel.textProperty().bind(I18N.createStringBinding("common.hours"));
        
        //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
        radiusTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.radius_title"));
        genericRadiusLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.generic_radius"));
        quantitativeRadiusLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.quantitative_radius"));
        genericRadiusUnitLabel.textProperty().bind(I18N.createStringBinding("common.radius_unit"));
        quantitativeRadiusUnitLabel.textProperty().bind(I18N.createStringBinding("common.radius_unit"));
        
        //#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
        a1CalibTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.a1_calib_title"));
        a1CalibXMsgLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.a1_calib_bias_x"));
        a1CalibYMsgLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.a1_calib_bias_y"));
        a1CalibXUnitLabel.textProperty().bind(I18N.createStringBinding("common.steps"));
        a1CalibYUnitLabel.textProperty().bind(I18N.createStringBinding("common.steps"));
        
        //#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
        repoPathTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.server_repo_location_title"));
        repoPathMsgLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.server_repo_location"));
        
        //#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
        beadCombTitledPane.textProperty().bind(I18N.createStringBinding("setting.plexbio.bead_combination_title"));
        beadCombMsgLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.bead_similarity"));
        
        //#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
        lowBeadCountLabel.textProperty().bind(I18N.createStringBinding("setting.plexbio.low_bead_count"));
	}

	//
    private void UI_Background_init() {
    	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
    	
    } 
    
    private void UI_RadioBtn_init() {
    	    	
    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    	suspensionGroup = new ToggleGroup();
    	suspensionNoRadioBtn.setToggleGroup(suspensionGroup);
    	suspensionYesRadioBtn.setToggleGroup(suspensionGroup);
    }
    
    private void UI_TextField_init() {
       	InputHelper.addInputCheckStyle(tf_calibraexpdays);
    	InputHelper.addInputCheckStyle(tf_reminderstartdays);
    	InputHelper.setConstraint(tf_calibraexpdays, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	InputHelper.setConstraint(tf_reminderstartdays, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	    
    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一    	
    	InputHelper.addInputCheckStyle(mdSuspensionTimeoutTextField);
    	InputHelper.addInputCheckStyle(genericSuspensionTimeoutTextField);
    	InputHelper.setConstraint(mdSuspensionTimeoutTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	InputHelper.setConstraint(genericSuspensionTimeoutTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	
    	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    	InputHelper.addInputCheckStyle(genericRadiusTextField);
    	InputHelper.addInputCheckStyle(quantitativeRadiusTextField);    	
    	InputHelper.setConstraint(genericRadiusTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	InputHelper.setConstraint(quantitativeRadiusTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	
    	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
    	InputHelper.addInputCheckStyle(a1CalibXTextField);
    	InputHelper.addInputCheckStyle(a1CalibYTextField);
    	InputHelper.setConstraint(a1CalibXTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	InputHelper.setConstraint(a1CalibYTextField, InputMode.POSITIVE_INTEGER_GT_ZERO, 4);
    	
    	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
    	InputHelper.addInputCheckStyle(imgPathTextField);
    	InputHelper.setConstraint(imgPathTextField, InputMode.FILE_PATH, 250);
    	
    	//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
    	InputHelper.addInputCheckStyle(beadCombRateTextField);
    	InputHelper.setConstraint(beadCombRateTextField, InputMode.POSITIVE_INTEGER_GE_ZERO, 2);
    	
    	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    	InputHelper.addInputCheckStyle(lowBeadCountTextField);
    	InputHelper.setConstraint(lowBeadCountTextField, InputMode.POSITIVE_INTEGER_GE_ZERO, 2);
    	
    	    	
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
	    	
	    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    		mdSuspensionTimeoutTextField.setText(String.valueOf(settings.getMdExpiredHours()));
    		genericSuspensionTimeoutTextField.setText(String.valueOf(settings.getRuoExpiredHours()));	    		

	    	if (settings.isAllowMDSuspend() && settings.isAllowRUOSuspend()) {
	    		suspensionGroup.selectToggle(suspensionYesRadioBtn);
	    	} else {
	    		suspensionGroup.selectToggle(suspensionNoRadioBtn);	    		
	    	}	    	
    		
    		 //#364 - v6/v7 coexistence
    		if (settings.isAllowMixedScan()) {
    			this.beadMixedOptionToggleGroup.selectToggle(enableBeadMixedOptionRadioButton);
    		} else {
    			this.beadMixedOptionToggleGroup.selectToggle(disableBeadMixedOptionRadioButton);
    		}
    		
    		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定    		
    		genericRadiusTextField.setText(String.valueOf(settings.getGenericRadius()));
    		quantitativeRadiusTextField.setText(String.valueOf(settings.getQuantitativeRadius()));    		
    		//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
    		a1CalibXTextField.setText(String.valueOf(settings.getA1CalibOffsetX()));
    		a1CalibYTextField.setText(String.valueOf(settings.getA1CalibOffsetY()));
    		//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
    		imgPathTextField.setText(String.valueOf(settings.getDataLocation()));
    		//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
    		beadCombRateTextField.setText(String.valueOf(settings.getKitEncMatchRate()));
    		//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    		lowBeadCountTextField.setText(String.valueOf(settings.getLowBeadCount()));
    		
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
        
    private void registerAction_suspensionGroup() {
    	JavaFxObservable.valuesOf(suspensionGroup.selectedToggleProperty())
    	.subscribe(toggle->{
    		//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    		mdSuspensionPane.setDisable(suspensionNoRadioBtn.isSelected());
    		genericSuspensionPane.setDisable(suspensionNoRadioBtn.isSelected());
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
    
    private void registerAction_calibReminderChanged() {
		Observable.merge(
				JavaFxObservable.changesOf(tf_calibraexpdays.textProperty()),
				JavaFxObservable.changesOf(tf_reminderstartdays.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
    
    private void registerAction_suspensionChanged() {
		//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    	Observable.merge(
				JavaFxObservable.changesOf(mdSuspensionTimeoutTextField.textProperty()),
				JavaFxObservable.changesOf(genericSuspensionTimeoutTextField.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
    
    //#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定 
    private void registerAction_radiusChanged() {
    	Observable.merge(
				JavaFxObservable.changesOf(genericRadiusTextField.textProperty()),
				JavaFxObservable.changesOf(quantitativeRadiusTextField.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
	private void registerAction_a1CalibChanged() {
    	Observable.merge(
				JavaFxObservable.changesOf(a1CalibXTextField.textProperty()),
				JavaFxObservable.changesOf(a1CalibYTextField.textProperty())
		)		
		.subscribe(change->{
			dataChanged(true);
		});
	}
    
	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
	private void registerAction_imgPathChanged() {
		JavaFxObservable.changesOf(imgPathTextField.textProperty())
		.subscribe(change->{
			dataChanged(true);
		});		
	}
	
    //#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
	private void registerAction_matchRateChanged() {
		JavaFxObservable.changesOf(beadCombRateTextField.textProperty())
		.subscribe(change->{
			dataChanged(true);
		});	
	}
	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
	private void registerAction_lowBeadCountChanged() {
		JavaFxObservable.changesOf(lowBeadCountTextField.textProperty())
		.subscribe(change->{
			dataChanged(true);
		});	
	}
	
    
    private void dataChanged(Boolean changed) {
    	btn_cancel.setDisable(!changed);
    	
		if (changed) {
	    	boolean valid = true;    	    	

	    	valid &= InputHelper.validate(tf_calibraexpdays, 1);
	    	valid &= InputHelper.validate(tf_reminderstartdays, 1);	    		
	    	
	    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
	    	if (suspensionYesRadioBtn.isSelected()) {
	    		valid &= InputHelper.validate(mdSuspensionTimeoutTextField, 1);
	    		valid &= InputHelper.validate(genericSuspensionTimeoutTextField, 1);	    		
	    	}	   
	    	
    		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定 
	    	valid &= InputHelper.validate(genericRadiusTextField, 1);
	    	valid &= InputHelper.validate(quantitativeRadiusTextField, 1);

	    	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
	    	valid &= InputHelper.validate(a1CalibXTextField, 1);
	    	valid &= InputHelper.validate(a1CalibYTextField, 1);
	    		    	
	    	this.a1CalibXUmValue.setText(String.format("(≈ %.4g µm)", step2um(a1CalibXTextField.getText()) ));
	    	this.a1CalibYUmValue.setText(String.format("(≈ %.4g µm)", step2um(a1CalibYTextField.getText()) ));
	    	
	    	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
	    	valid &= InputHelper.validate(imgPathTextField, 1);
	    	
	    	//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
	    	//InputHelper.CustomChecker<Integer> rangeChecker = (rate)-> (rate<0)?false:true;			
	    	valid &= InputHelper.validate(beadCombRateTextField, 1);	    		    	
	    	
	    	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
	    	valid &= InputHelper.validate(lowBeadCountTextField, 1);	    		    	
	    	
	    	
	    	btn_apply.setDisable(!valid);			
		} else {
	    	btn_apply.setDisable(true);
		}
    }
    
    private double step2um(String step) {
    	float um_per_setp = UICoordinator.getInstance().getReaderManager().getMotorUnit().getUm_per_step();
    	double dist = 0;
    	try {
    		double stepValue = Double.valueOf(step);
    		dist = stepValue * um_per_setp;
    	} catch (Exception ex) {  }
    	return dist;
    }
    
    private void setSettingstoServer() {
    	ServerSettings settings = server.getServerSetting();
    	
    	settings.setCalibrationExpirationDays(InputHelper.get(tf_calibraexpdays, Integer.class));
    	settings.setReminderStartDays(InputHelper.get(tf_reminderstartdays, Integer.class));
    	
    	//#503 - [CR20190417-2.10.25] 合併 MD Suspend 和 Generic Suspend欄位合二為一
    	if (suspensionNoRadioBtn.isSelected()) {
    		settings.setAllowMDSuspend(false);
    		settings.setAllowRUOSuspend(false);    		
    	} else {
    		settings.setAllowMDSuspend(true);
    		settings.setAllowRUOSuspend(true);   
    		settings.setMdExpiredHours(InputHelper.get(mdSuspensionTimeoutTextField, Integer.class));
    		settings.setRuoExpiredHours(InputHelper.get(genericSuspensionTimeoutTextField, Integer.class));
    	}
    	
    	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
    	settings.setGenericRadius(InputHelper.get(genericRadiusTextField, Integer.class));
    	settings.setQuantitativeRadius(InputHelper.get(quantitativeRadiusTextField,Integer.class));
    	    	
    	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
    	settings.setA1CalibOffsetX(InputHelper.get(a1CalibXTextField, Integer.class));
    	settings.setA1CalibOffsetY(InputHelper.get(a1CalibYTextField, Integer.class));
    	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
    	settings.setDataLocation(InputHelper.get(imgPathTextField, String.class));
    	//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
    	settings.setKitEncMatchRate(InputHelper.get(beadCombRateTextField, Integer.class));
    	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
    	settings.setLowBeadCount(InputHelper.get(lowBeadCountTextField, Integer.class));
    	
    	//#364 - v6/v7 coexistence
    	if (enableBeadMixedOptionRadioButton.isSelected()) {
    		settings.setAllowMixedScan(true);
    	} else {
    		settings.setAllowMixedScan(false);
    	}
    	
    	server.setServerSetting(settings);
    	dataChanged(false);	
    }
    
	@Override
	public void onSelected() {
		super.onSelected();
		loadSystemSettings();
	}
}
