package com.wcs.ptlapp.main.CheckOutTrip.Adapter;

import com.wcs.ptlapp.api.checkouttrip.response.TripCarton;

public interface CustomerClientByTripItemListener {
    void onClick(TripCarton item, int position);
}
