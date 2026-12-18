package com.senzhi.module.kn.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.pojo.KnGraphData;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.query.TaxonQuery;
import com.senzhi.module.kn.service.HomeService;
import com.senzhi.module.kn.service.KnowledgeGraphService;
import com.senzhi.module.kn.service.KnowledgeService;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.kn.service.TaxonService;
import com.senzhi.module.kn.util.KnRoleUtil;

/**
 * 平台首页：不要求登录，只读展示推荐物种、最新物种与公告。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/home")
public class HomeController {

    @Autowired
    private HomeService homeService;

    @Autowired
    private SpeciesService speciesService;

    @Autowired
    private TaxonService taxonService;

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private KnowledgeGraphService knowledgeGraphService;

    @Autowired
    private ApplicationContext mvcContext;

    @GetMapping({"", "/index"})
    public String index() {
        return "home/index";
    }

    @GetMapping("/data")
    @ResponseBody
    public Result<Map<String, Object>> data() {
        return Result.ok(homeService.homeData());
    }

    @GetMapping("/recommend")
    @ResponseBody
    public Result<List<KnSpecies>> recommend() {
        return Result.ok(speciesService.listRecommend(KnConstants.HOME_RECOMMEND_LIMIT));
    }

    @GetMapping("/species")
    public String speciesView(Model model) {
        model.addAttribute("knPublic", Boolean.TRUE);
        return "kn/species";
    }

    @GetMapping("/species/detailView")
    public String detailView(Model model) {
        model.addAttribute("knPublic", Boolean.TRUE);
        return "kn/speciesDetail";
    }

    @GetMapping("/species/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> speciesPage(@ModelAttribute SpeciesQuery query) {
        return Result.ok(speciesService.pagePublished(query));
    }

    @GetMapping("/species/detail")
    @ResponseBody
    public Result<KnSpecies> speciesDetail(@RequestParam("id") Long id) {
        return Result.ok(speciesService.detailPublished(id));
    }

    @GetMapping("/taxon/children")
    @ResponseBody
    public Result<List<KnTaxon>> children(@RequestParam(value = "parentId", defaultValue = "0") Long parentId) {
        return Result.ok(taxonService.children(parentId));
    }

    @GetMapping("/taxon/list")
    @ResponseBody
    public Result<List<KnTaxon>> taxonList(@ModelAttribute TaxonQuery query) {
        return Result.ok(taxonService.listEnabled(query));
    }

    @GetMapping("/taxon/detail")
    @ResponseBody
    public Result<KnTaxon> taxonDetail(@RequestParam("id") Long id) {
        return Result.ok(taxonService.detailEnabled(id));
    }

    @GetMapping("/taxon/ancestors")
    @ResponseBody
    public Result<List<KnTaxon>> taxonAncestors(@RequestParam("id") Long id) {
        taxonService.detailEnabled(id);
        return Result.ok(taxonService.ancestors(id));
    }

    @GetMapping("/knowledge/relation/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> relations(@ModelAttribute RelationQuery query) {
        return Result.ok(knowledgeService.relationPagePublished(query));
    }

    /** 移动端图谱页：从 Neo4j 查询已发布知识关系，游客可访问。 */
    @GetMapping("/knowledge/graph")
    @ResponseBody
    public Result<KnGraphData> graph(@RequestParam(value = "relationType", required = false) String relationType,
                                     @RequestParam(value = "nodeType", required = false) String nodeType,
                                     @RequestParam(value = "nodeId", required = false) Long nodeId,
                                     @RequestParam(value = "limit", defaultValue = "100") int limit) {
        return Result.ok(knowledgeGraphService.graphView(relationType, nodeType, nodeId, limit));
    }

    /**
     * 移动端静态页取登录态与维护权限：游客也能调用，不抛未登录异常。
     * 前端据此决定写操作入口是否禁用，权限仍由服务端拦截器最终判定。
     */
    @GetMapping("/role")
    @ResponseBody
    public Result<Map<String, Object>> role(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("login", Boolean.valueOf(loginUser != null));
        data.put("canManage", Boolean.valueOf(KnRoleUtil.canManage(loginUser)));
        if (loginUser != null) {
            data.put("featured", hasReadEndpoint("/cm/post/featuredList"));
            data.put("posts", hasReadEndpoint("/cm/post/page"));
            data.put("questions", hasReadEndpoint("/ex/question/public"));
            data.put("samples", hasReadEndpoint("/sm/sample/statistics"));
            data.put("observations", hasReadEndpoint("/obs/observation/page"));
        }
        return Result.ok(data);
    }

    /** 账号已登录且对应模块已部署时，页面才请求对方公开或可见的数据接口。 */
    private boolean hasReadEndpoint(String path) {
        return mvcContext.getBeansOfType(RequestMappingHandlerMapping.class).values().stream()
                .flatMap(mapping -> mapping.getHandlerMethods().keySet().stream())
                .anyMatch(mapping -> mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET)
                        && mapping.getPatternsCondition().getPatterns().contains(path));
    }
}
