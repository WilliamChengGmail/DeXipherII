package tirc.ma.dexipher_config;

import java.io.File;
import java.nio.file.Paths;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * DeXipher Server 系統設定 
 */
//@JsonPropertyOrder(alphabetic=true)
public class ServerSettings extends AbstractSettings {
	/**
	 * 應用程式Home
	 */
	public final static String HOME_PATH = System.getenv("PUBLIC") + File.separator +"dexipher-server";
	/**
	 *  設定檔檔名
	 */
	public final static String FILE_NAME = "server-settings.json";
	/**
	 * 設定檔完整路徑
	 */
	public final static String FILE_NAME_WITH_PATH = HOME_PATH + File.separator + FILE_NAME;
	/**
	 * 預設實驗照片儲存位置
	 */
	public final static String FRAME_FOLDER = "images";
	/**
	 * 預設KitEnc檔案儲存位置
	 */
	public final static String KITENC_FOLDER = "kitEnc";
	/**
	 * 預設備份Assay儲存位置
	 */
	public final static String BACKUP_FOLDER = "backup";
	/**
	 * 預設暫存目錄
	 */
	public final static String TEMP_FOLDER = "temp";
	
	/**
	 * 資料庫連線字串
	 */
	public final static String DB_CONN_URL_STR  	= "jdbc:sqlserver://%s";
	/**
	 * 資料庫登入名稱
	 */
	public final static String DEFAULT_DB_USER 		= "DeXipher2";
	/**
	 * 資料庫登入帳號
	 */
	public final static String DEFAULT_DB_PASSWORD 	= "DeXipher2";
	
	private static ServerSettings instance = null;
	
	protected ServerSettings(){
	}	
	
	/**
	 *  載入預設值
	 */
	@Override
	public boolean loadDefault() {
		boolean change = false;
		if (loadDefault("db_address", "")) change = true; // ex: 192.168.2.36:49190, empty string for default value
		if (loadDefault("db_username", "")) change = true; // empty string for default value
		if (loadDefault("db_password", "")) change = true; // empty string for default value
		if (loadDefault("storage_warning_size", 10)) change = true; // G
		//if (loadDefault("frame_location", FRAME_LOCATION)) change = true;
		//if (loadDefault("kitEnc_location", KITENC_LOCATION)) change = true;
		//if (loadDefault("backup_location", BACKUP_LOCATION)) change = true;
		//if (loadDefault("temp_location", TEMP_LOCATION)) change = true;
		
		//#588 - 在PlexBio設定中，Calibration預設值改為 Expiration:30, Reminder:5
		if (loadDefault("calibration_expiration_days", 30)) change = true; // days
		if (loadDefault("reminder_start_days", 5)) change = true; // days
		
		if (loadDefault("allow_MD_suspend", false)) change = true;
		if (loadDefault("MD_expired_hours", 24)) change = true; // hours //#503 - [CR20190417-2.10.25] 預設值24
		if (loadDefault("allow_RUO_suspend", false)) change = true;
		if (loadDefault("RUO_expired_hours", 24)) change = true; // hours //#503 - [CR20190417-2.10.25] 預設值24
		if (loadDefault("enableUserNumber", 10)) change = true;
		if (loadDefault("assay_backup_days", 30)) change = true; // days
		if (loadDefault("allow_mixed_scan", false)) change = true;
		//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
		if (loadDefault("kitEnc_match_rate", 2)) change = true;
		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		if (loadDefault("generic_view_radius", 3200)) change = true;
		if (loadDefault("quantitative_view_radius", 2400)) change = true;
		//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
		if (loadDefault("a1_calib_offset_x", 2400)) change = true;
		if (loadDefault("a1_calib_offset_y", 2400)) change = true;
		
		//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
		if (loadDefault("data_location",HOME_PATH)) change = true;
		
		//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
		if (loadDefault("low_bead_count", 5)) change = true;
		
		//#588 - 在PlexBio設定中，Calibration預設值改為 Expiration:30, Reminder:5
		if (getVer()<3) {
			this.setVer(3);
			this.getData().put("calibration_expiration_days", 30);
			this.getData().put("reminder_start_days", 5);
			change |= true;;
		}
				
		return change;
	}
	
