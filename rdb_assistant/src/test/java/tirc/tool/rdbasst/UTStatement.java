package tirc.tool.rdbasst;

import java.math.BigDecimal;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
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
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType ;


@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:rdb_assistant-test-config.xml")
@TestPropertySource("classpath:test.properties")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.tool.rdbasst.Statement.class, type=TestType.Unit )
public class UTStatement extends TestMethodCollector {

	@Test
	public void append() {
		Statement st = new Statement() ;
		st.append("SELECT * FROM Test") ;
		st.append("WHERE") ;
		st.append("ABC=3") ;
		assertThat( st.getSqlString(), is("SELECT * FROM Test WHERE ABC=3") ) ;
	}

	@Test
	public void repeat_object() {
		Statement st = new Statement() ;
		Object[] vals = new Object[] { "1", 3, 5 } ;
		st.repeat( vals, ",") ;
		assertThat( st.getSqlString(), is("1,3,5") ) ;
	}

	@Test
	public void repeat_constant() {
		Statement st = new Statement() ;
		st.repeat( "?", ",", 3 ) ;
		assertThat( st.getSqlString(), is("?,?,?") ) ;
	}
	@Test
	public void addValue() {
		Statement st = new Statement() ;
		st.addValue("A");
		st.addValues( new String[]{"B","C"});
		st.addValues( Arrays.asList( "D","E" ));
		assertThat( st.getValues().size(), is(5) ) ;
		assertThat( st.getValues().get(0), is("A") ) ;
		assertThat( st.getValues().get(1), is("B") ) ;
		assertThat( st.getValues().get(2), is("C") ) ;
		assertThat( st.getValues().get(3), is("D") ) ;
		assertThat( st.getValues().get(4), is("E") ) ;
	}
	@Test
	public void dump() {
		Statement st = new Statement() ;
		st.addValue("A");
		st.addValues( new String[]{"B","C"});
		st.addValues( Arrays.asList( "D","E" ));
		st.dump();
	}
//	@Test
//	public void testSample1() {
//		//do something
//		String s = inputString("輸入電流值：");
//		testResult(s) ;
//	}

}