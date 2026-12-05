package com.nanyou.library;

/**
 * 图书实体类
 * 描述"一本书"有哪些属性。
 *
 * 面向对象思想：把现实中的东西抽象成一个类，
 * 属性用成员变量表示，行为用方法表示。
 */
public class Book {

    private String id;          // 图书编号，唯一
    private String title;       // 书名
    private String author;      // 作者
    private boolean borrowed;   // 是否被借出
    private String borrower;    // 借阅人（没借出时为空）

    // 构造方法：创建对象时给属性赋初值
    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.borrowed = false;
        this.borrower = "";
    }

    // 用于从文件恢复数据时的构造方法
    public Book(String id, String title, String author, boolean borrowed, String borrower) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.borrowed = borrowed;
        this.borrower = borrower;
    }

    // getter / setter：封装，外部不能直接改私有属性
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isBorrowed() { return borrowed; }
    public String getBorrower() { return borrower; }

    public void setBorrowed(boolean borrowed) { this.borrowed = borrowed; }
    public void setBorrower(String borrower) { this.borrower = borrower; }

    /**
     * 把一本书转换成一行文本，用于保存到文件。
     * 用 "|" 分隔，避免书名里出现逗号导致解析错误。
     */
    public String toFileLine() {
        return id + "|" + title + "|" + author + "|" + borrowed + "|" + borrower;
    }

    /**
     * 从一行文本还原成一本书，用于从文件读取。
     */
    public static Book fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) {
            return null;
        }
        return new Book(
                parts[0],
                parts[1],
                parts[2],
                Boolean.parseBoolean(parts[3]),
                parts.length > 4 ? parts[4] : ""
        );
    }

    // toString：打印对象时显示什么。调试和展示都靠它。
    @Override
    public String toString() {
        String status = borrowed ? ("已借出（借阅人：" + borrower + "）") : "在馆";
        return String.format("编号:%-6s 书名:%-20s 作者:%-12s 状态:%s",
                id, title, author, status);
    }
}
