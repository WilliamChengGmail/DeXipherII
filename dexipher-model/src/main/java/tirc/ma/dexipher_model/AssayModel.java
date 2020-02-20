package tirc.ma.dexipher_model;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tirc.authority.Session;

/**
 * Assay相關操作方法，包含新增、刪除、修改及查詢操作，匯入、匯出等功能
 *@see Assay
 */
public interface AssayModel {

	/**
	 * 建立Assay
	 * @param assay
	 */
	void createAssay(Session session, Assay assay);
	/**
	 * 查詢Assay
	 * @param assayID 指定的assay ID
	 * @return Assay
	 */
	Assay findAssayByID(Session session, String assayID);

	/**
	 * 查詢符合條件的AssayAbstract
	 * @param assayName assay名稱
	 * @param begin 起始時間
	 * @param end 結束時間
	 * @param type 分析類別
	 * @param account 使用者帳號 
	 * @param dataGroup 群組名稱
	 * @param keyword 對patient_name及specimen_id這兩個欄位進行相似搜尋
	 * @param assayId 指定的assay ID
	 * @return AssayAbstract列表
	 * @see AssayAbstract
	 * @see EAnalyzerType
	 */
	List<AssayAbstract> findAssayAbstract(Session session, String assayName, LocalDate begin, LocalDate end,
			EAnalyzerType type, String account, String dataGroup, String keyword, String assayId);

	/**
	 * 查詢符合條件的AssayResult
	 * @param assayId 指定的assay ID
	 * @param radius 指定半徑以內
	 * @param validBeadCount 有效bead數量
	 * @return 包含bead詳細資訊的Assay
	 */
	Assay findAssayResult(Session session, String assayId, int radius, int validBeadCount);

	/**
	 * 刪除Assay
	 * @param assayId 指定的assay ID
	 */
	void deleteAssayById(Session session, String assayId);
	/**
	 * 刪除Assay
	 * @param rawAssayId 指定的rawAssay ID
	 */
	void deleteAssayByRawAssayId(Session session, String rawAssayId);

	/**
	 * 更新RawAssay資訊
	 * @param rawAssay 欲更新的RawAssay物件
	 */
	void updateAssayInfo(Session session, RawAssay rawAssay);

	/**
	 * 查詢所有的分類
	 * @return 所有分類
	 */
	Collection<String> findExistingCategories(Session session);
	
	/**
	 * 更新Assay狀態
	 * @param assayId 指定的assay ID
	 * @param status 欲更新狀態
	 * @see EAssayStatus
	 */
	void updateAssayStatus(Session session, String assayId, EAssayStatus status);
	
	/**
	 * 更新AssaySample
	 * @param assayId 指定的assay ID
	 * @param assaySample 欲更新的AssaySample
	 * @see AssaySample
	 */
	void updateAssaySample(Session session, String assayId, AssaySample assaySample);
	
	/**
	 * 查詢AssaySample對應KitEnc的map列表
	 * @param assayId 指定的assay ID
	 * @return AssaySample對應KitEnc的map列表，Map的key為AssaySample的index，value為該AssaySampe所對應的KitEnc候選組合
	 * @see KitEncMappingSummary
	 */
	KitEncMappingSummary submitKitAssay(Session session, String assayId, EAnalyzerType type);
	
	/**
	 * 根據KitEncCandidateMap產生analyzer_type為定性或定量Kit的Assay
	 * @param assayId 指定的assay ID
	 * @param type analyzer_type
	 * @param kitEncCandidateMap AssaySample對應KitEnc的map
	 * @see EAnalyzerType
	 * @see KitEncCandidate
	 */
	void createKitAssay(Session session, String assayId, EAnalyzerType type,
			Map<Integer, KitEncCandidate> kitEncCandidateMap);
	/**
	 * 上傳beads資料
	 * @param assayID 指定的assayID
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
	void updateAssayWell(Session session, String assayID, int wellIdx, String desc, Collection<Bead> beads,
			EAssayWellStatus status, ERecognitionVersion version);
	/**
	 * 查詢所有的cancer類別
	 * @return 所有的cancer類別
	 */
	Set<String> findAllCancerTypes(Session session);
	
	/**
	 * 匯出Assay至指定的資料夾
	 * @param bExportImage 是否匯出圖片
	 * @param folderName 匯出的資料夾
	 * @param assayIds 匯出的assay id陣列
	 * @throws Exception
	 */
	void exportAssay(Session session, boolean bExportImage, String folderName, String... assayIds) throws Exception;
	
	/**
	 * 匯出Assay資料
	 * @param assayIds 匯出的assay id陣列
	 * @return assay資料壓縮檔
	 */
	InputStream exportAssayData(Session session, String... assayIds);
	
	/**
	 * 匯出Assay圖片
	 * @param rawAssayId 指定的rawAssayId
	 * @param wellIdx 指定的well index
	 * @return 該well的圖片壓縮檔
	 */
	InputStream exportAssayImage(Session session, String rawAssayId,int wellIdx);
	
	/**
	 * 匯入Assay
	 * @param fileName 指定的檔案名稱
	 * @throws Exception
	 */
	void importAssay(Session session, String fileName) throws Exception;
	
	/**
	 * 匯入Assay圖片
	 * @param inputStream 該well的圖片壓縮檔
	 * @param rawAssayId 指定的rawAssayId
	 * @param wellIdx 指定的well index
	 */
	void importAssayImage(Session session, InputStream inputStream, String rawAssayId, int wellIdx);
	
	/**
	 * 匯入Assay資料
	 * @param inputStream assay資料壓縮檔
	 * @return rawAssayId 所匯入Assay的rawAssay ID
	 */
	String importAssayData(Session session, InputStream inputStream);

	/**
	 * 查詢匯入匯出時，圖片的傳輸進度
	 * @return 傳輸進度
	 * @see TransferProcess
	 */
	TransferProcess getTransferProcess();

	/**
	 * 中斷匯入匯出行為
	 */
	void abortProcess();
	
	void deleteTempAssay(Session session, String rawAssayId);
	
	List<KitEncAnalysis> analyzeKitAssay(Session session, Map<Integer, KitEncCandidate> candidateMap, EAnalyzerType type,
			boolean bAutoMapping);
}