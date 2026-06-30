package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Book;
import com.example.demo.entity.BorrowRecord;
import com.example.demo.entity.User;
import com.example.demo.mapper.BorrowRecordMapper;
import com.example.demo.producer.BorrowProducer;
import com.example.demo.service.BookService;
import com.example.demo.service.BorrowRecordService;
import com.example.demo.service.UserService;
import com.example.demo.config.RedisUtil;
import javax.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BorrowRecordServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowRecordService {

    @Resource
    private BookService bookService;

    @Resource
    private UserService userService;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BorrowProducer borrowProducer;

    private static final String BORROW_LOCK_PREFIX = "borrow:lock:";

    @Override
    @Transactional
    public boolean borrowBook(Long userId, Long bookId, Integer borrowDays) {
        String lockKey = BORROW_LOCK_PREFIX + bookId;
        try {
            boolean lock = redisUtil.tryLock(lockKey, 3000L, 5000L);
            if (!lock) {
                return false;
            }

            Book book = bookService.getById(bookId);
            if (book == null || book.getStatus() != 1 || book.getAvailable() <= 0) {
                return false;
            }

            User user = userService.getById(userId);
            if (user == null || user.getStatus() != 1) {
                return false;
            }

            book.setAvailable(book.getAvailable() - 1);
            bookService.updateWithCache(book);

            BorrowRecord record = new BorrowRecord();
            record.setUserId(userId);
            record.setBookId(bookId);
            record.setBorrowDate(LocalDateTime.now());
            record.setDueDate(LocalDateTime.now().plusDays(borrowDays));
            record.setStatus(1);
            save(record);

            borrowProducer.sendBorrowMessage(record);

            return true;
        } finally {
            redisUtil.unlock(lockKey);
        }
    }

    @Override
    @Transactional
    public boolean returnBook(Long recordId) {
        BorrowRecord record = getById(recordId);
        if (record == null || record.getStatus() != 1) {
            return false;
        }

        Book book = bookService.getById(record.getBookId());
        if (book == null) {
            return false;
        }

        book.setAvailable(book.getAvailable() + 1);
        bookService.updateWithCache(book);

        record.setReturnDate(LocalDateTime.now());
        record.setStatus(2);

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(record.getDueDate())) {
            long daysLate = java.time.temporal.ChronoUnit.DAYS.between(record.getDueDate(), now);
            record.setFine(java.math.BigDecimal.valueOf(daysLate * 0.5));
            record.setStatus(3);
        }

        updateById(record);

        borrowProducer.sendReturnMessage(record);

        return true;
    }
}