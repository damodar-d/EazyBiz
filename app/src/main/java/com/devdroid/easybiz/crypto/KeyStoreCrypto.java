package com.devdroid.easybiz.crypto;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class KeyStoreCrypto {

    private final String ENCRYPTION_METHOD = "AES/GCM/NoPadding";
    private static final String AUTHENTICATION_KEYSTORE_NAME = "authentication_keystore";
    private static final int KEY_SIZE_BITS = 256;
    private static final int IV_LENGTH_BYTES = 12;
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final int HEADER_LENGTH = 1 + IV_LENGTH_BYTES;
    private static final byte FORMAT_VERSION = 1;

    private String accessTokenKeyAlias;
    public KeyStoreCrypto(String accessTokenKeyAlias){

        if(accessTokenKeyAlias ==null|| accessTokenKeyAlias.isEmpty() ){
            throw new IllegalArgumentException("The key that identifies accessToken cannot be empty");
        }
        this.accessTokenKeyAlias = accessTokenKeyAlias;
    }

    public synchronized String encrypt(String plainText) throws GeneralSecurityException {

        String encryptedAccessToken = "";
        if(plainText==null || plainText.isEmpty()){
            throw new IllegalArgumentException("Invalid plainText provided");
        }

        Cipher cipher = Cipher.getInstance(ENCRYPTION_METHOD);
        cipher.init(Cipher.ENCRYPT_MODE,getOrCreateKeyFromKeyStore());

        byte[] initializationVector = cipher.getIV();
        if(initializationVector == null || initializationVector.length != IV_LENGTH_BYTES){
            throw new GeneralSecurityException("Invalid length of Initialization Vector");
        }

        byte[] encryptedText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        byte[]  outputVector = new byte[HEADER_LENGTH + encryptedText.length];
        outputVector[0]= FORMAT_VERSION;
        System.arraycopy(initializationVector,0,outputVector,1,IV_LENGTH_BYTES);
        System.arraycopy(encryptedText,0, outputVector,HEADER_LENGTH,encryptedText.length);

        encryptedAccessToken = Base64.encodeToString(outputVector,Base64.NO_WRAP);
        return encryptedAccessToken;
    }

    private SecretKey getOrCreateKeyFromKeyStore() throws GeneralSecurityException{

        SecretKey secretKey = getExistingKeyFromKeyStore();
        if(secretKey==null){
            secretKey = (SecretKey) generateKey();
        }

        return secretKey;
    }

    private SecretKey getExistingKeyFromKeyStore() throws GeneralSecurityException{
        KeyStore keyStore = loadKeyStore();
        Key accessTokenKey = keyStore.getKey(accessTokenKeyAlias,null);
        if(accessTokenKey == null){
            return null;
        }
        return (SecretKey) accessTokenKey;
    }

    private static KeyStore loadKeyStore() throws GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance(AUTHENTICATION_KEYSTORE_NAME);
        try {
            keyStore.load(null);
        }
        catch (IOException e){
            throw new GeneralSecurityException("Android Keystore is unavailable on this device");
        }
        return keyStore;
    }

    public Key generateKey() throws GeneralSecurityException{
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                accessTokenKeyAlias,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build();

        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,ANDROID_KEYSTORE);
        generator.init(spec);
        SecretKey secretKey = generator.generateKey();
        return secretKey;
    }

    public synchronized String decrypt(String encryptedText) throws GeneralSecurityException {

        String decryptedAccessToken = "";
        if(encryptedText==null || encryptedText.isEmpty() ){
            throw new IllegalArgumentException("Invalid encrypted text provided");
        }

        return decryptedAccessToken;
    }
}
