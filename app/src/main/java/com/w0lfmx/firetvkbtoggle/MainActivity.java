package com.w0lfmx.firetvkbtoggle;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private Switch keyboardSwitch;
    private TextView statusText;
    private TextView detailText;
    private TextView permissionText;
    private boolean updatingUi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        keyboardSwitch = findViewById(R.id.switch_keyboard);
        statusText = findViewById(R.id.text_status);
        detailText = findViewById(R.id.text_detail);
        permissionText = findViewById(R.id.text_permission);

        keyboardSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (updatingUi) {
                return;
            }
            if (!KeyboardController.hasPermission(this)) {
                refreshUi();
                showPermissionDialog();
                return;
            }
            boolean ok = KeyboardController.setVirtualKeyboardEnabled(this, isChecked);
            if (!ok) {
                Toast.makeText(this, R.string.error_apply, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(
                        this,
                        isChecked ? R.string.toast_enabled : R.string.toast_disabled,
                        Toast.LENGTH_SHORT
                ).show();
            }
            refreshUi();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void refreshUi() {
        boolean enabled = KeyboardController.isVirtualKeyboardEnabled(this);
        boolean granted = KeyboardController.hasPermission(this);

        updatingUi = true;
        keyboardSwitch.setChecked(enabled);
        updatingUi = false;

        statusText.setText(enabled ? R.string.status_enabled : R.string.status_disabled);
        statusText.setTextColor(Color.parseColor(enabled ? "#4CAF50" : "#FF7043"));

        String current = KeyboardController.getDefaultIme(this);
        if (current == null || current.trim().isEmpty()) {
            current = getString(R.string.ime_empty);
        }
        detailText.setText(getString(
                R.string.detail_format,
                KeyboardController.fireImeId(this),
                current
        ));

        if (granted) {
            permissionText.setText(R.string.permission_granted);
            permissionText.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            permissionText.setText(getString(
                    R.string.permission_missing,
                    grantCommand()
            ));
            permissionText.setTextColor(Color.parseColor("#FFCA28"));
        }
    }

    private String grantCommand() {
        return "adb shell pm grant " + getPackageName()
                + " android.permission.WRITE_SECURE_SETTINGS";
    }

    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.permission_dialog_title)
                .setMessage(getString(R.string.permission_dialog_message, grantCommand()))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
