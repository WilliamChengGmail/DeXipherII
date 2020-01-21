package tirc.ma.dexipher2.views.assay;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.AnchorPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.plate.InsertDirection;
import tirc.ma.dexipher2.components.plate.PlateToolBarController;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ui.controls.InputHelper;

public class KitQnController extends WorkspaceController implements IAssayEditOper{

	public static String FXML_PATH = "fxml/assay/KitQn.fxml";

	private static final Logger logger = LoggerFactory.getLogger(KitQnController.class);
	
    @FXML
    private AnchorPane rootPane;
    
    private SimpleInfoController infoController;
    private AssayEditorController editorController;
    private PlateToolBarController toolbarController; 
    
    private ToggleButton standardToggleBtn;
    private ToggleButton controlToggleBtn;
    private ToggleButton sampleToggleBtn;
    private ComboBox<Integer> repNumComboBox;
    
    private TextField assayNameTextField;
    
    private Button createBtn;
    private Button abortBtn;
    private Button deleteBtn; //#537
    
    private ServerManager server;
    
    private boolean assayNameExisted = false;
    
    private QnSelectionContext selectionCtx = new QnSelectionContext();
    
    //disposables
    private Disposable assayNameTextFieldDisp;
    private Disposable dataChangedDisp;
    
    @FXML
	private void initialize() {
    	this.server = UICoordinator.getInstance().getServerManager();
    	
    	infoController = UICoordinator.createFXController(SimpleInfoController.FXML_PATH);
    	
    	assayNameTextField = infoController.getAssayNameTextField();  
    	createBtn = infoController.getCreateBtn();
    	abortBtn = infoController.getAbortBtn();
    	deleteBtn = infoController.getDeleteBtn(); //#537
    	
    	editorController = UICoordinator.createFXController(AssayEditorController.FXML_PATH);
    	editorController.setInfoPane(infoController.getRootPane()); 
    	editorController.applyLayoutTo(rootPane);
    	
    	toolbarController = editorController.getToolbar();
    	
    	sampleToggleBtn = toolbarController.getBtnT1();
    	standardToggleBtn = toolbarController.getBtnT2();
    	controlToggleBtn = toolbarController.getBtnT3();
    	repNumComboBox = toolbarController.getCbRepNum();
    	
    	//set default value
    	sampleToggleBtn.setSelected(true);    	    
    	editorController.setInsertType(WellTypeDesc.SAMPLE_WELL);
    	
    	//set selection context
    	selectionCtx.sampleDisableProperty = this.sampleToggleBtn.disableProperty();
    	selectionCtx.standardDisableProperty = this.standardToggleBtn.disableProperty();
    	selectionCtx.controlDisableProperty = this.controlToggleBtn.disableProperty();
    	selectionCtx.repNumDisableProperty = this.repNumComboBox.disableProperty();
    	selectionCtx.repNumValueProperty = this.repNumComboBox.valueProperty();
    	selectionCtx.removeDisableProperty = toolbarController.getBtnRemove().disableProperty();    	
    	editorController.setSelectionCtx(selectionCtx);    	
    	selectionCtx.init();
    	
    	init_language();
    	
    	setPrivilege();
    	
    	InputHelper.addInputCheckStyle(assayNameTextField);
    	InputHelper.setConstraint(assayNameTextField, null , UICoordinator.normalTextFeildWordLimitSize);

		toolbarController.setBtnCountText(this.standardToggleBtn, false, 0);
		toolbarController.setBtnCountText(this.controlToggleBtn, false, 0);
    	  
    	registerAction_assayNameTextField();
    	registerAction_dataChanged();
    	registerAction_wellTypeBtn();   
    	registerAction_createBtn();
    	registerAction_abortBtn();
    	
    	/***
    	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
    	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
    	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
    	 */
    	editorController.updateButtonVisibility(abortBtn, deleteBtn);
    	editorController.registerAction_deleteBtn(deleteBtn, this);
    }
    
