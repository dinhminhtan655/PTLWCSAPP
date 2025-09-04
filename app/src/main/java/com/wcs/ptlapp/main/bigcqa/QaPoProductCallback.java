package com.wcs.ptlapp.main.bigcqa;

import com.wcs.ptlapp.main.vo.QaPoProduct;

public interface QaPoProductCallback {
    void onClick(QaPoProduct product);
    void onLongClick (QaPoProduct poProduct);
}
