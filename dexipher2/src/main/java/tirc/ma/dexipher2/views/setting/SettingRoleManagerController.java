package tirc.ma.dexipher2.views.setting;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.Role;
import tirc.tool.rdbasst.ObjectConverter;

public class SettingRoleManagerController extends WorkspaceController {

	public static String FXML_PATH = "fxml/setting/SettingRoleManager.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(SettingRoleManagerController.class);
	
	private ObservableList<RoleRecord> RoleInfoList = FXCollections.observableArrayList();
	private ObservableList<ProgramRecord> ProgramInfoList = FXCollections.observableArrayList();

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private AnchorPane SubPagePane;

	@FXML
    private AnchorPane ahpane_root;

	@FXML
    private GridPane gd_root;

    @FXML
    private GridPane gd_total;

	@FXML
    private Button btn_modify;

	@FXML
    private Button btn_delete;

	@FXML
    private Button btn_create;

	@FXML
    private Button btn_clone;

	@FXML
    private Button btn_apply;

    @FXML
    private TableView<RoleRecord> tb_role;

    @FXML
    private TableColumn<RoleRecord, String> tc_rolename;

    @FXML
    private TableColumn<RoleRecord, String> tc_roledesc;

    @FXML
    private TableColumn<RoleRecord, LocalDateTime> tc_roletime;

    @FXML
    private TableView<ProgramRecord> tb_program;

    @FXML
    private TableColumn<ProgramRecord, String> tc_programname;

    @FXML
    private TableColumn<ProgramRecord, Boolean> tc_programvalue;

    @FXML
    private TableColumn<ProgramRecord, String> tc_funcname;

    @FXML
    private TableColumn<ProgramRecord, String> tc_programdesc;

    @FXML
    private VBox vb_btn;
	private Workspace workspace;
	private Tab ownerTab;
	private boolean init;

    @FXML
    private void initialize() {

    	UI_Background_init();
    	UI_Button_init();
    	UI_RoleTable_init();
    	UI_ProgramTable_init();
    	UI_TextLanguage_init();
    	UI_Function_Select();
    	
    	// remove these buttons to edit role
    	leftControlBlockDisable();

    	//
    	registCreateBtn();
    	registCloneBtn();
    	registModifyBtn();
    	registDeleteBtn();
    	registApplyBtn();
    	registRoleTableSelectEvent();
    }

    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_modify.textProperty().bind(I18N.createStringBinding("setting.rolemanager.modify_btn"));
    	btn_delete.textProperty().bind(I18N.createStringBinding("setting.rolemanager.delete_btn"));
    	btn_create.textProperty().bind(I18N.createStringBinding("setting.rolemanager.create_btn"));
    	btn_clone.textProperty().bind(I18N.createStringBinding("setting.rolemanager.clone_btn"));
    	btn_apply.textProperty().bind(I18N.createStringBinding("setting.rolemanager.apply_btn"));

    	tc_rolename.textProperty().bind(I18N.createStringBinding("setting.rolemanager.role_name_tablecolumn"));
    	tc_roledesc.textProperty().bind(I18N.createStringBinding("setting.rolemanager.role_description_tablecolumn"));
    	tc_roletime.textProperty().bind(I18N.createStringBinding("setting.rolemanager.created_time_tablecolumn"));

