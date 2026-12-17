package com.study.first.abstractTest;

public class Main {
    public static void main(String[] args) {
        Dog dog = new Dog("小白", "白色");
        System.out.print(dog.getName() + dog.getColor());
        dog.eat();
    }
}
