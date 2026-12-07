package com.example.smmoney.views.lookups;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.core.os.BundleCompat;
import com.example.smmoney.R;
import com.example.smmoney.SMMoney;
import com.example.smmoney.database.AccountDB;
import com.example.smmoney.misc.Enums;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.misc.Prefs;
import com.example.smmoney.records.AccountClass;
import com.example.smmoney.records.CategoryBudgetClass;
import com.example.smmoney.records.CategoryClass;
import com.example.smmoney.records.ClassNameClass;
import com.example.smmoney.records.FilterClass;
import com.example.smmoney.records.IDClass;
import com.example.smmoney.records.PayeeClass;
import com.example.smmoney.records.RepeatingTransactionClass;
import com.example.smmoney.views.PocketMoneyActivity;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class LookupsListActivity extends PocketMoneyActivity {
    public static final int ACCOUNT_ICON_LOOKUP = 2;
    private static final int ACCOUNT_LOOKUP = 3;
    public static final int ACCOUNT_LOOKUP_TRANS = 17;
    public static final int ACCOUNT_LOOKUP_WITH_NONE = 18;
    public static final int ACCOUNT_TYPE_LOOKUP = 1;
    public static final int BUDGET_PERIOD = 20;
    public static final int BUDGET_TYPE = 19;
    public static final int CATEGORY_LOOKUP = 5;
    public static final int CLASS_LOOKUP = 6;
    public static final int FILTER_ACCOUNTS = 9;
    public static final int FILTER_CATEGORIES = 14;
    public static final int FILTER_CLASSES = 15;
    public static final int FILTER_CLEARED = 13;
    public static final int FILTER_DATES = 10;
    public static final int FILTER_IDS = 12;
    public static final int FILTER_PAYEES = 11;
    public static final int FILTER_TRANSACTION_TYPE = 8;
    public static final int ID_LOOKUP = 7;
    public static final int PAYEE_LOOKUP = 4;
    public static final int REPEAT_TYPE = 16;

    private int currentType;
    private boolean isMultiSelect = false;
    private boolean mIsUpdatingCheckState = false;
    private RecyclerView recyclerView;
    private LookupRecyclerViewAdapter adapter;
    private ArrayList<LookupItem> lookupItems = new ArrayList<>();
    private FilterClass filterContext;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lookups);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.currentType = extras.getInt("type");
            this.isMultiSelect = extras.getBoolean("isMultiSelect", false);
            if (extras.containsKey("filter_context")) {
                this.filterContext = BundleCompat.getSerializable(extras, "filter_context", FilterClass.class);
            }
        }
        setupView();
        setupList();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getTypeAsString());
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(PocketMoneyThemes.actionBarColor()));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (LookupsListActivity.this.isMultiSelect) {
                    returnDoneResult();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (this.isMultiSelect) {
            returnDoneResult();
        } else {
            getOnBackPressedDispatcher().onBackPressed();
        }
        return true;
    }

    public void onResume() {
        super.onResume();
        if (this.currentType == ACCOUNT_TYPE_LOOKUP && !Prefs.getBooleanPref(Prefs.HINT_ACCOUNT_TYPE_OPTIONS)) {
            AlertDialog.Builder alert = new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme());
            alert.setTitle(R.string.ACCOUNTTYPES_URL_TITLE);
            alert.setMessage(R.string.ACCOUNTTYPES_URL_BODY);
            alert.setPositiveButton(R.string.GENERAL_OK, (dialog, whichButton) -> {
                Prefs.setPref(Prefs.HINT_ACCOUNT_TYPE_OPTIONS, true);
                dialog.dismiss();
            });
            alert.show();
        }
    }

    private void setupView() {
        this.recyclerView = findViewById(R.id.the_list);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.adapter = new LookupRecyclerViewAdapter(this, this.isMultiSelect);
        this.recyclerView.setAdapter(this.adapter);

        TextInputEditText searchEditText = findViewById(R.id.search_edit_text);
        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.filter(s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        this.adapter.setOnItemClickListener((item, position) -> {
            if (item.isHeader() || item.isInfo()) return;
            if (!LookupsListActivity.this.isMultiSelect) {
                LookupsListActivity.this.onListItemClick(item.getKey());
            } else {
                LookupsListActivity.this.handleMultiClick(item);
            }
        });

        if (canEdit()) {
            ItemTouchHelper.SimpleCallback itemTouchHelperCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
                @Override
                public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                    return false;
                }

                @Override
                public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                    int pos = viewHolder.getBindingAdapterPosition();
                    LookupItem item = adapter.getItem(pos);
                    if (item == null || item.isHeader() || item.isInfo() || isAllItem(item) || item.getKey().equals(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED))) {
                        return 0; // Header, info, and special items cannot be swiped
                    }
                    return super.getSwipeDirs(recyclerView, viewHolder);
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    int position = viewHolder.getBindingAdapterPosition();
                    if (position == RecyclerView.NO_POSITION) return;
                    LookupItem item = adapter.getItem(position);
                    if (item == null || item.isHeader() || item.isInfo()) return;

                    if (direction == ItemTouchHelper.RIGHT) {
                        renameItem(item.getText());
                        adapter.notifyItemChanged(position);
                    } else if (direction == ItemTouchHelper.LEFT) {
                        deleteItem(item.getText());
                        adapter.notifyItemChanged(position);
                    }
                }

                @Override
                public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                    if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                        View itemView = viewHolder.itemView;
                        Paint paint = new Paint();
                        
                        if (dX > 0) { // Swipe Right (Edit)
                            paint.setColor(Color.parseColor("#4CAF50")); // Green
                            c.drawRect((float) itemView.getLeft(), (float) itemView.getTop(), dX, (float) itemView.getBottom(), paint);
                            
                            Drawable icon = ContextCompat.getDrawable(LookupsListActivity.this, R.drawable.ic_edit_white_24dp);
                            if (icon != null) {
                                int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                                int iconTop = itemView.getTop() + iconMargin;
                                int iconBottom = iconTop + icon.getIntrinsicHeight();
                                int iconLeft = itemView.getLeft() + iconMargin;
                                int iconRight = iconLeft + icon.getIntrinsicWidth();
                                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                                icon.draw(c);
                            }
                            
                            paint.setColor(Color.WHITE);
                            paint.setTextSize(40);
                            paint.setAntiAlias(true);
                            c.drawText(SMMoney.getAppContext().getString(R.string.GENERAL_EDIT), (float) itemView.getLeft() + 140, (float) itemView.getTop() + (itemView.getHeight() / 2f) + 15, paint);

                        } else if (dX < 0) { // Swipe Left (Delete)
                            paint.setColor(Color.parseColor("#F44336")); // Red
                            c.drawRect((float) itemView.getRight() + dX, (float) itemView.getTop(), (float) itemView.getRight(), (float) itemView.getBottom(), paint);
                            
                            Drawable icon = ContextCompat.getDrawable(LookupsListActivity.this, R.drawable.ic_delete_white_24dp);
                            if (icon != null) {
                                int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                                int iconTop = itemView.getTop() + iconMargin;
                                int iconBottom = iconTop + icon.getIntrinsicHeight();
                                int iconRight = itemView.getRight() - iconMargin;
                                int iconLeft = iconRight - icon.getIntrinsicWidth();
                                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                                icon.draw(c);
                            }

                            paint.setColor(Color.WHITE);
                            paint.setTextSize(40);
                            paint.setAntiAlias(true);
                            float textWidth = paint.measureText(SMMoney.getAppContext().getString(R.string.GENERAL_DELETE));
                            c.drawText(SMMoney.getAppContext().getString(R.string.GENERAL_DELETE), (float) itemView.getRight() - 140 - textWidth, (float) itemView.getTop() + (itemView.getHeight() / 2f) + 15, paint);
                        }
                    }
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                }
            };
            new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(this.recyclerView);
        }

        this.recyclerView.setBackgroundColor(PocketMoneyThemes.groupTableViewBackgroundColor());
        ((View) this.recyclerView.getParent()).setBackgroundColor(PocketMoneyThemes.groupTableViewBackgroundColor());
    }

    private boolean canEdit() {
        return this.currentType == PAYEE_LOOKUP || this.currentType == CATEGORY_LOOKUP || this.currentType == CLASS_LOOKUP || this.currentType == ID_LOOKUP;
    }

    private void handleMultiClick(LookupItem clickedItem) {
        if (mIsUpdatingCheckState) return;

        String key = clickedItem.getKey();
        boolean isNowChecked = !this.adapter.isItemChecked(key);
        mIsUpdatingCheckState = true;
        this.adapter.setItemChecked(key, isNowChecked);

        if (isAllItem(clickedItem)) {
            if (isNowChecked) {
                // Uncheck everything else if "All" is selected
                Set<String> selected = new LinkedHashSet<>(this.adapter.getSelectedKeys());
                for (String k : selected) {
                    if (!k.equals(key)) {
                        this.adapter.setItemChecked(k, false);
                    }
                }
            }
        } else if (isNowChecked) {
            // If a specific item is selected, uncheck any "All" items
            Set<String> selected = new LinkedHashSet<>(this.adapter.getSelectedKeys());
            for (String k : selected) {
                LookupItem item = findItemByKey(k);
                if (isAllItem(item)) {
                    this.adapter.setItemChecked(k, false);
                }
            }
        }
        mIsUpdatingCheckState = false;
    }

    private LookupItem findItemByKey(String key) {
        for (LookupItem item : this.lookupItems) {
            if (!item.isHeader() && item.getKey().equals(key)) {
                return item;
            }
        }
        return null;
    }

    private boolean isAllItem(LookupItem item) {
        if (item == null || item.isHeader()) return false;
        String key = item.getKey();
        return key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS)) ||
               key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES)) ||
               key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES)) ||
               key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES)) ||
               key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_IDS)) ||
               (this.currentType == FILTER_ACCOUNTS && key.equals(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT)));
    }

    private void setupList() {
        this.lookupItems = new ArrayList<>();
        ArrayList<String> strings;

        switch (this.currentType) {
            case ACCOUNT_TYPE_LOOKUP /*1*/:
                strings = AccountClass.accountTypes();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case ACCOUNT_LOOKUP /*3*/:
            case ACCOUNT_LOOKUP_TRANS /*17*/:
                strings = queryForAccounts();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case PAYEE_LOOKUP /*4*/:
                strings = PayeeClass.allPayeesInDatabase();
                strings.sort(String.CASE_INSENSITIVE_ORDER);
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case CATEGORY_LOOKUP /*5*/:
                strings = CategoryClass.allCategoryNamesInDatabase();
                strings.sort(String.CASE_INSENSITIVE_ORDER);
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case CLASS_LOOKUP /*6*/:
                strings = ClassNameClass.allClassNamesInDatabase();
                strings.sort(String.CASE_INSENSITIVE_ORDER);
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case ID_LOOKUP /*7*/:
                strings = IDClass.allIDsInDatabase();
                strings.sort(String.CASE_INSENSITIVE_ORDER);
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case FILTER_TRANSACTION_TYPE /*8*/:
                strings = FilterClass.transactionTypes();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case FILTER_ACCOUNTS /*9*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT)));
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS)));
                populateGroupedOrFlatAccounts();
                break;

            case FILTER_DATES /*10*/:
                Bundle bundle = getIntent().getExtras();
                strings = FilterClass.dateRanges();
                if (bundle != null && strings.size() > ACCOUNT_TYPE_LOOKUP) {
                    strings.add(ACCOUNT_TYPE_LOOKUP, strings.remove(ACCOUNT_TYPE_LOOKUP) + "\n" + bundle.getString("FromDate") + "<->" + bundle.getString("ToDate"));
                }
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case FILTER_PAYEES /*11*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES)));
                populateGroupedOrFlatPayees();
                break;

            case FILTER_IDS /*12*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_IDS)));
                strings = IDClass.allIDsInDatabase();
                strings.sort(String.CASE_INSENSITIVE_ORDER);
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case FILTER_CLEARED /*13*/:
                strings = FilterClass.clearedTypes();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case FILTER_CATEGORIES /*14*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES)));
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED)));
                populateGroupedOrFlatCategories();
                break;

            case FILTER_CLASSES /*15*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES)));
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED)));
                populateGroupedOrFlatClasses();
                break;

            case REPEAT_TYPE /*16*/:
                for (String type : RepeatingTransactionClass.types()) {
                    this.lookupItems.add(LookupItem.item(type));
                }
                break;

            case ACCOUNT_LOOKUP_WITH_NONE /*18*/:
                this.lookupItems.add(LookupItem.item(SMMoney.getAppContext().getString(R.string.GENERAL_NONE)));
                strings = queryForAccounts();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case BUDGET_TYPE /*19*/:
                strings = CategoryClass.budgetTypes();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            case BUDGET_PERIOD /*20*/:
                strings = CategoryClass.periods();
                for (String s : strings) {
                    if (s != null && !s.isEmpty()) this.lookupItems.add(LookupItem.item(s));
                }
                break;

            default:
                this.lookupItems.add(LookupItem.item("Invalid Type Passed to LookupList"));
                break;
        }

        this.adapter.setItems(this.lookupItems);

        if (this.isMultiSelect) {
            preCheckItems();
        }
    }

    private void populateGroupedOrFlatAccounts() {
        ArrayList<String> allAccounts = queryForAccounts();
        allAccounts.sort(String.CASE_INSENSITIVE_ORDER);

        if (this.filterContext == null) {
            for (String acc : allAccounts) {
                this.lookupItems.add(LookupItem.item(acc));
            }
            return;
        }

        java.util.Map<String, Integer> counts = FilterClass.queryItemCountsForFilter(this.filterContext, FILTER_ACCOUNTS);
        List<LookupItem> matchingItems = new ArrayList<>();
        List<LookupItem> otherItems = new ArrayList<>();

        for (String acc : allAccounts) {
            Integer count = counts.get(acc);
            if (count != null && count > 0) {
                matchingItems.add(LookupItem.item(acc, acc, count));
            } else {
                otherItems.add(LookupItem.item(acc));
            }
        }

        if (!matchingItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_MATCHING_ITEMS)));
            this.lookupItems.addAll(matchingItems);
        } else {
            this.lookupItems.add(LookupItem.info(getString(R.string.LOOKUP_NO_MATCHING_ITEMS)));
        }

        if (!otherItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_OTHER_ITEMS)));
            this.lookupItems.addAll(otherItems);
        }
    }

    private void populateGroupedOrFlatCategories() {
        ArrayList<String> allCategories = CategoryClass.allCategoryNamesInDatabase();
        allCategories.sort(String.CASE_INSENSITIVE_ORDER);

        if (this.filterContext == null) {
            for (String cat : allCategories) {
                this.lookupItems.add(LookupItem.item(cat));
            }
            return;
        }

        java.util.Map<String, Integer> counts = FilterClass.queryItemCountsForFilter(this.filterContext, FILTER_CATEGORIES);

        // Update Unfiled count if present
        String unfiledLabel = SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED);
        Integer unfiledCount = counts.get(unfiledLabel);
        if (unfiledCount != null && unfiledCount > 0) {
            for (LookupItem item : this.lookupItems) {
                if (item.getKey().equals(unfiledLabel)) {
                    item.setCount(unfiledCount);
                    break;
                }
            }
        }

        List<LookupItem> matchingItems = new ArrayList<>();
        List<LookupItem> otherItems = new ArrayList<>();

        for (String cat : allCategories) {
            Integer count = counts.get(cat);
            if (count != null && count > 0) {
                matchingItems.add(LookupItem.item(cat, cat, count));
            } else {
                otherItems.add(LookupItem.item(cat));
            }
        }

        if (!matchingItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_MATCHING_ITEMS)));
            this.lookupItems.addAll(matchingItems);
        } else {
            this.lookupItems.add(LookupItem.info(getString(R.string.LOOKUP_NO_MATCHING_ITEMS)));
        }

        if (!otherItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_OTHER_ITEMS)));
            this.lookupItems.addAll(otherItems);
        }
    }

    private void populateGroupedOrFlatPayees() {
        ArrayList<String> allPayees = PayeeClass.allPayeesInDatabase();
        allPayees.sort(String.CASE_INSENSITIVE_ORDER);

        if (this.filterContext == null) {
            for (String payee : allPayees) {
                this.lookupItems.add(LookupItem.item(payee));
            }
            return;
        }

        java.util.Map<String, Integer> counts = FilterClass.queryItemCountsForFilter(this.filterContext, FILTER_PAYEES);
        List<LookupItem> matchingItems = new ArrayList<>();
        List<LookupItem> otherItems = new ArrayList<>();

        for (String payee : allPayees) {
            Integer count = counts.get(payee);
            if (count != null && count > 0) {
                matchingItems.add(LookupItem.item(payee, payee, count));
            } else {
                otherItems.add(LookupItem.item(payee));
            }
        }

        if (!matchingItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_MATCHING_ITEMS)));
            this.lookupItems.addAll(matchingItems);
        } else {
            this.lookupItems.add(LookupItem.info(getString(R.string.LOOKUP_NO_MATCHING_ITEMS)));
        }

        if (!otherItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_OTHER_ITEMS)));
            this.lookupItems.addAll(otherItems);
        }
    }

    private void populateGroupedOrFlatClasses() {
        ArrayList<String> allClasses = ClassNameClass.allClassNamesInDatabase();
        allClasses.sort(String.CASE_INSENSITIVE_ORDER);

        if (this.filterContext == null) {
            for (String cls : allClasses) {
                this.lookupItems.add(LookupItem.item(cls));
            }
            return;
        }

        java.util.Map<String, Integer> counts = FilterClass.queryItemCountsForFilter(this.filterContext, FILTER_CLASSES);

        // Update Unfiled count if present
        String unfiledLabel = SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED);
        Integer unfiledCount = counts.get(unfiledLabel);
        if (unfiledCount != null && unfiledCount > 0) {
            for (LookupItem item : this.lookupItems) {
                if (item.getKey().equals(unfiledLabel)) {
                    item.setCount(unfiledCount);
                    break;
                }
            }
        }

        List<LookupItem> matchingItems = new ArrayList<>();
        List<LookupItem> otherItems = new ArrayList<>();

        for (String cls : allClasses) {
            Integer count = counts.get(cls);
            if (count != null && count > 0) {
                matchingItems.add(LookupItem.item(cls, cls, count));
            } else {
                otherItems.add(LookupItem.item(cls));
            }
        }

        if (!matchingItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_MATCHING_ITEMS)));
            this.lookupItems.addAll(matchingItems);
        } else {
            this.lookupItems.add(LookupItem.info(getString(R.string.LOOKUP_NO_MATCHING_ITEMS)));
        }

        if (!otherItems.isEmpty()) {
            this.lookupItems.add(LookupItem.header(getString(R.string.LOOKUP_OTHER_ITEMS)));
            this.lookupItems.addAll(otherItems);
        }
    }

    private void preCheckItems() {
        String currentSelection = getIntent().getStringExtra("currentSelection");
        if (currentSelection == null || currentSelection.isEmpty() || currentSelection.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL))) {
            // Default check "All" items if nothing selected
            for (LookupItem item : this.lookupItems) {
                if (isAllItem(item)) {
                    this.adapter.setItemChecked(item.getKey(), true);
                    break;
                }
            }
            return;
        }
        String[] selected = currentSelection.split(";");
        for (String s : selected) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                // Support legacy saved filters that had "Current Account" instead of "Currently Active Account"
                if (this.currentType == FILTER_ACCOUNTS && trimmed.equals("Current Account")) {
                    boolean foundExactRealAccount = false;
                    for (LookupItem item : this.lookupItems) {
                        if (!isAllItem(item) && item.getKey().equals("Current Account")) {
                            foundExactRealAccount = true;
                            break;
                        }
                    }
                    if (!foundExactRealAccount) {
                        trimmed = SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT);
                    }
                }
                this.adapter.setItemChecked(trimmed, true);
            }
        }
    }

    private void reloadData() {
        setupList();
    }

    private ArrayList<String> queryForAccounts() {
        ArrayList<String> names = new ArrayList<>();
        for (AccountClass accountClass : AccountDB.queryOnViewType(0)) {
            names.add(accountClass.getAccount());
        }
        return names;
    }

    private void onListItemClick(String selectedText) {
        if (canEdit() && (getIntent().getIntExtra("ONLY SAVED", 0) == 1)) {
            Snackbar.make(this.recyclerView, "Swipe right to rename, left to delete", Snackbar.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent();
        i.putExtra("selection", selectedText);
        setResult(this.currentType, i); // Return currentType to support FilterEditActivity
        finish();
    }

    public String getTypeAsString() {
        return switch (this.currentType) {
            case ACCOUNT_TYPE_LOOKUP, FILTER_TRANSACTION_TYPE, REPEAT_TYPE, BUDGET_TYPE /*19*/ ->
                    SMMoney.getAppContext().getString(R.string.ACCOUNT_TYPE_TITLE);
            case ACCOUNT_LOOKUP, ACCOUNT_LOOKUP_TRANS, FILTER_ACCOUNTS,
                 ACCOUNT_LOOKUP_WITH_NONE /*18*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_ACCOUNTS);
            case PAYEE_LOOKUP, FILTER_PAYEES /*11*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_PAYEE_TITLE);
            case CATEGORY_LOOKUP, FILTER_CATEGORIES /*14*/ ->
                    SMMoney.getAppContext().getString(R.string.GENERAL_CATEGORY_TITLE);
            case CLASS_LOOKUP, FILTER_CLASSES /*15*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_CLASSES);
            case ID_LOOKUP, FILTER_IDS /*12*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_ID_TITLE);
            case FILTER_DATES /*10*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES);
            case FILTER_CLEARED /*13*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED);
            case BUDGET_PERIOD /*20*/ -> SMMoney.getAppContext().getString(R.string.BUDGETS_PERIOD);
            default -> "Select item";
        };
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.isMultiSelect) {
            menu.add(0, 2 /* MENU_DONE */, 0, R.string.GENERAL_DONE).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        }
        if (this.currentType != PAYEE_LOOKUP && this.currentType != CATEGORY_LOOKUP && this.currentType != CLASS_LOOKUP && this.currentType != ID_LOOKUP) {
            return this.isMultiSelect;
        }
        int MENU_ADD = 1;
        menu.add(0, MENU_ADD, 0, R.string.LOOKUPS_NEW_ITEM).setIcon(R.drawable.ic_add_circle_outline_white_24dp_svg).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (this.isMultiSelect) {
                returnDoneResult();
            } else {
                getOnBackPressedDispatcher().onBackPressed();
            }
            return true;
        }
        if (item.getItemId() == 2 /* MENU_DONE */) {
            returnDoneResult();
            return true;
        }
        if (item.getItemId() != 1 /* MENU_ADD */) {
            return super.onOptionsItemSelected(item);
        }

        final int theItem = this.currentType;
        if (theItem == LookupsListActivity.CATEGORY_LOOKUP) {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_rename_lookup, null);
            EditText input = dialogView.findViewById(R.id.edit_new_name);
            View typeSection = dialogView.findViewById(R.id.layout_category_type);
            RadioGroup typeGroup = dialogView.findViewById(R.id.category_type_group);
            RadioButton radioExpense = dialogView.findViewById(R.id.radio_category_expense);
            RadioButton radioIncome = dialogView.findViewById(R.id.radio_category_income);
            TextView helperText = dialogView.findViewById(R.id.helper_text);

            // Hide rename scope controls for "New Item" dialog
            dialogView.findViewById(R.id.label_scope).setVisibility(View.GONE);
            dialogView.findViewById(R.id.scope_group).setVisibility(View.GONE);
            helperText.setVisibility(View.GONE);

            // Show category type selector
            typeSection.setVisibility(View.VISIBLE);

            int labelColor = PocketMoneyThemes.fieldLabelColor();
            int textColor = PocketMoneyThemes.primaryCellTextColor();
            ColorStateList tint = ColorStateList.valueOf(PocketMoneyThemes.currentTintColor());

            ((TextView) dialogView.findViewById(R.id.label_new_name)).setTextColor(labelColor);
            ((TextView) dialogView.findViewById(R.id.label_category_type)).setTextColor(labelColor);
            input.setTextColor(textColor);
            View underline = dialogView.findViewById(R.id.edit_underline);
            underline.setBackgroundColor(PocketMoneyThemes.currentTintColor());

            radioExpense.setTextColor(textColor);
            radioExpense.setButtonTintList(tint);
            radioIncome.setTextColor(textColor);
            radioIncome.setButtonTintList(tint);

            AlertDialog dialog = new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme())
                    .setTitle(R.string.LOOKUPS_NEW_ITEM)
                    .setView(dialogView)
                    .setPositiveButton(R.string.GENERAL_OK, (d, which) -> {
                        String value = input.getText().toString().trim();
                        if (value.isEmpty()) return;
                        int catType = (typeGroup.getCheckedRadioButtonId() == R.id.radio_category_income)
                                ? Enums.kCategoryIncome : Enums.kCategoryExpense;
                        CategoryClass.insertIntoDatabase(value, catType);
                        LookupsListActivity.this.reloadData();
                    })
                    .setNegativeButton(R.string.GENERAL_CANCEL, null)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            dialog.setOnShowListener(d -> input.requestFocus());
            dialog.show();
            return true;
        }

        AlertDialog.Builder alert = new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme());
        final EditText input = new EditText(this);
        alert.setTitle(R.string.LOOKUPS_NEW_ITEM);
        alert.setView(input);
        alert.setPositiveButton(R.string.GENERAL_OK, (dialog, whichButton) -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) return;
            switch (theItem) {
                case LookupsListActivity.PAYEE_LOOKUP /*4*/:
                    PayeeClass.insertIntoDatabase(value);
                    break;
                case LookupsListActivity.CLASS_LOOKUP /*6*/:
                    ClassNameClass.insertIntoDatabase(value);
                    break;
                case LookupsListActivity.ID_LOOKUP /*7*/:
                    IDClass.insertIntoDatabase(value);
                    break;
            }
            LookupsListActivity.this.reloadData();
        });
        alert.setNegativeButton(R.string.GENERAL_CANCEL, (dialog, whichButton) -> dialog.cancel());
        alert.show();
        return true;
    }

    private void renameItem(String originalString) {
        final int theItem = this.currentType;
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_rename_lookup, null);
        EditText input = dialogView.findViewById(R.id.edit_new_name);
        RadioGroup scopeGroup = dialogView.findViewById(R.id.scope_group);
        RadioButton scopePopup = dialogView.findViewById(R.id.scope_popup_only);
        RadioButton scopeEverywhere = dialogView.findViewById(R.id.scope_everywhere);
        TextView helperText = dialogView.findViewById(R.id.helper_text);
        View typeSection = dialogView.findViewById(R.id.layout_category_type);
        RadioGroup typeGroup = dialogView.findViewById(R.id.category_type_group);
        RadioButton radioExpense = dialogView.findViewById(R.id.radio_category_expense);
        RadioButton radioIncome = dialogView.findViewById(R.id.radio_category_income);

        // Theme the dialog elements
        int labelColor = PocketMoneyThemes.fieldLabelColor();
        int textColor = PocketMoneyThemes.primaryCellTextColor();
        ColorStateList tint = ColorStateList.valueOf(PocketMoneyThemes.currentTintColor());

        ((TextView) dialogView.findViewById(R.id.label_new_name)).setTextColor(labelColor);
        ((TextView) dialogView.findViewById(R.id.label_scope)).setTextColor(labelColor);
        helperText.setTextColor(textColor);
        
        input.setText(originalString);
        input.setTextColor(textColor);
        
        View underline = dialogView.findViewById(R.id.edit_underline);
        underline.setBackgroundColor(PocketMoneyThemes.currentTintColor());
        
        scopePopup.setTextColor(textColor);
        scopePopup.setButtonTintList(tint);
        scopePopup.setText(SMMoney.getAppContext().getString(R.string.LOOKUPS_POPUPLIST));
        
        scopeEverywhere.setTextColor(textColor);
        scopeEverywhere.setButtonTintList(tint);
        scopeEverywhere.setText(SMMoney.getAppContext().getString(R.string.LOOKUPS_EVERYWHERE));
        
        helperText.setText(getString(R.string.BUDGETS_DIALOG_RENAME_LOOKUP_HELPER_TEXT));

        CategoryClass existingCategory = null;
        if (theItem == LookupsListActivity.CATEGORY_LOOKUP) {
            typeSection.setVisibility(View.VISIBLE);
            ((TextView) dialogView.findViewById(R.id.label_category_type)).setTextColor(labelColor);
            radioExpense.setTextColor(textColor);
            radioExpense.setButtonTintList(tint);
            radioIncome.setTextColor(textColor);
            radioIncome.setButtonTintList(tint);

            int catId = CategoryClass.idForCategory(originalString);
            if (catId > 0) {
                existingCategory = new CategoryClass(catId);
                if (existingCategory.getType() == Enums.kCategoryIncome) {
                    radioIncome.setChecked(true);
                } else {
                    radioExpense.setChecked(true);
                }
            }
        } else {
            typeSection.setVisibility(View.GONE);
        }

        final CategoryClass finalExistingCat = existingCategory;

        AlertDialog dialog = new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme())
                .setTitle(R.string.LOOKUPS_RENAMEITEM)
                .setView(dialogView)
                .setPositiveButton(R.string.GENERAL_OK, (d, which) -> {
                    String value = input.getText().toString().trim();
                    if (value.isEmpty()) return;
                    
                    boolean updateEverywhere = (scopeGroup.getCheckedRadioButtonId() == R.id.scope_everywhere);
                    
                    switch (theItem) {
                        case LookupsListActivity.PAYEE_LOOKUP /*4*/:
                            PayeeClass.renameFromToInDatabase(originalString, value, updateEverywhere);
                            break;
                        case LookupsListActivity.CATEGORY_LOOKUP /*5*/:
                            CategoryClass.renameFromToInDatabase(originalString, value, updateEverywhere);
                            if (finalExistingCat != null) {
                                int selectedType = (typeGroup.getCheckedRadioButtonId() == R.id.radio_category_income)
                                        ? Enums.kCategoryIncome : Enums.kCategoryExpense;
                                if (finalExistingCat.getType() != selectedType) {
                                    finalExistingCat.setType(selectedType);
                                    finalExistingCat.saveToDatabase();
                                }
                            }
                            break;
                        case LookupsListActivity.CLASS_LOOKUP /*6*/:
                            ClassNameClass.renameFromToInDatabase(originalString, value, updateEverywhere);
                            break;
                        case LookupsListActivity.ID_LOOKUP /*7*/:
                            IDClass.renameFromToInDatabase(originalString, value, updateEverywhere);
                            break;
                    }
                    reloadData();
                })
                .setNegativeButton(R.string.GENERAL_CANCEL, null)
                .create();

        // Ensure keyboard and focus are handled when dialog is shown
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        
        dialog.setOnShowListener(d -> {
            input.requestFocus();
            input.selectAll();
        });
        
        dialog.show();
    }

    private void deleteItem(String value) {
        if (this.currentType == CATEGORY_LOOKUP) {
            CategoryClass category = new CategoryClass(CategoryClass.idForCategory(value));
            if (category.hasBudget()) {
                new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme())
                        .setTitle(R.string.GENERAL_DELETE)
                        .setMessage(R.string.CATEGORY_DELETE_HAS_BUDGET_BODY)
                        .setPositiveButton(R.string.GENERAL_DELETE, (dialog, which) -> {
                            category.deleteFromDatabase();
                            CategoryBudgetClass.deleteCategoryBudgetItemsForCateory(value);
                            reloadData();
                        })
                        .setNegativeButton(R.string.GENERAL_CANCEL, null)
                        .show();
                return;
            }
        }

        new AlertDialog.Builder(this, PocketMoneyThemes.dialogTheme())
                .setTitle(R.string.GENERAL_DELETE)
                .setMessage((R.string.GENERAL_DELETE) + " '" + value + "'?")
                .setPositiveButton(R.string.GENERAL_DELETE, (dialog, which) -> {
                    switch (this.currentType) {
                        case PAYEE_LOOKUP /*4*/:
                            new PayeeClass(PayeeClass.idForPayee(value)).deleteFromDatabase();
                            break;
                        case CATEGORY_LOOKUP /*5*/:
                            new CategoryClass(CategoryClass.idForCategory(value)).deleteFromDatabase();
                            break;
                        case CLASS_LOOKUP /*6*/:
                            new ClassNameClass(ClassNameClass.idForClass(value)).deleteFromDatabase();
                            break;
                        case ID_LOOKUP /*7*/:
                            new IDClass(IDClass.idForID(value)).deleteFromDatabase();
                            break;
                    }
                    reloadData();
                })
                .setNegativeButton(R.string.GENERAL_CANCEL, null)
                .show();
    }

    private void returnDoneResult() {
        List<String> selectedList = new ArrayList<>();
        Set<String> selectedKeys = this.adapter.getSelectedKeys();
        boolean hasSpecificSelection = false;
        String allItemValue = "";

        for (LookupItem item : this.lookupItems) {
            if (item.isHeader()) continue;
            String key = item.getKey();
            if (selectedKeys.contains(key)) {
                if (isAllItem(item)) {
                    allItemValue = key;
                } else {
                    if (!selectedList.contains(key)) {
                        selectedList.add(key);
                    }
                    hasSpecificSelection = true;
                }
            }
        }
        
        String result = hasSpecificSelection ? String.join(";", selectedList) : allItemValue;
        
        Intent i = new Intent();
        i.putExtra("selection", result);
        setResult(this.currentType, i); // Return currentType to support FilterEditActivity
        finish();
    }
}
