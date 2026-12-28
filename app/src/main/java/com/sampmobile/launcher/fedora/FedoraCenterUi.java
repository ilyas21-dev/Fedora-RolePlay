package com.sampmobile.launcher.fedora;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.sampmobile.launcher.R;
import com.sampmobile.launcher.utils.LauncherThemeManager;

final class FedoraCenterUi {
    private FedoraCenterUi() {}

    static LinearLayout createContent(Context context) {
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        return content;
    }

    static View page(Context context, LinearLayout content) {
        ScrollView scroll = new ScrollView(context);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(true);
        scroll.setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 20));
        scroll.addView(content);
        return scroll;
    }

    static void addPageHeader(Context context, LinearLayout content, String eyebrow,
                              String title, String subtitle) {
        TextView label = text(context, eyebrow, 11, LauncherThemeManager.getAccentColor(context));
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(label);

        TextView heading = text(context, title, 26, context.getColor(R.color.launcher_text));
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams headingParams = params();
        headingParams.topMargin = dp(context, 3);
        content.addView(heading, headingParams);

        TextView description = text(context, subtitle, 13, context.getColor(R.color.launcher_text_dim));
        LinearLayout.LayoutParams subtitleParams = params();
        subtitleParams.topMargin = dp(context, 3);
        subtitleParams.bottomMargin = dp(context, 12);
        content.addView(description, subtitleParams);
    }

    static LinearLayout addCard(Context context, LinearLayout parent, String title,
                                String status, boolean warning) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 15), dp(context, 12), dp(context, 15), dp(context, 13));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xE817161A);
        background.setCornerRadius(dp(context, 12));
        background.setStroke(dp(context, 1), 0x24FFFFFF);
        card.setBackground(background);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView heading = text(context, title, 15, context.getColor(R.color.launcher_text));
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleRow.addView(heading, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        if (status != null && !status.isEmpty()) {
            TextView badge = text(context, status, 9,
                    context.getColor(warning ? R.color.ui_warn : R.color.ui_good));
            badge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            badge.setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(warning ? 0x26FFA94D : 0x264CD080);
            badgeBg.setCornerRadius(dp(context, 20));
            badge.setBackground(badgeBg);
            titleRow.addView(badge);
        }
        card.addView(titleRow);

        LinearLayout.LayoutParams cardParams = params();
        cardParams.topMargin = dp(context, 8);
        parent.addView(card, cardParams);
        return card;
    }

    static void addBody(Context context, LinearLayout card, String message) {
        TextView body = text(context, message, 12, context.getColor(R.color.launcher_text_dim));
        LinearLayout.LayoutParams bodyParams = params();
        bodyParams.topMargin = dp(context, 7);
        card.addView(body, bodyParams);
    }

    static void addKeyValue(Context context, LinearLayout card, String key, String value) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView left = text(context, key, 12, context.getColor(R.color.launcher_text_dim));
        TextView right = text(context, value, 12, context.getColor(R.color.launcher_text));
        right.setGravity(Gravity.END);
        row.addView(left, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(right);
        LinearLayout.LayoutParams rowParams = params();
        rowParams.topMargin = dp(context, 8);
        card.addView(row, rowParams);
    }

    static void addDisabledAction(Context context, LinearLayout card, String label) {
        TextView action = text(context, label, 12, context.getColor(R.color.launcher_text_dim));
        action.setGravity(Gravity.CENTER);
        action.setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9));
        action.setAlpha(0.7f);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0x12FFFFFF);
        background.setCornerRadius(dp(context, 8));
        background.setStroke(dp(context, 1), 0x20FFFFFF);
        action.setBackground(background);
        action.setEnabled(false);
        LinearLayout.LayoutParams actionParams = params();
        actionParams.topMargin = dp(context, 9);
        card.addView(action, actionParams);
    }

    static void addDownloadProgressPlaceholder(Context context, LinearLayout card) {
        android.widget.ProgressBar progress = new android.widget.ProgressBar(
                context, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(
                LauncherThemeManager.getAccentColor(context)));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x30FFFFFF));
        LinearLayout.LayoutParams progressParams = params();
        progressParams.topMargin = dp(context, 9);
        card.addView(progress, progressParams);
    }

    private static TextView text(Context context, String value, float size, int color) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private static LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
