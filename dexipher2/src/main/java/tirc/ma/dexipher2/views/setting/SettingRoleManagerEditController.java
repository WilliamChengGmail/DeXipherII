package tirc.ma.dexipher2.views.setting;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.UIModule;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.Role;

public class SettingRoleManagerEditController implements IChildWindowContent {

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Workspace workspace;

	private SettingRoleManagerController ParentController;
	private WorkMode editWorkMode = WorkMode.Create;
	private RoleRecord ModifyRecord;

	public enum WorkMode {
		Create,
		Modify
	}

	@FXML
    private TextArea ta_desc;

    @FXML
    private AnchorPane ahpane_root;

    @FXML
    private Button btn_cancel;

    @FXML
    private TextField tf_name;

    @FXML
    private Button btn_save;

    @FXML
    private Label lb_rolename;

    @FXML
    private Label lb_description;

    @FXML
    private void initialize() {

    	//
    	//UI_Background_init();
    	UI_Button_init();
    	UI_TextField_init();
    	UI_TextLanguage_init();

    	//
    	registSaveBtn();
    	registCancelBtn();
    	registNameTF();
    }

    private void UI_TextLanguage_init() {

    	// I18N Setting
    	lb_rolename.textProperty().bind(I18N.createStringBinding("setting.rolemanager.edit.role_name_label"));
    	lb_description.textProperty().bind(I18N.createStringBinding("setting.rolemanager.edit.description_label"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.rolemanager.edit.cancel_btn"));
    	btn_save.textProperty().bind(I18N.createStringBinding("setting.rolemanager.edit.save_btn"));
    }

    //
    private void UI_Background_init() {

    	AnchorPane.setRightAnchor(ahpane_root, 250.0);
		AnchorPane.setLeftAnchor(ahpane_root, 250.0);
		AnchorPane.setTopAnchor(ahpane_root, 25.0);
		AnchorPane.setBottomAnchor(ahpane_root, 50.0);

    	ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	ahpane_root.setStyle(UIModule.SubPageBackground_StyleSetting());
		ahpane_root.setEffect(UIModule.SubPageBackground_ShadowEffectSetting());
    }

    private void UI_Button_init() {
    	double width_ratio = 0.2;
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
    }

    private void UI_TextField_init() {
    	
    	tf_name.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(0.35));
    	ta_desc.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(0.5));
    	/*
    	tf_name.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(0.06));
    	ta_desc.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(0.2));
    	*/
    }

    //
    private void registSaveBtn() {
    	JavaFxObservable.actionEventsOf(btn_save)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		//
    		if(editWorkMode==WorkMode.Create) {
    			String role_name = createNewRole();
    			if(role_name!=null) {
    				ParentController.UpdateInfoList(role_name);
    				//ParentController.clearChildrenNode(ahpane_root);
    				workspace.removeChildWindow(this);
    			}
    			else
    				tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    		}
    		else if(editWorkMode==WorkMode.Modify) {
    			String role_name = ModifyRole();
    			if(role_name!=null) {
    				ParentController.ModifySelectedInfo(role_name);
    				//ParentController.clearChildrenNode(ahpane_root);
    				workspace.removeChildWindow(this);
    			}
    			else
    				tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    		}
		});
    }

    private void registCancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		//ParentController.clearChildrenNode(ahpane_root);
    		workspace.removeChildWindow(this);
		});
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

    //
    private Boolean TextFieldEmptyCheck() {
    	if(tf_name.getText().isEmpty()) {
    		tf_name.setStyle("-fx-control-inner-background: lightcoral;");
    		return false;
    	}
    	else {
    		tf_name.setStyle("-fx-control-inner-background: white;");
    		return true;
    	}
    }

    private String createNewRole() {
    	Role out_obj = new Role();

    	if(TextFieldEmptyCheck()) {
    		out_obj.setName(tf_name.getText());
    		out_obj.setDesc(ta_desc.getText());
    		if(server.createRole(out_obj))
    			return tf_name.getText();
    		else
    			return null;
    	}
    	else
    		return null;
    }

    private String ModifyRole() {
    	Role out_obj = new Role();

    	if(TextFieldEmptyCheck()) {
    		out_obj.setName(tf_name.getText());
    		out_obj.setDesc(ta_desc.getText());
    		out_obj.setID(ModifyRecord.getID());
    		if(server.updateRole(out_obj))
    			return tf_name.getText();
    		else
    			return null;
    	}
    	else
    		return null;
    }

    private void setDataViewShow(RoleRecord item) {
    	tf_name.setText(item.getRoleName());
    	ta_desc.setText(item.getDescription());
    }

    //
    public void setParentController(SettingRoleManagerController parentCtrl) {
    	ParentController = parentCtrl;
    }

    public void setPageMode(WorkMode edit) {
    	editWorkMode = edit;
    }

    public void setModifyRecord(RoleRecord item) {
    	ModifyRecord = item;
    	setDataViewShow(ModifyRecord);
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
		return ahpane_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
	}

	@Override
	public int onWindowRemoved() {
		// TODO Auto-generated method stub
		return 0;
	}
}
