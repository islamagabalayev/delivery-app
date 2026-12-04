package com.delivery.courier.mapper;

import com.delivery.courier.dto.CourierRequest;
import com.delivery.courier.dto.CourierResponse;
import com.delivery.courier.entity.Courier;
import org.springframework.stereotype.Component;

@Component
public class CourierMapper {

    public Courier toEntity(CourierRequest request) {
        return Courier.builder()
                .name(request.getName())
                .surname(request.getSurname())
                .phoneNumber(request.getPhoneNumber())
                .city(request.getCity())
                .courierVehicleType(request.getCourierVehicleType())
                .build();
    }

    public CourierResponse toResponse(Courier courier) {
        return new CourierResponse(
                courier.getId(),
                courier.getName(),
                courier.getSurname(),
                courier.getPhoneNumber(),
                courier.getCity(),
                courier.getCourierVehicleType(),
                courier.getCourierStatus()
        );
    }
}