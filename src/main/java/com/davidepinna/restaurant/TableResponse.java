package com.davidepinna.restaurant;

public record TableResponse(
        Long id,
        String tableNumber,
        int capacity,
        String location
) {
    public static TableResponse from(RestaurantTable table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getLocation()
        );
    }
}