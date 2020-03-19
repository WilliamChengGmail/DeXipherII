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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Iterators;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import net.lingala.zip4j.exception.ZipException;
import tirc.authority.Session;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.linker.DuplicateException;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.rdbasst.SQLWhere;
import tirc.tool.rdbasst.Statement;
import tirc.tool.rdbasst.ValueObject;

public class AssayModelImpl implements AssayModel, AssayModelPrivate {
	private static final Logger logger = LoggerFactory.getLogger(AssayModelImpl.class);
	private static final String ERROR_ID = "ERROR";
	private static final String UNKNOWN_ID = "UNKNOWN";
	
	@Autowired
	private GenericsDAO rawAssayDAO;
	@Autowired
	private GenericsDAO assayDAO;
	@Autowired
	private GenericsDAO assaySampleDAO;
	@Autowired
	private GenericsDAO assayWellDAO;
	@Autowired
	private GenericsDAO rawAssayWellDAO;
	@Autowired
	private GenericsDAO protocolDAO;
	@Autowired
	private GenericsDAO beadDAO;
	@Autowired
	private GenericsDAO kitEncDAO;
	@Autowired
	private GenericsDAO piMaskDAO;

	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private RawAssayModel rawAssayModel;
	@Autowired
	private AssayModelPrivate assayModel;
	@Autowired
	private AssayModel assayModel2;
	@Autowired
	private AccountModel accountModel;
	@Autowired
	private ProtocolModel protocolModel;
	@Autowired
	private PanelModel panelModel;
	@Autowired
	private PiMaskModel piMaskModel;
	@Autowired
	private KitEncModel kitEncModel;
	@Autowired
	private LogModel logModel;
	private Set<String> cancerType = new HashSet<String>();
	private Gson gson = new Gson();

	private int findNextSN(String rawAssayId) {
		Statement stat = new Statement();
		stat.append("SELECT MAX(sn) FROM " + assayDAO.getTableName());
		stat.append("WHERE raw_assay_id=?");
		stat.addValue(rawAssayId);
		int sn = -1;
		try {
			sn = jdbcTemplate.queryForObject(stat.getSqlString(), stat.getValues().toArray(), Integer.class);
			sn++;
		} catch (EmptyResultDataAccessException ex) {
			sn = 0;
		} catch (NullPointerException ex2) {
			sn = 0;
		}
		return sn;
	}

	private int findAssaySampleNextSN(String assayId, EAssayWellType type) {
		Statement stat = new Statement();
		stat.append("SELECT MAX(well_sn) FROM " + assaySampleDAO.getTableName());
		stat.append("WHERE assay_id=? ");
		stat.append("AND well_type=? ;");
		stat.addValue(assayId);
		stat.addValue(type.getSN());
		int sn = -1;
		try {
			sn = jdbcTemplate.queryForObject(stat.getSqlString(), stat.getValues().toArray(), Integer.class);
			sn++;
		} catch (EmptyResultDataAccessException ex) {
			sn = 0;
		} catch (NullPointerException ex2) {
			sn = 0;
		}
		return sn;
	}

	@AuthorityObjectExecute(type = "Assay", action = EAction.DELETE)
	@Transactional
	@Override
	public void deleteAssay(Session session, String assayId) {
		SQLWhere where = new SQLWhere();
		where.and("assay_id=?", assayId);
		assayWellDAO.deleteByFilter(where);
		assaySampleDAO.deleteByFilter(where);
		assayDAO.deleteByPK(assayId);
	}

	@Override
	@Transactional
	public void deleteAssayById(Session session, String assayId) {
		Assay assay = this.findAssayByID(session, assayId);
		if (assay == null)
			return;
		
		if (assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
			deleteAssayByRawAssayId(session, assay.getRawAssayId());
		} else {
			assayModel.deleteAssay(session, assayId);
		}
	}

	@Override
	@Transactional
	public void deleteAssayByRawAssayId(Session session, String rawAssayId) {
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id=?", rawAssayId);
		rawAssayDAO.deleteByPK(rawAssayId);
		rawAssayWellDAO.deleteByFilter(where);
		beadDAO.deleteByFilter(where);
		List<String> assayIds = assayDAO.findIDsByFilter(where);
		if (assayIds == null)
			return;
		for (String assayId : assayIds) {
			assayModel.deleteAssay(session, assayId);
		}
		protocolModel.refreshStatus();
	}

	@Override
	@Transactional
	public void updateAssayInfo(Session session, RawAssay rawAssay) {
		rawAssayDAO.update(rawAssay);

		// *********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session, rawAssay.getInstrumentSN(), EAction.UPDATE, RawAssay.class, rawAssay.getId(),
		//		"rawAssay", rawAssay.getAssayName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update rawAssay({1})"
		String note = String.format("@@auditlog.update_rawassay,%s,%s", session.getAccount(),rawAssay.getAssayName());	
		logModel.create(session, rawAssay.getInstrumentSN(), EAction.UPDATE, RawAssay.class, rawAssay.getId(), "rawAssay", note);

	
	}
	@Transactional
	private void updateAssayWell(Session session, String assayID, AssaySample sample, String desc, Collection<Bead> beads,
			EAssayWellStatus status) {
		for(AssayWell well : sample.getAssayWells()) {
			updateAssayWell(session, assayID, well.getWellIdx(), desc, beads, status, well.getVersion());
		}
	}
	@AuthorityObjectExecute(type = "Assay", action = EAction.UPDATE)
	@Override
	@Transactional
	public void updateAssayWell(Session session, String assayID, int wellIdx, String desc, Collection<Bead> beads,
			EAssayWellStatus status, ERecognitionVersion version) {
		Assay assay = assayDAO.findByPK(Assay.class, assayID);
		if (assay == null)
			throw new DexipherModelException(Reason.ASSAY_NOT_FOUND, assayID);

		rawAssayModel.updateAssayWell(session, assay.getRawAssayId(), wellIdx, desc, beads, status, version);
	}
	
	@Override
	@Transactional
	public void deleteTempAssay(Session session, String rawAssayId) {
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id = ?", rawAssayId);
		
		
		List<String> runningIds = new ArrayList<String>();
		for(ClientInfo info : rawAssayModel.getAllClientInfo(session)) {
			if(info.getRunningStatus() == RunningStatus.Running)
				runningIds.add(info.getRawAssayId());
		}
		
		for(Assay a : assayDAO.findByFilter(Assay.class, where)) {
			if(a.getStatus() != EAssayStatus.EDIT_COMPLETED || runningIds.contains(a.getRawAssayId()))
				throw new DexipherModelException(Reason.DELETE_ASSAY_ERROR, "incorrect status");
		}
		deleteAssayByRawAssayId(session, rawAssayId);
	}
	
	@Override
	@Transactional
	public void createAssay(Session session, Assay assay) {
		if (assay.getId() == null)
			throw new DexipherModelException(Reason.CREATE_ASSAY_ERROR, "Assay id can't be null");
		if (assay.getAnalyzerType() == null)
			throw new DexipherModelException(Reason.CREATE_ASSAY_ERROR, "Analyzer type can't be null");

		assay.setCreatorID(session.getAccount());
		assay.setCreatorName(session.getUserName());

		if (assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY
				|| assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY_MIX) {
			if (assay.getRawAssay() == null) {
				throw new DexipherModelException(Reason.CREATE_ASSAY_ERROR, "RawAssay can't be null");
			}
			if (assay.getRawAssay().getId() == null) {
				assay.getRawAssay().setId(UUID.randomUUID().toString());
			}
			assay.setStatus(EAssayStatus.EDIT_COMPLETED);
			assayModel.createAssay2(session, assay);

		} else {
			if (assay.getRawAssayId() != null) {
				if (rawAssayDAO.exists(assay.getRawAssayId())) {
					// 需建Assay1
					SQLWhere where = new SQLWhere();
					where.and("raw_assay_id=?", assay.getRawAssayId());
					List<String> assayIds = assayDAO.findIDsByFilter(where);
					EAssayStatus status = null;
					for (String id : assayIds) {
						Assay foundAssay = assayDAO.findByPK(Assay.class, id);
						if (foundAssay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY)
							status = foundAssay.getStatus();
					}
					assay.setStatus(status);
					assayModel.createAssay2(session, assay);
					return;
				}
			}
			if (assay.getRawAssay() != null && assay.getRawAssay().getId() != null) {
				if (rawAssayDAO.exists(assay.getRawAssay().getId())) {
					assay.setRawAssayId(assay.getRawAssay().getId());
					// 需建Assay1
					SQLWhere where = new SQLWhere();
					where.and("raw_assay_id=?", assay.getRawAssay().getId());
					List<String> assayIds = assayDAO.findIDsByFilter(where);
					EAssayStatus status = null;
					for (String id : assayIds) {
						Assay foundAssay = assayDAO.findByPK(Assay.class, id);
						if (foundAssay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY)
							status = foundAssay.getStatus();
					}
					assay.setStatus(status);
					assayModel.createAssay2(session, assay);
					return;
				}
			}

			if (assay.getRawAssay() == null) {
				throw new DexipherModelException(Reason.CREATE_ASSAY_ERROR, "RawAssay does not exist.");
			} else {
				if (assay.getRawAssay().getId() == null) {
					assay.setRawAssayId(UUID.randomUUID().toString());
					assay.getRawAssay().setId(assay.getRawAssayId());
				}
				// 需建rawAssay0
				Assay assay0 = new Assay();
				assay0.setRawAssay(assay.getRawAssay());
				assay0.setId(UUID.randomUUID().toString());
				assay0.setAnalyzerType(EAnalyzerType.RAW_ASSAY);
				assay0.setStatus(EAssayStatus.EDIT_COMPLETED);
				assay0.setAssaySamples(createAssaySamplesForRawAssay(assay.getAssaySamples()));
				int i = 1;
				for (AssaySample assaySample : assay0.getAssaySamples()) {
					assaySample.setId(UUID.randomUUID().toString());
					assaySample.setWellType(EAssayWellType.RAW);
					assaySample.setWellSN(i++);
					assaySample.setAssayId(assay0.getId());
					for (AssayWell assayWell : assaySample.getAssayWells()) {
						assayWell.setId(UUID.randomUUID().toString());
						assayWell.setAssayId(assay0.getId());
					}
				}
				createAssay(session, assay0);

				// 需建Assay1
				assay.setStatus(assay0.getStatus());
				assayModel.createAssay2(session, assay);
			}
		}

	}
	private List<AssaySample> createAssaySamplesForRawAssay(List<AssaySample> samples){
		List<AssaySample> retSamples = new ArrayList<AssaySample>();
		List<AssaySample> cloneSamples = (List<AssaySample>) ValueObject.deepClone(samples);
		
		for(AssaySample sample : cloneSamples) {
			for(AssayWell well : sample.getAssayWells()) {				
				AssaySample s = new AssaySample();
				s.setCancerType(sample.getCancerType());
				s.setDilution(sample.getDilution());
				s.setPatientDOB(sample.getPatientDOB());
				s.setPatientName(sample.getPatientName());
				s.setSampleDesc(sample.getSampleDesc());
				s.setSpecimenId(sample.getSpecimenId());				
				
				List<AssayWell> wells = new ArrayList<AssayWell>();
				wells.add(well);
				s.setAssayWells(wells);
				retSamples.add(s);
			}
		}
		return retSamples; 
	}

