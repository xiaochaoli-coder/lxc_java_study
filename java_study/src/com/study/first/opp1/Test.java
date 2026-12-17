package com.study.first.opp1;

public class Test {
    public static void main(String[] args) {
        Student.teacherName = "王老师";
        Student student = new Student();
        student.setName("小明");
        student.setAge(30);
        student.setWeight(120.4);
        student.eat();
        student.sleep();
        System.out.println(student.getName() + "今年" + student.getAge() + "岁，体重是：" + student.getWeight() + "他的老师是：" + Student.teacherName);
        Student student2 = new Student("小红", 22, 78);
        System.out.println(student2.getName() + "今年" + student2.getAge() + "岁，体重是：" + student2.getWeight());
    }
}