    	tc_programname.textProperty().bind(I18N.createStringBinding("setting.rolemanager.program_name_tablecolumn"));
    	tc_programvalue.textProperty().bind(I18N.createStringBinding("setting.rolemanager.value_tablecolumn"));
    	tc_funcname.textProperty().bind(I18N.createStringBinding("setting.rolemanager.function_name_tablecolumn"));
    	tc_programdesc.textProperty().bind(I18N.createStringBinding("setting.rolemanager.program_description_tablecolumn"));
    }

    private void UI_Function_Select() {

    	List<Node> Grid_Select = new ArrayList<Node>();

    	/*
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_RoleManager_Create)) {
    		Grid_Select.add(btn_create);
    	}
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_RoleManager_Clone)) {
    		Grid_Select.add(btn_clone);
    	}
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_RoleManager_Modify)) {
    		Grid_Select.add(btn_modify);
    	}
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_RoleManager_Delete)) {
    		Grid_Select.add(btn_delete);
    	}
    	*/

    	// reassign the grid-table
    	if(Grid_Select.size()<=4) {
    		vb_btn.getChildren().clear();
    		vb_btn.getChildren().addAll(Grid_Select);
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
    	ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    }

    private void UI_Button_init() {

    	double width_ratio = 0.12;
    	double height_ratio = 0.08;
    	double maxHeight = 40;
    	double maxWidth = 100;
    	double minWidth = 100;

    	btn_modify.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_delete.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_create.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_clone.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_apply.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	
    	btn_create.setMaxWidth(maxWidth);
    	btn_clone.setMaxWidth(maxWidth);
    	btn_modify.setMaxWidth(maxWidth);
    	btn_delete.setMaxWidth(maxWidth);
    	btn_apply.setMaxWidth(maxWidth);
    	
    	btn_create.setMinWidth(minWidth);
    	btn_clone.setMinWidth(minWidth);
    	btn_modify.setMinWidth(minWidth);
    	btn_delete.setMinWidth(minWidth);
    	btn_apply.setMinWidth(minWidth);
    	
    	btn_modify.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_delete.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_create.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_clone.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_apply.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	
    	btn_create.setMaxHeight(maxHeight);
    	btn_clone.setMaxHeight(maxHeight);
    	btn_modify.setMaxHeight(maxHeight);
    	btn_delete.setMaxHeight(maxHeight);
    	btn_apply.setMaxHeight(maxHeight);
    }

    private void UI_RoleTable_init() {
    	tb_role.setPlaceholder(new Label(""));
    	//
    	tb_role.setItems(RoleInfoList);

    	//
    	tc_rolename.setCellValueFactory(cellData -> cellData.getValue().RoleNameProperty());
    	tc_roledesc.setCellValueFactory(cellData -> cellData.getValue().DescriptionProperty());
    	tc_roletime.setCellValueFactory(cellData -> cellData.getValue().createdTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_roletime.setCellFactory(tc-> new TableCell<RoleRecord, LocalDateTime>(){
    		@Override
			protected void updateItem(LocalDateTime dateTime, boolean empty) {
				super.updateItem(dateTime, empty);
				if (dateTime == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateTimeFormatter();
					setText(dateTime.format(formatter));
				}
			}  	
    	});
    	//
    	//refreshInfoList(); //delay to load
    	//ProgramListInit(RoleInfoList.get(0).getRoleName());
    }

    private void UI_ProgramTable_init() {
    	tb_program.setPlaceholder(new Label(""));
    	//
    	tb_program.setItems(ProgramInfoList);

    	//mainFunctionProperty
    	//tc_programname.setCellValueFactory(cellData -> cellData.getValue().ProgramNameProperty());
    	tc_programname.setCellValueFactory(cellData -> cellData.getValue().mainFunctionProperty()); //#393: 多國語言修正
    	//tc_funcname.setCellValueFactory(cellData -> cellData.getValue().FunctionNameProperty());
    	tc_funcname.setCellValueFactory(cellData -> cellData.getValue().subFunctionProperty()); //#393: 多國語言修正
    	tc_programdesc.setCellValueFactory(cellData -> cellData.getValue().DescriptionProperty());

    	//
    	tc_programvalue.setCellFactory(CheckBoxTableCell.forTableColumn(tc_programvalue));
    	tc_programvalue.setCellValueFactory(cellData -> cellData.getValue().ValueProperty());
    }

    //
    private void registCreateBtn() {
    	JavaFxObservable.actionEventsOf(btn_create)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		openSubPage(SettingRoleManagerEditController.WorkMode.Create);
		});
    }

    private void registCloneBtn() {
    	JavaFxObservable.actionEventsOf(btn_clone)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tb_role.getSelectionModel().isEmpty()) {
    			RoleClone(tb_role.getSelectionModel().getSelectedItem());
    		}
		});
    }

    private void registModifyBtn() {
    	JavaFxObservable.actionEventsOf(btn_modify)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tb_role.getSelectionModel().isEmpty()) {
    			openSubPage(SettingRoleManagerEditController.WorkMode.Modify);
    		}
		});
    }

    private void registDeleteBtn() {
    	JavaFxObservable.actionEventsOf(btn_delete)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tb_role.getSelectionModel().isEmpty()) {
    			server.removeRolebyID(tb_role.getSelectionModel().getSelectedItem().getID());
    			RoleInfoList.remove(tb_role.getSelectionModel().getSelectedIndex());
    		}
		});
    }

    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tb_role.getSelectionModel().isEmpty()) {
    			updateProgramforRole(tb_role.getSelectionModel().getSelectedItem().getRoleName());
    		}
		});
    }

    private void registRoleTableSelectEvent() {
    	JavaFxObservable.valuesOf(tb_role.getSelectionModel().selectedItemProperty())
    	.doOnNext(item->{
    		btn_apply.setDisable(true);
    		this.ProgramInfoList.clear();
    	})
    	.observeOn(Schedulers.io())
    	.map(item->item.getRoleName())
    	.map(server::getPrivilegebyRoleName)
    	.flatMap(Observable::fromIterable)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(this::addPrivilege2Record)
    	.doOnError(ex->logger.error("failed to update role privilege", ex))
    	.retry()
    	.doOnNext(n->{
    		btn_apply.setDisable(false);
    	})
    	.subscribe();
    	
    	/*
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tb_role.getSelectionModel().isEmpty()) {
    			btn_apply.setDisable(true);
    			ProgramListReflash(tb_role.getSelectionModel().getSelectedItem().getRoleName());
    			btn_apply.setDisable(false);
    		}
		});
		*/
    }

    //
    private void openSubPage(SettingRoleManagerEditController.WorkMode Mode) {
    	try {
    		FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("SettingRoleManagerEdit.fxml");
    		SubPagePane = loader.load();
    		
    		SettingRoleManagerEditController controller = loader.getController();
    		controller.setParentController(this);
    		controller.setPageMode(Mode);
    		
    		if(Mode==SettingRoleManagerEditController.WorkMode.Modify) {
    			RoleRecord data = tb_role.getSelectionModel().getSelectedItem();
    			controller.setModifyRecord(data);
    		}
    		
    		StringBinding sb = Bindings.createStringBinding(()->"Role Edit"); 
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

    private void addRole2Record(Role role) {
    	RoleRecord record = new RoleRecord();

    	record.setRoleName(role.getName());
    	record.setID(role.getID());
    	record.setDescription(role.getDesc());
    	record.setCreatedTime(ObjectConverter.convert(role.getCreateTS(),LocalDateTime.class));

    	RoleInfoList.add(record);
    }

    private void initRoleAndProgramTable() {
    	
    	List<Observable<?>> obTasks = new ArrayList<>();
    	
    	Observable<?> obInitRoleTable = Observable.just(1)
    	.observeOn(Schedulers.io())
    	.map(n->server.getAllRoleCollection())
    	.flatMap(Observable::fromIterable)
    	.doOnNext(this::addRole2Record);
    	
    	
    	Observable<?> obSelectRole = Observable.just(1)
    	.observeOn(Schedulers.io())
    	.filter(n->this.RoleInfoList.size()>0)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(n->this.tb_role.getSelectionModel().select(0));
    	
    	/*
    	Observable.fromIterable(server.getPrivilegebyRoleName(role_name))
    	.subscribeOn(Schedulers.io())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(menu->{
    		addProgramtoRecord(menu);
    	});
    	*/
    	
    	obTasks.add(obInitRoleTable);
    	obTasks.add(obSelectRole);
    	
    	Observable.concat(obTasks)
    	.doOnError(ex->logger.error("failed to init role manager table", ex))
    	.subscribe();

    	
    	/*
    	Collection<Role> roles = server.getAllRoleCollection();
    	for(Role role_item : roles) {
    		addRoletoRecord(role_item);
    	}
    	*/
    }
    /*
    private void initProgramList(String role_name) {
    	Observable.fromIterable(server.getPrivilegebyRoleName(role_name))
    	.subscribeOn(Schedulers.io())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(menu->{
    		addProgramtoRecord(menu);
    	});
    }
    */

    private void RoleClone(RoleRecord record) {
    	Role out_obj = new Role();

    	out_obj.setName(record.getRoleName() + "_" + LocalDateTime.now().toString());

    	Observable.just(server.createRole(out_obj))
    	.observeOn(Schedulers.io())
    	.subscribe(resp->{
    		if(resp) {
    			
    			//
    			Collection<FunctionPrivilege> menus = server.getPrivilegebyRoleName(record.getRoleName());
    			
    			//
    			server.updatePrivilegebyRoleName(out_obj.getName(), menus);
    			
    			//
    			UpdateInfoList(out_obj.getName());
    		}
    	});
    }

    private void addPrivilege2Record(FunctionPrivilege item) {
    	ProgramRecord record = new ProgramRecord();
    	
    	//record.setProgramName(item.getMainMenu().name().replace("M_", ""));
    	//record.setFunctionName(item.getFunction().name().replace("F_", ""));

    	//#393: 多國語言修正
    	//#554 - System中Role Manager表單中”Same As”選項拿掉
    	if (EPrivilege.F_QuickRead_SameAs == item.getFunction()) return;
    	
    	record.setMainPrivilege(item.getMainMenu());
    	record.setSubPrivilege(item.getFunction());
    	record.setDescription("");
    	record.setValue(item.isEnabled());
 	
    	ProgramInfoList.add(record);
    }

/*
    private void updateProgramRecord(FunctionPrivilege item) {
    	Boolean flag = false;

    	for(ProgramRecord record : ProgramInfoList) {
    		if(record.getProgramName().equals(item.getMainMenu().name().replace("M_", ""))
    			&& record.getFunctionName().equals(item.getFunction().name().replace("F_", "")))
    		{
    			record.setValue(item.isEnabled());
    			flag = true;
    			break;
    		}
    	}

    	if(!flag)
    		addProgram2Record(item);
    }
*/
    
    private Observable<FunctionPrivilege> getRolePrivileges(String role_name) {
    	
    	return Observable.fromCallable(()->server.getPrivilegebyRoleName(role_name))
    	.flatMap(Observable::fromIterable);
    	
    	/*
    	Observable.fromIterable(server.getPrivilegebyRoleName(role_name))
    	.subscribeOn(Schedulers.io())
    	.subscribe(menu->{
    		updateProgramRecord(menu);
    	});
    	*/
    }
    
    private void updateProgramforRole(String role_name) {
    	
    	Collection<FunctionPrivilege> menus = new ArrayList<FunctionPrivilege>();
    	
    	Observable.fromIterable(server.getPrivilegebyRoleName(role_name))
    	.observeOn(Schedulers.io())
    	.doOnNext(menu->{
    		for(ProgramRecord record : ProgramInfoList) {
    			//#393: 多國語言修正
    			if ((record.getMainPrivilege()==menu.getMainMenu())
    					&&(record.getSubPrivilege()==menu.getFunction()) ) 
    			{
    				FunctionPrivilege func = new FunctionPrivilege();
    				func.setMainMenu(menu.getMainMenu());
    				func.setSubMenu(menu.getSubMenu());
    				func.setFunction(menu.getFunction());
    				func.setEnabled(record.getValue());
    				
    				menus.add(func);
    	    	}
    	    	
    		}
    	})
    	.doFinally(()->{
    		server.updatePrivilegebyRoleName(role_name, menus);
    	})
    	.subscribe();
    }

    private void leftControlBlockDisable() {
    	ahpane_root.getChildren().remove(gd_root);
    	ahpane_root.getChildren().add(gd_total);
    	
    	AnchorPane.setTopAnchor(gd_total, 30.0);
		AnchorPane.setBottomAnchor(gd_total, 25.0);
    	AnchorPane.setRightAnchor(gd_total, 25.0);
		AnchorPane.setLeftAnchor(gd_total, 25.0);
    }
    
    //
    public void clearChildrenNode(Node page) {
    	ahpane_root.getChildren().remove(page);
    	gd_root.setDisable(false);
    }

    public void UpdateInfoList(String role_name) {
    	Observable.just(server.getRolebyName(role_name))
    	.subscribeOn(Schedulers.io())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(role->{
    		addRole2Record(role);
    	});
    }

    public void ModifySelectedInfo(String role_name) {
    	Observable.just(server.getRolebyName(role_name))
    	.subscribeOn(Schedulers.io())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(role->{
    		tb_role.getSelectionModel().getSelectedItem().setID(role.getID());
        	tb_role.getSelectionModel().getSelectedItem().setRoleName(role.getName());
        	tb_role.getSelectionModel().getSelectedItem().setDescription(role.getDesc());
        	tb_role.getSelectionModel().getSelectedItem().setCreatedTime(ObjectConverter.convert(role.getCreateTS(), LocalDateTime.class));
    	});
    }

	@Override
	public void onSelected() {
		super.onSelected();
		
		if (!init) {
			initRoleAndProgramTable();
			init = true;
		}
		
		tb_program.refresh(); //#393: 多國語言修正
	}
	
}
