package com.example.bookshop.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class BookEntity {
    @PrimaryKey
    public long id;
    public String title;
    public String author;
    public double price;
    public String shortDescription;
    public String fullDescription;
    public String genre;
    public float rating;
    public String imageName;

    public BookEntity(long id, String title, String author, double price, String shortDescription,
                      String fullDescription, String genre, float rating, String imageName) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.genre = genre;
        this.rating = rating;
        this.imageName = imageName;
    }
}
