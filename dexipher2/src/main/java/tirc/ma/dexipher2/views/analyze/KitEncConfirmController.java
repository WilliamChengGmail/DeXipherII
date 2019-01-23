package tirc.ma.dexipher2.views.analyze;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.util.Pair;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncCandidate;

public class KitEncConfirmController implements IChildWindowContent {
	
	private static final Logger logger = LoggerFactory.getLogger(KitEncConfirmController.class);
	
	private ObservableList<KitEncChoiceItem> kitEncTableData = FXCollections.observableArrayList();
	private Map<Integer,KitEncCandidate> kitConfirmData;
	
	private String assayId; 
	private EAnalyzerType type;
	
    @FXML
    private Label lb_title;

    @FXML
    private TableView<KitEncChoiceItem> tbl_kit;

    @FXML
    private TableColumn<KitEncChoiceItem, String> tcol_sample;

    @FXML
    private TableColumn<KitEncChoiceItem, String> tcol_wells;

    @FXML
    private TableColumn<KitEncChoiceItem, Integer> tcol_options;
   
    @FXML
    private TableColumn<KitEncChoiceItem, String> versionTableColumn;  //#364 - v6/v7 coexistence

    @FXML
    private Button btn_confirm;

    @FXML
    private Button btn_cancel;
        
    @FXML
    private AnchorPane rootPane;
    
    
    private PublishSubject<Boolean> resultSubject = PublishSubject.create(); 
    
	@FXML
	private void initialize() {		
		init_tbl_kit();				
		init_language();
		registerAction_btn_confirm();
		registerAction_btn_cancel();				
	}

	private void init_language() {
		lb_title.textProperty().bind(I18N.createStringBinding("kit_confirm.information"));
		tcol_sample.textProperty().bind(I18N.createStringBinding("kit_confirm.col.sample"));
		tcol_wells.textProperty().bind(I18N.createStringBinding("kit_confirm.col.wells"));
		tcol_options.textProperty().bind(I18N.createStringBinding("kit_confirm.col.kit_lot_number"));
		//#364 - v6/v7 coexistence
		versionTableColumn.textProperty().bind(I18N.createStringBinding("kit_confirm.col.version")); 
		btn_confirm.textProperty().bind(I18N.createStringBinding("kit_confirm.confirm_btn"));
		btn_cancel.textProperty().bind(I18N.createStringBinding("kit_confirm.cancel_btn"));		
	}

	public PublishSubject<Boolean> getResultSubject() {
		return this.resultSubject;
	}
	
	// 移除不必要的lot number項目
	private void prepareResultData() {
		kitEncTableData.forEach(tbItem->{	
			List<KitEnc> kitEncList = tbItem.getKitEncList(); 
			if (null != kitEncList && kitEncList.size()>1) {
				KitEnc enc = tbItem.getKitEncList(tbItem.indexProperty().get());			
				logger.debug("kitCandidate sample:{}, kitEnc:{}-{}",
					tbItem.nameProperty().get(),
					enc.getKitName(), 
					enc.getLotNumber());			
				//只保留選擇的項目
				kitEncList.clear();
				kitEncList.add(enc);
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
		JavaFxObservable.actionEventsOf(btn_confirm)
		.doOnNext(ae->workspace.removeChildWindow(this))
		.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io())
		.doOnNext(ae->prepareResultData())
		.doOnNext(ae->showResultData())
		.doOnNext(ae->{			
			ServerManager server = UICoordinator.getInstance().getServerManager();
			server.createKitAssay(assayId, type, kitConfirmData);			
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(ae->UICoordinator.getInstance().hideWaitingMasker())
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, null, ex);
		})
		.subscribe(ae->{
			resultSubject.onNext(true);
		});		
	}
	

	private void registerAction_btn_cancel() {
		JavaFxObservable.actionEventsOf(btn_cancel)
		.doOnNext(ae->workspace.removeChildWindow(this))
		.subscribe();
	}

	private void init_tbl_kit() {
		tcol_sample.setCellValueFactory(v->v.getValue().nameProperty());
		tcol_wells.setCellValueFactory(v->v.getValue().wellsProperty());
		tcol_options.setCellValueFactory(v->v.getValue().indexProperty().asObject()); // value
		tcol_options.setCellFactory(c->new LotNumbersValueCell()); // how to render
		versionTableColumn.setCellValueFactory(v->v.getValue().versionProperty()); //#364 - v6/v7 coexistence
		tbl_kit.setItems(kitEncTableData);
	}
		
	public void load(String assayId, EAnalyzerType type, Map<Integer,KitEncCandidate> kitConfirmData) {
		this.assayId = assayId;
		this.type = type;
		this.kitConfirmData = kitConfirmData;
		logger.debug("kitEncCandidate size:{}, map:{}", kitConfirmData.size(), kitConfirmData);
		logger.debug("keys:{}", kitConfirmData.keySet());
		logger.debug("values: {}", kitConfirmData.values());
		
		kitConfirmData.values().forEach(item->{
			//logger.debug("mapItem: {}", item);
			KitEncChoiceItem kitEncItem = new KitEncChoiceItem();
			kitEncItem.load(item);
			kitEncTableData.add(kitEncItem);
			logger.debug("KitEncChoiceItem:{}", kitEncItem);
		});		
	}
	
	class LotNumbersValueCell extends TableCell<KitEncChoiceItem, Integer> {
		
		private final ChoiceBox<String> cbList = new ChoiceBox<>();
		{
			cbList.setMaxWidth(Double.MAX_VALUE);
			
			JavaFxObservable.valuesOf(cbList.valueProperty())
			.doOnComplete(()->{
				System.out.println("!!!!!completed");
			})
			.doOnDispose(()->{
				System.out.println("!!!!disposed");
			})
			.subscribe(item->{
				KitEncChoiceItem kitItem = (KitEncChoiceItem)this.getTableRow().getItem();
				kitItem.indexProperty().set(cbList.getSelectionModel().getSelectedIndex());
			});			
		}
		
		public LotNumbersValueCell() {
			super();
		}
		
	    @Override
	    protected void updateItem(Integer idx, boolean empty) {
	        super.updateItem(idx, empty);

	        KitEncChoiceItem kitItem = (KitEncChoiceItem)this.getTableRow().getItem();

	        if (empty || idx == null || kitItem==null) {
	            setGraphic(null);
	        } else {	        	
	        	List<String> options = kitItem.getOptions();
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
        
	@Override
	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
		
	}

	@Override
	public Node getContentNode() {
		return this.rootPane;
	}

	@Override
	public void onWindowAdded() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int onWindowRemoved() {
		// TODO Auto-generated method stub
		return 0;
	}
	
}
