package com.wztech.documents;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.print.*;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, products;
    EditText customer, address, docNo, date, discount, tax;
    TextView subtotal, grand;
    Spinner type;
    ArrayList<EditText[]> rows = new ArrayList<>();

    TextView label(String s,int size){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setPadding(8,8,8,8);
        return t;
    }
    EditText field(String hint){
        EditText e=new EditText(this); e.setHint(hint); e.setSingleLine(true); return e;
    }
    public void onCreate(Bundle b){ super.onCreate(b); build(); }

    void build(){
        ScrollView sv=new ScrollView(this);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(16,12,16,18);
        sv.addView(root); setContentView(sv);

        TextView h=label("WZTECH",28); h.setTextColor(Color.rgb(21,101,192)); h.setTypeface(null,Typeface.BOLD);
        root.addView(h); root.addView(label("Security & Networking Solutions",14));
        root.addView(label("03234874717 | 03218883386 | wztech55@gmail.com",12));

        type=new Spinner(this);
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
            new String[]{"QUOTATION","INVOICE","DELIVERY CHALLAN"}));
        root.addView(type);

        docNo=field("Document No."); date=field("Date");
        customer=field("Customer / Company"); address=field("Customer Address");
        root.addView(docNo); root.addView(date); root.addView(customer); root.addView(address);

        root.addView(label("Products — Image / Name / Model No. / Qty / Rate",18));
        products=new LinearLayout(this); products.setOrientation(LinearLayout.VERTICAL); root.addView(products);
        addProduct();

        Button add=new Button(this); add.setText("+ ADD PRODUCT"); add.setOnClickListener(v->addProduct()); root.addView(add);

        discount=field("Discount"); tax=field("GST / Tax");
        root.addView(discount); root.addView(tax);
        subtotal=label("Subtotal: 0.00",16); grand=label("Grand Total: 0.00",20);
        root.addView(subtotal); root.addView(grand);

        Button calc=new Button(this); calc.setText("CALCULATE"); calc.setOnClickListener(v->calculate()); root.addView(calc);
        Button export=new Button(this); export.setText("EXPORT A4 PDF"); export.setOnClickListener(v->exportPdf()); root.addView(export);
        Button print=new Button(this); print.setText("PRINT A4"); print.setOnClickListener(v->printPdf()); root.addView(print);
    }

    void addProduct(){
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        TextView img=new TextView(this); img.setText("📷  PRODUCT IMAGE (add image in your product catalog)"); img.setTextSize(12);
        EditText name=field("Product Name");
        EditText model=field("Model Number");
        LinearLayout nums=new LinearLayout(this);
        EditText qty=field("Qty"); EditText rate=field("Rate"); EditText amount=field("Amount");
        qty.setInputType(2|8192); rate.setInputType(2|8192); amount.setEnabled(false);
        nums.addView(qty,new LinearLayout.LayoutParams(0,-2,1));
        nums.addView(rate,new LinearLayout.LayoutParams(0,-2,1));
        nums.addView(amount,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(img); box.addView(name); box.addView(model); box.addView(nums);
        products.addView(box);
        rows.add(new EditText[]{name,model,qty,rate,amount});
    }

    double num(EditText e){try{return Double.parseDouble(e.getText().toString().trim());}catch(Exception x){return 0;}}
    void calculate(){
        double sub=0;
        for(EditText[] r:rows){
            double a=num(r[2])*num(r[3]); r[4].setText(String.format(Locale.US,"%.2f",a)); sub+=a;
        }
        double d=num(discount), t=num(tax), total=sub-d+t;
        subtotal.setText(String.format(Locale.US,"Subtotal: %.2f",sub));
        grand.setText(String.format(Locale.US,"Grand Total: %.2f",total));
    }

    String documentText(){
        calculate();
        StringBuilder s=new StringBuilder();
        s.append("WZTECH\nSecurity & Networking Solutions\n");
        s.append("03234874717 | 03218883386 | wztech55@gmail.com\n\n");
        s.append(type.getSelectedItem()).append("\n");
        s.append("Document No: ").append(docNo.getText()).append("    Date: ").append(date.getText()).append("\n");
        s.append("Customer: ").append(customer.getText()).append("\n");
        s.append("Address: ").append(address.getText()).append("\n\n");
        s.append("PRODUCTS\n");
        s.append("-------------------------------------------------------------\n");
        for(EditText[] r:rows){
            s.append(r[0].getText()).append(" | Model: ").append(r[1].getText())
             .append(" | Qty: ").append(r[2].getText())
             .append(" | Rate: ").append(r[3].getText())
             .append(" | Amount: ").append(r[4].getText()).append("\n");
        }
        s.append("\n").append(subtotal.getText()).append("\n");
        s.append("Discount: ").append(discount.getText()).append("\n");
        s.append("GST/Tax: ").append(tax.getText()).append("\n");
        s.append(grand.getText()).append("\n\n");
        s.append("WZTECH STAMP & SIGNATURE\nZahid Majeed\nAuthorized Signatory");
        return s.toString();
    }

    File makePdf(){
        PdfDocument pdf=new PdfDocument();
        PdfDocument.PageInfo pi=new PdfDocument.PageInfo.Builder(595,842,1).create();
        PdfDocument.Page p=pdf.startPage(pi); Canvas c=p.getCanvas(); Paint paint=new Paint();
        Bitmap stamp=BitmapFactory.decodeResource(getResources(), R.drawable.wztech_stamp_signature);
        paint.setColor(Color.BLACK); paint.setTypeface(Typeface.DEFAULT_BOLD); paint.setTextSize(24);
        c.drawText("WZTECH",40,45,paint);
        paint.setTypeface(Typeface.DEFAULT); paint.setTextSize(11);
        c.drawText("Security & Networking Solutions",40,65,paint);
        c.drawText("03234874717 | 03218883386 | wztech55@gmail.com",40,82,paint);
        paint.setTypeface(Typeface.DEFAULT_BOLD); paint.setTextSize(18);
        c.drawText(type.getSelectedItem().toString(),40,115,paint);
        paint.setTypeface(Typeface.DEFAULT); paint.setTextSize(9);
        int y=140;
        for(String line:documentText().split("\n")){
            if(y>735) break;
            c.drawText(line,40,y,paint); y+=15;
        }

        // WZTECH stamp + Zahid signature on exported A4 PDF
        if(stamp != null){
            int targetW=180;
            int targetH=(int)(stamp.getHeight()*(targetW/(float)stamp.getWidth()));
            Rect dst=new Rect(365,700,365+targetW,700+targetH);
            paint.setAlpha(255);
            c.drawBitmap(stamp,null,dst,paint);
        }
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(9);
        c.drawText("Authorized Signatory",365,805,paint);
        pdf.finishPage(p);
        File f=new File(getExternalFilesDir(null),"WZTECH_"+type.getSelectedItem()+"_"+System.currentTimeMillis()+".pdf");
        try(FileOutputStream out=new FileOutputStream(f)){pdf.writeTo(out);}
        catch(Exception e){Toast.makeText(this,e.toString(),Toast.LENGTH_LONG).show();}
        pdf.close(); return f;
    }

    void exportPdf(){
        File f=makePdf();
        Uri u=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",f);
        Intent i=new Intent(Intent.ACTION_SEND); i.setType("application/pdf");
        i.putExtra(Intent.EXTRA_STREAM,u); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try{startActivity(Intent.createChooser(i,"Export WZTECH A4 PDF"));}
        catch(Exception e){Toast.makeText(this,"PDF saved: "+f.getAbsolutePath(),Toast.LENGTH_LONG).show();}
    }

    void printPdf(){
        File f=makePdf();
        PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
        pm.print("WZTECH "+type.getSelectedItem(),new Adapter(f),null);
    }
    class Adapter extends PrintDocumentAdapter{
        File f; Adapter(File x){f=x;}
        public void onLayout(PrintAttributes a,PrintAttributes b,CancellationSignal c,LayoutResultCallback cb,Bundle d){
            if(c.isCanceled()){cb.onLayoutCancelled();return;}
            cb.onLayoutFinished(new PrintDocumentInfo.Builder(f.getName()).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(),true);
        }
        public void onWrite(PageRange[] p,ParcelFileDescriptor dest,CancellationSignal c,WriteResultCallback cb){
            try(FileInputStream in=new FileInputStream(f)){
                FileOutputStream out=new FileOutputStream(dest.getFileDescriptor());
                byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0)out.write(buf,0,n); out.flush();
                cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
            }catch(Exception e){cb.onWriteFailed(e.toString());}
        }
    }
}