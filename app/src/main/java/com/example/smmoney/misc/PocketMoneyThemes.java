package com.example.smmoney.misc;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;
import com.example.smmoney.R;
import com.example.smmoney.SMMoney;

public class PocketMoneyThemes {

    public static final int kThemeBlack = 0;
    private static final int kThemeBlue = 1;
    private static final int kThemeCoffee = 5;
    private static final int kThemeGray = 4;
    private static final int kThemeGreen = 2;
    private static final int kThemePurple = 3;
    private static final int kThemeRuby = 6;
    private static final int kThemeWhite = 7;

    private static int theme = -1;

    private static int getColor(@ColorRes int id) {
        Context context = SMMoney.getAppContext();
        if (context == null) return 0;
        return ContextCompat.getColor(context, id);
    }


    public static void setTheme(String themeStr) {
        if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_BLACK))) {
            theme = kThemeBlack;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_BLUE))) {
            theme = kThemeBlue;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_GREEN))) {
            theme = kThemeGreen;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_PURPLE))) {
            theme = kThemePurple;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_GRAY))) {
            theme = kThemeGray;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_COFFEE))) {
            theme = kThemeCoffee;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_RUBY))) {
            theme = kThemeRuby;
        } else if (themeStr.equals(SMMoney.getAppContext().getString(R.string.THEME_COLOR_WHITE))) {
            theme = kThemeWhite;
        }
    }

    public static boolean isDarkTheme() {
        int t = getTheme();
        return t == kThemeBlack || t == kThemeCoffee || t == kThemeRuby;
    }

    private static int getTheme() {
        if (theme == -1) {
            String themeStr = Prefs.getStringPref(Prefs.THEME_COLOR);
            setTheme(themeStr);
            if (theme == -1) theme = kThemeWhite;
        }
        return theme;
    }

    public static int actionBarColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_action_bar_color);
            case kThemeBlue -> getColor(R.color.blue_theme_tint_color);
            case kThemeGreen -> getColor(R.color.green_theme_tint_color);
            case kThemePurple -> getColor(R.color.purple_theme_tint_color);
            case kThemeGray -> getColor(R.color.gray_theme_tint_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_tint_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_tint_color);
            default -> getColor(R.color.white_theme_tint_color);
        };
    }

    public static int currentTintColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_tint_color);
            case kThemeBlue -> getColor(R.color.blue_theme_tint_color);
            case kThemeGreen -> getColor(R.color.green_theme_tint_color);
            case kThemePurple -> getColor(R.color.purple_theme_tint_color);
            case kThemeGray -> getColor(R.color.gray_theme_tint_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_tint_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_tint_color);
            default -> getColor(R.color.white_theme_tint_color);
        };
    }

    public static int groupTableViewBackgroundColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_background_color);
            case kThemeBlue -> getColor(R.color.blue_theme_background_color);
            case kThemeGreen -> getColor(R.color.green_theme_background_color);
            case kThemePurple -> getColor(R.color.purple_theme_background_color);
            case kThemeGray -> getColor(R.color.gray_theme_background_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_background_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_background_color);
            default -> getColor(R.color.white_theme_background_color);
        };
    }

    public static int simpleListItem() {
        return switch (getTheme()) {
            case kThemeBlue -> R.layout.theme_simple_list_blue;
            case kThemeGreen -> R.layout.theme_simple_list_green;
            case kThemePurple, kThemeRuby -> R.layout.theme_simple_list_purple;
            case kThemeGray -> R.layout.theme_simple_list_gray;
            case kThemeWhite -> R.layout.theme_simple_list_white;
            case kThemeCoffee -> R.layout.theme_simple_list_coffee;
            default -> R.layout.theme_simple_list_black;
        };
    }

    public static int alternatingRowColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_alternating_row_color);
            case kThemeGreen -> getColor(R.color.green_theme_alternating_row_color);
            case kThemePurple -> getColor(R.color.purple_theme_alternating_row_color);
            case kThemeGray -> getColor(R.color.gray_theme_alternating_row_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_alternating_row_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_alternating_row_color);
            case kThemeWhite -> getColor(R.color.white_theme_alternating_row_color);
            default ->
                    getColor(R.color.black_theme_alternating_row_color); // kThemeBlack as default
        };
    }

    public static int fieldLabelColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_field_label_color);
            case kThemeGreen -> getColor(R.color.green_theme_field_label_color);
            case kThemePurple -> getColor(R.color.purple_theme_field_label_color);
            case kThemeGray -> getColor(R.color.gray_theme_field_label_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_field_label_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_field_label_color);
            case kThemeWhite -> getColor(R.color.white_theme_field_label_color);
            default -> getColor(R.color.black_theme_field_label_color);
        };
    }

    public static int currentAppTheme() {
        return switch (getTheme()) {
            case kThemeBlue -> R.style.MyTheme_Blue;
            case kThemeGreen -> R.style.MyTheme_Green;
            case kThemePurple -> R.style.MyTheme_Purple;
            case kThemeGray -> R.style.MyTheme_Gray;
            case kThemeCoffee -> R.style.MyTheme_Coffee;
            case kThemeRuby -> R.style.MyTheme_Ruby;
            case kThemeWhite -> R.style.MyTheme_White;
            default -> R.style.MyTheme_Black;
        };
    }

    public static int preferenceScreenTheme() {
        return currentAppTheme();
    }

    public static int datePickerTheme() {
        return switch (getTheme()) {
            case kThemeBlue -> R.style.DatePicker_Blue;
            case kThemeGreen -> R.style.DatePicker_Green;
            case kThemePurple -> R.style.DatePicker_Purple;
            case kThemeGray -> R.style.DatePicker_Gray;
            case kThemeCoffee -> R.style.DatePicker_Coffee;
            case kThemeRuby -> R.style.DatePicker_Ruby;
            case kThemeWhite -> R.style.DatePicker_White;
            default -> R.style.DatePicker_Black;
        };
    }

    public static int timePickerTheme() {
        return datePickerTheme();
    }

    public static int dialogTheme() {
        return switch (getTheme()) {
            case kThemeBlue -> R.style.DialogTheme_Blue;
            case kThemeGreen -> R.style.DialogTheme_Green;
            case kThemePurple -> R.style.DialogTheme_Purple;
            case kThemeGray -> R.style.DialogTheme_Gray;
            case kThemeCoffee -> R.style.DialogTheme_Coffee;
            case kThemeRuby -> R.style.DialogTheme_Ruby;
            case kThemeWhite -> R.style.DialogTheme_White;
            default -> R.style.DialogTheme_Black;
        };
    }

    public static int toolbarTextColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_field_label_color);
            case kThemeGreen -> getColor(R.color.green_theme_field_label_color);
            case kThemePurple -> getColor(R.color.purple_theme_field_label_color);
            case kThemeGray -> getColor(R.color.gray_theme_field_label_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_field_label_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_field_label_color);
            case kThemeWhite -> getColor(R.color.white_theme_field_label_color);
            default -> getColor(R.color.black_theme_field_label_color);
        };
    }

    public static int highlightColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_highlighted_color);
            case kThemeGreen -> getColor(R.color.green_theme_highlighted_color);
            case kThemePurple -> getColor(R.color.purple_theme_highlighted_color);
            case kThemeGray -> getColor(R.color.gray_theme_highlighted_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_highlighted_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_highlighted_color);
            case kThemeWhite -> getColor(R.color.white_theme_highlight_color);
            default -> getColor(R.color.black_theme_highlight_color);
        };
    }

    public static int headerTextColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_header_color);
            case kThemeGreen -> getColor(R.color.green_theme_header_color);
            case kThemePurple -> getColor(R.color.purple_theme_header_color);
            case kThemeGray -> getColor(R.color.gray_theme_header_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_header_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_header_color);
            case kThemeWhite -> getColor(R.color.white_theme_header_color);
            default -> getColor(R.color.black_theme_header_color);
        };
    }

    public static int currentTintDrawable() {
        return switch (getTheme()) {
            case kThemeBlue -> R.drawable.theme_gradient_blue;
            case kThemeGreen -> R.drawable.theme_gradient_green;
            case kThemePurple -> R.drawable.theme_gradient_purple;
            case kThemeGray -> R.drawable.theme_gradient_gray;
            case kThemeCoffee -> R.drawable.theme_gradient_coffee;
            case kThemeRuby -> R.drawable.theme_gradient_ruby;
            case kThemeWhite -> R.drawable.theme_gradient_white;
            default -> R.drawable.theme_gradient_black;
        };
    }

    public static int alternateCellTextColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.blue_theme_text_alt);
            case kThemeGreen -> getColor(R.color.green_theme_text_alt);
            case kThemePurple -> getColor(R.color.purple_theme_text_alt);
            case kThemeGray -> getColor(R.color.gray_theme_text_alt);
            case kThemeCoffee -> getColor(R.color.coffee_theme_text_alt);
            case kThemeRuby -> getColor(R.color.ruby_theme_text_alt);
            case kThemeWhite -> getColor(R.color.white_theme_text_alt);
            default -> getColor(R.color.black_theme_text_alt);
        };
    }

    public static int primaryEditTextColor() {
        return switch (getTheme()) {
            case kThemeBlue, kThemeGreen, kThemePurple, kThemeGray, kThemeCoffee, kThemeRuby, kThemeWhite -> getColor(R.color.white_theme_text);
            default -> getColor(R.color.black_theme_text);
        };
    }

    public static int primaryHintTextColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_hint_color);
            case kThemeWhite -> getColor(R.color.white_theme_hint_color);
            case kThemeGreen -> getColor(R.color.green_theme_hint_color);
            case kThemePurple -> getColor(R.color.purple_theme_hint_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_hint_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_hint_color);
            case kThemeGray -> getColor(R.color.gray_theme_hint_color);
            default -> getColor(R.color.blue_theme_hint_color);
        };
    }

    public static int primaryCellTextColor() {
        return switch (getTheme()) {
            case kThemeBlue, kThemeGreen, kThemePurple, kThemeGray, kThemeCoffee, kThemeRuby, kThemeWhite -> getColor(R.color.white_theme_text);
            default -> getColor(R.color.black_theme_text);
        };
    }

    public static int primaryRowSelector() {
        return switch (getTheme()) {
            case kThemeBlue, kThemeGreen, kThemePurple, kThemeGray, kThemeCoffee, kThemeRuby, kThemeWhite -> R.drawable.list_selector_bg_white;
            default -> R.drawable.list_selector_bg_black;
        };
    }

    public static int alternatingRowSelector() {
        return switch (getTheme()) {
            case kThemeBlue -> R.drawable.list_selector_bg_blue_alt;
            case kThemeGreen -> R.drawable.list_selector_bg_green_alt;
            case kThemePurple -> R.drawable.list_selector_bg_purple_alt;
            case kThemeGray -> R.drawable.list_selector_bg_gray_alt;
            case kThemeCoffee -> R.drawable.list_selector_bg_coffee_alt;
            case kThemeRuby -> R.drawable.list_selector_bg_ruby_alt;
            case kThemeWhite -> R.drawable.list_selector_bg_white_alt;
            default -> R.drawable.list_selector_bg_black_alt; // kThemeBlack as default
        };
    }

    public static int settingsRowSelector() {
        return switch (getTheme()) {
            case kThemeBlue, kThemeGreen, kThemePurple, kThemeGray, kThemeCoffee, kThemeRuby, kThemeWhite -> R.drawable.list_selector_bg_white;
            default -> R.drawable.list_selector_bg_black_settings; // kThemeBlack as default
        };
    }

    public static int dataEntryBoxBackground() {
        int tint = currentTintColor();
        // Return current tint color with ~15% opacity (0x26 alpha) for a translucent look
        return (tint & 0x00FFFFFF) | 0x26000000;
    }

    public static int redLabelColor() {
        return switch (getTheme()) {
            case kThemeBlue, kThemeGreen, kThemePurple, kThemeGray, kThemeCoffee, kThemeRuby, kThemeWhite -> getColor(R.color.theme_red_label_color);
            default -> getColor(R.color.theme_red_label_color_on_black);
        };
    }

    public static int redOnBlackLabelColor() {
        return getColor(R.color.theme_red_label_color_on_black);
    }

    public static int orangeLabelColor() {
        return getColor(R.color.theme_orange_label_color);
    }

    public static int greenDepositColor() {
        return getColor(R.color.theme_green_deposit_color);
    }

    public static int greenBarColor() {
        return getColor(R.color.theme_green_bar_color);
    }

    public static int redBarColor() {
        return getColor(R.color.theme_red_bar_color);
    }

    public static int budgetBarGreenColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_budget_bar_green);
            case kThemeBlue -> getColor(R.color.blue_theme_budget_bar_green);
            case kThemeGreen -> getColor(R.color.green_theme_budget_bar_green);
            case kThemePurple -> getColor(R.color.purple_theme_budget_bar_green);
            case kThemeGray -> getColor(R.color.gray_theme_budget_bar_green);
            case kThemeCoffee -> getColor(R.color.coffee_theme_budget_bar_green);
            case kThemeRuby -> getColor(R.color.ruby_theme_budget_bar_green);
            case kThemeWhite -> getColor(R.color.white_theme_budget_bar_green);
            default -> getColor(R.color.theme_green_bar_color);
        };
    }

    public static int budgetBarRedColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_budget_bar_red);
            case kThemeBlue -> getColor(R.color.blue_theme_budget_bar_red);
            case kThemeGreen -> getColor(R.color.green_theme_budget_bar_red);
            case kThemePurple -> getColor(R.color.purple_theme_budget_bar_red);
            case kThemeGray -> getColor(R.color.gray_theme_budget_bar_red);
            case kThemeCoffee -> getColor(R.color.coffee_theme_budget_bar_red);
            case kThemeRuby -> getColor(R.color.ruby_theme_budget_bar_red);
            case kThemeWhite -> getColor(R.color.white_theme_budget_bar_red);
            default -> getColor(R.color.theme_red_bar_color);
        };
    }

    public static int budgetBarYellowColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_budget_bar_yellow);
            case kThemeBlue -> getColor(R.color.blue_theme_budget_bar_yellow);
            case kThemeGreen -> getColor(R.color.green_theme_budget_bar_yellow);
            case kThemePurple -> getColor(R.color.purple_theme_budget_bar_yellow);
            case kThemeGray -> getColor(R.color.gray_theme_budget_bar_yellow);
            case kThemeCoffee -> getColor(R.color.coffee_theme_budget_bar_yellow);
            case kThemeRuby -> getColor(R.color.ruby_theme_budget_bar_yellow);
            case kThemeWhite -> getColor(R.color.white_theme_budget_bar_yellow);
            default -> getColor(R.color.theme_yellow_bar_color);
        };
    }

    public static int budgetProgressBeamColor() {
        return switch (getTheme()) {
            case kThemeBlue -> getColor(R.color.budget_beam_vivid_magenta);
            case kThemeGreen -> getColor(R.color.budget_beam_rich_purple);
            case kThemePurple -> getColor(R.color.budget_beam_deep_teal);
            case kThemeWhite -> getColor(R.color.budget_beam_royal_blue);
            default -> getColor(R.color.budget_beam_cyan); // defauly used for kThemeBlack, kThemeGray, kThemeRuby
        };
    }

    public static int balanceBarBackgroundColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black);
            case kThemeBlue -> getColor(R.color.black);
            case kThemeGreen -> getColor(R.color.black);
            case kThemePurple -> getColor(R.color.black);
            case kThemeGray -> getColor(R.color.black);
            case kThemeCoffee -> getColor(R.color.black);
            case kThemeRuby -> getColor(R.color.black);
            case kThemeWhite -> getColor(R.color.black);
            default -> getColor(R.color.black); // kThemeBlack as default
        };
    }

    public static int balanceBarArrowColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_text);
            case kThemeBlue -> getColor(R.color.black_theme_text);
            case kThemeGreen -> getColor(R.color.black_theme_text);
            case kThemePurple -> getColor(R.color.black_theme_text);
            case kThemeGray -> getColor(R.color.black_theme_text);
            case kThemeCoffee -> getColor(R.color.black_theme_text);
            case kThemeRuby -> getColor(R.color.black_theme_text);
            case kThemeWhite -> getColor(R.color.black_theme_text);
            default -> getColor(R.color.black_theme_text); // kThemeBlack as default
        };
    }

    public static int balanceBarTextViewColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_text);
            case kThemeBlue -> getColor(R.color.black_theme_text);
            case kThemeGreen -> getColor(R.color.black_theme_text);
            case kThemePurple -> getColor(R.color.black_theme_text);
            case kThemeGray -> getColor(R.color.black_theme_text);
            case kThemeCoffee -> getColor(R.color.black_theme_text);
            case kThemeRuby -> getColor(R.color.black_theme_text);
            case kThemeWhite -> getColor(R.color.black_theme_text);
            default -> getColor(R.color.black_theme_text); // kThemeBlack as default
        };
    }

    public static int chkBoxColorChecked() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_tint_color);
            case kThemeBlue -> getColor(R.color.blue_theme_tint_color);
            case kThemeGreen -> getColor(R.color.green_theme_tint_color);
            case kThemePurple -> getColor(R.color.purple_theme_tint_color);
            case kThemeGray -> getColor(R.color.gray_theme_tint_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_tint_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_tint_color);
            default -> getColor(R.color.white_theme_tint_color);
        };
    }

    public static int chkBoxColorUnchecked() {
        return chkBoxColorChecked();
    }

    public static int accountAppIconTint() {
        return chkBoxColorChecked();
    }

    public static ColorStateList bottomNavColorStateList() {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        
        int activeColor;
        int inactiveColor;

        switch (getTheme()) {
            case kThemeWhite -> {
                activeColor = getColor(R.color.blue_theme_field_label_color); // A dark blue for contrast
                inactiveColor = 0x8A000000; // Material dark secondary text (54% black)
            }
            case kThemeBlack -> {
                activeColor = getColor(R.color.white);
                inactiveColor = 0x8AFFFFFF; // 54% white
            }
            default -> {
                // For themed bars (Purple, Blue, etc.), use white and dimmed white
                activeColor = getColor(R.color.white);
                inactiveColor = 0x8AFFFFFF;
            }
        }
        
        return new ColorStateList(states, new int[]{activeColor, inactiveColor});
    }

    public static int bottomNavBackgroundColor() {
        return switch (getTheme()) {
            case kThemeWhite -> getColor(R.color.white);
            case kThemeBlack -> getColor(R.color.black);
            default -> actionBarColor();
        };
    }

    public static ColorStateList segmentedButtonBackgroundTint() {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        int[] colors = new int[]{
                currentTintColor(),
                Color.TRANSPARENT
        };
        return new ColorStateList(states, colors);
    }

    public static ColorStateList segmentedButtonTextTint() {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        int[] colors = new int[]{
                Color.WHITE,
                primaryCellTextColor()
        };
        // For black theme, maybe black text on gray background? 
        // Let's stick with white for now as currentTintColor is usually a brand color.
        return new ColorStateList(states, colors);
    }

    public static int cardBackgroundColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_card_background);
            case kThemeBlue -> getColor(R.color.blue_theme_card_background);
            case kThemeGreen -> getColor(R.color.green_theme_card_background);
            case kThemePurple -> getColor(R.color.purple_theme_card_background);
            case kThemeCoffee -> getColor(R.color.coffee_theme_card_background);
            case kThemeRuby -> getColor(R.color.ruby_theme_card_background);
            case kThemeGray -> getColor(R.color.gray_theme_card_background);
            default -> getColor(R.color.white_theme_card_background);
        };
    }

    public static int cardStrokeColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_card_stroke);
            case kThemeBlue -> getColor(R.color.blue_theme_card_stroke);
            case kThemeGreen -> getColor(R.color.green_theme_card_stroke);
            case kThemePurple -> getColor(R.color.purple_theme_card_stroke);
            case kThemeCoffee -> getColor(R.color.coffee_theme_card_stroke);
            case kThemeRuby -> getColor(R.color.ruby_theme_card_stroke);
            case kThemeGray -> getColor(R.color.gray_theme_card_stroke);
            default -> getColor(R.color.white_theme_card_stroke);
        };
    }

    public static int cardDividerColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_card_divider);
            case kThemeBlue -> getColor(R.color.blue_theme_card_divider);
            case kThemeGreen -> getColor(R.color.green_theme_card_divider);
            case kThemePurple -> getColor(R.color.purple_theme_card_divider);
            case kThemeCoffee -> getColor(R.color.coffee_theme_card_divider);
            case kThemeRuby -> getColor(R.color.ruby_theme_card_divider);
            case kThemeGray -> getColor(R.color.gray_theme_card_divider);
            default -> getColor(R.color.white_theme_card_divider);
        };
    }

    public static int cardTextColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_card_text);
            case kThemeBlue -> getColor(R.color.blue_theme_card_text);
            case kThemeGreen -> getColor(R.color.green_theme_card_text);
            case kThemePurple -> getColor(R.color.purple_theme_card_text);
            case kThemeCoffee -> getColor(R.color.coffee_theme_card_text);
            case kThemeRuby -> getColor(R.color.ruby_theme_card_text);
            case kThemeGray -> getColor(R.color.gray_theme_card_text);
            default -> getColor(R.color.white_theme_card_text);
        };
    }

    public static int cardTextSecondaryColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_card_text_secondary);
            case kThemeBlue -> getColor(R.color.blue_theme_card_text_secondary);
            case kThemeGreen -> getColor(R.color.green_theme_card_text_secondary);
            case kThemePurple -> getColor(R.color.purple_theme_card_text_secondary);
            case kThemeCoffee -> getColor(R.color.coffee_theme_card_text_secondary);
            case kThemeRuby -> getColor(R.color.ruby_theme_card_text_secondary);
            case kThemeGray -> getColor(R.color.gray_theme_card_text_secondary);
            default -> getColor(R.color.white_theme_card_text_secondary);
        };
    }

    public static int budgetRowTextColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_budget_row_text);
            case kThemeBlue -> getColor(R.color.blue_theme_budget_row_text);
            case kThemeGreen -> getColor(R.color.green_theme_budget_row_text);
            case kThemePurple -> getColor(R.color.purple_theme_budget_row_text);
            case kThemeCoffee -> getColor(R.color.coffee_theme_budget_row_text);
            case kThemeRuby -> getColor(R.color.ruby_theme_budget_row_text);
            case kThemeGray -> getColor(R.color.gray_theme_budget_row_text);
            default -> getColor(R.color.white_theme_budget_row_text);
        };
    }

    public static int budgetRowVarianceColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_budget_row_variance);
            case kThemeBlue -> getColor(R.color.blue_theme_budget_row_variance);
            case kThemeGreen -> getColor(R.color.green_theme_budget_row_variance);
            case kThemePurple -> getColor(R.color.purple_theme_budget_row_variance);
            case kThemeCoffee -> getColor(R.color.coffee_theme_budget_row_variance);
            case kThemeRuby -> getColor(R.color.ruby_theme_budget_row_variance);
            case kThemeGray -> getColor(R.color.gray_theme_budget_row_variance);
            default -> getColor(R.color.white_theme_budget_row_variance);
        };
    }

    public static int chipBackgroundColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_chip_background);
            case kThemeBlue -> getColor(R.color.blue_theme_chip_background);
            case kThemeGreen -> getColor(R.color.green_theme_chip_background);
            case kThemePurple -> getColor(R.color.purple_theme_chip_background);
            case kThemeCoffee -> getColor(R.color.coffee_theme_chip_background);
            case kThemeRuby -> getColor(R.color.ruby_theme_chip_background);
            case kThemeGray -> getColor(R.color.gray_theme_chip_background);
            default -> getColor(R.color.white_theme_chip_background);
        };
    }

    public static int chipStrokeColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_chip_stroke);
            case kThemeBlue -> getColor(R.color.blue_theme_chip_stroke);
            case kThemeGreen -> getColor(R.color.green_theme_chip_stroke);
            case kThemePurple -> getColor(R.color.purple_theme_chip_stroke);
            case kThemeCoffee -> getColor(R.color.coffee_theme_chip_stroke);
            case kThemeRuby -> getColor(R.color.ruby_theme_chip_stroke);
            case kThemeGray -> getColor(R.color.gray_theme_chip_stroke);
            default -> getColor(R.color.white_theme_chip_stroke);
        };
    }

    public static int chipTextColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_chip_text);
            case kThemeBlue -> getColor(R.color.blue_theme_chip_text);
            case kThemeGreen -> getColor(R.color.green_theme_chip_text);
            case kThemePurple -> getColor(R.color.purple_theme_chip_text);
            case kThemeCoffee -> getColor(R.color.coffee_theme_chip_text);
            case kThemeRuby -> getColor(R.color.ruby_theme_chip_text);
            case kThemeGray -> getColor(R.color.gray_theme_chip_text);
            default -> getColor(R.color.white_theme_chip_text);
        };
    }

    public static int ghostPrimaryRowColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_ghost_primary_row_color);
            case kThemeBlue -> getColor(R.color.blue_theme_ghost_primary_row_color);
            case kThemeGreen -> getColor(R.color.green_theme_ghost_primary_row_color);
            case kThemePurple -> getColor(R.color.purple_theme_ghost_primary_row_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_ghost_primary_row_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_ghost_primary_row_color);
            case kThemeGray -> getColor(R.color.gray_theme_ghost_primary_row_color);
            default -> getColor(R.color.white_theme_ghost_primary_row_color);
        };
    }

    public static int ghostAlternatingRowColor() {
        return switch (getTheme()) {
            case kThemeBlack -> getColor(R.color.black_theme_ghost_alternating_row_color);
            case kThemeBlue -> getColor(R.color.blue_theme_ghost_alternating_row_color);
            case kThemeGreen -> getColor(R.color.green_theme_ghost_alternating_row_color);
            case kThemePurple -> getColor(R.color.purple_theme_ghost_alternating_row_color);
            case kThemeCoffee -> getColor(R.color.coffee_theme_ghost_alternating_row_color);
            case kThemeRuby -> getColor(R.color.ruby_theme_ghost_alternating_row_color);
            case kThemeGray -> getColor(R.color.gray_theme_ghost_alternating_row_color);
            default -> getColor(R.color.white_theme_ghost_alternating_row_color);
        };
    }
}
