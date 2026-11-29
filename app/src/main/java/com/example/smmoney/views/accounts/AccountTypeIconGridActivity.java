package com.example.smmoney.views.accounts;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView.LayoutParams;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;

import com.example.smmoney.R;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.views.PocketMoneyActivity;

public class AccountTypeIconGridActivity extends PocketMoneyActivity {
    private static final String[] icons = new String[]{
            "ic_axa.xml",
            "ic_bank_of_scotland.xml",
            "ic_bankofamerica.xml",
            "ic_barclays.xml",
            "ic_bitcoin.xml",
            "ic_bmw_black.xml",
            "ic_first_direct.xml",
            "ic_halifax.xml",
            "ic_hsbc.xml",
            "ic_ing.xml",
            "ic_irs.xml",
            "ic_lloyds_bank.xml",
            "ic_mastercard.xml",
            "ic_nabcomau.xml",
            "ic_nationwide.xml",
            "ic_natwest.xml",
            "ic_nsi.xml",
            "ic_paypal.xml",
            "ic_rbs.xml",
            "ic_sainsburys.xml",
            "ic_sainsburys_bank.xml",
            "ic_santanderbank.xml",
            "ic_scotiabank.xml",
            "ic_scottish_widows.xml",
            "ic_usaa.xml",
            "ic_usbank.xml",
            "ic_visa.xml",
            "ic_wells_fargo.xml",
            "ic_westpaccomau.xml",
            "ic_alliant_credit_union.xml",
            "ic_amex.xml",
            "ic_anz.xml",
            "ic_bank_of_china.xml",
            "ic_bank_of_montreal.xml",
            "ic_bank_of_queensland.xml",
            "ic_bank_west.xml",
            "ic_banque_casino.xml",
            "ic_bendigo_bank.xml",
            "ic_best_buy.xml",
            "ic_bhd.xml",
            "ic_bnp_paribas.xml",
            "ic_bt.xml",
            "ic_cibc.xml",
            "ic_cic.xml",
            "ic_citi.xml",
            "ic_commerz_bank.xml",
            "ic_davidienda.xml",
            "ic_deutchbank.xml",
            "ic_diners_club.xml",
            "ic_discover.xml",
            "ic_dz_bank.xml",
            "ic_etrade.xml",
            "ic_fidelity.xml",
            "ic_icbc.xml",
            "ic_keybank.xml",
            "ic_la_banque_postal.xml",
            "ic_mitsubishi.xml",
            "ic_caisse_d_epargne.xml",
            "ic_pc_financial.xml",
            "ic_populaire_banque.xml",
            "ic_progresso.xml",
            "ic_public_bank.xml",
            "ic_rabo_bank.xml",
            "ic_sns.xml",
            "ic_sparkasse_bank.xml",
            "ic_society_general.xml",
            "ic_st_george.xml",
            "ic_suntrust.xml",
            "ic_suncorp.xml",
            "ic_td.xml",
            "ic_unicredit.xml",
            "ic_uob_india.xml",

            "Chase.png",
            "StandardChartered.png",
            "Uno-e.png",
            "SUV.png",
            "app_airplane.xml",
            "app_asset.xml",
            "app_bank.xml",
            "app_car1.xml",
            "app_car2.xml",
            "app_car3.xml",
            "app_cash.xml",
            "app_cash2.xml",
            "app_checkbook.xml",
            "app_dental.xml",
            "eCheck.png",
            "app_envelope.xml",
            "app_euro.xml",
            "app_farm.xml",
            "app_gambling.xml",
            "app_gold.xml",
            "app_grocerybag.xml",
            "app_hotel.xml",
            "app_house.xml",
            "app_liability.xml",
            "app_loans.xml",
            "app_medical.xml",
            "app_online.xml",
            "app_present.xml",
            "app_rentalcar.xml",
            "app_savings.xml",
            "app_store.xml",
            "app_textbooks.xml",
            "airplane.xml",
            "asset.xml",
            "bank.xml",
            "car1.xml",
            "car2.xml",
            "car3.xml",
            "cash.xml",
            "cash2.xml",
            "checkbook.xml",
            "dental.xml",
            "envelope.xml",
            "euro.xml",
            "farm.xml",
            "gambling.xml",
            "gold.xml",
            "grocerybag.xml",
            "hotel.xml",
            "house.xml",
            "liability.xml",
            "loans.xml",
            "medical.xml",
            "online.xml",
            "present.xml",
            "rentalcar.xml",
            "savings.xml",
            "store.xml",
            "textbooks.xml"};

