package tirc.ma.dexipher_model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.AuthorityModel;
import tirc.authority.DataObject;
import tirc.authority.Menu;
import tirc.authority.Privilege;
import tirc.authority.Session;
import tirc.authority.SessionModel;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.SQLWhere;

public class AccountModelImpl implements AccountModel {

	private static final Logger logger = LoggerFactory.getLogger( AccountModelImpl.class ) ;

	@Autowired
	private AuthorityModel authModel ;
	@Autowired private RawAssayModel rawAssayModel ;
	@Autowired private AssayModel assayModel ;
	@Autowired private ProtocolModel protocolModel ;
	@Autowired private LogModel logModel ;
	@Autowired private GenericsDAO licenseDAO;
	@Autowired private GenericsDAO dataObjectDAO;
	
	@Override
	public void refresh() {
		authModel.refresh();
	}
	
	@PostConstruct
	@Transactional
	public void init() throws Exception {
		authModel.setUserClass(User.class);
		authModel.setRoleClass(Role.class);
		
		Collection<tirc.authority.User> users = authModel.findAllUsers(); 
		
		if ( !users.isEmpty() ) {
			
			for(Role role : findAllRoles(null)) {				
				removePrivilegeByRole(EPrivilege.F_PiCodeMark_Import, role);
			}
			
			convertGroupToUpperCase(users);
			
			return ;
		}
		System.out.println( "befoo debug" + authModel.dumpNodes() );

		File file = new File( AccountModelImpl.class.getClassLoader()
				.getResource("PermissionInit.txt").toURI() );
		List<String> cmdLines = new ArrayList<String>();
		try(BufferedReader br = new BufferedReader(new FileReader(file))) {
		    for(String line; (line = br.readLine()) != null; ) {
		    	cmdLines.add(line) ;
		    }
		}
		authModel.createByCommand( cmdLines );

		{
			User user = new User() ;
			user.setAccount(PLEXBIO_ADMIN);
			user.setUserName(PLEXBIO_ADMIN);
			user.setDefaultDataRole(ROOT_GROUP);
			user.setPassword(PLEXBIO_ADMIN);
			user.getGrantedDataRoles().add("ALLDATA");
			authModel.create(user);
		}
		{
			User user = new User() ;
			user.setAccount("admin");
			user.setUserName("admin");
			user.setDefaultDataRole(ADMIN_GROUP);
			user.setPassword("admin");
			user.getGrantedDataRoles().add("ALLDATA");
			authModel.create(user);
			//grant
			Role role = authModel.findNodeByName( "admin", Role.class ) ;
			authModel.addLink( role, user );
		}

	}
	private void removePrivilegeByRole(EPrivilege privilege, Role role) {
		List<FunctionPrivilege> privileges = findRolePrivilege(null, role.getName());
		Iterator<FunctionPrivilege> iterators = privileges.iterator();
		while(iterators.hasNext()) {
			FunctionPrivilege p = iterators.next();
			if(p.getFunction() == privilege)
				iterators.remove();
		}
		updatePermissionByRole(null, role, privileges);
	}
	private void convertGroupToUpperCase(Collection<tirc.authority.User> users) {
		//#567 - 若存在同名group，但大小寫不同，在group list中會出現二筆記錄(如: admin_group和ADMIN_GROUP)
		/* 將所有group轉換成大寫*/
		for(tirc.authority.User user : users) {
			user.setDefaultDataRole(user.getDefaultDataRole().toUpperCase());
			Set<String> groups = new HashSet<String>();
			for(String group : user.getGrantedDataRoles()) {
				groups.add(group.toUpperCase());
			}
			user.setGrantedDataRoles(groups);
			authModel.update(user);
		}
		//#567 - 若存在同名group，但大小寫不同，在group list中會出現二筆記錄(如: admin_group和ADMIN_GROUP)			
		List<DataObject> dos = dataObjectDAO.findAll(DataObject.class);
		for(DataObject o : dos) {
			o.setGroupName(o.getGroupName().toUpperCase());
			dataObjectDAO.update(o);
		}
		/*********************/
	}
	private List<FunctionPrivilege> changeMenu2FunctionPrivilege( List<Menu> list ) {
		if ( list == null )
			return null;
		List<FunctionPrivilege> newList = new ArrayList<FunctionPrivilege>();
		for( Menu menu : list ) {
			FunctionPrivilege privilege = new FunctionPrivilege() ;
			privilege.setMainMenu( EPrivilege.valueOf(menu.getProgramGroup()) );
			privilege.setSubMenu( EPrivilege.valueOf(menu.getProgram()) );
			privilege.setFunction( EPrivilege.valueOf(menu.getPrivilege() ) );
			privilege.setEnabled( menu.isEnabled() );
			newList.add( privilege ) ;
		}
		return newList ;
	}

