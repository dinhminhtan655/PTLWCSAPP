package com.wcs.ptlapp.main.bigcqa;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.wcs.ptlapp.main.vo.QaPoProduct;

public class QaPoProductViewModel extends ViewModel {
    private MutableLiveData<QaPoProduct> qaPoProduct = new MutableLiveData<>();

    public LiveData<QaPoProduct> getQaPoProduct() {
        return qaPoProduct;
    }

    public void setQaPoProduct(QaPoProduct product) {
        qaPoProduct.setValue(product);
    }
}
