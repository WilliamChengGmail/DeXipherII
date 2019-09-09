package tirc.ma.dexipher2.views.assay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;

public class SimpleInfoController {

	public static String FXML_PATH = "fxml/assay/SimpleInfo.fxml";

	private static final Logger logger = LoggerFactory.getLogger(SimpleInfoController.class);
	
    @FXML
    private VBox rootPane;

    @FXML
    private JFXButton abortBtn;

    @FXML
    private JFXButton createBtn;

    @FXML
    private JFXButton deleteBtn; //#537

    @FXML
    private Label assayNameLabel;

    @FXML
    private TextField assayNameTextField;
    
    @FXML
	private void initialize() {    	
    	init_language();
    }
   
    private void init_language() {
    	assayNameLabel.textProperty().bind(I18N.createStringBinding("assay.assayname_label"));
    	
    	createBtn.textProperty().bind(I18N.createStringBinding("common.create"));	    	
    	abortBtn.textProperty().bind(I18N.createStringBinding("common.abort"));	   
    	deleteBtn.textProperty().bind(I18N.createStringBinding("common.delete")); //#537
    }

    public Pane getRootPane() {
    	return rootPane;
    }    
    public Button getCreateBtn() {
    	return createBtn;
    }    
    public Button getAbortBtn() {
    	return abortBtn;    	
    }
    public Button getDeleteBtn() { //#537
    	return deleteBtn;    	
    }    
    public TextField getAssayNameTextField() {
    	return assayNameTextField;
    } 
    public void insertNode(Node node, int pos) {
    	if (!rootPane.getChildren().contains(node)) {
    		rootPane.getChildren().add(pos, node);
    	}
    }
    public void removeNode(Node node) {
    	rootPane.getChildren().remove(node);
    }
    
    public void updateLanguage(EditMode mode) {
    	switch (mode) {
		case APPLY_PROTOCOL:
		case MODIFY:
			createBtn.textProperty().unbind();
			createBtn.textProperty().bind(I18N.createStringBinding("common.update"));
			break;
		default:
			createBtn.textProperty().unbind();
			createBtn.textProperty().bind(I18N.createStringBinding("common.create"));
			break;    	
    	}
    }
}
