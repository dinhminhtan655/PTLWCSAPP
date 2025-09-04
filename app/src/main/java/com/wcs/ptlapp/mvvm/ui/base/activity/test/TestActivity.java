package com.wcs.ptlapp.mvvm.ui.base.activity.test;
import androidx.appcompat.app.AppCompatActivity;

import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import com.wcs.ptlapp.mvvm.util.network.NetworkChangeListener;
import com.wcs.wcs.R;


public class TestActivity extends AppCompatActivity {


    NetworkChangeListener listener = new NetworkChangeListener();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);
    }

    @Override
    protected void onStart() {
        registerReceiver(listener, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        super.onStart();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(listener);
        super.onStop();
    }
}