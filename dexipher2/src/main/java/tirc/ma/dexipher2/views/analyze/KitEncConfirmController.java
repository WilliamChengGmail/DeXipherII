package tirc.ma.dexipher2.views.analyze;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.KitEncDecoder;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.reader.Plate96Info;
import tirc.ui.controls.InputHelper;

public class KitEncConfirmController implements IChildWindowContent {
	
	private static final Logger logger = LoggerFactory.getLogger(KitEncConfirmController.class);
	
	private ObservableList<KitEncChoiceItem> kitEncTableData = FXCollections.observableArrayList();
	private Map<Integer,KitEncCandidate> kitConfirmData;
	
	private String assayId; 
	private EAnalyzerType type;
	
    //@FXML
    //private Label lb_title;

    @FXML
    private TableView<KitEncChoiceItem> tbl_kit;

    @FXML
    private TableColumn<KitEncChoiceItem, String> tcol_sample;

    @FXML
    private TableColumn<KitEncChoiceItem, String> tcol_wells;
    
    //#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
    @FXML
    private TableColumn<KitEncChoiceItem, Integer> kitNameCol;

    @FXML
    private TableColumn<KitEncChoiceItem, String> lotNumberCol;

    //@FXML
    //private TableColumn<KitEncChoiceItem, String> versionTableColumn;  //#364 - v6/v7 coexistence
    
    @FXML
    private Button btn_confirm;

    @FXML
    private Button btn_cancel;
    
    //#515 - [CR20190417-1.6.5] Add an "Import Enc file" button    
    @FXML
    private Button importBtn;
    
        
    @FXML
    private AnchorPane rootPane;
    
    
    private PublishSubject<Boolean> resultSubject = PublishSubject.create(); 
    
	@FXML
	private void initialize() {		
		init_tbl_kit();				
		init_language();
		registerAction_btn_confirm();
		registerAction_btn_cancel();	
		registerAction_importBtn();
	}


	private void init_language() {
		//lb_title.textProperty().bind(I18N.createStringBinding("kit_confirm.information"));
		tcol_sample.textProperty().bind(I18N.createStringBinding("kit_confirm.col.sample"));
		tcol_wells.textProperty().bind(I18N.createStringBinding("kit_confirm.col.wells"));
		//#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
		kitNameCol.textProperty().bind(I18N.createStringBinding("kit_confirm.col.kit_name"));
		lotNumberCol.textProperty().bind(I18N.createStringBinding("kit_confirm.col.lot_number"));
		//#364 - v6/v7 coexistence
		//versionTableColumn.textProperty().bind(I18N.createStringBinding("kit_confirm.col.version")); 
		btn_confirm.textProperty().bind(I18N.createStringBinding("kit_confirm.confirm_btn"));
		btn_cancel.textProperty().bind(I18N.createStringBinding("kit_confirm.cancel_btn"));
		//#515 - [CR20190417-1.6.5] Add an "Import Enc file" button
		importBtn.textProperty().bind(I18N.createStringBinding("kit_confirm.import_btn"));
	}

	public PublishSubject<Boolean> getResultSubject() {
		return this.resultSubject;
	}
	
	// 移除不必要的lot number項目
	//#596 - CR20200206 - enhance kit mapping check
	private void prepareResultData() {
		kitEncTableData.forEach(tbItem->{	
			List<KitEnc> kitEncList = tbItem.getKitEncList(); 
			if (null != kitEncList && kitEncList.size()>1) {
				KitEnc enc = tbItem.getKitEncList(tbItem.indexProperty().get());
				/*
				logger.debug("kitCandidate sample:{}, kitEnc:{}-{}",
					tbItem.nameProperty().get(),
					enc.getKitName(), 
					enc.getLotNumber());			
				 */				
				//#596 - CR20200206 - enhance kit mapping check
				tbItem.getKitEncCandidate().setMappingKitEncId(enc.getId());
			}
		});
	}

