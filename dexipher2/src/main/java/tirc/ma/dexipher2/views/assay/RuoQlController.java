package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Optional;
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
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.components.plate.InsertDirection;
import tirc.ma.dexipher2.components.plate.PlateToolBarController;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.protocol.ProtocolEditorFactory;
import tirc.ma.dexipher2.views.protocol.ProtocolDetailController.ProtocolSaveResult;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ui.controls.InputHelper;

public class RuoQlController extends WorkspaceController implements IAssayEditOper, IAssayApplyOper {

	public static String FXML_PATH = "fxml/assay/RuoQl.fxml";

	private static final Logger logger = LoggerFactory.getLogger(RuoQlController.class);
	
    @FXML
    private AnchorPane rootPane;
   
    private RuoInfoController infoController;
    private AssayEditorController editorController;
    private PlateToolBarController toolbarController;
    
    private ToggleButton pcTgBtn;
    private ToggleButton ncTgBtn;
    private ToggleButton sampleTgBtn;
    
    private TextField assayNameTextField;
    private Button newProtocolBtn;
    private ComboBox<ProtocolAbstract> protocolComboBox;
    
    private Button createBtn;
    private Button abortBtn;
    private Button deleteBtn; //#537

    private ServerManager server;
    
    private boolean assayNameExisted = false;
    
    //disposables
    private Disposable assayNameTextFieldDisp;
    private Disposable dataChangedDisp;
    private Disposable protocolComboBoxDisp;
    
    @FXML
	private void initialize() {
    	this.server = UICoordinator.getInstance().getServerManager();
    	
    	infoController = UICoordinator.createFXController(RuoInfoController.FXML_PATH);
    	
    	assayNameTextField = infoController.getAssayNameTextField();  
    	newProtocolBtn = infoController.getNewProtocolBtn();
    	protocolComboBox = infoController.getProtocolComboBox();
    	createBtn = infoController.getCreateBtn();
    	abortBtn = infoController.getAbortBtn();
    	deleteBtn = infoController.getDeleteBtn(); //#537    	
    	
    	editorController = UICoordinator.createFXController(AssayEditorController.FXML_PATH);
    	editorController.setInfoPane(infoController.getRootPane()); 
    	editorController.applyLayoutTo(rootPane);
    	
    	toolbarController = editorController.getToolbar();
    	
    	sampleTgBtn = toolbarController.getBtnT1();
    	pcTgBtn = toolbarController.getBtnT2();
    	ncTgBtn = toolbarController.getBtnT3();
    	
    	//set default value
    	sampleTgBtn.setSelected(true);    	    
    	editorController.setInsertType(WellTypeDesc.SAMPLE_WELL);
    	editorController.setPlateDisable(true);
    	
    	//remove replicate combo box
    	toolbarController.removeReplicateField();
    	    	
    	init_language();
    	
    	setPrivilege();
    	
    	InputHelper.addInputCheckStyle(assayNameTextField);
    	InputHelper.setConstraint(assayNameTextField, null , UICoordinator.normalTextFeildWordLimitSize);

		toolbarController.setBtnCountText(this.pcTgBtn, false, 0);
		toolbarController.setBtnCountText(this.ncTgBtn, false, 0);

		
    	registerAction_assayNameTextField();
    	registerAction_protocolComboBox();
    	registerAction_newProtocolBtn();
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
    	
    	toolbarController.setBtnText(sampleTgBtn, "U", I18N.createStringBinding("qualitative.sample_btn"));
		toolbarController.setBtnText(pcTgBtn,"PC",I18N.createStringBinding("qualitative.pos_ctrl_btn"));
    	toolbarController.setBtnText(ncTgBtn,"NC",I18N.createStringBinding("qualitative.neg_ctrl_btn"));

	}
	
