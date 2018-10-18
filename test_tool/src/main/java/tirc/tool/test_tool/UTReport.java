package tirc.tool.test_tool;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.regex.Pattern;

import org.apache.commons.text.StringEscapeUtils;
import org.springframework.util.ResourceUtils;

public class UTReport {
	private POMReader pomReader ;
	private String integrationTestPath ;
	private String unitTestPath ;

	public UTReport() {
		try {
			pomReader = new POMReader( ResourceUtils.getFile("file:./pom.xml") ) ;
			String name =  pomReader.getArtifactID() + "_v" + pomReader.getVersion() ;
			integrationTestPath = "file:./TIRC-V150-Integration-Test-Report_"+ name + "/" ;
			unitTestPath = "file:./TIRC-V160-Unit-Test-Report_" + name + "/";
		} catch (Exception ex) {
			throw new RuntimeException() ;
		}
	}

	private void copyCSS( String path ) throws Exception {
		FileInputStream is = new FileInputStream(ResourceUtils.getFile("classpath:report.css") ) ;

		ResourceUtils.getFile(path).mkdirs() ;
		FileOutputStream os = new FileOutputStream( ResourceUtils.getFile(path+"report.css") ) ;
		int size = 0 ;
		byte[] buf = new byte[256] ;
		while( (size = is.read(buf)) > 0 ) {
			os.write(buf, 0, size);
		}
		os.close();
		is.close();
	}

