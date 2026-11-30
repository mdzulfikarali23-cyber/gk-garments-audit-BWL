package com.gk.audit;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  EditText line,machine,batch,auditor,finding,responsible;
  TextView count,history;
  LinearLayout root;
  JSONArray records;
  ArrayList<Uri> batchPhotos=new ArrayList<>(), findingPhotos=new ArrayList<>();
  boolean english=false, admin=true;
  static final int PICK_BATCH=11, PICK_FINDING=12;
  int d(int n){return (int)(n*getResources().getDisplayMetrics().density);}
  String t(String bn,String en){return english?en:bn;}
  TextView label(String s,int size,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(0xff142b4d);if(bold)v.setTypeface(null,1);return v;}
  void add(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=d(9);root.addView(v,p);}
  EditText input(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(15);e.setPadding(d(12),d(8),d(12),d(8));return e;}
  Button button(String s){Button b=new Button(this);b.setText(s);return b;}
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff102d63);
    try{records=new JSONArray(getPreferences(0).getString("records","[]"));}catch(Exception e){records=new JSONArray();}
    showSetup();
  }
  void base(String title){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(d(17),d(18),d(17),d(26));root.setBackgroundColor(0xfff2f5fa);sc.addView(root);setContentView(sc);
    TextView h=label("▣  BWL-02 AUDIT REPORT",22,true);h.setTextColor(0xff123b68);h.setGravity(Gravity.CENTER);add(h);
    TextView sub=label("GARMENTS QUALITY & AUDIT MANAGEMENT",11,true);sub.setGravity(Gravity.CENTER);add(sub);add(label(title,18,true));
  }
  void showSetup(){base(t("সেটিংস","SETUP"));
    Spinner lang=new Spinner(this);lang.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"বাংলা","English"}));lang.setSelection(0);add(label(t("ভাষা / Language","Language / ভাষা"),14,true));add(lang);
    Spinner role=new Spinner(this);role.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Admin","Auditor"}));add(label(t("ব্যবহারকারীর ধরন","User role"),14,true));add(role);
    add(actionButton(t("অ্যাপে প্রবেশ করুন","CONTINUE"),v->{english=lang.getSelectedItemPosition()==1;admin=role.getSelectedItemPosition()==0;showForm();}));
  }
  interface Click{void run(View v);} Button actionButton(String title,Click c){Button b=button(title);b.setOnClickListener(c::run);return b;}
  void showForm(){base(t("নতুন অডিট রিপোর্ট","NEW AUDIT REPORT"));
    count=label("",14,true);add(count);count.setText(t("মোট সংরক্ষিত রিপোর্ট: ","Total saved reports: ")+records.length());
    line=input(t("Line Number","Line Number"));add(line);
    machine=input(t("Machine Number","Machine Number"));add(machine);
    batch=input(t("Batch Card / Batch Number","Batch Card / Batch Number"));add(batch);
    auditor=input(t("Auditor Name","Auditor Name"));add(auditor);
    responsible=input(t("Responsible Person","Responsible Person"));add(responsible);
    finding=input(t("Finding-এর বিস্তারিত লিখুন","Enter finding details"));finding.setMinLines(4);add(finding);
    add(actionButton(t("ব্যাচকার্ডের ছবি যোগ করুন","ADD BATCH CARD PHOTOS"),v->pick(PICK_BATCH)));
    add(actionButton(t("ফাইন্ডিংয়ের ছবি যোগ করুন","ADD FINDING PHOTOS"),v->pick(PICK_FINDING)));
    add(label(t("Batch Card ছবি: ","Batch Card photos: ")+batchPhotos.size()+"   |   "+t("Finding ছবি: ","Finding photos: ")+findingPhotos.size(),13,false));
    add(actionButton(t("রিপোর্ট সংরক্ষণ","SAVE REPORT"),v->save()));
    add(actionButton(t("রিপোর্ট হিস্ট্রি দেখুন","VIEW REPORT HISTORY"),v->showHistory()));
    add(actionButton(t("PDF তৈরি / প্রিন্ট / শেয়ার","CREATE PDF / PRINT / SHARE"),v->choosePdf()));
    if(!admin)add(label(t("Auditor: রিপোর্ট তৈরি ও সংরক্ষণ করতে পারবেন।","Auditor: can create and save reports."),12,false));
  }
  void pick(int code){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,code);}
  @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null)return;ArrayList<Uri> dest=req==PICK_BATCH?batchPhotos: findingPhotos;
    if(data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++)addUri(dest,data.getClipData().getItemAt(i).getUri());}else if(data.getData()!=null)addUri(dest,data.getData());
    Toast.makeText(this,t("ছবি যোগ হয়েছে","Photos added"),Toast.LENGTH_SHORT).show();
  }
  void addUri(ArrayList<Uri> list,Uri u){try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}list.add(u);}
  void save(){if(line.getText().toString().trim().isEmpty()||machine.getText().toString().trim().isEmpty()||finding.getText().toString().trim().isEmpty()){Toast.makeText(this,t("Line, Machine ও Finding পূরণ করুন","Enter Line, Machine and Finding"),Toast.LENGTH_LONG).show();return;}
    try{JSONObject o=new JSONObject();o.put("date",new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date()));o.put("line",line.getText());o.put("machine",machine.getText());o.put("batch",batch.getText());o.put("auditor",auditor.getText());o.put("responsible",responsible.getText());o.put("finding",finding.getText());o.put("batchPhotos",uris(batchPhotos));o.put("findingPhotos",uris(findingPhotos));records.put(o);getPreferences(0).edit().putString("records",records.toString()).apply();Toast.makeText(this,t("রিপোর্ট সংরক্ষণ হয়েছে","Report saved"),Toast.LENGTH_SHORT).show();batchPhotos.clear();findingPhotos.clear();showForm();
    }catch(Exception e){Toast.makeText(this,"Save error: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
  JSONArray uris(ArrayList<Uri> a){JSONArray j=new JSONArray();for(Uri u:a)j.put(u.toString());return j;}
  void showHistory(){base(t("রিপোর্ট হিস্ট্রি","REPORT HISTORY"));for(int i=records.length()-1;i>=0;i--){JSONObject o=records.optJSONObject(i);if(o==null)continue;add(label(o.optString("date")+"\nLine "+o.optString("line")+" | Machine "+o.optString("machine")+"\nBatch: "+o.optString("batch")+"\nFinding: "+o.optString("finding"),14,false));}
    add(actionButton(t("ফিরে যান","BACK"),v->showForm()));}
  void choosePdf(){if(records.length()==0){Toast.makeText(this,t("আগে রিপোর্ট সংরক্ষণ করুন","Save a report first"),Toast.LENGTH_SHORT).show();return;}String[] opts={t("সর্বশেষ রিপোর্ট","Latest report"),t("সব রিপোর্ট","All reports")};new AlertDialog.Builder(this).setTitle(t("PDF নির্বাচন","Choose PDF")).setItems(opts,(a,w)->makePdf(w==1)).show();}
  void makePdf(boolean all){PdfDocument pdf=new PdfDocument();int start=all?0:records.length()-1;int end=records.length()-1;int pageNo=0;
    for(int i=start;i<=end;i++){JSONObject o=records.optJSONObject(i);if(o==null)continue;PdfDocument.PageInfo pi=new PdfDocument.PageInfo.Builder(595,842,++pageNo).create();PdfDocument.Page p=pdf.startPage(pi);Canvas c=p.getCanvas();Paint paint=new Paint(3);paint.setColor(0xff102d63);paint.setTextSize(23);paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));c.drawText("BWL-02 Audit Report",40,55,paint);paint.setColor(0xff222222);paint.setTextSize(13);paint.setTypeface(Typeface.DEFAULT);
      String[] lines={"Date: "+o.optString("date"),"Line: "+o.optString("line")+"    Machine: "+o.optString("machine"),"Batch: "+o.optString("batch"),"Auditor: "+o.optString("auditor"),"Responsible: "+o.optString("responsible"),"Finding:"};int y=95;for(String s:lines){c.drawText(s,40,y,paint);y+=24;}String f=o.optString("finding");for(int k=0;k<f.length();k+=75){c.drawText(f.substring(k,Math.min(k+75,f.length())),40,y,paint);y+=19;}
      y+=20; y=drawImages(c,paint,o.optJSONArray("batchPhotos"),"Batch Card Photos",y);drawImages(c,paint,o.optJSONArray("findingPhotos"),"Finding Photos",y);pdf.finishPage(p);}
    try{File dir=new File(getCacheDir(),"shared");dir.mkdirs();File file=new File(dir,"BWL-02-Audit-Report.pdf");FileOutputStream out=new FileOutputStream(file);pdf.writeTo(out);out.close();pdf.close();Uri uri=FileProvider.getUriForFile(this,getPackageName()+".provider",file);
      Intent share=new Intent(Intent.ACTION_SEND);share.setType("application/pdf");share.putExtra(Intent.EXTRA_STREAM,uri);share.putExtra(Intent.EXTRA_SUBJECT,"BWL-02 Audit Report");share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(share,t("PDF শেয়ার / প্রিন্ট","Share / Print PDF")));
    }catch(Exception e){Toast.makeText(this,"PDF error: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
  int drawImages(Canvas c,Paint p,JSONArray arr,String title,int y){if(arr==null||arr.length()==0)return y;p.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));c.drawText(title,40,y,p);p.setTypeface(Typeface.DEFAULT);y+=15;
    for(int i=0;i<arr.length()&&y<760;i++){try{Uri u=Uri.parse(arr.getString(i));Bitmap b=android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(),u);Bitmap scaled=Bitmap.createScaledBitmap(b,150,110,true);c.drawBitmap(scaled,40+(i%3)*165,y+(i/3)*120,p);if(i%3==2)y+=120;}catch(Exception ignored){}}return y+125;}
}
