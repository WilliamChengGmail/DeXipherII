package tirc.tool.test_tool;

import static org.junit.Assert.*;

import java.io.FileInputStream;
import java.lang.annotation.Annotation;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.AssumptionViolatedException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.Statement;

import net.minidev.json.JSONObject;
import net.minidev.json.JSONStyle;
import net.minidev.json.JSONValue;

public class CaseResultCollector {
	private long startTS ;
	private long finishTS ;
	private boolean passed ;
	private String errorMsg ;
	private JSONObject obj = new JSONObject();
	private static String className ;
	private static Map<String, String>sources = new HashMap<String, String>() ;
	public CaseResultCollector() {
	}

	@Rule
	public TestWatcher testWatcher = new TestWatcher() {
	    @Override
	    protected void succeeded(Description description) {
	    	passed = true ;
	    }

	    @Override
	    protected void failed(Throwable e, Description description) {
	    	passed = false ;
	        errorMsg = e.getMessage() ;
	    }

	    @Override
	    protected void skipped(AssumptionViolatedException e, Description description) {
	        super.skipped( e, description ) ;
	    }

	    @Override
	    protected void starting(Description description) {
	    	startTS = System.currentTimeMillis() ;
	    	super.starting(description);
	    }

	    @Override
	    protected void finished(Description description) {
	    	finishTS = System.currentTimeMillis() ;

	    	TestPlan testPlan = TIRCTestPlan.testPlan ;
	    	TestFeatureInfo featureInfo = description.getTestClass().getAnnotation(TestFeatureInfo.class) ;
	    	TestCaseInfo caseInfo = description.getAnnotation(TestCaseInfo.class) ;
	    	//System.out.println( "featureInfo="+featureInfo ) ;
	    	if ( testPlan == null || featureInfo == null || caseInfo == null ) {
	    		super.finished(description);
	    		return ;
	    	}
	    	int fsIdx = description.getClassName().indexOf("FS") ;
	    	String fsDesc = null;
	    	String fsID = null;
	    	if ( fsIdx > 0 && fsIdx+5 < description.getClassName().length() ) {
	    		fsID = description.getClassName().substring( fsIdx, fsIdx+5 ) ;
	    		fsDesc = description.getClassName().substring( fsIdx+6 ) ;
		    	//System.out.println("fs=" + fsID + " targetMethod=" + fsDesc );
	    	}
	    	System.out.println("*********** Collect " + description.getDisplayName() + "************");
	    	if ( !description.getTestClass().getName().equals( className ) ) {
	    		className = description.getTestClass().getName() ;
	    		sources.clear();
	    		String javaFile = "./src/test/java/" + description.getTestClass().getName().replace(".", "/") + ".java";
	    		//System.out.println( javaFile );
	    		try {
		    		CompilationUnit cu = JavaParser.parse( new FileInputStream( javaFile ) );
		    		Optional<ClassOrInterfaceDeclaration> classA = cu.getClassByName(description.getTestClass().getSimpleName());
		    		if ( classA.isPresent() ) {
		    	        NodeList<TypeDeclaration<?>> types = cu.getTypes();
		    	        for (TypeDeclaration<?> type : types) {
		    	            // Go through all fields, methods, etc. in this type
		    	            NodeList<BodyDeclaration<?>> members = type.getMembers();
		    	            for (BodyDeclaration<?> member : members) {
		    	                if (member instanceof MethodDeclaration) {
		    	                    MethodDeclaration method = (MethodDeclaration) member;
		    	                    sources.put(method.getNameAsString(), method.getBody().toString()) ;
		    	                }
		    	            }
		    	        }
		    		}
	    		} catch(Exception ex) {
	    			throw new RuntimeException( ex ) ;
	    		}
	    	}

	    	TestFeature testFeature = testPlan.findTestFeature( fsID ) ;
	    	if ( testFeature == null ) {
	    		testFeature = new TestFeature() ;
	    		testFeature.setId( UUID.randomUUID().toString() );
	    		testFeature.setFeatureId( fsID );
	    		if ( featureInfo.desc().equals("") )
	    			testFeature.setFeatureDesc( fsDesc ) ;
	    		else
	    			testFeature.setFeatureDesc( featureInfo.desc() );
	    		testFeature.setDescription( featureInfo.description() );
	    		testFeature.setObjective( featureInfo.objective() );
	    		testFeature.setTraceability( featureInfo.traceability() );
	    		testFeature.setCreateTS( System.currentTimeMillis() );
	    		testPlan.getTestFeatures().add( testFeature ) ;
	    	}

	    	TestProcedure testProcedure = testFeature.findTestProcedure( "TP001" ) ;
	    	if ( testProcedure == null ) {
	    		testProcedure = new TestProcedure() ;
	    		testProcedure.setId( UUID.randomUUID().toString() );
	    		testProcedure.setProcedureId("TP001");
	    		testFeature.getTestProcedures().add( testProcedure ) ;
	    	}

	    	TestCase testCase = new TestCase() ;
	    	testCase.setId( UUID.randomUUID().toString() );
	    	testCase.setCaseId( description.getMethodName() );
	    	testCase.setCaseDesc( caseInfo.desc() );
	    	testCase.setPurpose( caseInfo.purpose() );
	    	testCase.setInput( caseInfo.input() );
	    	testCase.setExpectedResult( caseInfo.expected() );
	    	testCase.setCreateTS( System.currentTimeMillis() );
	    	testFeature.getTestCases().add(testCase) ;
	    	if ( !testCase.getCaseId().startsWith("TC") ) {
	    		throw new RuntimeException( "case name must start with TC" + description.getTestClass().getName() + "_" + testCase.getCaseId() );
	    	}

	    	TestStep testStep = new TestStep() ;
	    	testStep.setId( UUID.randomUUID().toString() );
	    	testStep.setCaseId( testCase.getId() );
	    	testStep.setSn( testProcedure.getTestSteps().size()+1 );
	    	testStep.setActivity( sources.get( testCase.getCaseId() ));
	    	testProcedure.getTestSteps().add( testStep ) ;

	    	ResultStep resultStep = new ResultStep() ;
	    	resultStep.setId( UUID.randomUUID().toString() );
	    	resultStep.setPassed( passed );
	    	resultStep.setMsg( errorMsg );
	    	resultStep.setCreateTS( System.currentTimeMillis() );
	    	resultStep.setSpendMS( finishTS-startTS );
	    	testStep.setResultStep( resultStep );

	    	super.finished(description);
	    }
	};


}
