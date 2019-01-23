package tirc.ma.dexipher2.components.specimen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.Pane;
import javafx.util.converter.DoubleStringConverter;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.components.table.ComboxCell;
import tirc.ma.dexipher2.components.table.DatePickerCell;
import tirc.ma.dexipher2.components.table.EditCell;
import tirc.ma.dexipher2.components.table.TableUtils;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;

public class SampleMemoTableController {
    
	public static String FXML_PATH = "fxml/components/SampleMemoTable.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(SampleMemoTableController.class);
	
	//private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	/*
	ObservableList<String> canceritems = FXCollections.observableArrayList(
			  "Bladder", "Bone", "Breast", "Central nervous system", "Colorectal", 
			  "Esophageal", "Gastric", "Head and neck", "Hepatobiliary", "Kidney",
			  "Leukemia", "Lymphoma", "Melanoma", "Neuroendocrine", "Non-small cell lung",
			  "Ovarian", "Pancreatic", "Prostate", "Soft tissue sarcoma/GIST", "Thymic",
			  "Thyroid", "Unknown");
	*/
	ObservableList<String> cancerItems = FXCollections.observableArrayList();
	
	private ObservableList<SampleMemoTableItem> sampleMemoItems = FXCollections.observableArrayList(
	    	item->new ObservableValue[] { 
	    			item.descProperty(), 
	    			item.patientnameProperty(),
	    			item.dayofbirthProperty(),
	    			item.cancertypeProperty(),
	    			item.specimenProperty(),
	    			item.dilutionProperty()   //#360 -  dilution for RUO/MD quantitative
	    			}
	    );
	    
	private Pane rootPane = null;
	
	@FXML
    private TableView<SampleMemoTableItem> tbSample;

    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolName;

    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolWells;

    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolDesc;
    
    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolPatName;
    
    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolDOB;
    
    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolCancerType;
    
    @FXML
    private TableColumn<SampleMemoTableItem, String> tbcolSpecimenType;
    
    //#360 -  dilution for RUO/MD quantitative
    @FXML
    private TableColumn<SampleMemoTableItem, Double> dilutionTableColumn;
    
    @FXML
	private void initialize() {
		init_tbSample();
	}

