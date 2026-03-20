package com.chocolateshop.service.impl;

import com.chocolateshop.dto.response.ShippingZoneResponse;
import com.chocolateshop.repository.ShippingZoneRepository;
import com.chocolateshop.service.ShippingZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShippingZoneServiceImpl implements ShippingZoneService {

    private final ShippingZoneRepository shippingZoneRepository;

    @Override
    public List<ShippingZoneResponse> getAllZones() {
        return shippingZoneRepository.findAll().stream()
                .map(z -> ShippingZoneResponse.builder()
                        .id(z.getId()).cityName(z.getCityName())
                        .fee(z.getFee()).distanceGroup(z.getDistanceGroup())
                        .build())
                .collect(Collectors.toList());
    }
}
