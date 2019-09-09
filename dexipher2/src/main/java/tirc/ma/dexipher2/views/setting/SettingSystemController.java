package tirc.ma.dexipher2.views.setting;

import java.io.File;
import java.util.Optional;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	@FXML
	private AnchorPane ahpane_root;
	
	    
    @FXML
    private TitledPane dexipherPane;
    
    @FXML
    private TitledPane photoPathPane;
    
    @FXML
    private Button btn_apply;
    
    @FXML
    private Button btn_cancel;
        
    @FXML
    private HBox btnPanel;
    
    @FXML
    private Label lb_name;
    
    @FXML
    private TextField tf_name;
        
    @FXML
    private TextField tf_photoPath;
    
    @FXML
    private Button btn_selectPhotoPath;
        
    @FXML
    private Label wellDirLabel;

    @FXML
    private ToggleGroup wellDirGroup;

    @FXML
    private RadioButton verticalRadioBtn;

    @FXML
    private RadioButton horizontalRadioBtn;

    @FXML
    private Label colModeLabel;

    @FXML
    private ToggleGroup colSettingGroup;

    @FXML
    private RadioButton allColRadioBtn;

    @FXML
    private RadioButton compactColRadioBtn;
    
    @FXML
    private CheckBox deleteImgChkBox;

    @FXML
    private Button clearImgBtn;
    
    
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
    	registerAction_inputChanged();
    	registerAction_selectPhotoPathBtn();
    	registerAction_clearImgBtn();
    	
    	loadSystemSettings();    
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_name, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }
      	
	private void registerAction_clearImgBtn() {
		JavaFxObservable.valuesOf(UICoordinator.getInstance().readerOccupiedProperty())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(bInExperiment->{
			clearImgBtn.setDisable(bInExperiment);
		});
		
		JavaFxObservable.actionEventsOf(clearImgBtn)
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io())
		.doOnNext(ae->{
			try {
				DeXipherSettings setting = DeXipherSettings.getInstance();
				String path = setting.getReader_image_location();
				FileUtils.deleteDirectory(new File(path));
			} catch (Exception ex) {
				logger.error("failed to clear image location", ex);
			}			
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(ae->UICoordinator.getInstance().hideWaitingMasker())  
		.subscribe();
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

	private void registerAction_inputChanged() {
		
		//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
		//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位
		Observable[] changeList = {
			JavaFxObservable.changesOf(tf_name.textProperty()),
			JavaFxObservable.changesOf(tf_photoPath.textProperty()),			
			JavaFxObservable.changesOf(wellDirGroup.selectedToggleProperty()),
			JavaFxObservable.changesOf(colSettingGroup.selectedToggleProperty()),
			JavaFxObservable.changesOf(deleteImgChkBox.selectedProperty())	
		};
				
		Observable.mergeArray(changeList)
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
    	
		//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
		//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位
    	int wellDir = setting.getDexipher_default_well_direction();
    	this.wellDirGroup.selectToggle((0==wellDir)?verticalRadioBtn:horizontalRadioBtn);
    	
    	boolean bDeleteImg = setting.getDexipher_delete_image_after_uploading();
    	deleteImgChkBox.setSelected(bDeleteImg);
    	    	
    	boolean bShowAllColumns = setting.getDexipher_show_all_sample_columns();
    	colSettingGroup.selectToggle(bShowAllColumns?allColRadioBtn:compactColRadioBtn);
    	
		dataChanged(false);

	}

	//
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	lb_name.textProperty().bind(I18N.createStringBinding("setting.system.name_label"));
    	
    	btn_apply.textProperty().bind(I18N.createStringBinding("setting.system.apply_btn"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.system.cancel_btn"));
    	
    	dexipherPane.textProperty().bind(I18N.createStringBinding("setting.system.dexipher_border"));
    	photoPathPane.textProperty().bind(I18N.createStringBinding("setting.system.photo_location"));  //#393: 多國語言修正
    	btn_selectPhotoPath.textProperty().bind(I18N.createStringBinding("common.select"));  //#393: 多國語言修正
    	
    	
		//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
		//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位
    	wellDirLabel.textProperty().bind(I18N.createStringBinding("setting.system.well_dir_label"));
        verticalRadioBtn.textProperty().bind(I18N.createStringBinding("setting.system.vertical_option"));
        horizontalRadioBtn.textProperty().bind(I18N.createStringBinding("setting.system.horizontal_option"));
        colModeLabel.textProperty().bind(I18N.createStringBinding("setting.system.col_mode_label"));
        allColRadioBtn.textProperty().bind(I18N.createStringBinding("setting.system.all_col_option"));
        compactColRadioBtn.textProperty().bind(I18N.createStringBinding("setting.system.compact_col_option"));        
        deleteImgChkBox.textProperty().bind(I18N.createStringBinding("setting.system.delete_image"));
        clearImgBtn.textProperty().bind(I18N.createStringBinding("setting.system.clear_image_btn"));
    	
    }
    
    //
    private void UI_Function_Select() {
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_SystemSetting_Apply)) {
    		dexipherPane.setDisable(true);
    		btnPanel.setDisable(true);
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
			
			//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
			//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位			
	    	setting.setDexipher_default_well_direction(verticalRadioBtn.isSelected()?0:1);	    	
	    	setting.setDexipher_delete_image_after_uploading(deleteImgChkBox.isSelected());
	    	setting.setDexipher_show_all_sample_columns(allColRadioBtn.isSelected());			
			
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
