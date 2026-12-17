package com.medirvd;

import android.app.Activity;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Button;
import android.widget.EditText;

final class DemoAccounts {
    static void seed(SQLiteDatabase db) {}
    static void attach(Activity activity, Button button, EditText email, EditText password) {
        button.setVisibility(android.view.View.GONE);
    }
    static boolean enabled() { return false; }
}
