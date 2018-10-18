package tirc.tool.test_tool;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.junit.ClassRule;
import org.junit.Test;
import org.junit.rules.ExternalResource;
import org.junit.runner.Description;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;
import org.junit.runners.model.Statement;

import com.github.javaparser.ast.expr.ThisExpr;

import junit.framework.TestCase;
import junit.framework.TestSuite;
import net.minidev.json.JSONStyle;
import net.minidev.json.JSONValue;

public class TIRCTestPlan {
	public static TestPlan testPlan ;
	private static boolean upload = false ;

	public TIRCTestPlan() {
	}

	@ClassRule
	public static ExternalResource er = new ExternalResource(){
		  protected void before() {
		  }

		  private void myBefore( Description description ) {
			  TestPlanInfo planInfo = description.getAnnotation(TestPlanInfo.class) ;
			  if ( planInfo != null ) {
				  System.out.println("<<<<<<<<<  TIRCTestPlan  >>>>>>>>>");
				  testPlan = new TestPlan();
				  testPlan.setId( UUID.randomUUID().toString() );
				  testPlan.setPlanId( planInfo.id() );
				  testPlan.setPlanDesc( planInfo.desc() );
				  testPlan.setProductID( planInfo.productID() );
				  testPlan.setTestGroup( planInfo.testGroup() );
				  testPlan.setTargetModel( planInfo.target_model() );
				  testPlan.setTargetCode( planInfo.target_code() );
				  testPlan.setTargetVersion( planInfo.target_version() );
				  testPlan.setTestType( planInfo.type().name() );
				  testPlan.setCreateTS( System.currentTimeMillis() );
				  upload = planInfo.upload() ;
			  }
		  }

		  public Statement apply(Statement base, Description description) {
			  myBefore( description ) ;
			  return super.apply(base, description) ;
		  }

		  protected void after() {
			String json = JSONValue.toJSONString( testPlan, JSONStyle.NO_COMPRESS);
			System.out.println( json ) ;
			if ( !upload ) {
				System.out.println("***upload is disabled***");
				return ;
			}
			try {
				String resultJson = TestModel.sendingPostRequest(json);
				//String resultJson = "{\"errorCode\":null,\"errorMsg\":null,\"result\":true}";
				Map<String, Object> resultObj=(Map<String, Object>) JSONValue.parse(resultJson);
				//String errorCode = (String) resultObj.get("errorCode");
				String errorMsg = (String) resultObj.get("errorMsg") ;
				boolean successed = (boolean) resultObj.get("result") ;
				if( !successed ) {
					throw new RuntimeException( errorMsg ) ;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		  }
	};

}
