package tirc.memoryshare;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import tirc.ma.plexbio.p1000.camera.Camera;

public class ImageMemoryReader {
	
	private static Logger logger = LoggerFactory.getLogger(ImageMemoryReader.class) ;
	
	private ImageMemoryReader() {}
	
	private static ImageMemoryReader instance;
	
	public static ImageMemoryReader getInstance() {
		if(instance == null)
			instance = new ImageMemoryReader();
		return instance;
	}
	
	private boolean b_exit = false;
	private ImageListener listener = null;
	private boolean b_running = false;
	private boolean b_init = false;
	
	private short m_width, m_height;
	private byte m_bit;
	private int m_data_length;
	
	private static final byte READ_FINISH = -1;
	private static final int WRITE_FLAG_IDX = 0;
	private static final int READ_FLAG_IDX = 1;
	private static final int IMAGE_INFO_START_IDX = 2;
	private static final int HEADER_LENGTH = 7;
	
	public void setImageListener(ImageListener imageListener) {
		logger.info("[ImageMemoryReader] setImageListener.");
		this.listener = imageListener;
	}
	
	public int openFileMapping(int width, int height, String name) {
		if(b_init) {
			logger.error("[ImageMemoryReader] already init!");
			return 30001;
		}
			
		logger.info("[ImageMemoryReader] open file mapping.");
		int ret = MemoryShareJNI.openFileMapping( (width * height * 2) + HEADER_LENGTH, name);
		if(ret == 0) {
			readMemoryInfo();
			b_init = true;
		} else {
			logger.error("[ImageMemoryReader] init fail!");
		}
		return ret;
	}
	
	private void readMemoryInfo() {
		byte[] widthBuf = MemoryShareJNI.readMemory(IMAGE_INFO_START_IDX, 5);
		m_width = (short)((widthBuf[1]& 0xff) | (widthBuf[0] & 0xff) << 8);
		m_height = (short)((widthBuf[3]& 0xff) | (widthBuf[2] & 0xff) << 8);
		m_bit = widthBuf[4];
		m_data_length = m_width*m_height;
		logger.info("width:{}, height:{}, bit:{}", m_width, m_height, m_bit);
	}
	
	public void startMonitor() {
		if(b_running) {
			logger.error("[ImageMemoryReader] already monitoring!");
			return;
		}
		if(!b_init) {
			logger.error("[ImageMemoryReader] Cannot start monitoring! Because not init!");
			return;
		}
		b_exit = false;
		new Thread(()->{
				b_running = true;
				int lastBuf = 0;
				logger.info("[ImageMemoryReader] start.");
				while(!b_exit) {
					byte writeFinishFlag = MemoryShareJNI.readByte(WRITE_FLAG_IDX);
					if(lastBuf != writeFinishFlag) {
						MemoryShareJNI.writeByte(writeFinishFlag, READ_FLAG_IDX); // start read
						doReadImage(writeFinishFlag);
						MemoryShareJNI.writeByte(READ_FINISH, READ_FLAG_IDX); // finish read
					}
					lastBuf = writeFinishFlag;
					sleep(10);
				}
				b_running = false;
				logger.info("[ImageMemoryReader] exit.");
		}).start();
	}
	
	private void doReadImage(byte bufferFlag) {		
		logger.trace("buffer flag:{}", bufferFlag);
		int readIdx = HEADER_LENGTH;
		if(bufferFlag == 1)
			readIdx += m_data_length;
		
		byte[] imgBuf = MemoryShareJNI.readMemory(readIdx, m_data_length);
		Image img = convertByteToImage(m_width, m_height, m_bit, imgBuf, 0, imgBuf.length);
		if(ImageMemoryReader.this.listener!=null)
			listener.onUpdate(img);
	}
	
	private Image convertByteToImage(int width, int height, byte bit, byte[] buf, int start, int len){
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
		final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
		System.arraycopy(buf, start, targetPixels, 0, len);
		return SwingFXUtils.toFXImage(image, null);
	}
	
	public void stopMonitor() {
		b_exit = true;
	}
	
	public int deinit() {
		if(!b_init) {
			logger.error("[ImageMemoryReader] Cannot deinit! Because not init!");
			return 30002;
		}
		stopMonitor();
		int ret = MemoryShareJNI.deinit();
		b_init = false;
		logger.info("[ImageMemoryReader] deinit done.");
		return ret;
	}
	
	private void sleep(int ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
