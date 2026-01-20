package com.tarsem.SpringEcom.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
@Entity(name = "orders")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true)
    public String orderId;
    public String customerName;
    public String email;
    public String status;
    public LocalDate localDate;
    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL)
    public List<OrderItem> items;

}
