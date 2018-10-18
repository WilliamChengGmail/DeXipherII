package tirc.ma.dexipher_model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collection;
import java.util.List;

import tirc.authority.Session;
/**
 * RawAssay相關操作方法，包含上傳bead、上傳圖片及查詢等相關功能
 * @see RawAssay
 */
public interface RawAssayModel {
	/**
	 * 上傳beads資料
	 * @param rawAssayID 指定的rawAssay ID
	 * @param wellIdx 指定的well index
	 * @param desc 對該well的描述
	 * @param beads 上傳的beads
	 * @param status well的狀態(PREPARE:初始狀態，沒經過任何變更;RECOGNITION_SUCCESS:辨識成功;MATCH_SUCCESS:KitEnc比對成功;EXPIRED:實驗逾期;
	 * 		INTERRUPTED:當該assay不允許暫停，卻發生強制暫停的情況，該well會被設定為中斷狀態;ZQ_COUNT_ERROR:當該well的ZQ組合數量不等於2;
	 * 		FOCUS_ERROR:對焦失敗;RECOGNITION_ERROR:辨識失敗;DUPLICATE_INCONSISTENT:多重複應用時，well的bead組成不一致;
	 * 		UNKNOWN:該well符合規範(ZQ數量正確)，但沒有對應的KitEnc)
	 * @param version 辨識的版本(None:初始狀態;V6:使用V6辨識引擎;V7:使用V7辨識引擎)
	 * @see Bead
	 * @see EAssayWellStatus
	 * @see ERecognitionVersion
	 */
	void updateAssayWell(Session session, String rawAssayID, int wellIdx, String desc, Collection<Bead> beads,
			EAssayWellStatus status, ERecognitionVersion version);
	
	/**
	 * 更新客戶端掃盤狀態
	 * @param info
	 * @see ClientInfo
	 */
	void updateClientInfo(Session session,ClientInfo info);
	
	/**
	 * 查詢所有客戶端掃盤狀態
	 * @return 所有客戶端掃盤狀態
	 * @see ClientInfo
	 */
	List<ClientInfo> getAllClientInfo(Session session);

	/**
	 * 查詢RawAssay是否存在
	 * @param assayName 指定的Assay name
	 * @return RawAssay是否存在
	 */
	boolean existsByName(Session session, String assayName);
	
	/**
	 * 查詢RawAssay
	 * @param rawAssayID 指定的RawAssay ID
	 * @return RawAssay
	 */
	RawAssay findRawAssayById(Session session, String rawAssayID);

	/**
	 * 上傳圖片
	 * @param rawAssayID 指定的rawAssay ID
	 * @param format 拍照的格式(RAW, JPEG_80)
	 * @param wellIdx 指定的well index
	 * @param frameIdx 指定的frame index
	 * @param type Frame的型式(WL, F1, F2)
	 * @param is 圖片資料
	 * @throws IOException
	 * @see EFrameFormat
	 * @see EFrameType
	 */
	void setFrame(Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx, EFrameType type,
			InputStream is) throws IOException ;
	
	/**
	 * 取得圖片
	 * @param rawAssayID 指定的rawAssay ID
	 * @param format 拍照的格式(RAW, JPEG_80)
	 * @param wellIdx 指定的well index
	 * @param frameIdx 指定的frame index
	 * @param type Frame的型式(WL, F1, F2)
	 * @return 圖片資料
	 * @throws IOException
	 * @see EFrameFormat
	 * @see EFrameType
	 */
	InputStream getFrame(Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx,
			EFrameType type)throws IOException ;
	
	/**
	 * 查詢RawAssay所有分類
	 * @return RawAssay所有分類
	 */
	List<String> findAllCategories(Session session);
	
	/**
	 * 查詢所有RawAssay ID
	 * @return 所有RawAssay ID
	 */
	List<String> findAllRawAssays(Session session);
	
	/**
	 * 刪除RawAssay
	 * @param id 指定的RawAssay ID
	 */
	void deleteRawAssay(Session session, String id);
	
	/**
	 * 更新Assay，即時檢查該Assay是否發生timeout、expired、suspend等情況，並根據發生的情況更新Assay狀態
	 * @param rawAssayId 指定的rawAssay ID
	 */
	void refresh(Session session, String rawAssayId);

	/**
	 * 查詢指定RawAssay所有的RawAssayWell
	 * @param rawAssayId 指定的RawAssay ID
	 * @return 指定RawAssay所有的RawAssayWell
	 */
	List<RawAssayWell> findAllRawAssayWells(Session session,String rawAssayId);
	
	/**
	 * 檢查Assay是否符合系統規範的暫停狀態
	 */
	void checkAssaySuspend();


	



}