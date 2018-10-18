package tirc.ma.dexipher_model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import tirc.authority.Session;
/**
 * Log相關操作方法，新增、查詢、刪除及設定別名等功能
 * @see Log
 */
public interface LogModel {
	/**
	 * 建立Log
	 * @param log
	 */
	void create(Log log);
	/**
	 * 查詢所有Log
	 * @return 所有Log
	 */
	List<Log> findAll(Session session);
	/**
	 * 查詢Log
	 * @param logID 指定的Log ID
	 * @return Log
	 */
	Log findByID(Session session, String logID ) ;
	/**
	 * 查詢符合條件的Log
	 * @param instrumentSn 機器序號
	 * @param dexipherSn 軟體序號
	 * @param logType 記錄類型(OPERATION:操作;HARDWARE_ERR:硬體錯誤;SOFTWARE_ERR:軟體錯誤)
	 * @param packageName 記錄log當下的packageName
	 * @param sourceType 記錄物件類別(Panel、Protocol、Assay)
	 * @param action 執行動作(INSERT、UPDATE、DELETE...)
	 * @param detail 細節描述
	 * @param account 使用者帳號
	 * @param begin 起始時間
	 * @param end 結束時間
	 * @param nickname 暱稱
	 * @param sourceId 記錄物件ID
	 * @return 符合條件的Log列表
	 * @see ELogType
	 * @see EAction
	 */
	List<Log> findByFilter(Session session, String instrumentSn,String dexipherSn, ELogType logType,String packageName,
			String sourceType,EAction action,String detail,String account,LocalDate begin, LocalDate end,String nickname,String sourceId);
	/**
	 * 刪除Log
	 * @param logID 指定的Log ID
	 */
	void delete(Session session, String logID);
	/**
	 * 設定nickname
	 * @param nickname
	 */
	public void setNickname(Session session,Nickname nickname);
	/**
	 * 查詢暱稱
	 * @param dexipherSn 指定的軟體序號
	 * @return 暱稱
	 */
	String getNickname(Session session, String dexipherSn);
	/**
	 * 查詢所有的機器序號
	 * @return 所有的機器序號
	 */
	List<String> findAllInstrumentSn(Session session);
	/**
	 * 查詢所有的軟體序號
	 * @return 所有的軟體序號
	 */
	List<String> findAllDexipherSn(Session session);
	/**
	 * 查詢伺服器資訊
	 * @return 伺服器資訊
	 * @see ServerInfo
	 */
	ServerInfo getServerInfo();
	
	void create(Session session, String instrumentSn,EAction action, Class<?> sourceType, String sourceId,
			String object,String note);
	
	void createError(Session session, Exception exception);
}
