package tirc.ma.dexipher2.views.assay;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher_model.EPrivilege;

import com.jfoenix.controls.JFXButton;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class PlateFuncBlockController {

	public static String FXML_PATH = "fxml/assay/PlateFuncBlock.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(PlateFuncBlockController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
	private ObservableList<String> ProtocolComboxList = FXCollections.observableArrayList();
	
	private WorkspaceID ws_ID;
	
	private Pane rootPane = null;
	
	@FXML
	private StackPane StackPane_root;
	
	@FXML
    private GridPane gdpane_btn;

    @FXML
    private JFXButton btn_left;

    @FXML
    private JFXButton btn_right;

    @FXML
    private GridPane gdpane_func;

    @FXML
    private Label lb_assayname;

    @FXML
    private TextField tf_assayname;

    @FXML
    private Label lb_protocol;
    
    @FXML
    private ComboBox<String> cb_protocol;

    @FXML
    private Label lb_view;
    
    @FXML
	private void initialize() {
    	btn_left.getStyleClass().add("basic-button");
    	btn_right.getStyleClass().add("basic-button");
    	    	
	}

    private void quickReadMode() {
    	
    	// Text setting
    	btn_left.textProperty().bind(I18N.createStringBinding("quickread.same_as_btn"));
    	btn_right.textProperty().bind(I18N.createStringBinding("quickread.run_btn"));
    	lb_assayname.textProperty().bind(I18N.createStringBinding("quickread.assayname_label"));
    	lb_protocol.setText("");
    	    	
    	// item remove
    	deleteRow(gdpane_func, 3);		// cb_protocol
    	gdpane_func.getRowConstraints().remove(3);
    	
    	//
    	assayNameTF_init();
    	
    	//
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_QuickRead_SameAs)) 
    		btn_left.setVisible(false);
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_QuickRead_Run)) 
    		btn_right.setVisible(false);
    }
    
	private void mdQualitaiveMode() {
    	
    	// Text setting
    	btn_left.textProperty().bind(I18N.createStringBinding("qualitative.md_create_btn"));
    	btn_right.textProperty().bind(I18N.createStringBinding("qualitative.md_run_btn"));
    	lb_assayname.textProperty().bind(I18N.createStringBinding("qualitative.assayname_label"));
    	
    	// item remove
    	deleteRow(gdpane_func, 2);		// lb_protocol
    	deleteRow(gdpane_func, 2);		// cb_protocol
    	gdpane_func.getRowConstraints().remove(2,4);
    	btn_left.setVisible(false);
    	
    	//
    	assayNameTF_init();
    	
    	//
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_MD_Qualitative_Create)) {
    		btn_left.setVisible(false);
    		btn_right.setVisible(false);
    	}
    }
    
    private void mdQuantitationMode() {
    	
    	// Text setting
    	btn_left.textProperty().bind(I18N.createStringBinding("quantitative.md_create_btn"));
    	btn_right.textProperty().bind(I18N.createStringBinding("quantitative.md_run_btn"));
    	lb_assayname.textProperty().bind(I18N.createStringBinding("quantitative.assayname_label"));
    	
    	// item remove
    	deleteRow(gdpane_func, 2);		// lb_protocol
    	deleteRow(gdpane_func, 2);		// cb_protocol
    	gdpane_func.getRowConstraints().remove(2,4);
    	btn_left.setVisible(false);
    	
    	//
    	assayNameTF_init();
    }
    
    private void ruoQualitaiveMode() {
    	
    	// Text setting
    	btn_left.textProperty().bind(I18N.createStringBinding("qualitative.ruo_abort_btn"));
    	btn_right.textProperty().bind(I18N.createStringBinding("qualitative.ruo_run_btn"));
    	lb_assayname.textProperty().bind(I18N.createStringBinding("qualitative.assayname_label"));
    	lb_protocol.textProperty().bind(I18N.createStringBinding("qualitative.protocol_label"));
    	
    	// item remove
    	btn_left.setVisible(false);
    	
    	//
    	assayNameTF_init();
    	protocolBox_init();
    	
    	//
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_RUO_Qualitative_Create)) {
    		btn_right.setVisible(false);
    	}
    }
    
    private void ruoQuantitationMode() {
    	
    	// Text setting
    	btn_left.textProperty().bind(I18N.createStringBinding("quantitative.ruo_abort_btn"));
    	btn_right.textProperty().bind(I18N.createStringBinding("quantitative.ruo_run_btn"));
    	lb_assayname.textProperty().bind(I18N.createStringBinding("quantitative.assayname_label"));
    	lb_protocol.textProperty().bind(I18N.createStringBinding("quantitative.protocol_label"));
    	
    	// item remove
    	//gdpane_btn.getChildren().remove(btn_left);
    	btn_left.setVisible(false);
    	
    	//
    	assayNameTF_init();
    	protocolBox_init();
    	
    	//
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_RUO_Quantitative_Create)) {
    		btn_right.setVisible(false);
    	}
    }
    
    //
    private void assayNameTF_init() {
    	tf_assayname.getStyleClass().add("input-check");
    	tf_assayname.pseudoClassStateChanged(errorCss, true);
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_assayname, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }
    
    private void protocolBox_init() {
    	cb_protocol.setItems(ProtocolComboxList);
		cb_protocol.setMaxWidth(Double.MAX_VALUE);
		cb_protocol.getStyleClass().add("input-check");
		cb_protocol.pseudoClassStateChanged(errorCss, true);
    }
    
    private void deleteRow(GridPane grid, final int row) {
        Set<Node> deleteNodes = new HashSet<>();
        for (Node child : grid.getChildren()) {
            // get index from child
            Integer rowIndex = GridPane.getRowIndex(child);

            // handle null values for index=0
            int r = rowIndex == null ? 0 : rowIndex;

            if (r > row) {
                // decrement rows for rows after the deleted row
                GridPane.setRowIndex(child, r-1);
            } else if (r == row) {
                // collect matching rows for deletion
                deleteNodes.add(child);
            }
        }

        // remove nodes from row
        grid.getChildren().removeAll(deleteNodes);
    }
    
    private void registerRightBtn() {
    	JavaFxObservable.actionEventsOf(btn_right)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(resp->{
    		System.out.println("Btn Test");
    	});
    }
    
    //
    public static PlateFuncBlockController create(WorkspaceID wsId) {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);
    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		PlateFuncBlockController controller = loader.<PlateFuncBlockController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
    }
    
    public Pane getRootPane() {
    	return rootPane;
    }
    
    public Button getLeftBtn() {
    	return this.btn_left;
    }
    
    public Button getRightBtn() {
    	return this.btn_right;
    }
    
    public TextField getAssayNameTF() {
    	return tf_assayname;
    }
    
    public ComboBox<String> getProtocolCB() {
    	return cb_protocol;
    }
    
    public ObservableList<String> getProtocolCBList() {
    	return ProtocolComboxList;
    }
    
    public void setProtocolLableContent(String lab) {
    	lb_protocol.setText(lab);
    }
    
    public void modeSelect(WorkspaceID wsId) {
    	ws_ID = wsId;
    	if(ws_ID==WorkspaceID.QUICK_READ)	quickReadMode();
    	else if(ws_ID==WorkspaceID.MD_QUALITATIVE)	mdQualitaiveMode();
    	else if(ws_ID==WorkspaceID.MD_QUANTITATIVE)	mdQuantitationMode();
    	else if(ws_ID==WorkspaceID.RUO_QUALITATIVE)	ruoQualitaiveMode();
    	else if(ws_ID==WorkspaceID.RUO_QUANTITATIVE)	ruoQuantitationMode();
    }
    
    public void enableLeftBtn(Boolean sw) {
    	if(sw) {
    		if(!btn_left.isVisible())
    			btn_left.setVisible(true);
    	}
    	else {
    		btn_left.setVisible(false);
    	}
    }
}
