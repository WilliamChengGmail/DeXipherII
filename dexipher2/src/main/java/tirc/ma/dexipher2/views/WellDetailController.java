package tirc.ma.dexipher2.views;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.PhotoGridPane;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.AssayReportExcel;
import tirc.ma.dexipher2.tools.BeadConvUtil;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.EWellScope;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.User;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.ReaderManager;


public class WellDetailController implements IChildWindowContent {
	
	public static String FXML_PATH = "fxml/WellDetail.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(WellDetailController.class);
  
    @FXML
    private StackPane root_pane;

    @FXML
    private Button exportWell_button;
    
    @FXML
    private TitledPane thumbTitledPane;
    
    @FXML
    private StackPane thumbPane;
    
    @FXML
    private TableView<BeadDist> piCodeTable; 
    
    @FXML
    private TableColumn<BeadDist, String> codeCol;
    
    @FXML
    private TableColumn<BeadDist, String> countCol;
    
    @FXML
	private TableColumn<BeadDist, String> mfiCol;

    @FXML
	private TableColumn<BeadDist, String> versionTableColumn;  //#364 - v6/v7 coexistence

    @FXML 
    private RadioButton rbAllFrame;
    
    @FXML
    private RadioButton rbRadius;
    
    @FXML
    private TextField tfRadius;
    
    @FXML
    private ToggleGroup viewToggle;
    
    private PhotoGridPane photoGrid;
	private FramePattern framePattern;
	private CalibrationParameter calibParam;
	
    // bead分佈表 
    private ObservableList<BeadDist> beadDistList;   
    // 目前相關的raw assay(用於取得影像)
	private String rawAssayId;
	// 所有bead資料 (唯讀,可能包含其它well)
	private Map<String, List<Bead>> beadData = null;
	// 保留過濾後的結果
	private Map<String, List<Bead>> filteredResult = new HashMap<>();
	
	private int wellIdx;

	private ERecognitionVersion beadVersion;
    private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 

    private boolean initialized = false;

	private String assayName;
	
	//#362 - scope setting for protocol
	private Protocol protocol;
    
