package com.example.demo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Book;
import com.example.demo.mapper.BookMapper;
import com.example.demo.service.BookService;
import com.example.demo.config.RedisUtil;
import javax.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Resource
    private RedisUtil redisUtil;

    private static final String BOOK_CACHE_PREFIX = "book:";

    @Override
    public Book getByIdWithCache(Long id) {
        String key = BOOK_CACHE_PREFIX + id;
        Book book = (Book) redisUtil.get(key);
        if (book != null) {
            return book;
        }
        book = getById(id);
        if (book != null) {
            redisUtil.set(key, book, 3600L);
        }
        return book;
    }

    @Override
    public boolean updateWithCache(Book book) {
        boolean result = updateById(book);
        if (result) {
            String key = BOOK_CACHE_PREFIX + book.getId();
            redisUtil.delete(key);
        }
        return result;
    }

    @Override
    public boolean removeWithCache(Long id) {
        boolean result = removeById(id);
        if (result) {
            String key = BOOK_CACHE_PREFIX + id;
            redisUtil.delete(key);
        }
        return result;
    }
}