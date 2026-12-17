package com.study.first.Interface;

public class Main {
    public static void main(String[] args) {
        Student s =  new Student("小明", 22);
        s.showInfo();
        s.register();
        s.unregister();
        s.work();
        s.getCode();
    }
}
