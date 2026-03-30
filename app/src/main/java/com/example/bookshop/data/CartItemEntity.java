package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "cart_items",
        foreignKeys = {
                @ForeignKey(entity = UserEntity.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = BookEntity.class, parentColumns = "id", childColumns = "bookId", onDelete = ForeignKey.CASCADE)
        }
)
public class CartItemEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long bookId;
    public int quantity;

    public CartItemEntity(long userId, long bookId, int quantity) {
        this.userId = userId;
        this.bookId = bookId;
        this.quantity = quantity;
    }
}
