package com.neonshift.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.time.LocalDate;
import java.util.*;

final class OrderCounter {
    private final SharedPreferences prefs;
    OrderCounter(Context context){prefs=context.getSharedPreferences("order-counter",Context.MODE_PRIVATE);}
    private JSONObject load()throws Exception{return new JSONObject(prefs.getString("days","{}"));}
    private static void validSize(String size){if(!Arrays.asList("small","medium","large").contains(size))throw new IllegalArgumentException("Tamanho de ordem inválido.");}
    synchronized JSONObject change(String size,boolean undo)throws Exception{return change(size,undo,LocalDate.now());}
    synchronized JSONObject change(String size,boolean undo,LocalDate today)throws Exception{
        JSONObject days=load();String date=today.toString();JSONObject day=days.optJSONObject(date);if(day==null)day=new JSONObject();
        if(undo){size=day.optString("undo");if(size.isEmpty())return snapshot(today);validSize(size);int count=day.optInt(size);if(count<=0)throw new IllegalArgumentException("Não há ordem para desfazer.");day.put(size,count-1);day.put("undo","");}
        else{validSize(size);int count=day.optInt(size);if(count<0||count>=1000000)throw new IllegalArgumentException("Limite de ordens atingido.");day.put(size,count+1);day.put("undo",size);}
        days.put(date,day);if(!prefs.edit().putString("days",days.toString()).commit())throw new IllegalStateException("Não foi possível salvar a ordem. Tente novamente.");return snapshot(today);
    }
    synchronized JSONObject snapshot()throws Exception{return snapshot(LocalDate.now());}
    synchronized JSONObject snapshot(LocalDate today)throws Exception{
        JSONObject days=load(),result=new JSONObject();JSONArray history=new JSONArray();List<String> dates=new ArrayList<>();Iterator<String> keys=days.keys();while(keys.hasNext())dates.add(keys.next());Collections.sort(dates,Collections.reverseOrder());
        for(String date:dates){JSONObject day=days.getJSONObject(date),entry=new JSONObject().put("date",date);int total=0;for(String size:new String[]{"small","medium","large"}){int n=day.optInt(size);if(n<0||n>1000000)throw new IllegalStateException("Não foi possível carregar as ordens.");entry.put(size,n);total+=n;}entry.put("total",total);if(total>0)history.put(entry);}
        JSONObject day=days.optJSONObject(today.toString());if(day==null)day=new JSONObject();result.put("date",today.toString());int total=0;for(String size:new String[]{"small","medium","large"}){int n=day.optInt(size);result.put(size,n);total+=n;}return result.put("total",total).put("canUndo",!day.optString("undo").isEmpty()).put("lastSize",day.optString("undo")).put("history",history);
    }
}
