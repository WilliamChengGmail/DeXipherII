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
		logModel.create(session,null,EAction.CREATE,PiMask.class,piMask.getId(),"piMask",
				"piCode:"+piMask.getId()+", beadCode:"+piMask.getBeadCode());
	}

	@Override
	public List<PiMask> findAll( Session session ) {
		return piMaskDAO.findAll( PiMask.class ) ;
	}

	@Override
	public void update(Session session, PiMask piMask) {
		piMaskDAO.update(piMask);
		
		//*********log*********
		logModel.create(session,null,EAction.UPDATE,PiMask.class,piMask.getId(),"piMask",
				"piCode:"+piMask.getId()+", beadCode:"+piMask.getBeadCode());
	}
}
