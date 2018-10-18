package tirc.ma.dexipher_model;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import tirc.authority.Session;
/**
 * KitEnc相關操作方法，新增、查詢、刪除及上傳下載等功能
 * @see KitEnc
 */
public interface KitEncModel {

	/**
	 * 建立KitEnc
	 * @param kitEnc
	 */
	void create(Session session, KitEnc kitEnc);

	/**
	 * 查詢KitEnc
	 * @param id 指定的KitEnc ID
	 * @return KitEnc
	 */
	KitEnc findByID(Session session, String id);

	/**
	 * 查詢所有的KitEnc id
	 * @return 所有的KitEnc ID
	 */
	List<String> findAllKitEncIds(Session session);

	/**
	 * 刪除KitEnc
	 * @param id 指定的KitEnc id
	 */
	void deleteById(Session session, String id);
	
	/**
	 * 上傳KitEnc檔案
	 * @param id 指定的KitEnc ID
	 * @param inputStream 上傳的檔案
	 * @throws IOException
	 */
	void uploadKitEnc(Session session, String id, InputStream inputStream) throws IOException;
	
	/**
	 * 下載KitEnc檔案
	 * @param id 指定的KitEnc ID
	 * @return KitEnc檔案
	 * @throws IOException
	 */
	InputStream downloadKitEnc(Session session, String id) throws IOException;
	
}