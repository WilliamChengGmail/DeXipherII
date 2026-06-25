import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class DecryptTest {
    public static void main(String[] args) throws Exception {
        byte[] keyBytes = { (byte) 0xf2, (byte) 0x12, (byte) 0xc3, (byte) 0x66, (byte) 0xd2, (byte) 0x7f, (byte) 0x9c, (byte) 0x14
            ,(byte) 0x72, (byte) 0x64, (byte) 0xee, (byte) 0x1f, (byte) 0xda, (byte) 0xa3, (byte) 0xfa, (byte) 0x8d } ;
        String encryptedBase64 = "s5I3zIIkfTwbudHMdr6vQQ==";

        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);

        byte[] decodedBytes = Base64.getDecoder().decode(encryptedBase64);
        byte[] result = cipher.doFinal(decodedBytes);

        System.out.println("Decrypted Password: " + new String(result, "UTF-8"));
    }
}
