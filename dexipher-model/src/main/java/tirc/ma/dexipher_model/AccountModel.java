package tirc.ma.dexipher_model;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tirc.authority.ObjectRight;
import tirc.authority.Privilege;
import tirc.authority.Session;
import tirc.authority.DataObject;
import tirc.authority.Menu;

/**
 * 帳號與權限相關的模組
 * @see Session 使用帳號、密碼、授權身分及軟體序號所產生的認證物件，使用者可利用此認證物件來進行後續的操作(新增、刪除、修改、查詢)
 */
public interface AccountModel {
	public final static String PLEXBIO_ADMIN = "root";
	public final static String ROOT_GROUP = "ROOT_GROUP";
	public final static String ADMIN_GROUP = "ADMIN_GROUP";
	public final static String PLEXBIO_SERVICE = "service";
	public final static String APPLICATION = "DeXipher";
	/**
	 * 查詢目前使用者的功能權限
	 * @return 權限列表
	 * @see FunctionPrivilege
	 */
	List<FunctionPrivilege> findCurrentUserPrivilege(Session session);
	/**
	 * 查詢使用者的功能權限
	 * @param account 指定的使用者帳號
	 * @return 功能權限列表
	 * @see FunctionPrivilege
	 */
	List<FunctionPrivilege> findUserPrivilege(Session session, String account);
	/**
	 * 更新角色的功能權限
	 * @param role 欲更新的角色
	 * @param menus 功能權限列表
	 * @see FunctionPrivilege
	 */
	void updatePermissionByRole( Session session, Role role, Collection<FunctionPrivilege> menus ) ;
	/**
	 * 查詢角色的功能權限
	 * @param roleName 指定的角色名稱
	 * @return 功能權限列表
	 * @see Role
	 * @see FunctionPrivilege
	 */
	List<FunctionPrivilege> findRolePrivilege(Session session, String roleName);
	/**
	 * 查詢物件權限
	 * @param objectID 指定的物件ID
	 * @return 物件權限
	 * @see DataObject
	 */
	DataObject findDataObjectByID(Session session, String objectID);
	/**
	 * 查詢使用者
	 * @param userID 指定的使用者ID
	 * @return 使用者
	 * @see User
	 */
	User findUserByID(Session session, String userID);
	/**
	 * 查詢所有使用者
	 * @return 所有使用者
	 * @see User
	 */
	Collection<User> findAllUsers(Session session);
	/**
	 * 查詢角色
	 * @param roleID 指定的角色ID
	 * @return 角色
	 * @see Role
	 */
	Role findRoleByID(Session session, String roleID);
	/**
	 * 查詢所有角色
	 * @return 所有角色
	 * @see Role
	 */
	Collection<Role> findAllRoles(Session session);
	/**
	 * 建立使用者
	 * @param user
	 * @see User
	 */
	void createUser(Session session, User user ) ;
	/**
	 * 更新使用者
	 * @param user
	 * @see User
	 */
	void updateUser(Session session, User user ) ;
	/**
	 * 刪除使用者
	 * @param userID 指定的使用者ID
	 */
	void deleteUser(Session session, String userID ) ;
	/**
	 * 建立角色
	 * @param role
	 * @see Role
	 */
	void createRole(Session session, Role role ) ;

	/**
	 * 更新角色
	 * @param role
	 * @see Role
	 */
	void updateRole(Session session, Role role ) ;

	/**
	 * 刪除角色
	 * @param roleID 指定的角色ID
	 */
	void deleteRole(Session session, String roleID ) ;

	/**
	 * 建立物件權限
	 * @param or
	 * @see DataObject
	 */
	void createDataObject(Session session, DataObject or ) ;

	/**
	 * 更新物件權限
	 * @param or
	 * @see DataObject
	 */
	void updateDataObject(Session session, DataObject or ) ;
	/**
	 * 刪除物件權限
	 * @param objectID 指定的物件ID
	 */
	void deleteDataObject(Session session, String objectID ) ;
	/**
	 * 查詢使用者
	 * @param account 指定的使用者帳號
	 * @return 使用者
	 * @see User
	 */
	User findUserByAccount(Session session, String account);
	/**
	 * 賦予角色權限
	 * @param role 指定的角色
	 * @param privilege 所賦予的權限
	 * @see Role
	 * @see EPrivilege
	 */
	void grant(Session session, Role role, EPrivilege privilege);
	/**
	 * 賦予使用者角色所擁有的權限
	 * @param user 指定的使用者
	 * @param role 所賦予的角色
	 * @see User
	 * @see Role
	 */
	void grant(Session session, User user, Role role);
	/**
	 * 查詢角色
	 * @param roleName 指定的角色名稱
	 * @return 角色
	 * @see Role
	 */
	Role findRoleByName(Session session, String roleName);
	/**
	 * 查詢使用者所擁有的角色權限
	 * @param user 指定的使用者
	 * @return 角色集合
	 * @see Role
	 * @see User
	 */
	Collection<Role> findGrantedRoles(Session session, User user);
	/**
	 * 建立認證物件
	 * @param account 使用者帳號
	 * @param password 使用者密碼
	 * @param license 授權物件
	 * @param sn 軟體序號
	 * @return 認證物件
	 * @see Session
	 * @see ELicense
	 */
	Session createSession( String account, String password, ELicense license, String sn );
	
