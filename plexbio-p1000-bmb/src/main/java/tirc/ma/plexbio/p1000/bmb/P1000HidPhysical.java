package tirc.ma.plexbio.p1000.bmb;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.hid4java.HidDevice;
import org.hid4java.HidManager;
import org.hid4java.HidServices;
import org.hid4java.HidServicesListener;
import org.hid4java.HidServicesSpecification;
import org.hid4java.ScanMode;
import org.hid4java.event.HidServicesEvent;
import org.hid4java.jna.HidApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;

public class P1000HidPhysical implements IPhysical, HidServicesListener {

	private final static Logger logger = LoggerFactory.getLogger(P1000HidPhysical.class);

	private IDataLink dataLink;
	private static final Integer VENDOR_ID = 0x258b;
	private static final Integer PRODUCT_ID = 0x03;
	private static final int PACKET_LENGTH = 17;
	public static final String SERIAL_NUMBER = null;
	private HidServices hidServices ;
	private HidDevice hidDevice ;

	public P1000HidPhysical() {}

	@Override
	public int open() {
		logger.trace("open()");
	    HidServicesSpecification hidServicesSpecification = new HidServicesSpecification();
	    hidServicesSpecification.setAutoShutdown(true);
	    hidServicesSpecification.setScanInterval(500);
	    hidServicesSpecification.setPauseInterval(5000);
	    hidServicesSpecification.setScanMode(ScanMode.SCAN_AT_FIXED_INTERVAL_WITH_PAUSE_AFTER_WRITE);

	    // Get HID services using custom specification
	    hidServices = HidManager.getHidServices(hidServicesSpecification);
	    hidServices.addHidServicesListener(this);

	    // Start the services
	    hidServices.start();

//	    System.out.println("Enumerating attached devices...");
//
//	    // Provide a list of attached devices
//	    for (HidDevice hidDevice : hidServices.getAttachedHidDevices()) {
//	      System.out.println(hidDevice);
//	    }

	    // Open the device device by Vendor ID and Product ID with wildcard serial number
	    hidDevice = hidServices.getHidDevice(VENDOR_ID, PRODUCT_ID, SERIAL_NUMBER);
	    if (hidDevice != null) {
	      // Consider overriding dropReportIdZero on Windows
	      // if you see "The parameter is incorrect"
	       HidApi.dropReportIdZero = true;
	       //hidDevice.open();
		    if (!hidDevice.isOpen()) {
		        hidDevice.open();
		    }
			if ( hidDevice==null || !hidDevice.isOpen() ) {
				logger.warn("Write failed because the HID is not open ! ");
				return -1 ;
			}
	    } else {
	    	logger.warn("Open HID failed");
	    	return -1 ;
	    }

		return 0;
	}

	@Override
	public int close() {
		logger.trace("close()");
		int ret = 0 ;
		try {
		    if (hidDevice!=null && hidDevice.isOpen()) {
		    	hidDevice.close();
		    }
		} catch (Exception ex) {
			ret = -1 ;
		}
		try {
			hidServices.shutdown();
		} catch(Exception ex) {
			ret = -1 ;
		}
		return ret;
	}

	@Override
	public void setDataLink(IDataLink dataLink) {
		this.dataLink = dataLink;
	}

	@Override
	public int write(byte[] buf, int offset, int size) {
		StringBuilder sb = new StringBuilder(128) ;
		for( int i=0; i<buf.length; i++)
			sb.append(String.format("%02X ", buf[i] ) );
		logger.trace("write({})", sb.toString() );

		if ( hidDevice==null || !hidDevice.isOpen() ) {
			logger.warn("Write failed because the HID is not open ! ");
			return -1 ;
		}

		byte[] newBuf = Arrays.copyOfRange( buf, offset, size+offset) ;

	    int val = hidDevice.sendFeatureReport( newBuf, (byte) 0x07);
	    if (val < 0) {
	    	logger.warn("{}, {}", val, hidDevice.getLastErrorMessage() );
	    	return -2;
	    }

	    byte data[] = new byte[PACKET_LENGTH];
		val = hidDevice.getFeatureReport(data, (byte) 0x07)-1 ;		
		if ( val == data.length ) {
        	dataLink.read(data, 0, data.length);
		} else {
	    	logger.warn("read size error ={}", val );
	    	return -3;
	    }
		return 0 ;
	}

	@Override
	public void hidDeviceAttached(HidServicesEvent event) {
		logger.trace("hidDeviceAttached {}", event.getHidDevice().toString() );
	}

	@Override
	public void hidDeviceDetached(HidServicesEvent event) {
		logger.trace("hidDeviceAttached {}", event.getHidDevice().toString() );
	}

	@Override
	public void hidFailure(HidServicesEvent event) {
		logger.trace("hidFailure {}", event.getHidDevice().toString() );
	}

}