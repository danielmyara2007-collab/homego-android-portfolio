package com.daniel.homego;

import android.content.Context;
import android.widget.Toast;

/** Local-only replacement for the former SMTP sender. */
public final class GmailSender {
    private GmailSender() { }

    public static void showVerificationCode(Context context, String code) {
        Toast.makeText(context, "DEMO – no email sent. Local verification code: " + code,
                Toast.LENGTH_LONG).show();
    }

    public static void showReceiptNotice(Context context) {
        Toast.makeText(context, "DEMO – no receipt email sent.", Toast.LENGTH_LONG).show();
    }
}
