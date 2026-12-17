package com.study.first.Interface;

public class Teacher extends Person implements Act {

    public Teacher() {
    }

    public Teacher(String name, int age) {
        super(name, age);
    }

    @Override
    public void register() {
        System.out.println("Teacher registered-实现接口的");
    }

    @Override
    public void unregister() {
        System.out.println("Teacher unregistered-实现接口的");
    }

    @Override
    public void work() {
        System.out.println("Teacher worked-重写父类的");
    }
}
