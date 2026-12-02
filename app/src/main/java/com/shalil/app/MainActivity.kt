package com.shalil.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.google.zxing.integration.android.IntentIntegrator
import android.app.Activity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Teal = Color(0xFF004B44)
private val Cream = Color(0xFFF7F5EF)
private val Gold = Color(0xFFD6AD65)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("shalil_data", MODE_PRIVATE)
        val products = mutableStateListOf<Product>().apply {
            val arr = JSONArray(prefs.getString("products", "[]"))
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let {
                add(Product(it.optString("name"), it.optString("barcode"), it.optLong("buy"), it.optLong("price"), it.optInt("qty")))
            }
        }
        val invoices = mutableStateListOf<Sale>().apply {
            val arr = JSONArray(prefs.getString("invoices", "[]"))
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let {
                add(Sale(it.optString("date"), it.optLong("total")))
            }
        }
        setContent {
            var isPersian by remember { mutableStateOf(prefs.getBoolean("fa", true)) }
            var toman by remember { mutableStateOf(prefs.getBoolean("toman", false)) }
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
            fun persist() {
                val p = JSONArray()
                products.forEach { p.put(JSONObject().put("name",it.name).put("barcode",it.barcode).put("buy",it.buy).put("price",it.price).put("qty",it.qty)) }
                val inv = JSONArray()
                invoices.forEach { inv.put(JSONObject().put("date",it.date).put("total",it.total)) }
                prefs.edit().putString("products",p.toString()).putString("invoices",inv.toString())
                    .putBoolean("fa",isPersian).putBoolean("toman",toman).putBoolean("dark",dark).apply()
            }
            MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=Color(0xFF65C9B7), background=Color(0xFF172522), surface=Color(0xFF243832)) else lightColorScheme(primary=Teal, background=Cream, surface=Color.White)) {
                ShalilApp(products, invoices, isPersian, toman, dark,
                    onLanguage={ isPersian=it; persist() },
                    onCurrency={ toman=it; persist() },
                    onDark={ dark=it; persist() },
                    onSaveProduct={ products.add(it); persist() },
                    onSaveSale={ invoices.add(it); persist() })
            }
        }
    }
}

private data class Product(val name:String,val barcode:String,val buy:Long,val price:Long,val qty:Int)
private data class Sale(val date:String,val total:Long)

