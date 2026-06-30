package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.BorrowRecord;
import com.example.demo.service.BorrowRecordService;
import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/borrow")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @PostMapping
    public Result borrow(@RequestParam Long userId, @RequestParam Long bookId,
                         @RequestParam(defaultValue = "30") Integer borrowDays) {
        boolean success = borrowRecordService.borrowBook(userId, bookId, borrowDays);
        if (success) {
            return Result.success();
        }
        return Result.fail(400, "借阅失败，库存不足或用户状态异常");
    }

    @PutMapping("/return/{recordId}")
    public Result returnBook(@PathVariable Long recordId) {
        boolean success = borrowRecordService.returnBook(recordId);
        if (success) {
            return Result.success();
        }
        return Result.fail(400, "归还失败，记录不存在或状态异常");
    }

    @GetMapping("/{id}")
    public Result getOne(@PathVariable Long id) {
        return Result.success(borrowRecordService.getById(id));
    }

    @GetMapping
    public Result getAll() {
        return Result.success(borrowRecordService.list());
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(required = false) Long userId,
                           @RequestParam(required = false) Long bookId,
                           @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq(BorrowRecord::getUserId, userId);
        }
        if (bookId != null) {
            queryWrapper.eq(BorrowRecord::getBookId, bookId);
        }
        if (status != null) {
            queryWrapper.eq(BorrowRecord::getStatus, status);
        }
        return Result.success(borrowRecordService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    @GetMapping("/user/{userId}")
    public Result getUserBorrowRecords(@PathVariable Long userId) {
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getUserId, userId);
        return Result.success(borrowRecordService.list(queryWrapper));
    }
}