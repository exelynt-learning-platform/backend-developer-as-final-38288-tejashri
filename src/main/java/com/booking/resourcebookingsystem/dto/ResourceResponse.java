package com.booking.resourcebookingsystem.dto;

import com.booking.resourcebookingsystem.entity.Resource;

public record ResourceResponse(Long id, String name, String description, boolean available) {

    public static ResourceResponse from(Resource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getName(),
                resource.getDescription(),
                resource.isAvailable()
        );
    }
}