	private void showResultData() {		
		for (Entry<Integer, KitEncCandidate> i: kitConfirmData.entrySet()) {
			KitEncCandidate candidate = i.getValue();
			candidate.getKitEncList().forEach(kitEnc->{
				logger.debug("sample:{} kitEnc({}-{})",
						candidate.getWellType().name()+"#"+candidate.getWellSN(), 						
						kitEnc.getKitName(),
						kitEnc.getLotNumber());
			});			
		}
	}
	
	private void registerAction_btn_confirm() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		JavaFxObservable.actionEventsOf(btn_confirm)
		.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io())
		.doOnNext(ae->prepareResultData())
		//.doOnNext(ae->showResultData())
		.flatMap(ae->{			
			//#596 - CR20200206 - enhance kit mapping check
			List<KitEncAnalysis> list = server.analyzeKitAssay(kitConfirmData, type); 
			return Observable.just(1)
				.observeOn(JavaFxScheduler.platform())
				.map(n->showWarnDialog(list, kitConfirmData, true))
				.observeOn(Schedulers.io())
				.doOnNext(bCreated->{
					if (bCreated) {
						server.createKitAssay(assayId, type, kitConfirmData);
					}
				});
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(bCreated->UICoordinator.getInstance().hideWaitingMasker())
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, null, ex);
		})
		.retry()
		.subscribe(bCreated->{
			if (bCreated) {
				workspace.removeChildWindow(this);
				resultSubject.onNext(true);
			}
		});		
	}
	

	private void registerAction_btn_cancel() {
		JavaFxObservable.actionEventsOf(btn_cancel)
		.doOnNext(ae->workspace.removeChildWindow(this))
		.subscribe();
	}


	private void registerAction_importBtn() {
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
    	JavaFxObservable.actionEventsOf(importBtn)
    	.observeOn(JavaFxScheduler.platform())
    	.map(ae->DialogUtil.openFileChooser(
    			I18N.get("filedialog.title.import_enc"), //#393: 多國語言修正
    			"*.enc", 
    			"Import files (*.enc)"))
    	.filter(optional->optional.isPresent())
    	.map(optional->optional.get())
    	.observeOn(Schedulers.io())
    	.doOnNext(file->{
    		KitEnc item = KitEncDecoder.decode(file);
			String id = server.createKitENC(item);
			InputStream is = new FileInputStream(file);
			server.uploadKitEnc(id, is);
			is.close();			
    	})
    	// reload
    	//#596 - CR20200206 - enhance kit mapping check
    	.map(file->server.checkKitAssayExisted(this.assayId, this.type))     	
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->DeXipherUtil.logAndShowErrorDialog(logger, "failed to import kit enc file", ex))
    	.retry()
		.subscribe(map->{
			this.load(this.assayId, this.type, map);
		});
	}
	
	private void init_tbl_kit() {
		tcol_sample.setCellValueFactory(v->v.getValue().nameProperty());
		tcol_wells.setCellValueFactory(v->v.getValue().wellsProperty());
		
		//#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
		kitNameCol.setCellValueFactory(v->v.getValue().indexProperty().asObject()); // value
		kitNameCol.setCellFactory(c->new LotNumbersValueCell(this)); // how to render
		//#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
		lotNumberCol.setCellValueFactory(v->v.getValue().lotNumberProperty());

		//versionTableColumn.setCellValueFactory(v->v.getValue().versionProperty()); //#364 - v6/v7 coexistence
		
		tbl_kit.setItems(kitEncTableData);
	}
	
	public void checkUserSelection() {
		
		boolean ready = true;
		for (int i=0; i<kitEncTableData.size(); i++) {
			KitEncChoiceItem item = kitEncTableData.get(i);
			if (item.getOptions().size()<2) continue;
			if (item.indexProperty().get()<0) {
				ready = false;	
				break;
			}
		}
				
		this.btn_confirm.setDisable(!ready);
		
	}
		
	//#596 - CR20200206 - enhance kit mapping check
	public void load(String assayId, EAnalyzerType type, KitEncMappingSummary summary) {
		this.assayId = assayId;
		this.type = type;
		//#596 - CR20200206 - enhance kit mapping check
		this.kitConfirmData = summary.getCandidateMap(); 
		//logger.debug("kitEncCandidate size:{}, map:{}", kitConfirmData.size(), kitConfirmData);
		//.debug("keys:{}", kitConfirmData.keySet());
		//logger.debug("values: {}", kitConfirmData.values());
		
		kitEncTableData.clear();
				
		kitConfirmData.values().forEach(item->{
			//logger.debug("mapItem: {}", item);
			KitEncChoiceItem kitEncItem = new KitEncChoiceItem();
			kitEncItem.load(item);
			kitEncTableData.add(kitEncItem);
			//logger.debug("KitEncChoiceItem:{}", kitEncItem);
		});		
		
		kitEncTableData.sort((a, b)->{
			int ret = KitEncChoiceItem.compare(a, b);
			return ret;
		});
		
		checkUserSelection();
		
		//#595 - Kit Confirm畫面, 若有well沒有對到ENC時,跳出一個dialog提示User,避免若是well落在顯示範圍外時, User會沒有注意到
		Platform.runLater(()->{
			showWarnDialog(summary); //#596 - CR20200206 - enhance kit mapping check
		});
	
	}
	
	//#595 - Kit Confirm畫面, 若有well沒有對到ENC時,跳出一個dialog提示User,避免若是well落在顯示範圍外時, User會沒有注意到
	//#596 - CR20200206 - enhance kit mapping check
	private void showWarnDialog(KitEncMappingSummary summary ) {
		showWarnDialog(summary.getAnalysisList(), summary.getCandidateMap(), false);		
	}
	//#596 - CR20200206 - enhance kit mapping check
	private boolean showWarnDialog(List<KitEncAnalysis> kitMappingList, Map<Integer,KitEncCandidate> kitConfirmData, boolean confirmMode) {

		List<Integer> unknownWells = new ArrayList<>();
		List<Integer> errorWells = new ArrayList<>();
				
		if (confirmMode) {
			kitConfirmData.values().forEach(item->{					
				if ("UNKNOWN".equalsIgnoreCase(item.getMappingKitEncId())) {
					unknownWells.addAll(item.getWellIdxSet());
				} else if ("ERROR".equalsIgnoreCase(item.getMappingKitEncId())) {
					errorWells.addAll(item.getWellIdxSet());			
				} 		
			});		
		} else {
			kitConfirmData.values().forEach(item->{			
				if ("UNKNOWN".equalsIgnoreCase(item.getId())) {
					unknownWells.addAll(item.getWellIdxSet());
				} else if ("ERROR".equalsIgnoreCase(item.getId())) {
					errorWells.addAll(item.getWellIdxSet());			
				} else if (null==item.getKitEncList() || item.getKitEncList().isEmpty()) {
					unknownWells.addAll(item.getWellIdxSet());				
				} 			
			});		
		}
		
		//#596 - CR20200206 - enhance kit mapping check
		if (0!=kitMappingList.size() || !unknownWells.isEmpty() || !errorWells.isEmpty()) { 	
			Collections.sort(unknownWells);
			Collections.sort(errorWells);
			
			List<String> unknownWellNames = unknownWells.stream().sorted()
			.map(idx->Plate96Info.Index2Name(idx))
			.collect(Collectors.toList());

			List<String> errorWellNames = errorWells.stream().sorted()
			.map(idx->Plate96Info.Index2Name(idx))
			.collect(Collectors.toList());

			KitMappingWarnDialog dialog = new KitMappingWarnDialog(confirmMode);
			//#596 - CR20200206 - enhance kit mapping check
			dialog.init(this.type, kitMappingList, unknownWellNames, errorWellNames);
			return dialog.show();
		}	
		
		return false;
		
	}
	
	class LotNumbersValueCell extends TableCell<KitEncChoiceItem, Integer> {
		private KitEncConfirmController controller;
		
		//private final ChoiceBox<String> cbList = new ChoiceBox<>();
		private final ComboBox<String> cbList = new ComboBox<>();
		{
			cbList.setMaxWidth(Double.MAX_VALUE);
			cbList.setMaxHeight(Double.MAX_VALUE);
			
			JavaFxObservable.valuesOf(cbList.valueProperty())
			.doOnComplete(()->{})
			.doOnDispose(()->{})
			.subscribe(e->{				
				int idx = cbList.getSelectionModel().getSelectedIndex();
				if (idx>=0) {
					KitEncChoiceItem kitItem = (KitEncChoiceItem)this.getTableRow().getItem();
					kitItem.indexProperty().set(idx);
					//#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
					KitEnc enc = kitItem.getKitEncList(idx);
					kitItem.lotNumberProperty().set(enc.getLotNumber());
				}
				controller.checkUserSelection();
			});			
		}
		
		public LotNumbersValueCell(KitEncConfirmController controller) {
			super();
			this.controller = controller;
			InputHelper.addInputCheckStyle(cbList);
		}
		
	    @Override
	    protected void updateItem(Integer idx, boolean empty) {
	        super.updateItem(idx, empty);

	        KitEncChoiceItem kitItem = (KitEncChoiceItem)this.getTableRow().getItem();
	        
	        InputHelper.showInputCheckErrorStyle(cbList, false);
	        
	        if (empty || idx == null || kitItem==null) {
	            setGraphic(null);
	        } else {	    
	        	List<String> options = kitItem.getOptions();
	        	//#602 - 視窗多國語系修改
	        	for (int i=0; i<options.size(); i++) {
	        		String v = options.get(i);
	        		if ("UNKNOWN".equals(v)) {
	        			options.set(i, I18N.get("kit_confirm.unknown"));
	        		} else if ("ERROR".equals(v)) {
	        			options.set(i, I18N.get("dialog.title.error"));
	        		}
	        	}
	        	
	        	int size = options.size();
	        	switch(size) {
	        	case 0:
	        		setText(null);
	        		setGraphic(null);
	        		break;
	        	case 1:
	        		setText(options.get(0));
	        		setGraphic(null);
	        		break;
	        	default:
	        		cbList.getItems().clear();
	        		cbList.getItems().addAll(options);
	        		cbList.getSelectionModel().select(idx);
	        		setText(null);
		            setGraphic(cbList);		
		            InputHelper.showInputCheckErrorStyle(cbList, (idx<0));
		            break;
	        	}
	        }
	    }		
	}

	/****************************************************
	private void loadTestData() {
		
		Map<String,KitEncCandidate> data = new HashMap<>();
		
		KitEncCandidate c1 = new KitEncCandidate();
		c1.setId("001");
		c1.setKitEncName("kitA");
		Map<String,String> lotNumbers1 = new HashMap<>();
		lotNumbers1.put("250", "20180607");
		lotNumbers1.put("251", "20180610");
		c1.setLotNumberMap(lotNumbers1);
		List<Integer> wells = new ArrayList<>();
		wells.add(0);
		wells.add(1);
		wells.add(2);
		c1.setWellIdxSet(wells.stream().collect(Collectors.toSet()));
		
		data.put(c1.getId(), c1);

		KitEncCandidate c2 = new KitEncCandidate();
		c2.setId("002");
		c2.setKitEncName("kitB");
		Map<String,String> lotNumbers2 = new HashMap<>();
		lotNumbers2.put("350", "20180607");
		c2.setLotNumberMap(lotNumbers2);
		List<Integer> wells2 = new ArrayList<>();
		wells2.add(30);
		wells2.add(31);
		wells2.add(32);
		c2.setWellIdxSet(wells2.stream().collect(Collectors.toSet()));
		
		data.put(c2.getId(), c2);

		load(data);
		
	}
	****************************************************/
	public Pane getRootPane() {
		return this.rootPane;
	}
	public static KitEncConfirmController create() {
		FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/KitEncConfirm.fxml");
		if (null != loader) {			
			try {				
				Pane pane = (Pane)loader.load();
				KitEncConfirmController confirmController = loader.<KitEncConfirmController>getController();
				return confirmController;
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;
	}
	
	//====================================================
	//
	// implement IChildWindowContent interface
	//
	//====================================================	
	private Workspace workspace;
//	@Override
//	public void setWorkspace(Workspace workspace) {
//		this.workspace = workspace;
//		
//	}

	@Override
	public Node getContentNode() {
		return this.rootPane;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
	}

	@Override
	public int onWindowRemoved() {
		// TODO Auto-generated method stub
		return 0;
	}
	
}
