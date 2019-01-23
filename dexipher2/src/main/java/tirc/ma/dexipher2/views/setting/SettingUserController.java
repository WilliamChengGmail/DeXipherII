package tirc.ma.dexipher2.views.setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.tools.ShowDialog;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.report.AssayHistoryRecord;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.ReportDataField;
import tirc.ma.dexipher_model.User;

public class SettingUserController extends WorkspaceController {

	public static String FXML_PATH = "fxml/setting/SettingUser2.fxml";
			
	private static final Logger logger = LoggerFactory.getLogger(SettingUserController.class);
	
	
	private PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
	//#360 -  dilution for RUO/MD quantitative
    private enum DataFieldEnum {
    	FIELD_SCAN_TYPE("assays.report.scan_type_tablecolumn"),  //#364 - v6/v7 coexistence
    	FIELD_MICRODISC_TYPE("assays.report.microdisc_type_tablecolumn"),
    	FIELD_MICRODISC_DESC("assays.report.microdisc_description_tablecolumn"),
    	FIELD_MFI_SD("assays.report.mfi_sd_tablecolumn"),
    	FIELD_MFI_CV("assays.report.mfi_cv_tablecolumn"),
    	FIELD_FRAME_ID("assays.report.frame_id"),
    	FIELD_FRAME_SEQ("assays.report.frame_seq"),
    	FIELD_PATIENT_NAME("run.sample_table_col_patient_name"),
    	FIELD_PATINET_DOB("run.sample_table_col_dob"),
    	FIELD_CANCER_TYPE("run.sample_table_cancer_type"),
    	FIELD_SPECIMEN_ID("run.sample_table_specimen_id"),
    	FIELD_DESC("run.sample_table_col_desc"),
    	FIELD_DILUTION("run.sample_table_col_dilution");	 //#360 -  dilution for RUO/MD quantitative
    	
    	private String desc;
    	DataFieldEnum(String desc){
    		this.desc = desc;
    	}
    	public String getDesc() {
    		return desc;
    	}
    }
    
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
    private ObservableList<DataFieldInfo> dataFields = FXCollections.observableArrayList();

    private ToggleGroup viewGroup;
	
	@FXML
    private AnchorPane ahpane_root;
	
	@FXML
    private TitledPane usersettingPane;

    @FXML
    private TitledPane passwordPane;

    @FXML
    private TitledPane datafieldPane;
    
    @FXML
    private TitledPane viewPane;
	
	@FXML
    private GridPane gd_root;

	@FXML
    private GridPane gd_pwchange;
	
	@FXML
	private HBox hb_btn;

	@FXML
	private JFXButton btn_cancel;

	@FXML
	private JFXButton btn_apply;
	
	@FXML
    private JFXButton btn_change;
    
    @FXML
    private PasswordField tf_oldpw;
    
    @FXML
    private PasswordField tf_newpw1;

    @FXML
    private PasswordField tf_newpw2;
    
    @FXML
    private TextField tf_radius;

    @FXML
    private ComboBox<String> cb_lang;
    
    @FXML
    private Label lb_newpw;

    @FXML
    private Label lb_oldpw;

    @FXML
    private Label lb_newpw2;

    @FXML
    private Label lb_language;

    @FXML
    private Label lb_view;

    @FXML
    private RadioButton rb_frames;

    @FXML
    private RadioButton rb_radius;

    @FXML
    private TableView<DataFieldInfo> tb_datafield;

    @FXML
    private TableColumn<DataFieldInfo, Boolean> tc_select;

    @FXML
    private TableColumn<DataFieldInfo, String> tc_field;
    
