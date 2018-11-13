package tirc.ma.dexipher2.views.setting;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.UIModule;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;

public class SettingUserManagerEditController implements IChildWindowContent {
	
	private static final Logger logger = LoggerFactory.getLogger(SettingUserManagerEditController.class);
	
	public static String FXML_PATH = "fxml/setting/SettingUserManagerEdit.fxml";
	
	public enum WorkMode {
		Create,
		Modify,
		Clone,
		View
	}

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Workspace workspace;

	private SettingUserManagerController ParentController;
	private UserRecord ModifyRecord = null;
	private WorkMode editWorkMode = WorkMode.Create;

	private ObservableList<String> Role_list = FXCollections.observableArrayList();
    private ObservableList<String> Lang_list = FXCollections.observableArrayList();

    private ToggleGroup tg_permission;
    private ToggleGroup tg_status;
    
    private String fakePW = new String("********");
    private String dataPermissionKeyWord = new String("ALLDATA");

    @FXML
    private AnchorPane ahpane_root;

    @FXML
    private GridPane gd_root;
    
    @FXML
    private Button btn_save;

    @FXML
    private Button btn_cancel;

    @FXML
    private Button btn_exit;

    @FXML
    private RadioButton rb_grant;

    @FXML
    private RadioButton rb_accessalldata;

    @FXML
    private RadioButton rb_enable;

    @FXML
    private RadioButton rb_disable;

    @FXML
    private TextField tf_account;

    @FXML
    private TextField tf_group;

    @FXML
    private TextField tf_name;
    
    @FXML
    private PasswordField tf_pw;

    @FXML
    private TextField tf_datapermission;

    @FXML
    private ComboBox<String> cb_lang;

    @FXML
    private ComboBox<String> cb_role;

    @FXML
    private Label lb_datagroup;

    @FXML
    private Label lb_language;

    @FXML
    private Label lb_role;

    @FXML
    private Label lb_permission;

    @FXML
    private Label lb_status;

    @FXML
    private Label lb_account;

    @FXML
    private Label lb_name;
    
    @FXML
    private Label lb_password;

    private List<Locale> locales;
    private List<String> languages;
    private int langIdx = -1;


    @FXML
   	private void initialize() {

    	//UI_Background_init();
    	UI_TextField_init();
    	UI_ComboBox_init();
    	UI_RBGroup_init();
    	UI_Button_init();
    	UI_TextLanguage_init();

    	//
    	registSaveBtn();
    	registCancelBtn();
    	//registExitBtn();
    	registPermissionGroupEvent();

    	registComboBoxRole();
    	registAccountTF();
    	registNameTF();

    	//
    	//DemoDataShow();
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_name, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_group, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_account, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_datapermission, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }

    //
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	lb_datagroup.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.default_data_group_label"));
    	lb_language.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.default_language_label"));
    	lb_role.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.role_label"));
    	lb_permission.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.data_permission_label"));
    	lb_status.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.status_label"));
    	lb_account.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.account_label"));
    	lb_name.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.name_label"));
    	lb_password.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.password_label"));

    	rb_enable.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.enabled_radiobtn"));
    	rb_disable.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.disabled_radiobtn"));

    	rb_accessalldata.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.access_all_data_radiobtn"));
    	rb_grant.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.grant_the_specified_data_group_radiobtn"));

