package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.gson.Gson;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.RawAssay;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.DataObjectController.class, type=TestType.Integration )
public class FS005_DataObjectController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String dataObjectId = "test_data_object_ID";
	@Before
	public void init() {
		//CREATE SESSION
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("userID", AccountModel.PLEXBIO_ADMIN);
		map.put("password", AccountModel.PLEXBIO_ADMIN);
		map.put("licenseType", ELicense.RUO);
		map.put("sn", null);
		
		try {
			String response = Util.sendRequest(null,"POST","common/session",null,gson.toJson(map));
			if(response != null) {
				session = gson.fromJson(response, Session.class);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Test
	@TestCaseInfo(desc="create data object")
	public void TC001() throws Exception {
		//create dataObject object
		DataObject dataObject = new DataObject() ;
		dataObject.setId(dataObjectId);
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		dataObject.setUserPermission( 0, true );
		dataObject.setUserPermission( 1, true );
		dataObject.setGroupPermission( 0, false );
		dataObject.setGroupPermission( 1, false );
		dataObject.setOtherPermission( 0, true );
		dataObject.setOtherPermission( 1, true );
		
		String method = "POST";
		String url = "api/dataObject";
		Util.sendRequest(session,method,url,null,gson.toJson(dataObject));
	}
	@Test
	@TestCaseInfo(desc="find data object by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/dataObject/" + dataObjectId;
		DataObject dataObject = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			dataObject = gson.fromJson(response, DataObject.class);
		}	
		System.out.println("DataObject : "+gson.toJson(dataObject));
		assertThat(dataObject,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete data object by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/dataObject/" + dataObjectId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}