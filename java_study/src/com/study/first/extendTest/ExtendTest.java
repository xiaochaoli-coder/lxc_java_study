package com.study.first.extendTest;

/**
 * 继承基础演示。
 *
 * 使用原则：
 * 1. 只有 is-a 才继承。学生是人，所以 Student extends Person。
 * 2. has-a 用组合。学生有一支笔，应写成字段，不要让 Student 去继承 Pen。
 * 3. 子类对象要能当作父类对象来用（里氏替换）。重写应保持原来的含义，并加上 @Override。
 * 4. 一个类只能 extends 一个父类，继承层次不要拉太深。共同行为才放到父类。
 * 5. 不希望被改的行为用 private 或 final；留给子类扩展的，才做成可重写方法。
 *
 * 查找原则（本类重点）：
 * 变量：编译期看“怎么写的”。引用类型、this、super 决定读哪一份，同名是隐藏。
 * 实例方法：运行期看对象真实类型，从子类往父类找最近的重写版本。
 * 静态方法：和变量一样按引用类型或类名绑定，同名是隐藏，不是重写。
 */
public class ExtendTest {
    public static void main(String[] args) {
        System.out.println("===== 1. 构造顺序：先父后子，构造方法不会被继承 =====");
        Student xiaoming = new Student("小明", 16, "第一中学");

        System.out.println();
        System.out.println("===== 2. 子类拥有父类的非私有成员 =====");
        xiaoming.study();
        xiaoming.eat();
        xiaoming.breathe();
        xiaoming.showFieldLookup();

        System.out.println();
        System.out.println("===== 3. 变量查找：编译看引用类型，同名字段是隐藏 =====");
        System.out.println("再创建一个学生，父类构造仍会先执行：");
        Person person = new Student("小红", 15, "实验中学");
        Student student = (Student) person;
        System.out.println("person.name（左边是 Person）：" + person.name);
        System.out.println("student.name（左边是 Student）：" + student.name);
        System.out.println("Person.species：" + Person.species);
        System.out.println("Student.species：" + Student.species);
        System.out.println("person.species（静态字段也看引用类型）：" + person.species);

        System.out.println();
        System.out.println("===== 4. 方法查找：实例方法运行时看真实类型，静态方法看引用类型 =====");
        System.out.println("-- person.introduce()：person 实际是 Student，走重写后的方法 --");
        person.introduce();
        System.out.println("-- person.eat()：子类没重写，沿继承链用 Person.eat --");
        person.eat();
        System.out.println("-- 静态方法 --");
        person.staticShow();
        student.staticShow();
        Person.staticShow();
        Student.staticShow();

        System.out.println();
        System.out.println("===== 5. 使用继承时记住 =====");
        System.out.println("1. 先问是不是 is-a。不是的话用组合，不要为了少写代码去继承。");
        System.out.println("2. 父类引用指向子类对象时：读字段看左边的类型，调实例方法看右边的对象。");
        System.out.println("3. 子类方法里：直接写名字就近找；super 从父类找；父类方法体只认父类自己的字段。");
        System.out.println("4. private 子类看不见；final 方法能继承不能重写；静态方法只隐藏、不多态。");
    }
}
