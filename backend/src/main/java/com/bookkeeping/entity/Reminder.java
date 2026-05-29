package com.bookkeeping.entity;

public class Reminder {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String remindDate;
    private Integer done;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getRemindDate() { return remindDate; }
    public void setRemindDate(String remindDate) { this.remindDate = remindDate; }

    public Integer getDone() { return done; }
    public void setDone(Integer done) { this.done = done; }
}
