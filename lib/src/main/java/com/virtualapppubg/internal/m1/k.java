package com.virtualapppubg.internal.m1;

import android.graphics.ColorFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.app.R;

/**
 * Grid adapter (R8 base class f1.h0 = RecyclerView.Adapter): one tile per virtual app plus a
 * trailing "add" tile (view type 1).
 */

public final class k extends RecyclerView.Adapter<j> {
    public final /* synthetic */ MainActivity d;

    public k(MainActivity mainActivity) {
        this.d = mainActivity;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final int getItemCount() {
        return this.d.x.size() + 1;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final int getItemViewType(int i) {
        return i == this.d.x.size() ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final void onBindViewHolder(j jVar, int i) {
        View view = jVar.itemView;
        if (getItemViewType(i) == 1) {
            jVar.u.setBackgroundResource(R.drawable.bg_circle_add);
            ImageView imageView = jVar.u;
            imageView.setImageResource(R.drawable.ic_plus);
            imageView.setColorFilter(-1);
            imageView.setPadding(30, 30, 30, 30);
            TextView textView = jVar.v;
            textView.setVisibility(View.GONE);
            textView.setText("");
            view.setOnClickListener(new g(0, this));
            view.setOnLongClickListener(null);
            return;
        }
        final l lVar = this.d.x.get(i);
        jVar.u.setBackground(null);
        ImageView imageView2 = jVar.u;
        imageView2.setColorFilter((ColorFilter) null);
        imageView2.setPadding(0, 0, 0, 0);
        imageView2.setImageDrawable(lVar.c);
        TextView textView2 = jVar.v;
        textView2.setVisibility(View.VISIBLE);
        textView2.setText(lVar.b);
        textView2.setTextColor(-1);
        view.setOnClickListener(new View.OnClickListener() { // from class: com.virtualapppubg.internal.m1.h
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                view2.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60L).withEndAction(new com.virtualapppubg.internal.k0.e2(view2, 1)).start();
                MainActivity mainActivity = k.this.d;
                new Thread(new b(mainActivity, lVar.a, 0)).start();
            }
        });
        view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.virtualapppubg.internal.m1.i
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view2) {
                MainActivity mainActivity = k.this.d;
                new AlertDialog.Builder(mainActivity)
                        .setTitle(lVar.b)
                        .setItems(new CharSequence[]{"Launch App", "Sync / Copy OBB Data", "Delete App"}, new a(mainActivity, lVar, 0))
                        .setNegativeButton("Cancel", null)
                        .create()
                        .show();
                return true;
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final j onCreateViewHolder(ViewGroup viewGroup, int i) {
        View viewInflate = LayoutInflater.from(this.d).inflate(R.layout.item_grid_app, viewGroup, false);
        j jVar = new j(viewInflate);
        jVar.u = (ImageView) viewInflate.findViewById(R.id.ivGridIcon);
        jVar.v = (TextView) viewInflate.findViewById(R.id.tvGridTitle);
        return jVar;
    }
}
