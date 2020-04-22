package tirc.ma.dexipher2.views.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.protocol.ProtocolParamController.ProtocolParamType;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.EWellScope;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.DexipherModelException.Reason;

public class ProtocolDetailController implements IChildWindowContent {
	
	private static final Logger logger = LoggerFactory.getLogger(ProtocolDetailController.class);
	
    @FXML
    private AnchorPane rootPane;

    @FXML
    private TabPane detailTabPane;
    
    @FXML
    private Pane main_pane;

    @FXML
    private Label userNameTitle;

    @FXML
    private Label protocolNameTitle;

    @FXML
    private Label panelTitle;

    @FXML
    private Label descTitle;

    @FXML
    private Label ownerText;

    @FXML
    private TextField protocolNameText;

    @FXML
    private ComboBox<Panel> cbPanel;

    @FXML
    private TextArea descText;

    @FXML
    private Button btnSave;

    @FXML
    private AnchorPane infoRoot;
    
    @FXML
    private AnchorPane formulaRoot;
    
    @FXML
    private Button prevBtn;
    
    @FXML    
    private Button nextBtn;
    
    @FXML
    private Tab infoTab;
    @FXML
    private Tab formulaTab;
    
    //#362 - scope setting for protocol
    @FXML
    private Label wellScopeLabel;
    @FXML
    private HBox wellScopeSettingHBox;
    @FXML
    private RadioButton allFrameRadioButton;
    @FXML
    private RadioButton radiusRadioButton;
    @FXML
    private TextField radiusTextField;
    @FXML
    private ToggleGroup wellScopeGroup;
    @FXML
    private RowConstraints wellScopeRowCons;

    
    private ProtocolFormulaController formulaController;
    private Tab standardParamTab;
    private Tab controlParamTab;
    private ProtocolParamController standardParamController;
    private ProtocolParamController controlParamController;
        
    private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");    
    private EProtocolType type = EProtocolType.QUALITATIVE;
	private ObservableList<Panel> panelList = FXCollections.observableArrayList();
    private Protocol protocol = null;
    
    private Disposable dispGetAllPanel = null;
    
    private boolean bCreateNewOp = false;
    private String  origProtocolName = "";
       
  //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    private BooleanProperty dataDirty = new SimpleBooleanProperty(false);
    private boolean dataCreated = false;
    
    public class ProtocolSaveResult {
    	public boolean isNew;
    	public String protocolId;
    }
    private PublishSubject<ProtocolSaveResult> saveSubject = PublishSubject.create(); 
    private ProtocolSaveResult saveResult = null; 

    public ProtocolDetailController() {     	
    }

    @FXML 
	private void initialize() {
		
		init_cbPanel();
		
		init_buttons();
						
		init_language();
		
		// protocol name
		registerAction_protocolName();
		
		registerAction_detailTabPane();
		registerAction_saveBtn();
		registerAction_buttons();
		//#362 - scope setting for protocol
		registerAction_wellScope();
		registerAction_descText();
			
	}
    
