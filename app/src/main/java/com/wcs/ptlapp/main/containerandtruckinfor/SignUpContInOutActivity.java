package com.wcs.ptlapp.main.containerandtruckinfor;

import static com.wcs.ptlapp.utilities.Utilities.convertUsingIOUtils;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.JsonObject;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BarcodeQRCode;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;
import com.wcs.ptlapp.api.ComboCustomerResult;
import com.wcs.ptlapp.api.MyRetrofit;
import com.wcs.ptlapp.api.NoInternet;
import com.wcs.ptlapp.api.RetrofitError;
import com.wcs.ptlapp.api.xdoc.BookingInsertPictureParameter;
import com.wcs.ptlapp.main.BaseActivity;
import com.wcs.ptlapp.main.containerandtruckinfor.model.ContainerAndTruckInfo;
import com.wcs.ptlapp.main.containerandtruckinfor.model.Door;
import com.wcs.ptlapp.main.containerandtruckinfor.model.InfoSignedup;
import com.wcs.ptlapp.main.detailphieu.chuphinh.AttachmentInfo;
import com.wcs.ptlapp.main.detailphieu.chuphinh.ChupHinhActivity;
import com.wcs.ptlapp.main.detailphieu.chuphinh.OrderNumber;
import com.wcs.ptlapp.main.postiamge.GridImage;
import com.wcs.ptlapp.main.postiamge.Thumb;
import com.wcs.ptlapp.main.postiamge.ThumbImageAdapter;
import com.wcs.ptlapp.main.vesinhantoan.model.ImageThumb;
import com.wcs.ptlapp.preferences.LoginPref;
import com.wcs.ptlapp.recyclerviewadapter.RecyclerViewItemOrderListener;
import com.wcs.ptlapp.utilities.ResizeImage;
import com.wcs.ptlapp.utilities.Utilities;
import com.wcs.ptlapp.utilities.WifiHelper;
import com.wcs.wcs.R;
import com.wcs.wcs.databinding.ActivitySignUpContInOutBinding;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.List;

