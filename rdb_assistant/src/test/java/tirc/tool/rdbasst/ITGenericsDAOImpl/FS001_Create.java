package tirc.tool.rdbasst.ITGenericsDAOImpl;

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
@TestReportInfo( target=tirc.tool.rdbasst.GenericsDAOImpl.class, type=TestType.Integration )
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS001_Create extends TestMethodCollector {
	@Resource private GenericsDAO rdbasstTestDAO ;

	@Test(expected=NullPointerException.class)
	public void TC001() {
		RdbasstTestVO rt = null ;
		rdbasstTestDAO.create( rt );
	}

	@Test
	public void TC002() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rt.setId("abc");
		rt.setTypeBegint( 3L );
		rt.setTypeDate("1973-03-01 16:12:00.333");
		rt.setTypeDatetime("1973-03-01 16:12:00.333");
		rt.setTypeDatetime2("1973-03-01 16:12:00.333");
		rt.setTypeDecimal( BigDecimal.valueOf(5L) );
		rt.setTypeInt(1);
		rt.setTypeText("dsf");
		rt.setTypeTime("16:12:00");
		rt.setTypeVarchar("cde");
		rt.setCreatedTS("1973-03-01 16:12:00.333");
		rt.setUpdatedTS("1973-03-01");
		System.out.println(rt) ;
		rdbasstTestDAO.create( rt );
	}

	@Test
	public void TC003() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rt.setId("abc");
		rt.setTypeBegint( 3L );
		rt.setTypeDate("1973-03-01 16:12:00.333");
		rt.setTypeDatetime("1973-03-01 16:12:00.333");
		rt.setTypeDatetime2("1973-03-01 16:12:00.333");
		rt.setTypeDecimal( BigDecimal.valueOf(5L) );
		rt.setTypeInt(1);
		rt.setTypeText("dsf");
		rt.setTypeTime("16:12:00");
		rt.setTypeVarchar("cde");
		rt.setCreatedTS("1973-03-01 16:12:00.333");
		rt.setUpdatedTS("1973-03-01");

		RdbasstTestVO rt2 = new RdbasstTestVO() ;
		rt2.setId("abc2");
		rt2.setTypeBegint( 3L );
		rt2.setTypeDate("1973-03-01 16:12:00.333");
		rt2.setTypeDatetime("1973-03-01 16:12:00.333");
		rt2.setTypeDatetime2("1973-03-01 16:12:00.333");
		rt2.setTypeDecimal( BigDecimal.valueOf(5L) );
		rt2.setTypeInt(1);
		rt2.setTypeText("dsf");
		rt2.setTypeTime("16:12:00");
		rt2.setTypeVarchar("cde");
		rt2.setCreatedTS("1973-03-01 16:12:00.333");
		rt2.setUpdatedTS("1973-03-01");

		List<RdbasstTestVO> list = new ArrayList<RdbasstTestVO>() ;
		list.add( rt ) ;
		list.add( rt2 ) ;
		rdbasstTestDAO.create( list );
	}
}