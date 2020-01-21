package tirc.ma.dexipher2.views.assay;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.plate.InsertDirection;
import tirc.ma.dexipher2.components.plate.PlateToolBarController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUIEventListener;
import tirc.ma.dexipher2.components.plate.PlateUITypeInfo;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.SelectionMode;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.components.specimen.SampleMemoTableController;
import tirc.ma.dexipher2.components.specimen.SampleMemoTableItem;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.reader.Plate96Info;
import tirc.tool.rdbasst.ObjectConverter;

public class AssayEditorController implements PlateUIEventListener {

	public static String FXML_PATH = "fxml/assay/AssayEditor.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(AssayEditorController.class);

    private WellTypeDesc[] wellTypeList = {
    		WellTypeDesc.GENERIC_WELL,
    		WellTypeDesc.SAMPLE_WELL,
    		WellTypeDesc.STANDARD_WELL,
    		WellTypeDesc.CONTROL_WELL,
    		WellTypeDesc.POSTIVE_CONTROL_WELL,
    		WellTypeDesc.NEGATIVE_CONTROL_WELL,
        	WellTypeDesc.RAW_WELL,
    };
    
    @FXML
    private AnchorPane rootPane;

    @FXML
    private StackPane infoArea;

    @FXML
    private StackPane descArea;

    @FXML
    private StackPane plateArea;

    @FXML
    private StackPane controlArea;
    
    private SampleMemoTableController sampleTableController;
    

    private PlateUI plateUI;
    private AnchorPane platePane;

    private PlateToolBarController toolbarController;
    private Pane toolbarPane;
    
    private Button removeBtn;
    private Button resetBtn;
    
    private ServerManager server;
    private IntegerProperty dataChanged = new SimpleIntegerProperty();
    private EditMode editMode = EditMode.CREATE;
    
    private SelectionContext selectionCtx;
    
    private Assay refAssay;
    
    private HashMap<Integer, AssaySample> sampleIndexedMap = new HashMap<>();
    
    @FXML
	private void initialize() {
    	server = UICoordinator.getInstance().getServerManager();
    	sampleTableController = SampleMemoTableController.create();    	
		descArea.getChildren().add(sampleTableController.getRootPane()); 
		
		toolbarController = PlateToolBarController.create();
		toolbarPane = toolbarController.getRootPane();
		controlArea.getChildren().add(toolbarPane);
				
    	platePane = initPlateUI();
    	platePane.getStyleClass().add("plate");
    	plateArea.getChildren().add(platePane);
		
    	this.removeBtn = toolbarController.getBtnRemove();
    	this.resetBtn = toolbarController.getBtnReset();
    	
    	plateUI.setSelectionRepeatNumber(1);
    	plateUI.setInsertDirection(InsertDirection.VerticalFirst);
    	setPlateEventListener(this);    	
    	
    	registerAction_plateAreaSizeChanged();
    	registerAction_removeBtn();
    	registerAction_resetBtn();
    	registerAction_repNumComboBox();  	
    }
    
    private AnchorPane initPlateUI() {

    	plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Multi);

