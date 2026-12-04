package com.virtualapppubg.internal.g;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.app.R;
import java.util.ArrayList;

/** Adapter of the "Select App to Add" dialog (app part of the R8-merged class g.c). */

public final class c extends ArrayAdapter<ApplicationInfo> {
    public final LayoutInflater a;
    public final PackageManager b;

    public c(MainActivity mainActivity, ArrayList<ApplicationInfo> arrayList, PackageManager packageManager) {
        super(mainActivity, 0, arrayList);
        this.a = LayoutInflater.from(mainActivity);
        this.b = packageManager;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public final View getView(int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = this.a.inflate(R.layout.item_app_select, viewGroup, false);
        }
        ApplicationInfo applicationInfo = getItem(i);
        if (applicationInfo != null) {
            ImageView imageView = (ImageView) view.findViewById(R.id.ivItemIcon);
            TextView textView = (TextView) view.findViewById(R.id.tvItemTitle);
            TextView textView2 = (TextView) view.findViewById(R.id.tvItemSubtitle);
            try {
                textView.setText(applicationInfo.loadLabel(this.b));
                textView2.setText(applicationInfo.packageName);
                imageView.setImageDrawable(applicationInfo.loadIcon(this.b));
            } catch (Throwable unused) {
                textView.setText(applicationInfo.packageName);
                textView2.setText(applicationInfo.packageName);
                imageView.setImageResource(android.R.drawable.sym_def_app_icon);
            }
        }
        return view;
    }
}
