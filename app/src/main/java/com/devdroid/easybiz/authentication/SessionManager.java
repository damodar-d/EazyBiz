package com.devdroid.easybiz.authentication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.devdroid.easybiz.crypto.KeyStoreCrypto;

import java.security.GeneralSecurityException;


public class SessionManager {

    private final String AUTH_PREF_NAME = "auth";
    private final String ENCRYPTED_ACCESS_TOKEN_KEY_ALIAS = "access_token_enc";
    private final String ENCRYPTED_ACCESS_TOKEN_EXPIRES_AT_ALIAS = "access_token_enc";
    private final String REFRESH_TOKEN_KEY_ALIAS = "refresh_token";

    private final String REFRESH_TOKEN_EXPIRES_AT_KEY_ALIAS = "refresh_token_expires_at";
    private SharedPreferences authPreferences;
    private final KeyStoreCrypto crypto;

    public static SessionManager sessionManager;

    private String accessToken;
    private String refreshToken;
    public long accessTokenExpiresAt;
    public long refreshTokenExpiresAt;

    public static SessionManager getInstance(Context context){
        if(sessionManager == null){
            synchronized (SessionManager.class){
                return new SessionManager(context);
            }
        }
        return sessionManager;
    }

    private SessionManager(Context context) {
        this.authPreferences = context.getApplicationContext().getSharedPreferences(AUTH_PREF_NAME,Context.MODE_PRIVATE);
        this.crypto = new KeyStoreCrypto(ENCRYPTED_ACCESS_TOKEN_KEY_ALIAS);
    }

    public void saveToken(String accessTokenPT, long accessTokenExpiresAt, String refreshTokenPT, long refreshTokenExpiresAt){

        if(accessToken==null || refreshToken ==null){
            throw new IllegalArgumentException("tokens cannot be null");
        }
        this.accessToken = accessTokenPT;
        this.refreshToken = refreshTokenPT;
        this.accessTokenExpiresAt = accessTokenExpiresAt;
        this.refreshTokenExpiresAt = refreshTokenExpiresAt;

        String encryptedAccessToken = null;
        try {
            encryptedAccessToken = crypto.encrypt(accessToken);
        }
        catch (GeneralSecurityException e){

        }
        authPreferences.edit()
                .putString(ENCRYPTED_ACCESS_TOKEN_KEY_ALIAS,encryptedAccessToken)
                .putLong(ENCRYPTED_ACCESS_TOKEN_EXPIRES_AT_ALIAS,accessTokenExpiresAt)
                .apply();

    }

    public synchronized String getAccessToken(){
        return this.authPreferences.getString(ENCRYPTED_ACCESS_TOKEN_KEY_ALIAS,"access_token");
    }

    public String getRefreshToken(){
        return this.authPreferences.getString(REFRESH_TOKEN_KEY_ALIAS,"refresh_token");
    }

    public boolean isLoggedIn(){
        return this.authPreferences.getString(ENCRYPTED_ACCESS_TOKEN_KEY_ALIAS, "access_token").equals("access_token");
    }

    public void clearAuthData(){
        this.authPreferences.edit().clear().apply();
    }


    public static void signOut(Activity activity){
//        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }
}
