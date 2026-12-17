package com.study.first.poly;

public class Main {
    public static void main(String[] args) {
        AdminSystem s1 = new AdminSystem();
        Student s2 = new Student("student1", "student2", "password");
        s1.register(s2);
    }
}