    	btn_save.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.save_btn"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.usermanager.edit.cancel_btn"));
    }

    //
    /*
    private void UI_Background_init() {

    	AnchorPane.setRightAnchor(ahpane_root, 150.0);
		AnchorPane.setLeftAnchor(ahpane_root, 150.0);
		AnchorPane.setTopAnchor(ahpane_root, 10.0);
		AnchorPane.setBottomAnchor(ahpane_root, 30.0);

    	ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	ahpane_root.setStyle(UIModule.SubPageBackground_StyleSetting());
		ahpane_root.setEffect(UIModule.SubPageBackground_ShadowEffectSetting());
    }
    */

    private void UI_TextField_init() {

    	double width_ratio = 0.4;
    	double height_ratio = 0.07;
    	double maxHeight = 30;
    	
    	AnchorPane.setRightAnchor(gd_root, 60.0);
		AnchorPane.setLeftAnchor(gd_root, 60.0);
		AnchorPane.setTopAnchor(gd_root, 40.0);

		JavaFxObservable.valuesOf(ahpane_root.heightProperty())
		.subscribe(v->{
			
			double ratio = 0.25;
			double gridHeight = ahpane_root.getHeight()*(1-ratio);
			double gridBottomGap = ahpane_root.getHeight()*ratio;
			
			if(gridHeight>450) {
				gridBottomGap = ahpane_root.getHeight() - 450;
			}

			AnchorPane.setBottomAnchor(gd_root, gridBottomGap);
		});

    	tf_account.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	tf_account.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	tf_pw.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	tf_pw.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	tf_group.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	tf_group.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	tf_name.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	tf_name.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	tf_datapermission.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	tf_datapermission.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	
    	tf_account.setMaxHeight(maxHeight);
    	tf_pw.setMaxHeight(maxHeight);
    	tf_group.setMaxHeight(maxHeight);
    	tf_name.setMaxHeight(maxHeight);
    	tf_datapermission.setMaxHeight(maxHeight);
    }

    private void UI_ComboBox_init() {

    	double width_ratio = 0.3;
    	double height_ratio = 0.07;
    	double maxHeight = 30;

    	cb_role.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	cb_role.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	cb_lang.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	cb_lang.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	
    	cb_role.setMaxHeight(maxHeight);
    	cb_lang.setMaxHeight(maxHeight);

    	// initial the Role Box
    	setRoleBox(server.getAllRoleCollection());    	
    	setLangBox();
    }

    private void UI_RBGroup_init() {

    	//
    	tg_permission = new ToggleGroup();
    	rb_accessalldata.setToggleGroup(tg_permission);
    	rb_grant.setToggleGroup(tg_permission);
    	tg_permission.selectToggle(rb_accessalldata);
    	tf_datapermission.setDisable(true);

    	//
    	tg_status = new ToggleGroup();
    	rb_enable.setToggleGroup(tg_status);
    	rb_disable.setToggleGroup(tg_status);
    	tg_status.selectToggle(rb_enable);
    }

    private void UI_Button_init() {

    	double width_ratio = 0.15;
    	double height_ratio = 0.08;
    	double maxHeight = 40;
    	double maxWidth = 125;

    	btn_save.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_save.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_cancel.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_cancel.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	
    	btn_save.setMaxHeight(maxHeight);
    	btn_cancel.setMaxHeight(maxHeight);
    	btn_save.setMaxWidth(maxWidth);
    	btn_cancel.setMaxWidth(maxWidth);

    	// Cancel Button Setting
    	//btn_exit.setStyle(UIModule.SubPageExitButton_StyleSetting());
    	ahpane_root.getChildren().remove(btn_exit);
    }

    //
    private void registSaveBtn() {
    	JavaFxObservable.actionEventsOf(btn_save)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if((editWorkMode==WorkMode.Create) || (editWorkMode==WorkMode.Clone)) {
    			String account_name = ServerCreateUser();
    			if(account_name!=null) {
    				ParentController.UpdateInfoList(account_name);
    	    		//ParentController.clearChildrenNode(ahpane_root);
    	    		workspace.removeChildWindow(this);
    			}
    		}
    		else if(editWorkMode==WorkMode.Modify) {
    			String account_name = ServerModifyUser();
    			if(account_name!=null) {
    				ParentController.ModifySelectedInfo(account_name);
    	    		//ParentController.clearChildrenNode(ahpane_root);
    	    		workspace.removeChildWindow(this);
    			}
    		}
		})
		.subscribe();
    }

    private void registCancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{

    		//
    		//ParentController.clearChildrenNode(ahpane_root);
    		workspace.removeChildWindow(this);
		})
		.subscribe();
    }
    /*
    private void registExitBtn() {
    	JavaFxObservable.actionEventsOf(btn_exit)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{

    		//
    		//ParentController.clearChildrenNode(ahpane_root);
    		workspace.removeChildWindow(this);
		})
		.subscribe();
    }
    */

    private void registPermissionGroupEvent() {
    	JavaFxObservable.changesOf(tg_permission.selectedToggleProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(tg_permission.getSelectedToggle()==rb_grant) {
    			System.out.println("rb_grant trigger on");
    			tf_datapermission.setDisable(false);
    		}
    		else {
    			System.out.println("rb_grant trigger off");
    			tf_datapermission.setDisable(true);
    			tf_datapermission.clear();
    		}
		})
		.subscribe();
    }

    private void registAccountTF() {
    	JavaFxObservable.changesOf(tf_account.textProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(resp -> {
    		if(tf_account.getText().isEmpty()) {
    			tf_account.setStyle("-fx-control-inner-background: lightcoral;");
    		}
    		else {
    			tf_account.setStyle("-fx-control-inner-background: white;");
    		}
    	})
		.subscribe();
    }

    private void registNameTF() {
    	JavaFxObservable.changesOf(tf_name.textProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(resp -> {
    		if(tf_name.getText().isEmpty()) {
    			tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    		}
    		else {
    			tf_name.setStyle("-fx-control-inner-background: white;");
    		}
    	})
		.subscribe();
    }

    private void registComboBoxRole() {
    	
    	// initial
    	if(cb_role.getValue().toLowerCase().equals("admin")) {
			
			// select
			tg_permission.selectToggle(rb_accessalldata);
			
			// disable
			rb_accessalldata.setDisable(true);
	    	rb_grant.setDisable(true);
	    	tf_datapermission.setDisable(true);
		}
		else {
			// disable
			rb_accessalldata.setDisable(false);
	    	rb_grant.setDisable(false);
		}
    	
    	// event
    	JavaFxObservable.changesOf(cb_role.valueProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(ae->{
    		if(cb_role.getValue().toLowerCase().equals("admin")) {
    			
    			// select
    			tg_permission.selectToggle(rb_accessalldata);
    			
    			// disable
    			rb_accessalldata.setDisable(true);
    	    	rb_grant.setDisable(true);
    	    	tf_datapermission.setDisable(true);
    		}
    		else {
    			// disable
    			rb_accessalldata.setDisable(false);
    	    	rb_grant.setDisable(false);
    		}
    	})
    	.subscribe();
    }
    
    //
    private void setRoleBox(Collection<Role> tmp_list) {
    	for(Role item : tmp_list)
    		Role_list.add(item.getName());

    	cb_role.setItems(Role_list);
    	cb_role.setValue(Role_list.get(0));
    }
    
    private void setLangBox() {
    	locales = I18N.getSupportedLocales();
    	languages = new ArrayList<>();
    	
    	locales.forEach(locale->{
    		languages.add(I18N.getDisplayLaguage(locale));
    	});
    	
    	cb_lang.getItems().clear();
    	cb_lang.getItems().addAll(languages);
    	if (cb_lang.getItems().size()>0) cb_lang.getSelectionModel().select(0);
    }
    
    private Locale getCbLangValue() {
    	int idx = cb_lang.getSelectionModel().getSelectedIndex();
    	if (idx>=0 && idx<locales.size()) {
    		return locales.get(idx);
    	} else {
    		return Locale.ENGLISH;
    	}

    }
    private void setCbLangValue(String lang) {
	    	
    	logger.debug("user language setting:{}", lang);
    	langIdx = getLangIndex(lang);
    	if (langIdx<0) {
    		logger.debug("cannot get user setting, set to english");
    		langIdx = getLangIndex(Locale.ENGLISH);
    	}
		logger.debug("language index:{}", langIdx);
    	cb_lang.getSelectionModel().select(langIdx);  	
    }
    
	private int getLangIndex(Locale locale) {
    	return getLangIndex(locale.toString());
    }
    
    private int getLangIndex(String lang) {
    	if (null != lang) {
	    	for (int i=0; i<locales.size(); i++) {
	    		if (0==locales.get(i).toString().compareTo(lang)) return i;
	    	}
    	}
    	return -1;
    }
    
    private Boolean TFieldEmptyCheck() {
    	Boolean flag = true;

    	if(tf_account.getText().isEmpty()) {
    		tf_account.setStyle("-fx-control-inner-background: lightcoral;");
    		flag &= false;
    	}
    	else {
    		if(editWorkMode!=WorkMode.Modify) {
	    		if(server.findUserbyAccount(tf_account.getText())==null) {
	    			tf_account.setStyle("-fx-control-inner-background: white;");
	        		flag &= true;
	    		}
	    		else {
	    			tf_account.setStyle("-fx-control-inner-background: lightcoral;");
	        		flag &= false;
	    		}
    		}
    		else {
    			tf_account.setStyle("-fx-control-inner-background: white;");
        		flag &= true;
    		}
    	}

    	if(tf_name.getText().isEmpty()) {
    		tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    		flag &= false;
    	}
    	else {
    		tf_name.setStyle("-fx-control-inner-background: white;");
    		flag &= true;
    	}

    	if(tf_group.getText().isEmpty()) {
    		tf_group.setStyle("-fx-control-inner-background: lightcoral;");
    		flag &= false;
    	}
    	else {
    		tf_group.setStyle("-fx-control-inner-background: white;");
    		flag &= true;
    	}
    	
    	if(tf_pw.getText().isEmpty()) {
    		tf_pw.setStyle("-fx-control-inner-background: lightcoral;");
    		flag &= false;
    	}
    	else {
    		tf_pw.setStyle("-fx-control-inner-background: white;");
    		flag &= true;
    	}
    	
    	if(tg_permission.getSelectedToggle()==rb_grant) {
    		if(tf_datapermission.getText().isEmpty()) {
    			tf_datapermission.setStyle("-fx-control-inner-background: lightcoral;");
        		flag &= false;
    		}
    		else {
    			tf_datapermission.setStyle("-fx-control-inner-background: white;");
        		flag &= true;
    		}
    	}

    	return flag;
    }

    private void setDataViewShow(
    		String Account,
    		String Name,
    		String Role,
    		String DefaultGroup,
    		String Language,
    		String DataPermission,
    		String Status)
    {

    	if(editWorkMode==WorkMode.Clone)
    		tf_account.setText(Account + "_clone");
    	else
    		tf_account.setText(Account);
    	
    	tf_name.setText(Name);
    	cb_role.setValue(Role);
    	setCbLangValue(Language);
    	//cb_lang.setValue(Language);
    	tf_group.setText(DefaultGroup);
    	
    	if(editWorkMode!=WorkMode.Clone) {
    		tf_pw.setText(fakePW);
    	}

    	if(DataPermission.contains(dataPermissionKeyWord))
    		tg_permission.selectToggle(rb_accessalldata);
    	else {
    		tg_permission.selectToggle(rb_grant);
    		tf_datapermission.setDisable(false);
    		tf_datapermission.setText(DataPermission);
    	}

    	if(Status.equals("True"))
    		tg_status.selectToggle(rb_enable);
    	else
    		tg_status.selectToggle(rb_disable);
    }

    private String ServerCreateUser() {
    	User item = new User();

    	if(TFieldEmptyCheck()) {

    		item.setAccount(tf_account.getText());
    		item.setUserName(tf_name.getText());
    		item.setDefaultDataRole(tf_group.getText());
    		item.setLanguage(getCbLangValue().toString()); //cb_lang.getValue());
    		item.setPassword(tf_pw.getText());

    		if(tg_permission.getSelectedToggle()==rb_accessalldata) {
    			item.getGrantedDataRoles().add("ALLDATA");
    		} else {
    			String[] ss = tf_datapermission.getText().replaceAll(" ", "").split(",");
    			for( String s : ss )
    				item.getGrantedDataRoles().add(s);
    		}

    		if(tg_status.getSelectedToggle()==rb_enable)
    			item.setEnabled(true);
    		else
    			item.setEnabled(false);

    		if(server.createUser(item)) {
    			server.setGrantRoleUser(item, cb_role.getValue());
    			tf_account.setStyle("-fx-control-inner-background: white;");
    			tf_name.setStyle("-fx-control-inner-background: white;");
    			return tf_account.getText();
    		}
    		else {
    			System.out.println("User Create Failed");
    			tf_account.setStyle("-fx-control-inner-background: lightcoral;");
    			tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    			return null;
    		}
    	}
    	else
    		return null;
    }

    private String ServerModifyUser() {
    	User item = server.getUserbyAccount(ModifyRecord.getAccount());

    	if(TFieldEmptyCheck()) {

    		item.setID(ModifyRecord.getID());
    		item.setAccount(tf_account.getText());
    		item.setUserName(tf_name.getText());
    		item.setDefaultDataRole(tf_group.getText());
    		item.setLanguage(getCbLangValue().toString());//cb_lang.getValue());
    		if(!tf_pw.getText().equals(fakePW))
    			item.setPassword(tf_pw.getText());
    		
    		if(tg_permission.getSelectedToggle()==rb_accessalldata) {
    			item.getGrantedDataRoles().add("ALLDATA");
    		} else {
    			String[] ss = tf_datapermission.getText().replaceAll(" ", "").split(",");
    			item.getGrantedDataRoles().clear();
    			for( String s : ss )
    				item.getGrantedDataRoles().add(s);
    		}

    		if(tg_status.getSelectedToggle()==rb_enable)
    			item.setEnabled(true);
    		else
    			item.setEnabled(false);

    		if(server.updateUser(item)) {
    			if(!ModifyRecord.getRole().isEmpty())
    				server.revokeRoleforUser(ModifyRecord.getID(), ModifyRecord.getRole());
    			server.setGrantRoleUser(item, cb_role.getValue());
    			return tf_account.getText();
    		}
    		else {
    			System.out.println("User Create Failed");
    			return null;
    		}
    	}
    	else
    		return null;
    }

    //
    public void setParentController(SettingUserManagerController parentCtrl) {
    	ParentController = parentCtrl;
    }

    public void setPageMode(WorkMode edit) {
    	editWorkMode = edit;
    }

    public void setModifyRecord(UserRecord modify_record) {
    	ModifyRecord = modify_record;
    	
    	setDataViewShow(
    			ModifyRecord.getAccount(),
    			ModifyRecord.getUserName(),
    			ModifyRecord.getRole(),
    			ModifyRecord.getDefaultGroup(),
    			ModifyRecord.getLanguage(),
    			ModifyRecord.getDataPermission(),
    			ModifyRecord.getStatus());
    }

    public void setInfoView(UserRecord modify_record) {
    	ModifyRecord = modify_record;
    	setDataViewShow(
    			ModifyRecord.getAccount(),
    			ModifyRecord.getUserName(),
    			ModifyRecord.getRole(),
    			ModifyRecord.getDefaultGroup(),
    			ModifyRecord.getLanguage(),
    			ModifyRecord.getDataPermission(),
    			ModifyRecord.getStatus());

    	// Disable Button
    	btn_save.setDisable(true);
    	btn_cancel.setDisable(true);

    	//
    	tf_account.setEditable(false);
    	tf_name.setEditable(false);
    	tf_pw.setEditable(false);
    	cb_role.setDisable(true);
    	tf_group.setEditable(false);
    	cb_lang.setDisable(true);
    	rb_accessalldata.setDisable(true);
    	rb_grant.setDisable(true);
    	tf_datapermission.setEditable(false);
    	rb_enable.setDisable(true);
    	rb_disable.setDisable(true);

    }

    //
    /*
    private void DemoDataShow() {
    	String[] langlist = new String[]{"ENG", "CHT", "JPN"};

    	setLangBox(langlist);
    }
    */

    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================	
	@Override
	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
	}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int onWindowRemoved() {
		// TODO Auto-generated method stub
		return 0;
	}
	
	public static SettingUserManagerEditController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		SettingUserManagerEditController controller = loader.<SettingUserManagerEditController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
