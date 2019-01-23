package tirc.ma.dexipher2.views.protocol;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.UICoordinator;

public class ProtocolParamQuickFillController {
	private static final Logger logger = LoggerFactory.getLogger(ProtocolParamQuickFillController.class);

	@FXML 
	private TitledPane quickFillTitledPane;
	
    @FXML
    private Label hightestConcnLabel;

    @FXML
    private RadioButton firstRadioBtn;

    @FXML
    private ToggleGroup orderGoup;

    @FXML
    private RadioButton lastRadioBtn;

    @FXML
    private Label initConcnLabel;

    @FXML
    private TextField initConcnText;

    @FXML
    private Label factorLabel;

    @FXML
    private TextField factorText;

    @FXML
    private Label unitLabel;

    @FXML
    private TextField unitText;

    @FXML
    private CheckBox forAllChkBox;

    @FXML
    private Button applyBtn;

    private Observable<FillRule> obApplyBtnAction; 
    
    private FillRule rule = new FillRule();
    
    @FXML
	private void initialize() {
    	
    	init_language();
    	
    	//#388: [CR20190104-8#4] set applyBtn disable by user input
    	Observable.merge(JavaFxObservable.valuesOf(initConcnText.textProperty()),
    					JavaFxObservable.valuesOf(factorText.textProperty()))
    	.doOnNext(n->{
    		boolean disable = false;
	   		try {
				rule.initValue = Float.valueOf(initConcnText.getText());
				if (0==rule.initValue) disable = true;
			} catch (Exception e) {
				disable = true;
			}
	   		try {
    			rule.factorValue = Float.valueOf(factorText.getText());
    			if (0==rule.factorValue) disable = true;
    		} catch (Exception e) {
    			disable = true;
    		}
	   		applyBtn.setDisable(disable);
    	})
    	.subscribe();
    	
    	obApplyBtnAction = JavaFxObservable.actionEventsOf(applyBtn)
    	 .filter(ae->!initConcnText.getText().isEmpty())
    	 .filter(ae->{
    		 try {
    			 rule.initValue = Float.valueOf(initConcnText.getText());
    			 if (0==rule.initValue) return false;
    		 } catch (Exception e) {
    			 return false;
    		 }
    		 return true;
    	 })
    	 .filter(ae->!factorText.getText().isEmpty())
    	 .filter(ae->{
    		 try {
    			 rule.factorValue = Float.valueOf(factorText.getText());
    			 if (0==rule.factorValue) return false;
    		 } catch (Exception e) {
    			 return false;
    		 }
    		 return true;    		 
    	 })
    	 //.filter(ae->!unitText.getText().isEmpty())   //#388: [CR20190104-8#4] remove unit check
    	 .map(ae->{
    		rule.ascendingOrder = lastRadioBtn.isSelected();
    		rule.unit = unitText.getText().trim();
    		rule.applyAll = forAllChkBox.isSelected();
    		return rule;
    	 });
	}	
    
    private void init_language() {
    	quickFillTitledPane.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill"));
    	hightestConcnLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.highest_concentration"));
    	firstRadioBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.first_row"));
    	lastRadioBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.last_row"));

    	initConcnLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.init_concentration"));
    	factorLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.dilution_factor"));
    	unitLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.concentration_unit"));
    	
    	forAllChkBox.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.for_all_analytes"));
    	
    	applyBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.quick_fill.apply_btn"));    	
	}

	public Observable<FillRule> applyButtonObservable() {
    	return obApplyBtnAction;
    }
    
    public class FillRule {
    	boolean ascendingOrder = false;
    	boolean applyAll = false;
    	float initValue;
    	float factorValue;
    	String unit = "";    	
    }
    
    private Pane rootPane;
	public static ProtocolParamQuickFillController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/protocol/ProtocolParamQuickFill.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ProtocolParamQuickFillController controller = loader.<ProtocolParamQuickFillController>getController();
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
}