    private List<Locale> locales;
    private List<String> languages;
    private int langIdx = -1;

    
    @FXML
   	private void initialize() {
    	
    	//
    	UI_Background_init();
    	UI_TextField_init();
    	UI_ComboBox_init();
    	UI_Table_init();
    	UI_View_init();
    	UI_TextLanguage_init();
    	UI_Function_init();
    	
    	//
    	registChangeBtn();
    	registApplyBtn();
    	registCancelBtn();
    	registerAction_viewGroup();
    	registerAction_tfradius();
    	registerAction_cbLang();
    	registerAction_datafieldTable();
    	
    	//
    	//loadSystemSettings(); //由上層呼叫
    }
    
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	lb_oldpw.textProperty().bind(I18N.createStringBinding("setting.user.old_password_label"));
    	lb_newpw.textProperty().bind(I18N.createStringBinding("setting.user.new_password_label"));
    	lb_newpw2.textProperty().bind(I18N.createStringBinding("setting.user.new_password_repeat_label"));
    	lb_language.textProperty().bind(I18N.createStringBinding("setting.user.language_label"));
    	
    	btn_cancel.textProperty().bind(I18N.createStringBinding("setting.user.cancel_btn"));
    	btn_apply.textProperty().bind(I18N.createStringBinding("setting.user.apply_btn"));
    	btn_change.textProperty().bind(I18N.createStringBinding("setting.user.change_btn"));
    	
    	passwordPane.textProperty().bind(I18N.createStringBinding("setting.user.change_password_border")); //#393: 多國語言修正
    	usersettingPane.textProperty().bind(I18N.createStringBinding("setting.user.user_setting_border")); //#393: 多國語言修正
    	datafieldPane.textProperty().bind(I18N.createStringBinding("setting.user.data_field_border"));   //#393: 多國語言修正
    	viewPane.textProperty().bind(I18N.createStringBinding("setting.user.view_border")); //#393: 多國語言修正
    	tc_field.textProperty().bind(I18N.createStringBinding("common.field")); //#393: 多國語言修正
    	
