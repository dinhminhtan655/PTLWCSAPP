package com.wcs.ptlapp.retrofit;


public interface MyCall<T> {
    void cancel();

    void enqueue(MyCallback<T> callback);

    MyCall<T> clone();
}
