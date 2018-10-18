package tirc.tool.rdbasst;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.tool.rdbasst.SQLWhere.NullMode;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;

@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration("classpath:rdb_assistant-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.rdbasst.SQLWhere.class, type=TestType.Unit )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class UTSQLWhere extends TestMethodCollector {

	@Test
	public void TC001() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and("name=?", null ) ;
		assertThat( where.toSQL(), is("") ) ;
	}
	@Test
	public void TC002() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and("name in(?)", new String[0] ) ;
		assertThat( where.toSQL(), is("") ) ;
	}
	@Test
	public void TC003() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and("name in(?)", new ArrayList<Object>() ) ;
		assertThat( where.toSQL(), is("") ) ;
	}
	@Test
	public void TC004() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name=?", null ) ;
		assertThat( where.toSQL(), is("WHERE name=?") ) ;
	}
	@Test
	public void TC005() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new String[0] ) ;
		assertThat( where.toSQL(), is("WHERE 1=2") ) ;
	}
	@Test
	public void TC006() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new ArrayList<Object>() ) ;
		assertThat( where.toSQL(), is("WHERE 1=2") ) ;
	}
	@Test
	public void TC007() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.TO_IS_NULL ) ;
		where.and("name=?", null ) ;
		assertThat( where.toSQL(), is("WHERE name IS NULL") ) ;
	}
	@Test
	public void TC008() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.TO_IS_NULL ) ;
		where.and("name in(?)", new String[0] ) ;
		assertThat( where.toSQL(), is("WHERE 1=2") ) ;
	}
	@Test
	public void TC009() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.TO_IS_NULL ) ;
		where.and("name in(?)", new ArrayList<Object>() ) ;
		assertThat( where.toSQL(), is("WHERE 1=2") ) ;
	}
	@Test
	public void TC010() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name=?", "befoo" ) ;
		assertThat( where.toSQL(), is("WHERE name=?") ) ;
		assertThat( where.getValues().length, is(1) ) ;
	}
	@Test
	public void TC011() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new String[] {"befoo"} ) ;
		assertThat( where.toSQL(), is("WHERE name in(?)") ) ;
		assertThat( where.getValues().length, is(1) ) ;
	}
	@Test
	public void TC012() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new ArrayList<Object>().add("befoo") ) ;
		assertThat( where.toSQL(), is("WHERE name in(?)") ) ;
		assertThat( where.getValues().length, is(1) ) ;
	}
	@Test
	public void TC013() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name=?", "befoo" ) ;
		where.and("name=?", "jim" ) ;
		assertThat( where.toSQL(), is("WHERE name=? AND name=?") ) ;
		assertThat( where.getValues().length, is(2) ) ;
	}
	@Test
	public void TC014() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new String[] {"befoo"} ) ;
		where.and("name=?", "jim" ) ;
		assertThat( where.toSQL(), is("WHERE name in(?) AND name=?") ) ;
		assertThat( where.getValues().length, is(2) ) ;
	}
	@Test
	public void TC015() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.NORMAL ) ;
		where.and("name in(?)", new ArrayList<Object>().add("befoo") ) ;
		where.and("name=?", "jim" ) ;
		assertThat( where.toSQL(), is("WHERE name in(?) AND name=?") ) ;
		assertThat( where.getValues().length, is(2) ) ;
	}
	@Test
	public void TC016() {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and("name=?", "befoo" ) ;
		where.and("name=?", null ) ;
		assertThat( where.toSQL(), is("WHERE name=?") ) ;
		assertThat( where.getValues().length, is(1) ) ;
	}
	@Test
	public void TC017() {
		SQLWhere where = new SQLWhere() ;
		where.and( "type=?", "assay" )
			.andGroup()
				.orGroup()
					.and( "user_id=?", "befoo" )
					.and( "u_=?", 1 )
					.endGroup()
				.orGroup()
					.and( "group_name IN (?)", new String[] { "a", "b"} )
					.and( "g_=?", 1 )
					.endGroup()
				.orGroup()
					.and( "user_id <>?", "befoo" )
					.and( "group_name NOT IN (?)", new String[] { "a", "b"} )
					.and( "o_=?", 1 )
					.endGroup()
				.endGroup();
		System.out.println( where.toSQL() ) ;
	}
	@Test
	public void TC018() {
		SQLWhere where = new SQLWhere(NullMode.IGNORE) ;
		where
			.and("z=?",null, NullMode.NORMAL)
			.andGroup()
				.and( "a =?", 1 )
				.and( "b IN(?)", 2 )
				.and( "c IN(?)", new Object[]{ null } )
				.and( "d IN(?)", new Integer[]{4,5} )
			.endGroup()
			.andGroup()
				.and( "a =?", null )
				.and( "b IN(?)", null )
				.and( "c IN(?)", null )
				.and( "d IN(?)", new Object[]{} )
			.endGroup()
			.and("z=?",9)
			;
		System.out.println("Test1()");
		System.out.println(where.toSQL());
		System.out.println( where.dumpValues() );
	}
	@Test
	public void TC019() {
		SQLWhere where = new SQLWhere(NullMode.IGNORE) ;
		where
			.and("z=?",null)
			.andGroup()
				.and( "a =?", null )
				.and( "b IN(?)", null )
				.and( "c IN(?)", null )
				.and( "d IN(?)", new Object[]{} )
			.endGroup()
			;
		System.out.println("Test2()");
		System.out.println(where.toSQL());
		System.out.println( where.dumpValues() );
	}
	@Test
	public void TC020() {
		SQLWhere where = new SQLWhere() ;
		where
			.and("z=?",null)
			.andGroup()
				.and( "a=?", "a" )
				.and( "d IN(?)", new Object[]{4,5} )
				.andGroup()
					.and( "c=?", "c" )
				.endGroup()
			.endGroup()
			;
		System.out.println("Test3()");
		System.out.println( where.toSQL() );
		System.out.println( where.dumpValues() );
		System.out.println( where.debugSQL() );
	}
	@Test
	public void TC021() {
		SQLWhere where = new SQLWhere() ;
		where
			.and("a=?",1)
			.and("b=?",2)
			;
		System.out.println("Test3()");
		System.out.println( where.toSQL() );
		System.out.println( where.dumpValues() );
		System.out.println( where.debugSQL() );
	}
}
