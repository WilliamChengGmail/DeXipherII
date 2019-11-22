package tirc.ma.dexipher_model;

import java.util.List;

import tirc.authority.Session;
/**
 * PiMask相關操作方法，包含新增、查詢、修改等功能
 * @see PiMask
 */
public interface PiMaskModel {
	//fix #574 - YG02與YQ05 bead code衝突，移除YG02參考
	public static final String[] ignorePiMask = new String[] {"YG02"};
	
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