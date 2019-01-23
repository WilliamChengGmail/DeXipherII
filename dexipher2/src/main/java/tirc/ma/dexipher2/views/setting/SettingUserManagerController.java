package tirc.ma.dexipher2.views.setting;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.setting.SettingUserManagerEditController.WorkMode;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.User;

public class SettingUserManagerController extends WorkspaceController {
	
	public static String FXML_PATH = "fxml/setting/SettingUserManager.fxml";
	
	private AnchorPane SubPagePane;

	private ObservableList<UserRecord> UserInfoList = FXCollections.observableArrayList();

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Collection<User> user_collect = new ArrayList<User>();
	
	private boolean init = false;

	@FXML
    private AnchorPane ahpane_root;

	@FXML
    private GridPane gd_root;

	@FXML
	private VBox vb_left;
	
	@FXML
	private Separator sep_gap;
	
	@FXML
	private Button btn_reload;

	@FXML
    private Button btn_modify;

	@FXML
    private Button btn_delete;

	@FXML
    private Button btn_clone;

    @FXML
    private Button btn_view;

    @FXML
    private Button btn_create;

    @FXML
    private TableView<UserRecord> tb_data;

    @FXML
    private TableColumn<UserRecord, String> tc_username;

    @FXML
    private TableColumn<UserRecord, String> tc_role;

    @FXML
    private TableColumn<UserRecord, String> tc_enable;

    @FXML
    private TableColumn<UserRecord, String> tc_account;

    @FXML
    private TableColumn<UserRecord, String> tc_permission;

    @FXML
    private TableColumn<UserRecord, String> tc_datagroup;

    @FXML
    private TableColumn<UserRecord, String> tc_createtime;

	private Workspace workspace;

	private Tab ownerTab;

    @FXML
   	private void initialize() {

    	UI_Background_init();
    	UI_Button_init();
    	UI_Table_init();
    	UI_TextLanguage_init();
    	UI_Function_Select();
    }

    //
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_modify.textProperty().bind(I18N.createStringBinding("setting.usermanager.modify_btn"));
    	btn_delete.textProperty().bind(I18N.createStringBinding("setting.usermanager.delete_btn"));
    	btn_clone.textProperty().bind(I18N.createStringBinding("setting.usermanager.clone_btn"));
    	btn_view.textProperty().bind(I18N.createStringBinding("setting.usermanager.view_btn"));
    	btn_create.textProperty().bind(I18N.createStringBinding("setting.usermanager.create_btn"));
    	btn_reload.textProperty().bind(I18N.createStringBinding("common.reload")); //#393: 多國語言修正

