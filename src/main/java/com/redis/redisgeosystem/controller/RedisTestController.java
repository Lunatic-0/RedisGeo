package com.redis.redisgeosystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedisTestController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/test")
    public String test() {

        redisTemplate.opsForValue()
                .set("hello", "redis");

        return redisTemplate.opsForValue()
                .get("hello");
    }
}