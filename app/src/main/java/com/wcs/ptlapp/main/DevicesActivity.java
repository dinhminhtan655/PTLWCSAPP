package com.wcs.ptlapp.main;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.wcs.ptlapp.main.detailphieu.chuphinh.ScanCameraPortrait;
import com.wcs.ptlapp.main.emdk.ScanListener;
import com.wcs.wcs.R;
import com.wcs.ptlapp.main.scanhang.model.PrinterDevices;
import com.wcs.ptlapp.main.vo.DevicesAdapter;
import com.wcs.ptlapp.preferences.SaveMacHelper;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class DevicesActivity extends EmdkActivity implements ScanListener {


    @BindView(R.id.tvMac)
    TextView tvMac;

    @BindView(R.id.et_target_scan)
    EditText etTargetScan;

    @BindView(R.id.tv_prev_barcode)
    TextView tvPrevBarcode;

    String strTypeDevices;

    List<PrinterDevices> list;

    DevicesAdapter adapter;

    private ProgressDialog dialog;

    private static final String PREFS_NAME = "OurSavedAddress";
    private static final String bluetoothAddressKey = "ZEBRA_DEMO_BLUETOOTH_ADDRESS";
    private static final String bluetoothName = "ZEBRA_DEMO_BLUETOOTH_NAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devices);
        ButterKnife.bind(this);

        SharedPreferences settings = getSharedPreferences(PREFS_NAME, 0);

        String name = settings.getString(bluetoothName, "");
        String mac = settings.getString(bluetoothAddressKey, "");

        tvMac.setText(mac);


        etTargetScan.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String contents = s.toString();
                if (contents.contains("\n")) {
                    onData(contents.replaceAll("\n", ""));
                }
            }
        });


    }

    @Override
    public void onData(String data) {
        super.onData(data);
        data = data.trim();
        if (!data.equals("") && !data.equals("\t\t")) {
            etTargetScan.getText().clear();
            etTargetScan.requestFocus();
            tvPrevBarcode.setText(data);
            getAndSaveSettings(data);
            tvMac.setText(data);
        }

    }

    private void getAndSaveSettings(String strMac) {
        SaveMacHelper.saveBluetoothAddress(DevicesActivity.this, strMac);
//        SaveMacHelper.saveBluetoothName(DevicesActivity.this, strName);
    }

    @OnClick(R.id.ivCameraScan)
    public void cameraScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ONE_D_CODE_TYPES);
        integrator.setCameraId(0);
        integrator.setBeepEnabled(false);
        integrator.setBarcodeImageEnabled(true);
        integrator.setCaptureActivity(ScanCameraPortrait.class);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == IntentIntegrator.REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, intent);
                String data = result.getContents();
                onData(data);
            }
        }
    }

}