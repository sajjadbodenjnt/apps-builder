package com.pocketpilot.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private LinearLayout messages;
    private EditText input, endpoint;
    private TextView status;
    private Button send;
    private final JSONArray history = new JSONArray();

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private void addBubble(String value, boolean user) {
        TextView b = text(value, 15, Color.WHITE);
        b.setPadding(dp(14),dp(10),dp(14),dp(10));
        b.setBackgroundColor(Color.rgb(user?20:25,user?105:57,user?65:43));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2,-2);
        p.gravity = user ? Gravity.RIGHT : Gravity.LEFT;
        p.bottomMargin = dp(9); p.leftMargin=dp(4); p.rightMargin=dp(4);
        messages.addView(b,p);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7,19,15));
        getWindow().setNavigationBarColor(Color.rgb(7,19,15));
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(16),dp(14),dp(16),dp(10)); root.setBackgroundColor(Color.rgb(7,19,15));
        TextView title=text("✦  PocketPilot AI",24,Color.rgb(57,229,140)); title.setTypeface(null,Typeface.BOLD);
        root.addView(title);
        TextView sub=text("GEMMA 1B · ON-DEVICE LOCAL SERVER",10,Color.LTGRAY); sub.setPadding(0,dp(4),0,dp(12)); root.addView(sub);
        endpoint=new EditText(this); endpoint.setSingleLine(true); endpoint.setText("http://127.0.0.1:8080");
        endpoint.setHint("llama.cpp server URL"); endpoint.setTextColor(Color.WHITE); endpoint.setHintTextColor(Color.GRAY);
        root.addView(endpoint,new LinearLayout.LayoutParams(-1,dp(48)));
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
        Button check=new Button(this); check.setText("Test connection"); bar.addView(check);
        status=text("Not connected",12,Color.YELLOW); status.setPadding(dp(8),0,0,0); bar.addView(status); root.addView(bar);
        ScrollView scroll=new ScrollView(this); messages=new LinearLayout(this); messages.setOrientation(1);
        messages.setPadding(0,dp(10),0,dp(10)); scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addBubble("Hello! Start the Gemma 1B server in Termux, then tap Test connection.",false);
        LinearLayout composer=new LinearLayout(this); composer.setGravity(Gravity.CENTER_VERTICAL);
        input=new EditText(this); input.setHint("Message your AI…"); input.setTextColor(Color.WHITE); input.setHintTextColor(Color.GRAY);
        composer.addView(input,new LinearLayout.LayoutParams(0,dp(54),1));
        send=new Button(this); send.setText("SEND"); composer.addView(send); root.addView(composer);
        setContentView(root);
        check.setOnClickListener(v -> testConnection());
        send.setOnClickListener(v -> sendMessage(scroll));
    }
    private String base() { String s=endpoint.getText().toString().trim(); while(s.endsWith("/"))s=s.substring(0,s.length()-1); return s; }
    private JSONObject request(String path, JSONObject body) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(base()+path).openConnection();
        c.setConnectTimeout(12000); c.setReadTimeout(120000); c.setRequestMethod(body==null?"GET":"POST");
        if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes(StandardCharsets.UTF_8));}}
        int code=c.getResponseCode(); InputStream stream=code>=200&&code<300?c.getInputStream():c.getErrorStream();
        ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n; while((n=stream.read(buf))!=-1)out.write(buf,0,n);
        String result=out.toString("UTF-8"); c.disconnect(); if(code<200||code>=300)throw new Exception("HTTP "+code+": "+result);
        return new JSONObject(result);
    }
    private void testConnection(){
        status.setText("Checking…");
        io.execute(()->{try{request("/v1/models",null);runOnUiThread(()->status.setText("Connected ✓"));}catch(Exception e){runOnUiThread(()->status.setText("Offline: "+e.getMessage()));}});
    }
    private void sendMessage(ScrollView scroll){
        String prompt=input.getText().toString().trim(); if(prompt.isEmpty())return;
        input.setText(""); addBubble(prompt,true); send.setEnabled(false);
        io.execute(()->{try{
            history.put(new JSONObject().put("role","user").put("content",prompt));
            JSONObject payload=new JSONObject().put("model","gemma-1b").put("messages",history).put("temperature",0.7).put("max_tokens",512);
            JSONObject result=request("/v1/chat/completions",payload);
            String answer=result.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","No answer");
            history.put(new JSONObject().put("role","assistant").put("content",answer));
            runOnUiThread(()->{addBubble(answer,false);send.setEnabled(true);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));});
        }catch(Exception e){runOnUiThread(()->{addBubble("Connection error: "+e.getMessage(),false);send.setEnabled(true);});}});
    }
    @Override protected void onDestroy(){super.onDestroy();io.shutdownNow();}
}
