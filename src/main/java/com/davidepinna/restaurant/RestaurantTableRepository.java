package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByCapacityGreaterThanEqualOrderByCapacityAsc(int capacity);

    List<RestaurantTable> findByActiveTrue();

    List<RestaurantTable> findByActiveTrueAndCapacityGreaterThanEqualOrderByCapacityAsc(int capacity);

    boolean existsByTableNumber(String tableNumber);

    boolean existsByTableNumberAndIdNot(String tableNumber, Long id);

    java.util.Optional<RestaurantTable> findByTableNumber(String tableNumber);
}