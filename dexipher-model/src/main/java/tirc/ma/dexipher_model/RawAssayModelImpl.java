package tirc.ma.dexipher_model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.rdbasst.SQLWhere;

public class RawAssayModelImpl implements RawAssayModel {
	private static final Logger logger = LoggerFactory.getLogger(RawAssayModelImpl.class) ;
	@Autowired private GenericsDAO rawAssayDAO ;
	@Autowired private GenericsDAO rawAssayWellDAO ;
	@Autowired private GenericsDAO assayWellDAO ;
	@Autowired private GenericsDAO beadDAO ;
	@Autowired private GenericsDAO assayDAO ;
	@Autowired private AccountModel accountModel ;
	@Autowired private AssayModel assayModel ;
	@Autowired private LogModel logModel ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private DataSourceTransactionManager transactionManager;
	private List<ClientInfo> clientInfoList = new ArrayList<ClientInfo>();

	@Override
	@Transactional
	@AuthorityObjectDelete(type="RawAssay")
	public void deleteRawAssay( Session session, String id ) {
		rawAssayDAO.deleteByPK(id);
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", id);
		beadDAO.deleteByFilter(where);
		rawAssayWellDAO.deleteByFilter(where);

		assayModel.deleteAssayByRawAssayId(session, id );
	}

	private String getFramePath( String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx, EFrameType type ) {
		if (rawAssayID == null || format == null || type == null ) {
			throw new DexipherModelException(Reason.IMAGE_PATH_ERROR);
		}
		String frameLocation = tirc.ma.dexipher_config.ServerSettings.getInstance().getFrame_location();
		String pathName = frameLocation
						+ ((frameLocation.endsWith("/") || frameLocation.endsWith("\\"))?"":"\\")
						+ rawAssayID + "\\"
						+ format.name() + "\\"
						+ String.format( "%03d\\", wellIdx ) ;
		return pathName ;
	}

	private String getFrameFileName( String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx, EFrameType type ) {
		return String.format( "%02d_%s.%s", frameIdx, type.name(), format.getFileExtName() ) ;
	}

	//root/rawAssayID/format/wellIdx/<frameIdx>_<type>.<fileExtension>
	@Override
	public void setFrame( Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx, EFrameType type, InputStream is ) throws IOException {
		String pathName = getFramePath( rawAssayID, format, wellIdx, frameIdx, type ) ;
		String fileName = getFrameFileName( rawAssayID, format, wellIdx, frameIdx, type ) ;

		File path = new File(pathName) ;
		path.mkdirs();

		File file = new File(pathName+fileName) ;
		if ( file.exists() ) {
			file.delete();
		}
		FileOutputStream fileOutputStream = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int idx = 0;
        while ((idx = is.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, idx);
        }
        is.close();
        fileOutputStream.close();
	}

	@Override
	public InputStream getFrame( Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx, EFrameType type ) throws FileNotFoundException {
		String fullPath = getFramePath( rawAssayID, format, wellIdx, frameIdx, type ) + getFrameFileName( rawAssayID, format, wellIdx, frameIdx, type ) ;
		FileInputStream is = new FileInputStream( new File(fullPath) ) ;
		return is;
	}

	private void updateRawAssayWell(EAssayWellStatus wellStatus, String desc, List<String> ids) {
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("status1", wellStatus.getSN());
		parameters.addValue("description", desc);
		parameters.addValue("version", ERecognitionVersion.NONE.getSN());
		parameters.addValue("updatedTs", LocalDateTime.now());
		parameters.addValue("status2", EAssayWellStatus.PREPARE.getSN());
		parameters.addValue("ids", ids);

		//將assay的well狀態設為INTERRUPTED
		String sql="UPDATE raw_assay_well SET status = :status1,description = :description,version = :version,updated_ts = :updatedTs "+
		           "WHERE status = :status2 AND raw_assay_id IN (:ids) ";

		new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource()).update(sql,parameters);

