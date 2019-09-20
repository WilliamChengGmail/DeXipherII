package tirc.ma.dexipher2.views.setting;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import com.jfoenix.controls.JFXPopup.PopupHPosition;
import com.jfoenix.controls.JFXPopup.PopupVPosition;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;
import tirc.ui.controls.InputHelper;

public class SettingUserManagerEditController implements IChildWindowContent {
	
	private static final Logger logger = LoggerFactory.getLogger(SettingUserManagerEditController.class);
	
	public static String FXML_PATH = "fxml/setting/SettingUserManagerEdit.fxml";
	
	public enum UserEditEvent {
		USER_CREATED,
		USER_UPDATED
	}
	
	public enum WorkMode {
		Create,
		Modify,
		Clone,
		View
	}

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Workspace workspace;
	private ChildWindow owner;
	
	private UserRecord origRecord = null;
	private WorkMode workMode = WorkMode.Create;

    private ToggleGroup tg_permission;
    private ToggleGroup tg_status;
    
    private String fakePW = new String("********");

    @FXML
    private GridPane gd_root;
    
    @FXML
    private Button btn_save;

    @FXML
    private Button btn_cancel;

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
    private TextField tf_name;
    
    @FXML
    private PasswordField tf_pw;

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
    
    //#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    @FXML
    private ComboBox<String> groupComBox;
    
    //#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗    
    @FXML
    private Pane grantedGroupPane;
    @FXML
    private Button selectGroupBtn;    
    @FXML
    private Label grantedGroupsLabel;
    @FXML 
    private VBox groupSelectorPane;
    @FXML 
    private Label groupSelector_allGroupLabel;
    @FXML
    private Label groupSelector_selectedGroupLabel;
    @FXML
    private ListView<String>  groupSelector_allListView;
    @FXML
    private ListView<String>  groupSelector_selectedListView;
    @FXML
    private Button groupSelector_addBtn;
    @FXML
    private Button groupSelector_removeBtn;
    @FXML
    private Button groupSelector_cancelBtn;
    @FXML
    private Button groupSelector_confirmBtn;
    
    private List<Locale> locales;
    private List<String> languages;
    private int langIdx = -1;

    //#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    //#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗    
    private Collection<String> allGroups;
    private List<String> selectedGroups = new ArrayList<>();
    private JFXPopup groupPopup = new JFXPopup();
    
    //#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
    private IntegerProperty dirtyProp = new SimpleIntegerProperty(0);
    private boolean accountConflicted = false;

    @FXML
   	private void initialize() {

    	InputHelper.addInputCheckStyle(tf_account);
    	InputHelper.addInputCheckStyle(tf_name);
    	InputHelper.addInputCheckStyle(tf_pw);
    	InputHelper.addInputCheckStyle(groupComBox.getEditor());

    	UI_ComboBox_init();
    	UI_RBGroup_init();
    	UI_TextLanguage_init();
    	

    	//#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    	//#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗
    	init_groupSelector();
    	allGroups = server.findUsedDataGroups();
    	allGroups.remove(ServerManager.CONST_ALL_DATA_GROUP);
    	groupComBox.getItems().addAll(allGroups);
    	
    	tg_permission.selectToggle(rb_grant);
    	
    }
    
    private void registerActions() {
    	
    	registAccountTF();
    	registNameTF();
    	registerAction_passwordText();

    	registerAction_roleComboBox();
    	registerAction_defaultGroupEditor();
    	registerAction_langComboBox();

    	registerAction_permissionGroup();

    	registerAction_selectGroupBtn();
    	registerAction_groupSelector();
    	
    	registerAction_statusGroup();
    	
    	registSaveBtn();
    	registCancelBtn();
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_name, UICoordinator.normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_account, UICoordinator.normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(groupComBox.getEditor(), UICoordinator.normalTextFeildWordLimitSize);
        
    }
    
    private void setDirty(boolean b) {
    	if (b) {
    		dirtyProp.set(dirtyProp.get()+1);
    	} else {
    		dirtyProp.set(0);
    	}
    }
    
