package com.nanyou.library;

import java.util.List;
import java.util.Scanner;

/**
 * 程序入口：命令行交互界面
 * 这是用户直接接触的部分，负责显示菜单、读取输入、调用业务逻辑。
 */
public class Main {

    private static final Library library = new Library("library-data.txt");

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("   欢迎使用图书管理系统 v1.0");
        System.out.println("================================");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();
                System.out.print("请选择操作：");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> addBookFlow(scanner);
                    case "2" -> listAllFlow();
                    case "3" -> searchFlow(scanner);
                    case "4" -> borrowFlow(scanner);
                    case "5" -> returnFlow(scanner);
                    case "6" -> removeFlow(scanner);
                    case "7" -> statsFlow();
                    case "0" -> {
                        System.out.println("已退出，数据已保存。再见！");
                        return;
                    }
                    default -> System.out.println("无效选项，请重新输入。");
                }
                System.out.println();
            }
        }
    }

    private static void printMenu() {
        System.out.println("---------- 主菜单 ----------");
        System.out.println("1. 新增图书      2. 查看全部");
        System.out.println("3. 搜索图书      4. 借阅图书");
        System.out.println("5. 归还图书      6. 删除图书");
        System.out.println("7. 统计信息      0. 退出");
    }

    private static void addBookFlow(Scanner scanner) {
        System.out.print("请输入书名：");
        String title = scanner.nextLine().trim();
        System.out.print("请输入作者：");
        String author = scanner.nextLine().trim();
        if (title.isEmpty() || author.isEmpty()) {
            System.out.println("书名和作者不能为空。");
            return;
        }
        String id = library.addBook(title, author);
        System.out.println("添加成功！图书编号：" + id);
    }

    private static void listAllFlow() {
        List<Book> all = library.listAll();
        if (all.isEmpty()) {
            System.out.println("暂无图书。");
            return;
        }
        System.out.println("---- 全部图书（共 " + all.size() + " 本）----");
        all.forEach(System.out::println);
    }

    private static void searchFlow(Scanner scanner) {
        System.out.print("请输入书名关键字：");
        String keyword = scanner.nextLine().trim();
        List<Book> result = library.searchByTitle(keyword);
        if (result.isEmpty()) {
            System.out.println("未找到匹配的图书。");
            return;
        }
        System.out.println("---- 找到 " + result.size() + " 本 ----");
        result.forEach(System.out::println);
    }

    private static void borrowFlow(Scanner scanner) {
        System.out.print("请输入图书编号：");
        String id = scanner.nextLine().trim();
        System.out.print("请输入借阅人：");
        String borrower = scanner.nextLine().trim();
        if (library.borrow(id, borrower)) {
            System.out.println("借阅成功。");
        } else {
            System.out.println("借阅失败：编号不存在或该书已被借出。");
        }
    }

    private static void returnFlow(Scanner scanner) {
        System.out.print("请输入图书编号：");
        String id = scanner.nextLine().trim();
        if (library.returnBook(id)) {
            System.out.println("归还成功。");
        } else {
            System.out.println("归还失败：编号不存在或该书未被借出。");
        }
    }

    private static void removeFlow(Scanner scanner) {
        System.out.print("请输入要删除的图书编号：");
        String id = scanner.nextLine().trim();
        if (library.remove(id)) {
            System.out.println("删除成功。");
        } else {
            System.out.println("删除失败：编号不存在。");
        }
    }

    private static void statsFlow() {
        System.out.println("图书总数：" + library.totalCount());
        System.out.println("已借出：" + library.borrowedCount());
        System.out.println("在馆：" + (library.totalCount() - library.borrowedCount()));
    }
}
