package tirc.ma.dexipher_model;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import tirc.authority.Session;
import tirc.tool.rdbasst.GenericsDAO;

public class PiMaskModelImpl implements PiMaskModel {
	@Autowired private GenericsDAO piMaskDAO ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private LogModel logModel;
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
