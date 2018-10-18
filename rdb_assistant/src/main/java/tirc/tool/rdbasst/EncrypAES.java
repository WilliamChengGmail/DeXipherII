package tirc.tool.rdbasst;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Security;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class EncrypAES {

    // KeyGenerator 提供對稱密鑰生成器的功能，支持各種演算法
    private KeyGenerator keygen;
    // SecretKey 負責保存對稱密鑰
    private SecretKey deskey;
    // Cipher 負責完成加密或解密工作
    private Cipher c;
    //該字節數組負責保存加密的結果
    private byte[] cipherByte;

    public EncrypAES(String key)
    {
        try {
	    	Security.addProvider( Security.getProvider("SunJCE"));
	        // 實例化支持 AES 演算法的密鑰生成器(演算法名稱命名需按規定，否則拋出異常)
	        //keygen = KeyGenerator.getInstance("AES");
	        //生成密鑰
	        deskey = new SecretKeySpec(key.getBytes(), "AES");
	        //deskey = keygen.generateKey();
	        //生成 Cipher 物件,指定其支持的 AES 演算法
	        c = Cipher.getInstance("AES");
        } catch (Exception ex){
        	ex.printStackTrace();
        }
    }

    public String encryptor(String str)
        throws InvalidKeyException, IllegalBlockSizeException,
               BadPaddingException
    {
        // 根據密鑰，對 Cipher 物件進行初始化，ENCRYPT_MODE 表示加密模式
        c.init(Cipher.ENCRYPT_MODE, deskey);
        byte[] src = str.getBytes();
        // 加密，結果保存進 cipherByte
        cipherByte = c.doFinal(src);
        return byteArrayToHex(cipherByte);
    }

    public String decryptor(String str)
        throws InvalidKeyException, IllegalBlockSizeException,
               BadPaddingException
    {
        // 根據密鑰，對 Cipher 物件進行初始化，DECRYPT_MODE 表示加密模式
        c.init(Cipher.DECRYPT_MODE, deskey);
        cipherByte = c.doFinal(hexSToByteArray(str));
        return new String(cipherByte);
    }
    
    public static String byteArrayToHex(byte[] a) {
	   StringBuilder sb = new StringBuilder(a.length * 2);
	   for(byte b: a)
	      sb.append(String.format("%02x", b & 0xff));
	   return sb.toString();
	}
    
    public static byte[] hexSToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

    public static void main(String[] args) throws Exception {
        EncrypAES de1 = new EncrypAES("B9D4H2t1m6y7G5S7");
        String msg ="123456";
        String result1 = de1.encryptor(msg);
        String result2 = de1.decryptor(result1);
        //byte[] decontent = de1.decryptor(encontent);
        System.out.println("明文是:" + msg);
        System.out.println("加密後:" + result1);
        System.out.println("解密後:" + result2);
    }
}
