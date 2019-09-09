package tirc.ma.dexipher2.views;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.subjects.PublishSubject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import tirc.authority.DataObject;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.UIModule;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.User;

public class ObjectPermissionController implements IChildWindowContent {

	public static String FXML_PATH = "fxml/ObjectPermission.fxml";

	private static final Logger logger = LoggerFactory.getLogger(ObjectPermissionController.class);
	
	static public enum Type {
		Raw_Assay,
		Assay,
		Protocol
	}

	
	private Boolean Assaychild_AssignFlag = false;
	//private WorkspaceController Parent_Controller;
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Workspace workspace;
	
	private ObservableList<String> permissionList = FXCollections.observableArrayList();
	private ObservableList<String> ownerList = FXCollections.observableArrayList();
	
	private String Object_Name = new String();
	private String Object_ID = new String();
	private Type Object_Type;
	private DataObject ObjectItem;

	private Collection<String> groupMembers = new ArrayList<String>();
	
    private PublishSubject<DataObject> applySubject = PublishSubject.create(); 

	
	@FXML
    private AnchorPane ahpane_root;
	
	@FXML
    private GridPane gd_root;

    @FXML
    private Label lb_premission;

    @FXML
    private Label lb_objnamesol;

    @FXML
    private Label lb_objname;
    
    @FXML
    private Label lb_write;

    @FXML
    private Label lb_owner;
    
    @FXML
    private Label lb_premissiongroup;

    @FXML
    private Label lb_read;

    //#443 - [CR20190417-1.11.5] 置換 說明group欄位字樣置換為 Members in Sharing Group:
    @FXML
    private Label lb_members_text;  
    
    @FXML
    private Label lb_membername;

    @FXML
    private CheckBox chbox_rdowner;
    
    @FXML
    private CheckBox chbox_wrgroup;
    
    @FXML
    private CheckBox chbox_rdothers;

    @FXML
    private CheckBox chbox_wrothers;
    
    @FXML
    private CheckBox chbox_rdgroup;
    
    @FXML
    private CheckBox chbox_wrowner;

    @FXML
    private Button btn_apply;

    //@FXML
    //private Button btn_exit;

    @FXML
    private ComboBox<String> cb_permission;
    
    @FXML
    private ComboBox<String> cb_owner;

    @FXML
    private void initialize() {
    	
    	//ui_BackgroundSetting();
    	ui_Button_init();
    	ui_Grid_init();
    	ui_TextLanguage_init();
    	ui_Box_init();
    }

    //
    private void ui_TextLanguage_init() {
    	
    	// I18N Setting
    	lb_objname.textProperty().bind(I18N.createStringBinding("objectpermission.object_name_label"));
    	lb_owner.textProperty().bind(I18N.createStringBinding("objectpermission.owner_label"));
    	lb_premission.textProperty().bind(I18N.createStringBinding("objectpermission.permission_group_label"));
    	lb_write.textProperty().bind(I18N.createStringBinding("objectpermission.write_permission_label"));
    	lb_read.textProperty().bind(I18N.createStringBinding("objectpermission.read_permission_label"));
    	
    	btn_apply.textProperty().bind(I18N.createStringBinding("objectpermission.apply_btn"));

    	chbox_rdowner.textProperty().bind(I18N.createStringBinding("objectpermission.read_owner_checkbox"));
    	chbox_rdothers.textProperty().bind(I18N.createStringBinding("objectpermission.read_others_checkbox"));
    	chbox_rdgroup.textProperty().bind(I18N.createStringBinding("objectpermission.read_group_checkbox"));
    	chbox_wrowner.textProperty().bind(I18N.createStringBinding("objectpermission.write_owner_checkbox"));
    	chbox_wrgroup.textProperty().bind(I18N.createStringBinding("objectpermission.write_group_checkbox"));
    	chbox_wrothers.textProperty().bind(I18N.createStringBinding("objectpermission.write_others_checkbox"));
    	
    	//#443 - [CR20190417-1.11.5] 置換 說明group欄位字樣置換為 Members in Sharing Group:
    	lb_members_text.textProperty().bind(I18N.createStringBinding("objectpermission.group_members_label"));

    }
    
    // UI Background Setting
    private void ui_BackgroundSetting() {
    	ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	
    	AnchorPane.setRightAnchor(ahpane_root, 150.0);
		AnchorPane.setLeftAnchor(ahpane_root, 150.0);
		AnchorPane.setBottomAnchor(ahpane_root, 50.0);
		AnchorPane.setTopAnchor(ahpane_root, 30.0);
    	
		ahpane_root.setStyle(UIModule.SubPageBackground_StyleSetting());
		ahpane_root.setEffect(UIModule.SubPageBackground_ShadowEffectSetting());
    }
    
    //
    private void ui_Grid_init() {
    	
    	AnchorPane.setRightAnchor(gd_root, 80.0);
		AnchorPane.setLeftAnchor(gd_root, 80.0);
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
    }
    
