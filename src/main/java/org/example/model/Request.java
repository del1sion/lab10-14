package org.example.model;

public class Request {
    private int id;
    private String topic;
    private String description;
    private String status;

    public Request(int id, String topic, String description, String status) {
        this.id = id;
        this.topic = topic;
        this.description = description;
        this.status = status;
    }

    public Request(String topic, String description, String status) {
        this.topic = topic;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}