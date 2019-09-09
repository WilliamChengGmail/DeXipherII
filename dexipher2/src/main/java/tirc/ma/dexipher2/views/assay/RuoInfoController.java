package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.EProtocolStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ProtocolAbstract;

public class RuoInfoController {

	public static String FXML_PATH = "fxml/assay/RuoInfo.fxml";

	private static final Logger logger = LoggerFactory.getLogger(RuoInfoController.class);
	
	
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
    private Label protocolLabel;

    @FXML
    private JFXButton newProtocolBtn;

    @FXML
    private ComboBox<ProtocolAbstract> protocolComboBox;
    
    private ServerManager server;
    
    @FXML
	private void initialize() {
    	this.server = UICoordinator.getInstance().getServerManager();
    	
    	this.protocolComboBox.setConverter(new StringConverter<ProtocolAbstract>() {
            @Override
            public String toString(ProtocolAbstract absProtocol) {
            	return absProtocol.getName();
            }

            @Override
            public ProtocolAbstract fromString(String string) {
            	Optional<ProtocolAbstract> opt = protocolComboBox.getItems().stream()
            	.filter(absProtocol->absProtocol.getName().equals(string))
            	.findFirst();
            	
            	if (opt.isPresent()) {
            		return opt.get();
            	} else {
            		return null;
            	}
            }    		
    	});
    	
    	init_language();
    }
    
    private void init_language() {
    	assayNameLabel.textProperty().bind(I18N.createStringBinding("assay.assayname_label"));

    	createBtn.textProperty().bind(I18N.createStringBinding("common.create"));	    	
    	abortBtn.textProperty().bind(I18N.createStringBinding("common.abort"));	 
    	deleteBtn.textProperty().bind(I18N.createStringBinding("common.delete")); //#537
    	
    	protocolLabel.textProperty().bind(I18N.createStringBinding("assay.protocol_label"));
    	
	    //#456 - [CR20190417-2.1.1]	新增 RUO Qualitative and Quantitative Tab中Add Protocol 按鍵
    	newProtocolBtn.textProperty().bind(I18N.createStringBinding("assay.add_protocol_button"));
    	
    	    	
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
    public Button getNewProtocolBtn() {
    	return newProtocolBtn;
    }
    public TextField getAssayNameTextField() {
    	return assayNameTextField;
    }    
    public ComboBox<ProtocolAbstract> getProtocolComboBox() {
    	return protocolComboBox;
    }
    
    public Observable<List<ProtocolAbstract>> loadProtocolRx(EProtocolType type) {
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->protocolComboBox.getItems().clear())
		.observeOn(Schedulers.io())
		.map(e->server.getProtocolIDList(type, null, null, null, null, null))
		.flatMap(list->Observable.fromIterable(list))
		.map(server::findAbstractProtocolByID)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(abstractProtocol->{
			if(abstractProtocol.getStatus()!=EProtocolStatus.EDIT) {				
				protocolComboBox.getItems().add(abstractProtocol);
			}
		})
		.toList()
		.toObservable();
	}    
    
    //#456 - [CR20190417-2.1.1]	新增 RUO Qualitative and Quantitative Tab中Add Protocol 按鍵    
    public  Observable<ProtocolAbstract> appendProtocolRx(String protocolId) {
    	return Observable.just(protocolId)
    		.observeOn(Schedulers.io())
    		.map(server::findAbstractProtocolByID)
    		.observeOn(JavaFxScheduler.platform())
    		.doOnNext(abstractProtocol->{
    			if(abstractProtocol.getStatus()!=EProtocolStatus.EDIT) {				
    				protocolComboBox.getItems().add(abstractProtocol);
    			}
    		});
    }
    
    public void selectProtocol(String protocolId) {
    	Optional<ProtocolAbstract> opt = this.protocolComboBox.getItems().stream()
    	.filter(absProtocol->{
    		return absProtocol.getId().trim().equals(protocolId.trim());
    	})
    	.findFirst();
    	
    	if (opt.isPresent()) {
    		protocolComboBox.getSelectionModel().select(opt.get());
    	}
    }
    
    public void updateLanguage(EditMode mode) {
    	switch (mode) {
		case APPLY_PROTOCOL:
			createBtn.textProperty().unbind();
			createBtn.textProperty().bind(I18N.createStringBinding("common.apply"));
			break;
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
