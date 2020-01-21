package tirc.ma.dexipher2.views.protocol;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.IEventListener;

public class FormulaCalculatorController {	
	private static String FXML_PATH = "fxml/protocol/FormulaCalculator.fxml";	
	private static final Logger logger = LoggerFactory.getLogger(FormulaCalculatorController.class);	
	
	public enum FormulaCalculatorEvent {
		INPUT,
		CLEAR,
		BACKSPACE;
	}

	
	private IEventListener listener;
	
    @FXML
    private Pane rootPane;   
    @FXML
    private ComboBox<String> cbPiCode;
    
	//#592 - 在protocol formula中，picode下拉選項，加入description文字    
    private Map<String, String> piDescMap;

    @FXML
	private void initialize() {

    	init_cbPiCode();
    	
    	cbPiCode.promptTextProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.picode_prompt"));
    	
    }
    
	private void init_cbPiCode() {
		cbPiCode.setVisibleRowCount(20);
		cbPiCode.setButtonCell(new ListCell(){
			{
				getStyleClass().add("picode-calculator-combobox-prompt");
			}
	        @Override
	        protected void updateItem(Object item, boolean empty) {
	            super.updateItem(item, empty); 
	            if(empty || item==null){	            	
	            } else {
	                setText(item.toString());	                
	            }
	        }
	    });
		
		//#592 - 在protocol formula中，picode下拉選項，加入description文字   
		cbPiCode.setCellFactory(list->new ListCell() {
			@Override
	        protected void updateItem(Object item, boolean empty) {
				super.updateItem(item, empty); 
	            if(empty || item==null){	            	
	            } else {
	            	if (null==piDescMap) {
	            		setText(item.toString());
	            	} else {
	            		String desc = piDescMap.get(item.toString());
	            		setText(item.toString()+" - "+Objects.toString(desc, ""));
	            	}
	            }
			}
		});

	}    
	
    
	//#592 - 在protocol formula中，picode下拉選項，加入description文字   
	public void setPiCodes(List<String> items, Map<String, String> piDescMap) {
		cbPiCode.getItems().clear();
		Collections.sort(items);		
		cbPiCode.getItems().addAll(items);
		//#592 - 在protocol formula中，picode下拉選項，加入description文字    
		this.piDescMap = piDescMap;
	}
	
	public void setListener(IEventListener listener) {
		this.listener = listener;
	}
	
	@FXML
	public void inputPiCode() {
		if (cbPiCode.getSelectionModel().isEmpty()) return ;
		String value = cbPiCode.getSelectionModel().getSelectedItem();		
		listener.onNotify(FormulaCalculatorEvent.INPUT, value);
		Platform.runLater(()->{
			cbPiCode.setValue(null);
		});
	}
	
	@FXML 
	public void emptyInput() {
		if (null==listener) return;
		
		listener.onNotify(FormulaCalculatorEvent.CLEAR, null);
	}
	@FXML
	public void backspace() {
		if (null==listener) return;

		listener.onNotify(FormulaCalculatorEvent.BACKSPACE, null);
	}
	
    @FXML
    public void inputText(ActionEvent event) {
    	if (null==listener) return;
    	
    	Button btn = (Button)event.getSource();
    	String value = btn.getText().toUpperCase();
    	    	
    	listener.onNotify(FormulaCalculatorEvent.INPUT, value); 
    }
    
    
	public static FormulaCalculatorController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		FormulaCalculatorController controller = loader.<FormulaCalculatorController>getController();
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
