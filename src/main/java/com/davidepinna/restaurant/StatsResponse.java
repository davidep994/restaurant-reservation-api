package com.davidepinna.restaurant;

public record StatsResponse(
        long reservations,
        long covers,
        long arrived,
        long completed,
        long cancelled,
        long noShow) {
}