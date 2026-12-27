package com.donkeymonkey.haki;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Ui {
    public static final int SAND = 0xFFF3ECDF;
    public static final int PAPER = 0xFFFFFAF3;
    public static final int INK = 0xFF231C16;
    public static final int MUTED = 0xFF5E534A;
    public static final int OLIVE = 0xFF2F4A3C;
    public static final int CLAY = 0xFFA24B28;
    public static final int CLAY_SOFT = 0xFFF6E0D4;
    public static final int LINE = 0xFFDDCFBB;

    private static Typeface latin;
    private static Typeface latinBold;
    private static Typeface arabic;
    private static Typeface arabicBold;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static boolean tablet(Context context) {
        return context.getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    public static float text(Context context, float base) {
        int scale = HakiApp.prefs.scale();
        float factor = scale == 0 ? 1f : scale == 1 ? 1.15f : 1.32f;
        return base * factor;
    }

    public static void fonts(Context context) {
        if (latin != null) return;
        latin = Typeface.createFromAsset(context.getAssets(), "fonts/AtkinsonHyperlegible-Regular.ttf");
        latinBold = Typeface.createFromAsset(context.getAssets(), "fonts/AtkinsonHyperlegible-Bold.ttf");
        arabic = Typeface.createFromAsset(context.getAssets(), "fonts/NotoNaskhArabic-Regular.ttf");
        arabicBold = Typeface.createFromAsset(context.getAssets(), "fonts/NotoNaskhArabic-Bold.ttf");
    }

    public static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return layout;
    }

    public static TextView label(Context context, String text, float sp, int color, boolean bold) {
        fonts(context);
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, text(context, sp));
        view.setTypeface(bold ? arabicBold : arabic);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        view.setLineSpacing(dp(context, 4), 1f);
        view.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return view;
    }

    public static TextView english(Context context, String text, float sp, boolean bold) {
        fonts(context);
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(INK);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, text(context, sp));
        view.setTypeface(bold ? latinBold : latin);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        view.setTextDirection(View.TEXT_DIRECTION_LTR);
        view.setGravity(Gravity.START);
        return view;
    }

    public static TextView button(Context context, String text, boolean primary, View.OnClickListener click) {
        TextView view = label(context, text, 20, primary ? PAPER : OLIVE, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(context, 64));
        int pad = dp(context, 16);
        view.setPadding(pad, pad, pad, pad);
        view.setClickable(true);
        view.setFocusable(true);
        GradientDrawable normal = shape(context, primary ? OLIVE : PAPER, primary ? 0 : OLIVE);
        GradientDrawable pressed = shape(context, primary ? 0xFF24382E : CLAY_SOFT, primary ? 0 : OLIVE);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        view.setBackground(states);
        view.setOnClickListener(click);
        return view;
    }

    public static View gap(Context context, int dp) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(context, dp)));
        return view;
    }

    public static void card(TextView view, Context context) {
        GradientDrawable drawable = shape(context, PAPER, LINE);
        view.setBackground(drawable);
        int pad = dp(context, 16);
        view.setPadding(pad, pad, pad, pad);
    }

    private static GradientDrawable shape(Context context, int fill, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(context, 18));
        if (stroke != 0) drawable.setStroke(dp(context, 2), stroke);
        return drawable;
    }

    public static int olive() { return Color.alpha(OLIVE); }
}
