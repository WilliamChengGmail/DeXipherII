package tirc.ma.dexipher_crypto;

import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class EncryptAES {

	private static Base64.Decoder decoder = Base64.getDecoder();
    private static Base64.Encoder encoder = Base64.getEncoder();

    public static byte[] AESEncryptor(String data, byte[] key) {
    	
    	if(key.length!=16){
    		throw new RuntimeException("invalid AES key length (must be 16 bytes)");
    	}
    	
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
    		
    		byte[] enCodeFormat = secretKey.getEncoded();
    		SecretKeySpec seckey = new SecretKeySpec(enCodeFormat,"AES");
    		
    		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
    		cipher.init(Cipher.ENCRYPT_MODE, seckey);
    		
    		byte[] result = cipher.doFinal(data.getBytes("UTF-8"));
    		return result;
    	} catch (Exception e){
    		throw new RuntimeException("failed to encrypt data", e);
    	}
    }

    public static byte[] AESDecryptor(byte[] data, byte[] key) {
    	if(key.length!=16){
    		throw new RuntimeException("invalid AES key length (must be 16 bytes)");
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
    		throw new RuntimeException("failed to decrypt data", e);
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

    public static String AESBase64Encryptor( String src, byte[] key ) throws UnsupportedEncodingException  {
    	return base64Encode( AESEncryptor( src, key ) ) ;
    }

    public static  String AESBase64Decryptor( String src, byte[] key ) {
    	return new String( AESDecryptor( base64Decode(src), key ) );
    }
    
    public static byte[] KeyProduct(String key_src) throws UnsupportedEncodingException {
    	int len = key_src.length();
    	String str_tmp;
    	
    	if(len<16) {
    		str_tmp = "";
    		while(str_tmp.length()<16) {
    			str_tmp = str_tmp.concat(key_src);
    		}
    		str_tmp = str_tmp.substring(0, 16);
    		return str_tmp.getBytes("US-ASCII");
    	}
    	else if(len>16) {
    		str_tmp = key_src.substring(0, 16);
    		return str_tmp.getBytes("US-ASCII");
    	}
    	else {
    		return key_src.getBytes("US-ASCII");
    	}
    }
    
    public static void main(String[] args) throws Exception {
        String msg ="Test information";
        byte[] key = "1111111111111111".getBytes( "US-ASCII" ) ;
        
        byte[] Test_Key = KeyProduct("12341234123412341234");
        
        String encode = EncryptAES.AESBase64Encryptor( msg, key );
        String decode = EncryptAES.AESBase64Decryptor( encode, key );
        System.out.println( "Origin String:" + msg );
        System.out.println( "Encrypt:" + encode );
        System.out.println( "Decrypt:" + decode );
    }
}
