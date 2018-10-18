package tirc.tool.test_tool;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.ResourceUtils;
@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration("classpath:test_tool-config.xml")
public class ToolTest {

	@Test
	public void test() throws Exception {
		POMReader pom = new POMReader( ResourceUtils.getFile("file:./pom.xml") ) ;
		System.out.println( pom.getGroupID() );
		System.out.println( pom.getArtifactID() );
		System.out.println( pom.getVersion() );
	}

}
