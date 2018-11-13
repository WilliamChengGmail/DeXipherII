package tirc.ma.service.view;

import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import tirc.ma.service.model.PreLicense;

public class LogViewController {

	@FXML
    private TableView<PreLicense> logTable;
	
    @FXML
    private TableColumn<PreLicense, String> creatorColumn;
    
    @FXML
    private TableColumn<PreLicense, String> companyColumn;

    @FXML
    private TableColumn<PreLicense, String> swNameColumn;

    @FXML
    private TableColumn<PreLicense, Number> indexColumn;
    
    @FXML
    private TableColumn<PreLicense, Number> numberColumn;

    @FXML
    private TableColumn<PreLicense, String> uuidColumn;
    
    @FXML
    private TableColumn<PreLicense, String> versionColumn;
    
    @FXML
    private TableColumn<PreLicense, String> typeColumn;

    @FXML
    private TableColumn<PreLicense, Date> createdTimeColumn;

    private ObservableList<PreLicense> logData = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
    	creatorColumn.setCellValueFactory(new PropertyValueFactory("creator"));
    	companyColumn.setCellValueFactory(new PropertyValueFactory("company"));
    	swNameColumn.setCellValueFactory(new PropertyValueFactory("swName"));
    	indexColumn.setCellValueFactory(new PropertyValueFactory("index"));
    	numberColumn.setCellValueFactory(new PropertyValueFactory("number"));
    	uuidColumn.setCellValueFactory(new PropertyValueFactory("uuid"));
    	versionColumn.setCellValueFactory(new PropertyValueFactory("swVersion"));
    	typeColumn.setCellValueFactory(new PropertyValueFactory("type"));
    	createdTimeColumn.setCellValueFactory(new PropertyValueFactory("date"));

    	TableUtil.makeHeaderWrappable(companyColumn);
    	TableUtil.makeHeaderWrappable(swNameColumn);    
    	TableUtil.makeHeaderWrappable(typeColumn);   
    	TableUtil.makeHeaderWrappable(createdTimeColumn);
    	
    	SortedList<PreLicense> sortedData = new SortedList<>(logData);
        sortedData.comparatorProperty().bind(logTable.comparatorProperty());
        logTable.setItems(sortedData);
    }
    
    public void setLogData(List<PreLicense> items) {
    	logData.clear();
    	logData.addAll(items);
    	refreshTable();
    }
    
    private void refreshTable() {   //fix table header misaligned somtimes
    	new Timer().schedule(new TimerTask() {

			@Override
			public void run() {
				Platform.runLater(() -> logTable.refresh());
			}
    		
    	}, 50);
    	
    }
}
