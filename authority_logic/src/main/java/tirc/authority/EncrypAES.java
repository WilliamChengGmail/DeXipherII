package tirc.authority;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class EncrypAES {

    private static Base64.Decoder decoder = Base64.getDecoder();
    private static Base64.Encoder encoder = Base64.getEncoder();

    public static byte[] AESEncrytor(byte[] data, byte[] key) {
    	if(key.length!=16){
    		throw new RuntimeException("Invalid AES key length (must be 16 bytes)");
    	}
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
    		byte[] enCodeFormat = secretKey.getEncoded();
    		SecretKeySpec seckey = new SecretKeySpec(enCodeFormat,"AES");
    		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
    		cipher.init(Cipher.ENCRYPT_MODE, seckey);
    		byte[] result = cipher.doFinal(data);
    		return result;
    	} catch (Exception e){
    		throw new RuntimeException("encrypt fail!", e);
    	}
    }

    public static byte[] AESDecryptor(byte[] data, byte[] key) {
    	if(key.length!=16){
    		throw new RuntimeException("Invalid AES key length (must be 16 bytes)");
    	}
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
    		byte[] enCodeFormat = secretKey.getEncoded();
    		SecretKeySpec seckey = new SecretKeySpec(enCodeFormat,"AES");
    		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
    		cipher.init(Cipher.DECRYPT_MODE, seckey);
    		byte[] result = cipher.doFinal(data);
    		return result;
    	} catch (Exception e){
    		throw new RuntimeException("encrypt fail!", e);
    	}
    }


    public static String base64Encode( byte[] buff) {
    	return encoder.encodeToString( buff );
    }

    public static byte[] base64Decode( String str )  {
    	try {
			return decoder.decode( str.getBytes("UTF-8") ) ;
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e) ;
		}
    }

    public static String AESBase64Encrytor( String src, byte[] key )  {
    	try {
			return base64Encode( AESEncrytor( src.getBytes("UTF-8"), key ) ) ;
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e) ;
		}
    }

    public static  String AESBase64Decryptor( String src, byte[] key ) {
    	return new String( AESDecryptor( base64Decode(src), key ) );
    }

    public static void main(String[] args) throws Exception {
        String msg ="郭XX-搞笑相聲全集";
        byte[] key = "1111111111111111".getBytes( "US-ASCII" ) ;
        String encode = EncrypAES.AESBase64Encrytor( msg, key );
        String decode = EncrypAES.AESBase64Decryptor( encode, key );
        System.out.println( "原始字串:" + msg );
        System.out.println( "壓密後:" + encode );
        System.out.println( "解密碼:" + decode );
    }
}
