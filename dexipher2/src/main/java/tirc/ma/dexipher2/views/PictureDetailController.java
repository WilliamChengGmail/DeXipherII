package tirc.ma.dexipher2.views;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.BeadConvUtil;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.reader.CalibrationParameter;

public class PictureDetailController implements IChildWindowContent {
	
	public static String FXML_PATH = "fxml/PictureDetail.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(PictureDetailController.class);
  
    @FXML
    private StackPane root_pane;
	
    @FXML
    private ToggleGroup imageTypeGroup;
    @FXML
    private RadioButton brImageButton;
    @FXML
    private RadioButton fluImage1Button; 
    @FXML
    private RadioButton fluImage2Button;
    
    @FXML
    private TableView<BeadInfoWrapper> piCodeTable;
    @FXML
	private TableColumn<BeadInfoWrapper, Boolean> selectCol;	
    @FXML
	private TableColumn<BeadInfoWrapper, String> idCol;
    @FXML
	private TableColumn<BeadInfoWrapper, String> posCol;
    @FXML
	private TableColumn<BeadInfoWrapper, String> mfiCol;
    @FXML
	private TableColumn<BeadInfoWrapper, String> versionTableColumn; //#364 - v6/v7 coexistence
    @FXML
    private Pane frameImagePane;
    @FXML
    private TitledPane imgPane;
    
    
    private ObservableList<BeadInfoWrapper> beadWrapperList;
    private CheckBox selectAllChkBox = new CheckBox();
    
    private ImageView frameImageView = new ImageView();
    
	private String rawAssayId;
	private int wellIdx;
	private int frameIdx;
    
	@FXML
	private void initialize() {
		logger.debug("PictureDetailController initialize");		

		init_PicturePane();
		init_BeadPane();

		registerAction_frameImagePane();
		registerAction_selectAllChkBox();
		registerAction_imageTypeGroup();
		
		piCodeTable.setPlaceholder(new Label(""));
				
		//#602 - 視窗多國語系修改
		idCol.textProperty().bind(I18N.createStringBinding("assays.report.ncode_number_tablecolumn"));
		posCol.textProperty().bind(I18N.createStringBinding("common.position"));
		mfiCol.textProperty().bind(I18N.createStringBinding("assays.report.mfi_tablecolumn"));
		imgPane.textProperty().bind(I18N.createStringBinding("common.image"));
		brImageButton.textProperty().bind(I18N.createStringBinding("common.bright_image"));
		fluImage1Button.textProperty().bind(I18N.createStringBinding("common.mfi_image", 1));
		fluImage2Button.textProperty().bind(I18N.createStringBinding("common.mfi_image", 2));
		
		
	}

	public void resizeMark(BeadInfoWrapper wrapper) {
		
		Rectangle mark = wrapper.getMark();
		
		if (null==frameImageView.getImage()) return;
		
		double image_orig_w = frameImageView.getImage().getWidth();
		double image_orig_h = frameImageView.getImage().getHeight();
		double image_w = frameImageView.getFitWidth();
		double image_h = frameImageView.getFitHeight();
		
		double mark_w = image_w/24;
		double mark_h = mark_w;
		
		double x = wrapper.getCx()*image_w/image_orig_w-mark_w/2;
		double y = wrapper.getCy()*image_h/image_orig_h-mark_h/2;
		
		mark.setWidth(mark_w);
		mark.setHeight(mark_h);
		mark.relocate(x+frameImageView.getLayoutX(), y+frameImageView.getLayoutY());
				
	}
	
	private BeadInfoWrapper createBeadInfoWrapper(BeadInfo bead) {
    	BeadInfoWrapper wrapper = new BeadInfoWrapper();
    	wrapper.setPiCode(String.valueOf(bead.getId()));
    	wrapper.setCx(bead.getCx());
    	wrapper.setCy(bead.getCy());
    	wrapper.setPos(bead.getPos());    	
		Rectangle mark = wrapper.getMark();
		frameImagePane.getChildren().add(mark);				
		registerAction_beadInfoWrapper(wrapper);					
		return wrapper;
	}
	
	private BeadInfoWrapper createBeadInfoWrapper(Bead bead, CalibrationParameter calibParam, ERecognitionVersion wellVersion) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		BeadInfoWrapper wrapper = new BeadInfoWrapper();
		
		wrapper.setCx(bead.getX());
		wrapper.setCy(bead.getY());
		
