package com.study.first.opp;

public class Dog {
    private String name;
    private int age;
    private double weight;
    private String color;

    public Dog() {}

    public Dog(String name, int age, double weight, String color) {
        this.name = name;
        this.age = age;
        this.weight = weight;
        this.color = color;
    }

    public void setAge(int age) {
        if (age <= 15) {
            this.age = age;
        } else {
            System.out.println("数据不满足要求");
        }
    }

    public int getAge() {
        return this.age;
    }

    public void sleep() {
        System.out.println(this.age + "岁的小狗在睡觉");
    }
}
