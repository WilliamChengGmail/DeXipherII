package tirc.ma.dexipher_config;

import java.io.File;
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
	public final static String FRAME_LOCATION = HOME_PATH + File.separator +"images";
	/**
	 * 預設KitEnc檔案儲存位置
	 */
	public final static String KITENC_LOCATION = HOME_PATH + File.separator +"kitEnc";
	/**
	 * 預設備份Assay儲存位置
	 */
	public final static String BACKUP_LOCATION = HOME_PATH + File.separator +"backup";
	/**
	 * 預設暫存目錄
	 */
	public final static String TEMP_LOCATION = HOME_PATH + File.separator +"temp";
	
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
		if (loadDefault("frame_location", FRAME_LOCATION)) change = true;
		if (loadDefault("kitEnc_location", KITENC_LOCATION)) change = true;
		if (loadDefault("backup_location", BACKUP_LOCATION)) change = true;
		if (loadDefault("temp_location", TEMP_LOCATION)) change = true;
		if (loadDefault("calibration_expiration_days", 60)) change = true; // days
		if (loadDefault("reminder_start_days", 40)) change = true; // days
		if (loadDefault("allow_MD_suspend", false)) change = true;
		if (loadDefault("MD_expired_hours", 10)) change = true; // hours
		if (loadDefault("allow_RUO_suspend", false)) change = true;
		if (loadDefault("RUO_expired_hours", 10)) change = true; // hours
		if (loadDefault("enableUserNumber", 10)) change = true;
		if (loadDefault("assay_backup_days", 30)) change = true; // days
		if (loadDefault("allow_mixed_scan", false)) change = true;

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
	 * @return
	 */
	@JsonIgnore	
	public String getDb_url() {
		return get("db_url");
	}
	@JsonIgnore	
	public void setDb_url(String db_url) {
		set("db_url", db_url);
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
	 * 取得實驗照片儲存位置
	 * @return
	 */
	@JsonIgnore	
	public String getFrame_location() {
		return get("frame_location");
	}
	@JsonIgnore	
	public void setFrame_location(String frame_location) {
		set("frame_location", frame_location);		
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
	 * 取得KitEnc檔案儲存位置
	 * @return
	 */
	@JsonIgnore	
	public String getKitEnc_location() {
		return get("kitEnc_location");
	}
	@JsonIgnore	
	public void setKitEnc_location(String kitEnc_location) {
		set("kitEnc_location", kitEnc_location);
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
	 * 取得備份目錄
	 * @return
	 */
	@JsonIgnore	
	public String getBackup_location() {
		return get("backup_location");
	}
	@JsonIgnore	
	public void setBackup_location(String backup_location) {
		set("backup_location", backup_location);
	}
	/**
	 * 取得暫存目錄
	 * @return
	 */
	@JsonIgnore	
	public String getTemp_location() {
		return get("temp_location");
	}
	@JsonIgnore	
	public void setTemp_location(String temp_location) {
		set("temp_location", temp_location);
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
}
