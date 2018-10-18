package tirc.tool.test_tool;

import static org.junit.Assert.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.annotation.Annotation;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

import org.junit.AfterClass;
import org.junit.AssumptionViolatedException;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;
import org.springframework.beans.factory.annotation.Autowired;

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

public class TestMethodCollector {
	private static TestClassResult testClassResult ;
	private TestMethodResult testMethodResult ;

	public TestMethodCollector() {
	}

	public void testResult( String resultText ) {
		testMethodResult.setLog( resultText );
	}

	public String inputString( String msg ) {
		try {
	        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
	        System.out.print( "[" + testMethodResult.getTestMethod() + "]" + msg + "\n" );
	        return br.readLine();
        } catch(Exception ex){
            throw new RuntimeException( ex ) ;
        }
	}

    @AfterClass
    public static void afterClass() {
        UTReport report = new UTReport() ;
        try {
        	report.report(testClassResult);
        } catch(Exception ex) {
        	ex.printStackTrace();
        }
    }

	@Rule
	public TestWatcher testWatcher = new TestWatcher() {
	    @Override
	    protected void succeeded(Description description) {
	    	testMethodResult.setPassed(true);
	    }

	    @Override
	    protected void failed(Throwable e, Description description) {
	    	testMethodResult.setPassed(false);
	    	testMethodResult.setLog(e.getMessage());
	    }

	    @Override
	    protected void skipped(AssumptionViolatedException e, Description description) {
	        super.skipped( e, description ) ;
	    }

	    private Map<String, String> findSourceCode( Description description ) {
	    	Map<String, String> map = new HashMap<String, String>() ;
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
	    	                    map.put(method.getNameAsString(), method.toString()  ) ;
	    	                }
	    	            }
	    	        }
	    		}
    		} catch(Exception ex) {
    			ex.printStackTrace();
    		}
    		return map ;
	    }

	    @Override
	    protected void starting(Description description) {
	    	if ( testClassResult == null || testClassResult.getTestClass() != description.getTestClass() ) {
	    		testClassResult = new TestClassResult() ;
	    		testClassResult.setTestClass( description.getTestClass() );
	    		testClassResult.setJavaVersion( System.getProperty("java.version") ) ;
	    		testClassResult.setJavaBits( System.getProperty("sun.arch.data.model") ) ;
	    		testClassResult.setOsName( System.getProperty("os.name") ) ;
	    		testClassResult.setUserName( System.getProperty("user.name") ) ;
	    		testClassResult.setSourceCodes( findSourceCode(description) );
	    		//System.out.println("================= new TestClassREsult(" + testClassResult.getTestClass() + ")");
	    	}
	    	testMethodResult = new TestMethodResult() ;
	    	testMethodResult.setTestMethod( description.getMethodName() );
	    	testMethodResult.setBegin( LocalDateTime.now() );

	    	TestReportInfo reportInfo = description.getTestClass().getAnnotation(TestReportInfo.class) ;
	    	if ( reportInfo != null ) {
	    		testClassResult.setTarget( reportInfo.target() );
	    		testClassResult.setTestType( reportInfo.type() );
	    		if ( reportInfo.type() != null )
	    			testClassResult.setTargetPackage( reportInfo.target().getPackage().getName() );
	    	}

	    	super.starting(description);
	    }

	    @Override
	    protected void finished(Description description) {
	    	testMethodResult.setEnd( LocalDateTime.now() );
	    	testClassResult.addTestMethodResult( testMethodResult );
	    	super.finished(description);
	    }
	};


}