	@Override
	public List<FunctionPrivilege> findUserPrivilege(Session session, String account ) {
		User user = this.findUserByAccount(session, account) ;
		if ( user == null ) {
			return new ArrayList<FunctionPrivilege>() ;
		}
		List<Menu> list = authModel.findMenusByUser(APPLICATION, user ) ;
		if ( user.getAccount().equals(PLEXBIO_ADMIN) ) {
			for( Menu up : list ) {
				up.setEnabled(true);
			}
		}
		List<FunctionPrivilege> privilegeList = changeMenu2FunctionPrivilege( list );
		for( FunctionPrivilege privilege : privilegeList ) {
			if ( privilege.isEnabled() && !privilege.getFunction().hasPrivilege(ELicense.valueOf(session.getLicense())) ) {
				privilege.setEnabled(false);
			}
		}
		return  privilegeList;
	}

	@Override
	public List<FunctionPrivilege> findCurrentUserPrivilege(Session session) {
		return findUserPrivilege( session, session.getAccount() ) ;
	}


	@Override
	public Map<EPrivilege, Boolean> findCurrentUserPrivilegeMap(Session session) {
		Map<EPrivilege, Boolean> map = new HashMap<EPrivilege, Boolean>() ;
		for( EPrivilege p : EPrivilege.values() ) {
			map.put( p, false ) ;
		}
		List<FunctionPrivilege> list = findCurrentUserPrivilege( session ) ;
		for( FunctionPrivilege privilege : list ) {
			if ( privilege.isEnabled() ) {
				map.put( privilege.getMainMenu(), true ) ;
				map.put( privilege.getSubMenu(), true ) ;
				map.put( privilege.getFunction(), true ) ;
			}
		}
		return map ;
	}

	@Override
	public List<FunctionPrivilege> findRolePrivilege(Session session, String roleName ) {
		Role role = authModel.findNodeByName(roleName, Role.class ) ;
		if ( role == null ) {
			return new ArrayList<FunctionPrivilege>() ;
		}
		List<Menu> list = authModel.findMenusByRole(APPLICATION, role ) ;
		return changeMenu2FunctionPrivilege( list ) ;
	}

	@Override
	public void updatePermissionByRole( Session session, Role role, Collection<FunctionPrivilege> menus ) {
		List<Menu> ms = new ArrayList<Menu>() ;
		for( FunctionPrivilege fp : menus ) {
			if ( fp.isEnabled() ) {
				Menu m = new Menu() ;
				m.setPrivilege( fp.getFunction().toString() );
				m.setEnabled( fp.isEnabled() );
				ms.add(m) ;
			}
		}
		authModel.updatePermissionByRole( role, ms ) ;
	}


	@Override
	public void grant(Session session, Role role, EPrivilege privilege ) {
		Privilege p = authModel.findNodeByName(privilege.name(), Privilege.class ) ;
		authModel.addLink( p, role);
	}

	@Override
	public void grant(Session session, User user, Role role ) {
		authModel.addLink( role, user );
	}

	@Override
	public void revoke(Session session, User user, Role role ) {
		authModel.removeLinks( role, user );
	}

