package com.example.smmoney.views.reports;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton.OnCheckedChangeListener;

import androidx.core.widget.CompoundButtonCompat;

import com.example.smmoney.R;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.views.transactions.TransactionsActivity;

import java.util.ArrayList;

class ReportsRowAdapter extends BaseAdapter {
    private ArrayList<ReportItem> elements = new ArrayList<>();
    private final Context mContext;
    private final LayoutInflater mInflater;

    ReportsRowAdapter(Context aContext) {
        this.mContext = aContext;
        mInflater = (LayoutInflater.from(mContext));
    }

    public ArrayList<ReportItem> getElements() {
        return this.elements;
    }

    public void setElements(ArrayList<ReportItem> aList) {
        if (this.elements != aList) {
            this.elements.clear();
            this.elements = aList;
        }
        notifyDataSetChanged();
    }

    public int getCount() {
        return this.elements.size();
    }

    public Object getItem(int position) {
        return this.elements.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        ReportItem report = this.elements.get(position);
        ReportsRowHolder holder;
        if (convertView == null) {
            @SuppressLint("InflateParams")
            View v = this.mInflater.inflate(R.layout.reports_row, null);
            convertView = v;
            holder = new ReportsRowHolder();
            holder.theRow = convertView.findViewById(R.id.therow);
            holder.theRow.setOnClickListener(getBtnClickListener());
            holder.checked = convertView.findViewById(R.id.checked);
            holder.checked.setOnCheckedChangeListener(getCheckListener());
            holder.expense = convertView.findViewById(R.id.expensetextview);
            holder.amount = convertView.findViewById(R.id.amounttextview);
            
            // Note: btn_check_material_anim is a private internal resource.
            // Using getIdentifier is the only way to access it without duplicating the drawable.
            // We suppress the discouragement warning as this is an intentional architectural choice.
            @SuppressLint("DiscouragedApi")
            int drawableId = mContext.getResources().getIdentifier("btn_check_material_anim", "drawable", "android");
            if (drawableId != 0) {
                holder.checked.setButtonDrawable(drawableId);
            }
            
            int[][] states = new int[][]{
                    new int[]{-android.R.attr.state_checked}, // unchecked
                    new int[]{android.R.attr.state_enabled} // enabled
            };
            int[] colors = new int[]{
                    PocketMoneyThemes.chkBoxColorUnchecked(),
                    PocketMoneyThemes.chkBoxColorChecked()
            };
            ColorStateList colorStateList = new ColorStateList(states, colors);
            CompoundButtonCompat.setButtonTintList(holder.checked, colorStateList);
            
            ((android.widget.ImageView) convertView.findViewById(R.id.icon_image)).setColorFilter(PocketMoneyThemes.fieldLabelColor(), android.graphics.PorterDuff.Mode.SRC_IN);

            convertView.setTag(holder);
        } else {
            holder = (ReportsRowHolder) convertView.getTag();
        }
        if (position % 2 == 0) {
            convertView.setBackgroundResource(PocketMoneyThemes.alternatingRowSelector());
        } else {
            convertView.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
        }
        holder.setReport(report);
        return convertView;
    }

    private OnCheckedChangeListener getCheckListener() {
        return (buttonView, isChecked) -> {
            ((ReportsRowHolder) ((View) buttonView.getParent()).getTag()).report.checked = isChecked;
            ((ReportsActivity) ReportsRowAdapter.this.mContext).reloadData();
        };
    }

    private OnClickListener getBtnClickListener() {
        return view -> {
            ReportsRowHolder holder = (ReportsRowHolder) view.getTag();
            ReportsActivity activity = (ReportsActivity) ReportsRowAdapter.this.mContext;
            Intent i = new Intent(activity, TransactionsActivity.class);
            i.putExtra("FROM_REPORTS", true);
            String reportTitle = activity.getString(R.string.REPORT_ITEMS_TITLE, activity.getReportTitle());
            i.putExtra("REPORT_TITLE", reportTitle);
            i.putExtra("REPORT_ITEM_NAME", holder.report.expense);
            i.putExtra("REPORT_PERIOD", activity.getReportPeriod());
            i.putExtra("Filter", activity.getFilterForReport(holder.report));
            activity.startActivity(i);
        };
    }
}
