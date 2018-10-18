package tirc.tool.rdbasst;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.reflect.TypeToken;

import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration("classpath:rdb_assistant-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.rdbasst.ObjectConverter.class, type=TestType.Unit )
@Transactional
public class UTObjectConverter extends TestMethodCollector {

	@Test
	public void intAryTest() {
		int[] val = new int[]{12,16,18,23} ;
		String s = ObjectConverter.convert(val, String.class ) ;
		System.out.println(s) ;
		int[] vs = ObjectConverter.convert(s, int[].class ) ;
		assertThat( val.length, is(vs.length)) ;
		for( int i=0; i<val.length; i++ )
			assertThat( val[i], is(vs[i]) ) ;
	}

	@Test
	public void doubleAryTest() {
		double[] val = new double[]{12.36,16.25,18.123,23.88} ;
		String s = ObjectConverter.convert(val, String.class ) ;
		System.out.println(s) ;
		double[] vs = ObjectConverter.convert(s, double[].class ) ;
		assertThat( val.length, is(vs.length)) ;
		for( int i=0; i<val.length; i++ )
			assertThat( val[i], is(vs[i]) ) ;
	}

	@Test
	public void floatAryTest() {
		float[] val = new float[]{12.36f,16.25f,18.123f,23.88f} ;
		String s = ObjectConverter.convert(val, String.class ) ;
		System.out.println(s) ;
		float[] vs = ObjectConverter.convert(s, float[].class ) ;
		assertThat( val.length, is(vs.length)) ;
		for( int i=0; i<val.length; i++ )
			assertThat( val[i], is(vs[i]) ) ;
	}

	@Test
	public void EnumTest() {
		String s = ObjectConverter.convert(TestEnum.FIELD1, String.class ) ;
		System.out.println(s) ;
		TestEnum ret = ObjectConverter.convert(s, TestEnum.class ) ;
		assertThat( ret, is(TestEnum.FIELD1) ) ;
	}

	@Test
	public void enumCodeTest() {
		int i = ObjectConverter.convert(TestEnum.FIELD2, Integer.class ) ;
		System.out.println(i) ;
		TestEnum ret = ObjectConverter.convert(i, TestEnum.class ) ;
		assertThat( ret, is(TestEnum.FIELD2) ) ;
	}

	@Test
	public void empTest() {
		Emp emp = new Emp() ;
		emp.setId("00036");
		emp.setName("jenny");
		emp.setAge(3);
		String s = ObjectConverter.convert(emp, String.class ) ;
		System.out.println(s) ;
		Emp vs = ObjectConverter.convert(s, Emp.class ) ;
		assertThat( emp.getId(), is(vs.getId()) ) ;
		assertThat( emp.getName(), is(vs.getName()) ) ;
		assertThat( emp.getAge(), is(vs.getAge()) ) ;
	}

	class Emp {
		private String id ;
		private String name ;
		private int age ;
		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public int getAge() {
			return age;
		}

		public void setAge(int age) {
			this.age = age;
		}
	}

}
