package com.runzone;

import android.net.Uri;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

/**
 * Direct Strava OAuth from the phone, no broker. Strava has no public-client flow, so the
 * client ID and secret of the owner's own Strava API app are compiled into personal builds
 * (gradle properties stravaClientId / stravaClientSecret, never committed).
 * The Strava app's Authorization Callback Domain must be "localhost".
 */
final class StravaAuth {
    static final String CALLBACK="runzone://localhost/strava";
    static boolean configured(){return !BuildConfig.STRAVA_CLIENT_ID.trim().isEmpty()&&!BuildConfig.STRAVA_CLIENT_SECRET.trim().isEmpty();}
    private static String enc(String v){try{return URLEncoder.encode(v,"UTF-8");}catch(java.io.UnsupportedEncodingException e){throw new AssertionError(e);}}
    static String authorize(String state){
        return "https://www.strava.com/oauth/mobile/authorize?client_id="+enc(BuildConfig.STRAVA_CLIENT_ID)+"&redirect_uri="+enc(CALLBACK)
            +"&response_type=code&approval_prompt=auto&scope=activity%3Awrite&state="+enc(state);
    }
    /** Validates the callback and returns its authorization code. */
    static String code(Uri uri,String expectedState,long expires,long now){
        if(!"runzone".equals(uri.getScheme())||!"localhost".equals(uri.getHost())||!"/strava".equals(uri.getPath()))throw new IllegalArgumentException();
        if(expires<=now||uri.getQueryParameter("error")!=null)throw new IllegalArgumentException();
        if(!expectedState.equals(uri.getQueryParameter("state")))throw new IllegalArgumentException();
        String scope=uri.getQueryParameter("scope");
        if(scope==null||!Arrays.asList(scope.split("[ ,]+")).contains("activity:write"))throw new IllegalArgumentException();
        String code=uri.getQueryParameter("code");if(code==null||code.isEmpty())throw new IllegalArgumentException();
        return code;
    }
    static SyncHttp.Response token(String grant,String field,String value)throws java.io.IOException{
        String form="client_id="+enc(BuildConfig.STRAVA_CLIENT_ID)+"&client_secret="+enc(BuildConfig.STRAVA_CLIENT_SECRET)+"&grant_type="+grant+"&"+field+"="+enc(value);
        return SyncHttp.request("https://www.strava.com/oauth/token","POST",Collections.singletonMap("Content-Type","application/x-www-form-urlencoded"),form.getBytes(StandardCharsets.UTF_8));
    }
    static JSONObject tokens(SyncHttp.Response r,String oldRefresh)throws Exception{
        JSONObject j=r.json();if(j.optString("access_token").isEmpty())throw new java.io.IOException();
        return new JSONObject().put("access_token",j.getString("access_token")).put("refresh_token",j.optString("refresh_token",oldRefresh))
            .put("expires_at",j.optLong("expires_at",System.currentTimeMillis()/1000+3600)).put("direct",true);
    }
}
