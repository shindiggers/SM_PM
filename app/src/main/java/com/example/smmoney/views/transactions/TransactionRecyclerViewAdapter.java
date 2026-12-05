package com.example.smmoney.views.transactions;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smmoney.R;
import com.example.smmoney.database.AccountDB;
import com.example.smmoney.database.TransactionDB;
import com.example.smmoney.misc.CalExt;
import com.example.smmoney.misc.Enums;
import com.example.smmoney.misc.PMGlobal;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.misc.Prefs;
import com.example.smmoney.records.AccountClass;
import com.example.smmoney.records.RepeatingTransactionClass;
import com.example.smmoney.records.TransactionClass;
import com.example.smmoney.views.CheckBoxTint;

import java.util.ArrayList;
import java.util.GregorianCalendar;

public class TransactionRecyclerViewAdapter extends RecyclerView.Adapter<TransactionRecyclerViewAdapter.TransactionViewHolder> {
    private ArrayList<TransactionClass> elements = new ArrayList<>();
    private final Context mContext;
    private final LayoutInflater mInflater;
    private ArrayList<RepeatingTransactionClass> activeRepeatingSchedules = null;

    public TransactionRecyclerViewAdapter(Context context) {
        this.mContext = context;
        this.mInflater = LayoutInflater.from(mContext);
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setElements(ArrayList<TransactionClass> aList) {
        this.elements = aList;
        this.activeRepeatingSchedules = TransactionDB.queryAllRepeatingTransactionsIncludingDeleted();
        // Full refresh is appropriate as the entire list is replaced
        notifyDataSetChanged();
    }

    public ArrayList<TransactionClass> getElements() {
        return this.elements;
    }

    public int getCount() {
        return elements.size();
    }

    public Object getItem(int position) {
        if (position >= 0 && position < elements.size()) {
            return elements.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.transaction_row, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionClass transaction = elements.get(position);
        holder.bind(transaction, position);
    }

    @Override
    public int getItemCount() {
        return elements.size();
    }

    public class TransactionViewHolder extends RecyclerView.ViewHolder {
        TransactionClass transaction;
        final TextView date;
        final TextView payee;
        final TextView amount;
        final TextView checkNumber;
        final TextView category;
        final TextView runningTotal;
        final CheckBox selected;
        final android.widget.ImageView scheduleActionIcon;
        final View therow;

        private boolean isRepeatingInstance(TransactionClass trans) {
            if (activeRepeatingSchedules == null || activeRepeatingSchedules.isEmpty() || trans == null) {
                return false;
            }
            for (RepeatingTransactionClass rt : activeRepeatingSchedules) {
                if (rt.getTransaction() != null) {
                    TransactionClass template = rt.getTransaction();

                    // 1. Direct match (Regular transactions and originating side of transfers)
                    boolean directMatch = template.getAccount() != null && template.getAccount().equalsIgnoreCase(trans.getAccount()) &&
                            template.getPayee() != null && template.getPayee().equalsIgnoreCase(trans.getPayee()) &&
                            Math.abs(template.getSubTotal() - trans.getSubTotal()) < 0.001;

                    // 2. Transfer counterpart match (Destination side of a repeating transfer)
                    boolean transferMatch = false;
                    if (!directMatch && (trans.isTransfer() || template.isTransfer())) {
                        String transAccount = trans.getAccount();
                        String transTransferTo = trans.getTransferToAccount();
                        String tmplAccount = template.getAccount();
                        String tmplTransferTo = template.getTransferToAccount();

                        if (transAccount != null && transAccount.equalsIgnoreCase(tmplTransferTo) &&
                            transTransferTo != null && transTransferTo.equalsIgnoreCase(tmplAccount)) {
                            // Opposite signs for opposite sides of the transfer
                            if (Math.abs(Math.abs(template.getSubTotal()) - Math.abs(trans.getSubTotal())) < 0.001 ||
                                Math.abs(template.getSubTotal() + trans.getSubTotal()) < 0.001) {
                                transferMatch = true;
                            }
                        }
                    }

                    if ((directMatch || transferMatch) && rt.matchesHistoricalOccurrence(trans.getDate())) {
                        return true;
                    }
                }
            }
            return false;
        }

        TransactionViewHolder(View v) {
            super(v);
            therow = v.findViewById(R.id.therow);
            date = v.findViewById(R.id.datetextview);
            payee = v.findViewById(R.id.payeetextview);
            amount = v.findViewById(R.id.amounttextview);
            checkNumber = v.findViewById(R.id.checknumbertextview);
            category = v.findViewById(R.id.categorytextview);
            runningTotal = v.findViewById(R.id.runningtotaltextview);
            selected = v.findViewById(R.id.selected);
            scheduleActionIcon = v.findViewById(R.id.schedule_action_icon);

            scheduleActionIcon.setOnClickListener(v1 -> handleScheduleAction());
            therow.setOnClickListener(v1 -> {
                if (transaction != null && transaction.isProjectedTransaction) {
                    handleScheduleAction();
                    return;
                }
                Intent i = new Intent(mContext, TransactionEditActivity.class);
                i.putExtra("Transaction", transaction);
                if (mContext instanceof TransactionsActivity) {
                    ((TransactionsActivity) mContext).editLauncher.launch(i);
                } else {
                    mContext.startActivity(i);
                }
            });

            selected.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (!PMGlobal.programaticUpdate) {
                    transaction.hydrate();
                    transaction.setCleared(isChecked);
                    transaction.saveToDatabase();
                    if (mContext instanceof TransactionsActivity) {
                        ((TransactionsActivity) mContext).reloadData();
                        ((TransactionsActivity) mContext).reloadBalanceBar();
                    }
                }
            });
        }

        private void handleScheduleAction() {
            if (transaction == null || !transaction.isProjectedTransaction) return;

            if (!transaction.canPostNow) {
                Toast.makeText(mContext, mContext.getString(R.string.SCHEDULED_MUST_POST_EARLIER, CalExt.descriptionWithShortDate(transaction.getDate())), Toast.LENGTH_SHORT).show();
                return;
            }

            CharSequence[] options = new CharSequence[]{
                    mContext.getString(R.string.SCHEDULED_POST_NOW),
                    mContext.getString(R.string.SCHEDULED_SKIP_OCCURRENCE),
                    mContext.getString(R.string.GENERAL_CANCEL)
            };
            new androidx.appcompat.app.AlertDialog.Builder(mContext, PocketMoneyThemes.dialogTheme())
                    .setTitle(R.string.SCHEDULED_TRANSACTION_TITLE)
                    .setItems(options, (dialog, which) -> {
                        RepeatingTransactionClass rtc = new RepeatingTransactionClass(transaction.repeatingScheduleID);
                        rtc.hydrate();
                        if (which == 0) { // Post Now
                            GregorianCalendar postDate = (transaction.getDate() != null) ? transaction.getDate() : rtc.getTransaction().getDate();
                            rtc.postAndAdvanceTransaction(rtc.getTransaction().getSubTotal(), postDate);
                            rtc.saveToDatabase();
                            if (mContext instanceof TransactionsActivity) {
                                ((TransactionsActivity) mContext).reloadData();
                                ((TransactionsActivity) mContext).reloadBalanceBar();
                            }
                        } else if (which == 1) { // Skip Occurrence
                            new androidx.appcompat.app.AlertDialog.Builder(mContext, PocketMoneyThemes.dialogTheme())
                                    .setTitle(R.string.SCHEDULED_SKIP_CONFIRM_TITLE)
                                    .setMessage(mContext.getString(R.string.SCHEDULED_SKIP_CONFIRM_MESSAGE, CalExt.descriptionWithShortDate(transaction.getDate())))
                                    .setPositiveButton(R.string.SCHEDULED_SKIP_CONFIRM_TITLE, (d, w) -> {
                                        rtc.advanceTransactionDateToNextPostDateAfterDate(rtc.getTransaction().getDate());
                                        rtc.saveToDatabase();
                                        if (mContext instanceof TransactionsActivity) {
                                            ((TransactionsActivity) mContext).reloadData();
                                            ((TransactionsActivity) mContext).reloadBalanceBar();
                                        }
                                    })
                                    .setNegativeButton(R.string.GENERAL_CANCEL, null)
                                    .show();
                        }
                    })
                    .show();
        }

        void bind(TransactionClass trans, int position) {
            this.transaction = trans;
            
            // Ported logic from TransactionRowHolder.setTransaction
            if (willDisplay(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_DATE_FIELD), this.date)) {
                this.date.setText(CalExt.descriptionWithShortDate(this.transaction.getDate()).replaceFirst("197", "7").replaceFirst("198", "8").replaceFirst("199", "9").replaceFirst("200", "0").replaceFirst("201", "1").replaceFirst("202", "2").replaceFirst("203", "3").replaceFirst("204", "4"));
                if (this.transaction.isRepeatingTransaction || isRepeatingInstance(this.transaction)) {
                    this.date.setTextColor(0xFFFF9800); // Orange highlight for repeating transactions
                } else {
                    this.date.setTextColor(PocketMoneyThemes.alternateCellTextColor());
                }
            }

            if (this.transaction.getType() != Enums.kTransactionTypeTransferFrom && this.transaction.getType() != Enums.kTransactionTypeTransferTo) {
                this.payee.setText(this.transaction.getPayee());
            } else if (Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_TRANSTOANDTO_FIELD)) {
                CharSequence payeeText = !this.transaction.getPayee().isEmpty() ? this.transaction.getPayee() : (this.transaction.getTransferToAccount() == null || this.transaction.getTransferToAccount().isEmpty()) ? "" : mContext.getString(R.string.splits_transfer_to_account, this.transaction.getTransferToAccount());
                this.payee.setText(payeeText);
            } else if (!(this.transaction.getTransferToAccount() == null || this.transaction.getTransferToAccount().isEmpty())) {
                this.payee.setText(mContext.getString(R.string.splits_transfer_to_account, this.transaction.getTransferToAccount()));
            }