@Composable
private fun ShalilApp(products: MutableList<Product>, invoices: MutableList<Sale>, fa:Boolean, toman:Boolean, dark:Boolean,
                      onLanguage:(Boolean)->Unit,onCurrency:(Boolean)->Unit,onDark:(Boolean)->Unit,
                      onSaveProduct:(Product)->Unit,onSaveSale:(Sale)->Unit) {
    var screen by remember { mutableStateOf("home") }
    val currency = if(toman) "تومان" else "ریال"
    val t:(String,String)->String = { f,e -> if(fa) f else e }
    Surface(Modifier.fillMaxSize(), color=MaterialTheme.colorScheme.background) {
        if(screen=="splash") return@Surface
        Column(Modifier.fillMaxSize().padding(horizontal=16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical=14.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("شلیل",fontSize=26.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
                    Text("Shalil • Store Management",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("☰",fontSize=24.sp,modifier=Modifier.clickable { screen="settings" }.padding(8.dp))
            }
            when(screen) {
                "home" -> HomeScreen(products,invoices,currency,t, onNewSale={screen="sale"},onProducts={screen="products"},onReports={screen="reports"},onSettings={screen="settings"},onHistory={screen="history"})
                "products" -> ProductScreen(products,currency,t,onBack={screen="home"},onSave=onSaveProduct)
                "sale" -> SaleScreen(products,currency,t,onBack={screen="home"},onSave=onSaveSale)
                "history" -> SimpleListScreen(t("فاکتورهای قبلی","Invoices"),invoices.map{"${it.date}  •  ${it.total} $currency"},t,onBack={screen="home"})
                "reports" -> SimpleListScreen(t("گزارش‌ها","Reports"),listOf(t("تعداد فاکتورها: ","Invoices: ")+invoices.size,t("مجموع فروش: ","Total sales: ")+invoices.sumOf{it.total}+" $currency",t("تعداد کالاها: ","Products: ")+products.size),t,onBack={screen="home"})
                "settings" -> SettingsScreen(fa,toman,dark,t,onLanguage,onCurrency,onDark,onBack={screen="home"})
            }
        }
    }
}

@Composable private fun HomeScreen(products:List<Product>,invoices:List<Sale>,currency:String,t:(String,String)->String,
                                   onNewSale:()->Unit,onProducts:()->Unit,onReports:()->Unit,onSettings:()->Unit,onHistory:()->Unit) {
    val today=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
    val sales=invoices.filter{it.date.startsWith(today)}.sumOf{it.total}
    LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp),modifier=Modifier.fillMaxSize().padding(bottom=12.dp)) {
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Teal),shape=RoundedCornerShape(26.dp),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text(t("خالص طلب و بدهی","Net balance"),color=Color.White)
                    Text("۰ $currency",fontSize=30.sp,fontWeight=FontWeight.Bold,color=Color.White,modifier=Modifier.padding(vertical=8.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(t("بدهی شما","You owe"),color=Color.White);Text(t("طلب شما","You are owed"),color=Gold) }
                    HorizontalDivider(color=Color(0xFF47776C),modifier=Modifier.padding(vertical=10.dp))
                    listOf(t("حساب اشخاص","People accounts"),t("اقساط","Installments"),t("چک‌های در جریان","Pending checks"),t("جمع","Total")).forEach { Row(Modifier.fillMaxWidth().padding(vertical=7.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(it,color=Color.White);Text("۰",color=Color.White)} }
                    HorizontalDivider(color=Color(0xFF47776C),modifier=Modifier.padding(vertical=8.dp))
                    Text(t("فروش و خرید امروز","Today's sales & purchases"),color=Color.White,fontWeight=FontWeight.Bold)
                    Text(t("فروش خالص: ","Net sales: ")+sales+" $currency",color=Gold,modifier=Modifier.padding(top=8.dp))
                    Text(t("خرید خالص: ","Net purchases: ")+"۰ $currency",color=Color.White)
                }
            }
        }
        item { SectionCard(t("سررسیدهای پیش‌رو","Upcoming due dates"),t("چک یا قسطی برای نمایش ثبت نشده است","No upcoming checks or installments")) }
        item { SectionCard(t("تراکنش‌های اخیر","Recent transactions"), if(invoices.isEmpty()) t("هنوز تراکنشی ثبت نشده","No transactions yet") else invoices.takeLast(3).reversed().joinToString("\n"){"${it.date}  •  ${it.total} $currency"}) }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            ActionCard(t("فروش جدید","New Sale"),Modifier.weight(1f),onNewSale)
            ActionCard(t("کالاها","Products"),Modifier.weight(1f),onProducts)
        } }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            ActionCard(t("فاکتورها","Invoices"),Modifier.weight(1f),onHistory)
            ActionCard(t("گزارش‌ها","Reports"),Modifier.weight(1f),onReports)
            ActionCard(t("تنظیمات","Settings"),Modifier.weight(1f),onSettings)
        } }
    }
}

