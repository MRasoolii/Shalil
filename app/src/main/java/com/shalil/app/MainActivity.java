package com.shalil.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.os.Handler;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import org.json.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    private final String PREF="shalil_data";
    private JSONArray products=new JSONArray(), invoices=new JSONArray();
    private LinearLayout page;
    private boolean persian=true, toman=false, dark=false;
    private final int BLUE=Color.rgb(28,116,224), BG=Color.rgb(241,248,253), INK=Color.rgb(20,39,76), MUTED=Color.rgb(99,119,145);
    private int background, surface, ink, muted;
    private String currency(){ return toman ? "تومان" : "ریال"; }
    private String tr(String fa,String en){ return persian?fa:en; }

    public void onCreate(Bundle b){ super.onCreate(b); load(); splash(); }
    private void splash(){
        LinearLayout root=vertical(); root.setGravity(Gravity.CENTER); root.setPadding(28,30,28,30); root.setBackgroundColor(Color.rgb(241,248,253));
        ImageView logo=new ImageView(this); logo.setImageResource(com.shalil.app.R.drawable.ic_shalil); logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams ip=lp(190,190); ip.setMargins(0,0,0,22); root.addView(logo,ip);
        TextView brand=label("شلیل",34,Color.rgb(20,39,76),true); brand.setGravity(Gravity.CENTER); root.addView(brand);
        TextView creator=label("created by Mohammad Rasooli",14,Color.rgb(99,119,145),false); creator.setGravity(Gravity.CENTER); creator.setPadding(0,12,0,3); root.addView(creator);
        TextView powered=label("powered by ChatGPT",13,Color.rgb(99,119,145),false); powered.setGravity(Gravity.CENTER); root.addView(powered);
        setContentView(root); new Handler().postDelayed(()->home(),2200);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){ super.onActivityResult(requestCode,resultCode,data); IntentResult result=IntentIntegrator.parseActivityResult(requestCode,resultCode,data); if(result!=null && result.getContents()!=null){ if(scannedBarcode!=null)scannedBarcode.setText(result.getContents()); } }
    private EditText scannedBarcode;
    private void load(){
        android.content.SharedPreferences p=getSharedPreferences(PREF,0);
        try { products=new JSONArray(p.getString("products","[]")); invoices=new JSONArray(p.getString("invoices","[]")); } catch(Exception e){}
        persian=p.getBoolean("fa",true); toman=p.getBoolean("toman",false); dark=p.getBoolean("dark",false);
    }
    private void save(){
        getSharedPreferences(PREF,0).edit().putString("products",products.toString()).putString("invoices",invoices.toString())
        .putBoolean("fa",persian).putBoolean("toman",toman).putBoolean("dark",dark).apply();
    }
    private GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private LinearLayout vertical(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    private LinearLayout horizontal(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w,int h){ return new LinearLayout.LayoutParams(w,h); }
    private void setup(String title){
        background=dark?Color.rgb(20,27,39):BG; surface=dark?Color.rgb(34,45,62):Color.WHITE;
        ink=dark?Color.WHITE:INK; muted=dark?Color.rgb(183,197,216):MUTED;
        page=vertical(); page.setPadding(16,12,16,18); page.setBackgroundColor(background);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.addView(page);
        setContentView(scroll);
        LinearLayout top=horizontal(); top.setPadding(2,5,2,12);
        ImageView mark=new ImageView(this); mark.setImageResource(R.drawable.ic_shalil); mark.setScaleType(ImageView.ScaleType.FIT_CENTER); top.addView(mark,lp(42,42));
        LinearLayout titles=vertical(); TextView brand=label("شلیل",21,ink,true); titles.addView(brand); TextView sub=label("Shalil  •  Store Management & POS",10,muted,false); titles.addView(sub);
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1); tp.setMargins(10,0,0,0); top.addView(titles,tp); page.addView(top);
        if(title!=null && !title.isEmpty()){ TextView h=label(title,22,ink,true); h.setPadding(2,7,2,14); page.addView(h); }
    }
    private TextView text(String s,int size){
        TextView t=label(s,size,ink,false); t.setPadding(6,9,6,9); page.addView(t); return t;
    }
    private Button btn(String s,Runnable r){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(15); b.setTextColor(ink);
        b.setBackground(shape(surface,22)); b.setElevation(2); b.setPadding(10,8,10,8);
        LinearLayout.LayoutParams p=lp(-1,-2); p.setMargins(0,5,0,7); page.addView(b,p); b.setOnClickListener(v->r.run()); return b;
    }
    private EditText field(String hint){
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setTextColor(ink); e.setHintTextColor(muted);
        e.setPadding(14,10,14,10); e.setBackground(shape(surface,14));
        LinearLayout.LayoutParams p=lp(-1,-2); p.setMargins(0,5,0,7); page.addView(e,p); return e;
    }
    private void home(){
        setup("");
        page.setPadding(16,10,16,18);
        LinearLayout header=horizontal(); header.setPadding(2,4,2,14);
        LinearLayout brand=vertical();
        brand.addView(label("شلیل",27,ink,true));
        brand.addView(label(tr("مدیریت فروشگاه و صندوق","Store Management & POS"),12,muted,false));
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView more=label("☰",25,ink,true); more.setGravity(Gravity.CENTER); header.addView(more,lp(46,48));
        more.setOnClickListener(v->settings()); page.addView(header);

        LinearLayout finance=vertical(); finance.setPadding(18,18,18,18);
        finance.setBackground(shape(dark?Color.rgb(10,55,51):Color.rgb(0,75,68),27)); finance.setElevation(5);
        finance.addView(label(tr("خالص طلب و بدهی","Net balance"),15,Color.rgb(225,239,232),false));
        TextView balance=label("۰ "+currency(),31,Color.WHITE,true); balance.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        balance.setPadding(0,8,0,10); finance.addView(balance);
        LinearLayout heads=horizontal();
        TextView debit=label(tr("بدهی شما","You owe"),13,Color.WHITE,true); debit.setGravity(Gravity.CENTER);
        TextView credit=label(tr("طلب شما","You are owed"),13,Color.rgb(221,183,104),true); credit.setGravity(Gravity.CENTER);
        heads.addView(debit,new LinearLayout.LayoutParams(0,-2,1)); heads.addView(credit,new LinearLayout.LayoutParams(0,-2,1)); finance.addView(heads);
        View line=new View(this); line.setBackgroundColor(Color.rgb(67,119,108)); finance.addView(line,lp(-1,1));
        addFinanceRow(finance,tr("حساب اشخاص","People accounts"),"۰","۰");
        addFinanceRow(finance,tr("اقساط","Installments"),"۰","۰");
        addFinanceRow(finance,tr("چک‌های در جریان","Pending checks"),"۰","۰");
        View line2=new View(this); line2.setBackgroundColor(Color.rgb(67,119,108)); finance.addView(line2,lp(-1,1));
        addFinanceRow(finance,tr("جمع","Total"),"۰","۰");
        View line3=new View(this); line3.setBackgroundColor(Color.rgb(67,119,108)); LinearLayout.LayoutParams lm=lp(-1,1); lm.setMargins(0,8,0,8); finance.addView(line3,lm);
        TextView salesTitle=label(tr("فروش و خرید امروز","Today's sales & purchases"),14,Color.WHITE,true); finance.addView(salesTitle);
        long todaySales=0; int todayCount=0;
        String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
        for(int i=0;i<invoices.length();i++){ JSONObject inv=invoices.optJSONObject(i); if(inv!=null && inv.optString("date").startsWith(today)){todaySales+=inv.optLong("total");todayCount++;}}
        addProgressRow(finance,tr("فروش خالص","Net sales"),todaySales+" "+currency(),0.72f,Color.rgb(218,178,99));
        addProgressRow(finance,tr("خرید خالص","Net purchases"),"۰ "+currency(),0.08f,Color.rgb(218,178,99));
        finance.addView(label(tr("جمع خالص ماه صفر است","Monthly net total is zero"),12,Color.rgb(206,224,217),false));
        LinearLayout.LayoutParams fp=lp(-1,-2); fp.setMargins(0,0,0,22); page.addView(finance,fp);

        addHomeSection(tr("سررسیدهای پیش‌رو","Upcoming due dates"),tr("چک‌های ماه: برگه","This month's checks"),tr("سررسید چک یا قسطی در پیش نیست","No upcoming checks or installments"),"▣");
        addHomeSection(tr("تراکنش‌های اخیر","Recent transactions"),"",tr("هنوز تراکنشی ثبت نشده — با دکمه + شروع کنید","No transactions yet — tap + to begin"),"▤");

        View spacer=new View(this); page.addView(spacer,new LinearLayout.LayoutParams(1,0,1));
        LinearLayout nav=horizontal(); nav.setGravity(Gravity.CENTER); nav.setPadding(4,8,4,8);
        nav.setBackground(shape(surface,23)); nav.setElevation(4);
        addNav(nav,"⌂",tr("خانه","Home"),()->home());
        addNav(nav,"▤",tr("فاکتورها","Invoices"),()->history());
        addNav(nav,"♙",tr("اشخاص","People"),()->toast(tr("بخش اشخاص هنوز آماده نیست","People accounts are not available yet")));
        addNav(nav,"▦",tr("بیشتر","More"),()->settings());
        LinearLayout navWrap=horizontal(); navWrap.setGravity(Gravity.CENTER); navWrap.addView(nav,new LinearLayout.LayoutParams(0,-2,1));
        Button plus=new Button(this); plus.setText("+"); plus.setTextSize(30); plus.setTextColor(Color.WHITE); plus.setAllCaps(false);
        plus.setBackground(shape(dark?Color.rgb(0,75,68):Color.rgb(0,75,68),25)); plus.setElevation(8);
        LinearLayout.LayoutParams plusLp=lp(dp(70),dp(70)); plusLp.setMargins(10,0,10,0); navWrap.addView(plus,plusLp); plus.setOnClickListener(v->invoice());
        page.addView(navWrap);
    }
    private void addFinanceRow(LinearLayout parent,String title,String left,String right){
        LinearLayout row=horizontal(); row.setPadding(0,8,0,8);
        TextView a=label(left,13,Color.rgb(194,218,210),false); a.setGravity(Gravity.CENTER);
        TextView t=label(title,13,Color.rgb(218,232,226),false); t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        TextView b=label(right,13,Color.rgb(194,218,210),false); b.setGravity(Gravity.CENTER);
        row.addView(a,new LinearLayout.LayoutParams(0,-2,1)); row.addView(t,new LinearLayout.LayoutParams(0,-2,1)); row.addView(b,new LinearLayout.LayoutParams(0,-2,1)); parent.addView(row);
    }
    private void addProgressRow(LinearLayout parent,String title,String value,float progress,int color){
        LinearLayout row=horizontal(); row.setPadding(0,7,0,3);
        TextView amount=label(value,13,color,true); row.addView(amount,new LinearLayout.LayoutParams(0,-2,1));
        TextView name=label(title,13,Color.rgb(218,232,226),false); name.setGravity(Gravity.RIGHT); row.addView(name,new LinearLayout.LayoutParams(0,-2,1)); parent.addView(row);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); bar.setMax(100); bar.setProgress((int)(progress*100));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color)); bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(38,105,94)));
        LinearLayout.LayoutParams bp=lp(-1,dp(7)); bp.setMargins(0,2,0,5); parent.addView(bar,bp);
    }
    private void addHomeSection(String title,String subtitle,String empty,String icon){
        LinearLayout heading=horizontal(); heading.setPadding(2,3,2,8);
        TextView t=label(title,18,ink,true); heading.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        TextView all=label(tr("دیدن همه","See all"),13,dark?Color.WHITE:Color.rgb(0,75,68),true); heading.addView(all);
        page.addView(heading);
        if(subtitle!=null && !subtitle.isEmpty()){ TextView sub=label(subtitle,13,muted,false); sub.setPadding(4,0,4,10); page.addView(sub); }
        LinearLayout card=horizontal(); card.setPadding(14,17,14,17); card.setBackground(shape(surface,23)); card.setElevation(2);
        TextView mark=label(icon,25,Color.rgb(211,169,89),true); mark.setGravity(Gravity.CENTER); mark.setBackground(shape(Color.rgb(249,244,229),48));
        LinearLayout.LayoutParams mp=lp(dp(54),dp(54)); mp.setMargins(0,0,12,0); card.addView(mark,mp);
        TextView msg=label(empty,14,muted,false); msg.setGravity(Gravity.CENTER_VERTICAL|Gravity.RIGHT); card.addView(msg,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout.LayoutParams cp=lp(-1,-2); cp.setMargins(0,0,0,22); page.addView(card,cp);
    }
    private void addMetric(LinearLayout row,String title,String value,int color){
        LinearLayout col=vertical(); col.setGravity(Gravity.CENTER); col.setPadding(3,2,3,2);
        col.addView(label(title,11,muted,false)); TextView v=label(value,15,color,true); v.setGravity(Gravity.CENTER); col.addView(v);
        row.addView(col,new LinearLayout.LayoutParams(0,-2,1));
    }
    private void addNav(LinearLayout row,String icon,String title,Runnable action){
        LinearLayout item=vertical(); item.setGravity(Gravity.CENTER); item.setPadding(6,2,6,2);
        TextView i=label(icon,20,BLUE,true); i.setGravity(Gravity.CENTER); item.addView(i);
        TextView t=label(title,11,muted,false); t.setGravity(Gravity.CENTER); item.addView(t);
        row.addView(item,new LinearLayout.LayoutParams(0,-2,1)); item.setOnClickListener(v->action.run());
    }
    private void addTile(GridLayout grid,String icon,String title,String desc,int color,Runnable action){
        LinearLayout card=vertical(); card.setGravity(Gravity.CENTER); card.setPadding(9,13,9,13);
        card.setBackground(shape(surface,22)); card.setElevation(3); card.setMinimumHeight(dp(158));
        TextView badge=label(icon,30,Color.WHITE,true); badge.setGravity(Gravity.CENTER); badge.setBackground(shape(color,19));
        LinearLayout.LayoutParams bp=lp(76,76); bp.setMargins(0,0,0,7); card.addView(badge,bp);
        TextView heading=label(title,17,ink,true); heading.setGravity(Gravity.CENTER); card.addView(heading);
        TextView detail=label(desc,12,muted,false); detail.setGravity(Gravity.CENTER); detail.setGravity(Gravity.CENTER); card.addView(detail);
        GridLayout.LayoutParams p=new GridLayout.LayoutParams(); p.width=0; p.height=GridLayout.LayoutParams.WRAP_CONTENT; p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
        p.setMargins(3,3,3,8); grid.addView(card,p); card.setOnClickListener(v->action.run());
    }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    private int stockTotal(){int n=0;for(int i=0;i<products.length();i++)n+=products.optJSONObject(i).optInt("qty");return n;}
    private void productMenu(){
        setup(tr("مدیریت کالاها","Products"));
        btn(tr("افزودن کالا","Add product"),()->addProduct());
        btn(tr("فهرست / حذف کالا","Product list / delete"),()->productList());
        btn(tr("بازگشت به خانه","Back to home"),()->home());
    }
    private void addProduct(){
        setup(tr("افزودن کالا","Add product"));
        EditText n=field(tr("نام کالا","Product name"));
        LinearLayout barcodeRow=horizontal(); barcodeRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText bc=new EditText(this); bc.setSingleLine(true); bc.setHint(tr("بارکد (اختیاری)","Barcode (optional)")); bc.setTextColor(ink); bc.setHintTextColor(muted); bc.setInputType(2); bc.setPadding(14,10,14,10); bc.setBackground(shape(surface,14));
        barcodeRow.addView(bc,new LinearLayout.LayoutParams(0,-2,1));
        Button scan=new Button(this); scan.setText(tr("اسکن","Scan")); scan.setAllCaps(false); scan.setTextColor(Color.WHITE); scan.setBackground(shape(BLUE,16)); LinearLayout.LayoutParams scanLp=lp(-2,dp(52)); scanLp.setMargins(8,0,0,0); barcodeRow.addView(scan,scanLp); page.addView(barcodeRow); scannedBarcode=bc;
        scan.setOnClickListener(v->{ try{ new IntentIntegrator(this).setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES).setPrompt(tr("بارکد را داخل کادر قرار دهید","Place barcode inside the frame")).setOrientationLocked(true).setBeepEnabled(false).initiateScan(); }catch(Exception ex){toast(tr("اسکنر باز نشد","Could not open scanner"));} });
        EditText buy=field(tr("قیمت خرید","Buying price"));
        EditText price=field(tr("قیمت فروش","Selling price"));
        EditText qty=field(tr("موجودی اولیه","Opening stock"));
        btn(tr("ذخیره کالا","Save product"),()->{
            if(n.getText().toString().trim().isEmpty()){ n.setError(tr("نام کالا الزامی است","Name required")); return; }
            try{JSONObject o=new JSONObject(); o.put("name",n.getText().toString()); o.put("barcode",bc.getText().toString()); o.put("buy",number(buy)); o.put("price",number(price)); o.put("qty",number(qty)); products.put(o); save(); productMenu();}
            catch(Exception e){toast("Error");}
        });
        btn(tr("بازگشت","Back"),()->productMenu());
    }
    private long number(EditText e){ try{return Long.parseLong(e.getText().toString().replace(",","").trim());}catch(Exception x){return 0;} }
    private void productList(){
        setup(tr("فهرست کالاها","Product list"));
        for(int i=0;i<products.length();i++){final int ix=i; JSONObject o=products.optJSONObject(i);
            btn(o.optString("name")+"  |  "+o.optLong("price")+" "+currency()+"  |  "+tr("حذف","Delete"),()->{products.remove(ix);save();productList();});}
        btn(tr("بازگشت","Back"),()->productMenu());
    }
    private void invoice(){
        setup(tr("فاکتور فروش جدید","New Sale"));
        EditText search=field(tr("نام کالا یا بارکد را وارد کنید","Enter product name or barcode"));
        EditText count=field(tr("تعداد","Quantity"));
        LinearLayout lines=vertical(); page.addView(lines);
        ArrayList<JSONObject> chosen=new ArrayList<>(); ArrayList<Integer> quantities=new ArrayList<>();
        TextView totalView=text(tr("جمع کل: ۰","Total: 0")+" "+currency(),18);
        btn(tr("افزودن کالا به فاکتور","Add item"),()->{
            String q=search.getText().toString().trim(); int qty=1; try{qty=Integer.parseInt(count.getText().toString());}catch(Exception e){} if(qty<1)qty=1;
            JSONObject found=null; for(int i=0;i<products.length();i++){JSONObject p=products.optJSONObject(i);if(p.optString("name").equalsIgnoreCase(q)||p.optString("barcode").equals(q)){found=p;break;}}
            if(found==null){toast(tr("کالا پیدا نشد؛ ابتدا آن را ثبت کنید","Product not found; add it first"));return;}
            chosen.add(found); quantities.add(qty); lines.addView(makeLine(found.optString("name")+" × "+qty+" = "+(found.optLong("price")*qty)));
            long sum=0;for(int i=0;i<chosen.size();i++)sum+=chosen.get(i).optLong("price")*quantities.get(i);
            totalView.setText(tr("جمع کل: ","Total: ")+sum+" "+currency()); search.setText("");count.setText("");
        });
        btn(tr("بستن و ذخیره فاکتور","Close and save invoice"),()->{
            if(chosen.size()==0){toast(tr("فاکتور خالی است","Invoice is empty"));return;}
            try{JSONObject inv=new JSONObject();JSONArray items=new JSONArray();long sum=0;
                for(int i=0;i<chosen.size();i++){JSONObject p=chosen.get(i),it=new JSONObject();int q=quantities.get(i);it.put("name",p.optString("name"));it.put("qty",q);it.put("price",p.optLong("price"));items.put(it);sum+=p.optLong("price")*q;}
                inv.put("items",items);inv.put("total",sum);inv.put("date",new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date()));invoices.put(inv);save();toast(tr("فاکتور ذخیره شد","Invoice saved"));home();
            }catch(Exception e){toast("Error");}
        });
        btn(tr("انصراف","Cancel"),()->home());
    }
    private View makeLine(String s){TextView t=label(s,15,ink,false);t.setPadding(12,12,12,12);t.setBackground(shape(surface,14));return t;}
    private void history(){
        setup(tr("فاکتورهای قبلی","Invoices"));
        for(int i=invoices.length()-1;i>=0;i--){JSONObject o=invoices.optJSONObject(i);text(o.optString("date")+"  |  "+o.optLong("total")+" "+currency(),15);}
        btn(tr("بازگشت","Back"),()->home());
    }
    private void stats(){
        setup(tr("گزارش‌ها","Reports"));
        long total=0;int count=0;for(int i=0;i<invoices.length();i++){total+=invoices.optJSONObject(i).optLong("total");count++;}
        text(tr("تعداد فاکتورها: ","Invoices: ")+count,18);text(tr("مجموع فروش ثبت‌شده: ","Recorded sales: ")+total+" "+currency(),18);
        text(tr("تعداد کالاها: ","Products: ")+products.length(),18);btn(tr("بازگشت","Back"),()->home());
    }
    private void backup(){
        setup(tr("پشتیبان‌گیری","Backup"));
        text(tr("اطلاعات برنامه در حافظه داخلی گوشی نگهداری می‌شود.","App data is stored locally on this phone."),15);
        btn(tr("خروجی گرفتن از اطلاعات","Export data"),()->{try{String data=new JSONObject().put("products",products).put("invoices",invoices).toString();Intent send=new Intent(Intent.ACTION_SEND);send.setType("application/json");send.putExtra(Intent.EXTRA_TEXT,data);startActivity(Intent.createChooser(send,tr("ذخیره نسخه پشتیبان","Share backup")));}catch(Exception e){toast("Error");}});
        btn(tr("بازگشت","Back"),()->home());
    }
    private void settings(){
        setup(tr("تنظیمات","Settings"));
        btn(tr("زبان: ","Language: ")+(persian?"فارسی":"English"),()->{persian=!persian;save();settings();});
        btn(tr("واحد پول: ریال / تومان","Currency: Rial / Toman"),()->{toman=!toman;save();settings();});
        btn(tr("حالت روشن / تاریک","Light / Dark mode"),()->{dark=!dark;save();home();});
        text(tr("اطلاعات برنامه به‌صورت محلی روی گوشی ذخیره می‌شود.","App data is stored locally on this phone."),14);
        btn(tr("بازگشت","Back"),()->home());
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}