	@Transactional
	@Override
	@AuthorityObjectCreate(type = "Assay")
	public void createAssay2(Session session, Assay assay) {
		logger.debug("createAssay type:{} id:{} ", assay.getAnalyzerType(), assay.getId());

		if (assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY
				|| assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY_MIX) {
			assay.setRawAssayId(assay.getRawAssay().getId());
			assay.setSn(0);
		} else {
			assay.setSn(findNextSN(assay.getRawAssayId()));
		}
		assayDAO.create(assay);

		if (assay.getAnalyzerID() != null) {
			if (assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_PROTOCOL
					|| assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_PROTOCOL) {
				Protocol protocol = protocolDAO.findByPK(Protocol.class, assay.getAnalyzerID());
				if (protocol == null) {
					throw new DexipherModelException(Reason.PROTOCOL_NOT_FOUND, assay.getAnalyzerID());
				} else {
					protocol.setStatus(EProtocolStatus.APPLIED);
					protocolDAO.update(protocol);
				}
			}
		}

		for (AssaySample assaySample : assay.getAssaySamples()) {
			if (assaySample.getId() == null)
				assaySample.setId(UUID.randomUUID().toString());
			assaySample.setAssayId(assay.getId());
			// if empty , set to null
			if (assaySample.getPatientDOB() != null && assaySample.getPatientDOB().equals(""))
				assaySample.setPatientDOB(null);

			for (AssayWell assayWell : assaySample.getAssayWells()) {
				if (assayWell.getId() == null)
					assayWell.setId(UUID.randomUUID().toString());
				assayWell.setAssayId(assay.getId());
				assayWell.setAssaySampleId(assaySample.getId());
			}
			assayWellDAO.create(assaySample.getAssayWells());
		}
		assaySampleDAO.create(assay.getAssaySamples());

		if (assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY
				|| assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY_MIX) {
			rawAssayDAO.create(assay.getRawAssay());
			List<RawAssayWell> rawAssayWells = new ArrayList<RawAssayWell>();
			for (AssaySample assaySample : assay.getAssaySamples()) {
				for (AssayWell assayWell : assaySample.getAssayWells()) {
					RawAssayWell rawAssayWell = new RawAssayWell();
					rawAssayWell.setId(UUID.randomUUID().toString());
					rawAssayWell.setRawAssayId(assay.getRawAssayId());
					rawAssayWell.setWellIdx(assayWell.getWellIdx());
					rawAssayWell.setStatus(EAssayWellStatus.PREPARE);
					rawAssayWell.setVersion(assayWell.getVersion());
					rawAssayWells.add(rawAssayWell);
				}
			}
			rawAssayWellDAO.create(rawAssayWells);
		}

		// *********log*********
		RawAssay rawAssay = rawAssayModel.findRawAssayById(session, assay.getRawAssayId());
		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session, rawAssay.getInstrumentSN(), EAction.CREATE, Assay.class, assay.getId(), "assay",
		//		"name:" + rawAssay.getAssayName() + ", analyzerType:" + assay.getAnalyzerType().toString());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create assay(name:{1}, analyzerType:{2})"
		String note = String.format("@@auditlog.create_assay2,%s,%s,%s", session.getAccount(),rawAssay.getAssayName(),assay.getAnalyzerType().toString());		
		logModel.create(session, rawAssay.getInstrumentSN(), EAction.CREATE, Assay.class, assay.getId(), "assay", note);
	
	}
	
	private List<PiMask> piMaskList;

	private List<PiMask> getPiMaskList() {
		if (piMaskList == null) {
			SQLWhere where = new SQLWhere();
			where.and("mask_group=?", "ZQ");
			piMaskList = piMaskDAO.findByFilter(PiMask.class, where);
		}
		return piMaskList;
	}

	@Override
	@Transactional
	public KitEncMappingSummary submitKitAssay(Session session, String assayId, EAnalyzerType type) {
		ServerSettings settings = accountModel.getServerSettings(session);
		int lowBeadCount = settings.getLowBeadCount();
		int matchRate = settings.getKitEncMatchRate();		
		Assay assay = findAssayResult(session, assayId, -1, lowBeadCount);
		Map<Integer, KitEncCandidate> candidateMap = new HashMap<Integer, KitEncCandidate>();

		for (int i = 0; i < assay.getAssaySamples().size(); i++) {
			AssaySample as = assay.getAssaySamples().get(i);
			
			if (!verifyBeadCodeComponent(as)) {
				candidateMap.put(i, createErrorCandidate(i, as));
				continue;
			}
			// 與資料庫kit_enc table進行比對
			AssayWell aw = as.getAssayWells().get(0);
			Map<String, Set<String>> comparisonMap = findKitEncComparisonMap(aw.getVersion());
			Set<String> beadCodeSet = aw.getBeads().keySet();
			
			logger.debug("sampleIdx:{}, wellIdx:{}", i, aw.getWellIdx());
			
			for (String kitId : comparisonMap.keySet()) {
				// 有一筆kit_enc其 kit_id &lot_id1 & lot_id2 與該well的beads符合				
				if (beadCodeSet.containsAll(comparisonMap.get(kitId))) {
					int score = getMatchScore(kitId, beadCodeSet, matchRate);
					
					if(score < 0)
						continue;
					
					// 此sample還沒指定candidate
					if (candidateMap.get(i) == null) {
						KitEncCandidate candidate = createCandidate(i, as);
						candidate.getKitEncIdSet().add(kitId);
						candidate.getScoreMap().put(kitId, score);
						candidateMap.put(i, candidate);
					}
					// 此sample已指定candidate
					else {
						KitEncCandidate candidate = candidateMap.get(i);
						candidate.getKitEncIdSet().add(kitId);
						candidate.getScoreMap().put(kitId, score);
					}
				}
			}
			// 與資料庫kit_enc table進行比對完畢後，沒有對應之kit_enc ，指定UNKONWN candidate給予該sample
			if (candidateMap.get(i) == null) {
				candidateMap.put(i, createUnknownCandidate(i, as));
			}
		}
		compareMatchScore(candidateMap);
		
		setMappingId(candidateMap );
		
//		logger.debug("candidateMap(b) : " + gson.toJson(candidateMap));
		
		//auto mapping unknown/error assay sample
		List<KitEncAnalysis> kitEncAnalysises = analyzeKitAssay(session, candidateMap, type, true);
//		logger.debug("KitEncAnalysis : " + gson.toJson(kitEncAnalysises));
//		logger.debug("candidateMap(a) : " + gson.toJson(candidateMap));
		
		setKitEncList(candidateMap);
		
		KitEncMappingSummary summary = new KitEncMappingSummary();
		summary.setAnalysisList(kitEncAnalysises);
		summary.setCandidateMap(candidateMap);
		
		return summary;
	}
	
