package tirc.ma.dexipher2.views.info;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;

public class ClientMonitorController {
	
	public static String FXML_PATH = "fxml/info/ClientMonitor.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(ClientMonitorController.class);
	
    @FXML
    private TableView<ClientInfoTableItem> tb_clients;

    @FXML
    private TableColumn<ClientInfoTableItem, String> tbcol_name;

    @FXML
    private TableColumn<ClientInfoTableItem, String> tbcol_sn;

    @FXML
    private TableColumn<ClientInfoTableItem, String> tbcol_user;

    @FXML
    private TableColumn<ClientInfoTableItem, String> tbcol_progress;
        
    private Disposable timerDisp = null;
    private ObservableList<ClientInfoTableItem> clientInfoRecords = FXCollections.observableArrayList();
    private HashMap<String, ClientInfoTableItem> clientInfoIndexMap = new HashMap<>();
    
    @FXML
    private void initialize() {
    	init_client_table();  
    	UI_TextLanguage_init();
    }
    
    private void UI_TextLanguage_init() {
    	tbcol_name.textProperty().bind(I18N.createStringBinding("clientmonitor.dexipher_name_tablecolumn"));
    	tbcol_sn.textProperty().bind(I18N.createStringBinding("clientmonitor.instrument_sn_tablecolumn"));
    	tbcol_user.textProperty().bind(I18N.createStringBinding("clientmonitor.user_tablecolumn"));
    	tbcol_progress.textProperty().bind(I18N.createStringBinding("clientmonitor.progress_tablecolumn"));
    }
    
    private void updateAllClientInfo() {
    	ServerManager server = UICoordinator.getInstance().getServerManager();
    	clearClientInfoUsedFlag();
    	List<ClientInfo> list = server.getAllClientInfo();
    	list.forEach(client->{
    		updateClientInfo(client.getClientId(), client.getClientName(), client.getInstrumentSN(), client.getUser(), client.getMessage(),client.getRunningStatus());
    	});
    	removeUnusedClientInfo();
    }
    
    private void updateClientInfo(String clientId, String clientName, String instrumentSN, String user, String message, RunningStatus status) {
    	
    	//logger.debug("client info: {},{},{},{},{}", clientId, clientName, instrumentSN, user, status);
    	
    	String info = String.format("%s,%s", status.name(), message);
    	
    	ClientInfoTableItem clientInfo = clientInfoIndexMap.get(clientId);    	
    	if (null==clientInfo) {  // new client item
    		clientInfo = new ClientInfoTableItem();
    		clientInfo.setClientId(clientId);
    		clientInfo.clientNameProperty().set(clientName);
    		clientInfo.instrumentSNProperty().set(instrumentSN);
    		clientInfo.userProperty().set(user);
    		clientInfo.messageProperty().set(info);
    		clientInfo.setUsed(true);

    		clientInfoRecords.add(clientInfo);
    		clientInfoIndexMap.put(clientId, clientInfo);
    	} else { 
    		clientInfo.clientNameProperty().set(clientName);
    		clientInfo.instrumentSNProperty().set(instrumentSN);
    		clientInfo.userProperty().set(user);
    		clientInfo.messageProperty().set(info);
    		clientInfo.setUsed(true);
    	}

    }
    
    private void clearClientInfoUsedFlag() {
    	clientInfoRecords.stream().forEach(client->client.setUsed(false));
    }
    
    private void removeUnusedClientInfo() {
    	clientInfoRecords.removeIf(client->{
    		if (!client.isUsed()) {
    			clientInfoIndexMap.remove(client.getClientId());
    			return true;
    		} else {
    			return false;
    		}
    	});
    }
    
    
    private void init_client_table() {
    	tb_clients.setItems(clientInfoRecords);
    	tb_clients.setPlaceholder(new Label(""));
    	
    	tbcol_name.textProperty().set("DeXipher Name");
    	tbcol_name.setCellValueFactory(v->v.getValue().clientNameProperty());
    	tbcol_sn.textProperty().set("Instrument SN");
    	tbcol_sn.setCellValueFactory(v->v.getValue().instrumentSNProperty());
    	tbcol_user.textProperty().set("User");
    	tbcol_user.setCellValueFactory(v->v.getValue().userProperty());
    	tbcol_progress.textProperty().set("Progress");
    	tbcol_progress.setCellValueFactory(v->v.getValue().messageProperty());
    	
	}

	public void startUpdateTimer() {
    	logger.debug("startUpdateTimer");
    	if (null!=timerDisp && !timerDisp.isDisposed()) timerDisp.dispose();
    	
    	timerDisp = Observable.interval(0, 5, TimeUnit.SECONDS)
    	.doOnNext(n->updateAllClientInfo())
    	.subscribe();
    }
    
    public void stopUpdateTimer() {
    	logger.debug("stopUpdateTimer");
    	if (null!=timerDisp && !timerDisp.isDisposed()) timerDisp.dispose();
    }
    
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static ClientMonitorController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ClientMonitorController controller = loader.<ClientMonitorController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
    
}
