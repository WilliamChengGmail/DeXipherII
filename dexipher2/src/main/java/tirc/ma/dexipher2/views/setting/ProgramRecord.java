package tirc.ma.dexipher2.views.setting;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher_model.EPrivilege;

public class ProgramRecord {

	//private StringProperty ProgramName;
	//private StringProperty FunctionName;
	private StringProperty Description;
	private BooleanProperty Value;
	
	//#393: 多國語言修正
	private StringProperty mainFunction = new SimpleStringProperty("");
	private StringProperty subFunction = new SimpleStringProperty("");
	private EPrivilege mainPrivilege;
	private EPrivilege subPrivilege;
	
	public ProgramRecord() {
		//ProgramName = new SimpleStringProperty("");
		//FunctionName = new SimpleStringProperty("");
		Description = new SimpleStringProperty("");
		Value = new SimpleBooleanProperty(false);
	}
	
	public StringProperty mainFunctionProperty() {
		mainFunction.set(getI18N(mainPrivilege));
		return mainFunction;
	}
	
	public StringProperty subFunctionProperty() {
		subFunction.set(getI18N(subPrivilege));
		return subFunction;
	}
	
	public void setMainPrivilege(EPrivilege privilege) {
		this.mainPrivilege = privilege;
	}
	
	public EPrivilege getMainPrivilege() {
		return this.mainPrivilege;
	}

	public EPrivilege getSubPrivilege() {
		return subPrivilege;
	}

