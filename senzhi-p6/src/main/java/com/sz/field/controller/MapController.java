package com.sz.field.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sz.common.LoginUser;
import com.sz.common.Result;
import com.sz.common.SessionKeys;
import com.sz.field.entity.WorkArea;
import com.sz.field.service.WorkAreaService;

/**
 * 地图公共数据：作业区几何供移动端与其它模块只读复用。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/map")
public class MapController {

    @Autowired
    private WorkAreaService workAreaService;

    @GetMapping("/areaGeom")
    @ResponseBody
    public Result<WorkArea> areaGeom(@RequestParam("id") Long id, HttpSession session) {
        LoginUser viewer = session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        return Result.ok(workAreaService.detail(id, viewer));
    }
}
