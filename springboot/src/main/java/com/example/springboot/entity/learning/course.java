package com.example.springboot.entity.learning;

public class course {
    private int id;
    private String course;
    private int uid;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    @Override
    public String toString() {
        return "course{" +
                "id=" + id +
                ", course='" + course + '\'' +
                ", uid=" + uid +
                '}';
    }
}
