package tirc.ma.dexipher_model;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

import tirc.authority.Session;
import tirc.tool.rdbasst.Identifier;
/**
 * Protocol相關操作方法，包含新增、查詢、修改及刪除等功能
 * @see Protocol
 */
public interface ProtocolModel {

	/**
	 * 建立Protocol
	 * @param protocol
	 */
	void create(Session session, Protocol protocol);
	/**
	 * 更新Protocol
	 * @param protocol
	 */
	void update(Session session, Protocol protocol);
	/**
	 * 查詢符合條件的Protocol ID
	 * @param type protocol類型(定性or定量)
	 * @param protocolName protocol name
	 * @param ownerID 建立者的帳號
	 * @param dataGroupName 建立者的群組
	 * @param begin 起始時間
	 * @param end 結束時間
	 * @return 符合條件的Protocol ID
	 * @see EProtocolType
	 */
	List<String> find(Session session, EProtocolType type, String protocolName, String ownerID,
			String dataGroupName, LocalDate begin, LocalDate end);
	/**
	 * 刪除Protocol
	 * @param id 指定的protocol ID
	 */
	void delete(Session session, String id);
	/**
	 * 查詢ProtocolAbstract
	 * @param id 指定的Protocol ID
	 * @return ProtocolAbstract
	 * @see ProtocolAbstract
	 */
	ProtocolAbstract findAbstractByID(Session session, String id);
	/**
	 * 查詢Protocol
	 * @param protocolID 指定的Protocol ID
	 * @return Protocol
	 */
	Protocol findByID(Session session, String protocolID);
	/**
	 * 查詢Protocol是否存在
	 * @param protocolName 指定的Protocol name
	 * @return Protocol是否存在
	 */
	boolean existsByName(Session session, String protocolName);
	
	/**
	 * 匯出Protocol
	 * @param folderName 指定的資料夾
	 * @param id 指定的Protocol ID
	 * @throws Exception
	 */
	void exportProtocol(Session session, String folderName, String id) throws Exception;
	
	/**
	 * 匯出Protocol資料壓縮檔
	 * @param id 指定的Protocol ID
	 * @return Protocol資料壓縮檔
	 */
	InputStream exportProtocolData(Session session, String id);
	
	/**
	 * 匯入Protocol
	 * @param fileName 指定的檔案名稱
	 * @throws Exception
	 */
	void importProtocol(Session session, String fileName) throws Exception;
	
	/**
	 * 匯入Protocol資料壓縮檔
	 * @param inputStream Protocol資料壓縮檔
	 */
	void importProtocolData(Session session, InputStream inputStream);
	
	void refreshStatus();

}