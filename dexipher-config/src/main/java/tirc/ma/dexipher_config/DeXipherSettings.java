package tirc.ma.dexipher_config;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 *	DeXipher Client 系統設定
 */
//@JsonPropertyOrder(alphabetic=true)
public class DeXipherSettings  extends AbstractSettings {
	/**
	 * 應用程式Home
	 */
	@JsonIgnore
	public static String HOME_PATH = System.getenv("PUBLIC") + File.separator + "dexipher";
	/**
	 * 設定檔檔名
	 */
	@JsonIgnore
	public final static String FILE_NAME = "dexipher-settings.json";
	/**
	 * 設定檔完整路徑
	 */
	@JsonIgnore
	public final static String FILE_NAME_WITH_PATH = HOME_PATH + File.separator + FILE_NAME;
	/**
	 * 預設相片儲存位置
	 */
	@JsonIgnore
	public final static String IMAGE_LOCATION = HOME_PATH + File.separator + "images";
	
	//#551 - 所有時區統一美式顯示:”月/日/年,時間
	@JsonIgnore
	private DateTimeFormatter date_time_formatter = null;
	@JsonIgnore
	private DateTimeFormatter date_formatter = null;
	
	private static DeXipherSettings instance = null;

	protected DeXipherSettings(){		
	}	
	
	/**
	 * 載入預設值
	 */
	@Override
	public boolean loadDefault() {
		boolean change = false;
		// reader settings
		if (loadDefault("reader_a1_pos_x", 41463)) change = true;
		if (loadDefault("reader_a1_pos_y", 20989)) change = true;
		if (loadDefault("reader_a1_pos_z", 46000)) change = true;
		if (loadDefault("reader_frame_pattern", "take21")) change = true;
		if (loadDefault("reader_fl_calib_data", "")) change = true;
		if (loadDefault("reader_plate_calib_data", Arrays.asList(new Double[] { 0.0, 0.0 }))) change = true;
		if (loadDefault("reader_bl_exposure_time", 18000)) change = true;
		if (loadDefault("reader_fl1_exposure_time", 200000)) change = true;
		if (loadDefault("reader_fl2_exposure_time", 50000)) change = true;
		if (loadDefault("reader_af_range", 1200)) change = true;
		if (loadDefault("reader_af_adj_range", 600)) change = true;
		if (loadDefault("reader_image_location", IMAGE_LOCATION)) change = true;
		if (loadDefault("reader_fl_brightness", 39)) change = true;
		
		// dexipher settings
		if (loadDefault("dexipher_client_sn", "")) change = true;
		if (loadDefault("dexipher_client_name", "")) change = true;
		if (loadDefault("dexipher_storage_capacity_warning", 1)) change = true;
		if (loadDefault("dexipher_jpg_quality", 60)) change = true;
		if (loadDefault("dexipher_delete_raw_image", true)) change = true;
		if (loadDefault("dexipher_app_folders", 
				Arrays.asList(new String[] { 
						"C:\\Program Files\\PlexBio\\APPS", 
						"C:\\Program Files (x86)\\PlexBio\\APPS" }))) change = true;
		
		//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
		//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位
		if (loadDefault("dexipher_default_well_direction",0)) change = true;
		if (loadDefault("dexipher_delete_image_after_uploading", true)) change = true;
		if (loadDefault("dexipher_show_all_sample_columns", false)) change = true;
		
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		if (loadDefault("dexipher_date_time_pattern","MM/dd/yyyy,HH:mm:ss")) change = true;
		if (loadDefault("dexipher_date_pattern","MM/dd/yyyy")) change = true;

		// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO App
		// #576 - 加入預載定量APP程式，在RUO定量檢視時可呼叫此程式
		if (loadDefault("dexipher_ruo_quantitative_app","C:\\Program Files\\PlexBio\\APPS\\Quantitative_APP\\Quantitative_APP.exe")) change = true;
		if (loadDefault("dexipher_ruo_qualitative_app","")) change = true;
		
		// #576 - 加入預載定量APP程式，在RUO定量檢視時可呼叫此程式
		if (getVer()<3) {
			this.setVer(3);
			this.getData().put("dexipher_ruo_quantitative_app","C:\\Program Files\\PlexBio\\APPS\\Quantitative_APP\\Quantitative_APP.exe");
			change = true;
		}
		
		return change;
	}
	/**
	 * 取得設定檔路徑
	 */
	@Override
	public String getSettingFilePath() {
		return FILE_NAME_WITH_PATH;
	}
	/**
	 * 取得設定檔實例
	 * @return
	 */
	public static DeXipherSettings getInstance(){
		if(instance == null){
			instance = (DeXipherSettings)createInstance(DeXipherSettings.class, FILE_NAME_WITH_PATH);
		}
		return instance;
	}
	
