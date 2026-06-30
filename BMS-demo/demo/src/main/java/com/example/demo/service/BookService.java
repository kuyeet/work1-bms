package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Book;

public interface BookService extends IService<Book> {
    Book getByIdWithCache(Long id);
    boolean updateWithCache(Book book);
    boolean removeWithCache(Long id);
}