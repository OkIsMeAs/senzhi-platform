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

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.query.TaxonQuery;
import com.senzhi.module.kn.service.HomeService;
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
    private ApplicationContext mvcContext;

    /** 显示平台首页，推荐物种和公告等内容由页面另行请求。 */
    @GetMapping("/index")
    public String index() {
        return "home/index";
    }

    /** 一次返回推荐物种、最新收录、全员公告及已部署模块提供的公开内容。 */
    @GetMapping("/data")
    @ResponseBody
    public Result<Map<String, Object>> data() {
        return Result.ok(homeService.homeData());
    }

    /** 公开图鉴与后台共用 JSP。knPublic 决定页面调用 /home 下的只读接口，即使已登录也只看已发布物种。 */
    @GetMapping("/species")
    public String speciesView(Model model) {
        model.addAttribute("knPublic", Boolean.TRUE);
        return "kn/species";
    }

    /** 打开公开物种详情页，页面随后从公开接口读取物种信息。 */
    @GetMapping("/species/detailView")
    public String detailView(Model model) {
        model.addAttribute("knPublic", Boolean.TRUE);
        return "kn/speciesDetail";
    }

    /** 为公开图鉴提供分页数据，筛选范围限定为已发布且分类可见的物种。 */
    @GetMapping("/species/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> speciesPage(@ModelAttribute SpeciesQuery query) {
        return Result.ok(speciesService.pagePublished(query));
    }

    /** 按物种编号查询详情，要求物种已发布且所属分类分支可见。 */
    @GetMapping("/species/detail")
    @ResponseBody
    public Result<KnSpecies> speciesDetail(@RequestParam("id") Long id) {
        return Result.ok(speciesService.detailPublished(id));
    }

    /** 为已发布物种的详情页补充样本统计和公开观察记录。 */
    @GetMapping("/species/extras")
    @ResponseBody
    public Result<Map<String, Object>> speciesExtras(@RequestParam("id") Long id) {
        return Result.ok(homeService.speciesExtras(id));
    }

    /** 从物种详情进入图谱时，先校验物种可见性，再把该物种作为图谱的起始节点。 */
    @GetMapping("/knowledge/graph")
    public String graphView(@RequestParam(value = "speciesId", required = false) Long speciesId, Model model) {
        if (speciesId != null) {
            model.addAttribute("graphSpecies", speciesService.detailPublished(speciesId));
        }
        model.addAttribute("knPublicGraph", Boolean.TRUE);
        return "kn/knowledge";
    }

    /** 显示公开观察记录。传入观察编号时查单条，只传物种编号时查该物种的公开记录。 */
    @GetMapping("/observations/view")
    public String observationView(@RequestParam(value = "id", required = false) Long id,
                                  @RequestParam(value = "speciesId", required = false) Long speciesId, Model model) {
        if (id == null && speciesId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少观察记录或物种编号");
        }
        List<Map<String, Object>> rows = homeService.publicObservations(id, speciesId);
        model.addAttribute("observationAvailable", Boolean.valueOf(rows != null));
        model.addAttribute("observations", rows);
        return "kn/publicObservations";
    }

    /** 公开分类树按层加载，父节点编号为 0 时查询根节点。 */
    @GetMapping("/taxon/children")
    @ResponseBody
    public Result<List<KnTaxon>> children(@RequestParam(value = "parentId", defaultValue = "0") Long parentId) {
        return Result.ok(taxonService.children(parentId));
    }

    /** 为公开分类搜索提供平铺结果，范围限于启用且祖先可见的分类。 */
    @GetMapping("/taxon/list")
    @ResponseBody
    public Result<List<KnTaxon>> taxonList(@ModelAttribute TaxonQuery query) {
        return Result.ok(taxonService.listEnabled(query));
    }

    /** 为公开分类树的节点定位提供详情，其中包含用于展开祖先的 path。 */
    @GetMapping("/taxon/detail")
    @ResponseBody
    public Result<KnTaxon> taxonDetail(@RequestParam("id") Long id) {
        return Result.ok(taxonService.detailEnabled(id));
    }

    /** 返回从根节点到当前分类的完整路径，供公开详情页显示。 */
    @GetMapping("/taxon/ancestors")
    @ResponseBody
    public Result<List<KnTaxon>> taxonAncestors(@RequestParam("id") Long id) {
        // 先检查当前分类及其祖先是否启用，避免通过路径查询暴露停用分支。
        taxonService.detailEnabled(id);
        return Result.ok(taxonService.ancestors(id));
    }

    /** 为公开物种详情分页提供已发布且当前可见的知识关系。 */
    @GetMapping("/knowledge/relation/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> relations(@ModelAttribute RelationQuery query) {
        return Result.ok(knowledgeService.relationPagePublished(query));
    }

    /** 为公开图谱查询已发布的食物、生境、分类和生态关系。 */
    @GetMapping("/knowledge/graph/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> graphPage(@ModelAttribute RelationQuery query) {
        return Result.ok(knowledgeService.graphPage(query));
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