	/**
	 * 取得a1_home的x位置
	 * @return
	 */
	@JsonIgnore
	public int getReader_a1_pos_x() {
		return get("reader_a1_pos_x");
	}
	@JsonIgnore
	public void setReader_a1_pos_x(int a1_pos_x) {
		set("reader_a1_pos_x", a1_pos_x);
	}
		
	/**
	 * 取得a1_home的y位置
	 * @return
	 */
	@JsonIgnore
	public int getReader_a1_pos_y() {
		return get("reader_a1_pos_y");
	}

	@JsonIgnore
	public void setReader_a1_pos_y(int a1_pos_y) {
		set("reader_a1_pos_y", a1_pos_y);
	}

	/**
	 * 取得a1_home的z位置
	 * @return
	 */	@JsonIgnore
	public int getReader_a1_pos_z() {
		return get("reader_a1_pos_z");
	}

	@JsonIgnore
	public void setReader_a1_pos_z(int a1_pos_z) {
		set("reader_a1_pos_z", a1_pos_z);
	}
	/**
	 * 取得螢光校正資訊
	 * @return
	 */
	@JsonIgnore
	public String getReader_fl_calib_data() {
		return get("reader_fl_calib_data");
	}

	@JsonIgnore
	public void setReader_fl_calib_data(String calibration_data) {
		set("reader_fl_calib_data", calibration_data);
	}
	/**
	 * 取得預設拍照模版識別名稱
	 * @return
	 */
	@JsonIgnore
	public String getReader_frame_pattern() {
		return get("reader_frame_pattern");
	}

	@JsonIgnore
	public void setReader_frame_pattern(String frame_pattern) {
		set("reader_frame_pattern", frame_pattern);
	}
	/**
	 * 取得相片儲存位置
	 * @return
	 */
	@JsonIgnore
	public String getReader_image_location() {
		return get("reader_image_location");
	}

	@JsonIgnore
	public void setReader_image_location(String image_location) {
		set("reader_image_location", image_location);
	}
	/**
	 * 取得標準對焦範圍
	 * @return
	 */
	@JsonIgnore
	public int getReader_af_range() {
		return get("reader_af_range");
	}

	@JsonIgnore
	public void setReader_af_range(int af_range) {
		set("reader_af_range", af_range);
	}
	/**
	 * 取得調整對焦範圍
	 * <BR>
	 * 當對焦條件允許時，將使用此範圍，加速對焦
	 * @return
	 */
	@JsonIgnore
	public int getReader_af_adj_range() {
		return get("reader_af_adj_range");
	}

	@JsonIgnore
	public void setReader_af_adj_range(int af_adj_range) {
		set("reader_af_adj_range", af_adj_range);
	}
	/**
	 * 取得白光照片曝光時間
	 * @return
	 */
	@JsonIgnore
	public int getReader_bl_exposure_time() {
		return get("reader_bl_exposure_time");
	}

	@JsonIgnore
	public void setReader_bl_exposure_time(int std_exposure_time) {
		set("reader_bl_exposure_time", std_exposure_time);
	}

	/**
	 * 取得螢光照片曝光時間1
	 * @return
	 */
	@JsonIgnore
	public int getReader_fl1_exposure_time() {
		return get("reader_fl1_exposure_time");
	}

	@JsonIgnore
	public void setReader_fl1_exposure_time(int fl1_exposure_time) {
		set("reader_fl1_exposure_time", fl1_exposure_time);
	}
	/**
	 * 取得螢光照片曝光時間2
	 * @return
	 */
	@JsonIgnore
	public int getReader_fl2_exposure_time() {
		return get("reader_fl2_exposure_time");
	}

	@JsonIgnore
	public void setReader_fl2_exposure_time(int fl2_exposure_time) {
		set("reader_fl2_exposure_time", fl2_exposure_time);
	}
	/**
	 * 取得螢光燈功率設定
	 * @return
	 */
	/****************
	@JsonIgnore
	public int getReader_fl_brightness() {
		return get("reader_fl_brightness");
	}

	@JsonIgnore
	public void setReader_fl_brightness(int reader_fl_brightness) {
		set("reader_fl_brightness", reader_fl_brightness);
	}
	****************/
	
	/**
	 * 取得軟體識別碼
	 * @return
	 */
	@JsonIgnore
	public String getDexipher_client_sn() {
		return get("dexipher_client_sn");
	}

	@JsonIgnore
	public void setDexipher_client_sn(String client_id) {
		set("dexipher_client_sn", client_id);
	}
	/*****************
	@JsonIgnore
	public String getDexipher_server_addr() {
		return get("dexipher_server_addr");
	}

	@JsonIgnore
	public void setDexipher_server_addr(String server_ip) {
		set("dexipher_server_addr", server_ip);
	}
	*****************/
	
