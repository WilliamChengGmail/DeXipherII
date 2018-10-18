package tirc.tool.test_tool;

import java.io.File;
import java.io.FileInputStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class POMReader {
	private String groupId;
	private String artifactId;
	private String version;
    private File file;
    private XPath xPath ;
    private Document xmlDocument ;

	public POMReader(File file) throws Exception {
        this.file = file;
        FileInputStream fileIS = new FileInputStream(file);
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        xmlDocument = builder.parse(fileIS);
        xPath = XPathFactory.newInstance().newXPath();
	}

	public String getGroupID() throws Exception {
		return (String) xPath.evaluate("/project/groupId", xmlDocument, XPathConstants.STRING);
	}

	public String getVersion() throws Exception {
		return (String) xPath.evaluate("/project/version", xmlDocument, XPathConstants.STRING);
	}

	public String getArtifactID() throws Exception {
		return (String) xPath.evaluate("/project/artifactId", xmlDocument, XPathConstants.STRING);
	}
}
