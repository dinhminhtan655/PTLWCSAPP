package com.wcs.ptlapp.mvvm.data.mapper;

import com.wcs.ptlapp.mvvm.data.domain.Locations;

public class LocationsMapper {

    public static Locations toLocationDomain(com.wcs.ptlapp.mvvm.data.model.locations.Locations locations) {
        return new Locations(locations.getLocationID(), locations.getLocationNumber());
    }
}
