package com.example.smmoney.views.forecast;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smmoney.R;
import com.example.smmoney.database.TransactionDB;
import com.example.smmoney.misc.CalExt;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.misc.Prefs;
import com.example.smmoney.records.RepeatingTransactionClass;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class FutureBalanceDialogHelper {

    public interface OnFutureBalanceConfigChangedListener {
        void onConfigChanged();
    }

    public static GregorianCalendar calculateNextIncomeDate() {
        GregorianCalendar today = CalExt.beginningOfToday();
        GregorianCalendar maxHorizonDate = CalExt.endOfDay(CalExt.addDays((GregorianCalendar) today.clone(), 40));
        ArrayList<RepeatingTransactionClass> repeatingList = TransactionDB.queryAllRepeatingTransactions();

        double maxIncomeAmount = findMaxRecurringIncomeAmount(repeatingList);
        if (maxIncomeAmount <= 0.0d) {
            return null;
        }

        // Qualifying threshold: must be at least 50% of the largest recurring regular income to filter out trivial rebates/interest
        double primaryIncomeThreshold = maxIncomeAmount * 0.50d;

        // 2. Find the earliest upcoming occurrence among qualifying primary incomes strictly within the 40-day horizon
        GregorianCalendar nextIncomeDate = null;
        for (RepeatingTransactionClass rtc : repeatingList) {
            if (rtc.getType() == com.example.smmoney.misc.Enums.repeatYearly || rtc.getType() == com.example.smmoney.misc.Enums.repeatingOnce || rtc.getType() == com.example.smmoney.misc.Enums.repeatNone) {
                continue;
            }
            com.example.smmoney.records.TransactionClass tx = rtc.getTransaction();
            if (tx == null || tx.isTransfer() || (tx.getTransferToAccount() != null && !tx.getTransferToAccount().isEmpty())) {
                continue;
            }

            if (tx.getSubTotal() >= primaryIncomeThreshold) {
                GregorianCalendar nextDate = null;
                if (rtc.lastProcessedDate != null) {
                    nextDate = rtc.getNextTransactionDateAfter(rtc.lastProcessedDate);
                }
                if (nextDate == null) {
                    nextDate = (GregorianCalendar) tx.getDate().clone();
                }
                while (nextDate != null && nextDate.before(today)) {
                    nextDate = rtc.getNextTransactionDateAfter(nextDate);
                }
                // Must be upcoming today or future, and capped within the 40-day lookahead horizon
                if (nextDate != null && (nextDate.after(today) || nextDate.equals(today)) && !nextDate.after(maxHorizonDate)) {
                    if (nextIncomeDate == null || nextDate.before(nextIncomeDate)) {
                        nextIncomeDate = (GregorianCalendar) nextDate.clone();
                    }
                }
            }
        }
        return nextIncomeDate;
    }

    private static double findMaxRecurringIncomeAmount(ArrayList<RepeatingTransactionClass> repeatingList) {
        // 1. Identify the maximum recurring income amount from regular payroll/cadence repeats
        // Strictly exclude internal transfers, one-time items, and annual/yearly transactions (e.g. annual bonus)
        double maxIncomeAmount = 0.0d;
        for (RepeatingTransactionClass rtc : repeatingList) {
            if (rtc.getType() == com.example.smmoney.misc.Enums.repeatYearly || rtc.getType() == com.example.smmoney.misc.Enums.repeatingOnce || rtc.getType() == com.example.smmoney.misc.Enums.repeatNone) {
                continue;
            }
            com.example.smmoney.records.TransactionClass tx = rtc.getTransaction();
            if (tx != null && !tx.isTransfer() && (tx.getTransferToAccount() == null || tx.getTransferToAccount().isEmpty())) {
                if (tx.getSubTotal() > maxIncomeAmount) {
                    maxIncomeAmount = tx.getSubTotal();
                }
            }
        }
        return maxIncomeAmount;
    }

    public static String getFutureBalanceLabel() {
        long balanceOnDate = Prefs.getLongPref(Prefs.BALANCEONDATE);
        boolean includeRepeating = Prefs.getBooleanPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING);

        if (balanceOnDate <= 0) {
            return com.example.smmoney.SMMoney.getAppContext().getString(R.string.SHOW_BALANCES_FUTURE_ALL_POSTED);
        }

        GregorianCalendar cal = new GregorianCalendar();
        cal.setTimeInMillis(balanceOnDate);
        String dateStr = CalExt.descriptionWithShortDate(cal);

        if (includeRepeating) {
            return com.example.smmoney.SMMoney.getAppContext().getString(R.string.SHOW_BALANCES_FORECAST_TO, dateStr);
        } else {
            return com.example.smmoney.SMMoney.getAppContext().getString(R.string.SHOW_BALANCES_FUTURE_TO_POSTED, dateStr);
        }
    }

    public static void showBottomSheet(AppCompatActivity activity, OnFutureBalanceConfigChangedListener listener) {
        BottomSheetDialog sheetDialog = new BottomSheetDialog(activity, R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(activity).inflate(R.layout.dialog_future_balance_sheet, activity.findViewById(android.R.id.content), false);
        sheetDialog.setContentView(sheetView);

        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setShape(GradientDrawable.RECTANGLE);
        bgDrawable.setCornerRadii(new float[]{32, 32, 32, 32, 0, 0, 0, 0});
        bgDrawable.setColor(PocketMoneyThemes.cardBackgroundColor());
        sheetView.setBackground(bgDrawable);

        sheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackground(new ColorDrawable(Color.TRANSPARENT));
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setFitToContents(true);
                behavior.setSkipCollapsed(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        // Setup subtitles with current values
        TextView nextIncomeSubtitle = sheetView.findViewById(R.id.text_forecast_next_income_subtitle);
        GregorianCalendar nextIncome = calculateNextIncomeDate();
        if (nextIncome != null) {
            nextIncomeSubtitle.setText(activity.getString(R.string.FUTURE_FORECAST_NEXT_INCOME_SUBTITLE_PREFIX, CalExt.descriptionWithShortDate(nextIncome)));
        } else {
            nextIncomeSubtitle.setText(activity.getString(R.string.FUTURE_FORECAST_NEXT_INCOME_NONE));
        }

        TextView endOfMonthSubtitle = sheetView.findViewById(R.id.text_forecast_end_of_month_subtitle);
        GregorianCalendar endOfMonth = CalExt.endOfDay(CalExt.endOfMonth(new GregorianCalendar()));
        endOfMonthSubtitle.setText(activity.getString(R.string.FUTURE_FORECAST_END_OF_MONTH_SUBTITLE_PREFIX, CalExt.descriptionWithShortDate(endOfMonth)));

        TextView customDateSubtitle = sheetView.findViewById(R.id.text_forecast_custom_date_subtitle);
        long currentAsOf = Prefs.getLongPref(Prefs.BALANCEONDATE);
        boolean currentIncludeRep = Prefs.getBooleanPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING);
        if (currentAsOf > 0 && currentIncludeRep) {
            GregorianCalendar c = new GregorianCalendar();
            c.setTimeInMillis(currentAsOf);
            customDateSubtitle.setText(activity.getString(R.string.FUTURE_ACTIVE_CUTOFF_PREFIX, CalExt.descriptionWithShortDate(c)));
        }

        TextView ledgerCutoffSubtitle = sheetView.findViewById(R.id.text_ledger_cutoff_subtitle);
        if (currentAsOf > 0 && !currentIncludeRep) {
            GregorianCalendar c = new GregorianCalendar();
            c.setTimeInMillis(currentAsOf);
            ledgerCutoffSubtitle.setText(activity.getString(R.string.FUTURE_ACTIVE_CUTOFF_PREFIX, CalExt.descriptionWithShortDate(c)));
        }

        // Action: Next Income Forecast
        sheetView.findViewById(R.id.row_forecast_next_income).setOnClickListener(v -> {
            GregorianCalendar target = calculateNextIncomeDate();
            if (target != null) {
                Prefs.setPref(Prefs.BALANCEONDATE, CalExt.endOfDay(target).getTimeInMillis());
                Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, true);
                sheetDialog.dismiss();
                if (listener != null) listener.onConfigChanged();
            } else {
                openDatePicker(activity, true, sheetDialog, listener);
            }
        });

        // Action: End of Month Forecast
        sheetView.findViewById(R.id.row_forecast_end_of_month).setOnClickListener(v -> {
            GregorianCalendar eom = CalExt.endOfDay(CalExt.endOfMonth(new GregorianCalendar()));
            Prefs.setPref(Prefs.BALANCEONDATE, eom.getTimeInMillis());
            Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, true);
            sheetDialog.dismiss();
            if (listener != null) listener.onConfigChanged();
        });

        // Action: Custom Forecast Date
        sheetView.findViewById(R.id.row_forecast_custom_date).setOnClickListener(v -> openDatePicker(activity, true, sheetDialog, listener));

        // Action: All Future Posted (Legacy)
        sheetView.findViewById(R.id.row_ledger_all_future).setOnClickListener(v -> {
            Prefs.setPref(Prefs.BALANCEONDATE, 0L);
            Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, false);
            sheetDialog.dismiss();
            if (listener != null) listener.onConfigChanged();
        });

        // Action: Ledger Cutoff Date
        sheetView.findViewById(R.id.row_ledger_cutoff_date).setOnClickListener(v -> openDatePicker(activity, false, sheetDialog, listener));

        sheetDialog.show();
    }

    private static void openDatePicker(Context context, boolean includeRepeating, BottomSheetDialog dialogToDismiss, OnFutureBalanceConfigChangedListener listener) {
        GregorianCalendar initial = new GregorianCalendar();
        long current = Prefs.getLongPref(Prefs.BALANCEONDATE);
        if (current > 0) {
            initial.setTimeInMillis(current);
        }
        new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
            GregorianCalendar selected = new GregorianCalendar(year, month, dayOfMonth);
            Prefs.setPref(Prefs.BALANCEONDATE, CalExt.endOfDay(selected).getTimeInMillis());
            Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, includeRepeating);
            if (dialogToDismiss != null) {
                dialogToDismiss.dismiss();
            }
            if (listener != null) {
                listener.onConfigChanged();
            }
        }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH)).show();
    }
}
