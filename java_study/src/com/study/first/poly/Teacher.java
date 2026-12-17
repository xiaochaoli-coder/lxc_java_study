package com.study.first.poly;

public class Teacher extends Person {
    public Teacher() {}
    public Teacher(String account, String name, String password) {
        super(account, name, password);
    }

    @Override
    public void work() {
        System.out.println("老师的工作是教书");
    }
}
