package com.study.first.poly;

public class Person {
    private String name;
    private String account;
    private String password;

    public Person() {
    }

    public Person(String account, String name, String password) {
        this.account = account;
        this.name = name;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getAccount() {
        return account;
    }

    public String getPassword() {
        return password;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void work() {
        System.out.println("do something");
    }
}
