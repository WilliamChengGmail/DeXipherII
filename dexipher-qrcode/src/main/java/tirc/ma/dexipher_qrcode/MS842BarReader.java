package tirc.ma.dexipher_qrcode;

import java.io.File;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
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

import com.google.common.io.Files;


public class MS842BarReader implements IBarReader, HidServicesListener{
	
	private static final Logger logger = LoggerFactory.getLogger(MS842BarReader.class);

	private static final Integer VENDOR_ID = 0x0C2E;
	private static final Integer PRODUCT_ID = 0x0E47;
	private static final int INTERFACE_NUMBER = 0;  
	public static final String SERIAL_NUMBER = null;

	private HidServices hidServices ;
	private HidDevice hidDevice ;
	
	private boolean exitReadThread = false; 
	private boolean connected = false;

	private IBarReaderListener listener;
	
	public MS842BarReader() {
		connected = false;
	}
	
	public void setListener( IBarReaderListener listener) {
		this.listener = listener;
	}
	
	public int open() {
		logger.debug("open()");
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
	    
	    // find already attached POS HID device
	    // HidServices.getHidDevice() could get the wrong POS device for MS842 scanner
	    for (HidDevice dev:hidServices.getAttachedHidDevices()) {
	    	if (this.isSpecifiedHidDevice(dev)) {	    	
	    		hidDevice = dev;
	    		break;
	    	}
	    }
	    
	    if (null != hidDevice) {
	    	logger.debug("found hid device:{}", hidDevice);
	    	this.openHidDevice(hidDevice);
		    connected = true;
	    }

	    startReadThread();
	    
		return 0;
	}

	public int close() {
		logger.debug("close()");
		exitReadThread = true;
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
		connected = false;
		return ret;
	}

	@Override
	public void hidDeviceAttached(HidServicesEvent event) {
		logger.debug("hidDeviceAttached {}", event.getHidDevice().toString() );
		
		HidDevice dev = event.getHidDevice();
		
		if (this.isSpecifiedHidDevice(dev)) {	   
			this.openHidDevice(dev);
			this.hidDevice = dev;
			connected = true;
			if (null != listener) listener.onConnected(true);
		}
		
	}

	@Override
	public void hidDeviceDetached(HidServicesEvent event) {
		logger.debug("hidDeviceDetached {}", event.getHidDevice().toString() );
		
		HidDevice dev = event.getHidDevice();
		
		if (this.isSpecifiedHidDevice(dev)) {	   
			connected = false;
			if (null != listener) listener.onConnected(false);
		}
	}

	@Override
	public void hidFailure(HidServicesEvent event) {
		logger.debug("hidFailure {}", event.getHidDevice().toString() );
	}
	
	@Override
	public boolean isConnected() {
		return connected;
	}

		
	private List<Byte> read() {
		if (null==hidDevice) return null;
		
		byte[] buf = new byte[64];				
		int length =  hidDevice.read(buf, 1000);
		if (length <= 0) return null;
		if (0x02!=buf[0]) return null; //check report id		
		
		List<Byte> data = new ArrayList<>();		
		while(length>0) {
			int data_size = buf[1];
			for (int i=0; i<data_size; i++) {
				data.add(buf[5+i]);
			}
			length =  hidDevice.read(buf, 1000);
		}
		if (data.size()>0) {
			byte ch = data.get(data.size()-1);
			if (ch==0x0D) data.remove(data.size()-1);
		}
		
		return data;
	}
	
	private void startReadThread() {
		
		new Thread() {

			@Override
			public void run() {
				while (!exitReadThread) {
					
					List<Byte> data = read();
					
					if (null != data && !data.isEmpty()) {
						logger.debug("got data, data size:{}", data.size());						
						
						if (null != listener) {
							listener.onReceived(data);							
						}
						
					}
					
					try {
						TimeUnit.MILLISECONDS.sleep(300);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
			
		}.start();
		
	}

	
	private boolean isSpecifiedHidDevice(HidDevice dev) {
		
    	if (VENDOR_ID!=dev.getVendorId()) return false;
    	if (PRODUCT_ID!=dev.getProductId()) return false;
    	if (INTERFACE_NUMBER != dev.getInterfaceNumber()) return false;
    	
    	return true;
	}
	
	private int openHidDevice(HidDevice hidDevice) {
		
	    if (hidDevice != null) {
	    	
	    	HidApi.dropReportIdZero = true;

	    	if (!hidDevice.isOpen()) {
	    		boolean result = hidDevice.open();
	    		logger.debug("open hid device ret: {}", result);
		    }
			if ( hidDevice==null || !hidDevice.isOpen() ) {
				logger.error("failed to open hid device.");
				return -1 ;
			}
	    } else {
	    	logger.error("null hid device.");
	    	return -1 ;
	    }

	    return 0;

	}
	
	
	public static void main(String[] args) {
		
		QRCode2Enc qrcode2Enc = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {
				if (connected) logger.info("device attached");
				else logger.info("device detached");
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				logger.debug(QREncUtil.dump(data));
				
				if (0==parseResult) {
					
					logger.info("correct data, name:{} idx:{} data size:{} payload size:{}  progress:{}/{}", 
							this.getEncName(), 
							payloadIdx, data.size(), 
							this.getPayloads()[payloadIdx].size(),  
							this.getCompletedNum(), 
							this.getTotalCount());
					
					if (this.isCompleted()) {
						try {

							byte[] decodeData = this.decodePayload();
							
							logger.info("data completed, decode size:{}", decodeData.length); 
							
							File f = new File("./ouput.enc");
							Files.write(decodeData, f);
							
							logger.info("save output:{}", f.getCanonicalFile()); 
							
						} catch (Exception ex) {
							logger.error("failed to decode",ex);
						}
					}
				} else {
					logger.info("incorrect data, data size:{}", data.size());
				}
			}			
		};		

		MS842BarReader reader = new MS842BarReader();
		reader.open();
		reader.setListener(qrcode2Enc);
		
		
		Scanner input = new Scanner(System.in);  
		System.out.println("Press enter to exit....");
		input.hasNextLine();
		input.close();
		 
		reader.close();
		
		
	}



}
