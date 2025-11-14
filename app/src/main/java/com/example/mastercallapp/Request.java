package com.example.mastercallapp;

import java.io.Serializable;

public class Request implements Serializable {
    private int id;
    private String clientName;
    private String phone;
    private String issue;
    private String status;
    private String type; // Тип заявки: "Ремонт бытовой техники", "Ремонт компьютеров", "Вызов мастера на дом"
    private String date; // Дата заявки
    private String time; // Время заявки

    // Конструктор по умолчанию
    public Request() {
    }

    // Полный конструктор
    public Request(String clientName, String phone, String issue, String status, String type, String date, String time) {
        this.clientName = clientName;
        this.phone = phone;
        this.issue = issue;
        this.status = status;
        this.type = type;
        this.date = date;
        this.time = time;
    }

    // Конструктор для редактирования (со всеми полями включая id)
    public Request(int id, String clientName, String phone, String issue, String status, String type, String date, String time) {
        this.id = id;
        this.clientName = clientName;
        this.phone = phone;
        this.issue = issue;
        this.status = status;
        this.type = type;
        this.date = date;
        this.time = time;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIssue() {
        return issue;
    }

    public void setIssue(String issue) {
        this.issue = issue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    // Переопределенный метод toString для отладки
    @Override
    public String toString() {
        return "Request{" +
                "id=" + id +
                ", clientName='" + clientName + '\'' +
                ", phone='" + phone + '\'' +
                ", issue='" + issue + '\'' +
                ", status='" + status + '\'' +
                ", type='" + type + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}