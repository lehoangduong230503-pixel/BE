package com.chocolateshop.service;

import com.chocolateshop.dto.response.ShippingZoneResponse;
import java.util.List;

public interface ShippingZoneService {
    List<ShippingZoneResponse> getAllZones();
}