    	tc_username.textProperty().bind(I18N.createStringBinding("setting.usermanager.user_name_tablecolumn"));
    	tc_role.textProperty().bind(I18N.createStringBinding("setting.usermanager.role_tablecolumn"));
    	tc_enable.textProperty().bind(I18N.createStringBinding("setting.usermanager.enabled_tablecolumn"));
    	tc_account.textProperty().bind(I18N.createStringBinding("setting.usermanager.account_tablecolumn"));
    	tc_permission.textProperty().bind(I18N.createStringBinding("setting.usermanager.data_permission_tablecolumn"));
    	tc_datagroup.textProperty().bind(I18N.createStringBinding("setting.usermanager.default_data_group_tablecolumn"));
    	tc_createtime.textProperty().bind(I18N.createStringBinding("setting.usermanager.created_time_tablecolumn"));
    }

    private void UI_Function_Select() {
    	List<Node> Grid_Select = new ArrayList<Node>();
    	
    	Grid_Select.add(btn_reload);
    	Grid_Select.add(sep_gap);

    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_UserManager_Create)) {
    		Grid_Select.add(btn_create);
    	}
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_UserManager_Clone)) {
    		Grid_Select.add(btn_clone);
    	}
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_UserManager_Modify)) {
    		Grid_Select.add(btn_modify);
    	}
    	/********************************************************
    	// fix #349 - 8/17CR(#14) - Account Delete功能需要刪除, 使用Account Disable 取代此功能
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_UserManager_Delete)) {
    		Grid_Select.add(btn_delete);
    	}
    	 ********************************************************/
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_UserManager_View)) {
    		Grid_Select.add(btn_view);
    	}

    	// reassign the grid-table
    	if(Grid_Select.size()<7) {
    		vb_left.getChildren().clear();
    		vb_left.getChildren().addAll(Grid_Select);
    	}
    }

    //
    private void UI_Background_init() {

    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);

    	//ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	//ahpane_root.setStyle("-fx-border-color: grey;");
    	//ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    }

    private void UI_Button_init() {

    	double width_ratio = 0.12;
    	double height_ratio = 0.08;
    	double maxHeight = 40;
    	double maxWidth = 100;
    	double minWidth = 100;

    	//
    	btn_reload.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_create.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_clone.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_modify.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_delete.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_view.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	
    	btn_reload.setMaxWidth(maxWidth);
    	btn_create.setMaxWidth(maxWidth);
    	btn_clone.setMaxWidth(maxWidth);
    	btn_modify.setMaxWidth(maxWidth);
    	btn_delete.setMaxWidth(maxWidth);
    	btn_view.setMaxWidth(maxWidth);
    	
    	btn_reload.setMinWidth(minWidth);
    	btn_create.setMinWidth(minWidth);
    	btn_clone.setMinWidth(minWidth);
    	btn_modify.setMinWidth(minWidth);
    	btn_delete.setMinWidth(minWidth);
    	btn_view.setMinWidth(minWidth);

    	btn_reload.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_create.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_clone.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_modify.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_delete.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_view.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	
    	btn_reload.setMaxHeight(maxHeight);
    	btn_create.setMaxHeight(maxHeight);
    	btn_clone.setMaxHeight(maxHeight);
    	btn_modify.setMaxHeight(maxHeight);
    	btn_delete.setMaxHeight(maxHeight);
    	btn_view.setMaxHeight(maxHeight);

    	//
    	registReloadBtn();
    	registCreateBtn();
    	registCloneBtn();
    	registModifyBtn();
    	registDeleteBtn();
    	registViewBtn();
    }

    private void UI_Table_init() {
    	this.tb_data.setPlaceholder(new Label(""));
    	//
    	tb_data.setItems(UserInfoList);

    	//
    	tc_account.setCellValueFactory(cellData -> cellData.getValue().AccountProperty());
    	tc_username.setCellValueFactory(cellData -> cellData.getValue().UserNameProperty());
    	tc_enable.setCellValueFactory(cellData -> cellData.getValue().StatusProperty());
    	tc_role.setCellValueFactory(cellData -> cellData.getValue().RoleProperty());
    	tc_permission.setCellValueFactory(cellData -> cellData.getValue().DataPermissionProperty());
    	tc_datagroup.setCellValueFactory(cellData -> cellData.getValue().DefaultGroupProperty());
    	tc_createtime.setCellValueFactory(cellData -> cellData.getValue().CreateTimeProperty());

    	// update user info
    	//refreshTable();  //delay to load
    	
    	//
    	registTableSelectEvent();
    }

    //
    private void registReloadBtn() {
    	JavaFxObservable.actionEventsOf(btn_reload)
    	.flatMap(ae->{
    		return reloadInfoList();
    	})
    	.subscribe();
    }
    
    private void registCreateBtn() {
    	JavaFxObservable.actionEventsOf(btn_create)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		openSubPage(SettingUserManagerEditController.WorkMode.Create);
		})
		.subscribe();
    }

    private void registCloneBtn() {
    	JavaFxObservable.actionEventsOf(btn_clone)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			//UserClone(tb_data.getSelectionModel().getSelectedItem());
    			openSubPage(SettingUserManagerEditController.WorkMode.Clone);
    		}
		})
		.subscribe();
    }

    private void registModifyBtn() {
    	JavaFxObservable.actionEventsOf(btn_modify)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty())
    			openSubPage(SettingUserManagerEditController.WorkMode.Modify);
		})
		.subscribe();
    }

    private void registDeleteBtn() {
    	JavaFxObservable.actionEventsOf(btn_delete)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			int idx = tb_data.getSelectionModel().getSelectedIndex();
    			server.removeUser(tb_data.getSelectionModel().getSelectedItem().getID());
    			UserInfoList.remove(idx);
    		}
		})
		.subscribe();
    }

    private void registViewBtn() {
    	JavaFxObservable.actionEventsOf(btn_view)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty())
    			openSubPage(SettingUserManagerEditController.WorkMode.View);
		})
		.subscribe();
    }

    private void registTableSelectEvent() {
    	JavaFxObservable.valuesOf(tb_data.getSelectionModel().selectedItemProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(resp->{
    		if(resp.getAccount().equals(server.getLoginUser().getAccount())) 
    			btn_delete.setDisable(true);
    		else
    			btn_delete.setDisable(false);
    		
    		if(resp.getAccount().equals("root")) {
    			btn_modify.setDisable(true);
    			btn_clone.setDisable(true);
    			btn_delete.setDisable(true);
    		}
    		else {
    			btn_modify.setDisable(false);
    			btn_clone.setDisable(false);
    			btn_delete.setDisable(false);
    		}
    	});
    }
    
    //
    private void openSubPage(SettingUserManagerEditController.WorkMode Mode) {
    	try {    		
    		SettingUserManagerEditController controller = SettingUserManagerEditController.create();
    		controller.setParentController(this);
    		controller.setPageMode(Mode);
    		
    		if(Mode==SettingUserManagerEditController.WorkMode.Modify) {
    			UserRecord data = tb_data.getSelectionModel().getSelectedItem();
    			controller.setModifyRecord(data);
    		}
    		else if(Mode==SettingUserManagerEditController.WorkMode.View) {
    			UserRecord data = tb_data.getSelectionModel().getSelectedItem();
    			controller.setInfoView(data);
    		}
    		else if(Mode==SettingUserManagerEditController.WorkMode.Clone) {
    			UserRecord data = tb_data.getSelectionModel().getSelectedItem();
    			controller.setModifyRecord(data);
    		}
    		
    		StringBinding sb = Bindings.createStringBinding(()->"User Edit"); //TODO: I18N
			showChildWindow(sb, controller);
			
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    private void showChildWindow(StringBinding binding, IChildWindowContent content) {
		ChildWindow childWindow = new ChildWindow(UICoordinator.getInstance().getWorkspaceController(UICoordinator.WorkspaceID.SETTINGS));
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.1);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.1);
		UICoordinator.getInstance().getWorkspaceController(UICoordinator.WorkspaceID.SETTINGS).addChildWindow(childWindow);
	}

    private UserRecord addUsertoRecord(User item) {
    	UserRecord record = new UserRecord();

    	record.setID(item.getID());
    	record.setAccount(item.getAccount());
    	record.setUserName(item.getUserName());
    	record.setDefaultGroup(item.getDefaultDataRole());
    	//record.setDataPermission(String.join(",", item.getGrantedDataRoles()));
    	record.setDataPermission(showDataPermission(item.getGrantedDataRoles()));
    	record.setLanguage(item.getLanguage());
    	record.setStatus(item.isEnabled()?"True":"False");
    	record.setCreateTime(item.getCreateTS());
    	record.setRole(server.getRoleforUser(item).getName());

    	return record;
    }

    private void refreshTable() {
    	reloadInfoList().subscribe();
    }
    
    private Observable<UserRecord> reloadInfoList() {
    	return Observable.just(1)
    		.observeOn(Schedulers.io())
    	    .map(ae->{
    	    	UserInfoList.clear();
    			return ae;
    	    })
    		.flatMap(n->Observable.fromIterable(server.getAllUserCollection()))
    		.map(resp->addUsertoRecord(resp))
    		.observeOn(JavaFxScheduler.platform())
    		.doOnNext(record->{
    			UserInfoList.add(record);
    	    });
    }
    
    private String showDataPermission(Set<String> DataRoles) {
    	if(DataRoles.contains("ALLDATA"))
    		return new String("ALLDATA");
    	else
    		return String.join(",", DataRoles);
    }

    private void UserClone(UserRecord select_item) {
    	User clone_user = new User();

    	clone_user.setAccount(select_item.getAccount() + "_" + LocalDateTime.now().toString());
    	clone_user.setUserName(select_item.getUserName() + "_" + LocalDateTime.now().toString());
    	clone_user.setDefaultDataRole(select_item.getDefaultGroup());
    	clone_user.setLanguage(select_item.getLanguage());
    	String[] ss = select_item.getDataPermission().split(",") ;
    	for( String s : ss )
    		clone_user.getGrantedDataRoles().add( s );

		if(select_item.getStatus().equals("True"))
			clone_user.setEnabled(true);
		else
			clone_user.setEnabled(false);

		if(server.createUser(clone_user)) {
			if(!select_item.getRole().isEmpty())
				server.setGrantRoleUser(clone_user, select_item.getRole());
			
			UpdateInfoList(clone_user.getAccount());
		}
		else {
			System.out.println("User Create Failed");
		}
    }

    //
    public void clearChildrenNode(Node page) {
    	ahpane_root.getChildren().remove(page);
    	gd_root.setDisable(false);
    }

    public void UpdateInfoList(String Account) {
    	UserInfoList.add(addUsertoRecord(server.getUserbyAccount(Account)));
    }

    public void ModifySelectedInfo(String Account) {
    	User item = server.getUserbyAccount(Account);

    	tb_data.getSelectionModel().getSelectedItem().setAccount(item.getAccount());
    	tb_data.getSelectionModel().getSelectedItem().setUserName(item.getUserName());
    	tb_data.getSelectionModel().getSelectedItem().setDefaultGroup(item.getDefaultDataRole());
    	//tb_data.getSelectionModel().getSelectedItem().setDataPermission(String.join(",", item.getGrantedDataRoles()));
    	tb_data.getSelectionModel().getSelectedItem().setDataPermission(showDataPermission(item.getGrantedDataRoles()));
    	tb_data.getSelectionModel().getSelectedItem().setLanguage(item.getLanguage());
    	tb_data.getSelectionModel().getSelectedItem().setStatus(item.isEnabled()?"True":"False");
    	tb_data.getSelectionModel().getSelectedItem().setCreateTime(item.getCreateTS());
    	tb_data.getSelectionModel().getSelectedItem().setRole(server.getRoleforUser(item).getName());
    }

	@Override
	public void onSelected() {
		super.onSelected();
		if (!init) {
			this.refreshTable();
			init = true;
		}
	}
	
    
}