	@FXML
	private void initialize() {
		logger.debug("WellDetailController initialize");

		init_ThumbPane();
		init_BeadPane();		
		
		registerAction_viewToggle();
		// fix issue:#320 - Excel產生時間較長，使用者容易誤會，已加入等待畫面
		JavaFxObservable.actionEventsOf(exportWell_button)
    	.map(ae->{
    		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    		LocalDateTime now = LocalDateTime.now();
    		File file = selectFilePath("Export Data", assayName + "-well_" + Plate96Info.Index2Name(wellIdx) + "-RawReport-" + dtf.format(now) + ".xlsx");
    		return Optional.ofNullable(file);
    	})
    	.filter(file->file.isPresent())
    	.doOnNext(file->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	.doOnNext(file->{
    		//#362 - scope setting for protocol 
    		int distance = -1;
    		if (null==this.protocol) {
    			ServerManager server = UICoordinator.getInstance().getServerManager();	
    			User user = server.getLoginUser();
    			if (EViewType.RADIUS==user.getViewType()) {
    				distance = user.getRadius();
    			}
    		} else {
    			if (EWellScope.RADIUS==this.protocol.getWellScope()) {
    				distance = protocol.getRadius();
    			}
    		}
		    AssayReportExcel obj = new AssayReportExcel(file.get(), distance);
		    obj.RawReport_SingleWell_Create(wellIdx, rawAssayId, beadDistList, filteredResult, beadVersion, calibParam);
		})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(file->UICoordinator.getInstance().hideWaitingMasker())
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to export well xlsx", ex);
    	})
    	.retry()
    	.subscribe();
	}
	
    private File selectFilePath(String Title_Name, String DefaultName) {
    	FileChooser fileChooser = new FileChooser();
    	
    	//
    	fileChooser.setTitle(Title_Name);
    	fileChooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	fileChooser.setInitialFileName(DefaultName);
    	fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel files (*.xlsx)", "*.xlsx"));
    	
    	//
    	File file = fileChooser.showSaveDialog(UICoordinator.getInstance().getMainStage());
        if (file != null) {
        	logger.debug("export excel file: {}", file.getPath());
        	DeXipherPrefs.setRecentFolder(file.getParent());
            return file;
        } else {
        	return null;
        }
    } 
    
	private void updateUserViewType() {

		ServerManager server = UICoordinator.getInstance().getServerManager();
		User user = server.getLoginUser();

		//System.out.println("updateUserViewType");
		
		if (rbAllFrame.isSelected()) {
			user.setViewType(EViewType.TWENTY_ONE_FRAME);
		}
		
		if (rbRadius.isSelected()) {
			int radius = 0; 
			try { radius = Integer.valueOf(tfRadius.getText()); } catch (Exception e) {}
			user.setViewType(EViewType.RADIUS);
			user.setRadius(radius);
		}	
		
		server.updateUser(user);

	}
	
	
	private void registerAction_viewToggle() {
				
		tfRadius.getStyleClass().add("input-check");
		
		JavaFxObservable.valuesOf(rbAllFrame.selectedProperty())
		.filter(selected->initialized)
		.filter(selected->selected)
		.doOnNext(selected->tfRadius.setDisable(true))
		.doOnNext(selected->apply(-1, DeXipherSettings.BEAD_VALID_COUNT))
		.doOnNext(selected->updateUserViewType())
		.subscribe();

		JavaFxObservable.valuesOf(rbRadius.selectedProperty())
		.filter(selected->initialized)
		.filter(selected->selected)
		.doOnNext(selected->tfRadius.setDisable(false))
		.doOnNext(selected->{			
			int radius = 0;
			try {radius = Integer.valueOf(tfRadius.getText()); } catch (Exception e) {}			
			apply(radius, DeXipherSettings.BEAD_VALID_COUNT);	
		})
		.doOnNext(selected->updateUserViewType())
		.subscribe();
		
		JavaFxObservable.valuesOf(tfRadius.textProperty())
		.filter(selected->initialized)
		.map(value->{
			int radius = 0;
			try {
				radius = Integer.valueOf(value);
				tfRadius.pseudoClassStateChanged(errorCss, false);
			} catch (Exception e) {
				tfRadius.pseudoClassStateChanged(errorCss, true);
			}
			return radius;
		})
		.doOnNext(radius->apply(radius, DeXipherSettings.BEAD_VALID_COUNT))		
		.doOnNext(radius->updateUserViewType())
		.subscribe();		
		
	}

	public void reset() {
		beadData = null;
		filteredResult.clear();
		beadDistList.clear();
		photoGrid.reset();				
	}
		
	private  Observable<List<Object>> loadFrameImage(String rawAssayId, int wellIdx, int frameIdx, EFrameType type) {
		return Observable.defer(()->{
			ServerManager server = UICoordinator.getInstance().getServerManager();
			List<Object> result = new ArrayList<>();
			result.add(frameIdx);
			InputStream is = server.getFrameImage(rawAssayId, wellIdx, frameIdx, type);
			result.add(is);
			return Observable.just(result);			
		});
	}
	
	 //#364 - v6/v7 coexistence
	private BeadDist createBeadDist(String beadId, List<Bead> beads, BeadDist distAll, ERecognitionVersion ver) {
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		
		String piMaskId = server.bead2PiCode(beadId, ver); //#364 - v6/v7 coexistence
		
		BeadDist dist = new BeadDist();
		dist.setBeadId(beadId);
		dist.setPiMaskId(piMaskId);
		//#364 - v6/v7 coexistence
		dist.setVersion(AssayConvUtil.getMicroDiscVersion(ver)); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		
		for (Bead bead: beads) { 
			int frameIdx = bead.getFrameIdx();
			
			dist.getMfiList().add(BeadConvUtil.getMfiValue(bead));
			
			dist.incCount(); //更新計數												
			dist.incFrameCount(frameIdx); // 更新bead所在的frame計數
			
			distAll.incCount(); //更新總數
			distAll.incFrameCount(frameIdx); //更新frame的bead總數
		}
		
		//取得螢光值中位數
		double mfi = BeadConvUtil.getMedianMfiValue(dist.getMfiList());
		//套用校正值
		double calib_mfi = calibParam.calibrate(mfi);			

		dist.setMfi(calib_mfi);
		
		//logger.debug("bead:{} pi:{} orig-mfi:{} calib-mfi:{}", dist.getCode(), dist.getPiCode(), mfi, calib_mfi);
		
		return dist;
	}
	
	private void apply(int distance, int validCount) {		
		
		photoGrid.setAllLabel("");
		filteredResult.clear();
		beadDistList.clear();
		
		BeadDist distAll = new BeadDist();
		distAll.setBeadId("-1");
		distAll.setPiMaskId("ALL");
		distAll.setSummary(true);		
			
		//以distance, validCount 過濾beads
		beadData.forEach((beadId, beads)->{
						
			List<Bead> result = new ArrayList<>();
			
			beads.stream()
			//check distance
			.filter(bead->{ 
				if (distance<0) return true;  //ignore distance condition
				int beadDistance = BeadConvUtil.getDistance(this.framePattern, bead);
				if (beadDistance<=distance) return true; 
				return false;
			})
			.forEach(result::add);
			
			//#364 - v6/v7 coexistence
			//V6,V7 混合時，同一個beadcode可能對應到不同版本的bead，應分別處理
			Map<ERecognitionVersion, List<Bead>> versionMap = AssayConvUtil.categorizeBeadByVersion(result, this.beadVersion);
			
			versionMap.entrySet().forEach(entry->{
				ERecognitionVersion ver = entry.getKey();
				List<Bead> list = entry.getValue();
				
				//check count
				if (list.size()>=validCount) {
					
					String key = AssayConvUtil.buildBeadVersionKey(beadId, ver); //#364 - v6/v7 coexistence
					this.filteredResult.put(key, list);
					
					// 建立beadId的分佈物件
					BeadDist dist = this.createBeadDist(beadId, list, distAll, ver); //#364 - v6/v7 coexistence
					this.beadDistList.add(dist);
					
				}
			});

		});
		
		// add the very first item to data model
		this.beadDistList.add(0,distAll);			

	}
	
	public void setWellData(String assayName, String rawAssayId, int wellIdx, String frmPatternName, CalibrationParameter calibParam, ERecognitionVersion beadVersion, Map<String, List<Bead>> beadData) {
		setWellData( assayName,  rawAssayId,  wellIdx,  frmPatternName,  calibParam,  beadVersion,  beadData, null);
	}
	//#362 - scope setting for protocol 
	public void setWellData(String assayName, String rawAssayId, int wellIdx, String frmPatternName, CalibrationParameter calibParam, ERecognitionVersion beadVersion, Map<String, List<Bead>> beadData, Protocol protocol) {
		this.initialized = false;
		
		this.assayName = assayName;
		this.calibParam = calibParam;
		this.rawAssayId = rawAssayId;
		this.wellIdx = wellIdx;
		this.beadData = beadData;
		this.beadVersion = beadVersion;
		this.filteredResult.clear();
		
 		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		this.framePattern = reader.getFramePatternFactory().get(frmPatternName);
		//set well center to (0,0)
		framePattern.setCx(0);
		framePattern.setCy(0);
		//calculate each frame's position
		framePattern.calculate();
		
		// 取得frame images (multi-thread)
		List<Integer> frameIdxList = new ArrayList<>();
		for (int i: framePattern.getSequence()) { frameIdxList.add(i); }
		
		Observable.fromIterable(frameIdxList) 
		.flatMap(frameIdx->loadFrameImage(rawAssayId, wellIdx, frameIdx, EFrameType.WL).subscribeOn(Schedulers.io()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(result->{
			int frameIdx = (int)result.get(0);
			InputStream is = (InputStream)result.get(1);
			if (null != is)	photoGrid.setImage(frameIdx, new Image(is));
			photoGrid.setLable(frameIdx, "");			
		});
			
		//#362 - scope setting for protocol 
		this.protocol = protocol;
		int distance = -1;			
		if (null==protocol) {
			ServerManager server = UICoordinator.getInstance().getServerManager();	
			User user = server.getLoginUser();
			tfRadius.setText(String.valueOf(user.getRadius()));
		
			if (EViewType.RADIUS==user.getViewType()) {
				distance = user.getRadius();
				rbRadius.setSelected(true);
				tfRadius.setDisable(false);
			} else {
				rbAllFrame.setSelected(true);
				tfRadius.setDisable(true);
			}
		} else {
			tfRadius.setText(String.valueOf(protocol.getRadius()));
			if (EWellScope.RADIUS==protocol.getWellScope()) {
				distance = protocol.getRadius();
				rbRadius.setSelected(true);
			} else {
				rbAllFrame.setSelected(true);
			}
			tfRadius.setDisable(true);
			rbRadius.setDisable(true);
			rbAllFrame.setDisable(true);
		}
		
		apply(distance, DeXipherSettings.BEAD_VALID_COUNT);

		this.initialized = true;
	}
	
	private void init_ThumbPane() {

		thumbTitledPane.textProperty().set("Thumbnails");
		
		// add photo grid pane 
		createPhotoGridPane(thumbPane);
		
	}
	
	private void init_BeadPane() {

		//codeCol.textProperty().setValue("πCode No.");
		codeCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getPiMaskId())));

		//countCol.textProperty().setValue("MicroDisk Count");
		countCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getCount())));

		//mfiCol.textProperty().setValue("MFI");
		mfiCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf((int)v.getValue().getMfi())));
		
		//#364 - v6/v7 coexistence
		versionTableColumn.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getVersion()));
		
		beadDistList = FXCollections.observableArrayList(new ArrayList<BeadDist>());		
		piCodeTable.setItems(beadDistList);
		
		JavaFxObservable.valuesOf(piCodeTable.getSelectionModel().selectedItemProperty())
		.subscribe(item->{
			photoGrid.setAllLabel("0");
			for (int idx:item.getFrameCountMap().keySet()) {
				photoGrid.setLable(idx, item.getFrameCountMap().get(idx).toString());
			}
		});
		
	}
	
	private void resizePhotoGrid(StackPane photoArea) {
		final double margin = 5;
		final double ratio = 1.33718; // width|height ratio

		double w = photoArea.widthProperty().doubleValue()-margin*2;
		double h = photoArea.heightProperty().doubleValue()-margin*2;
				
		if (w<=0||h<=0) return;
		
		double new_w = w;
		double new_h = h;
		
		if ( new_w/ratio > new_h) new_w = new_h*ratio;
		else new_h = new_w/ratio;
		
		StackPane.setMargin(photoGrid, 
			new Insets((h-new_h)/2+margin, 
				(w-new_w)/2+margin,
				(h-new_h)/2+margin, 
				(w-new_w)/2+margin)
		);		

	}
	
	private void showPictureDetailDialog(int frameIdx) {

		PictureDetailController pictureDetailController = PictureDetailController.create();

		pictureDetailController.setFrameData(rawAssayId, this.wellIdx, frameIdx, calibParam, this.beadVersion,
				filteredResult);

		ChildWindow childWindow = new ChildWindow(workspace);

		// TODO: I18N
		String title = MessageFormat.format("Frame #{0}", frameIdx);
		childWindow.getTitleLabel().textProperty().set(title);

		childWindow.setContent(pictureDetailController);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.WIDTH_HEIGHT_RATIO, 1.55);
		workspace.addChildWindow(childWindow);			
				
		
	}
	
	private void createPhotoGridPane(StackPane photoArea) {
		//if (null != imgClickDisp) imgClickDisp.dispose();
		//if (null != photoGrid) photoArea.getChildren().remove(photoGrid);
		
		//System.out.println("photoArea w/h:"+photoArea.getPrefWidth()+":"+photoArea.getPrefHeight());
		
    	photoGrid = new PhotoGridPane();
    	photoGrid.init(5,5);
    	
    	photoGrid.setPadding(new Insets(2.0));
    	photoGrid.setVgap(2.0);
    	photoGrid.setHgap(2.0);
    	
    	photoArea.getChildren().add(photoGrid);	

    	JavaFxObservable.valuesOf(photoArea.widthProperty())
    	.subscribe(v->resizePhotoGrid(photoArea));

    	JavaFxObservable.valuesOf(photoArea.heightProperty())
		.subscribe(v->resizePhotoGrid(photoArea));

    	Disposable imgClickDisp = photoGrid.observeImageClick()
    		.observeOn(JavaFxScheduler.platform())
    		.subscribe(i->{
    			showPictureDetailDialog(i);
    		});    	
	}

	private File selectDirectoryPath(String Title_Name) {
    	
    	DirectoryChooser chooser = new DirectoryChooser(); 
    	
    	chooser.setTitle(Title_Name);
    	chooser.setInitialDirectory(new File("c:/"));
    	
    	File dir = chooser.showDialog(UICoordinator.getInstance().getMainStage());
        if (dir != null) {
        	 // Make sure it has the correct extension
            System.out.println("Open Directory Name : " + dir.getName());

            return dir;
        } else {
        	return null;
        }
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
		return this.root_pane;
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
    
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static WellDetailController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		WellDetailController controller = loader.<WellDetailController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}

	
}