	@Override
	public List<KitEncAnalysis> analyzeKitAssay(Session session, Map<Integer, KitEncCandidate> candidateMap, EAnalyzerType type, boolean bAutoMapping){
		List<KitEncAnalysis> retList = new ArrayList<KitEncAnalysis>();
		Map<String, KitEncAnalysis> analysisMap = new HashMap<String, KitEncAnalysis>();
		Set<String> allKitIds = new HashSet<String>();
		Set<String> incompleteKitIds = new HashSet<String>();

		//先將所有配對一組ENC的candidate 加至 map
		for(Integer i : candidateMap.keySet()) {
			KitEncCandidate kc = candidateMap.get(i);
			String mappingId = kc.getMappingKitEncId();
			allKitIds.addAll(kc.getKitEncIdSet());
			
			if(!bAutoMapping && mappingId == null)
				throw new DexipherModelException(Reason.SUBMIT_KIT_ERROR, "User must select mapping KitEnc id.");
			else if(mappingId != null) {
				KitEncAnalysis ka = analysisMap.get(mappingId);
				if(ka == null) {
					ka = new KitEncAnalysis();
					ka.setId(mappingId);
					analysisMap.put(mappingId, ka);
				}
				ka.getWellIdxSet().addAll(kc.getWellIdxSet());
				setWellTypeCount(ka, kc);
			}
		}
		if(type == EAnalyzerType.QUALITATIVE_KIT) {
			//檢查完整性，並將缺少PC/NC的KitEncAnalysis記錄下
			List<KitEncAnalysis> lackPCs = new ArrayList<KitEncAnalysis>();
			List<KitEncAnalysis> lackNCs = new ArrayList<KitEncAnalysis>();
			List<KitEncAnalysis> onlyOnePCs = new ArrayList<KitEncAnalysis>();
			List<KitEncAnalysis> onlyOneNCs= new ArrayList<KitEncAnalysis>();
			
			for(String encId : analysisMap.keySet()) {
				KitEncAnalysis ka = analysisMap.get(encId);
				retList.add(ka);
				
				if(isKitAssayComplete(ka)) {
					ka.setComplete(true);
				}else{
					if(isLackPC(ka)) lackPCs.add(ka);
					if(isLackNC(ka)) lackNCs.add(ka);
					if(isOnlyOnePC(ka)) onlyOnePCs.add(ka);
					if(isOnlyOneNC(ka)) onlyOneNCs.add(ka);
					if(!ka.getId().equals(UNKNOWN_ID) && !ka.getId().equals(ERROR_ID))
						incompleteKitIds.add(ka.getId());
				}
			}
			if(bAutoMapping) {
				//自動配對  缺PC或NC的KC 與 僅有PC或NC的KC
				if(onlyOnePCs.size() == 1 && lackPCs.size() == 1) {
					KitEncAnalysis ka = lackPCs.get(0);
					KitEncAnalysis mappingka = onlyOnePCs.get(0);
					ka.setPcCount(1);
					setAutoMapping(mappingka, ka);

					if(retList.contains(mappingka))	retList.remove(mappingka);
				}
				if(onlyOneNCs.size() == 1 && lackNCs.size() == 1) {
					KitEncAnalysis ka = lackNCs.get(0);
					KitEncAnalysis mappingka = onlyOneNCs.get(0);
					ka.setNcCount(1);
					setAutoMapping(mappingka, ka);

					if(retList.contains(mappingka))	retList.remove(mappingka);
				}
				//設定mapping選單中，candidate可選的kitEnc list
				for(Integer i : candidateMap.keySet()) {
					KitEncCandidate kc = candidateMap.get(i);

					//根據自動配對結果指定mapping id
					for(KitEncAnalysis ka :retList) {
						if(ka.getWellIdxSet().containsAll(kc.getWellIdxSet())) {
							kc.setMappingKitEncId(ka.getId());
							//判斷此candidate是否屬於不完整kit的一員
							if(!ka.isComplete() || !ka.getAutoMappingWellIdxSet().isEmpty()) {
								//所有選項皆可選UNKNOWN
								kc.getKitEncIdSet().add(UNKNOWN_ID);
								//將不完整/unknown/error 的 Sample encId list 設為所有出現過的encId
								if(kc.getWellType() == EAssayWellType.SAMPLE)
									kc.getKitEncIdSet().addAll(allKitIds);
								//將不完整/unknown/error 的 PC/NC  encId list 設為所有不合法的endId
								else if(kc.getWellType() == EAssayWellType.POS_CTRL || kc.getWellType() == EAssayWellType.NEG_CTRL)
									kc.getKitEncIdSet().addAll(incompleteKitIds);
								//若kc本身為error，則多了error可選
								if(kc.getId().equals(ERROR_ID))
									kc.getKitEncIdSet().add(ERROR_ID);
							}
						}
					}
				}	
			}
		}
		//若該盤僅有一組Kit，主動配對unknown/error的standard/control
		else if(type == EAnalyzerType.QUANTITATIVE_KIT) {
			//判斷是否加入incompleteList
			//判斷所有存在的kitId是否為1
			if(bAutoMapping) {
				//出現不只一組enc，不自動配對
				if(allKitIds.size() != 1) {
					for(String encId : analysisMap.keySet()) {
						retList.add(analysisMap.get(encId));
					}
					//所有的candidate 皆能自由作選擇所出現的encId
					for(Integer i: candidateMap.keySet()) {
						KitEncCandidate kc = candidateMap.get(i);
						kc.getKitEncIdSet().addAll(allKitIds);
						kc.getKitEncIdSet().add(UNKNOWN_ID);
						//若kc本身為error，則多了error可選
						if(kc.getId().equals(ERROR_ID))
							kc.getKitEncIdSet().add(ERROR_ID);
					}
				}
				//僅有一組enc出現，則自動配對unknown或error的well
				else {
					String encId = new ArrayList<>(allKitIds).get(0);
					KitEncAnalysis ka = analysisMap.get(encId);
					ka.setComplete(true);
					retList.add(ka);
					
					for(Integer i: candidateMap.keySet()) {
						KitEncCandidate kc = candidateMap.get(i);
						//所有kc的mapping皆設為唯一enc
						if(!kc.getMappingKitEncId().equals(encId)) {
							kc.setMappingKitEncId(encId);
							kc.getKitEncIdSet().add(encId);
							kc.getKitEncIdSet().add(UNKNOWN_ID);
							ka.getAutoMappingWellIdxSet().addAll(kc.getWellIdxSet());
							ka.getWellIdxSet().addAll(kc.getWellIdxSet());
							
							if(kc.getWellType() == EAssayWellType.SAMPLE)
								ka.setSampleCount(ka.getSampleCount()+1);
							else if(kc.getWellType() == EAssayWellType.STANDARD)
								ka.setStandardCount(ka.getStandardCount()+1);
							else if(kc.getWellType() == EAssayWellType.CONTROL)
								ka.setControlCount(ka.getControlCount()+1);
							//若kc本身為error，則多了error可選
							if(kc.getId().equals(ERROR_ID))
								kc.getKitEncIdSet().add(ERROR_ID);
						}						
					}
				}
			}
			//若所有存在的mappingId僅有一組則ka為complete，反之則全部的ka皆為incomplete
			else {				
				//移除 unknown及error ka ，檢查是否僅存一組kitEnc
				for(Iterator<Map.Entry<String, KitEncAnalysis>> it = analysisMap.entrySet().iterator(); it.hasNext(); ) {
				    Map.Entry<String, KitEncAnalysis> entry = it.next();
				    if(entry.getKey().equals(UNKNOWN_ID) || entry.getKey().equals(ERROR_ID)) {
				        it.remove();
				    }
				}
				for(String encId : analysisMap.keySet()) {
					KitEncAnalysis ka = analysisMap.get(encId);
					ka.setComplete(analysisMap.size()==1);
					retList.add(ka);
				}
			}			
		}
		Iterator<KitEncAnalysis> iterators = retList.iterator();
		//remove unknown/error ka and set KitEnc to every KitEncAnalysis object 
		while(iterators.hasNext()) {
			KitEncAnalysis ka = iterators.next();
			if(ka.getId().equals(UNKNOWN_ID) || ka.getId().equals(ERROR_ID))
				iterators.remove();
			
			ka.setKitEnc(kitEncDAO.findByPK(KitEnc.class, ka.getId()));	
		}
		return retList;
	}
	private KitEnc buildKitEnc(String id) {
		KitEnc enc = new KitEnc();
		enc.setId(id);
		enc.setKitName(id);
		return enc;
	}
	private String getMappingKitEncId(KitEncCandidate kc) {
		String encId = null;
		if(kc.getKitEncIdSet().size() == 1) {
			for(String id:kc.getKitEncIdSet()) {
				encId = id;
			}
		}
		return encId;
	}
	private void setWellTypeCount(KitEncAnalysis ka, KitEncCandidate kc) {
		if(kc.getWellType()==EAssayWellType.CONTROL)
			ka.setControlCount(ka.getControlCount() + 1);
		else if(kc.getWellType()==EAssayWellType.SAMPLE)
			ka.setSampleCount(ka.getSampleCount() + 1);
		else if(kc.getWellType()==EAssayWellType.STANDARD)
			ka.setStandardCount(ka.getStandardCount() + 1);
		else if(kc.getWellType()==EAssayWellType.POS_CTRL)
			ka.setPcCount(ka.getPcCount() + 1);
		else if(kc.getWellType()==EAssayWellType.NEG_CTRL)
			ka.setNcCount(ka.getNcCount() + 1);
	}
	
	private boolean isKitAssayComplete(KitEncAnalysis ka) {
			return (!ka.getId().equals(UNKNOWN_ID) &&
					!ka.getId().equals(ERROR_ID) &&
					ka.getSampleCount() > 0 &&
					ka.getPcCount() == 1 &&
					ka.getNcCount() == 1);
	}
	private KitEncCandidate getCandidate(Map<Integer, KitEncCandidate> map, String kitId) {
		for(Integer i:map.keySet()) {
			KitEncCandidate kc = map.get(i);
			String encId = kc.getMappingKitEncId();
			if(encId != null && encId.equals(kitId))
				return kc;
		}
		return null;
	}
	private boolean isOnlyOnePC(KitEncAnalysis ka) {
		return (ka.getSampleCount() == 0 && ka.getPcCount() == 1 && ka.getNcCount() == 0);
	}
	private boolean isOnlyOneNC(KitEncAnalysis ka) {
		return (ka.getSampleCount() == 0 && ka.getPcCount() == 0 && ka.getNcCount() == 1);
	}
	
	private boolean isLackPC(KitEncAnalysis ka) {
		return (!ka.getId().equals(UNKNOWN_ID) && !ka.getId().equals(ERROR_ID) && 
				ka.getSampleCount() > 0 && ka.getPcCount() == 0);
	}
	
	private boolean isLackNC(KitEncAnalysis ka) {
		return (!ka.getId().equals(UNKNOWN_ID) && !ka.getId().equals(ERROR_ID) &&
				ka.getSampleCount() > 0 && ka.getNcCount() == 0);
	}
	
