package tirc.ma.dexipher_model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import net.lingala.zip4j.exception.ZipException;
import tirc.authority.Session;
import tirc.ma.dexipher_config.ServerSettings;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.rdbasst.SQLWhere;


public class ProtocolModelImpl implements ProtocolModel {
	private static final Logger logger = LoggerFactory.getLogger(ProtocolModelImpl.class) ;
	@Autowired private GenericsDAO protocolDAO ;
	@Autowired private GenericsDAO protocolBeadDefDAO ;
	@Autowired private GenericsDAO assayDAO ;
	@Autowired private ProtocolModel protocolModel ;
	@Autowired private PanelModel panelModel ;
	@Autowired private PiMaskModel piMaskModel ;
	@Autowired private AccountModel accountModel ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private LogModel logModel ;
	
	private void illegalCheck( Protocol protocol ) {
		if (protocol.getId() == null)
			throw new DexipherModelException(Reason.PROTOCOL_FORMAT_ERROR,"protocolID can't be null");
		if (protocol.getProtocolName() == null )
			throw new DexipherModelException(Reason.PROTOCOL_FORMAT_ERROR,"protocolName can't be null");
	}

	private boolean wellFormedCheck( Protocol protocol ) {
		if ( protocol.getProtocolType() == null )
			return false ;
		if ( protocol.getBeadDefs() == null )
			return false ;

		int standardCount = -1 ;
		int controlCount = -1 ;
		for( ProtocolBeadDef bd : protocol.getBeadDefs() ) {
			if ( bd.getMaskId() == null )
				return false ;
			if ( bd.getBeadType() == null )
				return false ;
			if ( bd.getBeadType() == EBeadType.BLANK || bd.getBeadType() == EBeadType.CONTROL )
				continue ;
			if ( protocol.getProtocolType() == EProtocolType.QUALITATIVE )
				continue ;
			if ( standardCount == -1) {
				standardCount = bd.getStandardConcentration().length ;
				controlCount = bd.getControlConcentration().length ;
			} else {
				if ( standardCount != bd.getStandardConcentration().length ) {
					return false ;
				}
				if ( controlCount != bd.getControlConcentration().length ) {
					return false ;
				}
			}
			//#388: [CR20190104-8#4] Module Workspace的Protocol分頁 create 定量 Protocol時的規則變更
			//if ( bd.getStandardUnit() == null )
			//	return false ;
			//if ( bd.getControlUnit() == null )
			//	return false ;
		}
		if ( protocol.getProtocolType() == EProtocolType.QUANTITATIVE ) {
			if ( standardCount == -1 )
				return false ;
		}
		return true ;
	}

	@Override
	@Transactional
	@AuthorityObjectCreate(type="Protocol")
	public void create( Session session, Protocol protocol ) {
		illegalCheck(protocol) ;
		if ( wellFormedCheck(protocol) ) {
			protocol.setStatus( EProtocolStatus.EDIT_COMPLETED );
		} else {
			protocol.setStatus( EProtocolStatus.EDIT );
		}
		protocol.setCreatorId( session.getAccount() );
		protocol.setCreatorName( session.getUserName() );
		protocolDAO.create(protocol);

		for( ProtocolBeadDef beadDef : protocol.getBeadDefs() ) {
			beadDef.setProtocolId( protocol.getId() );
			beadDef.setId( UUID.randomUUID().toString() );
		}
		protocolBeadDefDAO.create( protocol.getBeadDefs() ) ;
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,Protocol.class,protocol.getId(),"protocol",protocol.getProtocolName());
		
