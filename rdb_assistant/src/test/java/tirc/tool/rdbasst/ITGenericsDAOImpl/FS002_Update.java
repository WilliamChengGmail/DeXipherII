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
@TestReportInfo( target=tirc.tool.rdbasst.GenericsDAOImpl.class, type=TestType.Integration )
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS002_Update extends TestMethodCollector {
	@Resource private GenericsDAO rdbasstTestDAO ;

	@Test
	public void TC001() {
		RdbasstTestVO rt = new RdbasstTestVO() ;
		rt.setId("abc");
		rt.setTypeBegint( 3L );
		rt.setTypeDate("1973-03-01");
		rt.setTypeDatetime("1973-03-01 16:12:00");
		rt.setTypeDatetime2("1973-03-01 16:12:00");
		rt.setTypeDecimal( BigDecimal.valueOf(5L) );
		rt.setTypeInt(1);
		rt.setTypeText("dsf");
		rt.setTypeTime("16:12:00");
		rt.setTypeVarchar("cde");
		rt.setCreatedTS("1973-03-01 16:12:00");
		rt.setUpdatedTS("1973-03-01");
		rdbasstTestDAO.create( rt );

		RdbasstTestVO rt2 = new RdbasstTestVO() ;
		rt2.setId("abc");
		rt2.setTypeBegint( 4L );
		rt2.setTypeDate("1988-03-01");
		rt2.setTypeDatetime("1988-03-01 16:12:00");
		rt2.setTypeDatetime2("1988-03-01 16:12:00");
		rt2.setTypeDecimal( BigDecimal.valueOf(6L) );
		rt2.setTypeInt(2);
		rt2.setTypeText("bbc");
		rt2.setTypeTime("17:12:00");
		rt2.setTypeVarchar("bbc");
		rt2.setCreatedTS("1988-03-01 16:12:00");
		rt2.setUpdatedTS("1988-03-01");
		rdbasstTestDAO.update( rt2 );

		RdbasstTestVO rt3 = rdbasstTestDAO.findByPK( RdbasstTestVO.class, "abc" ) ;
		assertThat( rt3.getId(), is("abc") ) ;
		assertThat( rt3.getTypeBegint(), is(4L) ) ;
		assertThat( rt3.getTypeDate().substring(0, 10), is("1988-03-01") ) ;
		assertThat( rt3.getTypeDatetime(), is("1988-03-01 16:12:00") ) ;
		assertThat( rt3.getTypeDatetime2(), is("1988-03-01 16:12:00") ) ;
		assertThat( rt3.getTypeDecimal().longValue(), is(6L) ) ;
		assertThat( rt3.getTypeInt(), is(2) ) ;
		assertThat( rt3.getTypeText(), is("bbc") ) ;
	}
}