	private void setAutoMapping(KitEncAnalysis mappingka, KitEncAnalysis ka) {
		ka.getWellIdxSet().addAll(mappingka.getWellIdxSet());
		ka.getAutoMappingWellIdxSet().addAll(mappingka.getWellIdxSet());
		ka.setComplete(isKitAssayComplete(ka));
	}
	
	private KitEncAnalysis getAnalysis(Map<String, KitEncAnalysis> analysisMap, String encId) {
		for(String id :analysisMap.keySet()) {
			KitEncAnalysis ka = analysisMap.get(id);
			if(ka.getId().equals(encId))
				return ka;
		}
		return null;
	}
	
	private boolean verifyBeadCodeComponent(AssaySample as) {
		Set<String> verifyBeadCodeSet = null;
		ERecognitionVersion verifyVersion = null;
		for (AssayWell aw : as.getAssayWells()) {
			//#579 - 沒有PiCode的well，進行kit配對時，會產生Null Pointer Exception
			Map<String, List<Bead>> beadCodemap = aw.getBeads();
			if(beadCodemap == null)
				return false;
			
			Set<String> beadCodeSet = beadCodemap.keySet();
			//檢查bead code組成是否相同
			if (beadCodeSet == null)
				return false;
			else if (verifyBeadCodeSet == null)
				verifyBeadCodeSet = beadCodeSet;
			else if (verifyBeadCodeSet.size() != beadCodeSet.size() || !verifyBeadCodeSet.containsAll(beadCodeSet)) {
				return false;
			}
			//檢查bead version是否相同
			if(verifyVersion == null)
				verifyVersion = aw.getVersion();
			else if(verifyVersion != null && verifyVersion != aw.getVersion())
				return false;
		}
		return true;
	}

	private void deleteBeadCodeLessThanFour(AssaySample as) {
		for(AssayWell aw : as.getAssayWells()) {
			Map<String, List<Bead>> beadMap = aw.getBeads();
			Set<String> beadCodeSet = aw.getBeads().keySet();
			
			for (Iterator<String> iterator = beadCodeSet.iterator(); iterator.hasNext();) {
				List<Bead> beadList = beadMap.get(iterator.next());
		
				if (beadList.size() < 4)
					iterator.remove();
			}
		}
	}
	private KitEncCandidate createCandidate(int sampleIdx, AssaySample assaySample) {		
		return createCandidate(UUID.randomUUID().toString(), sampleIdx, assaySample);
	}
	private KitEncCandidate createErrorCandidate(int sampleIdx, AssaySample assaySample) {
		return createCandidate(ERROR_ID, sampleIdx, assaySample);
	}
	private KitEncCandidate createUnknownCandidate(int sampleIdx, AssaySample assaySample) {
		return createCandidate(UNKNOWN_ID, sampleIdx, assaySample);
	}

	private KitEncCandidate createCandidate( String id, int sampleIdx, AssaySample assaySample) {
		KitEncCandidate candidate = new KitEncCandidate();
		candidate.setId(id);
		candidate.setWellSN(assaySample.getWellSN());
		candidate.setWellType(assaySample.getWellType());
		candidate.setSpecimenId(assaySample.getSpecimenId());
		candidate.setVersion(assaySample.getAssayWells().get(0).getVersion());
		
		candidate.getSampleIdxSet().add(sampleIdx);
		for (AssayWell aw : assaySample.getAssayWells()) {
			candidate.getWellIdxSet().add(aw.getWellIdx());
			
		}
		return candidate;
	}
	private int getMatchScore(String kitEncId, Set<String> wellBeadCodeSet, int standardScore) {
		KitEnc enc = kitEncDAO.findByPK(KitEnc.class, kitEncId);
		logger.debug("[Match]{}",enc.getKitName());
		
		if (enc.getLotIdV2() == null) {
			logger.debug("lotIdV2 is null, Return 0");
			return 0;
		}
		else {
			int minScore = Integer.MAX_VALUE;
			Set<Set<String>> components = gson.fromJson(enc.getLotIdV2(), new TypeToken<Set<Set<String>>>(){}.getType());
			
			logger.debug("wellBeadCodeSet:{}",gson.toJson(wellBeadCodeSet));
			
			for(Set<String> encBeadCodeSet : components) {

				logger.debug("encBeadCodeSet:{}",gson.toJson(encBeadCodeSet));
				
				Set<String> s1_1 = new HashSet<String>(encBeadCodeSet);
				Set<String> s1_2 = new HashSet<String>(wellBeadCodeSet);
				Set<String> s2_1 = new HashSet<String>(wellBeadCodeSet);
				Set<String> s2_2 = new HashSet<String>(encBeadCodeSet);
				
				s1_1.remove(String.valueOf(enc.getLotId2()));
				s1_2.remove(String.valueOf(enc.getLotId2()));
				s2_1.remove(String.valueOf(enc.getLotId2()));
				s2_2.remove(String.valueOf(enc.getLotId2()));
				
				s1_1.removeAll(s1_2);
				s2_1.removeAll(s2_2);
				int score = Math.max(s1_1.size(), s2_1.size());
				
				if (minScore > score)
					minScore = score;
			}
			if(minScore <= standardScore) {
				logger.debug("minScore : {}", minScore);
				return minScore;
			}
				
			else {
				logger.debug("not match : {}", minScore);
				return -1;
			}
				
		}
	}

	private Set<String> removeBeadCode(Set<String> targetSet, Set<String> removeSet) {
		Set<String> retSet = new HashSet<String>();
		for(String str : targetSet) {
			if(!removeSet.contains(str))
				retSet.add(str);
		}
		return retSet;
	}

	private void compareMatchScore(Map<Integer, KitEncCandidate> candidateMap) {
		for (Integer sampleIdx : candidateMap.keySet()) {
			KitEncCandidate candidate = candidateMap.get(sampleIdx);
			if (candidate.getId().equals(UNKNOWN_ID) || candidate.getId().equals(ERROR_ID))
				continue;

			Map<String, Integer> scoreMap = candidate.getScoreMap();
			logger.debug("scoreMap:{}",gson.toJson(scoreMap));
			int minScore = Integer.MAX_VALUE;
			for(String key : scoreMap.keySet()) {
				int score = scoreMap.get(key);
				if(score < minScore)
					minScore = score;
			}
			Set<String> newKitEncIdSet = new HashSet<String>();
			for(String key : scoreMap.keySet()) {
				if(minScore == scoreMap.get(key))
					newKitEncIdSet.add(key);
			}
			candidate.setKitEncIdSet(newKitEncIdSet);
		}
	}
	private void setMappingId(Map<Integer, KitEncCandidate> candidateMap) {
		for(Integer i : candidateMap.keySet()) {
			KitEncCandidate kc = candidateMap.get(i);

			if(kc.getId().equals(UNKNOWN_ID))
				kc.setMappingKitEncId(UNKNOWN_ID);
			else if(kc.getId().equals(ERROR_ID))
				kc.setMappingKitEncId(ERROR_ID);
			else
				kc.setMappingKitEncId(getMappingKitEncId(kc));
		}
	}
	private void setKitEncList(Map<Integer, KitEncCandidate> candidateMap) {
		for (Integer sampleIdx : candidateMap.keySet()) {
			KitEncCandidate candidate = candidateMap.get(sampleIdx);;

			List<KitEnc> kitEncList = new ArrayList<KitEnc>();
			for (String kitEncId : candidate.getKitEncIdSet()) {
				if(kitEncId.equals(UNKNOWN_ID))
					kitEncList.add(buildKitEnc(UNKNOWN_ID));
				else if(kitEncId.equals(ERROR_ID))
					kitEncList.add(buildKitEnc(ERROR_ID));
				else
					kitEncList.add(kitEncDAO.findByPK(KitEnc.class, kitEncId));
			}
			candidate.setKitEncList(kitEncList);
		}
	}

	@Override
	@Transactional
	public void createKitAssay(Session session, String assayId, EAnalyzerType type,
			Map<Integer, KitEncCandidate> candidateMap) {
		// check KitEncCandidate kitId set size = 0 (若非0，則代表有多組kitId要選擇)
		for (Integer sampleIdx : candidateMap.keySet()) {
			KitEncCandidate candidate = candidateMap.get(sampleIdx);
			
			if (candidate.getMappingKitEncId() == null)
				throw new DexipherModelException(Reason.CREATE_KIT_ERROR, "One Assay Sample must select one kit enc or unknown.");
		}
		//檢查PC/NC數量不能大於1組
		for(KitEncAnalysis ka : analyzeKitAssay(session, candidateMap, type, false)) {
			if(ka.getPcCount() > 1 || ka.getNcCount() > 1)
				throw new DexipherModelException(Reason.CREATE_KIT_ERROR, "PC or NC well count more than one.");
		}		

		// 將KitEncCandidate歸類至candidateList
		List<KitEncCandidate> candidateList = new ArrayList<KitEncCandidate>();
		Set<Integer> attachSampleIdxSet = new HashSet<Integer>();
		
		for (Integer sampleIdx : candidateMap.keySet()) {
			KitEncCandidate candidate = candidateMap.get(sampleIdx);
			
			if(candidate.getMappingKitEncId().equals(UNKNOWN_ID) || candidate.getMappingKitEncId().equals(ERROR_ID)) {
				if (candidate.getWellType() == EAssayWellType.SAMPLE)
					attachSampleIdxSet.addAll(candidate.getSampleIdxSet());
				continue;
			}
			String kitId = candidate.getMappingKitEncId();
			boolean bExist = false;
			// check exist in candidateList
			for (KitEncCandidate kitEncCandidate : candidateList) {
				// exist
				if (kitEncCandidate.getMappingKitEncId().equals(kitId)) {
					bExist = true;
					kitEncCandidate.getSampleIdxSet().addAll(candidate.getSampleIdxSet());
					kitEncCandidate.getWellIdxSet().addAll(candidate.getWellIdxSet());
				}
			}
			// not exist in candidateList, create candidate
			if (!bExist) {
				candidateList.add(candidate);
			}
		}
		// 將所有candidateList 所有元素都加上attach
		for (KitEncCandidate kitEncCandidate : candidateList) {
			kitEncCandidate.getSampleIdxSet().addAll(attachSampleIdxSet);
		}
		
		logger.debug("candidateList : " + new Gson().toJson(candidateList));

		createKitAssay(session, assayId, type, candidateList);

		// set raw assay status to finish
		updateAssayStatus(session, assayId, EAssayStatus.FINISHED);
	}
	