import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class SignUpContInOutActivity extends BaseActivity {

    ActivitySignUpContInOutBinding binding;
    private int iDoor = 0;
    private List<String> carNumberList, containerNumList, sealNumList, driverNameList, identityList, phoneNumberList;
    private List<InfoSignedup> contList;
    private List<Door> carGateList;
    private String strReason, strCarNumber, strCustomerName;
//    private List<ComboCustomerResult> customers;

    //Process Image
//    private ContainerAndTruckInfo containerAndTruckInfo;
    private LinearLayoutManager layoutManager;
    private ThumbImageAdapter gridImageAdapter;
    private ArrayList<ImageThumb> stringList;
    ProgressDialog dialog;
    //    private ArrayList<ImageThumb> stringListState;
    private ImageThumbAdapter2 imageThumbAdapter;
    private File file;
    private Bitmap bitmap;
    private ArrayList<File> files = new ArrayList<>();
    private ArrayList<File> filesState = new ArrayList<>();
    private byte[] b;
    private static final String capturePhotoPath = "capture_photo_path";
    private static final String listFiles = "list_files1";
    private static final String listImageThumb = "list_thumb1";
    //    private static final String company_save = "company_save";
//    private static final String vehicle_save = "vehicle_save";
    private static final String carnumber_save = "carnumber_save";
    private static final String gate_save = "gate_save";
    private static final String reason_save = "reason_save";
    private static final String reason_save2 = "reason_save2";
    private static final String NHAP = "Nhap";
    private static final String XUAT = "Xuat";
    private static final String KHONGXN = "Khong X-N";
    private static final String idoor_save = "idoor_save";
    private String photoPath = null;
    private Boolean captureInProgress = false;
    private FragmentManager fm;
//    private String saveCompanySpin, saveVehicleSpin, saveCarNumberSpin, saveGateSpin, saveReasonSpin;

    private String strCO;

    private String username;
    private ContainerAndTruckInfo info;
    private int iType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpContInOutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle("Khai báo xe ra vào");
        setSupportActionBar(binding.toolbar);
        Utilities.showBackIcon(getSupportActionBar());


        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        fm = getSupportFragmentManager();
        username = LoginPref.getUsername(this);

        // Existed List
        carNumberList = new ArrayList<>();
        containerNumList = new ArrayList<>();
        sealNumList = new ArrayList<>();
        driverNameList = new ArrayList<>();
        identityList = new ArrayList<>();
        phoneNumberList = new ArrayList<>();
        contList = new ArrayList<>();

        carGateList = new ArrayList<>();
//        customers = new ArrayList<>();

        stringList = new ArrayList<ImageThumb>();
//        stringListState = new ArrayList<ImageThumb>();

        gridImageAdapter = new ThumbImageAdapter(this, new ArrayList<Thumb>());

        getCarNumberSignedList();
        dialog = Utilities.getProgressDialog(SignUpContInOutActivity.this, getString(R.string.upload));
//        getCustomer(1);

        if (getIntent() != null) {
            iType = getIntent().getIntExtra("type", 3);
            Bundle bundle = getIntent().getBundleExtra("consetbun");
            if (iType == 0) {
                carNumberList = getIntent().getStringArrayListExtra("containerset");
                containerNumList = getIntent().getStringArrayListExtra("containernumset");
                sealNumList = getIntent().getStringArrayListExtra("sealnumset");
                driverNameList = getIntent().getStringArrayListExtra("drivernameset");
                identityList = getIntent().getStringArrayListExtra("identityset");
                phoneNumberList = getIntent().getStringArrayListExtra("phonenumberset");
                contList = (List<InfoSignedup>) bundle.getSerializable("conset");
                ArrayAdapter<String> driverNameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, driverNameList);
                ArrayAdapter<String> phoneNumberAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, phoneNumberList);
                ContAutoCompleteAdapter contAdapter = new ContAutoCompleteAdapter(this, contList);
                binding.edtNameDriver.setAdapter(driverNameAdapter);
                binding.edtPhoneNumberDriver.setAdapter(phoneNumberAdapter);
                binding.edtCarNumber.setAdapter(contAdapter);
                binding.btnPrint.setVisibility(View.GONE);
            } else if (iType == 1) {
                info = (ContainerAndTruckInfo) getIntent().getSerializableExtra("infocont");
                if (info != null) {
                    binding.edtCarNumber.setText(info.ContainerNum);
                    binding.edtCarNumber.setEnabled(false);
                    binding.edtNameDriver.setText(info.DriverName);
                    binding.edtNameDriver.setEnabled(false);
                    binding.edtPhoneNumberDriver.setText(String.valueOf("0" + info.DriverMobilePhone));
                    binding.edtPhoneNumberDriver.setEnabled(false);
                    iDoor = info.DockDoorID;
                    binding.tvGate.setEnabled(false);
                    binding.tvGateReason.setText(info.Reason);
                    binding.tvGateReason.setEnabled(false);
                    binding.lnTwoButton.setVisibility(View.GONE);
                    getAttachmentInfo(binding.tvGateReason, info.ContInOutNumber);
                }

            }


        }

        binding.edtCarNumber.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                binding.edtNameDriver.setText(contList.get(position).getDriverName());
                binding.edtPhoneNumberDriver.setText("0" + String.valueOf(contList.get(position).getDriverMobilePhone()));
            }
        });


        binding.tvGate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpinnerSearchGateDialog(SignUpContInOutActivity.this, carGateList, binding.tvGate);
            }
        });

        binding.tvGateReason.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpinnerSearchReasonDialog(SignUpContInOutActivity.this, binding.tvGateReason);
            }
        });

        imageThumbAdapter = new ImageThumbAdapter2(new RecyclerViewItemOrderListener<ImageThumb>() {
            @Override
            public void onClick(ImageThumb item, int position, int order) {
                switch (order) {
                    case 0:
                        stringList.remove(position);
                        imageThumbAdapter.replace(stringList);
                        imageThumbAdapter.notifyDataSetChanged();
                        onSaveInstanceState(new Bundle());
//                        onRestoreInstanceState(new Bundle());
                        break;

                    case 1:
                        ViewPagerImageFragment.newInstance(stringList, position).show(fm, "viewpagerimage");
                        break;
                }

            }

            @Override
            public void onLongClick(ImageThumb item, int position, int order) {

            }
        }, stringList);

        binding.rvImage.setLayoutManager(layoutManager);
        binding.rvImage.setAdapter(imageThumbAdapter);

        binding.btnCapture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCaptureImage();
            }
        });

        binding.btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String strSoXe = binding.edtCarNumber.getText().toString();
                String strSDT = binding.edtPhoneNumberDriver.getText().toString();
                String strDriverName = binding.edtNameDriver.getText().toString();
                String strGateReason = binding.tvGateReason.getText().toString();
                String strGate = binding.tvGate.getText().toString();
