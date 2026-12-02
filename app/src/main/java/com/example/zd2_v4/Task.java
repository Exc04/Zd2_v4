package com.example.zd2_v4;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Задача органайзера. Хранится в базе данных Room.
 */
@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String note;
    public String date;
    public long createdAt;

    public Task() {
    }

    @Ignore
    public Task(String title, String note, String date, long createdAt) {
        this.title = title;
        this.note = note;
        this.date = date;
        this.createdAt = createdAt;
    }
}
