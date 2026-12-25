package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByCapacityGreaterThanEqualOrderByCapacityAsc(int capacity);

}