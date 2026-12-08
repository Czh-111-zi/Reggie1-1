package com.shiguang.takeout.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusTestController {

    // 1. 强行返回 400 错误
    @GetMapping("/test/400")
    public ResponseEntity<String> test400() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("400 错误：请求参数有问题！");
    }

    // 2. 强行返回 404 错误
    @GetMapping("/test/404")
    public ResponseEntity<String> test404() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("404 错误：你要找的接口不存在！");
    }

    // 3. 强行返回 500 错误
    @GetMapping("/test/500")
    public ResponseEntity<String> test500() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("500 错误：服务器内部崩溃了！");
    }
}