	public void report( TestClassResult tcr ) throws Exception {


		HtmlWriter sb = new HtmlWriter() ;
		sb.append("<HTML lang='zh-Hant-TW'><HEAD>");
		sb.append("<META http-equiv='Content-Type' content='text/html' charset='UTF-8'/>") ;
		sb.append("<LINK rel='stylesheet' href='report.css'/>") ;
		sb.append("</HEAD><BODY>") ;
		sb.append("<DIV id='Container'>") ;
		sb.append("<DIV id='CompanyC'>台灣智能機器人科技股份有限公司</DIV>") ;
		sb.append("<DIV id='CompanyE'>Taiwan Intelligent Robotics Company, Ltd.</DIV>") ;
		sb.append("<BR/>");
		sb.append("<DIV id='Title'>" + tcr.getTestType().toString() + " Test Report</DIV>");
		sb.append("<DIV id='SubTitle'>" + tcr.getTarget().getName() + "</DIV>");
		sb.append("<DIV id='Properties'>" + tcr.getUserName()+ "</DIV>");
		sb.append("<DIV id='Properties'>" + tcr.getOsName() + "</DIV>");
		sb.append("<DIV id='Properties'>JRE &nbsp;" + tcr.getJavaVersion() + "&nbsp;&nbsp;" + tcr.getJavaBits() + "&nbsp;bits</DIV>");
		sb.append("<HR/>");
		sb.append("<div id='TargetPackage'>" + tcr.getTargetPackage() + "</div>");
		sb.append("<div id='SummaryTable'>");
		sb.append("    <div class='thead'>");
		sb.append("        <div class='tr'>");
		sb.append("            <div class='th'>Test Class</div>");
		sb.append("            <div class='th'>Tests</div>");
		sb.append("            <div class='th'>Errors</div>");
		sb.append("            <div class='th'>Time(s)</div>");
		sb.append("            <div class='th'>Timestamp</div>");
		sb.append("        </div>");
		sb.append("    </div>");
		sb.append("    <div class='tbody'>");
		sb.append("        <div class='tr'>");
		sb.append("            <div class='td' style='text-align:left'>" + tcr.getTestClass().getSimpleName() + "</div>");
		sb.append("            <div class='td'>" + tcr.getTestMethodResults().size() + "</div>");
		sb.append("            <div class='td'>" + tcr.errorCount() + "</div>");
		sb.append("            <div class='td'>" + ((float)Duration.between(tcr.getBegin(), tcr.getEnd()).toMillis()/1000) + "</div>");
		sb.append("            <div class='td'>" + String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",tcr.getBegin() ) + "</div>");
		sb.append("        </div>");
		sb.append("    </div>");
		sb.append("</div>");
		sb.append("<BR/>");
		sb.append("<div id='Tests'>Tests</div>");
		sb.append("<div id='DetailTable'>");
		sb.append("    <div class='thead'>");
		sb.append("        <div class='tr'>");
		sb.append("            <div class='th' style='width:5%'>No.</div>");
		sb.append("            <div class='th' style='width:=35%'>Test Case</div>");
		sb.append("            <div class='th' style='width:10%'>Time(s)</div>");
		sb.append("            <div class='th' style='width:40%'>Log</div>");
		sb.append("            <div class='th' style='width:10%'>Status</div>");
		sb.append("        </div>");
		sb.append("    </div>");
		sb.append("    <div class='tbody'>");
		for( int i=1; i<=tcr.getTestMethodResults().size(); i++ ) {
			TestMethodResult tmr = tcr.getTestMethodResults().get(i-1) ;
			sb.append("        <div class='tr'>");
			sb.append("            <div class='td'>"+ i +"</div>");
			sb.append("            <div class='td' style='text-align:left'>" + tmr.getTestMethod() + "</div>");
			sb.append("            <div class='td' style='text-align:right'>" + ((float)Duration.between(tmr.getBegin(), tmr.getEnd()).toMillis()/1000) + "</div>");
			sb.append("            <div class='td' style='text-align:left'>" + ((tmr.getLog()==null)?"":tmr.getLog()) + "</div>");
			sb.append("            <div class='td'>" + ( (tmr.isPassed())?"Success":"Failure" ) + "</div>");
			sb.append("        </div>");
		}
        sb.append("    </div>");
        sb.append("</div>");
        sb.append("<BR/>");
        sb.append("<div id='Tests'>Reference</div>");
        sb.append("<div id='DetailTable'>");
        sb.append("    <div class='thead'>");
        sb.append("        <div class='tr'>");
        sb.append("            <div class='th'>No.</div>");
        sb.append("            <div class='th'>Test Code</div>");
        sb.append("        </div>");
        sb.append("    </div>");
        sb.append("    <div class='tbody'>");

		for( int i=1; i<=tcr.getTestMethodResults().size(); i++ ) {
			TestMethodResult tmr = tcr.getTestMethodResults().get(i-1);
			sb.append("        <div class='tr'>");
			sb.append("            <div class='td'>"+ i +"</div>");
			sb.append("            <div class='td'>");
	        sb.append("<PRE class='Code'>");
	        sb.append(StringEscapeUtils.escapeHtml4(tcr.getSourceCodes().get(tmr.getTestMethod())));
	        sb.append("</PRE>");
			sb.append("            </div>");
			sb.append("        </div>");
		}
    	sb.append("    </div>");
    	sb.append("</div>");
    	sb.append("</DIV></BODY></HTML>");

    	String fileName = "";
		//fileName = tcr.getTestClass().getName().replace(".","_") + String.format("_%1$tY%1$tm%1$td_%1$tH%1$tM%1$tS",LocalDateTime.now() ) + ".html";
    	if ( tcr.getTestType() == TestType.Unit ) {
    		fileName = "TIRC-V160-Unit-Test-Report-" + tcr.getTestClass().getName().replace(".","_") + ".html";
    	} else if ( tcr.getTestType() == TestType.Integration ) {
    		fileName = "TIRC-V150-Integration-Test-Report-" + tcr.getTestClass().getName().replace(".","_") + ".html";
    	}
    	String path = null;
    	if( tcr.getTestType() == TestType.Integration ) {
    		path = integrationTestPath ;
    	} else {
    		path = unitTestPath ;
    	}
		copyCSS( path ) ;
    	OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(ResourceUtils.getFile(path + fileName)),"UTF-8");
		writer.write(sb.toString());
		writer.close();
	}

	public static void main(String[] p ) throws Exception {
		UTReport report = new UTReport() ;
		TestClassResult tcr = new TestClassResult() ;
		tcr.setTestClass( UTReport.class );
		report.report( tcr );
		Properties ps = System.getProperties() ;
		//java.version=1.8.0_171, user.name=befoo, os.name=Windows 10, sun.arch.data.model=64
		for( Object key : ps.keySet() ) {
			System.out.println( key + "=" + ps.get(key) );
		}

	}
}