    public static SampleMemoTableController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);
    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		SampleMemoTableController controller = loader.<SampleMemoTableController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
    }
    
	public ObservableList<String> getCancerItems() {
		return cancerItems;
	}

    public Pane getRootPane() {
    	return rootPane;
    }

	private void init_tbSample() {
		
		// remove server dependency
		//cancerItems.addAll(server.getAllCancerType());
		
		//
		tbSample.setPlaceholder(new Label(""));
		tbSample.setItems(sampleMemoItems);
		
		tbSample.setEditable(true);
		
		tbcolName.setCellValueFactory(v->v.getValue().nameProperty());
		tbcolWells.setCellValueFactory(v->v.getValue().wellsProperty());
		tbcolDesc.setCellValueFactory(v->v.getValue().descProperty());
		tbcolDesc.setCellFactory(column-> EditCell.createStringEditCell());
		tbcolPatName.setCellValueFactory(v->v.getValue().patientnameProperty());
		tbcolPatName.setCellFactory(column-> EditCell.createStringEditCell());
		tbcolDOB.setCellValueFactory(v->v.getValue().dayofbirthProperty());
		tbcolDOB.setCellFactory(column-> DatePickerCell.createDatePickerCell());
		tbcolCancerType.setCellValueFactory(v->v.getValue().cancertypeProperty());
		tbcolCancerType.setCellFactory(column-> ComboxCell.createStringComboxCell(cancerItems));
		tbcolSpecimenType.setCellValueFactory(v->v.getValue().specimenProperty());
		tbcolSpecimenType.setCellFactory(column-> EditCell.createStringEditCell());
		//#360 -  dilution for RUO/MD quantitative
		dilutionTableColumn.setCellValueFactory(v->v.getValue().dilutionProperty().asObject());
		dilutionTableColumn.setCellFactory(column->EditCell.createDoubleEditCell(0,1));
		
		tbSample.getSelectionModel().setCellSelectionEnabled(true);
		tbSample.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
		tbcolName.setMaxWidth(20000);
		tbcolWells.setMaxWidth(30000);
		tbcolDesc.setMaxWidth(50000);
		tbcolPatName.setMaxWidth(30000);
		tbcolDOB.setMaxWidth(30000);
		tbcolCancerType.setMaxWidth(60000);
		tbcolSpecimenType.setMaxWidth(45000);
		//#360 -  dilution for RUO/MD quantitative
		dilutionTableColumn.setMaxWidth(50000);		
		
		TableUtils.installKeyEventHandler(tbSample);
		
		// I18N 
		tbcolName.textProperty().bind(I18N.createStringBinding("run.sample_table_col_name"));
		tbcolWells.textProperty().bind(I18N.createStringBinding("run.sample_table_col_wells"));
		tbcolDesc.textProperty().bind(I18N.createStringBinding("run.sample_table_col_desc"));
		tbcolSpecimenType.textProperty().bind(I18N.createStringBinding("run.sample_table_specimen_id"));
		tbcolPatName.textProperty().bind(I18N.createStringBinding("run.sample_table_col_patient_name"));
		tbcolDOB.textProperty().bind(I18N.createStringBinding("run.sample_table_col_dob"));
		tbcolCancerType.textProperty().bind(I18N.createStringBinding("run.sample_table_cancer_type"));
		dilutionTableColumn.textProperty().bind(I18N.createStringBinding("run.sample_table_col_dilution"));
		
		
	}
	
	// Public Function
	public TableView<SampleMemoTableItem> getTable() {
		return this.tbSample;
	}
	
	public ObservableList<SampleMemoTableItem> getTableModel() {
		return sampleMemoItems;
	}
	
	public void setEditable(boolean editable) {
		tbSample.setEditable(editable);
	}
	
	public static String buildSampleName(SelectedItem item, List<Object> nameParts) {
		WellTypeDesc wellTypeDesc = WellTypeDesc.findByType(item.type);
		if (null==wellTypeDesc) return "";
		String prefix = wellTypeDesc.prefix();
		int sn = item.sequenceIdx;
		if (null!=nameParts) {
			nameParts.add(prefix);
			nameParts.add(new Integer(sn));
		}
		String sampleName = SampleMemoTableItem.buildSampleName(prefix, sn);		
		return sampleName;
	}
	
	public static String buildSampleName(AssaySample sample, List<Object> nameParts) {
		int wellType = AssayConvUtil.EAssayWellTypetransfer(sample.getWellType());
		WellTypeDesc wellTypeDesc = WellTypeDesc.findByType(wellType);
		String prefix = wellTypeDesc.prefix();
		int sn = sample.getWellSN();
		if (null!=nameParts) {
			nameParts.add(prefix);
			nameParts.add(new Integer(sn));
		}
		String sampleName = SampleMemoTableItem.buildSampleName(prefix, sn);		
		return sampleName;
	}
	
	/**
	 * 根據PlateUI的SelectedItem物件，加入對應SampleMemoTableItem物件
	 * 
	 * @param item
	 */
	public void add(SelectedItem item) {	
		
		List<Object> nameParts = new ArrayList<>();
		String sampleName = buildSampleName(item, nameParts);
		String prefix = (String)nameParts.get(0);
		int sn = (int)nameParts.get(1);		
		
		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);

		if (null==sampleMemo) {
			sampleMemo = new SampleMemoTableItem();
			sampleMemo.setName(prefix, sn);
			sampleMemoItems.add(sampleMemo);
		}
		int wellIdx = item.wellIdx;
		sampleMemo.addWell(wellIdx);
	}

	/**
	 * 根據Model的AssaySample物件，加入對應SampleMemoTableItem物件
	 * 
	 * @param sample
	 */
	public void add(AssaySample sample) {
		List<Object> nameParts = new ArrayList<>();
		String sampleName = buildSampleName(sample, nameParts);
		String prefix = (String)nameParts.get(0);
		int sn = (int)nameParts.get(1);		
		
		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);

		if (null==sampleMemo) {
			sampleMemo = new SampleMemoTableItem();
			sampleMemo.setName(prefix, sn);
			sampleMemoItems.add(sampleMemo);
		} 
				
		sampleMemo.descProperty().set(Objects.toString(sample.getSampleDesc(),""));		
		sampleMemo.setSampleId(Objects.toString(sample.getId(),""));
		sampleMemo.setSpecimenID(Objects.toString(sample.getSpecimenId(), ""));
		sampleMemo.setCancerType(Objects.toString(sample.getCancerType(),""));
		sampleMemo.setParientName(Objects.toString(sample.getPatientName(),""));
		sampleMemo.setPatientDOB(Objects.toString(sample.getPatientDOB(),""));
		//#360 -  dilution for RUO/MD quantitative
		sampleMemo.setDilution(sample.getDilution());
		
		for (AssayWell well:sample.getAssayWells()) {
			int wellIdx = well.getWellIdx();
			sampleMemo.addWell(wellIdx);
		}
	}
 
	
	/**
	 * 根據PlateUI的SelectedItem物件，移除對應SampleMemoTableItem物件
	 * 
	 * @param item
	 */
	public void remove(SelectedItem item) {
		
		String sampleName = buildSampleName(item, null);
		
		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);

		if (null==sampleMemo) return;
		
		int wellIdx = item.wellIdx;
		int count = sampleMemo.removeWell(wellIdx);
		if (0==count) sampleMemoItems.remove(sampleMemo);		

	}
	
	/**
	 * 根據Model的AssaySample物件，更新對應SampleMemoTableItem物件的內容
	 * 
	 * @param sample
	 */
	public boolean update(AssaySample sample) {
		
		String sampleName = buildSampleName(sample, null);
		
		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);

		if (null==sampleMemo) return false;

		sampleMemo.descProperty().set(Objects.toString(sample.getSampleDesc(),""));		
		sampleMemo.setSampleId(Objects.toString(sample.getId(),""));
		sampleMemo.setSpecimenID(Objects.toString(sample.getSpecimenId(), ""));
		sampleMemo.setCancerType(Objects.toString(sample.getCancerType(),""));
		sampleMemo.setParientName(Objects.toString(sample.getPatientName(),""));
		sampleMemo.setPatientDOB(Objects.toString(sample.getPatientDOB(),""));

		sampleMemo.setSampleId(sample.getId());
		
		return true;		
	}
	
	/**
	 * 根據PlateUI的SelectedItem物件，尋找對應SampleMemoTableItem物件
	 * 
	 * @param item
	 */	
	public SampleMemoTableItem findSampleMemo(SelectedItem item) {
		
		String sampleName = buildSampleName(item, null);

		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);
		
		if (null==sampleMemo) return null;
		
		return sampleMemo;
	}
	
	/**
	 * 根據Model的Sample物件，尋找對應SampleMemoTableItem物件
	 * 
	 * @param sample
	 */	
	public SampleMemoTableItem findSampleMemo(AssaySample sample) {
		
		String sampleName = buildSampleName(sample, null);

		SampleMemoTableItem sampleMemo = findSampleMemoByName(sampleName);
		
		if (null==sampleMemo) return null;
		
		return sampleMemo;
	}

	/**
	 * 使用名稱(例如:U1,U2,R1,...)，尋找SampleMemoTableItem物件
	 * 
	 * @param name
	 */
	public SampleMemoTableItem findSampleMemoByName(String name) {
		Optional<SampleMemoTableItem> result = sampleMemoItems.stream()
		.filter(item->{
			String cmpName = item.nameProperty().get();
			return (name.equals(cmpName));
		})
		.findFirst();
		
		if (result.isPresent()) {
			return result.get();
		} else {
			return null;
		}
	}

	/**
	 * 清除表格中所有資料
	 */
	public void clear() {
		sampleMemoItems.clear();		
	}
		
	//#360 -  dilution for RUO/MD quantitative
	public void setDilutionColumnVisible(boolean visible) {
		this.dilutionTableColumn.setVisible(visible);
	}
}