	/**
	 * 建立認證物件
	 * @param account 使用者帳號
	 * @param password 使用者密碼
	 * @param license 授權物件
	 * @param softwareSn 軟體序號
	 * @param licenseKey 授權碼
	 * @param hardwareSn 硬體序號
	 * @return 認證物件
	 * @see Session
	 * @see ELicense
	 */
	Session createSession( String account, String password, ELicense licenseType,
			String softwareSn, String licenseKey, String hardwareSn );
	
	/**
	 * 查詢使用者所擁有的角色權限
	 * @param user 指定的使用者
	 * @return 角色集合
	 * @see Role
	 * @see User
	 */
	Collection<Role> findRoles(Session session, User user);
	/**
	 * 刪除使用者所擁有的角色權限
	 * @param user 指定的使用者
	 * @param role 欲刪除的角色權限
	 * @see User
	 * @see Role
	 */
	void revoke(Session session, User user, Role role);

	/**
	 * 刪除角色所擁有的權限
	 * @param role 指定的角色
	 * @param privilege 欲刪除的權限
	 */
	void revoke(Session session, Role role, EPrivilege privilege);
	/**
	 * 查詢認證物件
	 * @param sessionID 指定的認證物件ID
	 * @return 認證物件
	 * @see Session
	 */
	Session findSessionByID(String sessionID);
	/**
	 * 刪除認證物件
	 * @param session 指定的認證物件
	 */
	void releaseSession(Session session);
	/**
	 * 查詢符合條件之物件權限的ID集合
	 * @param type 物件類別(Assay、Protocol)
	 * @param account 使用者帳號 
	 * @param grantedDataRoles 所關聯的群組
	 * @param right 權限(EObjectRight.Read、EObjectRight.Write)
	 * @return 物件權限的ID集合
	 * @see EObjectRight
	 */
	Collection<String> findGrantedObjects(String type, String account, Set<String> grantedDataRoles, int right);
	/**
	 * 查詢所有使用者
	 * @return 所有使用者
	 * @see User
	 */
	Collection<User> findAllUser(Session session);
	/**
	 * 查詢目前使用者的權限對應表
	 * @param session 指定的認證物件
	 * @return 權限對應表(Key,Value)(權限,是否擁有該權限)
	 * @see EPrivilege  
	 */
	Map<EPrivilege, Boolean> findCurrentUserPrivilegeMap(Session session);
	/**
	 * 查詢群組所擁有的使用者集合
	 * @param dataGroup 指定的群組名稱
	 * @return 使用者集合
	 * @see User
	 */
	Collection<User> findUsersByGrantedDataGroup(Session session, String dataGroup) ;
	/**
	 * 查詢使用者帳號所擁有的物件權限
	 * @param account 指定的使用者帳號
	 * @return 物件權限集合
	 * @see DataObject
	 */
	Collection<DataObject> findDataObjectByAccount(String account);
	/**
	 * 查詢所有群組
	 * @return 所有群組
	 */
	Collection<String> findAllDataGroup(Session session);
	/**
	 * 查詢目前使用者是否擁有物件權限的寫入權限
	 * @param objectId 指定的物件權限ID
	 * @return 是否擁有寫入權限
	 * @see DataObject
	 */
	boolean hasWritePermission(Session session, String objectId);
	/**
	 * 替換符合條件的物件權限
	 * @param sourceUserAccount 指定的使用者帳號
	 * @param destUserAccount 替換的使用者帳號
	 * @see DataObject
	 */
	void transferUserGrantedObjects(Session session, String sourceUserAccount, String destUserAccount);
	/**
	 * 替換符合條件的物件權限
	 * @param sourceGroup 指定的群組
	 * @param destGroup 替換的群組
	 * @see DataObject
	 */
	void transferGroupGrantedObjects(Session session, String sourceGroup, String destGroup);
	/**
	 * 判斷系統儲存空間是否達到警示
	 * @return 是否達到警示
	 */
	boolean isStorageWarning();
	/**
	 * 更新伺服器設定值
	 * @param setting 伺服器設定值
	 * @see ServerSettings
	 */
	void setServerSettings(Session session, ServerSettings setting);
	/**
	 * 取得伺服器設定值
	 * @return 伺服器設定值
	 * @see ServerSettings
	 */
	ServerSettings getServerSettings(Session session);
	void refresh();
}