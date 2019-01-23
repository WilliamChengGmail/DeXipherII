package tirc.ma.dexipher2.views.calib;

import  org.dom4j.*;
import  java.util.*; 

import com.sun.jna.Library;
import com.sun.jna.Native;

import tirc.ma.dexipher_model.CalibrationEnc;

public class CalibrationEncDecode {
	
	private static iDecodeCalibrationENC calibration_lib;
	
	public static String Plex100_v1 = new String("Plex100_v1");
	public static String Plex100_v1_5 = new String("Plex100_v1.5");
	
	public CalibrationEncDecode() {
		
		// initial
		calibration_lib = (iDecodeCalibrationENC) Native.loadLibrary("libs\\DecodeCalibrationENC_Lib.dll", iDecodeCalibrationENC.class);
	}

	public String CalibrationEnc_Decode(String filepath) {
		return calibration_lib.DecodeCalibrationENC_Function(filepath);
	}

	public CalibrationEnc xmlParser(String enc_file) {
		
		CalibrationEnc enc_output = new CalibrationEnc();

		try {
			//
			Document document = DocumentHelper.parseText(enc_file);
			
			//
			Node node = document.selectSingleNode("TbProtocol");
			System.out.println("Protocol_Name : " + node.valueOf( "Protocol_Name" ));
			System.out.println("Lot_Number : " + node.valueOf( "Lot_Number" ));
			System.out.println("Lot ID 1 : " + node.valueOf( "Lot_ID_1" ));
			System.out.println("Lot ID 2 : " + node.valueOf( "Lot_ID_2" ));
			System.out.println("Kit ID : " + node.valueOf( "Kit_ID" ));
			System.out.println("Protocol_Create : " + node.valueOf( "Protocol_Create" ));
			System.out.println("Expiration_Date : " + node.valueOf( "Expiration_Date" ));
			
			// set enc information
			enc_output.setId(UUID.randomUUID().toString());
			enc_output.setKitId(node.valueOf( "Kit_ID" ));
			enc_output.setLotNumber(node.valueOf( "Protocol_Name" )); //#383: [CR20190104-7#5] Calibration Workspace 介面欄位調整
			enc_output.setLotId1(Integer.parseInt(node.valueOf( "Lot_ID_1" )));
			enc_output.setLotId2(Integer.parseInt(node.valueOf( "Lot_ID_2" )));
			enc_output.setExpirationDate(node.valueOf( "Expiration_Date" ).replace("T", " "));
			if(node.valueOf( "Lot_ID_1" ).equals("1"))
				enc_output.setInstrumentModel(Plex100_v1_5);
			else if(node.valueOf( "Lot_ID_1" ).equals("0"))
				enc_output.setInstrumentModel(Plex100_v1);
			else
				enc_output.setInstrumentModel(Plex100_v1);
			
			//
			double[] signal_value = new double[8];
			double[] n1_value = new double[8];
			double[] n2_value = new double[8];
			List<Node> nodes = document.selectNodes("/TbProtocol/Panel/BeadsConc/TbBead");
			for(Node node_sub : nodes) {
				System.out.println("Current Element :" + node_sub.getName());
				
				System.out.println("Barcode_Number : " + node_sub.valueOf("Barcode_Number"));
				System.out.println("Signal_value : " + node_sub.valueOf("Signal_value"));
				System.out.println("N1 : " + node_sub.valueOf("N1"));
				System.out.println("N2 : " + node_sub.valueOf("N2"));
				
				int idx = Integer.parseInt(node_sub.valueOf("Barcode_Number"));
				if(idx<8) {
					
					String signal = node_sub.valueOf("Signal_value");
					String n1 = node_sub.valueOf("N1").isEmpty()?(new String("0")):node_sub.valueOf("N1");
					String n2 = node_sub.valueOf("N2");
					String test = new String(signal + "," + n1 + "," + n2);
					System.out.println(test);
					
					// set enc information
					signal_value[idx] = Double.parseDouble(signal);
					n1_value[idx] = Double.parseDouble(n1);
					n2_value[idx] = Double.parseDouble(n2);
				}
			}
			enc_output.setSignalValue(signal_value);
			enc_output.setLowerLimit(n1_value);
			enc_output.setUpperLimit(n2_value);
			
			return enc_output;
			
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return null;
	}
	
	public CalibrationEnc getCalibrationENC(String filepath) {
		return xmlParser(CalibrationEnc_Decode(filepath));
	}

	// .dll library interface define
	public interface iDecodeCalibrationENC extends Library {
		public String DecodeCalibrationENC_Function(String filename); 
	}
	
	public static void main(String[] args) throws Exception{
		
		System.out.println("Calibration ENC Read Test");
		
		String filepath = "C:\\Alie_DataDir\\work_data\\PMS1\\Doc\\CAL-00094-0.enc";

		CalibrationEncDecode obj = new CalibrationEncDecode();
		
		String output_context = obj.CalibrationEnc_Decode(filepath);
		
		System.out.println(output_context);
		
		obj.xmlParser(output_context);
	}
	
	
}