		//#606 - Log訊息及Report支援多國語系
		String note = String.format("@@auditlog.create_protocol,%s,%s",session.getAccount(), protocol.getProtocolName());				
		logModel.create(session,null,EAction.CREATE,Protocol.class,protocol.getId(),"protocol",note);
		
	}

	@Override
	@Transactional
	@AuthorityObjectExecute(type="Protocol", action = EAction.DELETE)
	public void delete( Session session, String id ) {
		Protocol protocol = protocolDAO.findByPK( Protocol.class, id ) ;
		if ( protocol == null )
			return ;
		if ( protocol.getStatus() == EProtocolStatus.APPLIED )
			throw new DexipherModelException(Reason.PROTOCOL_APPLIED_ERROR);

		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.DELETE,Protocol.class,null,"protocol",protocol.getProtocolName());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} delete protocol({1})"
		String note = String.format("@@auditlog.delete_protocol,%s,%s", session.getAccount(),protocol.getProtocolName());				
		logModel.create(session,null,EAction.DELETE,Protocol.class,null,"protocol",note);
				
		protocolDAO.deleteByPK(id);
		SQLWhere where = new SQLWhere() ;
		where.and( "protocol_id=?", id ) ;
		protocolBeadDefDAO.deleteByFilter(where);
	}

	@Override
	@Transactional
	@AuthorityObjectExecute(type="Protocol", action = EAction.UPDATE)
	public void update( Session session, Protocol protocol ) {
		Protocol oldProtocol = protocolDAO.findByPK( Protocol.class, protocol.getId() ) ;
		if ( oldProtocol == null )
			throw new DexipherModelException(Reason.PROTOCOL_NOT_FOUND,protocol.getId());
		if ( oldProtocol.getStatus() == EProtocolStatus.APPLIED )
			throw new DexipherModelException(Reason.PROTOCOL_APPLIED_ERROR);
		illegalCheck(protocol) ;
		if ( wellFormedCheck(protocol) ) {
			protocol.setStatus( EProtocolStatus.EDIT_COMPLETED );
		} else {
			protocol.setStatus( EProtocolStatus.EDIT );
		}
		protocolDAO.update(protocol);

		SQLWhere where = new SQLWhere() ;
		where.and("protocol_id=?", protocol.getId() ) ;
		protocolBeadDefDAO.deleteByFilter( where );
		for( ProtocolBeadDef beadDef : protocol.getBeadDefs() ) {
			beadDef.setProtocolId( protocol.getId() );
			beadDef.setId( UUID.randomUUID().toString() );
		}
		protocolBeadDefDAO.create( protocol.getBeadDefs() );
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,Protocol.class,protocol.getId(),"protocol",protocol.getProtocolName());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update protocol({1})"
		String note = String.format("@@auditlog.update_protocol,%s,%s", session.getAccount(),protocol.getProtocolName());		
		logModel.create(session,null,EAction.UPDATE,Protocol.class,protocol.getId(),"protocol",note);
		
	}

	@Override
	@AuthorityObjectQuery(type="Protocol")
	public Protocol findByID( Session session, String protocolID ) {
		Protocol protocol  = protocolDAO.findByPK( Protocol.class, protocolID) ;
		if ( protocol == null )
			return null;

		SQLWhere where = new SQLWhere() ;
		where.and("protocol_id=?", protocolID ) ;

		List<ProtocolBeadDef> beadDefs = protocolBeadDefDAO.findByFilter( ProtocolBeadDef.class, where ) ;
		protocol.setBeadDefs( beadDefs );
		return protocol;
	}

	@Override
	@AuthorityObjectQuery(type="Protocol")
	public List<String> find( Session session, EProtocolType type, String protocolName, String ownerID, String dataGroupName, LocalDate begin, LocalDate end ) {
		String sql = "SELECT p.id FROM " + protocolDAO.getTableName() + " AS p "
				+ "LEFT JOIN data_object AS d "
				+ "    ON  p.id = d.id " ;
		SQLWhere where = new SQLWhere(SQLWhere.NullMode.IGNORE) ;
		where.and("protocol_type=?", ((type!=null)?type.getSN():null) ) ;
		where.and("protocol_name like ?", ((protocolName==null)?null:"%"+protocolName+"%") ) ;
		where.and("account=?", ownerID) ;
		where.and("group_name=?", dataGroupName ) ;
		LocalDateTime bt = null ;
		if ( begin != null ) {
			bt = LocalDateTime.of(begin.getYear(), begin.getMonthValue(), begin.getDayOfMonth(), 0, 0, 0) ;
		}
		LocalDateTime et = null ;
		if ( end != null ) {
			et = LocalDateTime.of(end.getYear(), end.getMonthValue(), end.getDayOfMonth(), 23, 59, 59 ) ;
		}
		where.and( "p.created_ts >= ? ", ObjectConverter.convert(bt, java.sql.Timestamp.class)) ;
		where.and( "p.created_ts <= ? ", ObjectConverter.convert(et, java.sql.Timestamp.class)) ;
		logger.debug( where.debugSQL() );
		return jdbcTemplate.queryForList(sql+where.toSQL(), String.class, where.getValues() ) ;
	}

	@Override
	@AuthorityObjectQuery(type="Protocol")
	public ProtocolAbstract findAbstractByID( Session session, String id ) {
		String sql="SELECT p.id, p.protocol_name, p.protocol_type, p.protocol_desc, p.status, p.created_ts, d.account, d.group_name, d.u_0, d.u_1, d.g_0, d.g_1, d.o_0, d.o_1 "+
		           "FROM protocol AS p "+
		           "	LEFT JOIN data_object AS d "+
		           "		ON p.id = d.id " +
				   "WHERE p.id=?" ;
		return jdbcTemplate.queryForObject( sql, new RowMapper<ProtocolAbstract>() {
			@Override
			public ProtocolAbstract mapRow(ResultSet rs, int idx) throws SQLException {
				ProtocolAbstract obj = new ProtocolAbstract() ;
				obj.setId( rs.getString(1) );
				obj.setName( rs.getString(2) );
				obj.setType( EProtocolType.parse( rs.getInt(3)) );
				obj.setDesc( rs.getString(4) );
				obj.setStatus( EProtocolStatus.parse(rs.getInt(5)) );
				obj.setCreatedTS( ObjectConverter.convert( rs.getTimestamp(6), String.class ) );
				obj.setOwner( rs.getString(7).trim() );
				obj.setDataGroupName( rs.getString(8) );
				obj.setPermissionString( ((rs.getBoolean(9)?"R":"-")) + ((rs.getBoolean(10)?"W":"-"))
						+ ((rs.getBoolean(11)?"R":"-")) + ((rs.getBoolean(12)?"W":"-"))
						+ ((rs.getBoolean(13)?"R":"-")) + ((rs.getBoolean(14)?"W":"-")));
				obj.setWritable(accountModel.hasWritePermission(session, id));
				return obj ;
			}
		}, new Object[] {id} ) ;
	}
	@Override
	public InputStream exportProtocolData(Session session, String id){
		ServerSettings instance = ServerSettings.getInstance();
		Gson gson = new Gson();
		String exportPath = instance.getTemp_location() + File.separator +
				"export" + File.separator; 
		File exportFolder = new File(exportPath);
		
		//delete export folder
		if(exportFolder.exists()) {
			try {
				FileUtils.deleteDirectory(exportFolder);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		//create export folder
		exportFolder.mkdirs();

		//Get object
		Protocol protocol = findByID(session, id);
		Panel panel = panelModel.findByID(session, protocol.getPanelId());
		List<PiMask> piMaskList = piMaskModel.findAll(session);
		
		//write object to file
		try {
			writeFile(exportPath+"protocol.json",gson.toJson(protocol));
			writeFile(exportPath+"panel.json",gson.toJson(panel));
			writeFile(exportPath+"piMask.json",gson.toJson(piMaskList));
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		//compression file
		String zipFileName = exportPath + "protocol.zip"; 
		try {
			ZipModel.zip(exportPath,zipFileName ,ZipModel.PASSWORD);
		} catch (ZipException e) {
			e.printStackTrace();
		}
		
		//convert file to inpurStream
	    InputStream is = null;
		try {
			File zipFile = new File(zipFileName);
			is = new FileInputStream(zipFile);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.EXPORT,Protocol.class,protocol.getId(),"protocol",protocol.getProtocolName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} export protocol({1})"
		String note = String.format("@@auditlog.export_protocol,%s,%s", session.getAccount(),protocol.getProtocolName());				
		logModel.create(session,null,EAction.EXPORT,Protocol.class,protocol.getId(),"protocol",note);

		return is;
	}
	@Override
	@Transactional
	public void importProtocolData(Session session, InputStream inputStream){
		ServerSettings instance = ServerSettings.getInstance();
		Gson gson = new Gson();
		String importPath = instance.getTemp_location() + File.separator + "import" + File.separator; 
		
		//delete folder before export
		if(new File(importPath).exists()) {
			try {
				FileUtils.deleteDirectory(new File(importPath));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		//create import folder
		File file = new File(importPath) ;
		file.mkdirs();
		
		//save inputStream to file
		try {
			byte[] buffer;
			buffer = new byte[inputStream.available()];
		    inputStream.read(buffer);
		    File zipFile = new File(importPath+"protocol.zip");
		    OutputStream outStream = new FileOutputStream(zipFile);
		    outStream.write(buffer);	
		    outStream.close();
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		
		//unzip file
		try {
			ZipModel.unZip(importPath+"protocol.zip", importPath, ZipModel.PASSWORD);
		} catch (ZipException e1) {
			e1.printStackTrace();
		}
		
	    //read data from file
		String[] fileNameAry = {"protocol.json","panel.json","piMask.json"};
		for(String fileName : fileNameAry) {
			if(!new File(importPath + fileName).exists()) {
//				System.out.println("filePath:"+importFolder + fileName);
				throw new DexipherModelException(Reason.FILE_NOT_FOUND,fileName);
			}
		}
		try {
			String protocolStr = readFile(importPath + "protocol.json");
			String panelStr = readFile(importPath + "panel.json");
			String piMaskStr = readFile(importPath + "piMask.json");
			
			Protocol protocol = gson.fromJson(protocolStr, Protocol.class);
			if(existsByName(session, protocol.getProtocolName()))
				protocol.setProtocolName(protocol.getProtocolName() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
			Panel panel = gson.fromJson(panelStr, Panel.class);
			if(panelModel.existsByName(session, panel.getPanelName()))
				panel.setPanelName(panel.getPanelName() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
			List<PiMask> piMaskList = gson.fromJson(piMaskStr, new TypeToken<List<PiMask>>(){}.getType());
		
			// generate new protoclId and panelId when import protocol 
			String panelId = UUID.randomUUID().toString(); 
			panel.setId(panelId);
			protocol.setPanelId(panelId);
			protocol.setId(UUID.randomUUID().toString());
			
//			System.out.println("Protocol = " + protocol );
//			System.out.println("Panel = " + panel );
//			System.out.println("PiMaskList = " + piMaskList );
			
			//generate DuplicateKeyException when protocol with same id had existed
			protocolModel.create(session, protocol);
			
			try {
				panelModel.create(session, panel);
			}catch(DuplicateKeyException e) {
			}
			
			//fix #574 - YG02與YQ05 bead code衝突，移除YG02參考
			//Ignore PiMask
			List<String> ignorePiMaskList = Arrays.asList(PiMaskModel.ignorePiMask);
			for (PiMask piMask : piMaskList) {
				if(!ignorePiMaskList.contains(piMask.getId()))
					piMaskModel.create(session, piMask);
			}
			
			//*********log*********
			//#606 - Log訊息及Report支援多國語系
			//logModel.create(session,null,EAction.IMPORT,Protocol.class,protocol.getId(),"protocol",protocol.getProtocolName());
			
			//#606 - Log訊息及Report支援多國語系
			//message: "{0} import protocol({1})"
			String note = String.format("@@auditlog.import_protocol,%s,%s", session.getAccount(),protocol.getProtocolName());				
			logModel.create(session,null,EAction.IMPORT,Protocol.class,protocol.getId(),"protocol",note);
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	private void writeFile(String fileName,String jsonStr) throws IOException {
	    File targetFile = new File(fileName);
		
	    if ( targetFile.exists() ) 
			targetFile.delete();
		
    	OutputStream outStream = new FileOutputStream(targetFile);
		outStream.write(jsonStr.getBytes());
		outStream.close();

	}
	private String readFile(String fileName) throws IOException {
	    BufferedReader br = new BufferedReader(new FileReader(fileName));
	    try {
	        StringBuilder sb = new StringBuilder();
	        String line = br.readLine();

	        while (line != null) {
	            sb.append(line);
	            sb.append("\n");
	            line = br.readLine();
	        }
	        return sb.toString();
	    } finally {
	        br.close();
	    }
	}
	@Override
	public boolean existsByName( Session session, String protocolName ) {
		SQLWhere where = new SQLWhere() ;
		where.and("protocol_name=?", protocolName ) ;
		return protocolDAO.existsByFilter( where ) ;
	}
	
	@Override
	@Transactional
	public void refreshStatus() {
		for(String id : protocolDAO.findAllIDs()) {
			refreshStatus(id);
		}
	}
	
	@Transactional
	private void refreshStatus(String id) {
		Protocol p = protocolDAO.findByPK(Protocol.class, id);
		
		SQLWhere where = new SQLWhere();
		where.and("analyzer_id = ?", id);
		
		if(assayDAO.findIDsByFilter(where).size() > 0) {
			p.setStatus(EProtocolStatus.APPLIED);
		}else {
			if(p.getStatus() != EProtocolStatus.EDIT)
				p.setStatus(EProtocolStatus.EDIT_COMPLETED);
		}
		protocolDAO.update(p);
	}
	
	/** Not support for model version **/
	@Override
	public void exportProtocol(Session session, String folderName, String id) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void importProtocol(Session session, String fileName) throws Exception {
		// TODO Auto-generated method stub
		
	}
}