//                if (strGateReason.equalsIgnoreCase("N"))
//                    strGateReason = "Giao Hàng";
//                else if (strGate.equalsIgnoreCase("X"))
//                    strGateReason = "Lấy Hàng";
//                else
//                    strGateReason = "Khác";

                int iDockID = iDoor;

                if (strSoXe.length() == 0) {
                    Toast.makeText(SignUpContInOutActivity.this, "Số xe không được để trống", Toast.LENGTH_SHORT).show();
                } else if (strSDT.length() == 0) {
                    Toast.makeText(SignUpContInOutActivity.this, "Số điện thoại không được để trống", Toast.LENGTH_SHORT).show();
                } else if (binding.tvGate.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(SignUpContInOutActivity.this, "Vui lòng chọn cổng lấy hàng", Toast.LENGTH_SHORT).show();
                } else if (binding.tvGateReason.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(SignUpContInOutActivity.this, "Vui lòng chọn lý do cổng", Toast.LENGTH_SHORT).show();
                } else {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("ScanResult", "");
                    jsonObject.addProperty("CustomerNumber", "");
                    jsonObject.addProperty("ContainerNum", strSoXe);
                    jsonObject.addProperty("DriverName", strDriverName);
                    jsonObject.addProperty("DriverMobilePhone", strSDT);
                    jsonObject.addProperty("IDCard", "");
                    jsonObject.addProperty("Reason", strReason);
                    jsonObject.addProperty("DockDoorID", iDockID);
                    jsonObject.addProperty("SealNumber", "");
                    jsonObject.addProperty("ContainerType", "");
                    jsonObject.addProperty("TruckIn", "");

                    String finalStrGateReason = strGateReason;
                    MyRetrofit.initRequest(SignUpContInOutActivity.this).gateContInOutInsert(jsonObject).enqueue(new Callback<String>() {
                        @Override
                        public void onResponse(Response<String> response, Retrofit retrofit) {
                            if (response.isSuccess()) {
                                if (response.body().startsWith("CO")) {
                                    Toast.makeText(SignUpContInOutActivity.this, "Thêm Thành công", Toast.LENGTH_SHORT).show();
                                    strCO = response.body();
//                                    for (int i = 0; i < stringList.size(); i++) {
//                                        insertBooking(strCO, i);
//                                    }

                                    if (stringList.size() > 0) {
                                        insertBooking(strCO, 0);
                                    }

                                    if (stringList.size() == 0) {
                                        binding.edtCarNumber.requestFocus();
                                        clearText();

                                    }
                                    createPDFFile(Utilities.getAppPatch(SignUpContInOutActivity.this)
                                            + "test_pdf.pdf", strSoXe, strSDT, strDriverName, strGate, strGateReason, Utilities.formatDate_ddMMyyyy2(System.currentTimeMillis()), response.body());
                                } else {
                                    Toast.makeText(SignUpContInOutActivity.this, "Thêm thất bại", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            Toast.makeText(SignUpContInOutActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });

        Dexter.withActivity(this).withPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE).withListener(new PermissionListener() {
            @Override
            public void onPermissionGranted(PermissionGrantedResponse response) {
                binding.btnPrint.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String strSoXe = binding.edtCarNumber.getText().toString();
                        String strSDT = binding.edtPhoneNumberDriver.getText().toString();
                        String strDriverName = binding.edtNameDriver.getText().toString();
                        String strGateReason = binding.tvGateReason.getText().toString();
                        String strGate = binding.tvGate.getText().toString();
                        if (strGateReason.trim().equalsIgnoreCase("N"))
                            strGateReason = "Giao Hàng";
                        else if (strGateReason.trim().equalsIgnoreCase("X"))
                            strGateReason = "Lấy Hàng";
                        else if (strGateReason.trim().equalsIgnoreCase("K"))
                            strGateReason = "Khác";
                        int iDockID = iDoor;

                        String strCO = "";
                        if (info != null) {
                            strCO = info.ContInOutNumber;
                        }
                        createPDFFile(Utilities.getAppPatch(SignUpContInOutActivity.this)
                                + "test_pdf.pdf", strSoXe, strSDT, strDriverName, strGate, strGateReason, strCO, Utilities.formatDate_ddMMyyyy2(System.currentTimeMillis()));


                    }
                });
            }

            @Override
            public void onPermissionDenied(PermissionDeniedResponse response) {

            }

            @Override
            public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {

            }
        }).check();


    }

    private void createPDFFile(String path, String strSoXe, String strSDT, String strName, String strGate, String strReason, String strCO, String timeIn) {
        if (new File(path).exists())
            new File(path).delete();
        try {
            Document document = new Document();
            //Save
            PdfWriter.getInstance(document, new FileOutputStream(path));
            //Open to write
            document.open();

            //Setting
            document.setPageSize(PageSize.A6);
            document.setMargins(0, 0, 0, 0);
            document.addCreationDate();
            document.addAuthor("QMWH");

            //Font setting
            BaseFont baseFont = BaseFont.createFont("assets/fonts/TimesNewRoman400.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseColor colorAccent = new BaseColor(0, 153, 204, 255);
            float fontSize = 32.0f;
            float fontSizeGate = 35.0f;
            float valueFontTimeSize = 16.0f;


            //Create Image
            Drawable d = getDrawable(R.drawable.logovh);
            Bitmap bitmap = ((BitmapDrawable) d).getBitmap();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] bitmapData = stream.toByteArray();

            Image image = Image.getInstance(bitmapData);
//            float scaler = ((document.getPageSize().getWidth() - document.leftMargin()
//                    - document.rightMargin() - 0) / image.getWidth()) * 35;

            image.scaleAbsolute(200, 100);
            image.setAlignment(Element.ALIGN_CENTER);
            document.add(image);

            //Create QRCODE of Document
            BarcodeQRCode qrCode = new BarcodeQRCode(strCO, 250, 250, null);
            Image pdfFormXObject = qrCode.getImage();
            pdfFormXObject.scaleAbsolute(200, 200);

            pdfFormXObject.setAlignment(Element.ALIGN_CENTER);
            document.add(pdfFormXObject);

            Font font = new Font(baseFont, fontSize, Font.BOLD, BaseColor.BLACK);
            Font font2 = new Font(baseFont, valueFontTimeSize, Font.BOLD, BaseColor.BLACK);
            Font fontGATE = new Font(baseFont, fontSizeGate, Font.BOLD, BaseColor.BLACK);
            addNewItem(document, strSoXe, Element.ALIGN_CENTER, font);
            addNewItem(document, "Cửa: " + strGate + "    " + strReason, Element.ALIGN_CENTER, fontGATE);
            addNewItem(document, strName + "    " + strSDT, Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "................................................................", Element.ALIGN_CENTER, font);
            addNewItem(document, "Thời gian In: " + timeIn, Element.ALIGN_RIGHT, font2);

            document.close();
            Toast.makeText(this, "success", Toast.LENGTH_SHORT).show();

            printPDF();

        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addNewItem(Document document, String strReason, int alignCenter, Font font) throws DocumentException {
        Chunk chunk = new Chunk(strReason, font);
        Paragraph paragraph = new Paragraph(chunk);
        paragraph.setAlignment(alignCenter);
        document.add(paragraph);
    }

    private void printPDF() {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        PrintAttributes.Builder builder = new PrintAttributes.Builder();
        builder.setMediaSize(PrintAttributes.MediaSize.ISO_A5);

        try {
            PrintDocumentAdapter printDocumentAdapter = new PdfDocumentAdapter(SignUpContInOutActivity.this, Utilities.getAppPatch(SignUpContInOutActivity.this) + "test_pdf.pdf");
            printManager.print("Document", printDocumentAdapter, builder.build());
        } catch (Exception ex) {
            Log.e("error", ex.getMessage());
        }
    }

    private void getCarNumberSignedList() {

        MyRetrofit.initRequest(this).getComboDockDoorID().enqueue(new Callback<List<Door>>() {
            @Override
            public void onResponse(Response<List<Door>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    if (response.body() != null) {
                        carGateList.addAll(response.body());
                        if (iType == 1) {
                            for (Door d : carGateList) {
                                if (d.dockDoorID == iDoor)
                                    binding.tvGate.setText(d.toString());
                            }
                        }

                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home)
            onBackPressed();
        return super.onOptionsItemSelected(item);
    }


    private void SpinnerSearchCarNumberDialog(Activity activity, List<String> list, TextView textView) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, list);
        EditText edtSearch = dialog.findViewById(R.id.edit_text);
        ListView listView = dialog.findViewById(R.id.list_view);

        listView.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                textView.setText(adapter.getItem(position).toString());
                strCarNumber = list.get(position);
                binding.edtCarNumber.setText(strCarNumber);
                dialog.dismiss();
            }
        });
    }

    private void SpinnerSearchGateDialog(Activity activity, List<Door> list, TextView textView) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        ArrayAdapter<Door> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, list);
        EditText edtSearch = dialog.findViewById(R.id.edit_text);
        ListView listView = dialog.findViewById(R.id.list_view);

        listView.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                textView.setText(adapter.getItem(position).toString());
                iDoor = list.get(position).dockDoorID;
                dialog.dismiss();
            }
        });
    }

    private void SpinnerSearchReasonDialog(Activity activity, TextView textView) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, new String[]{"Giao hàng", "Lấy hàng", "Khác"});
        EditText edtSearch = dialog.findViewById(R.id.edit_text);
        ListView listView = dialog.findViewById(R.id.list_view);

        listView.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                textView.setText(adapter.getItem(position));
                if (position == 0) {
                    strReason = NHAP;
                } else if (position == 1)
                    strReason = XUAT;
                else
                    strReason = KHONGXN;

                dialog.dismiss();
            }
        });
    }

    private void SpinnerSearchCustomerDialog(Activity activity, TextView textView, List<ComboCustomerResult> list) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        ArrayAdapter<ComboCustomerResult> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, list);
        EditText edtSearch = dialog.findViewById(R.id.edit_text);
        ListView listView = dialog.findViewById(R.id.list_view);

        listView.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                textView.setText(adapter.getItem(position).getCustomerName());
                strCustomerName = adapter.getItem(position).getCustomerName();
                dialog.dismiss();
            }
        });
    }

    private void SpinnerSearchVehicleDialog(Activity activity, TextView textView) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, new String[]{"Cont lạnh 40", "Cont lạnh 20",
                "Cont khô 40", "Cont khô 20", "Xe tải khô thùng kín", "Xe tải bạt", "Xe tải lạnh", "Khác"});
        EditText edtSearch = dialog.findViewById(R.id.edit_text);
        ListView listView = dialog.findViewById(R.id.list_view);

        listView.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                textView.setText(adapter.getItem(position).toString());
                strCustomerName = adapter.getItem(position).toString();
                dialog.dismiss();
            }
        });
    }


