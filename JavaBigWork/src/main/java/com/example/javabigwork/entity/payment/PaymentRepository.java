package com.example.javabigwork.entity.payment;

import com.example.javabigwork.entity.equipment.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository  extends JpaRepository<Equipment, Integer> {
}