    static class ImageAdapter extends BaseAdapter {
        private final Context mContext;
        // The order of this array determines display order in AccountTypeIconGridActivity.java
        private final Integer[] mThumbIds = new Integer[]{
                R.drawable.ic_axa,
                R.drawable.ic_bank_of_scotland,
                R.drawable.ic_bankofamerica,
                R.drawable.ic_barclays,
                R.drawable.ic_bitcoin,
                R.drawable.ic_bmw_black,
                R.drawable.ic_first_direct,
                R.drawable.ic_halifax,
                R.drawable.ic_hsbc,
                R.drawable.ic_ing,
                R.drawable.ic_irs,
                R.drawable.ic_lloyds_bank,
                R.drawable.ic_mastercard,
                R.drawable.ic_nabcomau,
                R.drawable.ic_nationwide,
                R.drawable.ic_natwest,
                R.drawable.ic_nsi,
                R.drawable.ic_paypal,
                R.drawable.ic_rbs,
                R.drawable.ic_sainsburys,
                R.drawable.ic_sainsburys_bank,
                R.drawable.ic_santanderbank,
                R.drawable.ic_scotiabank,
                R.drawable.ic_scottish_widows,
                R.drawable.ic_usaa,
                R.drawable.ic_usbank,
                R.drawable.ic_visa,
                R.drawable.ic_wells_fargo,
                R.drawable.ic_alliant_credit_union,
                R.drawable.ic_amex,
                R.drawable.ic_anz,
                R.drawable.ic_bank_of_china,
                R.drawable.ic_bank_of_montreal,
                R.drawable.ic_bank_of_queensland,
                R.drawable.ic_bank_west,
                R.drawable.ic_banque_casino,
                R.drawable.ic_bendigo_bank,
                R.drawable.ic_best_buy,
                R.drawable.ic_bhd,
                R.drawable.ic_bnp_paribas,
                R.drawable.ic_cibc,
                R.drawable.ic_capital_one,
                R.drawable.ic_cic,
                R.drawable.ic_citi,
                R.drawable.ic_commerz_bank,
                R.drawable.ic_credit_argicole,
                R.drawable.ic_diners_club,
                R.drawable.ic_davidienda,
                R.drawable.ic_deutchbank,
                R.drawable.ic_discover,
                R.drawable.ic_dz_bank,
                R.drawable.ic_etrade,
                R.drawable.ic_fidelity,
                R.drawable.ic_icbc,
                R.drawable.ic_keybank,
                R.drawable.ic_la_banque_postal,
                R.drawable.ic_mitsubishi,
                R.drawable.ic_pc_financial,
                R.drawable.ic_populaire_banque,
                R.drawable.ic_progresso,
                R.drawable.ic_public_bank,
                R.drawable.ic_rabo_bank,
                R.drawable.ic_sns,
                R.drawable.ic_sparkasse_bank,
                R.drawable.ic_society_general,
                R.drawable.ic_st_george,
                R.drawable.ic_suntrust,
                R.drawable.ic_suncorp,
                R.drawable.ic_td,
                R.drawable.ic_unicredit,
                R.drawable.ic_uob_india,

                R.drawable.app_asset,
                R.drawable.app_bank,
                R.drawable.app_house,
                R.drawable.app_savings,
                R.drawable.app_liability,
                R.drawable.app_car1,
                R.drawable.app_car2,
                R.drawable.app_suv,
                R.drawable.app_rentalcar,
                R.drawable.app_car3,
                R.drawable.app_cash,
                R.drawable.app_euro,
                R.drawable.app_cash2,
                R.drawable.app_checkbook,
                R.drawable.app_dental,
                R.drawable.app_airplane,
                R.drawable.app_envelope,
                R.drawable.app_farm,
                R.drawable.app_gambling,
                R.drawable.app_gold,
                R.drawable.app_grocerybag,
                R.drawable.app_hotel,
                R.drawable.app_loans,
                R.drawable.app_medical,
                R.drawable.app_online,
                R.drawable.app_present,
                R.drawable.app_store,
                R.drawable.app_textbooks};

        ImageAdapter(Context c) {
            this.mContext = c;
        }

        public int getCount() {
            return this.mThumbIds.length;
        }

        public Object getItem(int position) {
            return null;
        }

        public long getItemId(int position) {
            return 0;
        }

        public View getView(int position, View convertView, ViewGroup parent) {
            ImageView imageView;
            if (convertView == null) {
                imageView = new ImageView(this.mContext);
                imageView.setLayoutParams(new LayoutParams(150, 150));
                imageView.setScaleType(ScaleType.CENTER_CROP);
                imageView.setPadding(8, 8, 8, 8);
            } else {
                imageView = (ImageView) convertView;
            }
            int resId = this.mThumbIds[position];
            applyAccountIcon(imageView, resId);
            imageView.setTag(resId);
            return imageView;
        }
    }

    public static boolean isAppIcon(int resId, Context context) {
        if (resId == 0 || context == null) return false;
        try {
            String entryName = context.getResources().getResourceEntryName(resId);
            return entryName.startsWith("app_");
        } catch (Exception e) {
            return false;
        }
    }

    public static void applyAccountIcon(ImageView imageView, int resId) {
        if (imageView == null) return;
        if (resId != 0) {
            imageView.setImageResource(resId);
            if (isAppIcon(resId, imageView.getContext())) {
                imageView.setColorFilter(PocketMoneyThemes.accountAppIconTint(), android.graphics.PorterDuff.Mode.SRC_IN);
            } else {
                imageView.clearColorFilter();
            }
        } else {
            imageView.setImageDrawable(null);
            imageView.clearColorFilter();
        }
    }

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.accounttypeicongrid);
        GridView gridview = findViewById(R.id.gridview);
        gridview.setBackgroundColor(PocketMoneyThemes.groupTableViewBackgroundColor());
        gridview.setOnItemClickListener(getClickListener());
        gridview.setAdapter(new ImageAdapter(this));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.SELECT_ICON);
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(PocketMoneyThemes.actionBarColor()));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private OnItemClickListener getClickListener() {
        return (adapterView, view, position, id) -> {
            Intent i = new Intent();
            i.putExtra("selection", view.getTag().toString());
            AccountTypeIconGridActivity.this.setResult(1, i);
            AccountTypeIconGridActivity.this.finish();
        };
    }

    public static String replaceIconNameWithUppercase(String iconName) {
        for (String icon : icons) {
            if (iconName.equals(icon.replace("&", "").replace("-", "").replace(" ", "").toLowerCase())) {
                return icon;
            }
        }
        return "app_checkbook.xml";
    }
}