//    private void getCustomer(int iStore) {
//
//        JsonObject jsonObject = new JsonObject();
//        jsonObject.addProperty("StoreID", iStore);
//        jsonObject.addProperty("IsIntegrated", false);
//        MyRetrofit.initRequest(this).loadListCustomer(jsonObject).enqueue(new Callback<List<ComboCustomerResult>>() {
//            @Override
//            public void onResponse(Response<List<ComboCustomerResult>> response, Retrofit retrofit) {
//                if (response.body() != null) {
//                    customers = response.body();
//                }
//
//            }
//
//            @Override
//            public void onFailure(Throwable t) {
//
//            }
//        });
//    }

    public void checkCaptureImage() {
        if (ContextCompat.checkSelfPermission(SignUpContInOutActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(SignUpContInOutActivity.this, new String[]{Manifest.permission.CAMERA}, (SignUpContInOutActivity.this).CODE_CAMERA);
        } else
            (SignUpContInOutActivity.this).intentCaptureImage();
    }

    private void insertBooking(String strCO, int i) {
        if (files.size() > 0) {
            File file = files.get(i);
            file = ResizeImage.getCompressedImageFile(file, SignUpContInOutActivity.this);
            b = convertUsingIOUtils(file);
        } else return;

        String strImage = null;
        if (b != null)
            strImage = Base64.encodeToString(b, Base64.DEFAULT);


        if (!dialog.isShowing())
            dialog.show();
        MyRetrofit.initRequest(SignUpContInOutActivity.this).bookingInsertPicture(new BookingInsertPictureParameter(username, strImage, strCO)).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null && response.code() == 200) {
                    Log.d("hinhanh", i + " && " + (files.size() - 1));
                    ChupHinhActivity.isUpdate = true;
                    if (i == files.size() - 1) {
                        clearText();
                        files.clear();
                        stringList.clear();
                        binding.edtCarNumber.requestFocus();
                        imageThumbAdapter.notifyDataSetChanged();
                    } else {
                        insertBooking(strCO, i + 1);
                    }
                    if (dialog.isShowing())
                        dialog.dismiss();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                if (dialog.isShowing())
                    dialog.dismiss();
                Toast.makeText(SignUpContInOutActivity.this, t.getMessage() + "", Toast.LENGTH_SHORT).show();
            }
        });

    }

    public void getAttachmentInfo(final View view, String strCO) {

        ProgressDialog dialog = Utilities.getProgressDialog(SignUpContInOutActivity.this, getString(R.string.loading_data));
        dialog.show();

        if (!WifiHelper.isConnected(SignUpContInOutActivity.this)) {
            dismissDialog(dialog);
            RetrofitError.errorWithAction(SignUpContInOutActivity.this, new NoInternet(), TAG, view, null);
            return;
        }


        MyRetrofit.initRequest(SignUpContInOutActivity.this).getAttachmentInfoV2(new OrderNumber(strCO)).enqueue(new Callback<List<AttachmentInfo>>() {
            @Override
            public void onResponse(Response<List<AttachmentInfo>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    dismissDialog(dialog);
                    if (stringList.size() > 0) {
                        stringList.clear();
                    }

                    for (int i = 0; i < response.body().size(); i++) {
                        stringList.add(new ImageThumb(response.body().get(i).getBitmap()));
                    }
                    imageThumbAdapter.replace(stringList);
                    binding.rvImage.setAdapter(imageThumbAdapter);
                } else {
                    dismissDialog(dialog);
                    Toast.makeText(SignUpContInOutActivity.this, response.message() + "", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                dismissDialog(dialog);
                Toast.makeText(SignUpContInOutActivity.this, t.getMessage() + "", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (outputMediaFile != null)
            outState.putString(capturePhotoPath, outputMediaFile.getPath());
        outState.putSerializable(listFiles, files);
        outState.putSerializable(listImageThumb, stringList);
//        outState.putString(company_save, binding.tvSpinCompany.getText().toString());
//        outState.putString(vehicle_save, binding.tvSpinVehicle.getText().toString());
        outState.putString(gate_save, binding.tvGate.getText().toString());
        outState.putString(reason_save, binding.tvGateReason.getText().toString());
        outState.putString(reason_save2, strReason);
        outState.putInt(idoor_save, iDoor);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        photoPath = savedInstanceState.getString(capturePhotoPath);
        files.addAll((ArrayList<File>) savedInstanceState.getSerializable(listFiles));
        stringList.addAll((ArrayList<ImageThumb>) savedInstanceState.getSerializable(listImageThumb));
        imageThumbAdapter.replace(stringList);
        imageThumbAdapter.notifyDataSetChanged();
        binding.tvGate.setText(savedInstanceState.getString(gate_save));
        binding.tvGateReason.setText(savedInstanceState.getString(reason_save));
        strReason = savedInstanceState.getString(reason_save2);
        iDoor = savedInstanceState.getInt(idoor_save);
        super.onRestoreInstanceState(savedInstanceState);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        if (stringList.size() > 2) {
//            Toast.makeText(SignUpContInOutActivity.this, "Số lượng hình không lớn hơn 3", Toast.LENGTH_SHORT).show();
//            return;
//        } else {
        if (resultCode != RESULT_CANCELED) {
            if (requestCode == CODE_CAPTURE_IMAGE && resultCode == RESULT_OK) {
                outputMediaFile = new File(photoPath == null ? outputMediaFile.getPath() : photoPath);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    try {
                        files.add(GridImage.updateGridImage3((SignUpContInOutActivity.this).outputMediaFile.getPath(), gridImageAdapter, SignUpContInOutActivity.this));
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }
                } else {
                    try {
                        files.add(GridImage.updateGridImage3((SignUpContInOutActivity.this).imageCapturedUri.getPath(), gridImageAdapter, SignUpContInOutActivity.this));
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }
                }
                for (int i = 0; i < files.size(); i++) {
                    file = ResizeImage.getCompressedImageFile(files.get(i), SignUpContInOutActivity.this);
                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    bitmap = ResizeImage.getOrientation(bitmap, file.getAbsolutePath());
                }

                stringList.add(new ImageThumb(bitmap));
                onSaveInstanceState(new Bundle());
                imageThumbAdapter.replace(stringList);
                imageThumbAdapter.notifyDataSetChanged();

                photoPath = null;
            }
//            }
        }
    }

    private void clearText() {
        binding.edtCarNumber.getText().clear();
        binding.edtNameDriver.getText().clear();
        binding.edtPhoneNumberDriver.getText().clear();
        binding.tvGate.setText("");
        binding.tvGateReason.setText("");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d("AcPause", "Pause");
        contList.clear();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d("AcStop", "Stop");
    }
}