	private void setPrivilege() {
	}
	
	
    private void registerAction_wellTypeBtn() {
    	
    	JavaFxObservable.valuesOf(sampleTgBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.SAMPLE_WELL);
    		}
    	});
    	
    	JavaFxObservable.valuesOf(pcTgBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.POSTIVE_CONTROL_WELL);
    		}
    	});

    	JavaFxObservable.valuesOf(ncTgBtn.selectedProperty())
    	.subscribe(selected->{
    		if (selected)	{
    			editorController.setInsertType(WellTypeDesc.NEGATIVE_CONTROL_WELL);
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
	
	private void registerAction_protocolComboBox() {
		
		if (null != protocolComboBoxDisp) protocolComboBoxDisp.dispose();
		
		protocolComboBoxDisp = JavaFxObservable.actionEventsOf(protocolComboBox)
		.doOnNext(ae->editorController.clearPlate())
		.map(e->Optional.ofNullable(protocolComboBox.getValue()))
		.doOnNext(opt->editorController.touchDataChanged())
		.filter(opt->opt.isPresent())
		.doOnNext(opt->editorController.setPlateDisable(false))
		.doOnError(ex->logger.error("failed to select an protocol", ex))
		.retry()
    	.subscribe();
	}
	
    //#456 - [CR20190417-2.1.1]	新增 RUO Qualitative and Quantitative Tab中Add Protocol 按鍵
	private void registerAction_newProtocolBtn() {
		JavaFxObservable.actionEventsOf(newProtocolBtn)
		.observeOn(Schedulers.io())
		.map(ae->ProtocolEditorFactory.getProtocolExtData(
				null, UICoordinator.getInstance().getServerManager()))
		.observeOn(JavaFxScheduler.platform())
		.retry()
		.subscribe(data->{												
			ProtocolEditorFactory.show(
					this, 
					EProtocolType.QUALITATIVE, 
					data, 
					true, 
					(event, result)->{				
						String id = ((ProtocolSaveResult)result).protocolId;
						infoController.appendProtocolRx(id).subscribe();
					});
		}); 		
	}
	/*
	private boolean isEmptyAssay() {
		if (!this.assayNameTextField.getText().isEmpty()) return false;
		if (null != this.protocolComboBox.getValue()) return false;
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
		
			
		return nameValid & plateValid;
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
			RawAssay rawAssay = null;
			EAnalyzerType analyzerType = EAnalyzerType.QUALITATIVE_PROTOCOL;
			String analyzerId = protocolComboBox.getValue().getId();
			
			if (EditMode.APPLY_PROTOCOL==editorController.getEditMode()) {
				rawAssay = editorController.getRefAssay().getRawAssay();
			} else {
				String assayName = this.assayNameTextField.getText();
				ECreateType createType = ECreateType.RUO_QUALITATIVE;				
				rawAssay = editorController.buildRawAssay(assayName, createType);				
			}
			
			List<AssaySample> samples = editorController.buildAssaySamples();			
			
			Object[] params = new Object[4];
			params[0] = rawAssay;
			params[1] = samples;
			params[2] = analyzerType;
			params[3] = analyzerId;
			return params;
		})
		//#597 - CR20200206 - 修改定性畫面，NC/PC必需配對
		.doOnNext(params->{			
			List<AssaySample> samples = (List<AssaySample>) params[1];
			if (!AssayConvUtil.isLegalQualityAssay(samples)) {
				DeXipherException ex = new DeXipherException(Reason.PCNC_NOT_MATCH);
				throw ex;
			}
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
			
			if (EditMode.APPLY_PROTOCOL==editorController.getEditMode()) {
				return server.createAssay(rawAssay.getId(), analyzerType, analyzerId, samples);
			} else {
				return server.createAssay(rawAssay, analyzerType, analyzerId, samples);				
			}
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(assay->{
			EditMode editmode = editorController.getEditMode();
			if (EditMode.APPLY_PROTOCOL != editmode) {
				editorController.gotoRunWorkspace(assay);
			}
			reset();
		})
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
				
		// get the latest protocol list, if no plate items be selected.
		if (null == protocolComboBox.getValue()) {
			this.infoController.loadProtocolRx(EProtocolType.QUALITATIVE).subscribe();
		}
		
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
			editorController.setSampleTableCompactView(false, false);
		} else {
			editorController.setSampleTableCompactView(true, false);
		}
		
	}
	
	@Override
	public void onCreated() {
		super.onCreated();
						
	}
	
	public void reset() {
		this.assayNameTextField.setText("");
		this.assayNameTextField.setDisable(false);
		this.protocolComboBox.setValue(null);
		this.sampleTgBtn.setSelected(true);
		editorController.reset();
		editorController.clearWellLayoutConstraint();
		editorController.setPlateDisable(true);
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
		.flatMap(e->infoController.loadProtocolRx(EProtocolType.QUALITATIVE))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->infoController.selectProtocol(protocolId))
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
			infoController.updateLanguage(editorController.getEditMode());
			
	    	/***
	    	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
	    	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
	    	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
	    	 */
	    	editorController.updateButtonVisibility(abortBtn, deleteBtn);	
		});		 
	}
	@Override
	public Observable<?> applyRx(String rawAssayId, String protocolId) {
		
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->this.reset())
		.observeOn(Schedulers.io())
		.flatMap(e->infoController.loadProtocolRx(EProtocolType.QUALITATIVE))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->infoController.selectProtocol(protocolId))
		.observeOn(Schedulers.io())		
		.flatMap(e->editorController.loadSampleTableCancerListRx())
		.observeOn(Schedulers.io())
		.map(e->server.findAssayById(rawAssayId))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(assay->{
			editorController.setEditMode(EditMode.APPLY_PROTOCOL);
			editorController.setRefAssay(assay);
			editorController.prepareSampleIndexedMap(); //#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
			editorController.setWellLayoutConstraint(assay);
			assayNameTextField.setText(assay.getRawAssay().getAssayName());
			assayNameTextField.setDisable(true);
			infoController.updateLanguage(editorController.getEditMode());
			
	    	/***
	    	 * #537 - [IntelliPlex/New Assay] 目前”Abort”功能薄弱，和”Reset”差不多，希望從原畫面中去除(原本有”Abort”和”Create”，改成只有”Create”)，
	    	 * 改成當使用者用”Edit/Back”功能返回時，畫面時才出現(此時有”Abort”跟”Update”)。若使用者尚未執行”Run”，
	    	 * 則”Abort”呈可點擊的亮色，可將History中該未讀盤的Assay刪除；反之若已讀盤則呈無法點擊之淡色。			
	    	 */
	    	editorController.updateButtonVisibility(abortBtn, deleteBtn);

		});
	}
	
}