	private void registerAction_langComboBox() {
		JavaFxObservable.valuesOf(this.cb_lang.getSelectionModel().selectedIndexProperty())		
		.subscribe(v->{
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
			setDirty(true);
		});		
	}
	
	private void registerAction_statusGroup() {
    	JavaFxObservable.valuesOf(this.tg_status.selectedToggleProperty())
    	.subscribe(v->{
    	    //#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true);		
    	});	
	}


	private void registerAction_passwordText() {
    	JavaFxObservable.valuesOf(tf_pw.textProperty())
    	.doOnNext(s -> {
    		InputHelper.showInputCheckErrorStyle(tf_pw,s.isEmpty());
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
    	})
		.subscribe();
		
	}

	private void registerAction_defaultGroupEditor() {
	
    	JavaFxObservable.valuesOf(groupComBox.getEditor().textProperty())    	
    	.map(s->s.toUpperCase().replaceAll("[^a-zA-Z0-9_]", ""))
    	.subscribe(s->{
    		groupComBox.getEditor().setText(s);
    		InputHelper.showInputCheckErrorStyle(groupComBox.getEditor(), s.isEmpty());
    	});
    	
    	JavaFxObservable.valuesOf(groupComBox.valueProperty())
    	.subscribe(s->{
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
    	});
	}

	//#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗
    private void registerAction_selectGroupBtn() {
    	JavaFxObservable.actionEventsOf(selectGroupBtn)
    	.subscribe(ae->{
    		groupSelector_allListView.getItems().clear();
    		groupSelector_selectedListView.getItems().clear();
    		    		
    		List<String> unselectedGroups = new ArrayList<>();
    		unselectedGroups.addAll(allGroups);
    		    
    		unselectedGroups.removeAll(selectedGroups);
    		groupSelector_allListView.getItems().addAll(unselectedGroups);    		
			groupSelector_selectedListView.getItems().addAll(selectedGroups);
    		groupPopup.show(selectGroupBtn,PopupVPosition.BOTTOM, PopupHPosition.RIGHT, -30, -15);
    	});
	}
	//#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗
	private void init_groupSelector() {
		((Pane)groupSelectorPane.getParent()).getChildren().remove(groupSelectorPane);
    	groupSelectorPane.setVisible(true);
    	groupPopup.setPopupContent(groupSelectorPane);
	}
	
	//#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗
    private void registerAction_groupSelector() {
    	JavaFxObservable.actionEventsOf(groupSelector_addBtn)
    	.subscribe(ae->{
    		String item = groupSelector_allListView.getSelectionModel().getSelectedItem();
    		if (null != item) {
    			groupSelector_allListView.getItems().remove(item);
    			groupSelector_selectedListView.getItems().add(item);
    		}
    	});
    	
    	JavaFxObservable.actionEventsOf(groupSelector_removeBtn)
    	.subscribe(ae->{
    		String item = groupSelector_selectedListView.getSelectionModel().getSelectedItem();
    		if (null != item) {
    			groupSelector_allListView.getItems().add(item);
    			groupSelector_selectedListView.getItems().remove(item);
    		}
    	});
    	
    	JavaFxObservable.actionEventsOf(groupSelector_cancelBtn)
    	.subscribe(ae->{
    		groupPopup.hide();
    	});

    	JavaFxObservable.actionEventsOf(groupSelector_confirmBtn)
    	.subscribe(ae->{
    		selectedGroups.clear();
    		selectedGroups.addAll(groupSelector_selectedListView.getItems());
    		grantedGroupsLabel.setText(String.join(", ", selectedGroups));
    		groupPopup.hide();
    		
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
    	});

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
    	
    	groupSelector_allGroupLabel.textProperty().bind(I18N.createStringBinding("setting.usereditor.all_group_label"));
    	groupSelector_selectedGroupLabel.textProperty().bind(I18N.createStringBinding("setting.usereditor.selected_group_label"));
    	groupSelector_confirmBtn.textProperty().bind(I18N.createStringBinding("common.confirm"));
    	groupSelector_cancelBtn.textProperty().bind(I18N.createStringBinding("common.cancel"));
    	
    	
    }
    
