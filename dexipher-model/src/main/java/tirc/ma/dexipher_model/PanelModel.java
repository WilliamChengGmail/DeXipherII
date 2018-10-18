package tirc.ma.dexipher_model;

import java.util.List;

import tirc.authority.Session;
/**
 * Panel相關操作方法，包含新增、查詢、修改及刪除等功能
 * @see Panel
 */
public interface PanelModel {
	/**
	 * 建立Panel
	 * @param panel
	 */
	void create(Session session, Panel panel);
	/**
	 * 查詢Panel
	 * @param panelID 指定的Panel ID
	 * @return Panel
	 */
	public Panel findByID(Session session, String panelID ) ;
	/**
	 * 查詢Panel
	 * @param panelName 指定的Panel name
	 * @return Panel
	 */
	Panel findByName(Session session, String panelName);
	/**
	 * 查詢所有的Panel ID
	 * @return 所有的Panel ID
	 */
	List<String> findAll(Session session);
	/**
	 * 更新Panel
	 * @param panel
	 */
	void update(Session session, Panel panel);
	/**
	 * 刪除Panel
	 * @param panelID 指定的Panel ID
	 */
	void delete(Session session, String panelID);
	/**
	 * 查詢Panel是否存在
	 * @param panelName 指定的Panel name
	 * @return
	 */
	boolean existsByName(Session session, String panelName);

}