	private void createKitAssay(Session session, String assayId, EAnalyzerType type,
			List<KitEncCandidate> candidateList) {
		Assay assay = findAssayResult(session, assayId, -1, 4);

		for (KitEncCandidate kitEncCandidate : candidateList) {
			Assay newAssay = new Assay();
			String newAssayId = UUID.randomUUID().toString();
			newAssay.setId(newAssayId);
			newAssay.setRawAssayId(assay.getRawAssayId());
			newAssay.setSn(findNextSN(assay.getRawAssayId()));
			newAssay.setAnalyzerType(type);
			newAssay.setAnalyzerID(kitEncCandidate.getMappingKitEncId());
			newAssay.setStatus(EAssayStatus.FINISHED);
			newAssay.setCreatorID(session.getAccount());
			newAssay.setCreatorName(session.getUserName());
			List<AssaySample> assaySampleList = new ArrayList<AssaySample>();
			newAssay.setAssaySamples(assaySampleList);

			int controIdx = 1;
			int sampleIdx = 1;
			int standardIdx = 1;
			int posCtrlIdx = 1;
			int negCtrlIdx = 1;
			int rawIdx = 1;
			Set<Integer> sampleIdxSet = kitEncCandidate.getSampleIdxSet();

			for (int i = 0; i < assay.getAssaySamples().size(); i++) {
				if (sampleIdxSet.contains(i)) {
					AssaySample assaySample = (AssaySample) ValueObject.deepClone(assay.getAssaySamples().get(i));
					assaySample.setId(UUID.randomUUID().toString());
					assaySample.setAssayId(newAssayId);

					if (assaySample.getWellType() == EAssayWellType.CONTROL) {
						assaySample.setWellSN(controIdx++);
					} else if (assaySample.getWellType() == EAssayWellType.SAMPLE) {
						assaySample.setWellSN(sampleIdx++);
					} else if (assaySample.getWellType() == EAssayWellType.STANDARD) {
						assaySample.setWellSN(standardIdx++);
					} else if (assaySample.getWellType() == EAssayWellType.POS_CTRL) {
						assaySample.setWellSN(posCtrlIdx++);
					} else if (assaySample.getWellType() == EAssayWellType.NEG_CTRL) {
						assaySample.setWellSN(negCtrlIdx++);
					} else if (assaySample.getWellType() == EAssayWellType.RAW) {
						assaySample.setWellSN(rawIdx++);
					}
					for (AssayWell assayWell : assaySample.getAssayWells()) {
						assayWell.setId(UUID.randomUUID().toString());
						assayWell.setAssayId(newAssayId);
					}
					assaySampleList.add(assaySample);
				}
			}			
			logger.info("createAssay : {}", new Gson().toJson(newAssay));
			assayModel.createAssay2(session, newAssay);
		}
	}

	private Map<String, Set<String>> findKitEncComparisonMap(ERecognitionVersion version) {
		SQLWhere where = new SQLWhere();
		where.and("version=?", version.getSN());
		List<KitEnc> kitEncs = kitEncDAO.findByFilter(KitEnc.class, where);
		Map<String, Set<String>> comparisonMap = new HashMap<String, Set<String>>();
		for (KitEnc kitEnc : kitEncs) {
			Set<String> set = new HashSet<String>();
			set.add(String.valueOf(kitEnc.getKitId()));
			set.add(String.valueOf(kitEnc.getLotId1()));
			set.add(String.valueOf(kitEnc.getLotId2()));
			comparisonMap.put(kitEnc.getId(), set);
		}
		return comparisonMap;
	}

	@Override
	@AuthorityObjectQuery(type = "Assay")
	public Assay findAssayByID(Session session, String assayID) {
		Assay assay = assayDAO.findByPK(Assay.class, assayID);
		if (assay == null)
			throw new DexipherModelException(Reason.ASSAY_NOT_FOUND, assayID);

		SQLWhere where = new SQLWhere();
		where.and("assay_id=?", assayID);
		List<AssaySample> assaySamples = assaySampleDAO.findByFilter(AssaySample.class, where, "well_type, well_sn");
		List<AssayWell> assayWells = assayWellDAO.findByFilter(AssayWell.class, where, "well_idx");

		where = new SQLWhere();
		where.and("raw_assay_id=?", assay.getRawAssayId());
		List<RawAssayWell> rawAssayWells = rawAssayWellDAO.findByFilter(RawAssayWell.class, where);
		assay.setAssaySamples(assaySamples);
		RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, assay.getRawAssayId());
		assay.setRawAssay(rawAssay);