	@Override
	public void revoke(Session session, Role role, EPrivilege privilege ) {
		Privilege p = authModel.findNodeByName(privilege.name(), Privilege.class ) ;
		authModel.removeLinks( p, role );
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<User> findAllUsers(Session session) {
		return (Collection<User>)  (Collection<?>)  authModel.findAllUsers() ;
	}

	@Override
	public Role findRoleByID(Session session, String roleID ) {
		return authModel.findNodeByID( roleID, Role.class ) ;
	}

	@Override
	public Role findRoleByName(Session session, String roleName ) {
		return authModel.findNodeByName( roleName, Role.class ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Role> findRoles(Session session, User user) {
		return (Collection<Role>)(Collection<?>) authModel.findLinkedRoles(user) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Role> findGrantedRoles(Session session, User user ) {
		return (Collection<Role>)(Collection<?>) authModel.findGrantedRoles( user ) ;
	}

	@SuppressWarnings("unchecked")
	public Collection<User> findUsersByGrantedDataGroup(Session session, String dataGroup) {
		return (java.util.Collection<tirc.ma.dexipher_model.User>) (java.util.Collection<?>) authModel.findUsersByGrantedDataGroup(dataGroup) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Role> findAllRoles(Session session) {
		return (Collection<Role>)(Collection<?>) authModel.findAllRoles() ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<User> findAllUser(Session session) {
		return (java.util.Collection<tirc.ma.dexipher_model.User>) (java.util.Collection<?>) authModel.findAllUsers() ;
	}
	
	@Override
	public void createUser(Session session, User user) {
		int enableUserNumber = tirc.ma.dexipher_config.ServerSettings.getInstance().getEnableUserNumber();
		int enableCount = 0;
		//check all user
		for(User u:findAllUser(session)) {
			if(user.getAccount().equals(u.getAccount()))
				throw new DexipherModelException(Reason.USER_EXISTED,u.getAccount());
			if(u.isEnabled())
				enableCount++;
		}
		 //remove empty group
		Iterator<String> iterator = user.getGrantedDataRoles().iterator();
		while(iterator.hasNext()) {
			String group = iterator.next();
			if(group.equals("")) 
				iterator.remove();
		}
		//verify enable user count
		if(user.isEnabled())
			enableCount++;
		
		if(enableCount > enableUserNumber)
			throw new DexipherModelException(Reason.EXCEED_ENABLE_LIMIT, String.valueOf(enableUserNumber));
		
		authModel.create(user);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,User.class,user.getID(),"user",user.getAccount());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create user({1})"
		String note = String.format("@@auditlog.create_user,%s,%s", session.getAccount(),user.getAccount());		
		logModel.create(session,null,EAction.CREATE,User.class,user.getID(),"user",note);

	}
	@Override
	public void updateUser(Session session, User user) {
		//#fix duplicated account
		for(User u:findAllUser(session)) {
			if(user.getAccount().equals(u.getAccount()) && !user.getID().equals(u.getID()) )
				throw new DexipherModelException(Reason.USER_EXISTED,u.getAccount());
		}
		
		int enableUserNumber = tirc.ma.dexipher_config.ServerSettings.getInstance().getEnableUserNumber();
		int enableCount = 0;
		//check all user
		for(User u:findAllUser(session)) {
			if(user.getID().equals(u.getID()) && !u.isEnabled() && user.isEnabled())
				enableCount++;
			
			if(u.isEnabled())
				enableCount++;
		}
		 //remove empty group
		Iterator<String> iterator = user.getGrantedDataRoles().iterator();
		while(iterator.hasNext()) {
			String group = iterator.next();
			if(group.equals("")) 
				iterator.remove();
		}
		//verify enable user count
		if(enableCount > enableUserNumber)
			throw new DexipherModelException(Reason.EXCEED_ENABLE_LIMIT, String.valueOf(enableUserNumber));
		
		authModel.update(user);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,User.class,user.getID(),"user",user.getAccount());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update user({1})"
		String note = String.format("@@auditlog.update_user,%s,%s", session.getAccount(),user.getAccount());
		logModel.create(session,null,EAction.UPDATE,User.class,user.getID(),"user",note);
		

	}
	
	@Override
	public User findUserByID(Session session, String userID ) {
		return authModel.findNodeByID(userID, User.class ) ;
	}

	@Override
	public User findUserByAccount(Session session, String account ) {
		return (User)authModel.findUserByAccount(account) ;
	}

	@Override
	@AuthorityObjectExecute(type = "User", action = EAction.DELETE)
	public void deleteUser(Session session, String userID) {
		User user = authModel.findNodeByID(userID, User.class) ;

		//check user account
		if(user.getAccount().equals(session.getAccount()))
			throw new DexipherModelException(Reason.SELF_DELETE_ERROR,session.getAccount());
		else if(user.getAccount().equals(AccountModel.PLEXBIO_ADMIN)) {
			throw new DexipherModelException(Reason.ROOT_DELETE_ERROR);
		}
		//change data object owner
    	if(user != null) {
    		Collection<DataObject> objs= findDataObjectByAccount(user.getAccount());
    		for(DataObject obj:objs) {
            	obj.setAccount( session.getAccount() );
            	obj.setGroupName( session.getDefaultDataRole() );
            	updateDataObject(session, obj );	
    		}
    	}
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.DELETE,User.class,null,"user",user.getAccount());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} delete user({1})"
		String note = String.format("@@auditlog.delete_user,%s,%s", session.getAccount(),user.getAccount());		
		logModel.create(session,null,EAction.DELETE,User.class,null,"user",note);

		
		authModel.remove( user ) ;
	}

	@Override
	public void createRole(Session session, Role role) {
		authModel.create(role);
	}

	@Override
	public void updateRole(Session session, Role role) {
		authModel.update(role);
	}

	@Override
	public void deleteRole(Session session, String roleID) {
		Role role = authModel.findNodeByID(roleID, Role.class ) ;
		authModel.remove( role );
	}

	@Resource
	private SessionModel sessionModel;


	@Override
	public Session createSession( String account, String password, ELicense licenseType, String softwareSn) {
		return sessionModel.createSession(account, password, licenseType.name() , softwareSn) ;
	}


	@Override
	public Session createSession(String account, String password, ELicense licenseType, String softwareSn,
			String licenseKey, String hardwareSn) {
		
		License license = new License();
		license.setId(licenseKey);
		license.setSn(hardwareSn);
		
		SQLWhere where = new SQLWhere() ;
		where.and("id=?", licenseKey);
		where.and("sn=?", hardwareSn);
		List<String> ids = licenseDAO.findIDsByFilter(where);
		
		if(ids.size() == 0) //資料庫沒找到該licenseKey 與 sn 的組合 
		{
			try {			
				licenseDAO.create(license);
			}catch(org.springframework.dao.DuplicateKeyException ex) {
				throw new DexipherModelException(Reason.SESSION_ERROR,"License key has already been used.");
			}
		}
		return createSession(account,password,licenseType,softwareSn);
	}
	
	@Override
	public Session findSessionByID( String sessionID ) {
		return sessionModel.findSession(sessionID) ;
	}

	@Override
	public void releaseSession( Session session ) {
		sessionModel.releaseSession(session);
	}

	//------------------------------------------------------------------------------------------
	//Does not support WebService
	@Override
	public void createDataObject(Session session, DataObject or) {
		authModel.create(or);
	}

	@Override
	public void updateDataObject(Session session, DataObject or) {
		//*********log*********
		String objectName = null;
		if(or.getType().equals("Assay")) {
			Assay assay = assayModel.findAssayByID(session, or.getId());
			if(assay != null) {
				//#20200212 user can't change assay permission before confirm.
				if(assay.getStatus() != EAssayStatus.FINISHED)
					throw new DexipherModelException(Reason.CHANGE_PERMISSION_ERROR);
				objectName = assay.getRawAssay().getAssayName()+", analyzerType:"+assay.getAnalyzerType().toString();
			}
		}else if(or.getType().equals("Protocol")) {
			Protocol protocol = protocolModel.findByID(session, or.getId());
			if(protocol != null)
				objectName = protocol.getProtocolName();
		}
		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,DataObject.class,or.getId(),"permission","type:"+or.getType()+", name:"+objectName);

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update permission(type:{1},name:{2})"
		String note = String.format("@@auditlog.update_permission,%s,%s,%s", session.getAccount(),or.getType(),objectName);
		logModel.create(session,null,EAction.UPDATE,DataObject.class,or.getId(),"permission",note);

		
		
		authModel.updateDataObject(or);
	}

	@Override
	public void deleteDataObject(Session session, String objectID) {
		authModel.removeDataObject(objectID);
	}

	@Override
	public DataObject findDataObjectByID(Session session, String objectID ) {
		return authModel.findDataObject(objectID) ;
	}

	@Override
	public Collection<String> findGrantedObjects( String type, String uid, Set<String> grantedDataRoles, int right ) {
		if ( grantedDataRoles.size() == 0 ) {
			SQLWhere where = new SQLWhere() ;
			where.and( "type=?", type )
				.andGroup()
					.orGroup()
						.and( "account=?", uid )
						.and( "u_" + right + "=?", 1 )
						.endGroup()
					.orGroup()
						.and( "account <>?", uid )
						.and( "o_" + right + "=?", 1 )
						.endGroup()
					.endGroup();
			System.out.println("SQL : "+where.toSQL());
		}
		return authModel.findGrantedObjects(type, uid, grantedDataRoles, right) ;
	}

	@Override
	public Collection<DataObject> findDataObjectByAccount(String account) {
		return authModel.findDataObjectByAccount(account);
	}

	@Override
	public Collection<String> findAllDataGroup(Session session) {
		return authModel.findAllDataGroup(session);
	}

	@Override
	public boolean hasWritePermission(Session session, String objectId) {
		if(session.getGrantedDataRoles()!=null && session.getGrantedDataRoles().contains("ALLDATA"))
			return true;
		
		DataObject dataObject = findDataObjectByID(session , objectId);
		
		if(session.getAccount().equals(dataObject.getAccount()) 
				&& dataObject.hasUserPermission(1))
			return true;
		else if(session.getGrantedDataRoles().contains(dataObject.getGroupName()) 
				&& dataObject.hasGroupPermission(1))
			return true;
		else if(!session.getAccount().equals(dataObject.getAccount()) &&
				!session.getGrantedDataRoles().contains(dataObject.getGroupName()) &&
				dataObject.hasOtherPermission(1))
			return true;
		else
			return false;
	}

	@Override
	public void transferUserGrantedObjects(Session session, String sourceUserAccount, String destUserAccount) {
		authModel.transferUserGrantedObjects(sourceUserAccount,destUserAccount);

		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CHANGE,DataObject.class,null,"object owner","sourceUser:"+sourceUserAccount+", destUser:"+destUserAccount);
	
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} change object owner(sourceUser:{1},destUser:{2})"
		String note = String.format("@@auditlog.change_obj_owner,%s,%s,%s", session.getAccount(),sourceUserAccount,destUserAccount);				
		logModel.create(session,null,EAction.CHANGE,DataObject.class,null,"object owner",note);
	}

	@Override
	public void transferGroupGrantedObjects(Session session, String sourceGroup, String destGroup) {
		authModel.transferGroupGrantedObjects(sourceGroup,destGroup);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CHANGE,DataObject.class,null,"object group","sourceGroup:"+sourceGroup+", destGroup:"+destGroup);

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} change object group(sourceGroup:{1},destGroup:{2})"
		String note = String.format("@@auditlog.change_obj_group,%s,%s,%s", session.getAccount(),sourceGroup,destGroup);				
		logModel.create(session,null,EAction.CHANGE,DataObject.class,null,"object group",note);

	}

	@Override
	public boolean isStorageWarning() {
		String path = tirc.ma.dexipher_config.ServerSettings.getInstance().getFrame_location();
		int storageWarning = tirc.ma.dexipher_config.ServerSettings.getInstance().getStorage_warning_size();
		Path p = Paths.get(path);
		File f = new File(p.getRoot().toString());
		
		if(f.exists() ) {
			long freeSpace = f.getFreeSpace()/1024/1024/1024;
//			logger.debug("freeSpace:{},storageWarning:{}",freeSpace,storageWarning);
			if(freeSpace < storageWarning)
				return true;
			else
				return false;
		}
		else 
			throw new DexipherModelException(Reason.PATH_NOT_FOUND,p.getRoot().toString());				
	}

	@Override
	public void setServerSettings(Session session, ServerSettings setting) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		instance.setCalibration_expiration_days(setting.getCalibrationExpirationDays());
		//instance.setFrame_location(setting.getFrameLocation());  //not necessarily
		instance.setAllow_MD_suspend(setting.isAllowMDSuspend());
		instance.setAllow_RUO_suspend(setting.isAllowRUOSuspend());
		instance.setMD_expired_hours(setting.getMdExpiredHours());
		instance.setReminder_start_days(setting.getReminderStartDays());
		instance.setRUO_expired_hours(setting.getRuoExpiredHours());
		instance.setStorage_warning_size(setting.getStorageWarningSize());
		instance.setAllow_mixed_scan(setting.isAllowMixedScan());
		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		instance.setGeneric_view_radius(setting.getGenericRadius());
		instance.setQuantitative_view_radius(setting.getQuantitativeRadius());
		//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
		instance.setA1_calib_offset_x(setting.getA1CalibOffsetX());
		instance.setA1_calib_offset_y(setting.getA1CalibOffsetY());
		//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度
		instance.setKitEnc_match_rate(setting.getKitEncMatchRate());
		//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
		instance.setData_location(setting.getDataLocation());
		//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
		instance.setLow_bead_count(setting.getLowBeadCount());
		
		instance.save();
		
		//checkAssaySuspend when change setting
		rawAssayModel.checkAssaySuspend();
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,ServerSettings.class,null,"settings",null);
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update settings"
		String note = String.format("@@auditlog.update_settings,%s", session.getAccount());
		logModel.create(session,null,EAction.UPDATE,ServerSettings.class,null,"settings",note);
	}

	@Override
	public ServerSettings getServerSettings(Session session) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		ServerSettings setting = new ServerSettings();
		setting.setAllowMDSuspend(instance.isAllow_MD_suspend());
		setting.setAllowRUOSuspend(instance.isAllow_RUO_suspend());
		setting.setCalibrationExpirationDays(instance.getCalibration_expiration_days());
		setting.setFrameLocation(instance.getFrame_location());
		setting.setMdExpiredHours(instance.getMD_expired_hours());
		setting.setReminderStartDays(instance.getReminder_start_days());
		setting.setRuoExpiredHours(instance.getRUO_expired_hours());
		setting.setStorageWarningSize(instance.getStorage_warning_size());
		setting.setAllowMixedScan(instance.isAllow_mixed_scan());
		setting.setVersion(instance.getVer()); 
		//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
		setting.setGenericRadius(instance.getGeneric_view_radius());
		setting.setQuantitativeRadius(instance.getQuantitative_view_radius());
		//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
		setting.setA1CalibOffsetX(instance.getA1_calib_offset_x());
		setting.setA1CalibOffsetY(instance.getA1_calib_offset_y());
		//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度
		setting.setKitEncMatchRate(instance.getKitEnc_match_rate());
		//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
		setting.setDataLocation(instance.getData_location());
		//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
		setting.setLowBeadCount(instance.getLow_bead_count());
		setting.setTempLocation(instance.getTemp_location());
		
		return setting;
	}

}