	private void init_language() {
    	
    	toolbarController.setBtnText(sampleToggleBtn, "U", I18N.createStringBinding("quantitative.sample_btn"));
		toolbarController.setBtnText(standardToggleBtn,"S",I18N.createStringBinding("quantitative.standard_btn"));
    	toolbarController.setBtnText(controlToggleBtn,"C",I18N.createStringBinding("quantitative.control_btn"));

	}    
	
	private void setPrivilege() {
	}

	
    private void registerAction_wellTypeBtn() {
    	
    	JavaFxObservable.valuesOf(sampleToggleBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.SAMPLE_WELL);
    			this.selectionCtx.setType(WellTypeDesc.SAMPLE_WELL);
    		}
    	});
    	
    	JavaFxObservable.valuesOf(standardToggleBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.STANDARD_WELL);
    			this.selectionCtx.setType(WellTypeDesc.STANDARD_WELL);
    		}
    	});

    	JavaFxObservable.valuesOf(controlToggleBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.CONTROL_WELL);
    			this.selectionCtx.setType(WellTypeDesc.CONTROL_WELL);
    		}
    	});
	}
    
	private void registerAction_assayNameTextField() {
		
    	if (null != assayNameTextFieldDisp) assayNameTextFieldDisp.dispose();
    	
    	assayNameTextFieldDisp = JavaFxObservable.valuesOf(assayNameTextField.textProperty())
    	.observeOn(Schedulers.io())
    	.doOnNext(name->{
    		this.assayNameExisted = server.isAssayNameExisted(name);
    		editorController.touchDataChanged();
    	})
    	.doOnError(ex->logger.error("falied to check assay name", ex))
		.subscribe();		

	}
	/*
	private boolean isEmptyAssay() {
		if (!this.assayNameTextField.getText().isEmpty()) return false;
		if (!this.editorController.getSelectedItem().isEmpty()) return false;
		return true;
	}
	*/
	private void registerAction_dataChanged() {
		if (null != dataChangedDisp) dataChangedDisp.dispose();
		
		dataChangedDisp = JavaFxObservable.valuesOf(editorController.dataChangedProperty())
    	.observeOn(JavaFxScheduler.platform())
		.subscribe(e->{
			this.createBtn.setDisable(!validateData());
		});    
	}
	
	private boolean validateData() {
		
		//check assay name
		boolean nameValid = true;
		nameValid &= InputHelper.validate(this.assayNameTextField, 1);
		
		switch (editorController.getEditMode()) {
		case APPLY_PROTOCOL:
		case MODIFY:
			String origName = editorController.getRefAssay().getRawAssay().getAssayName();
			String newName = this.assayNameTextField.getText();
			if (!origName.equals(newName)) {
				nameValid &= (!this.assayNameExisted);
			}
			break;
		default:
			nameValid &= (!this.assayNameExisted);
			break;		
		}
		
		InputHelper.showInputCheckErrorStyle(assayNameTextField, !nameValid);
		
		//check the selected items on plate
		boolean plateValid = true;
		plateValid &= (!editorController.getSelectedItem().isEmpty());
		
		
		//check selection state
		boolean selectStateValid = true;
		selectStateValid &= (this.selectionCtx.getCurState()==QnSelectionContext.normalState);
			
		return nameValid & plateValid & selectStateValid;
	}
    
	private void registerAction_abortBtn() {
		JavaFxObservable.actionEventsOf(abortBtn)	
		.doOnNext(ae->reset())
		.retry()
		.subscribe();
	}
	
	private void registerAction_createBtn() {
		
		JavaFxObservable.actionEventsOf(createBtn)		
		.map(e->{
			String assayName = this.assayNameTextField.getText();
			ECreateType createType = ECreateType.MD_QUANTITATIVE;
			//#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
			EAnalyzerType analyzerType = EAnalyzerType.LAYOUT_KIT;  
			String analyzerId = "";
			
			RawAssay rawAssay = editorController.buildRawAssay(assayName, createType);
			List<AssaySample> samples = editorController.buildAssaySamples();			
			
			Object[] params = new Object[4];
			params[0] = rawAssay;
			params[1] = samples;
			params[2] = analyzerType;
			params[3] = analyzerId;
			return params;
		})
		.observeOn(Schedulers.io())
		.doOnNext(params->{
	    	//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
			if (EditMode.MODIFY==editorController.getEditMode()) {
				server.deleteAssay(editorController.getRefAssay().getRawAssayId());
			}
		})
		.map(params->{
			RawAssay rawAssay = (RawAssay) params[0];
			List<AssaySample> samples = (List<AssaySample>) params[1];
			EAnalyzerType analyzerType = (EAnalyzerType) params[2];
			String analyzerId =(String) params[3];
			
			return server.createAssay(rawAssay, analyzerType, analyzerId, samples);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(assay->reset())
		.doOnNext(editorController::gotoRunWorkspace)
		.doOnError(ex->{
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to create an assay", ex);
		})
		.retry()
		.subscribe();
	}

	//===============================================================
	//
	//  WorkspaceController 
	//
	//===============================================================
	@Override
	public void onSelected() {
		super.onSelected();
		
		// update cancel list when no data in table.
		if (0==editorController.getSampleTableSize()) {
			editorController.loadSampleTableCancerListRx().subscribe();
		}

		// #480 - [CR20190417-2.10.2] 新增 Direction 欄位
		DeXipherSettings setting = DeXipherSettings.getInstance();
		if (0 == setting.getDexipher_default_well_direction()) {
			editorController.setInsertDirection(InsertDirection.VerticalFirst);
		} else {
			editorController.setInsertDirection(InsertDirection.HorizontalFirst);
		}

		// #481 - [CR20190417-2.10.4] 新增 Activate Portal Service欄位
		if (setting.getDexipher_show_all_sample_columns()) {
			editorController.setSampleTableCompactView(false, true);
		} else {
			editorController.setSampleTableCompactView(true, true); //#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
		}

	}

	@Override
	public void onCreated() {
		super.onCreated();
	}
	
	public void reset() {
		this.assayNameTextField.setText("");
		this.repNumComboBox.setValue(1);
		this.sampleToggleBtn.setSelected(true);
		editorController.reset();
		infoController.updateLanguage(editorController.getEditMode());
		
    	/***
    	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
    	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
    	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
    	 */
    	editorController.updateButtonVisibility(abortBtn, deleteBtn);		
	}
	
	@Override
	public Observable<?> editRx(String assayId, String protocolId) {		
		return Observable.just(1)			
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->this.reset())		
		.observeOn(Schedulers.io())		
		.flatMap(e->editorController.loadSampleTableCancerListRx())
		.observeOn(Schedulers.io())	
		.map(e->server.findAssayById(assayId))		
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(assay->{
			editorController.setEditMode(EditMode.MODIFY);
			editorController.setRefAssay(assay);
			editorController.load(assay);
			this.assayNameTextField.setText(assay.getRawAssay().getAssayName());			
			calculateLockRepNum(selectionCtx, assay);
			infoController.updateLanguage(editorController.getEditMode());

	    	/***
	    	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
	    	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
	    	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
	    	 */
	    	editorController.updateButtonVisibility(abortBtn, deleteBtn);
		});		 
	}

		
	private void calculateLockRepNum(QnSelectionContext ctx, Assay assay) {
		ctx.standardLockRepNum = 0;
		ctx.controlLockRepNum = 0;
		
		List<AssaySample> samples = assay.getAssaySamples();
		for (int i=0; i<samples.size(); i++) {
			
			AssaySample sample = samples.get(i);
			int repNum = sample.getAssayWells().size();
			
			switch(sample.getWellType()) {
			case STANDARD:
				if (repNum>ctx.standardLockRepNum) {
					ctx.standardLockRepNum = repNum;
				}
				break;
			case CONTROL:
				if (repNum>ctx.controlLockRepNum) {
					ctx.controlLockRepNum = repNum;
				}
				break;
			default:
				break;				
			}			
		}				
	}

	
}
