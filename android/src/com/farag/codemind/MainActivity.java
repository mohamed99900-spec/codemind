package com.farag.codemind;
import android.app.Activity;import android.content.ContentValues;import android.content.Intent;import android.graphics.Color;import android.net.Uri;import android.os.Build;import android.os.Bundle;import android.os.Environment;import android.provider.MediaStore;import android.util.Base64;import android.view.View;import android.view.Window;import android.webkit.*;import android.os.Message;import java.io.*;
public class MainActivity extends Activity {
 WebView wv; ValueCallback<Uri[]> cb; static final int REQ=7; AssetServer srv;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  Window w=getWindow();w.setStatusBarColor(Color.parseColor("#09090B"));w.setNavigationBarColor(Color.parseColor("#09090B"));
  wv=new WebView(this);wv.setBackgroundColor(Color.parseColor("#09090B"));setContentView(wv);
  WebSettings s=wv.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowFileAccessFromFileURLs(true);s.setAllowUniversalAccessFromFileURLs(true);s.setSupportMultipleWindows(true);s.setJavaScriptCanOpenWindowsAutomatically(true);s.setMediaPlaybackRequiresUserGesture(false);
  wv.addJavascriptInterface(new Object(){@JavascriptInterface public void save(String name,String b64,String mime){try{saveFile(name,Base64.decode(b64,Base64.DEFAULT),mime);}catch(Exception e){throw new RuntimeException(e);}}},"AndroidBridge");
  wv.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("file:"))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}});
  wv.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){if(cb!=null)cb.onReceiveValue(null);cb=c;try{startActivityForResult(p.createIntent(),REQ);}catch(Exception e){cb=null;return false;}return true;}
   @Override public boolean onCreateWindow(WebView v,boolean d,boolean g,Message m){WebView t=new WebView(MainActivity.this);t.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView x,WebResourceRequest r){try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}});((WebView.WebViewTransport)m.obj).setWebView(t);m.sendToTarget();return true;}});
  try{srv=new AssetServer(getAssets());int p=srv.start();wv.loadUrl("http://127.0.0.1:"+p+"/index.html");}catch(Exception e){wv.loadUrl("file:///android_asset/index.html");}}
 void saveFile(String name,byte[] d,String mime) throws Exception{
  if(Build.VERSION.SDK_INT>=29){ContentValues v=new ContentValues();v.put(MediaStore.Downloads.DISPLAY_NAME,name);v.put(MediaStore.Downloads.MIME_TYPE,mime);v.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS);Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);OutputStream o=getContentResolver().openOutputStream(u);o.write(d);o.close();}
  else{File dir=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);dir.mkdirs();FileOutputStream o=new FileOutputStream(new File(dir,name));o.write(d);o.close();}}
 @Override protected void onDestroy(){try{if(srv!=null)srv.stop();}catch(Exception e){}super.onDestroy();}
 @Override protected void onActivityResult(int r,int c,Intent i){if(r==REQ&&cb!=null){cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,i));cb=null;}}
 @Override public void onBackPressed(){wv.evaluateJavascript("(function(){var p=document.getElementById('pv');if(p&&p.classList.contains('open')){document.getElementById('pvx').click();return 1}var m=document.getElementById('mo');if(m&&m.classList.contains('open')){m.classList.remove('open');return 1}return 0})()",new ValueCallback<String>(){public void onReceiveValue(String v){if(!"1".equals(v))finish();}});}
}
