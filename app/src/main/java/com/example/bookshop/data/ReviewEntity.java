package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "reviews",
        foreignKeys = {
                @ForeignKey(entity = UserEntity.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = BookEntity.class, parentColumns = "id", childColumns = "bookId", onDelete = ForeignKey.CASCADE)
        }
)
public class ReviewEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long bookId;
    public float rating;
    public String comment;

    public ReviewEntity(long userId, long bookId, float rating, String comment) {
        this.userId = userId;
        this.bookId = bookId;
        this.rating = rating;
        this.comment = comment;
    }
}