            if (this.transaction.getDate().after(CalExt.endOfDay(new GregorianCalendar()))) {
                this.payee.setTextColor(PocketMoneyThemes.alternateCellTextColor());
            } else {
                this.payee.setTextColor(PocketMoneyThemes.primaryCellTextColor());
            }
            // TODO: Add CheckBoxPreferences for "Red Withdrawals" and "Black Deposits" / amount color styling
            if (this.transaction.getType() == Enums.kTransactionTypeWithdrawal || this.transaction.getType() == Enums.kTransactionTypeTransferTo) {
                this.amount.setText(this.transaction.subTotalAsCurrency());
                this.amount.setTextColor(PocketMoneyThemes.redLabelColor());
            } else {
                this.amount.setText(this.transaction.subTotalAsCurrency());
                this.amount.setTextColor(PocketMoneyThemes.greenDepositColor());
            }

            if (willDisplay(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_ID_FIELD), this.checkNumber)) {
                String chk = this.transaction.getCheckNumber();
                if (chk != null) {
                    if (!Prefs.getBooleanPref(Prefs.TRANSACTIONS_TRUNCATE_ID) && chk.length() > 7) {
                        this.checkNumber.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
                        this.date.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    }
                    this.checkNumber.setText(chk);
                } else {
                    this.checkNumber.setText("");
                }
            }

            String categoryNotesString = "";
            if (Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_CATEGORY_FIELD)) {
                this.category.setTextColor(PocketMoneyThemes.alternateCellTextColor());
                if (this.transaction.getNumberOfSplits() > 1) {
                    categoryNotesString = mContext.getString(R.string.GENERAL_SPLITS);
                } else {
                    String cat = this.transaction.getCategory();
                    categoryNotesString = cat != null ? cat : "";
                }
            }

            if (Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_CLASS_FIELD)) {
                String className = this.transaction.getClassName();
                if (className != null && !className.isEmpty()) {
                    if (!categoryNotesString.isEmpty()) {
                        categoryNotesString += "/" + className;
                    } else {
                        categoryNotesString = className;
                    }
                }
            }

            if (Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_NOTES_FIELD)) {
                String memo = this.transaction.getMemo();
                if (memo != null && !memo.isEmpty()) {
                    if (!categoryNotesString.isEmpty()) {
                        categoryNotesString += " • " + memo;
                    } else {
                        categoryNotesString = memo;
                    }
                }
            }
            this.category.setText(categoryNotesString);

            if (willDisplay(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_RUNNING_FIELD), this.runningTotal)) {
                this.runningTotal.setText(this.transaction.runningBalanceAsCurrency());
                AccountClass act = AccountDB.recordFor(this.transaction.getAccount());
                if (act != null && act.balanceExceedsLimitWithRunningBalance(this.transaction.runningBalance)) {
                    this.runningTotal.setTextColor(PocketMoneyThemes.redLabelColor());
                } else {
                    this.runningTotal.setTextColor(PocketMoneyThemes.alternateCellTextColor());
                }
            }

            this.checkNumber.setTextColor(PocketMoneyThemes.alternateCellTextColor());
            this.category.setTextColor(PocketMoneyThemes.alternateCellTextColor());
            
            PMGlobal.programaticUpdate = true;
            this.selected.setChecked(this.transaction.getCleared());
            CheckBoxTint.colorCheckBox(this.selected);
            PMGlobal.programaticUpdate = false;

            if (this.transaction.isProjectedTransaction) {
                // Ghost transaction: themed alternating row banding (20% darker than standard rows)
                if (position % 2 == 0) {
                    itemView.setBackgroundColor(PocketMoneyThemes.ghostPrimaryRowColor());
                } else {
                    itemView.setBackgroundColor(PocketMoneyThemes.ghostAlternatingRowColor());
                }
                this.selected.setVisibility(View.GONE);
                this.scheduleActionIcon.setVisibility(View.VISIBLE);
                if (this.transaction.canPostNow) {
                    this.scheduleActionIcon.setAlpha(1.0f);
                    this.scheduleActionIcon.setColorFilter(0xFFFF9800); // Prominent orange
                } else {
                    this.scheduleActionIcon.setAlpha(0.35f);
                    this.scheduleActionIcon.setColorFilter(0xFF888888); // Greyed out for future occurrences
                }
                
                // Format date as dd/MM/yy without 4-digit year, matching standard rows
                String shortDate = CalExt.descriptionWithShortDate(this.transaction.getDate())
                        .replaceFirst("197", "7").replaceFirst("198", "8").replaceFirst("199", "9")
                        .replaceFirst("200", "0").replaceFirst("201", "1").replaceFirst("202", "2")
                        .replaceFirst("203", "3").replaceFirst("204", "4");
                this.date.setText(shortDate);
                this.date.setTextColor(0xFFFF9800);
                if (willDisplay(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_ID_FIELD), this.checkNumber)) {
                    this.checkNumber.setText(R.string.SCHEDULED_LABEL);
                    this.checkNumber.setTextColor(0xFFFF9800);
                }
            } else {
                this.selected.setVisibility(View.VISIBLE);
                this.scheduleActionIcon.setVisibility(View.GONE);
                if (position % 2 == 0) {
                    itemView.setBackgroundResource(PocketMoneyThemes.primaryRowSelector());
                } else {
                    itemView.setBackgroundResource(PocketMoneyThemes.alternatingRowSelector());
                }
            }
        }

        private boolean willDisplay(boolean show, View theView) {
            if (show) {
                theView.setVisibility(View.VISIBLE);
            } else {
                theView.setVisibility(View.INVISIBLE);
            }
            return show;
        }
    }
}
