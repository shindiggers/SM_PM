package com.example.smmoney.views.lookups;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smmoney.R;
import com.example.smmoney.misc.PocketMoneyThemes;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class LookupRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_SINGLE = 1;
    private static final int VIEW_TYPE_MULTI = 2;
    private static final int VIEW_TYPE_INFO = 3;

    private List<LookupItem> allItems = new ArrayList<>();
    private List<LookupItem> displayedItems = new ArrayList<>();
    private final Set<String> selectedKeys = new LinkedHashSet<>();
    private final LayoutInflater inflater;
    private final boolean isMultiSelect;
    private OnItemClickListener listener;
    private String currentQuery = "";

    public interface OnItemClickListener {
        void onItemClick(LookupItem item, int displayedPosition);
    }

    public LookupRecyclerViewAdapter(Context context, boolean isMultiSelect) {
        this.inflater = LayoutInflater.from(context);
        this.isMultiSelect = isMultiSelect;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<LookupItem> newItems) {
        this.allItems = new ArrayList<>(newItems);
        applyFilter(this.currentQuery);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void filter(String query) {
        this.currentQuery = query == null ? "" : query.trim().toLowerCase(Locale.getDefault());
        applyFilter(this.currentQuery);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void applyFilter(String query) {
        if (query.isEmpty()) {
            this.displayedItems = new ArrayList<>(this.allItems);
        } else {
            // Filter strictly by content
            List<LookupItem> filtered = new ArrayList<>();
            for (LookupItem item : this.allItems) {
                if (!item.isHeader() && !item.isInfo() && item.getText().toLowerCase(Locale.getDefault()).contains(query)) {
                    filtered.add(item);
                }
            }
            this.displayedItems = filtered;
        }
        notifyDataSetChanged();
    }

    public void setItemChecked(String key, boolean checked) {
        if (checked) {
            selectedKeys.add(key);
        } else {
            selectedKeys.remove(key);
        }
        notifyItemChangedForKey(key);
    }

    private void notifyItemChangedForKey(String key) {
        for (int i = 0; i < displayedItems.size(); i++) {
            LookupItem item = displayedItems.get(i);
            if (!item.isHeader() && !item.isInfo() && item.getKey().equals(key)) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    public boolean isItemChecked(String key) {
        return selectedKeys.contains(key);
    }

    public Set<String> getSelectedKeys() {
        return new LinkedHashSet<>(selectedKeys);
    }

    public LookupItem getItem(int position) {
        if (position >= 0 && position < displayedItems.size()) {
            return displayedItems.get(position);
        }
        return null;
    }

    @Override
    public int getItemViewType(int position) {
        LookupItem item = displayedItems.get(position);
        if (item.isHeader()) {
            return VIEW_TYPE_HEADER;
        }
        if (item.isInfo()) {
            return VIEW_TYPE_INFO;
        }
        return isMultiSelect ? VIEW_TYPE_MULTI : VIEW_TYPE_SINGLE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_HEADER) {
            View v = inflater.inflate(R.layout.lookup_header_row, parent, false);
            return new HeaderViewHolder(v);
        } else if (viewType == VIEW_TYPE_INFO) {
            View v = inflater.inflate(R.layout.lookup_info_row, parent, false);
            return new InfoViewHolder(v);
        } else if (viewType == VIEW_TYPE_MULTI) {
            View v = inflater.inflate(R.layout.lookup_multi_row, parent, false);
            return new MultiViewHolder(v);
        } else {
            View v = inflater.inflate(R.layout.lookup_row, parent, false);
            return new SingleViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        LookupItem item = displayedItems.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item.getText());
        } else if (holder instanceof InfoViewHolder) {
            ((InfoViewHolder) holder).bind(item.getText());
        } else if (holder instanceof MultiViewHolder) {
            ((MultiViewHolder) holder).bind(item.getText(), item.getKey(), item.getCount(), position);
        } else if (holder instanceof SingleViewHolder) {
            ((SingleViewHolder) holder).bind(item.getText(), item.getCount(), position);
        }
    }

    @Override
    public int getItemCount() {
        return displayedItems.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        final TextView headerText;

        HeaderViewHolder(View v) {
            super(v);
            headerText = (TextView) v;
        }

        void bind(String title) {
            headerText.setText(title);
            headerText.setTextColor(PocketMoneyThemes.currentTintColor());
            headerText.setBackgroundColor(PocketMoneyThemes.groupTableViewBackgroundColor());
        }
    }

    static class InfoViewHolder extends RecyclerView.ViewHolder {
        final TextView infoText;

        InfoViewHolder(View v) {
            super(v);
            infoText = (TextView) v;
        }

        void bind(String message) {
            infoText.setText(message);
            infoText.setTextColor(PocketMoneyThemes.fieldLabelColor());
            infoText.setBackgroundColor(PocketMoneyThemes.groupTableViewBackgroundColor());
        }
    }

    class SingleViewHolder extends RecyclerView.ViewHolder {
        final TextView textView;
        final TextView countBadge;

        SingleViewHolder(View v) {
            super(v);
            textView = v.findViewById(R.id.text);
            countBadge = v.findViewById(R.id.count_badge);
            v.setOnClickListener(v1 -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(displayedItems.get(pos), pos);
                }
            });
        }

        void bind(String text, int count, int position) {
            textView.setText(text);
            textView.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            if (count > 0) {
                countBadge.setVisibility(View.VISIBLE);
                countBadge.setText(String.valueOf(count));
                countBadge.setTextColor(PocketMoneyThemes.currentTintColor());
            } else {
                countBadge.setVisibility(View.GONE);
            }
            if (position % 2 == 0) {
                itemView.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
            } else {
                itemView.setBackgroundResource(PocketMoneyThemes.alternatingRowSelector());
            }
        }
    }

    class MultiViewHolder extends RecyclerView.ViewHolder {
        final TextView textView;
        final TextView countBadge;
        final com.google.android.material.checkbox.MaterialCheckBox checkBox;

        MultiViewHolder(View v) {
            super(v);
            textView = v.findViewById(R.id.multi_select_text);
            countBadge = v.findViewById(R.id.count_badge);
            checkBox = v.findViewById(R.id.multi_select_checkbox);
            v.setOnClickListener(v1 -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(displayedItems.get(pos), pos);
                }
            });
        }

        void bind(String text, String key, int count, int position) {
            textView.setText(text);
            textView.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            checkBox.setChecked(selectedKeys.contains(key));
            checkBox.setButtonTintList(ColorStateList.valueOf(PocketMoneyThemes.currentTintColor()));
            if (count > 0) {
                countBadge.setVisibility(View.VISIBLE);
                countBadge.setText(String.valueOf(count));
                countBadge.setTextColor(PocketMoneyThemes.currentTintColor());
            } else {
                countBadge.setVisibility(View.GONE);
            }
            if (position % 2 == 0) {
                itemView.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
            } else {
                itemView.setBackgroundResource(PocketMoneyThemes.alternatingRowSelector());
            }
        }
    }
}
