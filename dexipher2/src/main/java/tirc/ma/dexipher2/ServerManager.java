package tirc.ma.dexipher2;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher2.views.panel.PanelInfo;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.LockModel;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.Nickname;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.ServerInfo;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.dexipher_model.TransferProcess;
import tirc.ma.dexipher_model.User;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;

@Component
public class ServerManager {
	private static final Logger logger = LoggerFactory.getLogger(ServerManager.class);

    public static String CONST_ALL_DATA_GROUP = "ALLDATA";
    public static String CONST_USER_ROLE_NAME = "USER";
    public static String CONST_ADMIN_ROLE_NAME = "ADMIN";
	
	@Autowired
	private AccountModel accountModel;
	@Autowired
	private RawAssayModel rawAssayModel;
	@Autowired
	private ProtocolModel  protocolModel;
	@Autowired
	private AssayModel assayModel;
	@Autowired
	private PanelModel panelModel;
	@Autowired
	private PiMaskModel piMaskModel ;
	@Autowired
	private CalibrationModel calibrationModel ;
	@Autowired
	private KitEncModel kitEncModel ;
	@Autowired
	private LogModel logModel;
	
	@Autowired
	private LockModel lockModel;


	private User loginUser;
	private Session	loginUserSession;
	private Map<EPrivilege, Boolean> loginUserPrivileges;
	private ELicense licenseType = ELicense.BASE;
	private HashMap<String, String> pi2BeadCodeMapping = new HashMap<>();
	private HashMap<String, String> bead2PiCodeMapping_v6 = new HashMap<>();
	private HashMap<String, String> bead2PiCodeMapping_v7 = new HashMap<>();
	private List<PiMask> piMasks;
	private String serverAddress = "";
	
	public ServerManager() {
		logger.debug("ServerManager create...");

	}

	public String getServerAddress() {
		return serverAddress;
	}

	public void setServerAddress(String serverAddress) {
		this.serverAddress = serverAddress;
	}

	public ELicense getLicenseType() {
		return licenseType;
	}
	public AccountModel getAccountModel() {
		return accountModel;
	}


	public Collection<User> getAllUserCollection() {
		return accountModel.findAllUsers(loginUserSession);
	}

	public Collection<Role> getAllRoleCollection() {
		return accountModel.findAllRoles(loginUserSession);
	}

	public void createUser(User user_data) {
		accountModel.createUser(loginUserSession, user_data);
	}

	public void updateUser(User user_data) {
		accountModel.updateUser(loginUserSession, user_data);
	}

	public void removeUser(String user_id) {
		accountModel.deleteUser(loginUserSession, user_id);
	}

	public void setGrantRoleUser(User user_data,String Role_Name) {
		Role role_data = accountModel.findRoleByName(loginUserSession,Role_Name);
		accountModel.grant(loginUserSession, user_data, role_data);
	}

	public void revokeRoleforUser(String user_id, String Role_Name) {
		Role role_data = accountModel.findRoleByName(loginUserSession,Role_Name);
		User user_data = accountModel.findUserByID(loginUserSession, user_id);
		accountModel.revoke(loginUserSession, user_data, role_data);
	}

	public User getUserbyAccount(String account) {
		return accountModel.findUserByAccount(loginUserSession, account);
	}

	public Role getRoleforUser(User user_data) {
		Collection<Role> roles = accountModel.findGrantedRoles(loginUserSession, user_data);
		if(!roles.isEmpty()) {
			List<Role> tmp = new ArrayList<Role>();
			tmp.addAll(roles);
			return tmp.get(0);
		}
		else {
			Role empty_item = new Role();
			empty_item.setName("");
			return empty_item;
		}
	}

	public Role getRolebyName(String Role_Name) {
		return accountModel.findRoleByName(loginUserSession,Role_Name);
	}

	public void removeRolebyID(String Role_ID) {
		accountModel.deleteRole(loginUserSession, Role_ID);
	}

	public Boolean createRole(Role role) {
		try {
			accountModel.createRole(loginUserSession, role);
			return true;
		}
		catch(Exception e) {
			return false;
		}
	}

	public Boolean updateRole(Role role) {
		try {
			accountModel.updateRole(loginUserSession, role);
			return true;
		}
		catch(Exception e) {
			return false;
		}
	}
	
	public boolean hasWritePermission(String objectId) {
		return accountModel.hasWritePermission(loginUserSession, objectId);
	}
	
