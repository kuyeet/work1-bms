package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.BorrowRecord;

public interface BorrowRecordService extends IService<BorrowRecord> {
    boolean borrowBook(Long userId, Long bookId, Integer borrowDays);
    boolean returnBook(Long recordId);
}