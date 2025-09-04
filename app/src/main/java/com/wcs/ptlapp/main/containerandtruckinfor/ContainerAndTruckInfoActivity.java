package com.wcs.ptlapp.main.containerandtruckinfor;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.JsonObject;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.wcs.ptlapp.api.ContainerAndTruckInfoParameter;
import com.wcs.ptlapp.api.MyRetrofit;
import com.wcs.ptlapp.api.NoInternet;
import com.wcs.ptlapp.api.RetrofitError;
import com.wcs.ptlapp.main.EmdkActivity;
import com.wcs.ptlapp.main.containerandtruckinfor.dialog.CheckOutResultFragment;
import com.wcs.ptlapp.main.containerandtruckinfor.model.CarNumber;
import com.wcs.ptlapp.main.containerandtruckinfor.model.ContainerAndTruckInfo;
import com.wcs.ptlapp.main.containerandtruckinfor.model.InfoSignedup;
import com.wcs.ptlapp.main.detailphieu.chuphinh.ScanCameraPortrait;
import com.wcs.ptlapp.main.emdk.ScanListener;
import com.wcs.ptlapp.preferences.LoginPref;
import com.wcs.ptlapp.utilities.Const;
import com.wcs.ptlapp.utilities.Utilities;
import com.wcs.ptlapp.utilities.WifiHelper;
import com.wcs.wcs.R;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class ContainerAndTruckInfoActivity extends EmdkActivity implements ScanListener {

    public static final String TAG = ContainerAndTruckInfoActivity.class.getSimpleName();
    private View.OnClickListener tryAgain;
    private MenuItem item_gate;
    private int gate;
    private Toolbar toolbar;
    private ContainerAndTruckAdapter adapter;
    private SwipeRefreshLayout refreshLayout;
    private ListView listView;
    private FloatingActionButton floatBtnAdd;
    private ImageView ivCameraScan;
    private ContainerAndTruckInfo info;
    private List<ContainerAndTruckInfo> infoList;
    private Set<String> carNumberSet = new HashSet<>();
    private Set<String> containerNumSet = new HashSet<>();
    private Set<String> sealNumSet = new HashSet<>();
    private Set<String> driverNameSet = new HashSet<>();
    private Set<String> identitySet = new HashSet<>();
    private Set<String> phoneNumberrSet = new HashSet<>();
    private ArrayList<InfoSignedup> contList = new ArrayList<>();
    private ArrayList<InfoSignedup> contList2 = new ArrayList<>();
    private TextView tvPrevBarcode;
    private EditText etTargetScan;


    //Dialog checkout
    private FragmentManager fm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_container_and_truck_infor);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        floatBtnAdd = findViewById(R.id.floatBtnAdd);
        tvPrevBarcode = findViewById(R.id.tv_prev_barcode);
        etTargetScan = findViewById(R.id.et_target_scan);
        ivCameraScan = findViewById(R.id.ivCameraScan);
        setSupportActionBar(toolbar);
        Utilities.showBackIcon(getSupportActionBar());
        fm = getSupportFragmentManager();
        refreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipeRefresh);
        assert refreshLayout != null;
        refreshLayout.setColorSchemeResources(R.color.colorPrimary);
        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getContainerAndTruckInfo(toolbar);
            }
        });
        infoList = new ArrayList<>();
        listView = (ListView) findViewById(R.id.lvOrderDetail);
        assert listView != null;
        adapter = new ContainerAndTruckAdapter(this, new LinkedList<ContainerAndTruckInfo>());
        listView.setAdapter(adapter);
        tryAgain = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getContainerAndTruckInfo(toolbar);
            }
        };

        showHideWhenScroll();

        floatBtnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ContainerAndTruckInfoActivity.this, SignUpContInOutActivity.class);
                Bundle bundle = new Bundle();
                ArrayList<String> carNumberList = new ArrayList<>(carNumberSet);
                ArrayList<String> containerNumList = new ArrayList<>(containerNumSet);
                ArrayList<String> sealNumList = new ArrayList<>(sealNumSet);
                ArrayList<String> driverNameList = new ArrayList<>(driverNameSet);
                ArrayList<String> identityList = new ArrayList<>(identitySet);
                ArrayList<String> phoneNumberList = new ArrayList<>(phoneNumberrSet);
                bundle.putSerializable("conset", contList);
                intent.putStringArrayListExtra("containerset", carNumberList);
                intent.putStringArrayListExtra("containernumset", containerNumList);
                intent.putStringArrayListExtra("sealnumset", sealNumList);
                intent.putStringArrayListExtra("drivernameset", driverNameList);
                intent.putStringArrayListExtra("identityset", identityList);
                intent.putStringArrayListExtra("phonenumberset", phoneNumberList);
                intent.putExtra("consetbun", bundle);
                intent.putExtra("type", 0);
                startActivity(intent);
            }
        });

        ivCameraScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IntentIntegrator integrator = new IntentIntegrator(ContainerAndTruckInfoActivity.this);
                integrator.setCameraId(0);
                integrator.setBeepEnabled(false);
                integrator.setCaptureActivity(ScanCameraPortrait.class);
                integrator.initiateScan();
            }
        });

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

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                info = infoList.get(position);
//                ContainerAndTruckDialog.newInstance(info, false).show(getSupportFragmentManager(), "ContainerAndTruckBottomSheet");
                Intent intent = new Intent(ContainerAndTruckInfoActivity.this, SignUpContInOutActivity.class);
                intent.putExtra("infocont", info);
                intent.putExtra("type", 1);
                startActivity(intent);
            }
        });

    }

    private void showHideWhenScroll() {
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int mLastFirstVisibleItem;

            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {

            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                if (mLastFirstVisibleItem < firstVisibleItem) {
                    floatBtnAdd.hide();

                }
                if (mLastFirstVisibleItem > firstVisibleItem) {
                    floatBtnAdd.show();
                }
                mLastFirstVisibleItem = firstVisibleItem;
            }
        });
    }

    public void getContainerAndTruckInfo(final View view) {
        final ProgressDialog bar = Utilities.getProgressDialog(this, "Đang tải dữ liệu..");
        bar.show();
        refreshLayout.setRefreshing(false);

        if (!WifiHelper.isConnected(getApplicationContext())) {
            RetrofitError.errorWithAction(getApplicationContext(), new NoInternet(), TAG, view, tryAgain);
            bar.dismiss();
            return;
        }
        MyRetrofit.initRequest(getApplicationContext()).getContainerAndTruckInfo(new ContainerAndTruckInfoParameter(gate, LoginPref.getStoreId(this))).enqueue(new Callback<List<ContainerAndTruckInfo>>() {
            @Override
            public void onResponse(Response<List<ContainerAndTruckInfo>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    infoList.clear();
                    adapter.clear();
                    infoList.addAll(response.body());
                    adapter.addAll(infoList);
                    listView.setAdapter(adapter);

                    for (int i = 0; i < response.body().size(); i++) {
                        carNumberSet.add(response.body().get(i).ContainerNum);
                        containerNumSet.add(response.body().get(i).TruckIn);
                        sealNumSet.add(response.body().get(i).SealNumber);
                        phoneNumberrSet.add(String.valueOf(response.body().get(i).DriverMobilePhone));
                        driverNameSet.add(response.body().get(i).DriverName);
                        identitySet.add(response.body().get(i).DriverIDCardNo);

                        contList2.add(new InfoSignedup(response.body().get(i).ContainerNum, String.valueOf(response.body().get(i).DriverMobilePhone), response.body().get(i).DriverName));

                    }
                    Collection<InfoSignedup> list = contList2;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        contList = (ArrayList<InfoSignedup>) list.stream().distinct().collect(Collectors.toList());
                    }


                }
                bar.dismiss();
            }

            @Override
            public void onFailure(Throwable t) {
                RetrofitError.errorWithAction(getApplicationContext(), t, TAG, view, tryAgain);
                bar.dismiss();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.container_checking, menu);
        item_gate = menu.findItem(R.id.action_menu);
        if (gate == 0) {
            menu.findItem(R.id.action_all).setChecked(true);
            item_gate.setTitle(getString(R.string.tat_ca));
        } else if (gate == 1) {
            menu.findItem(R.id.action_g1).setChecked(true);
            item_gate.setTitle(getString(R.string.gate_1));
        } else if (gate == 2) {
            menu.findItem(R.id.action_g2).setChecked(true);
            item_gate.setTitle(getString(R.string.gate_2));
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home)
            onBackPressed();
        else if (itemId == R.id.action_all) {
            if (!item.isChecked()) {
                item.setChecked(true);
                gate = 0;
                getContainerAndTruckInfo(toolbar);
                item_gate.setTitle(getString(R.string.tat_ca));
            }
        } else if (itemId == R.id.action_g1) {
            if (!item.isChecked()) {
                item.setChecked(true);
                gate = 1;
                getContainerAndTruckInfo(toolbar);
                item_gate.setTitle(getString(R.string.gate_1));
            }
        } else if (itemId == R.id.action_g2) {
            if (!item.isChecked()) {
                item.setChecked(true);
                gate = 2;
                getContainerAndTruckInfo(toolbar);
                item_gate.setTitle(getString(R.string.gate_2));
            }
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    protected void onResume() {
        super.onResume();
        getContainerAndTruckInfo(toolbar);
    }

    @Override
    public void onData(String data) {
        Const.timePauseActive = 0;
        data = data.trim();
        if (!data.equals("") && !data.equals("\t\t")) {
            etTargetScan.setText("");
            tvPrevBarcode.setText(data);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("ScanResult", data);

            MyRetrofit.initRequest(ContainerAndTruckInfoActivity.this).gateContInOutCheckOut(jsonObject).enqueue(new Callback<List<CarNumber>>() {
                @Override
                public void onResponse(Response<List<CarNumber>> response, Retrofit retrofit) {
                    if (response.isSuccess()) {
                        if (response.body().size() > 0) {
                            CheckOutResultFragment.newInstance((ArrayList<CarNumber>) response.body()).show(fm, "FMUPDATE");
                        }
                    }
                }

                @Override
                public void onFailure(Throwable t) {
                    Toast.makeText(ContainerAndTruckInfoActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == IntentIntegrator.REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, intent);
                String dataScan = result.getContents();
                onData(dataScan);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        contList.clear();
    }

}
