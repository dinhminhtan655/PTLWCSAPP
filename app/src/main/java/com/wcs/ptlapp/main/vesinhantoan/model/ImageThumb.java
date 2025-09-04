package com.wcs.ptlapp.main.vesinhantoan.model;

import android.graphics.Bitmap;

import java.io.Serializable;

public class ImageThumb implements Serializable {

    private transient Bitmap bImageThumb;

    public ImageThumb(Bitmap bImageThumb) {
        this.bImageThumb = bImageThumb;
    }

    public Bitmap getbImageThumb() {
        return bImageThumb;
    }

    public void setbImageThumb(Bitmap bImageThumb) {
        this.bImageThumb = bImageThumb;
    }
}
