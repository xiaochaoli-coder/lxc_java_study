package com.study.first.poly;

public class Student extends Person {
    public Student() {}
    public Student(String account, String name, String password) {
        super(account, name, password);
    }
    @Override
    public void work() {
        System.out.println("学生的工作是学习");
    }
}