	/**
	 * 取得馬達移動校正資訊
	 * @return
	 */
	@JsonIgnore
	public List<Double> getReader_plate_calib_data() {		 		
		return get("reader_plate_calib_data");		
	}

	@JsonIgnore
	public void setReader_plate_calib_data(List<Double> reader_plate_calib_data) {
		set("reader_plate_calib_data", reader_plate_calib_data);
	}
	/**
	 * 取得軟體暱稱
	 * @return
	 */
	@JsonIgnore
	public String getDexipher_client_name() {
		return get("dexipher_client_name");
	}

	@JsonIgnore
	public void setDexipher_client_name(String dexipher_client_name) {
		set("dexipher_client_name", dexipher_client_name);
	}
	/**
	 * 取得jpg壓縮率設定
	 * @return
	 */
	@JsonIgnore
	public int getDexipher_jpg_quality() {
		return get("dexipher_jpg_quality");
	}

	@JsonIgnore
	public void setDexipher_jpg_quality(int dexipher_jpg_quality) {
		set("dexipher_jpg_quality", dexipher_jpg_quality);
	}
	/**
	 * 是否刪除原始圖檔
	 * @return
	 */
	@JsonIgnore
	public boolean isDexipher_delete_raw_image() {
		return get("dexipher_delete_raw_image");
	}

	@JsonIgnore
	public void setDexipher_delete_raw_image(boolean dexipher_delete_raw_image) {
		set("dexipher_delete_raw_image", dexipher_delete_raw_image);
	}
	/**
	 * 取得儲存警告空間設定
	 * @return
	 */
	@JsonIgnore
	public int getDexipher_storage_capacity_warning() {
		return get("dexipher_storage_capacity_warning");
	}

	@JsonIgnore
	public void setDexipher_storage_capacity_warning(int dexipher_storage_capacity_warning) {
		set("dexipher_storage_capacity_warning", dexipher_storage_capacity_warning);
	}
	/**
	 * 取得kit app掃描路徑列表
	 * @return
	 */
	@JsonIgnore
	public List<String> getDexipher_app_folders() {
		return get("dexipher_app_folders");
	}

	@JsonIgnore
	public void setDexipher_app_folders(List<String> paths) {
		set("dexipher_app_folders", paths);
	}
	
	//#480 - [CR20190417-2.10.2] 新增 Direction 欄位
	//#481 - [CR20190417-2.10.3][CR20190417-2.10.4] 新增 上傳後刪除 Image File設定欄位, 新增 Activate Portal Service欄位
	@JsonIgnore
	public int getDexipher_default_well_direction() {
		return get("dexipher_default_well_direction");
	}	
	@JsonIgnore
	public void setDexipher_default_well_direction(int dir) {
		set("dexipher_default_well_direction", dir);
	}	
	@JsonIgnore
	public boolean getDexipher_delete_image_after_uploading() {
		return get("dexipher_delete_image_after_uploading");
	}	
	@JsonIgnore
	public void setDexipher_delete_image_after_uploading(boolean b) {
		set("dexipher_delete_image_after_uploading", b);
	}
	@JsonIgnore
	public boolean getDexipher_show_all_sample_columns() {
		return get("dexipher_show_all_sample_columns");
	}	
	@JsonIgnore
	public void setDexipher_show_all_sample_columns(boolean b) {
		set("dexipher_show_all_sample_columns", b);
	}

	//#551 - 所有時區統一美式顯示:”月/日/年,時間
	@JsonIgnore
	public DateTimeFormatter getDateTimeFormatter() {
		if (null==date_time_formatter) {
			String pattern = get("dexipher_date_time_pattern");
			date_time_formatter = DateTimeFormatter.ofPattern(pattern);
		} 
		return  date_time_formatter;
	}	
	@JsonIgnore
	public DateTimeFormatter getDateFormatter() {
		if (null==date_formatter) {
			String pattern = get("dexipher_date_pattern");
			date_formatter = DateTimeFormatter.ofPattern(pattern);
		} 
		return  date_formatter;
	}
	
	// #565 - 在History中選擇Ruo Assay->Report，可呼叫RUO App
	@JsonIgnore
	public String getDexipher_ruo_quantitative_app() {
		return get("dexipher_ruo_quantitative_app");
	}	
	@JsonIgnore
	public void setDexipher_ruo_quantitative_app(String path) {
		set("dexipher_ruo_quantitative_app", path);
	}
	@JsonIgnore
	public String getDexipher_ruo_qualitative_app() {
		return get("dexipher_ruo_qualitative_app");
	}	
	@JsonIgnore
	public void setDexipher_ruo_qualitative_app(String path) {
		set("dexipher_ruo_qualitative_app", path);
	}	
	
}
