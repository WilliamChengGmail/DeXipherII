package tirc.tool.rdbasst.ITGenericsDAOImpl;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.RdbasstTestVO;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:rdb_assistant-test-config.xml")
@TestPropertySource("classpath:test.properties")
@Transactional
@TestFeatureInfo(id="FS003", desc = "delete an existing object")
@TestReportInfo( target=tirc.tool.rdbasst.GenericsDAOImpl.class, type=TestType.Integration )
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS003_Delete extends TestMethodCollector {
	@Resource private GenericsDAO rdbasstTestDAO ;

	@Test
	public void TC001() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rt.setId("abc");
		rdbasstTestDAO.create( rt );
		rdbasstTestDAO.delete( rt );
		rt = rdbasstTestDAO.findByPK( RdbasstTestVO.class, "abc" ) ;
		assertThat( rt, nullValue() ) ;
	}

	@Test
	public void TC002() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rt.setId("abc");
		rdbasstTestDAO.delete( rt );
	}

	@Test
	public void TC003() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rdbasstTestDAO.delete( rt );
	}

	@Test(expected=NullPointerException.class)
	public void TC004() {
		RdbasstTestVO rt = null ;
		rdbasstTestDAO.delete( rt );
	}
}