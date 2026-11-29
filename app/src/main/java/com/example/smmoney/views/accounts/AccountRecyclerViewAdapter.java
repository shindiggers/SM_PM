package com.example.smmoney.views.accounts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smmoney.R;
import com.example.smmoney.SMMoney;
import com.example.smmoney.database.AccountDB;
import com.example.smmoney.misc.CurrencyExt;
import com.example.smmoney.misc.Enums;
import com.example.smmoney.misc.PMGlobal;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.misc.Prefs;
import com.example.smmoney.records.AccountClass;
import com.example.smmoney.records.FilterClass;
import com.example.smmoney.records.TransactionClass;
import com.example.smmoney.views.CheckBoxTint;
import com.example.smmoney.views.budgets.BudgetsHeaderHolder;
import com.example.smmoney.views.filters.FiltersMainActivity;
import com.example.smmoney.views.repeating.RepeatingActivity;
import com.example.smmoney.views.transactions.TransactionEditActivity;
import com.example.smmoney.views.transactions.TransactionsActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccountRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final Context mContext;
    private final LayoutInflater mInflater;
    private ArrayList<AccountClass> elements = new ArrayList<>();
    private final List<AccountListItem> items = new ArrayList<>();
    private ArrayList<ArrayList<AccountClass>> sectionedAccounts = new ArrayList<>();
    
    private final String[] sectionedAccountStrings = new String[]{
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_BANKS),
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_CASH),
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_CREDIT),
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_ASSETS),
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_LIABILITIES),
            SMMoney.getAppContext().getString(R.string.ACCOUNTSECTION_ONLINE),
            SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM)
    };
    
    private final String[] showSectionedAccountsPrefs = new String[]{
            Prefs.COLLAPSE_BANKS, 
            Prefs.COLLAPSE_CASH, 
            Prefs.COLLAPSE_CREDITCARDS, 
            Prefs.COLLAPSE_ASSETS, 
            Prefs.COLLAPSE_LIABILITIES, 
            Prefs.COLLAPSE_ONLINE, 
            Prefs.COLLAPSE_CUSTOM
    };

    public AccountRecyclerViewAdapter(Context context) {
        this.mContext = context;
        this.mInflater = LayoutInflater.from(context);
    }

    public void setElements(ArrayList<AccountClass> aList) {
        this.elements = aList;
        if (isSectioned()) {
            setupSections();
        }
        calculateItems();
    }

    public ArrayList<AccountClass> getElements() {
        return this.elements;
    }

    private boolean isSectioned() {
        return Prefs.getBooleanPref(Prefs.GROUPBYACCOUNTTYPE);
    }

    private void setupSections() {
        this.sectionedAccounts = new ArrayList<>();
        for (int i = 0; i < 7; i++) { // NUMBER_OF_ACCOUNT_GROUPS
            this.sectionedAccounts.add(new ArrayList<>());
        }
        for (AccountClass act : this.elements) {
            this.sectionedAccounts.get(indexForType(act.getType())).add(act);
        }
    }

    private int indexForType(int type) {
        return switch (type) {
            case 1 -> 1; // Cash
            case 2, 8 -> 2; // Credit
            case 3, 9 -> 3; // Assets
            case 4 -> 4; // Liabilities
            case 5 -> 5; // Online
            default -> 0; // Checking
        };
    }

    public int typeForIndex(int sectionIndex) {
        return switch (sectionIndex) {
            case 1 -> 1; // Cash
            case 2 -> 2; // Credit
            case 3 -> 3; // Assets
            case 4 -> 4; // Liabilities
            case 5 -> 5; // Online
            default -> 0; // Checking
        };
    }

    public int getSectionIndexForPosition(int position) {
        if (position < 0 || position >= items.size()) return -1;
        
        // Walk backwards from position to find the nearest header
        for (int i = position; i >= 0; i--) {
            if (items.get(i).type() == AccountListItem.TYPE_HEADER) {
                return items.get(i).sectionIndex();
            }
        }
        
        // If we didn't find one by walking backwards (rare), walk forwards
        for (int i = position; i < items.size(); i++) {
            if (items.get(i).type() == AccountListItem.TYPE_HEADER) {
                return items.get(i).sectionIndex();
            }
        }
        return -1;
    }

    // Suppress NotifyDataSetChanged: calculateItems() completely rebuilds the flattened view list
    // (headers, accounts, and custom rows). Since sections can be expanded/collapsed and the entire
    // underlying dataset could have changed, calculating specific diffs or item animations would be
    // complex and provide minimal benefit given the relatively small maximum size of an accounts list.
    @SuppressLint("NotifyDataSetChanged")
    private void calculateItems() {
        items.clear();
        if (isSectioned()) {
            for (int i = 0; i < sectionedAccounts.size(); i++) {
                ArrayList<AccountClass> section = sectionedAccounts.get(i);
                if (!section.isEmpty() || i == sectionedAccounts.size() - 1) {
                    items.add(AccountListItem.createHeader(sectionedAccountStrings[i], i));
                    if (getShowSection(i)) {
                        for (AccountClass account : section) {
                            items.add(AccountListItem.createAccount(account));
                        }
                    }
                }
            }
        } else {
            for (AccountClass account : elements) {
                items.add(AccountListItem.createAccount(account));
            }
        }

        // Custom rows
        if (Prefs.getBooleanPref(Prefs.ALLTRANSACTIONS)) {
            items.add(AccountListItem.createCustom(SMMoney.getAppContext().getString(R.string.ALL_TRANSACTIONS)));
        }
        if (Prefs.getBooleanPref(Prefs.FILTERS)) {
            items.add(AccountListItem.createCustom(SMMoney.getAppContext().getString(R.string.TOOLS_FILTERS)));
        }
        if (Prefs.getBooleanPref(Prefs.REPEATINGTRANSACTIONS)) {
            items.add(AccountListItem.createCustom(SMMoney.getAppContext().getString(R.string.REPEATING_TRANSACTIONS)));
        }
        // notifyDataSetChanged() is appropriate here because calculateItems() completely rebuilds
        // the flattened view list (headers, accounts, and custom rows). Since sections can be
        // expanded/collapsed and the entire underlying dataset could have changed, calculating
        // specific diffs or item animations would be complex and provide minimal benefit given
        // the relatively small maximum size of an accounts list.
        notifyDataSetChanged();
    }

    private boolean getShowSection(int section) {
        return Prefs.getBooleanPref(this.showSectionedAccountsPrefs[section]);
    }

    private void setShowSection(int section, boolean show) {
        Prefs.setPref(this.showSectionedAccountsPrefs[section], show);
        calculateItems();
    }

    private String balanceForSection(int sectionIndex) {
        int balanceType = Prefs.getBooleanPref(Prefs.BALANCEBARUNIFIED) ? Prefs.getIntPref(Prefs.BALANCETYPE) : Prefs.getIntPref(Prefs.BALANCEBARREGISTER);
        double total = 0.0;
        boolean multi = Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES);

        if (this.sectionedAccounts != null && sectionIndex < this.sectionedAccounts.size()) {
            for (AccountClass act : this.sectionedAccounts.get(sectionIndex)) {
                if (act.getTotalWorth()) {
                    double foreignBalance = act.balanceOfType(balanceType);
                    double xrate = act.getExchangeRate();
                    double homeBalance = foreignBalance;
                    if (multi && xrate != 0 && xrate != 1.0d) {
                        homeBalance = foreignBalance / xrate;
                    }
                    total += homeBalance;
                }
            }
        }
        return CurrencyExt.amountAsCurrency(total, Prefs.getStringPref(Prefs.HOMECURRENCYCODE));
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return switch (viewType) {
            case AccountListItem.TYPE_HEADER -> {
                BudgetsHeaderHolder header = new BudgetsHeaderHolder(mContext, "", "");
                yield new HeaderViewHolder(header);
            }
            case AccountListItem.TYPE_CUSTOM ->
                    new CustomViewHolder(mInflater.inflate(R.layout.simple_text_view, parent, false));
            default ->
                    new AccountViewHolder(mInflater.inflate(R.layout.accounts_row, parent, false));
        };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        AccountListItem item = items.get(position);
        if (holder instanceof HeaderViewHolder h) {
            String balance = balanceForSection(item.sectionIndex());
            h.headerView.setData(item.label(), balance);
            h.headerView.setExpanded(getShowSection(item.sectionIndex()));
            h.headerView.setOnClickListener(v -> setShowSection(item.sectionIndex(), !getShowSection(item.sectionIndex())));
        } else if (holder instanceof AccountViewHolder h) {
            h.bind(item.account());
        } else if (holder instanceof CustomViewHolder h) {
            h.bind(item.label());
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(items, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(items, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    public void onDragFinished() {
        // Persist the new order to the database
        int order = 0;
        for (AccountListItem item : items) {
            if (item.type() == AccountListItem.TYPE_ACCOUNT) {
                item.account().hydrate();
                // Set the displayOrder based on the current position in the flattened list
                item.account().setDisplayOrder(order++); 
                item.account().saveToDatabase();
            }
        }
        // No need to reload everything, but might need to update sectionedAccounts if grouped
        if (isSectioned()) {
             // If sectioned, we need to rebuild the sections from the flattened list
             // or just reload from DB which is safer
             setElements(AccountDB.queryOnViewType(Prefs.getIntPref(Prefs.VIEWACCOUNTS)));
        }
    }
    
    // Helper to check if a position is draggable
    public boolean canDrag(int position) {
        if (position < 0 || position >= items.size()) return false;
        return items.get(position).type() == AccountListItem.TYPE_ACCOUNT;
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        final BudgetsHeaderHolder headerView;
        HeaderViewHolder(BudgetsHeaderHolder view) {
            super(view);
            headerView = view;
        }
    }

    class AccountViewHolder extends RecyclerView.ViewHolder {
        AccountClass account;
        final View therow;
        final TextView accountname;
        final TextView totalworth;
        final TextView exchangeRate;
        final ImageView icon_image;
        final ImageView newtransbutton;
        final AppCompatCheckBox selected;

        AccountViewHolder(View v) {
            super(v);
            therow = v.findViewById(R.id.therow);
            accountname = v.findViewById(R.id.account_name);
            totalworth = v.findViewById(R.id.total_worth);
            exchangeRate = v.findViewById(R.id.exchange_rate);
            icon_image = v.findViewById(R.id.icon_image);
            newtransbutton = v.findViewById(R.id.accountsnewtransbutton);
            selected = v.findViewById(R.id.selected);
            
            therow.setOnClickListener(v1 -> {
                Intent i = new Intent(mContext, TransactionsActivity.class);
                FilterClass aFilter = new FilterClass(account.getAccount());
                aFilter.setFilterName(account.getAccount());
                i.putExtra("Filter", aFilter);
                mContext.startActivity(i);
            });

            selected.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (!PMGlobal.programaticUpdate) {
                    if (!isChecked && Prefs.getIntPref(Prefs.VIEWACCOUNTS) == Enums.kViewAccountsTotalWorth) {
                        new androidx.appcompat.app.AlertDialog.Builder(mContext, PocketMoneyThemes.dialogTheme())
                                .setMessage(R.string.ACCOUNTS_TOGGLE_TOTALWORTH_OFF)
                                .setPositiveButton(R.string.GENERAL_OK, (dialog, which) -> {
                                    account.setTotalWorth(false);
                                    account.saveToDatabase();
                                    if (mContext instanceof AccountsActivity) {
                                        ((AccountsActivity) mContext).clearBalanceCache();
                                        ((AccountsActivity) mContext).reloadBalanceBar();
                                        ((AccountsActivity) mContext).reloadCharts();
                                        ((AccountsActivity) mContext).reloadData();
                                    }
                                })
                                .setNegativeButton(R.string.GENERAL_CANCEL, (dialog, which) -> {
                                    PMGlobal.programaticUpdate = true;
                                    buttonView.setChecked(true);
                                    PMGlobal.programaticUpdate = false;
                                })
                                .setOnCancelListener(dialog -> {
                                    PMGlobal.programaticUpdate = true;
                                    buttonView.setChecked(true);
                                    PMGlobal.programaticUpdate = false;
                                })
                                .show();
                        return;
                    }
                    account.setTotalWorth(isChecked);
                    account.saveToDatabase();
                    if (mContext instanceof AccountsActivity) {
                        ((AccountsActivity) mContext).clearBalanceCache();
                        ((AccountsActivity) mContext).reloadBalanceBar();
                        ((AccountsActivity) mContext).reloadCharts();
                    }
                    notifyItemChanged(getBindingAdapterPosition());
                }
            });

            newtransbutton.setOnClickListener(v1 -> {
                Intent i = new Intent(mContext, TransactionEditActivity.class);
                TransactionClass trans = new TransactionClass();
                trans.setAccount(account.getAccount());
                trans.setCurrencyCode(account.getCurrencyCode());
                trans.getSplits().get(0).dirty = false;
                trans.dirty = false;
                i.putExtra("Transaction", trans);
                if (mContext instanceof AccountsActivity) {
                    ((AccountsActivity) mContext).editLauncher.launch(i);
                } else {
                    mContext.startActivity(i);
                }
            });
        }

        void bind(AccountClass act) {
            this.account = act;
            itemView.setTag(this); // Store ViewHolder in tag for context menu
            accountname.setText(account.getAccount());
            accountname.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            AccountTypeIconGridActivity.applyAccountIcon(icon_image, account.getIconFileNameResourceIDUsingContext(mContext));
            
            PMGlobal.programaticUpdate = true;
            selected.setChecked(account.getTotalWorth());
            PMGlobal.programaticUpdate = false;
            
            CheckBoxTint.colorCheckBox(selected);
            updateBalanceLabel();
            
            newtransbutton.setVisibility(View.VISIBLE);
            newtransbutton.setColorFilter(PocketMoneyThemes.currentTintColor());
            
            if (getBindingAdapterPosition() % 2 == 0) {
                therow.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
            } else {
                therow.setBackgroundResource(PocketMoneyThemes.alternatingRowSelector());
            }
        }

        private void updateBalanceLabel() {
            int balanceType = Prefs.getBooleanPref(Prefs.BALANCEBARUNIFIED) ? Prefs.getIntPref(Prefs.BALANCETYPE) : Prefs.getIntPref(Prefs.BALANCEBARREGISTER);
            double foreignBalance = account.balanceOfType(balanceType);
            boolean multi = Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES);
            double xrate = account.getExchangeRate();

            // 1. Calculate Home Currency Equivalent
            double homeBalance = foreignBalance;
            if (multi && xrate != 0 && xrate != 1.0d) {
                homeBalance = foreignBalance / xrate;
            }

            // 2. Set Main Balance (Home Currency)
            totalworth.setText(CurrencyExt.amountAsCurrency(homeBalance, Prefs.getStringPref(Prefs.HOMECURRENCYCODE)));

            // 3. Set Details Line (Foreign Amount + Rate)
            if (multi && xrate != 1.0d) {
                String foreignFormatted = account.formatAmountAsCurrency(foreignBalance);
                String rateFormatted = new java.text.DecimalFormat("0.000", new java.text.DecimalFormatSymbols(java.util.Locale.US)).format(xrate);
                exchangeRate.setVisibility(View.VISIBLE);
                exchangeRate.setText(String.format(java.util.Locale.getDefault(), "%s @ %s", foreignFormatted, rateFormatted));
            } else {
                exchangeRate.setVisibility(View.GONE);
            }
            exchangeRate.setTextColor(PocketMoneyThemes.alternateCellTextColor());

            // 4. Color Coding (Based on the actual value relative to limits)
            if (account.balanceExceedsLimit()) {
                totalworth.setTextColor(PocketMoneyThemes.redLabelColor());
            } else if (homeBalance < 0.0d) {
                totalworth.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            } else {
                totalworth.setTextColor(PocketMoneyThemes.greenDepositColor());
            }
        }
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {
        final TextView textView;
        CustomViewHolder(View v) {
            super(v);
            textView = v.findViewById(R.id.text);
            textView.setGravity(17);
        }

        void bind(String label) {
            textView.setText(label);
            textView.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            itemView.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
            itemView.setOnClickListener(v -> {
                if (label.equals(SMMoney.getAppContext().getString(R.string.REPEATING_TRANSACTIONS))) {
                    mContext.startActivity(new Intent(mContext, RepeatingActivity.class));
                } else if (label.equals(SMMoney.getAppContext().getString(R.string.ALL_TRANSACTIONS))) {
                    Intent i = new Intent(mContext, TransactionsActivity.class);
                    FilterClass f = new FilterClass();
                    f.setFilterName(SMMoney.getAppContext().getString(R.string.ALL_TRANSACTIONS));
                    f.setAccount(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS));
                    i.putExtra("Filter", f);
                    mContext.startActivity(i);
                } else if (label.equals(SMMoney.getAppContext().getString(R.string.TOOLS_FILTERS))) {
                    Intent i = new Intent(mContext, FiltersMainActivity.class);
                    FilterClass f = new FilterClass();
                    f.setAccount(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS));
                    i.putExtra("Filter", f);
                    i.putExtra("ONLY SAVED", 1);
                    if (mContext instanceof AccountsActivity) {
                        ((AccountsActivity) mContext).filterLauncher.launch(i);
                    }
                }
            });
        }
    }
}
