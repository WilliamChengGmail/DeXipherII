package tirc.ma.dexipher_model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum EPrivilege {
	F_QuickRead_SameAs( false, true, true ),
	F_QuickRead_Run( true, true, true ),
	F_MD_Qualitative_Create( false, true, true ),
	F_MD_Quantitative_Create( false, true, true ),
	F_RUO_Qualitative_Create( false, false, true ),
	F_RUO_Quantitative_Create( false, false, true ),
	F_Run_Run( true, true, true ),
	F_Run_Data( true, true, true ),
	F_Report_Run( true, true, true ),
	F_Report_ApplyProtocol( false, false, true ),
	F_Report_Data ( true, true, true ),
	F_Report_Report( true, true, true ),
	F_Report_Permission( true, true, true ),
	F_Report_Import( true, true, true ),
	F_Report_Export( true, true, true ),
	F_Protocol_NewQualitative( false, false, true ),
	F_Protocol_NewQuantitative( false, false, true ),
	F_Protocol_Clone( false, false, true ),
	F_Protocol_Modify( false, false, true ),
	F_Protocol_Delete( false, false, true ),
	F_Protocol_View( false, false, true ),
	F_Protocol_Permission( false, false, true ),
	F_Protocol_Import( false, false, true ),
	F_Protocol_Export( false, false, true ),
	F_Panel_Create( false, false, true ),
	F_Panel_Clone( false, false, true ),
	F_Panel_Modify( false, false, true ),
	F_Panel_Delete( false, false, true ),
	F_Panel_View( false, false, true ),
	F_Calibration_Import( true, true, true ),
	F_Calibration_Calibrate( true, true, true ),
	F_SystemSetting_Apply( true, true, true ),
	F_UserManager_Create( true, true, true ),
	F_UserManager_Clone( true, true, true ),
	F_UserManager_Modify( true, true, true ),
	F_UserManager_Delete( true, true, true ),
	F_UserManager_View( true, true, true ),
	F_RoleManager_Apply( true, true, true ),
	F_User_ChangePasswd( true, true, true ),
	F_User_Apply( true, true, true ),
	F_ENC_Import( true, true, true ),
	F_PiCodeMark_Import( true, true, true ),
	F_DataTransfer_Transfer( true, true, true ),
	F_Plexbio_Apply( true, true, true ),
	F_About_View( true, true, true ),
	F_Log_View( true, true, true ),
	F_Monitor_View( true, true, true ),
	F_ErrorCode_View( true, true, true ),
	F_LicenseGenerateTool_Load( true, true, true ),
	F_LicenseGenerateTool_Generate( true, true, true ),
	M_QuickRead,
	M_New_Assay,
	M_IntelliPlexAssayKit,
	M_Analyze,
	M_Report,
	M_Module,
	M_Calibration,
	M_Setting,
	M_SystemInfo,
	S_QuickRead,
	S_MD_Qualitative,
	S_MD_Quantitative,
	S_RUO_Qualitative,
	S_RUO_Quantitative,
	S_Analyze,
	S_Report,
	S_Protocol,
	S_Panel,
	S_Calibration,
	S_SystemSetting,
	S_UserManager,
	S_RoleManager,
	S_User,
	S_ENC,
	S_PiCodeMark,
	S_DataTransfer,
	S_Plexbio,
	S_About,
	S_Log,
	S_Monitor,
	S_ErrorCode,
	S_LicenseGenerateTool,
	DeXipher ;

	private boolean ruo ;
	private boolean md ;
	private boolean base ;
	private int level ;
	private Set<EPrivilege> children ;

	private EPrivilege() {
		this( true, true, true ) ;
	}

	private EPrivilege( boolean base, boolean md, boolean ruo ) {
		this.ruo = ruo ;
		this.md = md ;
		this.base = base ;
	}

	public boolean hasPrivilege( ELicense license ) {
		switch (license) {
		case RUO:
			return ruo ;
		case MD:
			return md ;
		case BASE:
			return base ;
		default:
			return false ;
		}
	}

	public int getLevel() {
		return level ;
	}

	public void setLevel( int level ) {
		this.level = level ;
	}

	public Set<EPrivilege> getChildren() {
		return children ;
	}

	public void setChidlren( Set<EPrivilege> children ) {
		this.children = children ;
	}

}
