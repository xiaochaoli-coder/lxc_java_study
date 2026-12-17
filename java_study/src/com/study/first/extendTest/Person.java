package com.study.first.extendTest;

/**
 * 父类：人。
 * 子类用 extends 继承这里非 private 的成员。
 * private 成员仍然存在于子类对象里，但子类代码不能直接访问。
 */
public class Person {
    /** 公有字段。子类若声明同名变量，会把这个字段隐藏起来，而不是覆盖。 */
    public String name = "Person的name";
    /** protected：子类和同包类可以访问。 */
    protected int age = 18;
    /** 默认（包）访问权限：同包可访问，别的包不行。 */
    String address = "父类默认地址";
    /** private：只有本类能直接用，子类要走公开方法。 */
    private String idCard = "父类身份证";
    /** 静态字段属于类。子类同名静态字段同样是隐藏，各自一份。 */
    public static String species = "人类";

    public Person() {
        System.out.println("1. 执行 Person 无参构造");
    }

    public Person(String name, int age) {
        // 这里的 name 是父类自己的字段，和子类里同名的 name 不是同一块内存
        this.name = name;
        this.age = age;
        System.out.println("1. 执行 Person 有参构造，name=" + this.name + "，age=" + this.age);
    }

    /**
     * 实例方法。子类可以重写。
     * 方法体里的 name、age 在编译时就绑定到 Person 的字段，
     * 不会因为运行时对象是子类，就改去读子类的同名字段。
     */
    public void introduce() {
        System.out.println("Person.introduce：我是" + name + "，今年" + age + "岁，住在" + address);
    }

    public void eat() {
        System.out.println(name + "在吃饭");
    }

    /** 静态方法不能被重写，子类同名方法只是隐藏。调用时看引用类型或类名。 */
    public static void staticShow() {
        System.out.println("Person.staticShow，species=" + species);
    }

    /** final 方法可以继承，不能重写。 */
    public final void breathe() {
        System.out.println(name + "在呼吸（final 方法，子类不能重写）");
    }

    public String getIdCard() {
        return idCard;
    }
}