	public void setSubPrivilege(EPrivilege subPrivilege) {
		this.subPrivilege = subPrivilege;
	}
	//#393: 多國語言修正
	private String getI18N(EPrivilege privilege) {
		String ret = privilege.name();
		switch(privilege) {
		case M_Calibration:
			ret = I18N.get("main.calib_tab");
			break;
		case M_IntelliPlexAssayKit:
			ret = I18N.get("main.kit_assay_tab");
			break;
		case M_New_Assay:
			ret = I18N.get("main.new_assay_tab");
			break;
		case M_Analyze:
			ret = I18N.get("main.run_tab");
			break;	
		case M_Module:
			ret = I18N.get("main.module_tab");
			break;
		case M_QuickRead:
			ret = I18N.get("main.quick_read_tab");
			break;
		case M_Report:
			ret = I18N.get("main.report_tab");
			break;
		case M_Setting:
			ret = I18N.get("main.settings_tab");
			break;
		case M_SystemInfo:
			ret = I18N.get("main.info_tab");
			break;
		case F_About_View:
			ret = I18N.get("systemlog.about_tab");
			break;
		case F_Calibration_Calibrate:
			ret = I18N.get("calibration.calibrate_button");
			break;
		case F_Calibration_Import:
			ret = I18N.get("calibration.import_button");
			break;
		case F_DataTransfer_Transfer:
			ret = String.join(", ", I18N.get("setting.data_transfer_tab"), I18N.get("setting.datatransfer.transfer_btn"));
			break;
		case F_ENC_Import:
			ret = String.join(", ", I18N.get("setting.enc_tab"), I18N.get("setting.enc.import_btn"));
			break;
		case F_ErrorCode_View:
			ret = I18N.get("systemlog.error_code_tab");
			break;
		case F_LicenseGenerateTool_Generate:
			ret = String.join(", ", I18N.get("systemlog.license_generator_tab"), I18N.get("systemlog.generate_btn"));
			break;
		case F_LicenseGenerateTool_Load:
			ret = String.join(", ", I18N.get("systemlog.license_generator_tab"), I18N.get("systemlog.load_btn"));
			break;
		case F_Log_View:
			ret = I18N.get("systemlog.log_tab");
			break;
		case F_MD_Qualitative_Create:
			ret = String.join(", ", I18N.get("main.md_qualitative_tab"), I18N.get("qualitative.md_run_btn"));
			break;
		case F_MD_Quantitative_Create:
			ret = String.join(", ", I18N.get("main.md_quantitative_tab"), I18N.get("quantitative.md_run_btn"));
			break;
		case F_Monitor_View:
			ret = I18N.get("systemlog.monitor_tab");
			break;
		case F_Panel_Clone:
			ret = String.join(", ", I18N.get("main.panel_tab"), I18N.get("Panel.clone_btn"));
			break;
		case F_Panel_Create:
			ret = String.join(", ", I18N.get("main.panel_tab"), I18N.get("Panel.create_btn"));
			break;
		case F_Panel_Delete:
			ret = String.join(", ", I18N.get("main.panel_tab"), I18N.get("Panel.delete_btn"));
			break;
		case F_Panel_Modify:
			ret = String.join(", ", I18N.get("main.panel_tab"), I18N.get("Panel.modify_btn"));
			break;
		case F_Panel_View:
			ret = String.join(", ", I18N.get("main.panel_tab"), I18N.get("Panel.view_btn"));
			break;
		case F_PiCodeMark_Import:
			ret = String.join(", ", I18N.get("setting.pi_code_mark_tab"), I18N.get("setting.picodemark.import_btn"));
			break;
		case F_Plexbio_Apply:
			ret = String.join(", ", I18N.get("setting.plexbio_tab"), I18N.get("setting.system.apply_btn"));
			break;
		case F_Protocol_Clone:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.clone"));
			break;
		case F_Protocol_Delete:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.delete"));
			break;
		case F_Protocol_Export:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.export"));
			break;
		case F_Protocol_Import:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.import"));
			break;
		case F_Protocol_Modify:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.modify"));
			break;
		case F_Protocol_NewQualitative:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.new_qualitative"));
			break;
		case F_Protocol_NewQuantitative:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.new_quantitative"));
			break;
		case F_Protocol_Permission:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.permission"));
			break;
		case F_Protocol_View:
			ret = String.join(", ", I18N.get("main.protocol_tab"), I18N.get("protocol.button.view"));
			break;
		case F_QuickRead_Run:
			ret = String.join(", ", I18N.get("main.quick_read_tab"), I18N.get("quickread.run_btn"));
			break;
		case F_QuickRead_SameAs:
			ret = String.join(", ", I18N.get("main.quick_read_tab"), I18N.get("quickread.same_as_btn"));
			break;
		case F_RUO_Qualitative_Create:
			ret = String.join(", ", I18N.get("main.ruo_qualitative_tab"), I18N.get("qualitative.ruo_run_btn"));
			break;
		case F_RUO_Quantitative_Create:
			ret = String.join(", ", I18N.get("main.ruo_quantitative_tab"), I18N.get("quantitative.ruo_run_btn"));
			break;
		case F_Report_ApplyProtocol:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.apply_protocol_btn"));
			break;
		case F_Report_Data:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.raw_data_btn"));
			break;
		case F_Report_Export:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.export_btn"));
			break;
		case F_Report_Import:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.import_btn"));
			break;
		case F_Report_Permission:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.permission_btn"));
			break;
		case F_Report_Report:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.report_btn"));
			break;
		case F_Report_Run:
			ret = String.join(", ", I18N.get("main.report_tab"), I18N.get("assays.continue_run_btn"));
			break;
		case F_RoleManager_Apply:
			ret = String.join(", ", I18N.get("setting.role_manager_tab"), I18N.get("setting.rolemanager.apply_btn"));
			break;
		case F_Run_Data:
			ret = I18N.get("run.raw_button");
			break;
		case F_Run_Run:
			ret = I18N.get("run.run_button");
			break;
		case F_SystemSetting_Apply:
			ret = String.join(", ", I18N.get("setting.system_tab"), I18N.get("setting.system.apply_btn"));
			break;
		case F_UserManager_Clone:
			ret = String.join(", ", I18N.get("setting.user_manager_tab"), I18N.get("setting.usermanager.clone_btn"));
			break;
		case F_UserManager_Create:
			ret = String.join(", ", I18N.get("setting.user_manager_tab"), I18N.get("setting.usermanager.create_btn"));
			break;
		case F_UserManager_Delete:
			ret = String.join(", ", I18N.get("setting.user_manager_tab"), I18N.get("setting.usermanager.delete_btn"));
			break;
		case F_UserManager_Modify:
			ret = String.join(", ", I18N.get("setting.user_manager_tab"), I18N.get("setting.usermanager.modify_btn"));
			break;
		case F_UserManager_View:
			ret = String.join(", ", I18N.get("setting.user_manager_tab"), I18N.get("setting.usermanager.view_btn"));			
			break;
		case F_User_Apply:
			ret = String.join(", ", I18N.get("setting.user_tab"), I18N.get("setting.user.apply_btn"));			
			break;
		case F_User_ChangePasswd:
			ret = String.join(", ", I18N.get("setting.user_tab"), I18N.get("setting.user.change_btn"));	
			break;
		default:
			break;
		}
		
		return ret;
	}
	
	//#393: 多國語言修正
	/******************************************** 
	// Program Name
	public String getProgramName() {
		return ProgramName.get();
	}
	public void setProgramName(String name) {
		ProgramName.set(name);
	}
	public StringProperty ProgramNameProperty() {
		return ProgramName;
	}
	
	// Function Name
	public String getFunctionName() {
		return FunctionName.get();
	}
	public void setFunctionName(String name) {
		FunctionName.set(name);
	}
	public StringProperty FunctionNameProperty() {
		return FunctionName;
	}
	***********************************************/
	// Description
	public String getDescription() {
		return Description.get();
	}
	public void setDescription(String desc) {
		Description.set(desc);
	}
	public StringProperty DescriptionProperty() {
		return Description;
	}

	// Value
	public Boolean getValue() {
		return Value.get();
	}
	public void setValue(Boolean flag) {
		Value.set(flag);
	}
	public BooleanProperty ValueProperty() {
		return Value;
	}
}
