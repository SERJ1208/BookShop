package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "order_items",
        foreignKeys = @ForeignKey(entity = OrderEntity.class, parentColumns = "id", childColumns = "orderId", onDelete = ForeignKey.CASCADE)
)
public class OrderItemEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long orderId;
    public long bookId;
    public String title;
    public double price;
    public int quantity;

    public OrderItemEntity(long orderId, long bookId, String title, double price, int quantity) {
        this.orderId = orderId;
        this.bookId = bookId;
        this.title = title;
        this.price = price;
        this.quantity = quantity;
    }
}
