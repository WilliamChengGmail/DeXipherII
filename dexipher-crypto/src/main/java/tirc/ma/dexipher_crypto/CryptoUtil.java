package tirc.ma.dexipher_crypto;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class CryptoUtil {
	private final static String D2_DATA_SEC_KEY = "dGTKK6rWLs4EifMU";
	
	public static String decrypt(String msg) throws UnsupportedEncodingException  {
        byte[] key = EncryptAES.KeyProduct(D2_DATA_SEC_KEY);        
        return EncryptAES.AESBase64Decryptor( msg, key );		
	}
	
	public static String encrypt(String msg) throws UnsupportedEncodingException {
        byte[] key = EncryptAES.KeyProduct(D2_DATA_SEC_KEY);        
        return EncryptAES.AESBase64Encryptor( msg, key );
	}
	
	public static String decryptFile(String srcFilePath) throws IOException {
		byte[] key = EncryptAES.KeyProduct(D2_DATA_SEC_KEY);        
		byte[] data = Files.readAllBytes(Paths.get(srcFilePath));
		return EncryptAES.AESBase64Decryptor(new String(data), key);
	}
	
	public static void decryptFile(String srcFilePath, String destFilePath) throws IOException  {
        byte[] key = EncryptAES.KeyProduct(D2_DATA_SEC_KEY);        
        byte[] data = Files.readAllBytes(Paths.get(srcFilePath));
        String decMsg = EncryptAES.AESBase64Decryptor(new String(data), key );
        Files.write(Paths.get(destFilePath), decMsg.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
	}
	
	public static void encryptFile(String srcFilePath, String destFilePath) throws IOException {
        byte[] key = EncryptAES.KeyProduct(D2_DATA_SEC_KEY);        
        byte[] data = Files.readAllBytes(Paths.get(srcFilePath));
        String msg = new String(data, StandardCharsets.UTF_8);
        String encMsg = EncryptAES.AESBase64Encryptor( msg, key ); 
        Files.write(Paths.get(destFilePath), encMsg.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
	}

	public static void encrypt(String msg, String destFilePath) throws IOException {		
		String encMsg = encrypt(msg);
        Files.write(Paths.get(destFilePath), encMsg.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
	}

}
