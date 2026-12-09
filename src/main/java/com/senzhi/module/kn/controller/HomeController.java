package com.senzhi.module.kn.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.Result;
import com.senzhi.module.kn.service.HomeService;

/**
 * 平台首页：不要求登录，只读展示推荐物种、最新物种与公告。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/home")
public class HomeController {

    @Autowired
    private HomeService homeService;

    @GetMapping({"", "/index"})
    public String index() {
        return "home/index";
    }

    @GetMapping("/data")
    @ResponseBody
    public Result<Map<String, Object>> data() {
        return Result.ok(homeService.homeData());
    }
}
