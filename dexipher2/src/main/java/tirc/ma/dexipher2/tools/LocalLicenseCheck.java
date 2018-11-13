package tirc.ma.dexipher2.tools;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.dexipher2.tools.LocalLicense;
import tirc.ma.dexipher2.tools.LocalLicenseWrapper;
import tirc.ma.dexipher2.tools.MotherBoardID;
import tirc.ma.dexipher_crypto.CryptoUtil;

public class LocalLicenseCheck {

	private static final Logger logger = LoggerFactory.getLogger(LocalLicenseCheck.class);

	private LocalLicense licensedata;

	public LocalLicenseCheck() {
	}

	public void loadLocalLicense(File file) throws Exception {

		String text_file = CryptoUtil.decryptFile(file.getCanonicalPath());
		logger.debug("local license: {}", text_file);

		//
		JAXBContext context = JAXBContext.newInstance(LocalLicenseWrapper.class);
		Unmarshaller um = context.createUnmarshaller();

		InputStream stream = new ByteArrayInputStream(text_file.getBytes(StandardCharsets.UTF_8.name()));
		LocalLicenseWrapper wrapper = (LocalLicenseWrapper) um.unmarshal(stream);
		licensedata = wrapper.getLicense();

	}

	private String readMotherBoardID() {
		return MotherBoardID.getMotherboardSN();
	}

	private String readCPUID() {
		// return CpuID.getCPUSerial();
		return CpuID.getCPU();
	}

	public boolean validateHardwareInfo() {
		if (licensedata != null) {
			if (licensedata.getMACaddress().equals(readCPUID()))
				return true;
			else
				return false;
		}
		return false;
	}

	public String getType() {
		if (licensedata != null) {
			return licensedata.getType();
		} else {
			return null;
		}
	}

	public int getNumber() {
		if (licensedata != null) {
			return licensedata.getNumber();
		} else {
			return 0;
		}
	}

	public boolean validateSoftwareInfo(String swName, String swVer) {
		if (licensedata != null) {
			if (!swName.equals(licensedata.getSwName()))
				return false;

			String lic_ver = licensedata.getVersion();
			String[] lic_verList = lic_ver.split("\\.");

			if (4 != lic_verList.length)
				return false;

			String[] sw_verList = swVer.split("\\.");

			if (sw_verList.length < lic_verList.length)
				return false;

			for (int i = 0; i < lic_verList.length; i++) {
				boolean bmatch = checkVersionPart(sw_verList[i], lic_verList[i]);
				// logger.debug("index:{}, sw:{}, lic:{}, result:{}", i, sw_verList[i], lic_verList[i], bmatch);
				if (!bmatch)
					return false;
			}
		}
		return true;
	}

	private boolean checkVersionPart(String sw_part, String lic_part) {
		if (lic_part.equals("*"))
			return true;

		if (lic_part.equals(sw_part))
			return true;

		return false;
	}

	//
	public static void main(String[] args) {
		try {
			//
			// File LicenseFile = new File("C:\\Users\\alie_work\\Desktop\\test02_gen.lic");
			File licenseFile = new File("C:\\Users\\Public\\dexipher\\license\\dexipher2.lic");
			LocalLicenseCheck check_obj = new LocalLicenseCheck();
			check_obj.loadLocalLicense(licenseFile);

			//
			logger.debug("check hw:{}", check_obj.validateHardwareInfo());
			logger.debug("check sw:{}", check_obj.validateSoftwareInfo("DeXipher", "1.6.9.10.1"));
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
