package com.winlator.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.winlator.xserver.Pointer;
import com.winlator.xserver.XServer;

/**
 * AVIRA floating touchpad overlay.
 * The compact launcher can be dragged; the expanded panel can be moved and resized.
 */
public class AviraTouchpadOverlay extends FrameLayout {
    private final Context context;
    private final XServer xServer;
    private final TouchpadView touchpad;
    private final FrameLayout panel;
    private final LinearLayout content;
    private final LayoutParams panelParams;
    private int padWidth;
    private int padHeight;
    private float dragX;
    private float dragY;
    private float startX;
    private float startY;

    public AviraTouchpadOverlay(Context context, XServer xServer, TouchpadView touchpad) {
        super(context);
        this.context = context;
        this.xServer = xServer;
        this.touchpad = touchpad;
        setClipChildren(false);
        setClipToPadding(false);

        TextView launcher = label("AVIRA PAD", 13, Color.WHITE, 0xFF155E9B);
        LayoutParams launcherParams = new LayoutParams(dp(112), dp(42), Gravity.BOTTOM | Gravity.RIGHT);
        launcherParams.setMargins(0, 0, dp(14), dp(18));
        addView(launcher, launcherParams);
        makeDraggable(launcher, launcherParams, true);

        panel = new FrameLayout(context);
        panel.setBackground(roundRect(0xE9222B38, 16, 0xFF4B91C8));
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panelParams = new LayoutParams(dp(280), dp(218), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        panelParams.bottomMargin = dp(18);
        addView(panel, panelParams);

        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        panel.addView(content, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label("AVIRA TOUCHPAD", 12, Color.WHITE, 0xFF155E9B);
        title.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(34), 1));
        TextView smaller = label("−", 20, Color.WHITE, 0xFF475569);
        header.addView(smaller, new LinearLayout.LayoutParams(dp(38), dp(34)));
        TextView larger = label("+", 20, Color.WHITE, 0xFF475569);
        LinearLayout.LayoutParams largerParams = new LinearLayout.LayoutParams(dp(38), dp(34));
        largerParams.leftMargin = dp(4);
        header.addView(larger, largerParams);
        TextView hide = label("×", 20, Color.WHITE, 0xFF9F3434);
        LinearLayout.LayoutParams hideParams = new LinearLayout.LayoutParams(dp(38), dp(34));
        hideParams.leftMargin = dp(4);
        header.addView(hide, hideParams);
        content.addView(header);
        title.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragX = event.getRawX();
                    dragY = event.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    panel.setTranslationX(panel.getTranslationX() + event.getRawX() - dragX);
                    panel.setTranslationY(panel.getTranslationY() + event.getRawY() - dragY);
                    dragX = event.getRawX();
                    dragY = event.getRawY();
                    return true;
            }
            return true;
        });
        smaller.setOnClickListener(v -> resize(-24));
        larger.setOnClickListener(v -> resize(24));
        hide.setOnClickListener(v -> panel.setVisibility(GONE));

        TextView pad = label("GESER JARI DI SINI\nUNTUK MENGGERAKKAN KURSOR", 12, 0xFFE2E8F0, 0xFF354454);
        LinearLayout.LayoutParams padParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1);
        padParams.topMargin = dp(7);
        padParams.bottomMargin = dp(7);
        content.addView(pad, padParams);
        pad.setOnTouchListener((v, event) -> {
            touchpad.mouseMove(event.getRawX(), event.getRawY(), event.getActionMasked());
            return true;
        });

        LinearLayout buttons = new LinearLayout(context);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(buttons, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(42)));
        buttons.addView(mouseButton("LEFT", Pointer.Button.BUTTON_LEFT), new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        TextView gap = label(" ", 10, Color.WHITE, Color.TRANSPARENT);
        buttons.addView(gap, new LinearLayout.LayoutParams(dp(5), LayoutParams.MATCH_PARENT));
        buttons.addView(mouseButton("RIGHT", Pointer.Button.BUTTON_RIGHT), new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        TextView scrollUp = label("▲", 14, Color.WHITE, 0xFF475569);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(dp(42), LayoutParams.MATCH_PARENT);
        scrollParams.leftMargin = dp(5);
        buttons.addView(scrollUp, scrollParams);
        scrollUp.setOnClickListener(v -> scroll(Pointer.Button.BUTTON_SCROLL_UP));
        TextView scrollDown = label("▼", 14, Color.WHITE, 0xFF475569);
        LinearLayout.LayoutParams downParams = new LinearLayout.LayoutParams(dp(42), LayoutParams.MATCH_PARENT);
        downParams.leftMargin = dp(4);
        buttons.addView(scrollDown, downParams);
        scrollDown.setOnClickListener(v -> scroll(Pointer.Button.BUTTON_SCROLL_DOWN));
        panel.setVisibility(GONE);
    }

    private TextView mouseButton(String text, Pointer.Button button) {
        TextView view = label(text, 12, Color.WHITE, 0xFF155E9B);
        view.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                xServer.injectPointerButtonPress(button);
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                xServer.injectPointerButtonRelease(button);
                return true;
            }
            return true;
        });
        return view;
    }

    private void scroll(Pointer.Button button) {
        xServer.injectPointerButtonPress(button);
        xServer.injectPointerButtonRelease(button);
    }

    private void resize(int delta) {
        padWidth = Math.max(dp(240), Math.min(dp(420), panelParams.width + dp(delta)));
        padHeight = Math.max(dp(190), Math.min(dp(330), panelParams.height + dp(delta)));
        panelParams.width = padWidth;
        panelParams.height = padHeight;
        panel.setLayoutParams(panelParams);
    }

    private void makeDraggable(View view, LayoutParams params, boolean launcher) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragX = event.getRawX();
                    dragY = event.getRawY();
                    startX = params.rightMargin;
                    startY = params.bottomMargin;
                    return launcher;
                case MotionEvent.ACTION_MOVE:
                    if (launcher) {
                        params.rightMargin = Math.max(0, (int)(startX + dragX - event.getRawX()));
                        params.bottomMargin = Math.max(0, (int)(startY + dragY - event.getRawY()));
                    }
                    else {
                        params.leftMargin = Math.max(0, (int)(params.leftMargin + event.getRawX() - dragX));
                        params.topMargin = Math.max(0, (int)(params.topMargin + event.getRawY() - dragY));
                    }
                    dragX = event.getRawX();
                    dragY = event.getRawY();
                    view.setLayoutParams(params);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (launcher && Math.abs(startX - params.rightMargin) + Math.abs(startY - params.bottomMargin) < dp(8)) {
                        panel.setVisibility(panel.getVisibility() == VISIBLE ? GONE : VISIBLE);
                    }
                    return launcher;
            }
            return launcher;
        });
    }

    private TextView label(String text, int size, int color, int background) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        view.setBackground(roundRect(background, 10, 0xFF607D96));
        view.setClickable(true);
        return view;
    }

    private GradientDrawable roundRect(int color, int radius, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