    	lb_view.textProperty().bind(I18N.createStringBinding("setting.system.radius_pixels_label")); //#393: 多國語言修正
    	rb_frames.textProperty().bind(I18N.createStringBinding("common.all_frame")); //#393: 多國語言修正
    	rb_radius.textProperty().bind(I18N.createStringBinding("common.radius")); //#393: 多國語言修正
    }

    private void UI_Background_init() {
    	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
    	
    	//ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    }
    
    private void UI_Function_init() {
    	
    	//
    	/*
    	if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_User_ChangePasswd)) {
    		gd_total.add(TB_Password, 0, 0);
    		if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_User_Apply)) {
    	    	gd_right.add(TB_UserSetting, 0, 0);
        	}
    	}
    	else {
    		if(server.isLoginUserPrivilegeEnabled(EPrivilege.F_User_Apply)) {
    			gd_total.add(TB_UserSetting, 0, 0);
        	}
    	}
    	*/
    }
    
    private void UI_TextField_init() {
    	tf_oldpw.getStyleClass().add("input-check");
    	tf_newpw1.getStyleClass().add("input-check");
    	tf_newpw2.getStyleClass().add("input-check");
    	tf_radius.getStyleClass().add("input-check");
    }
    
    private void UI_ComboBox_init() {
    	double width_ratio = 0.15;
    	//double height_ratio = 0.02;
    	
    	cb_lang.prefWidthProperty().bind(ahpane_root.prefWidthProperty().multiply(width_ratio));
    	//cb_lang.prefHeightProperty().bind(ahpane_root.prefHeightProperty().multiply(height_ratio));
    }
    
    private void UI_Table_init() {
    	
    	//
    	tb_datafield.setItems(dataFields);

    	//
    	tc_field.setCellValueFactory(cellData -> cellData.getValue().fieldNameProperty());
    	
    	//
    	tc_select.setCellValueFactory(cellData -> cellData.getValue().selectedProperty());
    	tc_select.setCellFactory(CheckBoxTableCell.forTableColumn(tc_select));
    	
    	//
    	//for(int idx=0;idx<fieldDefs.length;idx++)
    	for (DataFieldEnum field: DataFieldEnum.values()) {
    		addDataFieldItem(false, field);
    	}
    }
    
    private void UI_View_init() {
    	
    	//
    	viewGroup = new ToggleGroup();
    	rb_frames.setToggleGroup(viewGroup);
    	rb_radius.setToggleGroup(viewGroup);
    }
    
    public void loadSystemSettings() {
    	User user = server.getLoginUser();
        
    	// view initial
    	EViewType type = user.getViewType();
    	if (type==EViewType.RADIUS) {
    		viewGroup.selectToggle(rb_radius);
    	} else { 
    		viewGroup.selectToggle(rb_frames);
    	}
		tf_radius.setText(String.valueOf(user.getRadius()));
		
    	// set language
    	setupLanguages();
    	
    	// data field
    	loadReportDataFieldStatus();
    	
		dataChanged(false);	
	}
    
    //
    private void registChangeBtn() {
    	JavaFxObservable.actionEventsOf(btn_change)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(checkOldPassword(tf_oldpw.getText())) {
    			tf_oldpw.pseudoClassStateChanged(errorCss, false);
    			if(!tf_newpw1.getText().isEmpty()) {
    				tf_newpw1.pseudoClassStateChanged(errorCss, false);
    				if(tf_newpw2.getText().equals(tf_newpw1.getText())) {
    					tf_newpw2.pseudoClassStateChanged(errorCss, false);
    					if(ShowDialog.ComfirmDialog("Password Change", null, "Do you sure to change password ?")) {
    						
    						// set to change the password
    						changeNewPassword(tf_newpw1.getText());
    					}
    				}
    				else
    					tf_newpw2.pseudoClassStateChanged(errorCss, true);
    			}
    			else
    				tf_newpw1.pseudoClassStateChanged(errorCss, true);
    		}
    		else {
    			tf_oldpw.pseudoClassStateChanged(errorCss, true);
    		}
		});
    }
    
    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		
    		User user = server.getLoginUser();
    		
    		// set Language
    		if (cb_lang.getSelectionModel().getSelectedIndex()!=langIdx) {
	    		this.langIdx = cb_lang.getSelectionModel().getSelectedIndex();
	    		Locale locale = this.locales.get(this.langIdx);
	    		changeLanguage(locale);
    		}
    		
    		// set Radius
    		if(viewGroup.getSelectedToggle()==rb_frames) {
    			user.setViewType(EViewType.TWENTY_ONE_FRAME);
    		}
    		else {
    			user.setViewType(EViewType.RADIUS);
    			user.setRadius(Integer.valueOf(tf_radius.getText()));
    		}
    		
    		// set Data Field Table
    		ReportDataField reportField;
    		if(user.getReportDataField()==null) reportField = new ReportDataField();
    		else reportField = user.getReportDataField();
    			
    		dataFields.forEach(item->{
    			switch(item.getField()) {
    			case FIELD_SCAN_TYPE: //#364 - v6/v7 coexistence
    				reportField.setScanType(item.getSelected());
    				break;
				case FIELD_CANCER_TYPE:
					reportField.setCancerType(item.getSelected());
					break;
				case FIELD_DESC:
					reportField.setSampleDesc(item.getSelected());
					break;
				case FIELD_DILUTION: //#360 -  dilution for RUO/MD quantitative
					reportField.setDilution(item.getSelected());
					break;
				case FIELD_FRAME_ID:
					reportField.setFrameID(item.getSelected());
					break;
				case FIELD_FRAME_SEQ:
					reportField.setFrameSeq(item.getSelected());
					break;
				case FIELD_MFI_CV:
					reportField.setMfi_cv(item.getSelected());
					break;
				case FIELD_MFI_SD:
					reportField.setMfi_sd(item.getSelected());
					break;
				case FIELD_MICRODISC_DESC:
					reportField.setMicroDiscDesc(item.getSelected());
					break;
				case FIELD_MICRODISC_TYPE:
					reportField.setMicroDiscType(item.getSelected());
					break;
				case FIELD_PATIENT_NAME:
					reportField.setPatientName(item.getSelected());
					break;
				case FIELD_PATINET_DOB:
					reportField.setPatientDOB(item.getSelected());
					break;
				case FIELD_SPECIMEN_ID:
					reportField.setSpecimenID(item.getSelected());
					break;
				default:
					break;
    			}
	    	});
    		user.setReportDataField(reportField);
    		
    		//
    		server.updateUser(user);
    		
    		//
    		dataChanged(false);	
    	})
		.subscribe();
    }
    
    private void registCancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		
    		// language setting
    		if (cb_lang.getSelectionModel().getSelectedIndex()!=langIdx) {
	    		User user = server.getLoginUser();
	    		String lang = user.getLanguage();
	    		int idx = getLangIndex(lang);
	    		cb_lang.getSelectionModel().select(idx);
    		}
    		
    		// radius setting
    		User loginUser = server.getLoginUser();
        	if (loginUser.getViewType()==EViewType.RADIUS)	viewGroup.selectToggle(rb_radius);
        	else viewGroup.selectToggle(rb_frames);  
        		  		
        	int radius = loginUser.getRadius();
        	tf_radius.setText(String.valueOf(radius));
        	
        	validateNumberInput(tf_radius);
        	
        	// data field setting
        	loadReportDataFieldStatus();
        	
        	dataChanged(false);	
    	});
    }
    
    private void registerAction_cbLang() {
    	JavaFxObservable.valuesOf(cb_lang.getSelectionModel().selectedIndexProperty())
    	.subscribe(idx->{
    		dataChanged(true);	
    	});
	}
    
    private void registerAction_tfradius() {
    	JavaFxObservable.changesOf(tf_radius.textProperty())
    	.subscribe(change->{
			dataChanged(true);
		});
    }
    
    private void registerAction_viewGroup() {
    	JavaFxObservable.valuesOf(viewGroup.selectedToggleProperty())
    	.subscribe(toggle->{
    		if (rb_frames.isSelected()) tf_radius.setDisable(true);
    		if (rb_radius.isSelected()) tf_radius.setDisable(false);
			dataChanged(true);
    	});
	}
    
    private void registerAction_datafieldTable() {
    	JavaFxObservable.actionEventsOf(tb_datafield)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		dataChanged(true);	
    	});
    }
    
    //
    private void dataChanged(Boolean flag) {
    	btn_cancel.setDisable(!flag);
    	if(flag) {
    		Boolean tmp = false;
    		
    		if (rb_radius.isSelected() && !validateNumberInput(tf_radius)) tmp = true;
    		
    		btn_apply.setDisable(tmp);
    	}
    	else 
    		btn_apply.setDisable(true);
    }
    
    private Boolean checkOldPassword(String pw) {
    	return server.getLoginUser().isCorrectPassword(pw);
    }
    
    private void changeNewPassword(String new_pw) {
    	User login_user = server.getLoginUser();
    	login_user.setPassword(new_pw);
    	server.updateUser(login_user);
    	
    	//
    	tf_oldpw.setText("");
    	tf_newpw1.setText("");
    	tf_newpw2.setText("");
    }
    
    private void changeLanguage(Locale locale) {
    	User login_user = server.getLoginUser();
    	login_user.setLanguage(locale.toString());
    	server.updateUser(login_user);
    	
		logger.debug("apply user language:{}", locale);
    	I18N.setLocale(locale);
    }
    
    private void setupLanguages() {

    	locales = I18N.getSupportedLocales();
    	languages = new ArrayList<>();
    	
    	locales.forEach(locale->{
    		languages.add(I18N.getDisplayLaguage(locale));
    	});
    	
    	cb_lang.getItems().clear();
    	cb_lang.getItems().addAll(languages);
    	    	
    	User user = server.getLoginUser();
    	String lang = user.getLanguage();
    	logger.debug("user language setting:{}", lang);
    	langIdx = getLangIndex(lang);
    	if (langIdx<0) {
    		logger.debug("cannot get user setting, set to english");
    		langIdx = getLangIndex(Locale.ENGLISH);
    	}
		logger.debug("language index:{}", langIdx);
    	cb_lang.getSelectionModel().select(langIdx);  	
    }
    
    private void loadReportDataFieldStatus() {
    	User user = server.getLoginUser();
    	
    	if(user.getReportDataField()!=null) {
	    	dataFields.forEach(item->{
	    		switch(item.getField()) {
	    		case FIELD_SCAN_TYPE:  //#364 - v6/v7 coexistence
    				item.setSelected(user.getReportDataField().getScanType());
    				break;
				case FIELD_CANCER_TYPE:
					item.setSelected(user.getReportDataField().getCancerType());
					break;
				case FIELD_DESC:
					item.setSelected(user.getReportDataField().getSampleDesc());
					break;
				case FIELD_DILUTION: //#360 -  dilution for RUO/MD quantitative
					item.setSelected(user.getReportDataField().getDilution());
					break;
				case FIELD_FRAME_ID:
					item.setSelected(user.getReportDataField().getFrameID());
					break;
				case FIELD_FRAME_SEQ:
					item.setSelected(user.getReportDataField().getFrameSeq());
					break;
				case FIELD_MFI_CV:
					item.setSelected(user.getReportDataField().getMfi_cv());
					break;
				case FIELD_MFI_SD:
					item.setSelected(user.getReportDataField().getMfi_sd());
					break;
				case FIELD_MICRODISC_DESC:
					item.setSelected(user.getReportDataField().getMicroDiscDesc());
					break;
				case FIELD_MICRODISC_TYPE:
					item.setSelected(user.getReportDataField().getMicroDiscType());
					break;
				case FIELD_PATIENT_NAME:
					item.setSelected(user.getReportDataField().getPatientName());
					break;
				case FIELD_PATINET_DOB:
					item.setSelected(user.getReportDataField().getPatientDOB());
					break;
				case FIELD_SPECIMEN_ID:
					item.setSelected(user.getReportDataField().getSpecimenID());
					break;
				default:
					break;	    		
	    		}
	    	});
    	}
    }

	private int getLangIndex(Locale locale) {
    	return getLangIndex(locale.toString());
    }
    
    private int getLangIndex(String lang) {
    	if (null != lang) {
	    	for (int i=0; i<locales.size(); i++) {
	    		if (0==locales.get(i).toString().compareTo(lang)) return i;
	    	}
    	}
    	return -1;
    }
    
    private void addDataFieldItem(Boolean selected, DataFieldEnum field) {
    	DataFieldInfo info = new DataFieldInfo(selected, field);
    	dataFields.add(info);
    }
    
    private boolean validateNumberInput(TextField node) {
    	try {
        	if (node.getText().isEmpty()) {
    			node.pseudoClassStateChanged(errorCss, true);
        		return false;
        	}        	
    		int radius = Integer.valueOf(node.getText());
    		if (radius<=0) {
    			node.pseudoClassStateChanged(errorCss, true);
    			return false;
    		}
    		node.pseudoClassStateChanged(errorCss, false);
    		return true;
    	} catch (Exception ex) {
    		logger.error("incorrect radius input value:{} error:{}", node.getText(), ex.getMessage());
    		node.pseudoClassStateChanged(errorCss, true);    		
    	}
		return false;
    }
    

    
    private class DataFieldInfo {
    	
    	private BooleanProperty selected;
    	private StringProperty 	fieldName;
    	private DataFieldEnum field;	
    	
    	public DataFieldInfo(Boolean select, DataFieldEnum field) {
    		this.field = field;
    		selected = new SimpleBooleanProperty(select);
    		fieldName = new SimpleStringProperty(); //#393: 多國語言修正
    		fieldName.bind(I18N.createStringBinding(field.getDesc())); //#393: 多國語言修正
    	}
    	
    	public Boolean getSelected() {
    		return selected.get();
    	}
    	public void setSelected(Boolean value) {
    		selected.set(value);
    	}
    	public BooleanProperty selectedProperty() {
    		return selected;
    	}
    	/***************************************
    	public String getFieldName() {
    		return FieldName.get();
    	}
    	public void setFieldName(String name) {
    		FieldName.set(name);
    	}
    	****************************************/
    	public StringProperty fieldNameProperty() {
    		return fieldName;
    	}
    	public DataFieldEnum getField() {
    		return this.field;
    	}
    }

	@Override
	public void onSelected() {
		super.onSelected();
		
		loadSystemSettings();
	}

}
