package tirc.ma.dexipher_model;

import java.util.List;

import tirc.authority.Session;
/**
 * PiMask相關操作方法，包含新增、查詢、修改等功能
 * @see PiMask
 */
public interface PiMaskModel {

	/**
	 * 新增PiMask(若Pi code存在則忽略) 
	 * @param piMask
	 */
	void create(Session session, PiMask piMask);

	/**
	 * 查詢所有PiMask
	 * @return 所有PiMask
	 */
	List<PiMask> findAll( Session session );

	/**
	 * 更新PiMask
	 * @param piMask
	 */
	void update(Session session, PiMask piMask);
}