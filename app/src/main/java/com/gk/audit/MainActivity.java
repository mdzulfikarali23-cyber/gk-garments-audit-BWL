package com.gk.audit;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    EditText bwl, line, machine, batch, issue, auditor;
    TextView records, count;
    SharedPreferences prefs;
    JSONArray data;

    int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
    TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(0xff172b4d); return t;
    }
    EditText field(String hint) {
        EditText e = new EditText(this); e.setSingleLine(false); e.setHint(hint);
        e.setTextSize(15); e.setPadding(dp(12), dp(8), dp(12), dp(8));
        return e;
    }
    void add(LinearLayout box, View v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8); box.addView(v, p);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("gk_audit", MODE_PRIVATE);
        try { data = new JSONArray(prefs.getString("records", "[]")); } catch(Exception e) { data = new JSONArray(); }
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(18), dp(20), dp(18), dp(24)); root.setBackgroundColor(0xfff3f6fb);
        scroll.addView(root); setContentView(scroll);

        TextView title = text("GK GARMENTS AUDIT", 23, true);
        title.setTextColor(0xff123b68); title.setGravity(Gravity.CENTER);
        add(root, title);
        TextView sub = text("BWL Production Quality Monitoring", 14, false);
        sub.setGravity(Gravity.CENTER); add(root, sub);
        count = text("", 16, true); count.setPadding(0,dp(12),0,dp(8)); add(root,count);

        bwl=field("BWL No. (e.g. BWL-01 / BWL-02)"); add(root,bwl);
        line=field("Line No."); add(root,line);
        machine=field("Machine No."); add(root,machine);
        batch=field("Batch Card / Batch No."); add(root,batch);
        auditor=field("Auditor Name"); add(root,auditor);
        issue=field("Audit Finding / Defect Details"); issue.setMinLines(3); add(root,issue);

        Button save = new Button(this); save.setText("SAVE AUDIT RECORD");
        add(root,save);
        save.setOnClickListener(v -> saveRecord());

        Button clear = new Button(this); clear.setText("CLEAR FORM"); add(root,clear);
        clear.setOnClickListener(v -> { bwl.setText(""); line.setText(""); machine.setText(""); batch.setText(""); auditor.setText(""); issue.setText(""); });

        add(root, text("SAVED AUDIT RECORDS",18,true));
        records = text("",14,false); records.setPadding(dp(12),dp(12),dp(12),dp(12));
        records.setBackgroundColor(0xffffffff); add(root,records);
        refresh();
    }
    void saveRecord() {
        String b=bwl.getText().toString().trim(), l=line.getText().toString().trim();
        String m=machine.getText().toString().trim(), ba=batch.getText().toString().trim();
        String au=auditor.getText().toString().trim(), is=issue.getText().toString().trim();
        if (b.isEmpty() || l.isEmpty() || m.isEmpty() || is.isEmpty()) {
            Toast.makeText(this,"BWL, Line, Machine এবং Finding পূরণ করুন",Toast.LENGTH_LONG).show(); return;
        }
        try {
            JSONObject o=new JSONObject();
            o.put("date", new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
            o.put("bwl",b); o.put("line",l); o.put("machine",m); o.put("batch",ba); o.put("auditor",au); o.put("issue",is);
            data.put(o); prefs.edit().putString("records",data.toString()).apply();
            issue.setText(""); refresh();
            Toast.makeText(this,"Audit record saved",Toast.LENGTH_SHORT).show();
        } catch(Exception e) { Toast.makeText(this,"Save failed",Toast.LENGTH_SHORT).show(); }
    }
    void refresh() {
        count.setText("Total Saved Findings: " + data.length());
        StringBuilder s=new StringBuilder();
        for(int i=data.length()-1;i>=0;i--) {
            JSONObject o=data.optJSONObject(i); if(o==null) continue;
            s.append("Date: ").append(o.optString("date")).append("\n")
             .append(o.optString("bwl")).append(" | Line ").append(o.optString("line"))
             .append(" | Machine ").append(o.optString("machine")).append("\n")
             .append("Batch: ").append(o.optString("batch")).append("\n")
             .append("Auditor: ").append(o.optString("auditor")).append("\n")
             .append("Finding: ").append(o.optString("issue")).append("\n")
             .append("--------------------------------\n");
        }
        records.setText(s.length()==0 ? "No audit records yet." : s.toString());
    }
}