@Composable private fun SectionCard(title:String,body:String) {
    Column {
        Text(title,fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(bottom=8.dp))
        Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()) {
            Text(body,modifier=Modifier.padding(18.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable private fun ActionCard(title:String,modifier:Modifier=Modifier,action:()->Unit) {
    Card(modifier.clickable(onClick=action),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Box(Modifier.fillMaxWidth().height(76.dp).padding(8.dp),contentAlignment=Alignment.Center) { Text(title,textAlign=TextAlign.Center,fontWeight=FontWeight.SemiBold) }
    }
}
@Composable private fun ProductScreen(products:List<Product>,currency:String,t:(String,String)->String,onBack:()->Unit,onSave:(Product)->Unit) {
    var name by remember { mutableStateOf("") }; var barcode by remember { mutableStateOf("") }; var buy by remember { mutableStateOf("") }; var price by remember { mutableStateOf("") }; var qty by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        Text(t("افزودن کالا","Add product"),fontSize=22.sp,fontWeight=FontWeight.Bold)
        OutlinedTextField(name,{name=it},label={Text(t("نام کالا","Product name"))},modifier=Modifier.fillMaxWidth())
        Row(verticalAlignment=Alignment.CenterVertically) {
            OutlinedTextField(barcode,{barcode=it},label={Text(t("بارکد","Barcode"))},modifier=Modifier.weight(1f))
            TextButton(onClick={ (context as? Activity)?.let { IntentIntegrator(it).setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES).setOrientationLocked(true).setPrompt(t("بارکد را اسکن کنید","Scan a barcode")).initiateScan() } }) { Text(t("اسکن","Scan")) }
        }
        OutlinedTextField(buy,{buy=it},label={Text(t("قیمت خرید","Buying price"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
        OutlinedTextField(price,{price=it},label={Text(t("قیمت فروش","Selling price"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
        OutlinedTextField(qty,{qty=it},label={Text(t("موجودی","Stock"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
        Button(onClick={if(name.isNotBlank()){onSave(Product(name,barcode,buy.toLongOrNull()?:0,price.toLongOrNull()?:0,qty.toIntOrNull()?:0));onBack()}},modifier=Modifier.fillMaxWidth().padding(top=10.dp)){Text(t("ذخیره کالا","Save product"))}
        TextButton(onClick=onBack){Text(t("بازگشت","Back"))}
        Text(t("کالاهای ثبت‌شده: ","Saved products: ")+products.size)
    }
}
@Composable private fun SaleScreen(products:List<Product>,currency:String,t:(String,String)->String,onBack:()->Unit,onSave:(Sale)->Unit) {
    var query by remember { mutableStateOf("") }; var quantity by remember { mutableStateOf("1") }; var total by remember { mutableLongStateOf(0L) }
    Column(Modifier.fillMaxSize()) {
        Text(t("فاکتور فروش جدید","New sale"),fontSize=22.sp,fontWeight=FontWeight.Bold)
        OutlinedTextField(query,{query=it},label={Text(t("نام کالا یا بارکد","Product name or barcode"))},modifier=Modifier.fillMaxWidth())
        OutlinedTextField(quantity,{quantity=it},label={Text(t("تعداد","Quantity"))},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
        Button(onClick={products.firstOrNull{it.name.equals(query,true)||it.barcode==query}?.let{total+=it.price*(quantity.toLongOrNull()?:1)}},modifier=Modifier.fillMaxWidth()){Text(t("افزودن کالا","Add item"))}
        Text(t("جمع کل: ","Total: ")+total+" $currency",fontSize=20.sp,modifier=Modifier.padding(vertical=12.dp))
        Button(onClick={if(total>0){onSave(Sale(SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(Date()),total));onBack()}},modifier=Modifier.fillMaxWidth()){Text(t("ذخیره فاکتور","Save invoice"))}
        TextButton(onClick=onBack){Text(t("بازگشت","Back"))}
    }
}
@Composable private fun SimpleListScreen(title:String,rows:List<String>,t:(String,String)->String,onBack:()->Unit) {
    Column(Modifier.fillMaxSize()) { Text(title,fontSize=22.sp,fontWeight=FontWeight.Bold); LazyColumn(Modifier.weight(1f)){items(rows){Text(it,Modifier.fillMaxWidth().padding(12.dp))}}; TextButton(onClick=onBack){Text(t("بازگشت","Back"))} }
}
@Composable private fun SettingsScreen(fa:Boolean,toman:Boolean,dark:Boolean,t:(String,String)->String,onLanguage:(Boolean)->Unit,onCurrency:(Boolean)->Unit,onDark:(Boolean)->Unit,onBack:()->Unit) {
    Column(Modifier.fillMaxSize()) {
        Text(t("تنظیمات","Settings"),fontSize=22.sp,fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(t("زبان","Language"));TextButton(onClick={onLanguage(!fa)}){Text(if(fa)"فارسی" else "English")}}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(t("واحد پول","Currency"));TextButton(onClick={onCurrency(!toman)}){Text(if(toman)"تومان" else "ریال")}}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(t("حالت تاریک","Dark mode"));Switch(dark,onDark)}
        TextButton(onClick=onBack){Text(t("بازگشت","Back"))}
    }
}
