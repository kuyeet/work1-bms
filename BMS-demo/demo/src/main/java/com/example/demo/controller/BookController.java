package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Book;
import com.example.demo.service.BookService;
import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping
    public Result save(@RequestBody Book book) {
        bookService.save(book);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Book book) {
        bookService.updateWithCache(book);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        bookService.removeWithCache(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getOne(@PathVariable Long id) {
        return Result.success(bookService.getByIdWithCache(id));
    }

    @GetMapping
    public Result getAll() {
        return Result.success(bookService.list());
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(defaultValue = "") String title,
                           @RequestParam(defaultValue = "") String author) {
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        if (!"".equals(title)) {
            queryWrapper.like(Book::getTitle, title);
        }
        if (!"".equals(author)) {
            queryWrapper.like(Book::getAuthor, author);
        }
        queryWrapper.eq(Book::getStatus, 1);
        return Result.success(bookService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}