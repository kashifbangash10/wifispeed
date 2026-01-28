package com.nextguidance.wifiandroidinternetspeedtest5g.Constant;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.nextguidance.wifiandroidinternetspeedtest5g.FastException;

import java.util.ArrayList;
import java.util.List;


public class FastSave {
    private static FastSave instance;
    private static SharedPreferences mSharedPreferences;

    private FastSave() {
    }

    public static void init(Context context) {
        mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static FastSave getInstance() {
        if (instance == null) {
            validateInitialization();
            synchronized (FastSave.class) {
                if (instance == null) {
                    instance = new FastSave();
                }
            }
        }
        return instance;
    }

    public void saveInt(String str, int i) {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putInt(str, i);
        edit.apply();
    }

    public int getInt(String str, int i) {
        return isKeyExists(str) ? mSharedPreferences.getInt(str, i) : i;
    }

    public void saveBoolean(String str, boolean z) {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putBoolean(str, z);
        edit.apply();
    }

    public boolean getBoolean(String str, boolean z) {
        return isKeyExists(str) ? mSharedPreferences.getBoolean(str, z) : z;
    }

    public void saveFloat(String str, float f) {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putFloat(str, f);
        edit.apply();
    }

    public float getFloat(String str, float f) {
        return isKeyExists(str) ? mSharedPreferences.getFloat(str, f) : f;
    }

    public void saveLong(String str, long j) {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putLong(str, j);
        edit.apply();
    }

    public long getLong(String str, long j) {
        return isKeyExists(str) ? mSharedPreferences.getLong(str, j) : j;
    }

    public void saveString(String str, String str2) {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putString(str, str2);
        edit.apply();
    }

    public String getString(String str, String str2) {
        return isKeyExists(str) ? mSharedPreferences.getString(str, str2) : str2;
    }

    public <T> void saveObject(String str, T t) {
        String json = new Gson().toJson(t);
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putString(str, json);
        edit.apply();
    }

    public <T> T getObject(String str, Class<T> cls) {
        String string;
        if (!isKeyExists(str) || (string = mSharedPreferences.getString(str, null)) == null) {
            return null;
        }
        return (T) new Gson().fromJson(string, (Class<Object>) cls);
    }

    public <T> void saveObjectsList(String str, List<T> list) {
        String json = new Gson().toJson(list);
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putString(str, json);
        edit.apply();
    }

    public <T> List<T> getObjectsList(String str, Class<T> cls) {
        String string;
        if (!isKeyExists(str) || (string = mSharedPreferences.getString(str, null)) == null) {
            return null;
        }
        ArrayList arrayList = (ArrayList) new Gson().fromJson(string, new TypeToken<List<T>>() { // from class: com.appizona.yehiahd.fastsave.FastSave.1
        }.getType());
        ArrayList arrayList2 = new ArrayList();
        for (int i = 0; i < arrayList.size(); i++) {
            arrayList2.add(new Gson().fromJson(String.valueOf(arrayList.get(i)), (Class<Object>) cls));
        }
        return arrayList2;
    }

    public void clearSession() {
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.clear();
        edit.apply();
    }

    public boolean deleteValue(String str) {
        if (isKeyExists(str)) {
            SharedPreferences.Editor edit = mSharedPreferences.edit();
            edit.remove(str);
            edit.apply();
            return true;
        }
        return false;
    }

    private static void validateInitialization() {
        if (mSharedPreferences == null) {
            throw new FastException("FastSave Library must be initialized inside your application class by calling FastSave.init(getApplicationContext)");
        }
    }

    public boolean isKeyExists(String str) {
        if (mSharedPreferences.getAll().containsKey(str)) {
            return true;
        }
        Log.e("FastSave", "No element founded in sharedPrefs with the key " + str);
        return false;
    }
}