    	//setup bg info
    	Image wellBgImg = WellTypeDesc.EMPTY_WELL.image();
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		plateUI.setBackgroundIcon(i, wellBgImg, Plate96Info.Index2Name(i), true);
    	}

    	//setup front info
    	for (int i=0; i<wellTypeList.length; i++) {
    		WellTypeDesc w = wellTypeList[i];
    		plateUI.setTypeInfo(w.type(), new PlateUITypeInfo(w.prefix(), w.image()));
    	}

    	//initialize ui
    	AnchorPane plate = plateUI.initUI();    	
    

    	return plate;
    } 

    private void registerAction_plateAreaSizeChanged() {
		Observable.merge(
				JavaFxObservable.valuesOf(plateArea.widthProperty()),
    			JavaFxObservable.valuesOf(plateArea.heightProperty()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(v->{
			adjustComponentSize();
		});
    }

	private void adjustComponentSize() {
    	double plateWidth = plateArea.getWidth();
    	double plateHeight = plateArea.getWidth() / (1.44);
    	
    	if (plateHeight > plateArea.getHeight()) {
    		plateWidth = plateArea.getHeight() * 1.44;
    	}
    	
    	this.platePane.setMaxSize(plateWidth, plateHeight);
    	
    	this.toolbarPane.setMaxWidth(plateWidth);
    	
	}    

    private void registerAction_removeBtn() {
    	JavaFxObservable.actionEventsOf(removeBtn)
    	.doOnNext((ae)->{
    		plateUI.deleteCurrSelectionPlusSameID();
		})
		.subscribe();
    }

    private void registerAction_resetBtn() {
    	JavaFxObservable.actionEventsOf(resetBtn)
    	.doOnNext((ae)->{    		
    		if (null != selectionCtx) selectionCtx.init();
    		plateUI.deleteAll();  
    	})
    	.subscribe();
    }
    
	private void registerAction_repNumComboBox() {

		JavaFxObservable.actionEventsOf(toolbarController.getCbRepNum())
		.map(ae->toolbarController.getCbRepNum().getValue())
		.doOnNext(i->{
			plateUI.setSelectionRepeatNumber(i);
		})
		.retry()
		.subscribe();
	}
    
    public IntegerProperty dataChangedProperty() {
    	return this.dataChanged;
    }
    
    public void touchDataChanged() {
    	this.dataChanged.set(this.dataChanged.get()+1);
    }
    
    public void setInfoPane(Pane pane) {
    	infoArea.getChildren().add(pane);
    }
    
    public void applyLayoutTo(AnchorPane pane) {
    	pane.getChildren().add(rootPane);
    	
    	AnchorPane.setTopAnchor(rootPane, 0.0);
    	AnchorPane.setRightAnchor(rootPane, 0.0);
    	AnchorPane.setBottomAnchor(rootPane, 0.0);
    	AnchorPane.setLeftAnchor(rootPane, 0.0);
    }
    
    public void setInsertDirection(InsertDirection dir) {
    	plateUI.setInsertDirection(dir);
    }
    
   
    public void setPlateEventListener(PlateUIEventListener listener) {
    	plateUI.setEventListener(listener);
    }

    public void setInsertType(WellTypeDesc wellType) {
    	plateUI.setInsertType(wellType.type());
    }
    
    public List<SelectedItem> getSelectedItem() {
    	SelectedItem[] data = this.plateUI.getInsertedItemByWellSequence();
		List<SelectedItem> items = Arrays.asList(data);		
		items = items.stream()
				.filter(item->(item!=null))
				.collect(Collectors.toList()); // filter out null items
		return items;
    }
    
    public void setPlateDisable(boolean disable) {
    	this.platePane.setDisable(disable);
    	this.toolbarPane.setDisable(disable);
    }
    
        
    public void setPlateTypeLimit(WellTypeDesc desc, int limitNum) {
    	plateUI.setTypeLimit(desc.type(), limitNum);
    }
    

	public void clearPlate() {
		plateUI.deleteAll();
	}
	public PlateUI getPlateUI() {
		return plateUI;
	}
    
    public PlateToolBarController getToolbar() {
    	return this.toolbarController;
    }
    
    public SampleMemoTableController getSampleTable() {
    	return this.sampleTableController;
    }
    
    public EditMode getEditMode() {
		return editMode;
	}

	public void setEditMode(EditMode editMode) {
		this.editMode = editMode;
	}

	public int getSampleTableSize() {
		return sampleTableController.getTableModel().size();
	}
	
	public Observable<?> loadSampleTableCancerListRx() {
		return Observable.just(1)
		.observeOn(Schedulers.io())
		.map(n->server.getAllCancerType())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(data->{
			//#581 - Assay編輯畫面，Cancel Type不允許使用者輸入
			List<String> list = new ArrayList<>();
			list.add("");
			list.addAll(data);
			//使用combox.setAll, combox.addAll似乎有Bug
			sampleTableController.getCancerItems().setAll(list);
		});
	}
	
	public void setSampleTableCompactView(boolean bCompact, boolean bDilutionColumn) {
		sampleTableController.setCompactMode(bCompact);
		sampleTableController.setDilutionColumnVisible(bDilutionColumn);
	}
	
	//=========================================================
    //
    // implement PlateUIEventListener interface
    //
    //=========================================================
	private void addSampleTableItem(SelectedItem[] items) {
		List<AssaySample> samples = AssayConvUtil.selectedItem2AssaySample(items);
		if (1!=samples.size()) throw new RuntimeException("sample size error");	
		AssaySample sample = samples.get(0);
		//#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
		if (EditMode.APPLY_PROTOCOL==this.editMode) {
			AssayConvUtil.fillContent(sample,this.sampleIndexedMap);
		}
		sampleTableController.add(sample);		
	}
	
	@Override
	public void onInsert(List<SelectedItem> items) {
		if (null==selectionCtx) {
			for (SelectedItem item: items) {
				WellTypeDesc wellTypeDesc = WellTypeDesc.findByType(item.type);
				if (WellTypeDesc.SAMPLE_WELL==wellTypeDesc || WellTypeDesc.RAW_WELL==wellTypeDesc) {
					addSampleTableItem(new SelectedItem[]{item});
				}
			}
		} else {
			Map<String, List<SelectedItem>> sampleMap = selectionCtx.insert(items);				
			sampleMap.forEach((key, list)->{
				if (list.isEmpty()) return;
				String[] keys = key.split("##");
				WellTypeDesc wellTypeDesc = WellTypeDesc.findByType(Integer.valueOf(keys[0]));
				if (WellTypeDesc.SAMPLE_WELL==wellTypeDesc || WellTypeDesc.RAW_WELL==wellTypeDesc) {					
					addSampleTableItem(list.toArray(new SelectedItem[list.size()]));
				}
			});
		}
		this.touchDataChanged();
	}

	@Override
	public void onDelete(List<SelectedItem> items) {
		logger.debug("onDelete=>"+items);
		items.forEach(sampleTableController::remove);

		if (null!=selectionCtx) {
			selectionCtx.delete(items, getSelectedItem());
		}
		
		this.touchDataChanged();
	}

	@Override
	public void onCleanSelection() {
	
	}

	@Override
	public void onSelection(List<SelectedItem> items) {

	}
	
	public Assay getRefAssay() {
		return refAssay;
	}

	public void setRefAssay(Assay refAssay) {
		this.refAssay = refAssay;
	}

	public SelectionContext getSelectionCtx() {
		return selectionCtx;
	}

	public void setSelectionCtx(SelectionContext selectionCtx) {
		this.selectionCtx = selectionCtx;
	}

	public void reset() {
		this.editMode = EditMode.CREATE;
		plateUI.deleteAll();
		sampleTableController.clear();	
		this.refAssay = null;
		this.sampleIndexedMap.clear();
	}
	/**
	 * load an existed assay
	 * @param assay
	 */
	public void load(Assay assay) {
		this.setPlateEventListener(null);
		
    	List<SelectedItem> items = AssayConvUtil.assaySample2SelectedItem(assay.getAssaySamples());
    	plateUI.reloadSelectedItem(items);
    	
		assay.getAssaySamples().stream()
		.filter(sample->EAssayWellType.RAW==sample.getWellType()||EAssayWellType.SAMPLE==sample.getWellType())
		.forEach(sample->{
			sampleTableController.add(sample);
		});
		
		this.setPlateEventListener(this);
	}
	
	public RawAssay buildRawAssay(String name, ECreateType createType) {
		
    	RawAssay rawAssay = new RawAssay();
	    rawAssay.setAssayName(name);
	    rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME); 
	    rawAssay.setCreateType(createType);
	    		
		return rawAssay;
	}
	
	private boolean isPatientSample(AssaySample sample) {
		
		if (EAssayWellType.RAW == sample.getWellType()) return true;
		if (EAssayWellType.SAMPLE == sample.getWellType()) return true;
		
		return false;
	}
	
	public List<AssaySample> buildAssaySamples() {
		
		List<AssaySample> samples = AssayConvUtil.selectedItem2AssaySample(plateUI.getInsertedItemByWellSequence()); 
		
		// update sample data
		for(AssaySample sample : samples) {			
			
			if (!isPatientSample(sample)) continue;
			
			SampleMemoTableItem item = sampleTableController.findSampleMemo(sample);
			
			if (null==item) continue;
			
			sample.setSampleDesc(item.descProperty().get());
			sample.setSpecimenId(item.specimenProperty().get());			
			sample.setCancerType(item.cancertypeProperty().get());
			sample.setPatientName(item.patientnameProperty().get());
			
			//#551 - 所有時區統一美式顯示:”月/日/年,時間				
			if (null!=item.dayofbirthProperty().get()) {
				LocalDate date = item.dayofbirthProperty().get();
				sample.setPatientDOB(ObjectConverter.convert(date, String.class));
			} else {
				sample.setPatientDOB(null);
			}
			
			//#360 -  dilution for RUO/MD quantitative
			sample.setDilution(item.getDilution());
		}
		
		return samples;
	}
	
    public void gotoRunWorkspace(Assay assay) {   
    	// check if scanning in progress
		boolean busy = UICoordinator.getInstance().showScanningWarning();
		if (!busy) {
	    	List<SelectedItem> items = AssayConvUtil.assaySample2SelectedItem(assay.getAssaySamples());
			
			AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_ASSAY_DATA, assay, items);
			UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
		}
    }
    
    public void setWellLayoutConstraint(Assay assay) {
    	
    	List<SelectedItem> items = AssayConvUtil.assaySample2SelectedItem(assay.getAssaySamples());
    	
    	Image wellEmptyBgImg = WellTypeDesc.EMPTY_WELL.image();
		Image wellBgImg = WellTypeDesc.GENERIC_WELL.image();
		
		Set<Integer> wellIdxSet = new HashSet<Integer>();
		for(SelectedItem item : items) {
			wellIdxSet.add(item.wellIdx);
			WellTypeDesc desc = WellTypeDesc.findByType(item.type);
			String name = String.format("%s%d", desc.prefix() , item.sequenceIdx);
			plateUI.setBackgroundIcon(item.wellIdx, wellBgImg, name , true);
		}

		// disable well select for all well
		for(int i = 0;i<PlateUI.plateTotal;i++){
			if(!wellIdxSet.contains(i)) {
				plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), false);
			}
    	}
    }
    
    public void clearWellLayoutConstraint() {
    	Image wellEmptyBgImg = WellTypeDesc.EMPTY_WELL.image();

    	for(int i = 0;i<PlateUI.plateTotal;i++){
			plateUI.setBackgroundIcon(i, wellEmptyBgImg, Plate96Info.Index2Name(i), true);
		}
    	
    }
    
    //#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
    public void prepareSampleIndexedMap() {
    	
    	if (null==this.refAssay) return;
    	
    	this.sampleIndexedMap.clear();
    	
    	List<AssaySample> samples = refAssay.getAssaySamples();
    	
    	for (AssaySample sample: samples) {
    		for (AssayWell well:sample.getAssayWells()) {
    			sampleIndexedMap.put(well.getWellIdx(), sample);
    		}
    	}    	
    }
    
    
    
 	/***
 	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
 	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
 	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
 	 */
    
    public void updateButtonVisibility(Button abortBtn, Button deleteBtn) {
    	switch(this.editMode) {
		case CREATE:
			abortBtn.setVisible(false);
			deleteBtn.setVisible(false);
			break;			
		case MODIFY:
			abortBtn.setVisible(true);
			deleteBtn.setVisible(true);
			break;
		case APPLY_PROTOCOL:
			abortBtn.setVisible(true);
			deleteBtn.setVisible(false);
			break;
		default:
			break;
    	
    	}
    }
   
    public void registerAction_deleteBtn(Button btn, IAssayEditOper editOper) {
		JavaFxObservable.actionEventsOf(btn)
		.map(ae->{
			String title   = I18N.get("dialog.title.confirm");
			String content = I18N.get("dialog.content.delete_confirm");
			Optional<ButtonType> result = DialogUtil.showConfirmDialog(title, null, content);
			if (!result.isPresent() || ButtonType.CANCEL==result.get()) {
				return false;
			} else {
				return true;
			}
		})
		.filter(deleted->deleted)
		.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io())		
		.doOnNext(n->server.deleteAssay(getRefAssay().getRawAssayId()))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(n->editOper.reset())
		.doOnNext(n->UICoordinator.getInstance().hideWaitingMasker())		
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to delete assay", ex);}
		)
		.retry()
		.subscribe();
    }
}