    //
    private void ui_Button_init() {
    	
    	double width_ratio = 0.15;
    	double height_ratio = 0.08;
    	double maxHeight = 40;
    	double maxWidth = 125;
    	
    	//
    	btn_apply.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_apply.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	//UIModule.SimpleButton_UISetting(btn_apply);
    	
    	btn_apply.setMaxHeight(maxHeight);
    	btn_apply.setMaxWidth(maxWidth);
    	
		AnchorPane.setBottomAnchor(btn_apply, 25.0);
    	
    	JavaFxObservable.valuesOf(ahpane_root.widthProperty())
		.subscribe(v->{
			
			double pana_width = ahpane_root.getWidth();
			if(pana_width>maxWidth) {
				
				double side_width = (pana_width - maxWidth) / 2;
				
				AnchorPane.setRightAnchor(btn_apply, side_width);
				AnchorPane.setLeftAnchor(btn_apply, side_width);
			}
		});
    	
    	// Cancel Button Setting
    	//btn_exit.setStyle(UIModule.SubPageExitButton_StyleSetting());
    	//ahpane_root.getChildren().remove(btn_exit);
    	
    	//
    	//registExitBtn();
    	registApplyBtn();
    	registGroupCb();
    }
    
    //
    private void ui_Box_init() {
    	
    	//
    	cb_permission.setItems(permissionList);
    	permissionList.addAll(server.findUsedDataGroups());

    	//
    	cb_owner.setItems(ownerList);
    	for(User user : server.findAllUsers()) {
    		ownerList.add(user.getAccount());
    	}
    }
    
    // Event Register Function
    /*
    private void registExitBtn() {
    	JavaFxObservable.actionEventsOf(btn_exit)
    	.doOnNext((ae)->{
    		workspace.removeChildWindow(this);
		})
		.observeOn(JavaFxScheduler.platform())
		.subscribe();
    }
    */
    
    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.doOnNext((ae)->{
    		
    		//
    		updateDataObject(ObjectItem);
    		
    		//
    		workspace.removeChildWindow(this);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(ex->{
			String title = I18N.get("dialog.title.error");
			DialogUtil.showErrorDialog(title ,null, ex.getMessage(),ex);
		})
		.retry()
		.subscribe(ae->{
			applySubject.onNext(ObjectItem);
		});
    }
    
    private void registGroupCb() {
    	JavaFxObservable.changesOf(cb_permission.valueProperty())
    	.filter(resp->(!cb_permission.getSelectionModel().isEmpty()))
    	.subscribe(ae->{
    		groupMembers = server.getUserNameCollectionbyDataGroup(cb_permission.getValue());
    		
    		// set the description of member 
    		String tmp_str = groupMembers.toString().replaceAll("\\[|\\]", "");
    		lb_membername.setText(tmp_str);
    	});
    }
    
    //
    private void readDataObjecttoDisplay(DataObject obj) {
    	
    	//
    	String owner = obj.getAccount();
    	if(!ownerList.contains(owner)) 
    		ownerList.add(owner);
    	cb_owner.setValue(owner);
    	
    	//
    	String group = obj.getGroupName();
    	if(!permissionList.contains(group)) 
    		permissionList.add(group);
    	cb_permission.setValue(group);
    	
    	//
    	chbox_rdowner.setSelected(obj.isU_0());
    	chbox_rdgroup.setSelected(obj.isG_0());
    	chbox_rdothers.setSelected(obj.isO_0());
    	
    	chbox_wrowner.setSelected(obj.isU_1());
    	chbox_wrgroup.setSelected(obj.isG_1());
    	chbox_wrothers.setSelected(obj.isO_1());
    }
    
    private void updateDataObject(DataObject obj) {
    	obj.setAccount(cb_owner.getValue());
    	obj.setGroupName(cb_permission.getValue());
    	obj.setUserPermission(0, chbox_rdowner.isSelected());
    	obj.setGroupPermission(0, chbox_rdgroup.isSelected());
    	obj.setOtherPermission(0, chbox_rdothers.isSelected());
    	obj.setUserPermission(1, chbox_wrowner.isSelected());
    	obj.setGroupPermission(1, chbox_wrgroup.isSelected());
    	obj.setOtherPermission(1, chbox_wrothers.isSelected());
    	server.updateDataObject(obj);
    }
    
    //
    /*
    public void setParentController(WorkspaceController parentCtrl,Boolean AssayParentTypeFlag) {
    	//Assaychild_AssignFlag = AssayParentTypeFlag;
    	Parent_Controller = parentCtrl;
    }
    */
    
    public void setObjecInfo(String Name, String ID, Type Type) {
    	Object_Name = Name;
    	Object_ID = ID;
    	Object_Type = Type;
    	
    	//
    	lb_objnamesol.setText(Name);
    	
    	//
    	ObjectItem = server.findDataObjectbyId(ID);
    	readDataObjecttoDisplay(ObjectItem);
    }
    
    public void setEditable(boolean editable) {
    	if (!editable) {
    		Pane readOnlyPane = new Pane();
    		AnchorPane.setTopAnchor(readOnlyPane, 0.0);
    		AnchorPane.setRightAnchor(readOnlyPane, 0.0);
    		AnchorPane.setBottomAnchor(readOnlyPane, 0.0);
    		AnchorPane.setLeftAnchor(readOnlyPane, 0.0);
    		readOnlyPane.setStyle("-fx-background-color: transparent");
    		this.ahpane_root.getChildren().add(readOnlyPane);
    		this.btn_apply.setVisible(false);    		
    	}
    }

	public PublishSubject<DataObject> getApplySubject() {
		return this.applySubject;
	}
	
    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================		
	//@Override
	//public void setWorkspace(Workspace workspace) {
	//	this.workspace = workspace;
	//}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;		
	}

	@Override
	public int onWindowRemoved() {		
		return 0;
	}
	
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static ObjectPermissionController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ObjectPermissionController controller = loader.<ObjectPermissionController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}

}
