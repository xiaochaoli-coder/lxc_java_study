package com.study.first.Interface;

public class Student extends Person implements MyAct{

    public Student() {
    }

    public Student(String name, int age) {
        super(name, age);
    }

    @Override
    public void register() {
        System.out.println("Student register-实现接口的");
    }

    @Override
    public void unregister() {
        System.out.println("Student unregister-实现接口的");
    }

    @Override
    public void work() {
        System.out.println("Student work-重写父类的");
    }

    @Override
    public int getCode() {
        System.out.println("获取到的code：" + this.getAge());
        return this.getAge();
    }
}