    private void UI_ComboBox_init() {
    	    	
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

    	//
    	tg_status = new ToggleGroup();
    	rb_enable.setToggleGroup(tg_status);
    	rb_disable.setToggleGroup(tg_status);
    	tg_status.selectToggle(rb_enable);
    }

    
    //
    private void registSaveBtn() {

    	// #558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
    	JavaFxObservable.valuesOf(this.dirtyProp) 
    	.subscribe(dirty->{
    		
    		if (0==dirty.intValue()) {
    			btn_save.setDisable(true);
    		} else {
    			if (tf_account.getText().isEmpty() || 
    				tf_name.getText().isEmpty() ||
        			tf_pw.getText().isEmpty() || 
        			null==groupComBox.getValue() ||
        			groupComBox.getValue().isEmpty() || 
        			this.accountConflicted) {
    				btn_save.setDisable(true);
    			} else {
    				btn_save.setDisable(false);
    			}
    		}
    	});
    	
    	JavaFxObservable.actionEventsOf(btn_save)
    	.doOnNext(e->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	.map(e->checkExistedUser(tf_account.getText()))    	
    	.observeOn(JavaFxScheduler.platform())
    	.filter(bUserExisted->{
    		boolean verified = TFieldEmptyCheck(bUserExisted);
    		if (!verified) UICoordinator.getInstance().hideWaitingMasker();
    		return verified;
    	})
    	.observeOn(Schedulers.io())
    	.doOnNext(i->updateUserData2Server())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(i->{
    		UserEditEvent evt = (WorkMode.Modify==workMode)?UserEditEvent.USER_UPDATED:UserEditEvent.USER_CREATED;
    		owner.sendEvent(evt, tf_account.getText());    		
    	    workspace.removeChildWindow(this);
    	    UICoordinator.getInstance().hideWaitingMasker();
    	})
    	.doOnError(ex->{
    	    UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to create/update user", ex);    		
    	})
    	.retry()
		.subscribe();
    }

    private void registCancelBtn() {

    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		workspace.removeChildWindow(this);
		})
		.subscribe();
    }


    private void registerAction_permissionGroup() {
    	JavaFxObservable.changesOf(tg_permission.selectedToggleProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(tg_permission.getSelectedToggle()==rb_grant) {
    			selectGroupBtn.setDisable(false);
    			grantedGroupsLabel.setDisable(false);
    		}
    		else {
    			selectGroupBtn.setDisable(true);
    			grantedGroupsLabel.setDisable(true);
    		}
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
		})
		.subscribe();
    }

    private void registAccountTF() {

    	//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
    	JavaFxObservable.valuesOf(tf_account.textProperty())
    	.map(s->s.replaceAll(" ", ""))
    	.doOnNext(s -> {
    		tf_account.setText(s);
    		
    		if (s.isEmpty()) {
    			InputHelper.showInputCheckErrorStyle(tf_account,s.isEmpty());
    		} else {		
    			this.accountConflicted = this.checkExistedUser(s);
    			InputHelper.showInputCheckErrorStyle(tf_account, this.accountConflicted);    			
    		}    		
    		
    		setDirty(true);    	
    	})
		.subscribe();

    }

    private void registNameTF() {
    	JavaFxObservable.valuesOf(tf_name.textProperty())
    	.doOnNext(s -> {
    		InputHelper.showInputCheckErrorStyle(tf_name,s.isEmpty());
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
    	})
		.subscribe();
    }

    private void registerAction_roleComboBox() {
    	
    	// event
    	JavaFxObservable.changesOf(cb_role.valueProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(ae->{
    		if(cb_role.getValue().equalsIgnoreCase(ServerManager.CONST_ADMIN_ROLE_NAME)) {
    			// select
    			tg_permission.selectToggle(rb_accessalldata);
    			
    			// disable
    			rb_accessalldata.setDisable(true);
    	    	rb_grant.setDisable(true);
    	    	selectGroupBtn.setDisable(true);
    	    	grantedGroupsLabel.setDisable(true);

    		}
    		else {
    			// disable
    			rb_accessalldata.setDisable(false);
    	    	rb_grant.setDisable(false);
    		}
    		//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1	
    		setDirty(true); 
    	})
    	.subscribe();
    }
    
    //
    private void setRoleBox(Collection<Role> roles) {
    	for(Role r : roles) {
    		cb_role.getItems().add(r.getName());    		
    	}
    	cb_role.setValue(ServerManager.CONST_USER_ROLE_NAME);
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
    
    private boolean checkExistedUser(String account) {
    	//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
    	if (WorkMode.View==workMode) {
    		return false;
    	}
		if(WorkMode.Modify==workMode) {
			if (account.equals(this.origRecord.getAccount())) {
				return false; // ignore
			}
		}
		
		User user = server.findUserbyAccount(account);
		return (null != user);		
		
    }
    
    private boolean TFieldEmptyCheck(boolean bUserExisted) {
    	boolean flag = true;

    	if(tf_account.getText().isEmpty()) {
    		InputHelper.showInputCheckErrorStyle(tf_account, true);
    		flag &= false;
    	}
    	else {
    		if (bUserExisted) {
    			InputHelper.showInputCheckErrorStyle(tf_account, true);
        		flag &= false;
    		} else {
    			InputHelper.showInputCheckErrorStyle(tf_account, false);
        		flag &= true;    			
    		}
    	}

    	if(tf_name.getText().isEmpty()) {
    		InputHelper.showInputCheckErrorStyle(tf_name, true);
    		flag &= false;
    	} else {
    		InputHelper.showInputCheckErrorStyle(tf_name, false);
    		flag &= true;
    	}
    	
    	//#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    	if(groupComBox.getEditor().getText().isEmpty()) {
    		InputHelper.showInputCheckErrorStyle(groupComBox.getEditor(), true);
    		flag &= false;
    	}
    	else {
    		InputHelper.showInputCheckErrorStyle(groupComBox.getEditor(), false);
    		flag &= true;
    	}
    	
    	if(tf_pw.getText().isEmpty()) {
    		InputHelper.showInputCheckErrorStyle(tf_pw, true);
    		flag &= false;
    	}
    	else {
    		InputHelper.showInputCheckErrorStyle(tf_pw, false);
    		flag &= true;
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
    		boolean enabled)
    {

    	if(workMode==WorkMode.Clone)
    		tf_account.setText(Account + "_clone");
    	else
    		tf_account.setText(Account);
    	
    	tf_name.setText(Name);
    	cb_role.setValue(Role);
    	setCbLangValue(Language);
    	
    	//#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    	groupComBox.getSelectionModel().select(DefaultGroup);
    	
    	if(workMode!=WorkMode.Clone) {
    		tf_pw.setText(fakePW);
    	}

    	if(DataPermission.contains(ServerManager.CONST_ALL_DATA_GROUP))
    		tg_permission.selectToggle(rb_accessalldata);
    	else {
    		tg_permission.selectToggle(rb_grant);
    		
    		if (null!=origRecord) {
    			String[] ss = DataPermission.split(",");
    			for (int i=0;i<ss.length; i++) {
    				selectedGroups.add(ss[i].trim());
    			}
    			selectedGroups.remove(ServerManager.CONST_ALL_DATA_GROUP);
        		//selectedGroups.remove(DefaultGroup);
    		}
    		grantedGroupsLabel.setText(String.join(", ", selectedGroups));
    	}
    	
    	//#488 - [CR20190417-2.10.11] 修改 Status 欄位字樣 Enabled置換為Active , Disabled置換為Inactive
    	if (enabled)
    		tg_status.selectToggle(rb_enable);
    	else
    		tg_status.selectToggle(rb_disable);
    }

    private void updateUserData2Server() {
    	    	
        	User item = new User();
        	if (WorkMode.Modify==workMode) {
        		item = server.getUserbyAccount(origRecord.getAccount());
        	}
        	
    		item.setAccount(tf_account.getText());
    		item.setUserName(tf_name.getText());
    		//#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單
    		item.setDefaultDataRole(groupComBox.getValue());    		
    		item.setLanguage(getCbLangValue().toString());
    		if(!tf_pw.getText().equals(fakePW)) {
    			item.setPassword(tf_pw.getText());
    		}
    		
    		if(tg_permission.getSelectedToggle()==rb_accessalldata) {
    			item.getGrantedDataRoles().add(ServerManager.CONST_ALL_DATA_GROUP);
    		} else {
    			//#485 - [CR20190417-2.10.8] 修改 Default Data Group 欄位行為為可編輯之下拉式選單
    			item.getGrantedDataRoles().clear();
    			item.getGrantedDataRoles().addAll(selectedGroups);
    		}

    		if(tg_status.getSelectedToggle()==rb_enable) {
    			item.setEnabled(true);
    		} else {
    			item.setEnabled(false);
    		}
    		
    		if (WorkMode.Modify==workMode) {
    				server.updateUser(item);
        			if(!origRecord.getRole().isEmpty()) {
        				server.revokeRoleforUser(origRecord.getID(), origRecord.getRole());
        			}
        			server.setGrantRoleUser(item, cb_role.getValue());
    		}else {
    				server.createUser(item);
        			server.setGrantRoleUser(item, cb_role.getValue());
    		} 	
    }
        
    private void setModifyRecord(UserRecord modify_record) {
    	origRecord = modify_record;
    	
    	//#482 - [CR20190417-2.10.5] User Manager Tab中置換 Enabled 欄位字樣置換為Status，其中欄位參數由True/False 改為Active/Inactive
    	setDataViewShow(
    			origRecord.getAccount(),
    			origRecord.getUserName(),
    			origRecord.getRole(),
    			origRecord.getDefaultGroup(),
    			origRecord.getLanguage(),
    			origRecord.getDataPermission(),
    			origRecord.isEnabled());
    	    	
    }

    private void setInfoView(UserRecord modify_record) {
    	origRecord = modify_record;
    	
    	//#482 - [CR20190417-2.10.5] User Manager Tab中置換 Enabled 欄位字樣置換為Status，其中欄位參數由True/False 改為Active/Inactive
    	setDataViewShow(
    			origRecord.getAccount(),
    			origRecord.getUserName(),
    			origRecord.getRole(),
    			origRecord.getDefaultGroup(),
    			origRecord.getLanguage(),
    			origRecord.getDataPermission(),
    			origRecord.isEnabled());

    	// Disable Button
    	btn_save.setDisable(true);
    	btn_cancel.setDisable(true);

    	tf_account.setEditable(false);
    	tf_name.setEditable(false);
    	tf_pw.setEditable(false);
    	cb_role.setDisable(true);
    	
    	
    	//#485 - [CR20190417-2.10.8]	修改 Default Data Group 欄位行為為可編輯之下拉式選單 
    	groupComBox.setEditable(false);
    	//groupComBox.getSelectionModel().select(origRecord.getDefaultGroup());
    	groupComBox.setValue(origRecord.getDefaultGroup().toUpperCase());
    	groupComBox.setDisable(true);
    	
    	cb_lang.setDisable(true);
    	
    	//#487 - [CR20190417-2.10.10]	修改 Data Permission欄位中行為, 使用者選擇Choose Data Group(s)後，有一Edit按鍵，觸發後跳出編輯視窗
    	grantedGroupPane.setDisable(true);
    	
    	rb_enable.setDisable(true);
    	rb_disable.setDisable(true);
    }
    
    
	public void setUserRecord(UserRecord data, WorkMode mode) {
		workMode = mode;
		
		switch (mode) {
		case Create:
			//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
			registerActions();
			TFieldEmptyCheck(false);
			setDirty(false); 
			break;
		case Clone:
		case Modify:
			//#558 - 系統中存在二個user (au1, au2)，將au2的account修改成au1後存檔，雖然有出現錯誤，但系統出現二個au1
			registerActions();
			setModifyRecord(data);
			setDirty(false); 
			break;
		case View:
			setInfoView(data);
			break;
		default:
			break;
		}	
		

	}
    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================    
//	@Override
//	public void setWorkspace(Workspace workspace) {
//		this.workspace = workspace;
//	}

	@Override
	public Node getContentNode() {
		return rootPane;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
		this.owner = owner;

	}

	@Override
	public int onWindowRemoved() {
		return 0;
	}
	
	private Pane rootPane;
	
	public static SettingUserManagerEditController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		SettingUserManagerEditController controller = loader.<SettingUserManagerEditController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}


}
