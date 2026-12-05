package com.nanyou.library;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 图书管理核心逻辑层
 * 负责增删查改、借还、以及数据的持久化（存到文件）。
 *
 * 设计思想：把"业务规则"和"界面"分开。
 * 这个类不管用户怎么输入，只管数据怎么变。
 */
public class Library {

    private final List<Book> books = new ArrayList<>();
    private final File dataFile;

    public Library(String dataFilePath) {
        this.dataFile = new File(dataFilePath);
        loadFromFile();
    }

    /** 新增图书，编号自动生成（B001、B002……） */
    public String addBook(String title, String author) {
        String id = String.format("B%03d", books.size() + 1);
        books.add(new Book(id, title, author));
        saveToFile();
        return id;
    }

    /** 按编号查找图书 */
    public Optional<Book> findById(String id) {
        return books.stream().filter(b -> b.getId().equalsIgnoreCase(id)).findFirst();
    }

    /** 按书名模糊查找 */
    public List<Book> searchByTitle(String keyword) {
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .toList();
    }

    /** 借阅图书，返回是否成功 */
    public boolean borrow(String id, String borrower) {
        Optional<Book> opt = findById(id);
        if (opt.isEmpty() || opt.get().isBorrowed()) {
            return false;
        }
        Book book = opt.get();
        book.setBorrowed(true);
        book.setBorrower(borrower);
        saveToFile();
        return true;
    }

    /** 归还图书 */
    public boolean returnBook(String id) {
        Optional<Book> opt = findById(id);
        if (opt.isEmpty() || !opt.get().isBorrowed()) {
            return false;
        }
        Book book = opt.get();
        book.setBorrowed(false);
        book.setBorrower("");
        saveToFile();
        return true;
    }

    /** 删除图书 */
    public boolean remove(String id) {
        boolean removed = books.removeIf(b -> b.getId().equalsIgnoreCase(id));
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    /** 列出全部图书 */
    public List<Book> listAll() {
        return new ArrayList<>(books);
    }

    /** 统计信息 */
    public int totalCount() { return books.size(); }
    public int borrowedCount() {
        return (int) books.stream().filter(Book::isBorrowed).count();
    }

    /** 保存所有数据到文件 */
    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(dataFile), StandardCharsets.UTF_8))) {
            for (Book book : books) {
                writer.println(book.toFileLine());
            }
        } catch (IOException e) {
            System.err.println("保存失败：" + e.getMessage());
        }
    }

    /** 从文件加载数据；文件不存在则跳过 */
    private void loadFromFile() {
        if (!dataFile.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Book book = Book.fromFileLine(line);
                if (book != null) {
                    books.add(book);
                }
            }
        } catch (IOException e) {
            System.err.println("读取失败：" + e.getMessage());
        }
    }
}
