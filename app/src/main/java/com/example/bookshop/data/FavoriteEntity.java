package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "favorites",
        primaryKeys = {"userId", "bookId"},
        foreignKeys = {
                @ForeignKey(entity = UserEntity.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = BookEntity.class, parentColumns = "id", childColumns = "bookId", onDelete = ForeignKey.CASCADE)
        }
)
public class FavoriteEntity {
    public long userId;
    public long bookId;

    public FavoriteEntity(long userId, long bookId) {
        this.userId = userId;
        this.bookId = bookId;
    }
}
