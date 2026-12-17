package com.study.first.poly;

public class Admin extends Person {
    public Admin() {}
    public Admin(String account, String name, String password) {
        super(account, name, password);
    }

    @Override
    public void work() {
        System.out.println("管理员的工作是管理网站");
    }
}