	public boolean isStorageCapacityWarning() {
		return accountModel.isStorageWarning();
	}
	//=================================================
	//
	// RawAssay APIs
	//
	//=================================================
	public void refreshRawAssayStatus(String rawAssayId) {
		rawAssayModel.refresh(loginUserSession, rawAssayId);
	}
	
	public Observable<Boolean> rxNameExistRawAssay(String name) {
		return Observable.fromCallable(()-> {
			return rawAssayModel.existsByName(loginUserSession, name );
		});
	}
	
	public boolean isAssayNameExisted(String name) {
		return rawAssayModel.existsByName(loginUserSession, name );
	}
	
	public InputStream getFrameImage(String rawAssayID,  int wellIdx, int frameIdx, EFrameType type)  {
		try {
			return rawAssayModel.getFrame(loginUserSession, rawAssayID, EFrameFormat.JPEG_80, wellIdx, frameIdx, type);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public void uploadFrameImage(String rawAssayId, int wellIdx, int frameIdx, EFrameType type, InputStream is) {
		try {
			rawAssayModel.setFrame(loginUserSession, rawAssayId, EFrameFormat.JPEG_80, wellIdx, frameIdx, type, is);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public void updateWellBeads(String rawAssayId, int wellIdx, EAssayWellStatus status, List<Bead> beads, ERecognitionVersion version) {
		rawAssayModel.updateAssayWell(loginUserSession, rawAssayId, wellIdx, status.name(), beads, status, version);
	}

	public void updateRawAssay(RawAssay rawAssay) {
		assayModel.updateAssayInfo(loginUserSession, rawAssay);
	}
	
	public RawAssay getRawAssaybyID(String rawAssayID) {
		return rawAssayModel.findRawAssayById(loginUserSession, rawAssayID);
	}
	
	public void updateClientInfo(ClientInfo client) {
		rawAssayModel.updateClientInfo(loginUserSession, client);
	}
	
	public List<ClientInfo> getAllClientInfo() {
		return rawAssayModel.getAllClientInfo(loginUserSession);
	}

	//=================================================
	//
	// Assay APIs
	//
	//=================================================	
	public Assay findAssayResult(String assayId, int radius, int validCount) {
		return assayModel.findAssayResult(loginUserSession, assayId, radius, validCount);
	}
	
	//#457 - [CR20190417-2.2.1] 新增 Processing Workspace中Edit/Back 按鍵
	public void deleteAssay(String rawAssayId) {
		assayModel.deleteTempAssay(loginUserSession, rawAssayId);
	}
	
	public Assay createAssay(RawAssay newRawAssay, EAnalyzerType type, String analyzerId,  List<AssaySample> samples) {

		String assayId = UUID.randomUUID().toString();

		Assay assay = new Assay() ;
		assay.setId(assayId);
		assay.setRawAssay(newRawAssay);
		assay.setAnalyzerType(type);
		assay.setAnalyzerID(analyzerId);
		
		assay.setAssaySamples(samples);

		assayModel.createAssay(loginUserSession, assay);
		assay = assayModel.findAssayByID(loginUserSession, assayId);

		return assay;
	}
	public Assay createAssay(String rawAssayId, EAnalyzerType type, String analyzerId, List<AssaySample> samples) {
		String assayId = UUID.randomUUID().toString();

		Assay assay = new Assay() ;
		assay.setId(assayId);
		assay.setRawAssayId(rawAssayId);
		assay.setAnalyzerType(type);
		assay.setAnalyzerID(analyzerId);
		assay.setAssaySamples(samples);
		assay.setRawAssay(rawAssayModel.findRawAssayById(loginUserSession, rawAssayId));

		assayModel.createAssay(loginUserSession, assay);
		assay = assayModel.findAssayByID(loginUserSession, assayId);

		return assay;
	}
	public void createAssay(Assay assay) {
		assayModel.createAssay(loginUserSession, assay);
	}

	public List<AssayAbstract> getAssayAbstracts(String AssayName, LocalDate begin, LocalDate end, EAnalyzerType type, String owner, String dataGroup, String sampleDesc) {
		return assayModel.findAssayAbstract(loginUserSession, AssayName, begin, end, type, owner, dataGroup, sampleDesc, null);
	}

	public AssayAbstract findAbstractAssayById(String assayId) {
		List<AssayAbstract> list = null;
		list = assayModel.findAssayAbstract(loginUserSession, null, null, null, null, null, null, null, assayId);
		if (null==list || list.isEmpty()) return null;
		return list.get(0);
	}
	
	public Assay findAssayById(String assayId) {
		return assayModel.findAssayByID(loginUserSession, assayId);
	}
	
	public Collection<String> findExistingCategories() {
		return assayModel.findExistingCategories(loginUserSession);
	}

	public void updateAssaySampleDesc(AssaySample sample) {
		assayModel.updateAssaySample(loginUserSession, sample.getAssayId(), sample);
	}
	
	public void updateAssayStatus(String assayId, EAssayStatus status) {
		assayModel.updateAssayStatus(loginUserSession, assayId, status);
	}
	
	//#596 - CR20200206 - enhance kit mapping check
	public KitEncMappingSummary checkKitAssayExisted(String assayId, EAnalyzerType type) {		
		return assayModel.submitKitAssay(loginUserSession, assayId, type);
	}
	
	public void createKitAssay(String assayId, EAnalyzerType type, Map<Integer, KitEncCandidate> kitEncCandidateMap) {
		assayModel.createKitAssay(loginUserSession, assayId, type, kitEncCandidateMap);		
	}
	
	//#596 - CR20200206 - enhance kit mapping check
	public List<KitEncAnalysis> analyzeKitAssay( Map<Integer, KitEncCandidate> candidateMap, EAnalyzerType type) {
		return assayModel.analyzeKitAssay(loginUserSession, candidateMap, type, false);		
	}
	
	public void exportAssay(boolean bExportImage, String outputPath, String[] assayIds) throws Exception {
		assayModel.exportAssay(loginUserSession, bExportImage, outputPath, assayIds);
	}
		
	public void importAssay(String filePath) throws Exception {
		assayModel.importAssay(loginUserSession, filePath);
	}
	
	public TransferProcess getAssayTransferProgress() {
		return assayModel.getTransferProcess();
	}
	
	public void cancelAssayTransfer() {
		assayModel.abortProcess();
	}
	
	public Set<String> getAllCancerType() {
		return assayModel.findAllCancerTypes(loginUserSession);
	}
	
	//=================================================
	//
	// Panel APIs
	//
	//=================================================
	public Observable<Boolean> rxCreatePanel(String PanelName, String desc, List<PanelInfo> InfoList) {
		return Observable.fromCallable(()-> {

			Panel panel = new Panel() ;
			panel.setId( UUID.randomUUID().toString() );
			panel.setPanelName(PanelName);
			panel.setPanelDesc(desc);

			List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
			panel.setPanelBeads(panelBeads);

			for(PanelInfo item : InfoList) {
				PanelBead tmp_pb = new PanelBead();
				//tmp_pb.setBeadCode(pi2BeadCode(item.getCode()));
				tmp_pb.setMaskId(item.getCode());
				tmp_pb.setBeadDesc(item.getDescription());
				tmp_pb.setBeadType(item.getTypeCode());
				panelBeads.add(tmp_pb) ;
			}

			panelModel.create(loginUserSession, panel);

			return true;
		});
	}

	public Observable<Boolean> rxUpdatePanel(String PanelID, String PanelName, String desc, List<PanelInfo> InfoList) {
		return Observable.fromCallable(()-> {

			Panel panel = new Panel() ;
			panel.setId( PanelID );
			panel.setPanelName(PanelName);
			panel.setPanelDesc(desc);

			List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
			panel.setPanelBeads(panelBeads);
			for(PanelInfo item : InfoList) {
				PanelBead tmp_pb = new PanelBead();
				//tmp_pb.setBeadCode(pi2BeadCode(item.getCode()));
				tmp_pb.setMaskId(item.getCode());
				tmp_pb.setBeadDesc(item.getDescription());
				tmp_pb.setBeadType(item.getTypeCode());
				panelBeads.add(tmp_pb) ;
			}

			panelModel.update(loginUserSession, panel);

			return true;
		});
	}

	public Observable<Boolean> rxfindAllIdPanel(List<String> ID_List) {
		return Observable.fromCallable(()-> {
			List<String> temp_List = panelModel.findAll(loginUserSession);
			for(String item : temp_List) {
				ID_List.add(item);
			}
			return true;
		});
	}

	public Observable<Panel> rxfindInfoPanel(String ID) {
		return Observable.fromCallable(()-> {
			Panel panel = panelModel.findByID(loginUserSession, ID.trim() );
			return panel;
		});
	}

	public void deletePanel(String panelId) {
		panelModel.delete(loginUserSession, panelId );
	}

	public Observable<Boolean> rxNameExistPanel(String name) {
		return Observable.fromCallable(()-> {
			return panelModel.existsByName(loginUserSession, name );
		});
	}

	public List<String> getPanelIDList() {
		return panelModel.findAll(loginUserSession);
	}

	public Panel findPanelByID(String id) {
		return panelModel.findByID(loginUserSession, id.trim());
	}

	public Map<String, Panel> getAllPanels() {
		Map<String, Panel> panelMap = new HashMap<>();
		List<String> panelIDs = getPanelIDList();
		for (String id: panelIDs) {
			Panel panel = findPanelByID(id);
			panelMap.put(id.trim(), panel);
		}
		return panelMap;
	}

	public void createPanel(Panel panel) {
		panelModel.create(loginUserSession, panel);
	}
	
	public void createPiMask(PiMask mask) {
		piMaskModel.create(loginUserSession, mask);
	}
	
	public void updatePiMask(PiMask mask) {
		piMaskModel.update(loginUserSession, mask);
	}
	
	public List<PiMask> getPiMasks() {
		return this.piMasks;
	}
	
	public void refreshPiMasks() {
		logger.debug("refreshPiMasks");
		piMasks = piMaskModel.findAll(loginUserSession);
		piMasks.forEach(mask->{
			String piCode = mask.getId();
			String beadCode = mask.getBeadCode();
			//logger.debug("PiCode({}):BeadCode({})", piCode, beadCode);

			// picode is unique
			this.pi2BeadCodeMapping.put(piCode, beadCode);   

			//divided V6 V7 into 2 tables
			if (piCode.startsWith("Z")) { //v6
				this.bead2PiCodeMapping_v6.put(beadCode, piCode);
			} else { //v7
				this.bead2PiCodeMapping_v7.put(beadCode, piCode);				
			}
			

		});
	}

	public String pi2BeadCode(String piCode) {
		return pi2BeadCodeMapping.get(piCode);
	}

	public String bead2PiCode(String beadCode, BeadVersionEnum type) {
		ERecognitionVersion ver = ERecognitionVersion.NONE;
		switch (type) {
		case V6:
			ver = ERecognitionVersion.V6;
			break;
		case V7:
			ver = ERecognitionVersion.V7;
			break;
		default:
			ver = ERecognitionVersion.NONE;
			break;		
		}
		return bead2PiCode(beadCode, ver);
	}

	public String bead2PiCode(String beadCode, ERecognitionVersion ver) {
		
		if (null==ver) return beadCode;
		
		HashMap<String, String> mapping = null;
		switch (ver) {
		case V6:
			mapping = bead2PiCodeMapping_v6;
			break;
		case V7:
			mapping = bead2PiCodeMapping_v7;
			break;
		default:
			break;		
		}
		
		if (null==mapping) return beadCode;
		
		String piCode = mapping.get(beadCode);
		if (null==piCode||piCode.isEmpty()) {
			logger.debug("BeadCode({}) has no PiCode in {}.", beadCode, ver.name());
			return beadCode; // no pi code found
		} else {
			return piCode;
		}
	}

	public List<String> getPiCodeList() {
		return new ArrayList<>(pi2BeadCodeMapping.keySet());
	}
	/*
	public List<String> getBeadCodeList() {
		return new ArrayList<>(bead2PiCodeMapping.keySet());
	}
	*/

	//=================================================
	//
	// Account APIs
	//
	//=================================================
	public Session getLoginUserSession() {
		return loginUserSession;
	}
	
	public User getLoginUser() {
		return loginUser;
	}

	public boolean isLoginUserPrivilegeEnabled(EPrivilege privilege) {
		return this.loginUserPrivileges.get(privilege);
	}

	public boolean login(String account, String password, ELicense licenseType ,String sn) {
		Session session = accountModel.createSession( account, password, licenseType , sn);
		if (null==session) return false;
		User user = accountModel.findUserByAccount(session, account );
		if (null==user) return false;

		loginUser = user;
		loginUserSession = session;
		this.licenseType = licenseType;

		return true;
	}
	
	//#363 - new pre-license flow
	public boolean login(String account, String password, ELicense licenseType ,String sn, String licId, String hwSn) {
		Session session = accountModel.createSession( account, password, licenseType , sn, licId, hwSn);
		if (null==session) return false;
		User user = accountModel.findUserByAccount(session, account );
		if (null==user) return false;

		loginUser = user;
		loginUserSession = session;
		this.licenseType = licenseType;

		return true;		
	}
	
	public boolean loadOperPrivilege() {
		Map<EPrivilege, Boolean> privilege = accountModel.findCurrentUserPrivilegeMap(loginUserSession);

		if (null==privilege || privilege.isEmpty()) return false;

		loginUserPrivileges = privilege;

		return true;
	}
	
	public List<FunctionPrivilege> getUserPrivilege(String userId) {

		List<FunctionPrivilege> privilege = accountModel.findUserPrivilege(loginUserSession, userId);

		return privilege;
	}

	public List<FunctionPrivilege> getPrivilegebyRoleName(String role_name) {
		return accountModel.findRolePrivilege(loginUserSession, role_name);
	}
	
	public void updatePrivilegebyRoleName(String role_name, Collection<FunctionPrivilege> menus) {
		accountModel.updatePermissionByRole(
				loginUserSession, 
				accountModel.findRoleByName(loginUserSession, role_name),
				menus);
	}

	public List<User> findAllUsers() {
		Collection<User> coll = accountModel.findAllUsers(loginUserSession);

		List<User> list;
		if (coll instanceof List)
		  list = (List<User>)coll;
		else
		  list = new ArrayList<>(coll);

		return list;
	}

	public Set<String> findDataGroupofLoginUser() {
		return loginUserSession.getGrantedDataRoles() ;
	}
	
	public DataObject findDataObjectbyId(String id) {
		return accountModel.findDataObjectByID(loginUserSession, id);
	}
	
	public void updateDataObject(DataObject obj) {
		accountModel.updateDataObject(loginUserSession, obj);
	}
	
	public Collection<String> getUserNameCollectionbyDataGroup(String GroupName) {
		Collection<String> NameCollect = new ArrayList<String>();
		for(User user : accountModel.findUsersByGrantedDataGroup(loginUserSession, GroupName)) {
			NameCollect.add(user.getAccount());
		}
		return NameCollect;
	}
	
	public Collection<String> findUsedDataGroups() {
		return accountModel.findAllDataGroup(loginUserSession);
	}
	
	public void transferDataObjectbetweenUser(String sourceAccount, String destinationAccount) {
		accountModel.transferUserGrantedObjects(loginUserSession, sourceAccount, destinationAccount);
	}
	
	public void transferDataObjectbetweenGroup(String sourceGroup, String destinationGroup) {
		accountModel.transferGroupGrantedObjects(loginUserSession, sourceGroup, destinationGroup);
	}
	
	public User findUserbyAccount(String account) {
		return accountModel.findUserByAccount(loginUserSession, account);
	}

	public ServerSettings getServerSetting() {
		return accountModel.getServerSettings(loginUserSession);
	}
	
	public void setServerSetting(ServerSettings setting) {
		accountModel.setServerSettings(loginUserSession, setting);
	}
	
	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
	public int getViewScope(ServerSettings settings, EAnalyzerType type) {
		int distance = 0;
		switch (type) {
		case QUANTITATIVE_KIT:
		case QUANTITATIVE_PROTOCOL:
			distance = settings.getQuantitativeRadius();
			break;
		default:
			distance = settings.getGenericRadius();
			break;		
		}
		return distance;
	}	
	//=================================================
	//
	// Protocol APIs
	//
	//=================================================
	public boolean isProtocolNameExist(String name) {
		return protocolModel.existsByName(loginUserSession, name );
	}
	
	public Protocol findProtocolByID(String protocolID) {
		return protocolModel.findByID(loginUserSession, protocolID);
	}
	public List<String> getProtocolIDList(EProtocolType type, String protocolName, String ownerID, String dataGroupName, LocalDate begin, LocalDate end) {
		return protocolModel.find(loginUserSession, type, protocolName, ownerID, dataGroupName, begin, end);
	}

	public ProtocolAbstract findAbstractProtocolByID(String protocolId) {
		return protocolModel.findAbstractByID(loginUserSession, protocolId) ;
	}

	public void createProtocol(Protocol protocol) {
		protocolModel.create(loginUserSession, protocol);
	}

	public void updateProtocol(Protocol protocol) {
		protocolModel.update(loginUserSession, protocol);
	}

	public void deleteProtocol(String protocolId) {
		protocolModel.delete(loginUserSession, protocolId);
	}

	public void exportProtocol(String outputPath, String protocolId) throws Exception {
		protocolModel.exportProtocol(loginUserSession, outputPath, protocolId);
	}
	
	public void importProtocol(String filtPath) throws Exception {
		protocolModel.importProtocol(loginUserSession, filtPath);
	}
	//=================================================
	//
	// Calibration APIs
	//
	//=================================================
	public void createCalibrationEnc(CalibrationEnc enc_file) {
		calibrationModel.createEnc(loginUserSession, enc_file);
	}

	public List<String> getCalibrationEncIDList() {
		return calibrationModel.findAllEncIds(loginUserSession);
	}

	public CalibrationEnc getCalibrationEnc(String id) {
			return calibrationModel.findById(loginUserSession, id);
	}

	public CalibrationEnc findCalibrationEnc(String instrumentModel, int lotId1, int lotId2) {
		return calibrationModel.findEnc(loginUserSession, instrumentModel, lotId1, lotId2);
	}

	public void createCalibration(Calibration calibration) {
		calibrationModel.createCalibration(loginUserSession, calibration);
	}
	
	public List<Calibration> findCalibrationHistory(String instrumentModel, String instrumentSN) {
		return calibrationModel.findCalibrations(loginUserSession, instrumentModel, instrumentSN);
	}

	//=================================================
	//
	// KitENC APIs
	//
	//=================================================
	public String createKitENC(KitEnc kitEnc) {
		String id = UUID.randomUUID().toString();
		kitEnc.setId(id);
		kitEncModel.create(loginUserSession, kitEnc);
		return id;
	}
	
	public List<String> findKitEncIdList() {
		return kitEncModel.findAllKitEncIds(loginUserSession);
	}
	
	public KitEnc findKitEnc(String id) {
		return kitEncModel.findByID(loginUserSession, id);
	}

	public void uploadKitEnc(String id, InputStream inputStream) throws IOException {
		kitEncModel.uploadKitEnc(loginUserSession, id, inputStream);
	}

	//=================================================
	//
	// Log APIs
	//
	//=================================================
	public void createLog(Log log) {
		logModel.create(log);
	}
	
	public List<Log> findByFilterLog(String instrumentSn,String dexipherSn, 
		ELogType logType, String packageName, String sourceType,
		EAction action,String detail,String account,
		LocalDate begin, LocalDate end, String nickname, String sourceID) 
	{
		return logModel.findByFilter(loginUserSession, instrumentSn, dexipherSn, 
				logType, packageName, sourceType, 
				action, detail, account, 
				begin, end, nickname, sourceID);
	}
	
	public void setNickname(String dexipherSn,String name) {
		Nickname nickname = new Nickname();
		nickname.setId(dexipherSn);
		nickname.setValue(name);
		logModel.setNickname(loginUserSession, nickname);
	}
	
	public List<String> getInstrumentSNList() {
		return logModel.findAllInstrumentSn(loginUserSession);
	}
	
	public List<String> getDexipherSNList() {
		return logModel.findAllDexipherSn(loginUserSession);		
	}
	
	public ServerInfo getServerInfo() {
		return logModel.getServerInfo();
	}
	
	//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
	//=================================================
	//
	// Lock APIs
	// 
	//=================================================		
	private Disposable dispKeepalive;
	public void startKeepalive() {
		logger.info("startKeepalive");

		if (null!=dispKeepalive && !dispKeepalive.isDisposed()) {
			dispKeepalive.dispose();
		}
		
		dispKeepalive = Observable.interval(10, TimeUnit.SECONDS)
		.doOnNext(n->{
			lockModel.alive(loginUserSession);
		})
		.retry()
		.subscribe();
	}
	public void stopKeepalive() {
		logger.info("stopKeepalive");
		
		if (null!=dispKeepalive && !dispKeepalive.isDisposed()) {
			dispKeepalive.dispose();
		}		
	}
	public boolean lock(String id) {
		return lockModel.lock(loginUserSession, id);
	}
	public boolean unlock(String id) {
		return lockModel.unlock(loginUserSession, id);
	}

}
