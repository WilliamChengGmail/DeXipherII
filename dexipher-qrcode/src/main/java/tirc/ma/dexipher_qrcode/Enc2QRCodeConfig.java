package tirc.ma.dexipher_qrcode;

import com.beust.jcommander.Parameter;
import com.beust.jcommander.validators.PositiveInteger;
import com.google.zxing.BarcodeFormat;

final class Enc2QRCodeConfig {

/*
  @Parameter(names = "--barcode_format",
      description = "Format to encode, from BarcodeFormat class. Not all formats are supported")
  BarcodeFormat barcodeFormat = BarcodeFormat.QR_CODE;
 */
	
  @Parameter(names = "--image_format",
      description = "Image output format, such as PNG, JPG, GIF")
  String imageFormat = "PNG";


  @Parameter(names = "--width",
      description = "Image width",
      validateWith = PositiveInteger.class)
  int width = 600;

  @Parameter(names = "--height",
      description = "Image height",
      validateWith = PositiveInteger.class)
  int height = 600;

/*
  @Parameter(names = "--error_correction_level",
      description = "Error correction level for the encoding")
  String errorCorrectionLevel = null;
*/
  @Parameter(names = "--help",
      description = "Prints this help message",
      help = true)
  boolean help;

  @Parameter(names = "--character",
	      description = "characters per image (includes header info)")
  int charSize = 1200;

  @Parameter(names = "--enc_name", description = "enc name")
  String encName = "test_enc";
  
  @Parameter(names = "--output", description = "output folder")
  String outputFolder = ".";

  @Parameter(description = "file", required = true)
  String encFilePath = "";

}