	public boolean revise() {
		boolean change = false;
		
		if (null!=getData().remove("frame_location"))  change |= true;
		if (null!=getData().remove("kitEnc_location"))  change |= true;
		if (null!=getData().remove("backup_location"))  change |= true;
		if (null!=getData().remove("temp_location"))  change |= true;
		

		
		return change;
	}
	
	/**
	 * 取得設定檔路徑
	 */
	@Override
	public String getSettingFilePath() {
		return FILE_NAME_WITH_PATH;
	}
	
	public static ServerSettings getInstance(){
		if(instance == null){
			instance = (ServerSettings)createInstance(ServerSettings.class, FILE_NAME_WITH_PATH);
		}
		return instance;
	}
	/**
	 * 取得儲存警告空間設定
	 * @return
	 */
	@JsonIgnore	
	public int getStorage_warning_size() {
		return get("storage_warning_size");
	}
	@JsonIgnore	
	public void setStorage_warning_size(int storage_warning_size) {
		set("storage_warning_size", storage_warning_size);
	}
	/**
	 * 取得資料庫連線字串
	 * Example: 192.168.158.181:52226
	 * @return
	 */
	@JsonIgnore	
	public String getDb_url() {
		return get("db_address");
	}
	@JsonIgnore	
	public void setDb_url(String db_url) {
		set("db_address", db_url);
	}
	/**
	 * 取得資料庫登入名稱
	 * @return
	 */
	@JsonIgnore	
	public String getDb_username() {
		return get("db_username");
		
	}
	@JsonIgnore	
	public void setDb_username(String db_username) {
		set("db_username", db_username);
	}
	/**
	 * 取得資料庫登入密碼
	 * @return
	 */
	@JsonIgnore	
	public String getDb_password() {
		return get("db_password");
	}
	@JsonIgnore	
	public void setDb_password(String db_password) {
		set("db_password", db_password);
	}
	/**
	 * 取得校正過期逾期天數
	 * @return
	 */
	@JsonIgnore	
	public int getCalibration_expiration_days() {
		return get("calibration_expiration_days");
	}
	@JsonIgnore	
	public void setCalibration_expiration_days(int calibration_expiration_days) {
		set("calibration_expiration_days", calibration_expiration_days);
	}
	/**
	 * 取得校正提醒天數
	 * @return
	 */
	@JsonIgnore	
	public int getReminder_start_days() {
		return get("reminder_start_days");
	}
	@JsonIgnore	
	public void setReminder_start_days(int reminder_start_days) {
		set("reminder_start_days", reminder_start_days);
	}
	/**
	 * 取得MD實驗暫停後過期設定 (單位:小時)
	 * @return
	 */
	@JsonIgnore	
	public int getMD_expired_hours() {
		return get("MD_expired_hours");
	}
	@JsonIgnore	
	public void setMD_expired_hours(int mD_expired_hours) {
		set("MD_expired_hours", mD_expired_hours);
	}
	/**
	 * MD實驗是否允許暫停
	 * @return
	 */
	@JsonIgnore	
	public boolean isAllow_MD_suspend() {
		return get("allow_MD_suspend");
	}
	@JsonIgnore	
	public void setAllow_MD_suspend(boolean allow_MD_suspend) {
		set("allow_MD_suspend", allow_MD_suspend);
	}
	/**
	 * RUO實驗是否允許暫停
	 * @return
	 */
	@JsonIgnore	
	public boolean isAllow_RUO_suspend() {
		return get("allow_RUO_suspend");
	}
	@JsonIgnore	
	public void setAllow_RUO_suspend(boolean allow_RUO_suspend) {
		set("allow_RUO_suspend", allow_RUO_suspend);
	}
	/**
	 * 取得RUO實驗暫停後過期設定 (單位:小時)
	 * @return
	 */
	@JsonIgnore	
	public int getRUO_expired_hours() {
		return get("RUO_expired_hours");				
	}
	@JsonIgnore	
	public void setRUO_expired_hours(int rUO_expired_hours) {
		set("RUO_expired_hours", rUO_expired_hours);
	}
	/**
	 * 取得有效使用者數目設定
	 * @return
	 */
	@JsonIgnore	
	public int getEnableUserNumber() {
		return get("enableUserNumber");
	}
	@JsonIgnore	
	public void setEnableUserNumber(int enableUserNumber) {
		set("enableUserNumber", enableUserNumber);
	}

