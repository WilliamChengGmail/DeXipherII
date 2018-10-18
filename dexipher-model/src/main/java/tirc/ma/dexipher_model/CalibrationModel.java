package tirc.ma.dexipher_model;

import java.util.List;

import tirc.authority.Session;

/**
 * Calibration相關操作方法，CalibrationEnc與Calibration的新增及查詢等功能
 * @see Calibration
 * @see CalibrationEnc
 *
 */
public interface CalibrationModel {
	/**
	 * 建立CalibrationEnc
	 * @param calibrationEnc 
	 */
	void createEnc(Session session, CalibrationEnc calibrationEnc);

	/**
	 * 查詢符合條件的CalibrationEnc
	 * @param instrumentModel 指定的instrumentModel
	 * @param lotId1 指定的lotId1
	 * @param lotId2 指定的lotId1
	 * @return 符合條件的CalibrationEnc
	 */
	CalibrationEnc findEnc(Session session, String instrumentModel, int lotId1, int lotId2);

	/**
	 * 查詢所有的Calibration ID
	 * @return 所有的Calibration ID
	 */
	List<String> findAllEncIds(Session session);

	/**
	 * 建立Calibration
	 * @param calibration
	 */
	void createCalibration(Session session, Calibration calibration);

	/**
	 * 查詢CalibrationEnc
	 * @param id 指定的CalibrationEnc ID
	 * @return CalibrationEnc
	 */
	CalibrationEnc findById(Session session, String id);

	/**
	 * 查詢符合條件的Calibration
	 * @param instrumentModel 指定的instrumentModel
	 * @param instrumentSN 指定的instrumentSN
	 * @return 符合條件的Calibration列表
	 */
	List<Calibration> findCalibrations(Session session, String instrumentModel, String instrumentSN);
	/**
	 * 查詢Calibration
	 * @param id 指定的Calibration ID
	 * @return Calibration
	 */
	Calibration findCalibrationByID(Session session, String id);

}