package tirc.ma.dexipher2.unit_test;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.ma.dexipher2.tools.FormulaDesc;
import tirc.ma.dexipher2.tools.FormulaEvaluator;
import tirc.ma.dexipher2.tools.JsonUtil;


@RunWith(SpringRunner.class)
@SpringBootTest
public class FormulaEvaluatorTest {

	private static final Logger logger = LoggerFactory.getLogger(FormulaEvaluatorTest.class);

	@Test 
	public void FormulaDescJsonConvertTest() {
		FormulaDesc fd1 = new FormulaDesc();		
		fd1.setLeftExpr("ZA_1-ZA_2");
		fd1.setCmp(">");
		fd1.setRightExpr("ZB_1-ZB_2");
		fd1.setYesMappingMsg("Postive");
		fd1.setNoMappingMsg("Negative");
		fd1.setNonnegativeComparison(true);
		Assert.assertFalse("fd1 formula not empty", fd1.getCompleteFormula().isEmpty());
		logger.info(JsonUtil.toJsonString(fd1));
		
		FormulaDesc fd2 = JsonUtil.fromJsonString(JsonUtil.toJsonString(fd1), FormulaDesc.class );		
		Assert.assertEquals("json string check", JsonUtil.toJsonString(fd1), JsonUtil.toJsonString(fd2));
		Assert.assertFalse("fd2 formula not empty", fd2.getCompleteFormula().isEmpty());
		Assert.assertEquals("formula string check", fd1.getCompleteFormula(), fd2.getCompleteFormula());
		
		logger.info(JsonUtil.toJsonString(fd2));
	}
	
	@Test
	public void FormulaRunnerTest_001() throws Exception {
		FormulaDesc fd1 = new FormulaDesc();		
		fd1.setLeftExpr("ZA_1-ZA_2");
		fd1.setCmp("==");
		fd1.setRightExpr("ZB_1-ZB_2");
		fd1.setYesMappingMsg("Postive");
		fd1.setNoMappingMsg("Negative");
		fd1.setNonnegativeComparison(true);

		FormulaEvaluator runner = new FormulaEvaluator();
		runner.setVariable("ZA_1", 0.6);
		runner.setVariable("ZA_2", 0.8);		
		runner.setVariable("ZB_1", 0.6);
		runner.setVariable("ZB_2", 0.9);
		runner.setFormulaDesc(fd1);
		
		Assert.assertTrue("Negative2Zero", runner.evaluate());
		
		fd1.setNonnegativeComparison(false);
		Assert.assertFalse("NegativeAllowed", runner.evaluate());
		
		
	}
}