    //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    private void registerAction_descText() {
    	JavaFxObservable.valuesOf(descText.textProperty())
		.doOnNext(s->this.dataDirty.set(true)) //dirty test
    	.subscribe();
	}

    //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    private void registerAction_dataDirtyProperty() {
    	JavaFxObservable.valuesOf(dataDirty)
    	.doOnNext(dirty->{
    		if (dirty) {
    			this.updateSaveBtnStatus();
    		} else {
    			this.btnSave.setDisable(true);    			
    		}
    	})
    	.subscribe();
	}

	//#362 - scope setting for protocol  
	private void registerAction_wellScope() {
		
		radiusTextField.getStyleClass().add("input-check");
		radiusTextField.pseudoClassStateChanged(errorCss, true);
		
		JavaFxObservable.valuesOf(wellScopeGroup.selectedToggleProperty())
		.doOnNext(t->{
			if (allFrameRadioButton.isSelected()) {
				radiusTextField.setDisable(true);
			} else {
				radiusTextField.setDisable(false);
			}
			this.updateSaveBtnStatus();
		})
		.subscribe();
		
		JavaFxObservable.changesOf(radiusTextField.textProperty())
		.map(changes->{
			String oldValue = changes.getOldVal();
			String newValue = changes.getNewVal();
			int radius = 0;
			if (!newValue.isEmpty()) {
				try {
					radius = Integer.valueOf(newValue);	
					radiusTextField.pseudoClassStateChanged(errorCss, false);
				} catch (Exception e) {
					radiusTextField.setText(oldValue);
				}
			} else {
				radiusTextField.pseudoClassStateChanged(errorCss, true);
			}
			this.updateSaveBtnStatus();
			return radius;
		})
		.subscribe();
	}

	private void init_language() {
		infoTab.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab"));
		formulaTab.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab"));
		
		this.btnSave.textProperty().bind(I18N.createStringBinding("protocol_detail.save_btn"));
		
		userNameTitle.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.user_name"));
		protocolNameTitle.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.protocol_name"));
		panelTitle.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.panel"));
		descTitle.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.description"));
		//#362 - scope setting for protocol
		wellScopeLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.well_scope"));
		
		allFrameRadioButton.textProperty().bind(I18N.createStringBinding("common.all_frame"));  //#393: 多國語言修正
		radiusRadioButton.textProperty().bind(I18N.createStringBinding("common.radius"));  //#393: 多國語言修正
		
	}

	
	private void updateSaveBtnStatus() {
		
		boolean nameValid = (Boolean)protocolNameText.getUserData();
		if (!nameValid) {
			btnSave.setDisable(true);
			return;
		}
		Panel selectedPanel = cbPanel.getSelectionModel().getSelectedItem();
		if (null==selectedPanel) {
			btnSave.setDisable(true);
			return;			
		}
		//#362 - scope setting for protocol
		if (radiusRadioButton.isSelected()) {
			try {
				Integer.valueOf(radiusTextField.getText());	
			} catch (Exception e) {
				btnSave.setDisable(true);
				return;	
			}
		}
		
		btnSave.setDisable(false);
	}
	
	/**
	 * 檢查protocol name格式
	 */
    private void registerAction_protocolName() {
		
    	ServerManager server = UICoordinator.getInstance().getServerManager();
    	
    	protocolNameText.getStyleClass().add("input-check");
		
		JavaFxObservable.valuesOf(protocolNameText.textProperty())
		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		.doOnNext(s->this.dataDirty.set(true)) 	
		.map(s->{
			if (s.isEmpty()) return false;
			if (bCreateNewOp) {
				if (server.isProtocolNameExist(s)) return false;
			} else {
				if (s.equals(this.origProtocolName)) return true;
				if (server.isProtocolNameExist(s)) return false;
			}
			return true;
		})		
		.subscribe(nameValid->{
			protocolNameText.pseudoClassStateChanged(errorCss, !nameValid);
			protocolNameText.setUserData(new Boolean(nameValid));
			updateSaveBtnStatus();
		});		
	}

	private void init_buttons() {
		prevBtn.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.AngleDoubleLeft));
		nextBtn.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.AngleDoubleRight));
	}

	private void registerAction_detailTabPane() {
    	JavaFxObservable.valuesOf(detailTabPane.getSelectionModel().selectedIndexProperty())
    	.subscribe(idx->{
    		if (1==detailTabPane.getTabs().size()) {
    			prevBtn.setDisable(false);
    			nextBtn.setDisable(false);    			
    		} else if (0==idx.intValue()) {
    			prevBtn.setDisable(true);
    			nextBtn.setDisable(false);
    		} else if ((idx.intValue()+1)==detailTabPane.getTabs().size()) {
    			prevBtn.setDisable(false);
    			nextBtn.setDisable(true);    			
    		} else {
    			prevBtn.setDisable(false);
    			nextBtn.setDisable(false);    			    			
    		}
    	});		
	}

	private void registerAction_buttons() {
		
    	JavaFxObservable.actionEventsOf(prevBtn)
    	.subscribe(ae->{
    		int curIdx = detailTabPane.getSelectionModel().getSelectedIndex();
    		if (curIdx > 0) detailTabPane.getSelectionModel().select(curIdx-1);
    	});
    	
    	JavaFxObservable.actionEventsOf(nextBtn)
    	.subscribe(ae->{
    		int curIdx = detailTabPane.getSelectionModel().getSelectedIndex();
    		if ((curIdx+1)<detailTabPane.getTabs().size()) detailTabPane.getSelectionModel().select(curIdx+1);
    	});
    	
	}
	/**
	 * 檢查和收集各分頁資訊，準備更新protocol物件
	 * @return 是否有錯誤存在
	 */
	private boolean prepareData() {
		boolean validate = true;
		Tab errorTab = standardParamTab;
		
		// check data integrity
		if (null != standardParamController ) {
			if (!standardParamController.commit()) {
				logger.debug("data incorrect in standard tab");				
				errorTab = standardParamTab;				
				validate = false;
			}
		}
		if (null != controlParamController) {
			if (!controlParamController.commit()) {
				logger.debug("data incorrect in control tab");
				errorTab = controlParamTab;				
				validate = false;
			}
		}
		protocol.setProtocolName(protocolNameText.getText());
		protocol.setProtocolDesc(descText.getText());
		
	    //#362 - scope setting for protocol
		if (allFrameRadioButton.isSelected()) {
			protocol.setWellScope(EWellScope.TWENTY_ONE_FRAME);
		} else {
			protocol.setWellScope(EWellScope.RADIUS);
			int radius = 0; 
			try { radius = Integer.valueOf(radiusTextField.getText()); } catch (Exception ex) {}
			protocol.setRadius(radius);
		}
		
		if (null != this.formulaController) {
			List<String> formulae = formulaController.getFormulae();
			//logger.debug("***formulae:"+formulae);
			protocol.setConditions(formulae.toArray(new String[formulae.size()]));
		}	
		/*************************************
		protocol.getBeadDefs().forEach(bead->{
			System.out.println(bead.toString());
		});
		**************************************/
		if (!validate) {
			String title   = I18N.get("dialog.title.warn");
			String content = I18N.get("dialog.content.data_incorrect");
			Optional<ButtonType> result = DialogUtil.showConfirmDialog(title, null, content);
			if (ButtonType.OK==result.get()) {
				return true;
			} else {
				detailTabPane.getSelectionModel().select(errorTab);
				return false;
			}
		}
		return true;
		
	}
	
	private void registerAction_saveBtn() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		JavaFxObservable.actionEventsOf(btnSave)
		.filter(ae->prepareData())
		.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io()) 
		.map(n->{
			ProtocolSaveResult result = new ProtocolSaveResult();
			if (bCreateNewOp && !dataCreated) {
				// no protocol id, create a new protocol
				protocol.setId(UUID.randomUUID().toString());
				protocol.setProtocolType(type);
				server.createProtocol(protocol);

				//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
				boolean locked = server.lock(protocol.getId());
				logger.info("lock the resource({}), result:{}",protocol.getId(), locked);

				result.isNew = true;
				dataCreated = true;
			} else {
				server.updateProtocol(protocol);
				//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗
				if (bCreateNewOp) {	result.isNew = true; }
			}			
			result.protocolId = protocol.getId();
			//System.out.println("new protocol id:"+result.protocolId);
			return result;
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(ex->{
			UICoordinator.getInstance().hideWaitingMasker();
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to save protocol", ex);
		})
		.retry()
		.subscribe(result->{			
			UICoordinator.getInstance().hideWaitingMasker();
			//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗
			this.dataDirty.set(false);
			
			this.origProtocolName = protocol.getProtocolName();
			this.saveResult = result;
			
		});

	}

	private void init_FormulaTab() {    		
		formulaController = ProtocolFormulaController.create();
		Pane pane = formulaController.getRootPane();
		formulaRoot.getChildren().add(pane);
		AnchorPane.setTopAnchor(pane, 0.0);
		AnchorPane.setBottomAnchor(pane, 0.0);
		AnchorPane.setLeftAnchor(pane, 0.0);
		AnchorPane.setRightAnchor(pane, 0.0);
	}
    
    private Tab init_StandardTab() {
    	Tab tab = new Tab();
    	tab.textProperty().setValue("Standard");
    	detailTabPane.getTabs().add(1,tab);
    	standardParamController = ProtocolParamController.create();
    	standardParamController.setType(ProtocolParamType.Stardard);
    	Pane pane = standardParamController.getRootPane();
    	tab.setContent(pane);
    	tab.textProperty().bind(I18N.createStringBinding("protocol_detail.standard_tab"));
    	return tab;    	
    }
    
    private Tab init_ControlTab() {
    	Tab tab = new Tab();
    	tab.textProperty().setValue("Control");
    	detailTabPane.getTabs().add(2,tab);
    	controlParamController = ProtocolParamController.create();
    	controlParamController.setType(ProtocolParamType.Control);
    	Pane pane = controlParamController.getRootPane();
    	tab.setContent(pane);
    	tab.textProperty().bind(I18N.createStringBinding("protocol_detail.control_tab"));
    	return tab;
    }
    
	private void init_cbPanel() {    	    	
		
		StringConverter<Panel> converter = new StringConverter<Panel>() {
			@Override
			public String toString(Panel panel) {
				return panel.getPanelName();
			}

			@Override
			public Panel fromString(String id) {
				return panelList.stream().filter(item -> item.getId().equals(id)).collect(Collectors.toList())
						.get(0);
			}
		};
		cbPanel.setConverter(converter);
		cbPanel.setItems(panelList);

		//panel picker		
		cbPanel.getStyleClass().add("input-check");
		cbPanel.pseudoClassStateChanged(errorCss, true);
		
    }
	
	/**
	 * 檢查panel輸入
	 */
	private void registerAction_cbPanel() {

    	JavaFxObservable.changesOf(cbPanel.valueProperty())
    	//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    	.doOnNext(s->this.dataDirty.set(true))
		.subscribe(change->{	

			if (null==this.protocol) return;
			
			cbPanel.pseudoClassStateChanged(errorCss, false);

			Panel panel = change.getNewVal();
			
			//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗
			Panel origPanel = change.getOldVal(); 
			if (null != origPanel) {
				protocol.setConditions(null);
			}
			
			updateSaveBtnStatus();

			List<ProtocolBeadDef> protocolBeads = new ArrayList<>();
						
			protocol.setPanelId(panel.getId());  // panel id			
			protocol.setBeadDefs(protocolBeads);  // protocol beads
			
			// panel_bead convert to protocol_bead 
			List<PanelBead> beads = panel.getPanelBeads();					
			logger.debug("bead num: {}", beads.size());
			for (PanelBead bead: beads) {				
				logger.debug("code:{} type:{}", bead.getMaskId(), bead.getBeadType().name());				
				// create protocol bead 
				ProtocolBeadDef protocolBead = new ProtocolBeadDef();				
				protocolBead.setMaskId(bead.getMaskId());
				protocolBead.setBeadType(bead.getBeadType());		
				protocolBead.setBeadDesc(bead.getBeadDesc());
				protocolBeads.add(protocolBead);				
			}						
			updateProtocol(panel, protocol);			
		});		    	
    }
    
	/**
	 * 根據protocol內容更新各分頁畫面
	 * @param panel
	 * @param protocol
	 */
    private void updateProtocol(Panel panel, Protocol protocol) {
    	
	    if (null!=formulaController) formulaController.load(protocol.getBeadDefs(), protocol.getConditions());
	    if (null!=standardParamController) standardParamController.load(protocol);
	    if (null!=controlParamController)  controlParamController.load(protocol);    	
    }
        
	public void loadProtocol(EProtocolType type, String owner,  Protocol protocol, Panel refPanel, boolean editable) {

		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		panelList.clear();
		//先將protocol參考的panel加入list清單中
		if (null != refPanel)	{
			panelList.add(refPanel);
		}
		
		//如果為編輯模式，將所有的panel在背景讀入清單中，供使用者稍後選擇
		if (editable) {
			// retrieve other panels @ background.
			dispGetAllPanel = Observable.just(1)
			.observeOn(Schedulers.io())
			.flatMap(n->Observable.fromIterable(server.getPanelIDList()))
			.filter(panelId->{
				if (null==refPanel) return true;
				//先前加入的refPanel，不需重覆加入
				if (panelId.trim().equals(refPanel.getId().trim())) return false;				
				return true;
			})
			.map(panelId->{
				Panel panel = server.findPanelByID(panelId);
				return Optional.ofNullable(panel);
			})
			.observeOn(JavaFxScheduler.platform())
			.subscribe(optional->{
				if (optional.isPresent()) {
					panelList.add(optional.get());
				}
			});
		}
		
		//定量Protocol加入standard,control tabs
		this.type = type;
		if (EProtocolType.QUANTITATIVE == type) {
			standardParamTab = init_StandardTab();
			controlParamTab = init_ControlTab();
		}
		
		//#432 - [CR20190417-1.9.2] 定量protocol設定中，移除 Formula Tab
		if (EProtocolType.QUALITATIVE == type) {
			init_FormulaTab();
		} else {
			detailTabPane.getTabs().remove(formulaTab);
		}
				
		//set css style
		detailTabPane.getTabs().forEach(tab->{
			tab.getContent().getStyleClass().add("custom-content");
		});
		
		if (null==protocol) {  // is new protocol
			this.bCreateNewOp = true;
			protocol = new Protocol();
		} else { // is existed protocol
			this.bCreateNewOp = false;
			origProtocolName = protocol.getProtocolName();
		}
		
	    //#362 - scope setting for protocol
		//this.wellScopeLabel.setVisible(true);  //#434 - [CR20190417-1.9.4] 移除 well Scope選項
		//this.wellScopeSettingHBox.setVisible(true); //#434 - [CR20190417-1.9.4] 移除 well Scope選項
		if (this.bCreateNewOp) {
			allFrameRadioButton.setSelected(true);
		} else {
			EWellScope scope = protocol.getWellScope();
			if (EWellScope.TWENTY_ONE_FRAME==scope) {
				allFrameRadioButton.setSelected(true);
			} else {
				radiusRadioButton.setSelected(true);
				radiusTextField.setText(String.valueOf(protocol.getRadius()));
			}
		}		
		
		// keep the reference
		this.protocol = protocol; 
				
		// user name
		ownerText.setText(owner);		

		if (null!=protocol.getProtocolName()) protocolNameText.setText(protocol.getProtocolName());
		if (null!=protocol.getProtocolDesc()) descText.setText(protocol.getProtocolDesc());
		
		if (null==refPanel) {
			cbPanel.promptTextProperty().bind(I18N.createStringBinding("protocol_detail.info_tab.select_panel"));
			if (null!=formulaController) {
				formulaController.setEditable(false);
				formulaController.setDitryProperty(this.dataDirty); //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
			}
			if (null!=standardParamController) {
				standardParamController.setEditable(false);
				standardParamController.setDitryProperty(this.dataDirty); //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
			}
			if (null!=controlParamController)  {
				controlParamController.setEditable(false);   
				controlParamController.setDitryProperty(this.dataDirty);//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
			}
		} else {
			cbPanel.getSelectionModel().select(refPanel); 
			cbPanel.pseudoClassStateChanged(errorCss, false);
			updateProtocol(refPanel, protocol);
			setEditable(editable);
			btnSave.setDisable(false); 
		}
		
		//註冊panel選擇事件
		registerAction_cbPanel();
		
		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		this.btnSave.setDisable(true);		
		this.dataDirty.set(false);	
		registerAction_dataDirtyProperty();
	
		
    }

	private void setEditable(boolean editable) {
		
		this.btnSave.setVisible(editable);

    	if (!editable) {
    		Pane readOnlyPane = new Pane();
    		AnchorPane.setTopAnchor(readOnlyPane, 0.0);
    		AnchorPane.setRightAnchor(readOnlyPane, 0.0);
    		AnchorPane.setBottomAnchor(readOnlyPane, 0.0);
    		AnchorPane.setLeftAnchor(readOnlyPane, 0.0);
    		readOnlyPane.setStyle("-fx-background-color: transparent");
    		this.infoRoot.getChildren().add(readOnlyPane);
    	}

		if (null!=formulaController) {
			formulaController.setEditable(editable);
			formulaController.setDitryProperty(this.dataDirty); //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		}
		if (null!=standardParamController) {
			standardParamController.setEditable(editable);
			standardParamController.setDitryProperty(this.dataDirty); //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		}
		if (null!=controlParamController)  {
			controlParamController.setEditable(editable);
			controlParamController.setDitryProperty(this.dataDirty); //#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		}
	}
	public PublishSubject<ProtocolSaveResult> getSaveSubject() {
		return this.saveSubject;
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
//	}

	@Override
	public Node getContentNode() {
		return rootPane;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
		
	}

	@Override
	public int onWindowRemoved() {
		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗		
		if (dataDirty.get()) {
	        ButtonType ignoreBtn = new ButtonType(I18N.get("common.ignore"), ButtonData.OK_DONE);
	        ButtonType editBtn = new ButtonType(I18N.get("common.edit"), ButtonData.CANCEL_CLOSE);
	        ButtonType[] buttons = {ignoreBtn, editBtn};
	                
			String title   = I18N.get("dialog.title.warn");
			String content = I18N.get("dialog.content.data_changed");
			Optional<ButtonType> result = DialogUtil.showGenericDialog(AlertType.WARNING, title, null, content, buttons, editBtn);
			if (!result.isPresent() || editBtn==result.get()) {
				return -1;
			}
		}
		
		if (null!=dispGetAllPanel && !dispGetAllPanel.isDisposed()) dispGetAllPanel.dispose();
		
		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗
		if (null != this.saveResult) this.saveSubject.onNext(this.saveResult);
		
		//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		if (null!=protocol.getId()) {
			boolean result = server.unlock(this.protocol.getId());
			logger.info("unlock the resource({}), result:{}",protocol.getId(), result);
		}
		
		return 0;
	}

	public static ProtocolDetailController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/protocol/ProtocolDetail.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ProtocolDetailController controller = loader.<ProtocolDetailController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
	}
	

	

	
}