		{
			Map<String, AssaySample> map = new HashMap<String, AssaySample>();
			for (AssaySample assaySample : assaySamples) {
				map.put(assaySample.getId(), assaySample);
			}
			Map<Integer, RawAssayWell> map2 = new HashMap<Integer, RawAssayWell>();
			for (RawAssayWell rawAssayWell : rawAssayWells) {
				map2.put(rawAssayWell.getWellIdx(), rawAssayWell);
			}
			for (AssayWell assayWell : assayWells) {
				AssaySample assaySample = map.get(assayWell.getAssaySampleId());
				assaySample.getAssayWells().add(assayWell);
				RawAssayWell rawAssayWell = map2.get(assayWell.getWellIdx());
				assayWell.setStatus(rawAssayWell.getStatus());
				assayWell.setDescription(rawAssayWell.getDescription());
				assayWell.setVersion(rawAssayWell.getVersion());
			}
		}
		return assay;
	}

	@Override
	@AuthorityObjectQuery(type = "Assay")
	public Assay findAssayResult(Session session, String assayId, int radius, int validBeadCount) {
		Assay assay = findAssayByID(session, assayId);
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id=?", assay.getRawAssayId());
		if (radius >= 0)
			where.and("distance<=?", radius);
		// List<Bead> beads = beadDAO.findByFilter(Bead.class, where);
		List<Bead> beads = new LinkedList<Bead>();
		try {
			Connection connection = jdbcTemplate.getDataSource().getConnection();
			PreparedStatement ps = connection.prepareStatement("select raw_assay_id, well_idx, frame_idx,"
					+ " bead_idx, bead_code, x, y, fl1, fl2, front, distance, version FROM bead WHERE raw_assay_id = ?");
			ps.setString(1, assay.getRawAssayId());
			ResultSet rst = ps.executeQuery();
			while (rst.next()) {
				Bead bead = new Bead();
				bead.setRawAssayId(rst.getString(1));
				bead.setWellIdx(rst.getInt(2));
				bead.setFrameIdx(rst.getInt(3));
				bead.setBeadIdx(rst.getInt(4));
				bead.setBeadCode(rst.getString(5));
				bead.setX(rst.getInt(6));
				bead.setY(rst.getInt(7));
				bead.setFl1(rst.getInt(8));
				bead.setFl2(rst.getInt(9));
				bead.setFront(rst.getBoolean(10));
				bead.setDistance(rst.getInt(11));
				bead.setVersion(ERecognitionVersion.parse(rst.getInt(12)));
				beads.add(bead);
			}
			ps.close();
			connection.close();
		} catch (SQLException e) {
			logger.error(logger.getName(), e);
		}

		if (beads == null || beads.size() == 0)
			return assay;

		Map<Integer, Map<String, List<Bead>>> map = new HashMap<Integer, Map<String, List<Bead>>>();
		for (Bead bead : beads) {
			Map<String, List<Bead>> beadMaps = map.get(bead.getWellIdx());
			if (beadMaps == null) {
				beadMaps = new HashMap<String, List<Bead>>();
				map.put(bead.getWellIdx(), beadMaps);
			}
			List<Bead> beadLists = beadMaps.get(bead.getBeadCode());
			if (beadLists == null) {
				beadLists = new ArrayList<Bead>();
				beadMaps.put(bead.getBeadCode(), beadLists);
			}
			beadLists.add(bead);
		}

		if (validBeadCount > 0) {
			for (int wellIdx : map.keySet()) {
				Map<String, List<Bead>> wellBeadMap = map.get(wellIdx);
				Iterator<String> it = wellBeadMap.keySet().iterator();
				// Iterate over all the elements
				while (it.hasNext()) {
					String beadCode = it.next();
					// Check bead count
					if (wellBeadMap.get(beadCode).size() < validBeadCount) {
						it.remove();
					}
				}
			}
		}

		for (AssaySample assaySample : assay.getAssaySamples()) {
			for (AssayWell assayWell : assaySample.getAssayWells()) {
				assayWell.setBeads(map.get(assayWell.getWellIdx()));
				where = new SQLWhere();
				where.and("raw_assay_id=?", assay.getRawAssayId());
				where.and("well_idx=?", assayWell.getWellIdx());
				List<RawAssayWell> rawAssayWells = rawAssayWellDAO.findByFilter(RawAssayWell.class, where);
				RawAssayWell rawAssayWell = rawAssayWells.get(0);
				assayWell.setVersion(rawAssayWell.getVersion());
			}
		}
		return assay;
	}

	@Override
	public Collection<String> findExistingCategories(Session session) {
		String sql = "SELECT DISTINCT category FROM raw_assay";
		return jdbcTemplate.queryForList(sql, String.class);
	}

	@Override
	@AuthorityObjectQuery(type = "Assay", identifier = "getAssayID")
	public List<AssayAbstract> findAssayAbstract(Session session, String assayName, LocalDate begin, LocalDate end,
			EAnalyzerType type, String account, String dataGroup, String keyword, String assayId) {
		String sql = "SELECT  distinct ra.id as raw_assay_id " + "		,ra.assay_name "
				+ "		,a.created_ts as assay_created_ts " + "		,a.id as assay_id " + "		,a.sn as assay_sn "
				+ "		,a.analyzer_type " + "		,p.id as protocol_id " + "		,p.protocol_type "
				+ "		,p.protocol_name " + "		,ke.id as kit_id " + "		,ke.kit_name " + "		,d.account "
				+ "		,d.group_name " + "		,a.status " + "FROM raw_assay as ra " + "	LEFT JOIN assay as a "
				+ "		ON ra.id = a.raw_assay_id " + "	LEFT JOIN data_object as d " + "		ON a.id = d.id "
				+ "	LEFT JOIN protocol as p " + "		ON a.analyzer_id = p.id " + "	LEFT JOIN kit_enc as ke "
				+ "		ON a.analyzer_id = ke.id " + "	LEFT JOIN assay_sample as asp "
				+ "	    ON a.id = asp.assay_id ";
		SQLWhere where = new SQLWhere(SQLWhere.NullMode.IGNORE);
		where.and("ra.assay_name like ? ", ((assayName == null) ? null : "%" + assayName + "%"));
		LocalDateTime bt = null;
		if (begin != null) {
			bt = LocalDateTime.of(begin.getYear(), begin.getMonthValue(), begin.getDayOfMonth(), 0, 0, 0);
		}
		LocalDateTime et = null;
		if (end != null) {
			et = LocalDateTime.of(end.getYear(), end.getMonthValue(), end.getDayOfMonth(), 23, 59, 59);
		}
		where.and("a.created_ts >= ? ", ObjectConverter.convert(bt, java.sql.Timestamp.class));
		where.and("a.created_ts <= ? ", ObjectConverter.convert(et, java.sql.Timestamp.class));
		where.and("a.analyzer_type = ? ", ((type == null) ? null : type.getSN()));
		where.and("d.account = ? ", account);
		where.and("d.group_name = ? ", dataGroup);
		where.and("a.id = ? ", assayId);
		where.andGroup().or("asp.patient_name like ? ", keyword == null ? null : "%" + keyword + "%")
				.or("asp.specimen_id like ? ", keyword == null ? null : "%" + keyword + "%")
				.or("asp.sample_desc like ? ", keyword == null ? null : "%" + keyword + "%")
				.endGroup();
		sql += where.toSQL() + " ORDER BY ra.id, a.sn, a.analyzer_type, p.id, ke.id ";

		List<AssayAbstract> list = jdbcTemplate.query(sql, where.getValues(), new RowMapper<AssayAbstract>() {

			@Override
			public AssayAbstract mapRow(ResultSet rs, int arg1) throws SQLException {
				AssayAbstract as = new AssayAbstract();
				as.setRawAssayID(rs.getString(1));
				as.setAssayName(rs.getString(2));
				as.setCreatedTS(rs.getString(3));
				as.setAssayID(rs.getString(4));
				as.setAssaySN(rs.getInt(5));
				as.setAnalyzerType(EAnalyzerType.parse(rs.getInt(6)));
				as.setProtocolID(rs.getString(7));
				as.setProtocolType(EProtocolType.parse(rs.getInt(8)));
				as.setProtocolName(rs.getString(9));
				as.setKitID(rs.getString(10));
				as.setKitName(rs.getString(11));
				as.setOwner(rs.getString(12));
				as.setDataGroup(rs.getString(13));
				as.setStatus(EAssayStatus.parse(rs.getInt(14)));
				as.setWritable(accountModel.hasWritePermission(session, as.getAssayID()));
				as.setSampleNumber(findAssayByID(session, as.getAssayID()).getAssaySamples().size());
				return as;
			}

		});
		if(list == null)
			list = new ArrayList<AssayAbstract>();
		return list;
	}

	@AuthorityObjectExecute(type = "Assay", action = EAction.UPDATE)
	@Override
	@Transactional
	public void updateAssayStatus(Session session, String assayId, EAssayStatus status) {
		Assay assay = findAssayByID(session, assayId);
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id=?", assay.getRawAssayId());
		List<String> assayIds = assayDAO.findIDsByFilter(where);
		for (String id : assayIds) {
			Assay foundAssay = findAssayByID(session, id);

			// [#379] check specimen id empty when analyzer type is KIT.
			if (status == EAssayStatus.FINISHED && (foundAssay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_KIT
					|| foundAssay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_KIT)) {
				for (AssaySample sample : foundAssay.getAssaySamples()) {
					if (sample.getWellType() == EAssayWellType.SAMPLE
							&& (sample.getSpecimenId() == null || sample.getSpecimenId().equals(""))) {
						throw new DexipherModelException(Reason.SPECIMEN_ID_EMPTY);
					}
				}
			}

			foundAssay.setStatus(status);
			assayDAO.update(foundAssay);
		}

		// *********log*********
		RawAssay rawAssay = assay.getRawAssay();
		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session, rawAssay.getInstrumentSN(), EAction.UPDATE, Assay.class, assayId, "assay",
		//		"name:" + rawAssay.getAssayName() + ", status:" + status.toString() + ", analyzerType:"
		//				+ assay.getAnalyzerType().toString());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update assay(name:{1},status:{2},analyzerType:{3})"
		String note = String.format("@@auditlog.update_assay,%s,%s,%s,%s", session.getAccount(),
				rawAssay.getAssayName(),
				status.toString(),
				assay.getAnalyzerType().toString());				
		logModel.create(session, rawAssay.getInstrumentSN(), EAction.UPDATE, Assay.class, assayId, "assay", note);

	}

	@AuthorityObjectExecute(type = "Assay", action = EAction.UPDATE)
	@Override
	@Transactional
	public void updateAssaySample(Session session, String assayId, AssaySample assaySample) {
		Assay assay = assayDAO.findByPK(Assay.class, assaySample.getAssayId());
		if (assay.getStatus() == EAssayStatus.FINISHED)
			throw new DexipherModelException(Reason.UPDATE_SAMPLE_ERROR, "Update fail when assay status is FINISHED !");

		// AssaySample assaySample = assaySampleDAO.findByPK(AssaySample.class,
		// sampleId);

		String sql = "UPDATE assay_sample "+ 
				"SET assay_sample.sample_desc = ?,assay_sample.patient_name = ?,assay_sample.patient_DOB = ?," + 
				"assay_sample.cancer_type = ?, assay_sample.specimen_id = ?, assay_sample.dilution = ? " + 
				"WHERE assay_sample.id IN " + 
				"(SELECT distinct asp.id FROM assay_sample as asp "+
				"  inner join assay as a on asp.assay_id = a.id "+
				"  inner join assay_well as aw on asp.id = aw.assay_sample_id  "+
				"  WHERE a.raw_assay_id = ? "+
				"  and aw.well_idx in "+
				" (SELECT aw.well_idx FROM assay_well as aw WHERE aw.assay_sample_id = ?))";

		jdbcTemplate.update(sql, assaySample.getSampleDesc(), assaySample.getPatientName(), assaySample.getPatientDOB(),
				assaySample.getCancerType(), assaySample.getSpecimenId(), assaySample.getDilution(),
				assay.getRawAssayId(), assaySample.getId());
	}

	private List<Assay> getAssayList(Session session, String... ids) {
		List<Assay> assays = new ArrayList<Assay>();
		boolean bRawAssay = false;
		for (String id : ids) {
			Assay a = findAssayByID(session, id);
			if (a.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
				bRawAssay = true;
				assays.add(findAssayResult(session, id, -1, 0));
			} else
				assays.add(a);
		}
		if (bRawAssay)
			return assays;
		else
			return null;
	}

	@Override
	// @Transactional
	public String importAssayData(Session session, InputStream inputStream) {
		ServerSettings instance = accountModel.getServerSettings(session);
		String importPath = instance.getTempLocation() + File.separator + "import" + File.separator;
		String rawAssayId = null;
		Gson gson = new Gson();

		// delete folder before export
		if (new File(importPath).exists()) {
			try {
				FileUtils.deleteDirectory(new File(importPath));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		// create import folder
		File file = new File(importPath);
		file.mkdirs();

		// save inputStream to file
		try {
			byte[] buffer;
			buffer = new byte[inputStream.available()];
			inputStream.read(buffer);
			File zipFile = new File(importPath + "assay.zip");
			OutputStream outStream = new FileOutputStream(zipFile);
			outStream.write(buffer);
			outStream.close();
		} catch (IOException e1) {
			e1.printStackTrace();
		}

		// unzip file
		try {
			ZipModel.unZip(importPath + "assay.zip", importPath, ZipModel.PASSWORD);
		} catch (ZipException e1) {
			e1.printStackTrace();
		}

		// read data from file
		String[] fileNameAry = { "assay.json", "protocol.json", "panel.json", "piMask.json", "kitEnc.json" };
		for (String fileName : fileNameAry) {
			if (!new File(importPath + fileName).exists()) {
				throw new DexipherModelException(Reason.FILE_NOT_FOUND, fileName);
			}
		}
		try {
			// read protocol & panel & piMask & kitEnc
			String protocolStr = readFile(importPath + "protocol.json");
			String panelStr = readFile(importPath + "panel.json");
			String piMaskStr = readFile(importPath + "piMask.json");
			String kitEncStr = readFile(importPath + "kitEnc.json");

			// create piMask
			List<PiMask> piMaskList = gson.fromJson(piMaskStr, new TypeToken<List<PiMask>>() {
			}.getType());
			
			//fix #574 - YG02與YQ05 bead code衝突，移除YG02參考
			//Ignore PiMask
			List<String> ignorePiMaskList = Arrays.asList(PiMaskModel.ignorePiMask);
			for (PiMask piMask : piMaskList) {
				if(!ignorePiMaskList.contains(piMask.getId()))
					piMaskModel.create(session, piMask);
			}
			// create panel
			try {
				List<Panel> panels = gson.fromJson(panelStr, new TypeToken<List<Panel>>() {
				}.getType());
				for (Panel panel : panels) {
					if (panelModel.existsByName(session, panel.getPanelName()))
						panel.setPanelName(panel.getPanelName() + "_"
								+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

					panelModel.create(session, panel);
				}
			} catch (DuplicateKeyException | DuplicateException e) {
				logger.debug("panel has already existed.");
			}
			// create protocol
			try {
				List<Protocol> protocols = gson.fromJson(protocolStr, new TypeToken<List<Protocol>>() {
				}.getType());
				for (Protocol protocol : protocols) {
					if (protocolModel.existsByName(session, protocol.getProtocolName()))
						protocol.setProtocolName(protocol.getProtocolName() + "_"
								+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
					protocolModel.create(session, protocol);
				}
			} catch (DuplicateKeyException | DuplicateException e) {
				logger.debug("protocol has already existed.");
			}
			// create kitEnc
			List<KitEnc> kitEncs = gson.fromJson(kitEncStr, new TypeToken<List<KitEnc>>() {
			}.getType());
			
			for (KitEnc kitEnc : kitEncs) {
				//#564 fix import assay
				try {
					//create kitEnc to DB
					kitEncModel.create(session, kitEnc);	
					//upload kitEnc file
					File encFile = new File(importPath + kitEnc.getId() + ".enc");
					kitEncModel.uploadKitEnc(session, kitEnc.getId(), new FileInputStream(encFile));
				}catch(DuplicateKeyException | DuplicateException e) {
					logger.debug("kitEnc has already existed.");
				}catch(FileNotFoundException e) {
					throw new DexipherModelException(Reason.FILE_NOT_FOUND, e.getMessage());
				}
			}
			// read assay
			String assayStr = readFile(importPath + "assay.json");
			List<Assay> assayList = gson.fromJson(assayStr, new TypeToken<List<Assay>>() {
			}.getType());

			for (Assay assay : assayList) { // create assay0 first
				if (assay.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
					rawAssayId = assay.getRawAssayId();
					RawAssay rawAssay = assay.getRawAssay();
					if (rawAssayModel.existsByName(session, rawAssay.getAssayName()))
						rawAssay.setAssayName(rawAssay.getAssayName() + "_"
								+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

					// try catch DuplicateKeyException
					try {
						assayModel2.createAssay(session, assay);
						for (AssaySample assaySample : assay.getAssaySamples()) {
							for (AssayWell assayWell : assaySample.getAssayWells()) {
								List<Bead> beads = new ArrayList<Bead>();
								if (assayWell.getBeads() != null) {
									Map<String, List<Bead>> map = assayWell.getBeads();
									for (String key : map.keySet()) {
										List<Bead> beadList = map.get(key);
										for (Bead bead : beadList)
											beads.add(bead);
									}
								}
								assayModel2.updateAssayWell(session, assay.getId(), assayWell.getWellIdx(),
										assayWell.getDescription(), beads, assayWell.getStatus(),
										assayWell.getVersion());
							}
						}
						assayModel2.updateAssayStatus(session, assay.getId(), EAssayStatus.FINISHED);
					} catch (DuplicateKeyException | DuplicateException e) {
						logger.debug("Assay with RAW_ASSAY analyzerType has already existed.");
					}

				}
			}
			for (Assay assay : assayList) {
				if (assay.getAnalyzerType() != EAnalyzerType.RAW_ASSAY) {
					// try catch DuplicateKeyException
					try {
						if (assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_KIT
								|| assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_KIT) {
							// kitEnc not found, import kitEnc already existed. Replace analyzerId.
							if (kitEncModel.findByID(session, assay.getAnalyzerID()) == null) {

								for (KitEnc kitEnc : kitEncs) {
									if (kitEnc.getId().equals(assay.getAnalyzerID())) {
										SQLWhere where = new SQLWhere();
										where.and("kit_id=?", kitEnc.getKitId());
										where.and("lot_number=?", kitEnc.getLotNumber());
										where.and("lot_id1=?", kitEnc.getLotId1());
										where.and("lot_id2=?", kitEnc.getLotId2());
										List<String> ids = kitEncDAO.findIDsByFilter(where);
										assay.setAnalyzerID(ids.get(0));
										logger.debug(
												"Assay replace analyzerId " + kitEnc.getId() + " -> " + ids.get(0));
									}
								}

							}
						}
						assayModel2.createAssay(session, assay);
						assayModel2.updateAssayStatus(session, assay.getId(), EAssayStatus.FINISHED);
					} catch (DuplicateKeyException | DuplicateException e) {
						logger.debug("Assay has already existed.");
					}

				}
			}
		} catch (IOException e) {
			throw new DexipherModelException(Reason.FILE_NOT_FOUND, e.getMessage());
		}
		// *********log*********
		RawAssay rawAssay = rawAssayModel.findRawAssayById(session, rawAssayId);
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id = ?", rawAssayId);
		where.and("sn = ?", 0);
		List<String> ids = assayDAO.findIDsByFilter(where);
		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session, rawAssay.getInstrumentSN(), EAction.IMPORT, Assay.class, ids.get(0), "assay",
		//		rawAssay.getAssayName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} import assay({1})"
		String note = String.format("@@auditlog.import_assay,%s,%s", session.getAccount(),rawAssay.getAssayName());				
		logModel.create(session, rawAssay.getInstrumentSN(), EAction.IMPORT, Assay.class, ids.get(0), "assay",note);
		
		return rawAssayId;
	}

	private void writeFile(String fileName, String jsonStr) throws IOException {
		File targetFile = new File(fileName);

		if (targetFile.exists())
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
	public InputStream exportAssayData(Session session, String... assayIds) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		String exportPath = instance.getTemp_location() + File.separator + "export" + File.separator;
		File exportFolder = new File(exportPath);
		Gson gson = new Gson();
		// delete export folder
		if (exportFolder.exists()) {
			try {
				FileUtils.deleteDirectory(exportFolder);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		// create export folder
		exportFolder.mkdirs();

		// Get object
		List<Assay> assays = getAssayList(session, assayIds);
		if (assays == null) {
			throw new DexipherModelException(Reason.EXPORT_ASSAY_ERROR, "Assays must contain rawData.");
		}
		List<Protocol> protocols = new ArrayList<Protocol>();
		List<Panel> panels = new ArrayList<Panel>();
		List<PiMask> piMaskList = piMaskModel.findAll(session);
		List<KitEnc> kitEncs = new ArrayList<KitEnc>();

		for (Assay assay : assays) {
			if (assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_PROTOCOL
					|| assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_PROTOCOL) {
				// Get protocol & panel & piMask
				Protocol protocol = protocolModel.findByID(session, assay.getAnalyzerID());
				Panel panel = panelModel.findByID(session, protocol.getPanelId());

				protocols.add(protocol);
				panels.add(panel);
			} else if (assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_KIT
					|| assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_KIT) {
				// Get kitEnc
				KitEnc kitEnc = kitEncModel.findByID(session, assay.getAnalyzerID());
				kitEncs.add(kitEnc);

				// download kitEnc file
				InputStream is = null;
				try {
					is = kitEncModel.downloadKitEnc(session, kitEnc.getId());
					File file = new File(exportPath + kitEnc.getId() + ".enc");
					FileOutputStream fileOutputStream = new FileOutputStream(file);
					byte[] buffer = new byte[1024];
					int idx = 0;
					while ((idx = is.read(buffer)) != -1) {
						fileOutputStream.write(buffer, 0, idx);
					}
					is.close();
					fileOutputStream.close();
				} catch (IOException e) {
					throw new DexipherModelException(Reason.FILE_NOT_FOUND, kitEnc.getId() + ".enc");
				}
			}
		}
		// write object to file
		try {
			writeFile(exportPath + "assay.json", gson.toJson(assays));
			writeFile(exportPath + "protocol.json", gson.toJson(protocols));
			writeFile(exportPath + "panel.json", gson.toJson(panels));
			writeFile(exportPath + "piMask.json", gson.toJson(piMaskList));
			writeFile(exportPath + "kitEnc.json", gson.toJson(kitEncs));
		} catch (IOException e) {
			e.printStackTrace();
		}

		// compression file

		String zipFileName = exportPath + "assay.zip";
		try {
			ZipModel.zip(exportPath, zipFileName, ZipModel.PASSWORD);
		} catch (ZipException e) {
			e.printStackTrace();
		}
		// convert file to inpurStream
		InputStream is = null;
		try {
			File zipFile = new File(zipFileName);
			is = new FileInputStream(zipFile);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}

		// *********log*********
		RawAssay rawAssay = assays.get(0).getRawAssay();
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id = ?", rawAssay.getId());
		where.and("sn = ?", 0);
		List<String> ids = assayDAO.findIDsByFilter(where);
		
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session, rawAssay.getInstrumentSN(), EAction.EXPORT, Assay.class, ids.get(0), "assay",
		//		rawAssay.getAssayName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} export assay({1})"
		String note = String.format("@@auditlog.export_assay,%s,%s", session.getAccount(),rawAssay.getAssayName());		
		logModel.create(session, rawAssay.getInstrumentSN(), EAction.EXPORT, Assay.class, ids.get(0), "assay",note);
		
		return is;
	}

	@Override
	public InputStream exportAssayImage(Session session, String rawAssayId, int wellIdx) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		String wellStr = null;
		if (wellIdx < 10)
			wellStr = "00" + wellIdx;
		else if (wellIdx < 100)
			wellStr = "0" + wellIdx;

		String exportPath = instance.getFrame_location() + File.separator + rawAssayId + File.separator + "JPEG_80"
				+ File.separator + wellStr;
		String tmpFile = instance.getTemp_location() + File.separator + "export" + File.separator + "image"
				+ File.separator + wellStr + ".zip";

		if (!new File(exportPath).exists())
			return null;

		// delete folder before export
		if (new File(tmpFile).exists()) {
			try {
				FileUtils.deleteDirectory(new File(tmpFile));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		// compression file
		try {
			ZipModel.zip(exportPath, tmpFile, ZipModel.PASSWORD);
		} catch (ZipException e) {
			e.printStackTrace();
		}

		// convert file to inpurStream
		InputStream is = null;
		try {
			is = new FileInputStream(new File(tmpFile));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return is;
	}

	@Override
	public void importAssayImage(Session session, InputStream inputStream, String rawAssayId, int wellIdx) {
		String wellStr = null;
		if (wellIdx < 10)
			wellStr = "00" + wellIdx;
		else if (wellIdx < 100)
			wellStr = "0" + wellIdx;

		String importPath = accountModel.getServerSettings(session).getFrameLocation() + File.separator + rawAssayId
				+ File.separator + "JPEG_80" + File.separator + wellStr + File.separator;

		String zipPath = importPath + "tmp.zip";
		File zipFile = new File(zipPath);

		// create import folder
		File file = new File(importPath);
		if (!file.exists())
			file.mkdirs();

		// save inputStream to file
		try {
			byte[] buffer;
			buffer = new byte[inputStream.available()];
			inputStream.read(buffer);
			OutputStream outStream = new FileOutputStream(zipFile);
			outStream.write(buffer);
			outStream.close();
		} catch (IOException e1) {
			e1.printStackTrace();
		}

		// unzip file
		try {
			ZipModel.unZip(zipPath, importPath, ZipModel.PASSWORD);
		} catch (ZipException e1) {
			e1.printStackTrace();
		}
		// delete zip
		if (new File(zipPath).exists()) {
			new File(zipPath).delete();
		}

	}

	@Override
	public Set<String> findAllCancerTypes(Session session) {
		if (cancerType.size() == 0) {
			cancerType.add("Bladder");
			cancerType.add("Bone");
			cancerType.add("Breast");
			cancerType.add("Central nervous system");
			cancerType.add("Colorectal");
			cancerType.add("Esophageal");
			cancerType.add("Gastric");
			cancerType.add("Head and neck");
			cancerType.add("Hepatobiliary");
			cancerType.add("Kidney");
			cancerType.add("Leukemia");
			cancerType.add("Lymphoma");
			cancerType.add("Melanoma");
			cancerType.add("Neuroendocrine");
			cancerType.add("Lung");
			cancerType.add("Ovarian");
			cancerType.add("Pancreatic");
			cancerType.add("Prostate");
			cancerType.add("Soft tissue sarcoma/GIST");
			cancerType.add("Thymic");
			cancerType.add("Thyroid");
			cancerType.add("Unknown");
		}

		String sql = "SELECT DISTINCT cancer_type FROM assay_sample where cancer_type != 'NULL' AND cancer_type != '' ";
		List<String> list = jdbcTemplate.queryForList(sql, String.class);

		for (String type : list) {
			cancerType.add(type);
		}

		final TreeSet ts = new TreeSet(cancerType);
		ts.comparator();
		return ts;
	}

	// 定期檢查狀態為finished之assay是否過舊，執行備份作業，並且刪除assay相關資料
	@Scheduled(fixedRate = 86400000) // check assay backup per day
	public void checkAssayBackup() {
		logger.debug("[Schedule] checkAssayBackup");
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();

		LocalDateTime backupTime = LocalDateTime.now().plusDays(-instance.getAssay_backup_days());
		String sql = "(SELECT DISTINCT raw.raw_assay_id from raw_assay_well as raw " + "INNER JOIN " + " "
				+ "(SELECT raw.raw_assay_id,MAX(raw.updated_ts)AS max_time	 " + "  FROM raw_assay_well as raw "
				+ "  INNER JOIN assay as a ON raw.raw_assay_id=a.raw_assay_id "
				+ "  INNER JOIN raw_assay as ra on raw.raw_assay_id = ra.id "
				+ "  WHERE raw.status != ? and a.status = ? " + "  GROUP BY raw.raw_assay_id) update_table " + " "
				+ " ON raw.raw_assay_id = update_table.raw_assay_id " + " WHERE update_table.max_time <= ?)";
		// 找出較舊之rawAssay id，進行備份(比對rawAssayWell最後一筆上傳時間是否過舊)
		List<String> ids = jdbcTemplate.queryForList(sql, String.class, EAssayWellStatus.PREPARE.getSN(),
				EAssayStatus.FINISHED.getSN(), backupTime);

		if (ids.size() > 0) {
			logger.info("Backup rawAssayId : " + new Gson().toJson(ids));
			Session session = accountModel.createSession(AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,
					ELicense.RUO, null);

			// *********log*********
			for (String id : ids) {
				RawAssay rawAssay = rawAssayModel.findRawAssayById(session, id);
				SQLWhere where = new SQLWhere();
				where.and("raw_assay_id = ?", id);
				where.and("sn = ?", 0);
				List<String> assayIds = assayDAO.findIDsByFilter(where);
				
				//#606 - Log訊息及Report支援多國語系
				//logModel.create(session, rawAssay.getInstrumentSN(), EAction.BACKUP, Assay.class, assayIds.get(0),
				//		"assay", rawAssay.getAssayName());
				
				//#606 - Log訊息及Report支援多國語系
				String note = String.format("@@auditlog.assay_backup,%s,%s", session.getAccount(), rawAssay.getAssayName());				
				logModel.create(session, rawAssay.getInstrumentSN(), EAction.BACKUP, Assay.class, assayIds.get(0),
						"assay", note);
			}

			// export assay and remove assay....
			try {
				for (String id : ids) {
					exportBackupAssay(session, instance.getBackup_location(), id);
					removeAssay(session, id);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			accountModel.releaseSession(session);
		}
	}

	private void exportBackupAssay(Session session, String folderName, String rawAssayId) throws Exception {
		String exportPath = folderName + File.separator + UUID.randomUUID().toString();
		File exportFolder = new File(exportPath);
		try {
			// create export folder
			exportFolder.mkdirs();

			// get raw assay object
			RawAssay rawAssay = rawAssayDAO.findByPK(RawAssay.class, rawAssayId);
			// get assay id with the same raw_assay_id
			SQLWhere where = new SQLWhere();
			where.and("raw_assay_id = ?", rawAssayId);
			List<String> ids = assayDAO.findIDsByFilter(where);
			String[] assayIds = new String[ids.size()];
			assayIds = ids.toArray(assayIds);

			// Get data
			InputStream is = exportAssayData(session, assayIds);
			File file = new File(exportFolder.getCanonicalPath() + File.separator + "data.zip");

			writeFile(is, file);
			is.close();

			// Get image
			where = new SQLWhere();
			where.and("raw_assay_id = ? ", rawAssayId);
			List<RawAssayWell> list = rawAssayWellDAO.findByFilter(RawAssayWell.class, where);
			for (RawAssayWell well : list) {
				String wellStr = null;
				int idx = well.getWellIdx();
				if (idx < 10)
					wellStr = "00" + idx;
				else if (idx < 100)
					wellStr = "0" + idx;

				file = new File(exportFolder.getCanonicalPath() + File.separator + wellStr + ".zip");
				is = exportAssayImage(session, rawAssayId, well.getWellIdx());
				if (is != null) {
					writeFile(is, file);
					is.close();
				}
			}
			// compression file

			LocalDateTime now = LocalDateTime.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			String formatDateTime = now.format(formatter);
			String assayName = rawAssay.getAssayName();
			String zipName = folderName + File.separator + assayName + "_" + formatDateTime + ".zip";
			ZipModel.zip(exportPath, zipName, ZipModel.PASSWORD);
			// delete export folder
			deleteFolder(exportPath);

		} catch (Exception e) {
			// delete import folder when exception happen
			deleteFolder(exportPath);
			throw e;
		}
	}

	public void removeAssay(Session session, String rawAssayId) {
		tirc.ma.dexipher_config.ServerSettings instance = tirc.ma.dexipher_config.ServerSettings.getInstance();
		// delete data
		deleteAssayByRawAssayId(session, rawAssayId);
		// delete image
		deleteFolder(instance.getFrame_location() + File.separator + rawAssayId);

	}

	private void writeFile(InputStream is, File file) throws IOException {
		OutputStream outStream = new FileOutputStream(file);
		byte[] buffer = new byte[is.available()];
		is.read(buffer);
		outStream.write(buffer);
		outStream.close();
	}

	private void deleteFolder(String path) {
		if (new File(path).exists()) {
			try {
				FileUtils.deleteDirectory(new File(path));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	/** Not support for model version **/
	@Override
	public void exportAssay(Session session, boolean bExportImage, String folderName, String... ids) {

	}

	@Override
	public void importAssay(Session session, String fileName) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public TransferProcess getTransferProcess() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void abortProcess() {
		// TODO Auto-generated method stub

	}
}
