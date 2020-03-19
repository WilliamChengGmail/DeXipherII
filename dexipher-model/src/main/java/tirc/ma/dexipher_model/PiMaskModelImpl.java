package tirc.ma.dexipher_model;

import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.tool.rdbasst.GenericsDAO;

public class PiMaskModelImpl implements PiMaskModel {
	@Autowired private GenericsDAO piMaskDAO ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private LogModel logModel;
	
	@PostConstruct
	@Transactional
	public void init() throws Exception {
		//fix #574 - YG02與YQ05 bead code衝突，移除YG02參考
		//Delete PiMask with ignore PiMask array
		List<String> ignoreList = Arrays.asList(PiMaskModel.ignorePiMask);		
		for(PiMask piMask : piMaskDAO.findAll(PiMask.class)) {
			if(ignoreList.contains(piMask.getId()))
				piMaskDAO.deleteByPK(piMask.getId());
		}
	}
	
	
	@Override
	public void create( Session session, PiMask piMask ) {
		try {
			piMaskDAO.create( piMask );
		} catch (org.springframework.dao.DuplicateKeyException ex) {}
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,PiMask.class,piMask.getId(),"piMask",
		//		"piCode:"+piMask.getId()+", beadCode:"+piMask.getBeadCode());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create πCode(πCode:{1}, beadCode:{2})"
		String note = String.format("@@auditlog.create_picode,%s,%s,%s", session.getAccount(),piMask.getId(),piMask.getBeadCode());						
		logModel.create(session,null,EAction.CREATE,PiMask.class,piMask.getId(),"piMask",note);
		
	}

	@Override
	public List<PiMask> findAll( Session session ) {
		return piMaskDAO.findAll( PiMask.class ) ;
	}

	@Override
	public void update(Session session, PiMask piMask) {
		piMaskDAO.update(piMask);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,PiMask.class,piMask.getId(),"piMask",
		//		"piCode:"+piMask.getId()+", beadCode:"+piMask.getBeadCode());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update πCode(πCode:{1}, beadCode:{2})"
		String note = String.format("@@auditlog.update_picode,%s,%s,%s", session.getAccount(),piMask.getId(),piMask.getBeadCode());						
		logModel.create(session,null,EAction.UPDATE,PiMask.class,piMask.getId(),"piMask", note);
		
	}
}
