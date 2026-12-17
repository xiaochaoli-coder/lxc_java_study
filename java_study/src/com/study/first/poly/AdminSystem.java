package com.study.first.poly;

public class AdminSystem {
    public AdminSystem() {
    }

    public void register(Person person) {
        System.out.println("Register " + person.getAccount() + " " + person.getName() + " " + person.getPassword());
        person.work();
    }
}
