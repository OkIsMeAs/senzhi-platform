package com.senzhi.module.mobile.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.service.HomeService;
import com.senzhi.module.kn.service.SpeciesService;

/**
 * 移动端物种接口：列表、详情、首页聚合数据。
 * 浏览端一律走 published 口径，草稿与驳回条目不下发。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/api/kn")
public class MobileKnApiController {

    @Autowired
    private SpeciesService speciesService;

    @Autowired
    private HomeService homeService;

    /** 参数：keyword、category、pageNum、pageSize。 */
    @GetMapping("/species/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> page(@ModelAttribute SpeciesQuery query) {
        return Result.ok(speciesService.pagePublished(query));
    }

    @GetMapping("/species/detail")
    @ResponseBody
    public Result<KnSpecies> detail(@RequestParam("id") Long id) {
        return Result.ok(speciesService.detailPublished(id));
    }

    /** 首页聚合：推荐物种、最新收录、统计数，直接复用 PC 端 HomeService。 */
    @GetMapping("/home")
    @ResponseBody
    public Result<Map<String, Object>> home() {
        return Result.ok(homeService.homeData());
    }
}