package com.autoservice.entity;

/**
 * Sąskaitos apmokėjimo būsena. DB nesaugoma — skaičiuojama
 * lyginant mokėjimų sumą su sąskaitos suma.
 */
public enum PaymentStatus {
    UNPAID,
    PARTIALLY_PAID,
    PAID
}
