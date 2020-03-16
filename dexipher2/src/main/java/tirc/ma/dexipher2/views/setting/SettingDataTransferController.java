package tirc.ma.dexipher2.views.setting;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.User;

public class SettingDataTransferController  extends WorkspaceController{

	private static final Logger logger = LoggerFactory.getLogger(SettingDataTransferController.class);

	public static final String FXML_PATH = "fxml/setting/SettingDataTransfer.fxml";
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private ObservableList<String> typeComboxList = FXCollections.observableArrayList();
	private ObservableList<String> sourceComboxList = FXCollections.observableArrayList();
	private ObservableList<String> destinationComboxList = FXCollections.observableArrayList();
	
	private String[] typeList = new String[] {"Owner", "Group"};
	private List<String> userList = new ArrayList<String>();
	private List<String> groupList = new ArrayList<String>();
	private List<User> userInfoList = new ArrayList<User>();
	
	@FXML
    private AnchorPane ahpane_root;

    @FXML
    private GridPane gd_root;

    @FXML
    private TitledPane dataPane;

    @FXML
    private GridPane gd_data;

    @FXML
    private Label lb_targettype;

    @FXML
    private Label lb_source;

    @FXML
    private Label lb_destination;
    
    @FXML
    private Label lb_functiondesc;

    @FXML
    private ComboBox<String> cb_type;

    @FXML
    private ComboBox<String> cb_source;

    @FXML
    private ComboBox<String> cb_dest;
    
    @FXML
    private HBox hb_btn;

    @FXML
    private JFXButton btn_cancel;

    @FXML
    private JFXButton btn_transfer;
    
    @FXML
   	private void initialize() {

    	UI_Background_init();
    	UI_ComboBox_init();
    	UI_Button_init();
    	UI_TextLanguage_init();

    	//
    	registTransferBtn();
    	registCancelBtn();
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
    
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	lb_targettype.textProperty().bind(I18N.createStringBinding("setting.datatransfer.target_type_label"));
    	lb_source.textProperty().bind(I18N.createStringBinding("setting.datatransfer.source_label"));
    	lb_destination.textProperty().bind(I18N.createStringBinding("setting.datatransfer.destination_label"));
    	lb_functiondesc.textProperty().bind(I18N.createStringBinding("setting.datatransfer.function_description_label"));
    	
    	btn_transfer.textProperty().bind(I18N.createStringBinding("setting.datatransfer.transfer_btn"));
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.datatransfer.cancel_btn"));
    	
    	dataPane.textProperty().bind(I18N.createStringBinding("setting.datatransfer.data_transfer_border"));
    }
    
    private void UI_ComboBox_init() {
    	
    	//
    	cb_type.setItems(typeComboxList);
    	cb_source.setItems(sourceComboxList);
    	cb_dest.setItems(destinationComboxList);
    	
    	// set the User list
    	typeComboxList.addAll(typeList);
    	cb_type.setValue(typeList[0]);
    	
    	//
    	//initialUserBox();
    	//initialGroupBox();

    	//
    	registTypeCombobox();
    	registDestinationCombobox();
    	registSourceCombobox();
    }
    
    private void UI_Button_init() {
    	btn_transfer.setDisable(true);
    }
    
    //
    private void registTransferBtn() {
    	JavaFxObservable.actionEventsOf(btn_transfer)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker("", -1))
    	.observeOn(Schedulers.io())
    	.doOnNext(ae->{
    		if((cb_source.getValue()!=null) && (cb_dest.getValue()!=null)) {   			
    			if(cb_type.getValue().equals(typeList[0])) {
    				//fix issue:#325 - cannot transfer user
    				server.transferDataObjectbetweenUser(cb_source.getValue(), cb_dest.getValue());
    			}
    			else if(cb_type.getValue().equals(typeList[1])) {
    				server.transferDataObjectbetweenGroup(cb_source.getValue(), cb_dest.getValue());
    			}
    		}
		})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(ae->UICoordinator.getInstance().hideWaitingMasker())
    	// fix #351: 8/17CR(#3)  - Change Object owner/group時,動作完成要做提示
    	//#602 - 視窗多國語系修改
    	.doOnNext(ae->DialogUtil.showGenericDialog(AlertType.INFORMATION, I18N.get("setting.datatransfer.transfer_btn"), null, I18N.get("common.done")))
    	.doOnError(e->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to transfer data", e);
    	})
		.subscribe();
    }

    private void registCancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		cb_source.getSelectionModel().clearSelection();
    		cb_dest.getSelectionModel().clearSelection();
		})
		.subscribe();
    }
    
    private void registTypeCombobox() {
    	JavaFxObservable.changesOf(cb_type.valueProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(cb_type.getValue().equals(typeList[0])) {
    			initialUserBox();
    		}
    		else if(cb_type.getValue().equals(typeList[1])) {
    			initialGroupBox();
    		}
		})
		.subscribe();
    }
    
    private void registSourceCombobox() {
    	JavaFxObservable.changesOf(cb_source.valueProperty())
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			btn_transfer.setDisable(isTransferBtnEnable());
		});
    }
    
    private void registDestinationCombobox() {
    	JavaFxObservable.changesOf(cb_dest.valueProperty())
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			btn_transfer.setDisable(isTransferBtnEnable());
		});
    }
    
    //
    private void initialUserBox() {
    	if(!userList.isEmpty())
    		userList.clear();

    	Observable.fromIterable(server.findAllUsers())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			userList.add(user.getAccount());
			userInfoList.add(user);
			changeBoxList();
		});
    }

    private void initialGroupBox() {
    	if(!groupList.isEmpty())
    		groupList.clear();

    	Observable.fromIterable(server.findUsedDataGroups())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(group->{
			groupList.add(group);
			changeBoxList();
		});
    }
    
    private void changeBoxList() {
    	if(cb_type.getValue().equals(typeList[0])) {
			sourceComboxList.clear();
			sourceComboxList.addAll(userList);
			destinationComboxList.clear();
	    	destinationComboxList.addAll(userList);
		}
		else if(cb_type.getValue().equals(typeList[1])) {
			sourceComboxList.clear();
			sourceComboxList.addAll(groupList);
			destinationComboxList.clear();
	    	destinationComboxList.addAll(groupList);
		}
    	
    	//
    	btn_transfer.setDisable(isTransferBtnEnable());
    }
    
    private Boolean isTransferBtnEnable() {
    	if((cb_source.getValue()!=null) && (cb_dest.getValue()!=null)) {
    		return false;
    	}
    	else {
    		return true;
    	}
    }
    /*
    private String findUserAccount(String name) {
    	String account = null;
    	for(User item : userInfoList) {
    		if(item.getAccount().equals(name)) {
    			account = item.getID();
    		}
    	}
    	return account;
    }
    */
    @Override
	public void onSelected() {
		super.onSelected();
		initialUserBox();
		initialGroupBox();
	}
}
