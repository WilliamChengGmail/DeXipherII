package tirc.ma.dexipher_model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.SQLWhere;

public class PanelModelImpl implements PanelModel {
	@Autowired private GenericsDAO panelDAO ;
	@Autowired private GenericsDAO panelBeadDAO ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private GenericsDAO protocolDAO ;
	@Autowired private LogModel logModel;
	
	private void illegalCheck( Panel panel ) {
		if ( panel.getId() == null )
			throw new DexipherModelException(Reason.PANEL_FORMAT_ERROR,"panelID can't be null");
		if ( panel.getPanelName() == null )
			throw new DexipherModelException(Reason.PANEL_FORMAT_ERROR,"panelName can't be null");
		for( PanelBead panelBead : panel.getPanelBeads() ) {
			if ( panelBead.getMaskId() == null )
				throw new DexipherModelException(Reason.PANEL_FORMAT_ERROR,"bead_code can't be null");
			if ( panelBead.getBeadType() == null )
				throw new DexipherModelException(Reason.PANEL_FORMAT_ERROR,"bead_type can't be null");
		}
	}

	@Override
	public boolean existsByName( Session session, String panelName ) {
		SQLWhere where = new SQLWhere() ;
		where.and("panel_name=?", panelName ) ;
		return panelDAO.existsByFilter( where ) ;
	}

	@Override
	@Transactional
	//@AuthorityObjectCreate(type="Panel")
	public void create(Session session, Panel panel) {
		illegalCheck( panel );
		panelDAO.create(panel);
		for( PanelBead panelBead : panel.getPanelBeads() ) {
			panelBead.setPanelId( panel.getId() );
			panelBead.setId( UUID.randomUUID().toString() );
		}
		panelBeadDAO.create(panel.getPanelBeads());

		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,Panel.class,panel.getId(),"panel",panel.getPanelName());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create panel({1})"
		String note = String.format("@@auditlog.create_panel,%s,%s", session.getAccount(),panel.getPanelName());						
		logModel.create(session,null,EAction.CREATE,Panel.class,panel.getId(),"panel",note);
	}

	@Override
	@Transactional
	public void update(Session session, Panel panel) {
		illegalCheck( panel );
		Panel oldPanel = findByID(session, panel.getId() ) ;
		if ( oldPanel == null )
			throw new DexipherModelException(Reason.PANEL_NOT_FOUND,panel.getId());
		if ( oldPanel.getStatus() == EPanelStatus.READ_ONLY )
			throw new DexipherModelException(Reason.PANEL_APPLIED_ERROR);
		panelDAO.update( panel );

		SQLWhere where = new SQLWhere() ;
		where.and("panel_id=?", panel.getId() ) ;
		panelBeadDAO.deleteByFilter( where );

		for( PanelBead panelBead : panel.getPanelBeads() ) {
			panelBead.setPanelId( panel.getId() );
			panelBead.setId( UUID.randomUUID().toString() );
		}
		panelBeadDAO.create(panel.getPanelBeads());
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.UPDATE,Panel.class,panel.getId(),"panel",panel.getPanelName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} update panel({1})"
		String note = String.format("@@auditlog.update_panel,%s,%s", session.getAccount(),panel.getPanelName());
		logModel.create(session,null,EAction.UPDATE,Panel.class,panel.getId(),"panel",note);

	}

	@Override
	@Transactional
	//@AuthorityObjectDelete(type="Panel")
	public void delete(Session session, String panelID ) {
		//#607 - 建立Protocol中與建立protocol中都可以刪panel, 且刪除後,建立中的protocol仍可建檔成功,但定性中己輸入的formula會變成空的, 定量中建立的濃度也會消失
		Panel panel = findByID(session, panelID ) ;
		if ( panel == null )
			return ;
		if ( panel.getStatus() == EPanelStatus.READ_ONLY )
			throw new DexipherModelException(Reason.PANEL_APPLIED_ERROR);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.DELETE,Panel.class,null,"panel",panel.getPanelName());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} delete panel({1})"
		String note = String.format("@@auditlog.delete_panel,%s,%s", session.getAccount(),panel.getPanelName());		
		logModel.create(session,null,EAction.DELETE,Panel.class,null,"panel",note);
		
		
		panelDAO.deleteByPK(panelID);
		SQLWhere where = new SQLWhere() ;
		where.and("panel_id=?", panelID ) ;
		panelBeadDAO.deleteByFilter(where);
	}

	@Override
	//@AuthorityObjectQuery(type="Panel")
	public List<String> findAll(Session session) {
		return panelDAO.findAllIDs() ;
	}

	@Override
	//@AuthorityObjectQuery(type="Panel")
	public Panel findByID(Session session, String panelID ) {

		String sql="SELECT pn.id, pn.panel_name, pn.panel_desc, pn.created_ts, count(ptc.id) "+
		           "FROM " + panelDAO.getTableName() + " as pn " +
				   "  LEFT JOIN " + protocolDAO.getTableName() + " as ptc " +
		           "	ON ptc.panel_id=pn.id  "+
		           "WHERE pn.id=? "+
		           "GROUP BY pn.id, pn.panel_name, pn.panel_desc, pn.created_ts";
		Panel panel = null;
		try {
			panel = jdbcTemplate.queryForObject(sql, new Mapper(), panelID ) ;
		} catch (EmptyResultDataAccessException ex) {
			return null;
		}
		SQLWhere where = new SQLWhere() ;
		where.and("panel_id=?", panel.getId() ) ;
		List<PanelBead> panelBeads = panelBeadDAO.findByFilter( PanelBead.class, where ) ;
		panel.setPanelBeads( panelBeads );
		return panel ;
	}

	@Override
	//@AuthorityObjectQuery(type="Panel")
	public Panel findByName(Session session, String panelName ) {

		String sql="SELECT pn.id, pn.panel_name, pn.panel_desc, pn.created_ts, count(ptc.id) "+
		           "FROM " + panelDAO.getTableName() + " as pn " +
				   "  LEFT JOIN " + protocolDAO.getTableName() + " as ptc " +
		           "	ON ptc.panel_id=pn.id  "+
		           "WHERE pn.panel_name=? "+
		           "GROUP BY pn.id, pn.panel_name, pn.panel_desc, pn.created_ts";
		Panel panel = null;
		try {
			panel = jdbcTemplate.queryForObject(sql, new Mapper(), panelName ) ;
		} catch (EmptyResultDataAccessException ex) {
			return null;
		}
		SQLWhere where = new SQLWhere() ;
		where.and("panel_id=?", panel.getId() ) ;
		List<PanelBead> panelBeads = panelBeadDAO.findByFilter( PanelBead.class, where ) ;
		panel.setPanelBeads( panelBeads );
		return panel ;
	}

	protected class Mapper implements RowMapper<Panel> {
		public Panel mapRow(ResultSet rs, int rowNum) throws SQLException {
			Panel panel = new Panel() ;
			panel.setId( rs.getString(1) );
			panel.setPanelName( rs.getString(2) );
			panel.setPanelDesc( rs.getString(3) );
			panel.setCreatedTS( rs.getString(4) );
			if ( rs.getInt(5) == 0 ) {
				panel.setStatus( EPanelStatus.UPDATE_ABLE );
			} else {
				panel.setStatus( EPanelStatus.READ_ONLY );
			}
			return panel;
		}
	}
}