	/**
	 * 取得一個完成的實驗移動到備份目錄的時間 
	 * @return
	 */
	@JsonIgnore	
	public int getAssay_backup_days() {
		return get("assay_backup_days");
	}
	@JsonIgnore	
	public void setAssay_backup_days(int assay_backup_days) {
		set("assay_backup_days", assay_backup_days);
	}
	/**
	 * 實驗是否允許混合V6、V7辨識
	 * @return
	 */
	@JsonIgnore	
	public boolean isAllow_mixed_scan() {
		return get("allow_mixed_scan");
	}
	@JsonIgnore	
	public void setAllow_mixed_scan(boolean allow_mixed_scan) {
		set("allow_mixed_scan", allow_mixed_scan);
	}
	/**
	 * kit_enc比對率
	 * @return
	 */
	@JsonIgnore	
	public int getKitEnc_match_rate() {
		return get("kitEnc_match_rate");
	}
	@JsonIgnore	
	public void setKitEnc_match_rate(int kitEnc_match_rate) {
		set("kitEnc_match_rate", kitEnc_match_rate);
	}	
	
	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
	@JsonIgnore
	public int getGeneric_view_radius() {
		return get("generic_view_radius");
	}
	@JsonIgnore	
	public void setGeneric_view_radius(int radius) {
		set("generic_view_radius", radius);
	}
	@JsonIgnore
	public int getQuantitative_view_radius() {
		return get("quantitative_view_radius");
	}
	@JsonIgnore	
	public void setQuantitative_view_radius(int radius) {
		set("quantitative_view_radius", radius);
	}
	
	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
	@JsonIgnore
	public int getA1_calib_offset_x() {
		return get("a1_calib_offset_x");
	}
	@JsonIgnore	
	public void setA1_calib_offset_x(int radius) {
		set("a1_calib_offset_x", radius);
	}
	@JsonIgnore
	public int getA1_calib_offset_y() {
		return get("a1_calib_offset_y");
	}
	@JsonIgnore	
	public void setA1_calib_offset_y(int radius) {
		set("a1_calib_offset_y", radius);
	}
	
	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
	@JsonIgnore
	public int getLow_bead_count() {
		return get("low_bead_count");
	}
	@JsonIgnore	
	public void setLow_bead_count(int count) {
		set("low_bead_count", count);
	}	


	@JsonIgnore
	public String getData_location() {
		return get("data_location");
	}	
	@JsonIgnore
	public  void setData_location(String location) {
		set("data_location", location);
	}	
	
	/**
	 * 取得實驗照片儲存位置
	 * @return
	 */
	@JsonIgnore	
	public String getFrame_location() {
		return Paths.get(getData_location(), FRAME_FOLDER).normalize().toString();
	}
	/**
	 * 取得KitEnc檔案儲存位置
	 * @return
	 */
	@JsonIgnore	
	public String getKitEnc_location() {
		return Paths.get(getData_location(), KITENC_FOLDER).normalize().toString();
	}	
	/**
	 * 取得暫存目錄
	 * @return
	 */
	@JsonIgnore	
	public String getTemp_location() {
		return Paths.get(getData_location(), TEMP_FOLDER).normalize().toString();
	}
	/**
	 * 取得備份目錄
	 * @return
	 */
	@JsonIgnore	
	public String getBackup_location() {
		return Paths.get(getData_location(), BACKUP_FOLDER).normalize().toString();
	}	
	
}
