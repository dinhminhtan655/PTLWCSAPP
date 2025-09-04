package com.wcs.ptlapp.main.palletcartonweighting;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.TextPaint;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;
import com.wcs.ptlapp.preferences.SizeContentSoKiPref;
import com.wcs.ptlapp.utilities.UIHelper;
import com.wcs.wcs.R;
import com.wcs.ptlapp.api.MyRetrofit;
import com.wcs.ptlapp.api.PalletCartonWeightDeleteAlParam;
import com.wcs.ptlapp.api.PalletCartonWeightDeleteParam;
import com.wcs.ptlapp.api.PalletCartonWeightInsertParam;
import com.wcs.ptlapp.api.PalletCartonWeightManualInsertParam;
import com.wcs.ptlapp.api.PalletCartonWeightingParam;
import com.wcs.ptlapp.api.PalletCartonWeightingViewParam;
import com.wcs.wcs.databinding.ActivityPalletCartonWeightingBinding;
import com.wcs.wcs.databinding.ItemPalletCartonWeightingBinding;
import com.wcs.ptlapp.main.EmdkActivity;
import com.wcs.ptlapp.preferences.LoginPref;
import com.wcs.ptlapp.recyclerviewadapter.DataBoundViewHolder;
import com.wcs.ptlapp.utilities.Utilities;
import com.zebra.sdk.comm.BluetoothConnection;
import com.zebra.sdk.comm.Connection;
import com.zebra.sdk.comm.ConnectionException;
import com.zebra.sdk.comm.internal.NotMyConnectionDataException;
import com.zebra.sdk.graphics.ZebraImageFactory;
import com.zebra.sdk.printer.ZebraPrinter;
import com.zebra.sdk.printer.ZebraPrinterFactory;
import com.zebra.sdk.printer.ZebraPrinterLanguageUnknownException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class PalletCartonWeightingActivity extends EmdkActivity {

    private static final String PREFS_NAME = "OurSavedAddress";
    private static final String bluetoothAddressKey = "ZEBRA_DEMO_BLUETOOTH_ADDRESS";
    private PalletCartonWeightingAdapter adapter;
    private String username;
    private String androidID;
    private String strMac;
    private PalletCartonWeighting palletCartonWeighting;
    private ActivityPalletCartonWeightingBinding binding;
    private boolean isKg = true;
    private View currentFocus;
    private int selectedPosition = -1;
    private int storeId;
    private int barcodeType = 0;
    private int palletNumber;
    private boolean isEditable;
    private String DispatchingOrderNumber;
    private UUID DO_DETAIL, PALLET_ID;
    private UUID PalletCartonID;//buu-2022-10-21
    private List<PalletCartonWeighting> listPallet;
    private int secondsRemaining = 5;

    private int indexItemRV = 0;
    private int topViewRV = 0;

    @BindView(R.id.tv_header_pallet_carton_weighting_sum)
    TextView tv_header_pallet_carton_weighting_sum;
    @BindView(R.id.button5)
    Button btnPrint;

    private int sizeW, sizeH, sizeText;

    private UIHelper helper = new UIHelper(this);
    private boolean isShowedDialog;

    //Kết nối bluetooth
    Connection connection = null;

    //In hoặc Add
    //False Add True Print
    private boolean bPrintOrAdd = false;

    String strPalletCartonNumber = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utilities.showBackIcon(getSupportActionBar());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_pallet_carton_weighting);
        ButterKnife.bind(this);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        username = LoginPref.getUsername(getApplicationContext());
        storeId = LoginPref.getStoreId(getApplicationContext());
        androidID = Utilities.getAndroidID(getApplicationContext());

        isShowedDialog = false;

        SharedPreferences settings = getSharedPreferences(PREFS_NAME, 0);
        strMac = settings.getString(bluetoothAddressKey, "");

        sizeW = SizeContentSoKiPref.loadSizeWidth(PalletCartonWeightingActivity.this);
        sizeH = SizeContentSoKiPref.loadSizeHeight(PalletCartonWeightingActivity.this);
        sizeText = SizeContentSoKiPref.loadSizeText(PalletCartonWeightingActivity.this);


        PalletCartonWeightingAdapter.count = 0;

        try {
            DispatchingOrderNumber = getIntent().getStringExtra("DO");
            DO_DETAIL = UUID.fromString(getIntent().getStringExtra("DO_DETAIL"));
            PALLET_ID = UUID.fromString(getIntent().getStringExtra("PALLET_ID"));
        } catch (Exception e) {
        }


        if (DispatchingOrderNumber != null && DispatchingOrderNumber.contains("DO") && DispatchingOrderNumber.length() > 0) {
            binding.button3.setVisibility(View.VISIBLE);
            binding.button.setVisibility(View.GONE);
            binding.button2.setVisibility(View.GONE);
            binding.button5.setVisibility(View.GONE);
            binding.button2.setEnabled(false);
        } else {
            binding.button3.setVisibility(View.GONE);
            if (checkBluetoothIsOpen()) {
                // Bluetooth đang được mở
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            connection = getZebraPrinterConn();
//                        helper.showLoadingDialog("Đang kết nối");
//                        if (!connection.isConnected())¶
                            connection.open();
//                        if (connection.isConnected()) {
//                            helper.dismissLoadingDialog();
//                        }
                        } catch (NotMyConnectionDataException | ConnectionException e) {
                            e.printStackTrace();
                        }

                    }
                }).start();
            } else {
                // Bluetooth không được mở
                Toast.makeText(this, "Chưa mở bluetooth", Toast.LENGTH_SHORT).show();
            }
        }

        try {
            String strPalletNumber = getIntent().getStringExtra("PALLET_NUMBER");
            palletNumber = Integer.parseInt(strPalletNumber);
            setTitle(getTitle() + " " + palletNumber);
            isEditable = getIntent().getBooleanExtra("IS_EDITABLE", true);
        } catch (Exception ignored) {
        }
        setUpScan();


        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.rvPalletCartonWeighting.setLayoutManager(layoutManager);


        Dexter.withActivity(PalletCartonWeightingActivity.this).withPermissions(Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT).withListener(new MultiplePermissionsListener() {
            @Override
            public void onPermissionsChecked(MultiplePermissionsReport report) {
                if (report.areAllPermissionsGranted()) {
                    Toast.makeText(PalletCartonWeightingActivity.this, "Đã cho phép sử dụng thiết bị bluetooth", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {
                token.continuePermissionRequest();
            }
        }).onSameThread().check();


        binding.rvPalletCartonWeighting.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                RecyclerView.LayoutManager lm = recyclerView.getLayoutManager();
                if (lm != null && lm instanceof LinearLayoutManager) {
                    indexItemRV = ((LinearLayoutManager) lm).findFirstVisibleItemPosition();
                    View v = ((LinearLayoutManager) lm).getChildAt(0);
                    topViewRV = v == null ? 0 : v.getTop() - (binding.rvPalletCartonWeighting.getLayoutManager().getPaddingTop());
                }

            }
        });


    }

    private void scrollToPosition(int position, int offset) {
        RecyclerView.LayoutManager lm = binding.rvPalletCartonWeighting.getLayoutManager();
        if (lm != null && lm instanceof LinearLayoutManager) {
            ((LinearLayoutManager) lm).scrollToPositionWithOffset(position, offset);
            Toast.makeText(this, "" + position + " - " + offset, Toast.LENGTH_SHORT).show();
        }

    }

    private void getPalletCartonWeightingList() {
        PalletCartonWeightingViewParam body = new PalletCartonWeightingViewParam(username, androidID, palletNumber, DispatchingOrderNumber);
        MyRetrofit.initRequest(this).getPalletCartonWeightingList(body).enqueue(new Callback<List<PalletCartonWeighting>>() {
            @Override
            public void onResponse(Response<List<PalletCartonWeighting>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    listPallet = response.body();

                    float weights = 0;
                    float gross = 0;
                    for (PalletCartonWeighting pallet : listPallet) {
                        weights += pallet.CartonWeight;
                        gross += pallet.PalletGrossWeight;
                        pallet.IsRecordNew = false;
                    }
                    binding.setCount(listPallet.size());
                    adapter = new PalletCartonWeightingAdapter(new WeightingItemListener() {
                        @Override
                        public void onClick(PalletCartonWeighting item, int position) {
                            //điều kiện In tem
                            bPrintOrAdd = true;
                            btnPrint.setEnabled(true);
                            strPalletCartonNumber = String.valueOf(listPallet.get(position).PalletCartonNumber);

                            binding.setItem(item);
                            binding.setWeight(String.format(Locale.US, "%.2f", item.CartonWeight));
                            binding.setEditWeight(String.format(Locale.US, "%.2f", item.CartonWeight));
                            palletCartonWeighting = item;
                            selectedPosition = position;
                            currentFocus = getCurrentFocus();


                            if (currentFocus instanceof EditText) {
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        ((EditText) currentFocus).selectAll();
                                    }
                                }, 10);
//                                Utilities.showKeyboard(PalletCartonWeightingActivity.this, currentFocus);
                            }
                        }

                        @Override
                        public void onLongClick(PalletCartonWeighting item, int position) {
                            //buu-2021-08-08
                            // if (isEditable) {
                            showDialogConfirmDeleting(item);
                            //} else {
                            //    Toast.makeText(getApplicationContext(), "Bạn không thể xoá trong DO.", Toast.LENGTH_LONG).show();
                            //}
                        }

                        @Override
                        public void onChecked(int sumChecked) {
                            tv_header_pallet_carton_weighting_sum.setText("" + sumChecked);
                        }
                    }, listPallet);
                    LinearLayoutManager layoutManager = new LinearLayoutManager(PalletCartonWeightingActivity.this);
                    binding.rvPalletCartonWeighting.setLayoutManager(layoutManager);
                    binding.rvPalletCartonWeighting.setAdapter(adapter);
                    adapter.replace(listPallet);
                    adapter.notifyDataSetChanged();
                    binding.setWeights(String.format(Locale.US, "%.3f", weights));
                    binding.setGross(String.format(Locale.US, "%.3f", gross));
//                    binding.setGross(gross);
                    if (!listPallet.isEmpty()) {
                        binding.setWeight(String.format(Locale.US, "%.2f", listPallet.get(0).CartonWeight));
                        binding.setEditWeight("");
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }


    private void updatePalletCartonWeight(PalletCartonWeightingParam body) {
        MyRetrofit.initRequest(this).updatePalletCartonWeight(body).enqueue(new Callback<List<PalletCartonWeighting>>() {
            @Override
            public void onResponse(Response<List<PalletCartonWeighting>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    List<PalletCartonWeighting> body = new ArrayList<>();
                    body.addAll(response.body());
                    adapter.replace(response.body());
                    final int size = body.size();

                    try {
                        selectedPosition++;

                        RecyclerView.ViewHolder view = binding.rvPalletCartonWeighting.findViewHolderForAdapterPosition(selectedPosition);

                        if (view instanceof DataBoundViewHolder) {
                            ItemPalletCartonWeightingBinding bindingItem = ((ItemPalletCartonWeightingBinding) ((DataBoundViewHolder) view).binding);
                            bindingItem.getRoot().performClick();
                        }
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                int position = 0;

                                if ((size - selectedPosition) > 1) {
                                    position = selectedPosition;
                                } else {
                                    position = size - 1;
                                }
                                binding.rvPalletCartonWeighting.smoothScrollToPosition(position);
                            }
                        }, 600);
                    } catch (Exception e) {
                        Log.e("findViewHolder", "", e);
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }


    public void updatePalletCarton(View view) {
        if (DispatchingOrderNumber != null && DispatchingOrderNumber.contains("DO")) {
            getPalletCartonWeightingList();
            return;
        }
        if (palletCartonWeighting == null) {
            Toast.makeText(getApplicationContext(), "Bạn cần chọn một pallet/carton muốn update", Toast.LENGTH_LONG).show();
            return;
        }
        double weight = 0, gross = 0, pay = 0;
        int units = 0;
        String stWeight = binding.tvPalletCartonWeightingWeight.getText().toString();
        String stGross = binding.tvPalletCartonWeightingGross.getText().toString();
        String stUnits = binding.tvPalletCartonWeightingUnits.getText().toString();
        String remark = binding.tvPalletCartonWeightingRemark.getText().toString().trim();
        if (stWeight.trim().length() > 0) {
            weight = Double.parseDouble(stWeight);
            if (!isKg) {
                weight *= 0.4535924;
            }
        }
        if (stGross.trim().length() > 0) {
            gross = Double.parseDouble(stGross);
        }
        if (stUnits.trim().length() > 0) {
            units = Integer.parseInt(stUnits);
        }

        PalletCartonWeightingParam body = new PalletCartonWeightingParam(username, androidID);
        body.PalletCartonID = palletCartonWeighting.PalletCartonID;
        body.PalletNumber = palletCartonWeighting.PalletNumber;

        body.CartonWeight = weight;
        body.PalletGrossWeight = gross;
        body.CartonUnits = units;
        body.PalletRemark = remark;

        Utilities.hideKeyboard(PalletCartonWeightingActivity.this);

        updatePalletCartonWeight(body);
    }


    public void UpdateConfirm(View view) {

        JsonObject jsonObject = new JsonObject();
//        jsonObject.addProperty("PalletID", Utilities.addCharPallet(String.valueOf(palletNumber)));
        jsonObject.addProperty("PalletID", String.valueOf(PALLET_ID));
        jsonObject.addProperty("OrderNumber", DispatchingOrderNumber);
        jsonObject.addProperty("UserName", username);
        jsonObject.addProperty("DeviceNumber", androidID);

        MyRetrofit.initRequest(PalletCartonWeightingActivity.this).updateCartonWeightingConfirm(jsonObject).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    finish();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(PalletCartonWeightingActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });


    }


    public void inventory(View view) {
        Intent intent = new Intent(this, DispatchingPalletCartonActivity.class);
        intent.putExtra("PALLET_NUMBER", String.valueOf(palletNumber));
        intent.putExtra("DO", DispatchingOrderNumber);
        intent.putExtra("DO_DETAIL", DO_DETAIL.toString());
        startActivity(intent);
    }

    public void addPalletCarton(View view) {

        bPrintOrAdd = false;
        btnPrint.setEnabled(false);
        double weight = 0, gross = 0, pay = 0;
        int units = 0;
        String stWeight = binding.tvPalletCartonWeightingWeight.getText().toString();
        String stGross = binding.tvPalletCartonWeightingGross.getText().toString();
        String stUnits = binding.tvPalletCartonWeightingUnits.getText().toString();
        String remark = binding.tvPalletCartonWeightingRemark.getText().toString().trim();
        if (stWeight.trim().length() > 0) {
            weight = Double.parseDouble(stWeight);
            if (!isKg) {
                weight *= 0.4535924;
            }
        }
        if (stGross.trim().length() > 0) {
            gross = Double.parseDouble(stGross);
        }
        if (stUnits.trim().length() > 0) {
            units = Integer.parseInt(stUnits);
        }

        PalletCartonWeightManualInsertParam params = new PalletCartonWeightManualInsertParam(
                username,
                androidID,
                palletNumber,
                weight,
                pay,
                gross,
                units,
                remark,
                storeId
        );

        manualInsertPalletCartonWeight(params);

        binding.tvPalletCartonWeightingWeight.setText("");
    }

    private void manualInsertPalletCartonWeight(PalletCartonWeightManualInsertParam params) {
        MyRetrofit.initRequest(this).manualInsertPalletCartonWeight(params).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    if (!response.body().contains("OK")) {
                        Toast.makeText(PalletCartonWeightingActivity.this, "Không thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        String[] strPalletCartonNumber = response.body().split("/");
                        if (strPalletCartonNumber[1] != null && !strPalletCartonNumber[1].equals(""))
                            getInforTem(strPalletCartonNumber[1]);
                        else
                            Toast.makeText(PalletCartonWeightingActivity.this, "Không xuất hiện mã thùng", Toast.LENGTH_SHORT).show();

                    }
                    getPalletCartonWeightingList();
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    private void showDialogConfirmDeleting(final PalletCartonWeighting data) {
        View content = View.inflate(this, R.layout.item_dialog_pallet_carton_weighting, null);
        final CheckBox cbDeleteAll = content.findViewById(R.id.cb_detail_phieu_checked);

        final EditText etRemark = content.findViewById(R.id.et_remark);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(content)
                .setPositiveButton("Hủy", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Utilities.hideKeyboard(PalletCartonWeightingActivity.this);
                    }
                })
                .setNegativeButton("Xóa", new DialogInterface.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.N)
                    @Override
                    public void onClick(DialogInterface dia, int which) {
                        if (cbDeleteAll.isChecked()) {
                            new AlertDialog.Builder(PalletCartonWeightingActivity.this)
                                    .setMessage("Bạn có chắc muốn xoá tất cả các thùng không?")
                                    .setPositiveButton("Không", null)
                                    .setNegativeButton("Xoá", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            PalletCartonWeightDeleteAlParam params = new PalletCartonWeightDeleteAlParam(
                                                    username,
                                                    androidID,
                                                    palletNumber,
                                                    etRemark.getText().toString(),
                                                    DispatchingOrderNumber
                                            );
                                            deleteAllPalletCartonWeight(params);
                                        }
                                    })
                                    .create()
                                    .show();
                        } else {

                            listPallet.forEach(x -> {
                                if (x.isChecked) {
                                    PalletCartonWeightDeleteParam params = new PalletCartonWeightDeleteParam(
                                            username,
                                            androidID,
                                            x.PalletCartonID,
                                            etRemark.getText().toString(),
                                            DispatchingOrderNumber
                                    );
                                    deletePalletCartonWeight(params);
                                    x.isChecked = false;
                                }
                            });

                            getPalletCartonWeightingList();
                            PalletCartonWeightingAdapter.count = 0;
                            tv_header_pallet_carton_weighting_sum.setText("0");
                        }
                    }
                })
                .create();

        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void deletePalletCartonWeight(PalletCartonWeightDeleteParam params) {
        MyRetrofit.initRequest(this).deletePalletCartonWeight(params).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
//                    adapter.replace(Collections.emptyList());

                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    private void deleteAllPalletCartonWeight(PalletCartonWeightDeleteAlParam params) {
        MyRetrofit.initRequest(this).deleteAllPalletCartonWeight(params).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    getPalletCartonWeightingList();
                    PalletCartonWeightingAdapter.count = 0;
                    tv_header_pallet_carton_weighting_sum.setText("0");
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    @Override
    public void onData(String data) {
        super.onData(data);
        data = data.toLowerCase();

        if (DispatchingOrderNumber != null && DispatchingOrderNumber.contains("DO") && DispatchingOrderNumber.length() > 0)//2022-10-21 buu-new
        {
            //Toast.makeText(getApplicationContext(), "DO", Toast.LENGTH_LONG).show();
            //buu-2022-09-11
            PalletCartonWeightInsertParam params = new PalletCartonWeightInsertParam(
                    username,
                    androidID,
                    data,
                    PalletCartonID,
                    DO_DETAIL
            );
            checkSameCode(data, params, 1);
        } else {
            //Toast.makeText(getApplicationContext(), "RO", Toast.LENGTH_LONG).show();

            PalletCartonWeightInsertParam params = new PalletCartonWeightInsertParam(
                    username,
                    androidID,
                    data,
                    palletNumber,
                    storeId,
                    barcodeType
            );
            checkSameCode(data, params, 2);
        }
    }

    private void checkSameCode(String data, PalletCartonWeightInsertParam params, int iCheck) {
        boolean bSameCode = false;
        for (PalletCartonWeighting str : listPallet) {
            if (str.BarcodeString.equals(data)) {
                bSameCode = true;
                break;
            }
        }

        if (bSameCode) {
            Utilities.speakingSomeThingslow("Mã này đã scan", PalletCartonWeightingActivity.this);

//                processDialogShow(true);
//            isShowedDialog = true;
            AlertDialog.Builder dialog = new AlertDialog.Builder(PalletCartonWeightingActivity.this);
            dialog.setMessage("Mã này đã scan cần xác thực")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            insertROORDO(iCheck, params);
//                                processDialogShow(false);
                            isShowedDialog = false;
                        }
                    }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
//                                processDialogShow(false);
                            isShowedDialog = false;
                        }
                    }).create();
            dialog.setCancelable(false);
            if (isShowedDialog == false) {
                dialog.show();
                isShowedDialog = true;
            }
        } else {
            insertROORDO(iCheck, params);
        }

    }

    private void insertROORDO(int iCheck, PalletCartonWeightInsertParam params) {
        if (iCheck == 1)
            insertPalletCartonWeightDO(params);
        else
            insertPalletCartonWeight(params);
    }

    private void insertPalletCartonWeight(PalletCartonWeightInsertParam params) {
        MyRetrofit.initRequest(this).insertPalletCartonWeight(params).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    String body = response.body();
                    if (!body.contains("OK")) {
                        Toast.makeText(getApplicationContext(), body, Toast.LENGTH_LONG).show();
                    }
                    getPalletCartonWeightingList();
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }


    private void insertPalletCartonWeightDO(PalletCartonWeightInsertParam params) {
        MyRetrofit.initRequest(this).DispatchingCartonInser(params).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    String body = response.body();
                    if (!body.equals("OK")) {
                        Toast.makeText(getApplicationContext(), body, Toast.LENGTH_LONG).show();
                    } else {
                        getPalletCartonWeightingList();
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        PalletCartonWeightingAdapter.count = 0;
        getPalletCartonWeightingList();
        isShowedDialog = false;
    }

    private Connection getZebraPrinterConn() throws NotMyConnectionDataException {
        return new BluetoothConnection(strMac);
    }


    private void printTemSoKi(final Bitmap bitmap) {
//        if (strMac != null && !strMac.equals("")) {
        new Thread(new Runnable() {
            public void run() {
                try {


                    if (connection != null && connection.isConnected()) {
                        ZebraPrinter printer = ZebraPrinterFactory.getInstance(connection);
                        helper.showLoadingDialog("Printer Ready \nProcessing to Print.");
                        printer.printImage(ZebraImageFactory.getImage(bitmap), 0, 0, bitmap.getWidth(), bitmap.getHeight(), false);
                    }


                } catch (ConnectionException e) {
                    helper.showErrorDialogOnGuiThread(e.getMessage());
                    e.printStackTrace();
                } catch (ZebraPrinterLanguageUnknownException e) {
                    helper.showErrorDialogOnGuiThread(e.getMessage());
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    bitmap.recycle();
                    helper.dismissLoadingDialog();
                }
            }
        }).start();


    }


    private void CreateTem2(List<PalletCartonWeightingLabelPrint> list) {
        StringBuilder stringBuilder = new StringBuilder();
        final String[] totalString2 = {""};
        ArrayList<String> arrayList = new ArrayList<>();
        StringBuilder builder = new StringBuilder();


        String strWeight = String.format("%.2f", list.get(0).cartonWeight);


        if (strWeight.contains("."))
            strWeight = strWeight.replace(".", "");
        else if (strWeight.contains(","))
            strWeight = strWeight.replace(",", "");


        String strCartonNumber = String.valueOf(list.get(0).palletCartonNumber);

        for (int i = 0; i < (6 - String.valueOf(list.get(0).palletCartonNumber).length()); i++) {
            strCartonNumber = "0".concat(strCartonNumber);
        }

        for (int i = 0; i < (5 - strWeight.length()); i++) {
            strWeight = strWeight.concat("0");
        }


        String barcode = strCartonNumber + strWeight;
        stringBuilder.append("Nhà Nhập Khẩu: " + list.get(0).customerName);
        stringBuilder.append("\n");
        stringBuilder.append("Đ/c: " + list.get(0).customerInvoiceAddress);
        stringBuilder.append("\n\n");
        stringBuilder.append("Mặt hàng: " + list.get(0).productName);
        stringBuilder.append("\n");
        stringBuilder.append("Hotline: " + list.get(0).phone1);
        stringBuilder.append("\n");
        stringBuilder.append("Xuất xứ: " + list.get(0).origin);
        stringBuilder.append("\n");
        stringBuilder.append("Khối lượng tịnh: " + String.format("%.2f", list.get(0).cartonWeight) + "Kg");
        stringBuilder.append("\n");
        stringBuilder.append("NSX: " + (list.get(0).productionDate.equals("0001-01-01T00:00:00") ? "In trên bao bì"
                : Utilities.formatDate_ddMMyyyy(list.get(0).productionDate)) + "     HSD: " +
                (list.get(0).useByDate.equals("0001-01-01T00:00:00") ? "In trên bao bì"
                        : Utilities.formatDate_ddMMyyyy(list.get(0).useByDate)));
        stringBuilder.append("\n");
        stringBuilder.append("Nhiện độ bảo quản: " + list.get(0).temperatureRequire + "*C");
        stringBuilder.append("\n");
        stringBuilder.append("HDSD: " + list.get(0).userManual);
//        stringBuilder.append("\n");
//        stringBuilder.append("Không chất bảo quản: " + list.get(0).reference);

        String totalString = stringBuilder.toString();

//        Bitmap bm = Bitmap.createBitmap(850, 420, Bitmap.Config.ARGB_8888);
        Bitmap bm = Bitmap.createBitmap(sizeW, sizeH, Bitmap.Config.ARGB_8888);

        /*create a canvas object*/
        Canvas cv = new Canvas(bm);
        /*create a paint object*/
        Paint paint = new Paint();


        TextPaint paint1 = new TextPaint();

        Paint.FontMetrics fm = new Paint.FontMetrics();
        paint1.setColor(Color.WHITE);
        paint1.getFontMetrics(fm);
        paint1.setTextSize(sizeText);
        paint1.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        paint1.setTextAlign(Paint.Align.CENTER);
        int margin = 5;

        // Vị trí của cạnh trái
        int xPos = bm.getWidth() / 2;
        // Vị trí của cạnh trên *Chỉ cần chỉnh số thập phân bên phải ngoài cùng để tăng giảm
        int yPos = (int) (((cv.getHeight() / 2) - ((paint.descent() + paint.ascent()) / 2)) * 0.15);

        cv.drawRect(0, 0, bm.getWidth(), bm.getHeight(), paint1);
        paint1.setColor(Color.BLACK);
        final int[] y = {yPos + (margin * 3)};

        for (String line : totalString.split("\n")) {
            arrayList.add(line + "\n");
        }

        Observable.just(arrayList).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(new Observer<ArrayList<String>>() {
                    @Override
                    public void onSubscribe(@io.reactivex.rxjava3.annotations.NonNull Disposable d) {

                    }

                    @Override
                    public void onNext(@io.reactivex.rxjava3.annotations.NonNull ArrayList<String> strings) {
                        int count = 0;
                        for (int i = 0; i < strings.size(); i++) {
                            count = 0;
                            for (char c : strings.get(i).toCharArray()) {
                                if (c == ' ') {
                                    count++;
                                }
                                if (count == 15) {
                                    builder.append("\n");
                                    count = 0;
                                }
                                builder.append(c);
                            }
                        }
                        totalString2[0] = builder.toString();
                    }

                    @Override
                    public void onError(@io.reactivex.rxjava3.annotations.NonNull Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                        // Vẽ chữ
                        for (String line : totalString2[0].split("\n")) {
                            if (line.contains("Mặt hàng: ")) {
                                paint1.setTextSize(sizeText + 5);
                                paint1.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
                                line = line.replace("Mặt hàng:", "");
                                cv.drawText(line, xPos, y[0], paint1);

                            } else {
                                paint1.setTextSize(sizeText);
                                paint1.setTypeface(Typeface.defaultFromStyle(Typeface.NORMAL));
                                cv.drawText(line, xPos, y[0], paint1);
                            }

                            y[0] += paint1.descent() - paint1.ascent();
                        }

                        // Vẽ Barcode
                        Hashtable<EncodeHintType, ErrorCorrectionLevel> hintMap = new Hashtable<EncodeHintType, ErrorCorrectionLevel>();
                        hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
                        Writer codeWriter;
                        codeWriter = new Code128Writer();
                        BitMatrix byteMatrix = null;

                        try {
                            // CÀI ĐẶT CHIỀU DÀI VÀ CAO CỦA MÃ BARCODE
//                            byteMatrix = codeWriter.encode(barcode, BarcodeFormat.CODE_128, bm.getWidth() / 2, 20 * (bm.getHeight() - 100) / 100, hintMap);
                            byteMatrix = codeWriter.encode(barcode, BarcodeFormat.CODE_128, bm.getWidth() / 2, 20 * (bm.getHeight() - 100) / 100, hintMap);

                        } catch (WriterException e) {
                            e.printStackTrace();
                        }
                        int width = byteMatrix.getWidth();
                        int height = byteMatrix.getHeight();
                        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                        for (int i = 0; i < width; i++) {
                            for (int j = 0; j < height; j++) {
                                bitmap.setPixel(i, j, byteMatrix.get(i, j) ? Color.BLACK : Color.WHITE);
                            }
                        }

                        //vị trí của barcode left và top
                        cv.drawBitmap(bitmap, bitmap.getWidth() / 2, bm.getHeight() - 120, paint);


                        // mã số barcode
                        paint1.setColor(Color.BLACK);
                        paint1.getFontMetrics(fm);
                        paint1.setTextSize(sizeText);
                        paint1.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
                        paint1.setTextAlign(Paint.Align.CENTER);
                        paint1.setLetterSpacing(0.6f);
                        //vị trí mã số barcode
                        cv.drawText(barcode, bm.getWidth() / 2, bm.getHeight() - 30f, paint1);


                        //số cân bên trái barcode
                        paint1.setColor(Color.BLACK);
                        paint1.getFontMetrics(fm);
                        paint1.setTextSize(sizeText + 12);
                        paint1.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
                        paint1.setTextAlign(Paint.Align.LEFT);
                        paint1.setLetterSpacing(0);
                        //vị trí số cân bên trái barcode
                        cv.drawText(String.format("%.2f", list.get(0).cartonWeight) + " Kg", bitmap.getWidth() / 4f, bm.getHeight() - 90f, paint1);

                        Bitmap bitmap1 = Bitmap.createBitmap(bm.getWidth() / 2, 60 * bm.getHeight() / 100, Bitmap.Config.ARGB_8888);

                        Canvas canvas = new Canvas(bitmap1);
                        canvas.drawBitmap(bm, 0, 0, null);

                        if (checkBluetoothIsOpen()) {
                            printTemSoKi(bm);
                        } else {
                            Toast.makeText(PalletCartonWeightingActivity.this, "Chưa mở bluetooth", Toast.LENGTH_SHORT).show();
                        }
                    }
                });


    }


    // Nút In
    public void In(View view) {

        if (checkBluetoothIsOpen()) {
            if (strPalletCartonNumber != null) {
                if (bPrintOrAdd)
                    getInforTem(strPalletCartonNumber);
            } else {
                Toast.makeText(this, "Vui lòng chọn thùng trước khi bấm In", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Chưa mở bluetooth", Toast.LENGTH_SHORT).show();
        }


    }


    //Lấy thông tin tem của palletcartonNumber
    private void getInforTem(String strPalletCartonNumber) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("PalletCartonNumber", strPalletCartonNumber);
        jsonObject.addProperty("UserName", "");
        jsonObject.addProperty("DeviceNumber", "");

        MyRetrofit.initRequest(PalletCartonWeightingActivity.this).getPalletCartonWeightingLabelPrint(jsonObject).enqueue(new Callback<List<PalletCartonWeightingLabelPrint>>() {
            @Override
            public void onResponse(Response<List<PalletCartonWeightingLabelPrint>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    if (response.body().size() > 0) {
                        CreateTem2(response.body());
                    } else {
                        Toast.makeText(PalletCartonWeightingActivity.this, "Không lấy được thông tin", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
//        disconnectPrinter();
//        if (!connection.isConnected())
//            helper.dismissLoadingDialog();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
//        disconnectPrinter();
//        if (!connection.isConnected())
//            helper.dismissLoadingDialog();
    }


    private void disconnectPrinter() {
        new Thread(new Runnable() {
            @Override
            public void run() {
//                helper.showLoadingDialog("Đang ngắt kết nối bluetooth");
                if (connection != null && connection.isConnected()) {
                    try {
                        connection.close();

                    } catch (ConnectionException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    @Override
    public void onBackPressed() {
        if (connection != null && connection.isConnected()) {
            disconnectPrinter();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Thông báo");
            builder.setMessage("Quay trở lại màn hình trước sau 5 giây?");
            builder.setCancelable(false);
            final AlertDialog alertDialog = builder.create();
            alertDialog.show();

            CountDownTimer countDownTimer = new CountDownTimer(5000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    secondsRemaining -= 1;
//                Utilities.getProgressDialog(PalletCartonWeightingActivity.this, "Vui lòng đợi " + secondsRemaining + " giây để ngắt kết nối với máy in").show();
                    alertDialog.setMessage("Vui lòng đợi " + secondsRemaining + " giây để ngắt kết nối với máy in");
                }

                @Override
                public void onFinish() {
                    PalletCartonWeightingActivity.super.onBackPressed();
                }
            };

            countDownTimer.start();
        } else {
            super.onBackPressed();
        }

    }


    private boolean checkBluetoothIsOpen() {
        return Utilities.isBluetoothEnabled(PalletCartonWeightingActivity.this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_size_content_so_ki, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_size_content_soki:
                final Dialog dialog = new Dialog(PalletCartonWeightingActivity.this);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setCancelable(false);
                dialog.setContentView(R.layout.dialog_size_content_soki);

                WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                lp.copyFrom(dialog.getWindow().getAttributes());
                lp.width = WindowManager.LayoutParams.MATCH_PARENT;
                lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

                EditText edtWidth = dialog.findViewById(R.id.edtWidth);
                EditText edtHeight = dialog.findViewById(R.id.edtHeight);
                EditText edtTextSize = dialog.findViewById(R.id.edtTextSize);
                Button btnHuy = dialog.findViewById(R.id.btnHuy);
                Button btnDongY = dialog.findViewById(R.id.btnDongY);

                edtWidth.setText(String.valueOf(SizeContentSoKiPref.loadSizeWidth(PalletCartonWeightingActivity.this)));
                edtHeight.setText(String.valueOf(SizeContentSoKiPref.loadSizeHeight(PalletCartonWeightingActivity.this)));
                edtTextSize.setText(String.valueOf(SizeContentSoKiPref.loadSizeText(PalletCartonWeightingActivity.this)));

                btnHuy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });

                btnDongY.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        SizeContentSoKiPref.saveSizeWidth(PalletCartonWeightingActivity.this, Integer.parseInt(edtWidth.getText().toString()));
                        SizeContentSoKiPref.saveSizeHeight(PalletCartonWeightingActivity.this, Integer.parseInt(edtHeight.getText().toString()));
                        SizeContentSoKiPref.saveSizeText(PalletCartonWeightingActivity.this, Integer.parseInt(edtTextSize.getText().toString()));

                        sizeW = SizeContentSoKiPref.loadSizeWidth(PalletCartonWeightingActivity.this);
                        sizeH = SizeContentSoKiPref.loadSizeHeight(PalletCartonWeightingActivity.this);
                        sizeText = SizeContentSoKiPref.loadSizeText(PalletCartonWeightingActivity.this);
                        dialog.dismiss();
                    }
                });


                dialog.show();
                dialog.getWindow().setAttributes(lp);


                break;
        }
        return super.onOptionsItemSelected(item);

    }
}
