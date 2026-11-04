package com.huace.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController  /*告诉 Spring 这个类是什么：这个类是一个处理 HTTP 请求的控制器。*/
@RequestMapping("/api") /*规定这个控制器下所有接口的统一路径前缀*/
public class HealthController {

    @GetMapping("/health") /*规定这个方法处理 GET 请求，路径是 /health.
    @RequestMapping("/api")和 @GetMapping("/health") 告诉 Spring 请求应该怎么找到它。两者组合形成接口地址：/api/health  */
    public Map<String, String> health() {
    /*定义一个公开方法，返回一个 Map。Map 可以理解为键值对集合,比如 status  → UP,service → huace*/
        return Map.of(
                "status", "UP",
                "service", "huace"
        );/*创建并返回这个键值对集合。Spring MVC 会将返回的 Map 自动转换成 JSON 格式，发送给浏览器。*/
    }
}