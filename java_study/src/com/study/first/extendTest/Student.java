package com.study.first.extendTest;

/**
 * 子类：学生是人（is-a），所以继承 Person。
 * 学生“有”学校，学校不是学生，这种 has-a 用字段表示，不要再去继承一个 School。
 */
public class Student extends Person {
    /**
     * 与父类同名的实例字段：隐藏父类 name，不是重写。
     * 子类对象里其实有两份 name：Person.name 和 Student.name。
     */
    public String name = "Student的name";
    public String school = "第一中学";
    /** 隐藏父类的静态字段，Student.species 和 Person.species 各存各的。 */
    public static String species = "学生";

    public Student() {
        // 子类构造方法第一行必须是 super(...) 或 this(...)。没写时，编译器会补 super()。
        super();
        System.out.println("2. 执行 Student 无参构造");
    }

    public Student(String name, int age, String school) {
        // 先初始化父类。super(name, age) 改的是 Person.name，改不到下面这个子类字段。
        super(name, age);
        // 子类字段初值（"Student的name"）在 super() 返回之后、构造方法剩余代码之前已经赋过。
        // 这里故意不再 this.name = name，方便看出父子两份 name 是分开的。
        this.school = school;
        System.out.println("2. 执行 Student 有参构造，子类 name 仍是「" + this.name + "」，school=" + this.school);
    }

    /**
     * 重写父类实例方法。运行时按对象的真实类型调用这个版本。
     * 方法内部直接写 name：从当前类往父类就近找，命中的是子类字段。
     */
    @Override
    public void introduce() {
        System.out.println("Student.introduce：我是" + name + "，在" + school + "上学");
        System.out.println("    this.name=" + this.name + "，super.name=" + super.name);
        super.introduce();
    }

    /**
     * 静态方法隐藏，不是重写，所以不能加 @Override。
     * 方法体里的 species 就近找到 Student.species。
     */
    public static void staticShow() {
        System.out.println("Student.staticShow，species=" + species);
    }

    public void study() {
        // super.name 从父类开始找，读到构造方法写入的那个人名
        System.out.println(super.name + "在" + school + "学习");
    }

    /** 在子类方法里对比几种字段访问方式。 */
    public void showFieldLookup() {
        System.out.println("直接写 name / this.name（就近，子类）：" + name + " / " + this.name);
        System.out.println("super.name（从父类开始）：" + super.name);
        System.out.println("没有被隐藏的 age、address，沿继承链找到父类：" + age + "，" + address);
        System.out.println("private 的 idCard 不能直接写，只能调用父类方法：" + getIdCard());
    }
}