		//*********log*********
		Session session = accountModel.createSession(AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,ELicense.RUO, null);
		for(String id:ids) {
			RawAssay rawAssay = findRawAssayById(session, id);
			
			//#606 - Log訊息及Report支援多國語系
			//logModel.create(session,rawAssay.getInstrumentSN(),EAction.UPDATE,RawAssay.class,rawAssay.getId(),"assayWell",
			//		"name:"+rawAssay.getAssayName()+", status:"+wellStatus.toString()+", desc:"+desc);
			
			//#606 - Log訊息及Report支援多國語系
			//message: "{0} update assayWell(name:{1},status:{2},desc:{3})"
			String note = String.format("@@auditlog.update_rawassay_well,%s,%s,%s,%s", session.getAccount(),
					rawAssay.getAssayName(),
					wellStatus.toString(),
					desc);
			logModel.create(session,rawAssay.getInstrumentSN(),EAction.UPDATE,RawAssay.class,rawAssay.getId(),"assayWell",note);
			
		}
		accountModel.releaseSession(session);
	}
	private void updateClientInfoList(RunningStatus status, List<String> ids) {
		for(String id : ids) {
			for(ClientInfo clientInfo:clientInfoList) {
				if(clientInfo.getRawAssayId().equals(id)) {
					clientInfo.setRunningStatus(status);
					updateClientInfo(null, clientInfo);
				}
			}
		}
	}
	@Transactional
	@Override
	public synchronized void refresh(Session session, String rawAssayId) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, rawAssayId);
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", rawAssayId ) ;
		where.and("sn=?", 0 ) ;
		Assay assay = assayDAO.findByFilter(Assay.class, where).get(0);
		ECreateType createType = rawAssay.getCreateType();
		boolean bAllowSuspend;
		int expiredHour;
		
		//[#390] 設定md_suspend為yes，定性kit可以resume，但是定量kit無法resume
		if(createType == ECreateType.MD_QUALITATIVE || createType == ECreateType.MD_QUANTITATIVE) {
			bAllowSuspend = instance.isAllow_MD_suspend();
			expiredHour = instance.getMD_expired_hours();
		}else {
			bAllowSuspend = instance.isAllow_RUO_suspend();
			expiredHour = instance.getRUO_expired_hours();
		}
		//check suspend
		{
			if(!bAllowSuspend && assay.getStatus() == EAssayStatus.SUSPEND) {
				List<String> ids = new ArrayList<String>();
				ids.add(rawAssayId);
				logger.debug("RawAssay with id "+rawAssayId +" not allow suspend.");
				updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "Not allow suspend", ids);
				updateClientInfoList(RunningStatus.Completed, ids);
				//refresh assay status
				refreshAssayStatus(rawAssayId);
			}
		}

		//check clientInfo timeout
		{
			for(ClientInfo clientInfo : getAllClientInfo(null)) {
				if(clientInfo.getRawAssayId().equals(rawAssayId) && clientInfo.getRunningStatus() == RunningStatus.Running) {
					if((System.currentTimeMillis() - clientInfo.getTimestamp()) > ClientInfo.CLIENT_UPDATE_TIMEOUT*1000) {
						//Timeout
						logger.debug("RawAssay with id "+rawAssayId +" timeout.");
						if(bAllowSuspend) {
							//允許暫停，將assay狀態設為SUSPEND
							where = new SQLWhere() ;
							where.and("raw_assay_id=?", rawAssayId ) ;
							List<String> assayIds = assayDAO.findIDsByFilter(where) ;
							for( String assayId : assayIds ) {
								Assay foundAssay = assayDAO.findByPK(Assay.class, assayId);
								foundAssay.setStatus(EAssayStatus.SUSPEND);
								assayDAO.update(foundAssay);
							}
							//Client info設為Stop
							List<String> ids2 = new ArrayList<String>();
							ids2.add(rawAssayId);
							updateClientInfoList(RunningStatus.Stop, ids2);
							//pause count +1
							rawAssay.setPauseCount( (rawAssay.getPauseCount()+1) );
							rawAssayDAO.update( rawAssay );
							//refresh assay status
							refreshAssayStatus(rawAssayId);
						}else {
							//若不允許暫停，將assay狀態設為 Assayed ，AssayWellStatus set Interrupted
							List<String> ids2 = new ArrayList<String>();
							ids2.add(rawAssayId);
							updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "Timeout", ids2);
							//Client info設為Completed
							updateClientInfoList(RunningStatus.Completed, ids2);
							//refresh assay status
							refreshAssayStatus(rawAssayId);
						}
					}

				}
			}
		}
		//check expired
		{
			if(bAllowSuspend && assay.getStatus() == EAssayStatus.SUSPEND) {
				String sql="(SELECT DISTINCT raw.raw_assay_id from raw_assay_well as raw "+
				           "INNER JOIN "+
				           " "+
				           "(SELECT raw.raw_assay_id,MIN(raw.updated_ts)AS min_time	 "+
				           "  FROM raw_assay_well as raw "+
				           "  WHERE raw.raw_assay_id=?  "+
				           "  GROUP BY raw.raw_assay_id) update_table "+
				           " "+
				           " ON raw.raw_assay_id = update_table.raw_assay_id "+
				           " WHERE update_table.min_time <= ?)";
				LocalDateTime expiredPlusTime = LocalDateTime.now().plusHours(- expiredHour );
				List<String> ids = jdbcTemplate.queryForList(sql,String.class,rawAssayId,expiredPlusTime);
				//if expired set to assayed
				if(ids.size() > 0) {
					logger.debug("RawAssay with id "+rawAssayId +" expired.");
					updateRawAssayWell(EAssayWellStatus.EXPIRED, "Expired", ids);
					updateClientInfoList(RunningStatus.Completed, ids);
					//refresh assay status
					refreshAssayStatus(rawAssayId);
				}
			}
		}
	}
	private void removeRunningRawAssay(List<String> ids) {
		List<ClientInfo> clientInfoList = getAllClientInfo(null);
		for (Iterator<String> iterator = ids.iterator(); iterator.hasNext();) {
			String id = iterator.next();
			for(ClientInfo clientInfo : clientInfoList) {
				if(clientInfo.getRunningStatus() == RunningStatus.Running &&
						clientInfo.getRawAssayId().equals(id)) {
					logger.debug("Remove running rawAssay with id "+id);
					iterator.remove();
				}
			}
		}
	}
	@Override
	@PostConstruct
	@Transactional
	public synchronized void checkAssaySuspend() {
		logger.debug("[Init] checkAssaySuspend");
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		List<String> ids = new ArrayList<String>();

		//MD don't allow suspend , find rawAssayId.
		if(!instance.isAllow_MD_suspend()) {
			String sql="SELECT ra.id FROM raw_assay as ra INNER JOIN  "+
			           "assay as a ON ra.id = a.raw_assay_id "+
			           "WHERE a.status = ? AND (ra.create_type = ? OR ra.create_type = ?);";

			//找出不允許暫停之rawAssay id (該筆Asaay為suspend狀態)
			List<String> mdIds = jdbcTemplate.queryForList(sql,String.class,EAssayStatus.SUSPEND.getSN(),
					ECreateType.MD_QUALITATIVE.getSN(),ECreateType.MD_QUANTITATIVE.getSN());

			for(String id:mdIds) {
				ids.add(id);
			}
		}
		//RUO don't allow suspend , find rawAssayId.
		if(!instance.isAllow_RUO_suspend()) {
			String sql="SELECT ra.id FROM raw_assay as ra INNER JOIN  "+
			           "assay as a ON ra.id = a.raw_assay_id "+
			           "WHERE a.status = ? AND (ra.create_type = ? OR ra.create_type = ? OR ra.create_type = ?);";

			//找出不允許暫停之rawAssay id (該筆Asaay為suspend狀態)
			List<String> ruoIds = jdbcTemplate.queryForList(sql,String.class,EAssayStatus.SUSPEND.getSN(),
					ECreateType.RUO_QUALITATIVE.getSN(),ECreateType.RUO_QUANTITATIVE.getSN(),ECreateType.QUICK_READ.getSN());

			for(String id:ruoIds) {
				ids.add(id);
			}
		}
		//ignore clientInfo which runningStatus = RUNNING
		removeRunningRawAssay(ids);

		if(ids.size() > 0)
			logger.info("Not allow suspend rawAssayId : "+ new Gson().toJson(ids));
		else
			return;

		updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "Not allow suspend", ids);

		updateClientInfoList(RunningStatus.Completed, ids);

		//refresh suspend assay status
		for(String rawAssayID:ids)
			refreshAssayStatus(rawAssayID);
	}
	//定期檢查狀態為assaying之assay是否timeout
	@Transactional
	@Scheduled(fixedRate = 3600000 ) //check assay timeout per one hour
	private synchronized void checkAssayTimeout() {
		logger.debug("[Schedule] checkAssayTimeout");
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();

		LocalDateTime timeoutPlusTime = LocalDateTime.now().plusSeconds(- ClientInfo.CLIENT_UPDATE_TIMEOUT );
		String sql="(SELECT DISTINCT raw.raw_assay_id from raw_assay_well as raw "+
		           "INNER JOIN "+
		           " "+
		           "(SELECT raw.raw_assay_id,MAX(raw.updated_ts)AS max_time	 "+
		           "  FROM raw_assay_well as raw "+
		           "  INNER JOIN assay as a ON raw.raw_assay_id=a.raw_assay_id "+
		           "  INNER JOIN raw_assay as ra on raw.raw_assay_id = ra.id "+
		           "  WHERE raw.status != ? and a.status = ? "+
		           "  GROUP BY raw.raw_assay_id) update_table "+
		           " "+
		           " ON raw.raw_assay_id = update_table.raw_assay_id "+
		           " WHERE update_table.max_time <= ?)";
		//找出timeout之rawAssay id (該筆Asaay為assaying狀態及最後一筆資料上傳時間逾時)
		List<String> ids = jdbcTemplate.queryForList(sql,String.class,EAssayWellStatus.PREPARE.getSN(),EAssayStatus.ASSAYING.getSN(),
				timeoutPlusTime);

		//ignore clientInfo which runningStatus = RUNNING
		removeRunningRawAssay(ids);

		//===============================================
		if(ids.size() > 0)
			logger.info("Timeout rawAssayId : "+ new Gson().toJson(ids));
		else
			return;

		for(String id : ids) {
			RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, id);
			ECreateType createType = rawAssay.getCreateType();
			boolean bAllowSuspend;
			if(createType == ECreateType.MD_QUALITATIVE || createType == ECreateType.MD_QUANTITATIVE) {
				bAllowSuspend = instance.isAllow_MD_suspend();
			}else {
				bAllowSuspend = instance.isAllow_RUO_suspend();
			}

			if(!bAllowSuspend) {
				//若不允許暫停 AssayWellStatus = Interrupted ，AssayStatus = Assayed
				List<String> ids2 = new ArrayList<String>();
				ids2.add(id);

				updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "Timeout", ids2);

				updateClientInfoList(RunningStatus.Completed, ids2);
			}
			else {
				//允許暫停，將assay狀態設為SUSPEND
				SQLWhere where = new SQLWhere() ;
				where.and("raw_assay_id=?", id ) ;
				List<String> assayIds = assayDAO.findIDsByFilter(where) ;
				for( String assayId : assayIds ) {
					Assay foundAssay = assayDAO.findByPK(Assay.class, assayId);
					foundAssay.setStatus(EAssayStatus.SUSPEND);
					assayDAO.update(foundAssay);
				}
				List<String> ids2 = new ArrayList<String>();
				ids2.add(id);
				updateClientInfoList(RunningStatus.Stop, ids2);
				//pause count +1
				rawAssay.setPauseCount( (rawAssay.getPauseCount()+1) );
				rawAssayDAO.update( rawAssay );
			}
		}
		//refresh timeout assay status
		for(String rawAssayID:ids)
			refreshAssayStatus(rawAssayID);
	}
	//定期檢查狀態為assaying之assay是否timeout
	@Transactional
	@Scheduled(fixedRate = 30000 ) //check assay timeout per 30s
	private synchronized void checkClientInfoTimeout() {
		for(ClientInfo clientInfo : getAllClientInfo(null)) {
			if(clientInfo.getRunningStatus() == RunningStatus.Running) {
				if((System.currentTimeMillis() - clientInfo.getTimestamp()) > ClientInfo.CLIENT_UPDATE_TIMEOUT*1000) {
					//Timeout
					logger.info("RawAssay with id "+clientInfo.getRawAssayId() +" timeout.");
					RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, clientInfo.getRawAssayId());
					ECreateType createType = rawAssay.getCreateType();
					boolean bAllowSuspend;
					tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
					if(createType == ECreateType.MD_QUALITATIVE || createType == ECreateType.MD_QUANTITATIVE) {
						bAllowSuspend = instance.isAllow_MD_suspend();
					}else {
						bAllowSuspend = instance.isAllow_RUO_suspend();
					}

					if(bAllowSuspend) {
						//允許暫停，將assay狀態設為SUSPEND
						SQLWhere where = new SQLWhere() ;
						where.and("raw_assay_id=?", rawAssay.getId() ) ;
						List<String> assayIds = assayDAO.findIDsByFilter(where) ;
						for( String assayId : assayIds ) {
							Assay foundAssay = assayDAO.findByPK(Assay.class, assayId);
							foundAssay.setStatus(EAssayStatus.SUSPEND);
							assayDAO.update(foundAssay);
						}
						//Client info設為Stop
						List<String> ids2 = new ArrayList<String>();
						ids2.add(rawAssay.getId());
						updateClientInfoList(RunningStatus.Stop, ids2);
						//pause count +1
						rawAssay.setPauseCount( (rawAssay.getPauseCount()+1) );
						rawAssayDAO.update( rawAssay );
						//refresh assay status
						refreshAssayStatus(rawAssay.getId());
					}else {
						//若不允許暫停，將assay狀態設為 Assayed ，AssayWellStatus set Interrupted
						List<String> ids2 = new ArrayList<String>();
						ids2.add(rawAssay.getId());
						updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "Timeout", ids2);
						//Client info設為Completed
						updateClientInfoList(RunningStatus.Completed, ids2);
						//refresh assay status
						refreshAssayStatus(rawAssay.getId());
					}
				}

			}
		}
	}


	//定期檢查狀態為suspend之assay是否有過期
	@Transactional
	@Scheduled(fixedRate = 3600000 ) //check assay expired per hour
	private synchronized void checkAssayExpired() {
		logger.debug("[Schedule] checkAssayExpired");
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();

		LocalDateTime mdExpiredPlusTime = LocalDateTime.now().plusHours(- instance.getMD_expired_hours() );
		String sql="(SELECT DISTINCT raw.raw_assay_id from raw_assay_well as raw "+
		           "INNER JOIN "+
		           " "+
		           "(SELECT raw.raw_assay_id,MIN(raw.updated_ts)AS min_time	 "+
		           "  FROM raw_assay_well as raw "+
		           "  INNER JOIN assay as a ON raw.raw_assay_id=a.raw_assay_id "+
		           "  INNER JOIN raw_assay as ra on raw.raw_assay_id = ra.id "+
		           "  WHERE raw.status != ? and a.status = ? and (ra.create_type = ? or ra.create_type = ?) "+
		           "  GROUP BY raw.raw_assay_id) update_table "+
		           " "+
		           " ON raw.raw_assay_id = update_table.raw_assay_id "+
		           " WHERE update_table.min_time <= ?)";
		//找出過期之rawAssay id (該筆Asaay為suspend狀態及第一筆資料上傳時間逾期)
		List<String> mdIds = jdbcTemplate.queryForList(sql,String.class,EAssayWellStatus.PREPARE.getSN(),EAssayStatus.SUSPEND.getSN(),
				ECreateType.MD_QUALITATIVE.getSN(),ECreateType.MD_QUANTITATIVE.getSN(),mdExpiredPlusTime);

		LocalDateTime ruoExpiredPlusTime = LocalDateTime.now().plusHours(- instance.getRUO_expired_hours() );
		sql="(SELECT DISTINCT raw.raw_assay_id from raw_assay_well as raw "+
		           "INNER JOIN "+
		           " "+
		           "(SELECT raw.raw_assay_id,MIN(raw.updated_ts)AS min_time	 "+
		           "  FROM raw_assay_well as raw "+
		           "  INNER JOIN assay as a ON raw.raw_assay_id=a.raw_assay_id "+
		           "  INNER JOIN raw_assay as ra on raw.raw_assay_id = ra.id "+
		           "  WHERE raw.status != ? and a.status = ? and (ra.create_type = ? or ra.create_type = ? or ra.create_type = ?) "+
		           "  GROUP BY raw.raw_assay_id) update_table "+
		           " "+
		           " ON raw.raw_assay_id = update_table.raw_assay_id "+
		           " WHERE update_table.min_time <= ?)";
		//找出過期之rawAssay id (該筆Asaay為suspend狀態及第一筆資料上傳時間逾期)
		List<String> ruoIds = jdbcTemplate.queryForList(sql,String.class,EAssayWellStatus.PREPARE.getSN(),EAssayStatus.SUSPEND.getSN(),
				ECreateType.QUICK_READ.getSN(),ECreateType.RUO_QUALITATIVE.getSN(),ECreateType.RUO_QUANTITATIVE.getSN(),ruoExpiredPlusTime);

		List<String> ids = new ArrayList<String>();
		for(String id:mdIds) {
			ids.add(id);
		}
		for(String id:ruoIds) {
			ids.add(id);
		}

		//ignore clientInfo which runningStatus = RUNNING
		removeRunningRawAssay(ids);

		if(ids.size() > 0)
			logger.info("Expired rawAssayId : "+ new Gson().toJson(ids));
		else
			return;

		updateRawAssayWell(EAssayWellStatus.EXPIRED, "Expired", ids);

		updateClientInfoList(RunningStatus.Completed, ids);

		//refresh expired assay status
		for(String rawAssayID:ids)
			refreshAssayStatus(rawAssayID);
	}

	private synchronized void refreshAssayStatus(String rawAssayID) {
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", rawAssayID ) ;
		List<String> assayIds = assayDAO.findIDsByFilter(where) ;
		for( String assayId : assayIds ) {
			String sql="SELECT count(*) "+
			           "FROM assay_well "+
			           "	LEFT JOIN assay "+
			           "		ON assay_well.assay_id = assay.id  "+
			           "    LEFT JOIN raw_assay_well "+
			           "	    ON  assay.raw_assay_id = raw_assay_well.raw_assay_id "+
			           "		AND assay_well.well_idx = raw_assay_well.well_idx "+
			           "WHERE raw_assay_well.status = ? "+
			           "AND   assay_well.assay_id = ?";
			Integer count = jdbcTemplate.queryForObject(sql, Integer.class, EAssayWellStatus.PREPARE.getSN(), assayId ) ;
			if ( count == 0 ) {
				Assay assay = assayDAO.findByPK( Assay.class, assayId ) ;
				if(assay.getStatus() != EAssayStatus.ASSAYED && assay.getStatus() != EAssayStatus.FINISHED) {
					assay.setStatus( EAssayStatus.ASSAYED );
					assayDAO.update(assay);
				}
			}
			else {
				Assay assay = assayDAO.findByPK( Assay.class, assayId ) ;

				if(assay.getStatus() != EAssayStatus.ASSAYING && assay.getStatus() != EAssayStatus.SUSPEND ) {
					assay.setStatus( EAssayStatus.ASSAYING );
					assayDAO.update(assay);
				}
			}
		}
	}

	@Override
	public void updateAssayWell(Session session, String rawAssayID, int wellIdx, String desc, Collection<Bead> beads, EAssayWellStatus status, ERecognitionVersion version) {
		RawAssay rawAssay = findRawAssayById(session, rawAssayID);
		if(rawAssay == null)
			throw new DexipherModelException(Reason.RAW_ASSAY_NOT_FOUND,rawAssayID);

		//upload bead data
		if(beads != null) {
			//判斷在ASSAYED or FINISHED 狀態時，不允許上傳bead
			SQLWhere where = new SQLWhere() ;
			where.and("raw_assay_id=?", rawAssayID ) ;
			List<Assay> assays = assayDAO.findByFilter(Assay.class,where) ;
			for( Assay assay : assays ) {
				if(assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY && (assay.getStatus() == EAssayStatus.ASSAYED || assay.getStatus() == EAssayStatus.FINISHED))
					throw new DexipherModelException(Reason.UPDATE_WELL_ERROR,"Set well status fail when assay status is ASSAYED or FINISHED !");
			}

			//update bead
			where = new SQLWhere() ;
			where.and("raw_assay_id=?", rawAssayID ) ;
			where.and("well_idx=?", wellIdx ) ;
			beadDAO.deleteByFilter(where);

			for( Bead bead : beads ) {
				bead.setRawAssayId( rawAssayID );
				bead.setWellIdx( wellIdx );
			}
			beadDAO.create(beads);

			//set assay status ASSAYING
			assayModel.updateAssayStatus(session, assays.get(0).getId(), EAssayStatus.ASSAYING);

			//set assay time when assay time is null
			String sql="UPDATE raw_assay SET assay_ts = ? WHERE id = ? AND assay_ts is NULL;";
			jdbcTemplate.update(sql,LocalDateTime.now(),rawAssayID) ;

		}
		//update raw assay well status
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", rawAssayID ) ;
		where.and("well_idx=?", wellIdx ) ;
		List<RawAssayWell> rawAssayWells = rawAssayWellDAO.findByFilter(RawAssayWell.class, where) ;
		if ( rawAssayWells == null || rawAssayWells.size() == 0 )
			throw new DexipherModelException(Reason.WELL_NOT_FOUND,rawAssayID,String.valueOf(wellIdx));
		RawAssayWell rawAssayWell = rawAssayWells.get(0) ;

		rawAssayWell.setStatus( status );
		rawAssayWell.setDescription(desc);
		rawAssayWell.setVersion(version);
		rawAssayWellDAO.update(rawAssayWell);

		//refresh assay status after well status changed
		refreshAssayStatus(rawAssayID);

		//*********log*********		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,rawAssay.getInstrumentSN(),EAction.UPDATE,RawAssay.class,rawAssay.getId(),"assayWell",
		//		"name:"+rawAssay.getAssayName()+", wellIdx:"+wellIdx+", status:"+status.toString()+", version:"+version.toString());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update assayWell(name:{1},wellIdx:{2},status:{3},version:{4})"
		String note = String.format("@@auditlog.update_assay_well,%s,%s,%s,%s,%s", session.getAccount(),
				rawAssay.getAssayName(),
				wellIdx,
				status.toString(),
				version.toString());
		logModel.create(session,rawAssay.getInstrumentSN(),EAction.UPDATE,RawAssay.class,rawAssay.getId(),"assayWell",note);
	}

	@Override
	public boolean existsByName( Session session, String assayName ) {
		SQLWhere where = new SQLWhere();
		where.and("assay_name=?", assayName ) ;
		return rawAssayDAO.existsByFilter(where) ;
	}

	@Override
	public List<String> findAllRawAssays( Session session ) {
		return rawAssayDAO.findAllIDs() ;
	}

	@Override
	public List<String> findAllCategories( Session session ) {
		String sql = "SELECT distinct category FROM " + rawAssayDAO.getTableName() ;
		return jdbcTemplate.queryForList(sql, String.class ) ;
	}

	@Override
	public RawAssay findRawAssayById(Session session, String rawAssayID) {
		return rawAssayDAO.findByPK(RawAssay.class, rawAssayID);
	}

	@Override
	public List<RawAssayWell> findAllRawAssayWells(Session session, String rawAssayId) {
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", rawAssayId ) ;
		return rawAssayWellDAO.findByFilter(RawAssayWell.class, where);
	}

	private synchronized void checkClientInfo(ClientInfo clientInfo) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, clientInfo.getRawAssayId());
		ECreateType createType = rawAssay.getCreateType();
		boolean bAllowSuspend;

		if(createType == ECreateType.MD_QUALITATIVE || createType == ECreateType.MD_QUANTITATIVE) {
			bAllowSuspend = instance.isAllow_MD_suspend();
		}else {
			bAllowSuspend = instance.isAllow_RUO_suspend();
		}

		if(!bAllowSuspend) {
			//若不允許暫停 AssayWellStatus = Interrupted ，AssayStatus = Assayed
			List<String> ids = new ArrayList<String>();
			ids.add(rawAssay.getId());
			updateRawAssayWell(EAssayWellStatus.INTERRUPTED, "interrupted", ids);

			//update ClientInfo status to completed
			clientInfo.setRunningStatus(RunningStatus.Completed);
			updateClientInfo(null, clientInfo);
		}
		else {
			//允許暫停，將assay狀態設為SUSPEND
			SQLWhere where = new SQLWhere() ;
			where.and("raw_assay_id=?", rawAssay.getId() ) ;
			List<String> assayIds = assayDAO.findIDsByFilter(where) ;
			for( String assayId : assayIds ) {
				Assay foundAssay = assayDAO.findByPK(Assay.class, assayId);
				foundAssay.setStatus(EAssayStatus.SUSPEND);
				assayDAO.update(foundAssay);
			}
			//update ClientInfo status to stop
			if(clientInfo.getRunningStatus() != RunningStatus.Stop) {
				clientInfo.setRunningStatus(RunningStatus.Stop);
				updateClientInfo(null, clientInfo);
			}

			//pause count +1
			rawAssay.setPauseCount( (rawAssay.getPauseCount()+1) );
			rawAssayDAO.update( rawAssay );
		}

		//refresh assay status
		refreshAssayStatus(rawAssay.getId());
	}
	@Override
	public synchronized void updateClientInfo(Session session, ClientInfo updateInfo) {
		boolean bReplace = false;
		for(int i=0;i<clientInfoList.size();i++) {
			ClientInfo info = clientInfoList.get(i);
			if(info.getClientId().equals(updateInfo.getClientId())) {
				bReplace = true;
				clientInfoList.set(i,updateInfo);
			}
		}
		if(!bReplace)
			clientInfoList.add(updateInfo);

		//check when status = STOP
		if(updateInfo.getRunningStatus() == RunningStatus.Stop)
			checkClientInfo(updateInfo);
	}

	@Override
	public List<ClientInfo> getAllClientInfo(Session session) {
		return clientInfoList;
	}
}
