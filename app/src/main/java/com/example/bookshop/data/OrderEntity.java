package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "orders",
        foreignKeys = @ForeignKey(entity = UserEntity.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE)
)
public class OrderEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public double totalPrice;
    public String paymentMethod;
    public String deliveryMethod;
    public String status;
    public String createdAt;

    public OrderEntity(long userId, double totalPrice, String paymentMethod, String deliveryMethod,
                       String status, String createdAt) {
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod;
        this.deliveryMethod = deliveryMethod;
        this.status = status;
        this.createdAt = createdAt;
    }
}