		double mfi = BeadConvUtil.getMfiValue(bead);
		double calib_mfi = calibParam.calibrate(mfi);
		wrapper.setMfiValue((int)calib_mfi);
		
		String piCode = server.bead2PiCode(bead.getBeadCode(), bead.getVersion()); //#364 - v6/v7 coexistence
		wrapper.setPiCode(piCode);
		wrapper.setPos(bead.getBeadIdx());
		
		//#364 - v6/v7 coexistence
		wrapper.setVersion(AssayConvUtil.getMicroDiscVersion(bead.getVersion())); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
	
		Rectangle mark = wrapper.getMark();

		frameImagePane.getChildren().add(mark);
				
		registerAction_beadInfoWrapper(wrapper);			
		
		return wrapper;
	}
	

	public void setFrameData(Image image, List<BeadInfo> beadData) {
		brImageButton.setDisable(true);
		fluImage1Button.setDisable(true); 
	    fluImage2Button.setDisable(true);
	    this.frameImageView.setImage(image);
	    
	    for (BeadInfo bead: beadData) {
	    	BeadInfoWrapper beadWrapper = createBeadInfoWrapper(bead);
	    	beadWrapperList.add(beadWrapper);
	    }
	}
		
	
	public void setFrameData(String rawAssayId, int wellIdx, int frameIdx, CalibrationParameter calibParam, ERecognitionVersion wellVersion, Map<String, List<Bead>> beadData) {
		this.rawAssayId = rawAssayId;
		this.wellIdx = wellIdx;
		this.frameIdx = frameIdx;
		
		beadData.forEach((beadId, beads)->{
			for (Bead bead: beads) {
				if (bead.getFrameIdx()==frameIdx) {
					BeadInfoWrapper beadWrapper = createBeadInfoWrapper(bead, calibParam, wellVersion);
					beadWrapperList.add(beadWrapper);		
				}
			}
		});
		brImageButton.setSelected(true);
	}
	
	private void resizeFrameImage() {		
		
		final double ratio = 1.33718; // width|height ratio
		double w = frameImagePane.getWidth();
		double h = frameImagePane.getHeight();

		System.out.println(w+","+h);
		if (w<=0||h<=0) return;
		
		double new_w = w;
		double new_h = h;
		
		if ( new_w/ratio > new_h) new_w = new_h*ratio;
		else new_h = new_w/ratio;
		
		frameImageView.setFitWidth(new_w);
		frameImageView.setFitHeight(new_h);
		
		double x = (w-new_w)/2;
		double y = (h-new_h)/2;
		frameImageView.relocate(x, y);
		
	}
	
	private void init_PicturePane() {

		frameImagePane.getChildren().add(frameImageView);
		
    	JavaFxObservable.valuesOf(frameImagePane.widthProperty())
    	.subscribe(v->resizeFrameImage());

    	JavaFxObservable.valuesOf(frameImagePane.heightProperty())
		.subscribe(v->resizeFrameImage());
	
	}
	
	private void init_BeadPane() {
		
		piCodeTable.setEditable(true);
		
		selectCol.setCellValueFactory(v->v.getValue().selectedProperty());
		selectCol.setCellFactory(CheckBoxTableCell.forTableColumn(selectCol));
		//Use box as column header
		selectCol.setGraphic(selectAllChkBox);
		
		//idCol.textProperty().setValue("πCode No.");
		idCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getPiCode()));

		//posCol.textProperty().setValue("Position");
		posCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getPos())));
		
		//mfiCol.textProperty().setValue("MFI");
		mfiCol.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getMfiValue())));
		
		//#364 - v6/v7 coexistence
		versionTableColumn.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getVersion())));
		
		beadWrapperList = FXCollections.observableArrayList(new ArrayList<BeadInfoWrapper>());		
		piCodeTable.setItems(beadWrapperList);
				
	}	

    private void registerAction_selectAllChkBox() {
		// listener for header's checkbox		
		JavaFxObservable.actionEventsOf(selectAllChkBox)
		.subscribe(ae->{
			CheckBox chkbox = (CheckBox)ae.getSource();
			beadWrapperList.forEach(item->{
				item.selectedProperty().set(chkbox.isSelected());
			});
		});
	}

	private void registerAction_frameImagePane() {
		// click bead on image
		JavaFxObservable.eventsOf(frameImagePane, MouseEvent.MOUSE_CLICKED)
		.map(e->{
			Optional<BeadInfoWrapper> beadInfoWrapper = beadWrapperList.stream()
			.filter(bead->bead.contains(e.getX(),e.getY()))
			.findFirst();
			return beadInfoWrapper;
		})
		.subscribe(optional->{
			if (optional.isPresent()) {
				BeadInfoWrapper wrapper = optional.get();
				wrapper.selectedProperty().set(true);
				piCodeTable.getSelectionModel().select(wrapper);
				piCodeTable.scrollTo(wrapper);
			} else {
				piCodeTable.getSelectionModel().clearSelection();
			}
		});		
	}
	
	private void registerAction_beadInfoWrapper(BeadInfoWrapper wrapper) {
		Rectangle mark = wrapper.getMark();

		// listen checkbox selected event
		JavaFxObservable.valuesOf(wrapper.selectedProperty()) 
		.subscribe(selected->{
							
			if (!selected) {
				selectAllChkBox.setSelected(false);
			} else {
				resizeMark(wrapper);
			}				
			mark.setVisible(selected);
		});
		
		JavaFxObservable.valuesOf(frameImagePane.widthProperty())
    	.subscribe(v->resizeMark(wrapper));
		
    	JavaFxObservable.valuesOf(frameImagePane.heightProperty())
		.subscribe(v->resizeMark(wrapper));	

	}
	
	private void registerAction_imageTypeGroup() {
		JavaFxObservable.valuesOf(imageTypeGroup.selectedToggleProperty())
		.subscribe(v->{
			ServerManager server = UICoordinator.getInstance().getServerManager();
			
			InputStream is = null;
			
			if (v==fluImage1Button) {
				is = server.getFrameImage(rawAssayId, wellIdx, frameIdx, EFrameType.F1);
			} else if (v==fluImage2Button) {
				is = server.getFrameImage(rawAssayId, wellIdx, frameIdx, EFrameType.F2);
			} else {
				is = server.getFrameImage(rawAssayId, wellIdx, frameIdx, EFrameType.WL);
			}
			if (null != is) {
				frameImageView.setImage( new Image(is));
				is.close(); //bug fix - stream should be closed
			}
		});
	}
	
	public void reset() {
		this.imageTypeGroup.selectToggle(null);
		frameImagePane.getChildren().removeIf(item-> item != frameImageView);
		this.beadWrapperList.clear();
	}
    
    class BeadInfoWrapper {
    	private BooleanProperty selected = new SimpleBooleanProperty(Boolean.FALSE);
    	private Rectangle mark = new Rectangle();    	
    	private String piCode = "";
    	private int mfiValue = 0;
    	private int pos = 0;
		private long cx=0;
		private long cy=0;
		private String version = "";  //#364 - v6/v7 coexistence
    	 
    	public BeadInfoWrapper() {
    		mark.setFill(null);
    		mark.setStroke(Color.RED);
    		mark.setStrokeWidth(2.0);
    		mark.setVisible(false);    		    		    		
    	}
    	
    	public BooleanProperty selectedProperty() {
    		return selected;
    	}
    	public void setPiCode(String piCode) {
    		this.piCode = piCode;
    	}
    	public String getPiCode() {
    		return piCode;
    	}
    	
    	public Rectangle getMark() {
    		return mark;
    	}
    	

    	public boolean contains(double x, double y) {
    		return x >= mark.getLayoutX() && y >= mark.getLayoutY() && x <= mark.getLayoutX() + mark.getWidth() && y <= mark.getLayoutY() + mark.getHeight();
    	}
    	
    	public int getMfiValue() {
    		return mfiValue;
    	}
    	
		public void setMfiValue(int mfiValue) {
			this.mfiValue = mfiValue;
		}
		
    	public long getCx() {
			return cx;
		}

		public void setCx(long cx) {
			this.cx = cx;
		}

		public long getCy() {
			return cy;
		}

		public void setCy(long cy) {
			this.cy = cy;
		}		
    	public int getPos() {
			return pos;
		}

		public void setPos(int pos) {
			this.pos = pos;
		}
		 //#364 - v6/v7 coexistence
		public String getVersion() {
			return version;
		}
		
		public void setVersion(String version) {
			this.version = version;
		}
    }

	//====================================================
	//
	// implement IChildWindowContent interface
	//
	//====================================================	
	private Workspace workspace;
        
	//@Override
	//public void setWorkspace(Workspace workspace) {
	//}

	@Override
	public Node getContentNode() {
		return this.root_pane;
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
	
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static PictureDetailController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		PictureDetailController controller = loader.<PictureDetailController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
