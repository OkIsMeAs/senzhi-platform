package com.senzhi.module.wk.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.senzhi.common.LoginUser;
import com.senzhi.common.SessionKeys;

/**
 * 原生 Servlet + JDBC 练习页：观察记录查询与新增。
 * 作为课程知识点演示存在，不进入主链路：不用 MyBatis、不走 Spring MVC，直接用 PreparedStatement，
 * 并用 try-with-resources 保证 Connection、PreparedStatement、ResultSet 一定释放。
 * 数据源仍取自 Spring 容器，避免另建连接池。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
@WebServlet(name = "obsJdbcDemoServlet", urlPatterns = "/obs/jdbcDemo")
public class ObsJdbcDemoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int MAX_ROWS = 50;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!loggedIn(request, response)) {
            return;
        }
        String keyword = param(request, "keyword");
        String message = param(request, "msg");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">");
        out.println("<title>观察记录 JDBC 练习页 - 森知平台</title>");
        out.println("<link rel=\"stylesheet\" href=\"" + request.getContextPath()
                + "/static/css/senzhi.css\"></head><body class=\"sz-body\">");
        out.println("<div class=\"sz-main\" style=\"margin-left:0\">");
        out.println("<div class=\"sz-panel\"><h3>原生 Servlet + JDBC 练习页（观察记录）</h3>");
        out.println("<p class=\"sz-tip\">本页面由 ObsJdbcDemoServlet 直接渲染，使用 PreparedStatement 与 "
                + "try-with-resources，不经过 MyBatis 与 Spring MVC。</p>");
        if (message.length() > 0) {
            out.println("<p style=\"color:#2E7D32\">" + escape(message) + "</p>");
        }
        out.println("<form method=\"get\" action=\"" + request.getContextPath() + "/obs/jdbcDemo\">");
        out.println("<input type=\"text\" name=\"keyword\" class=\"layui-input sz-input\" placeholder=\"观察编号或物种名\" value=\""
                + escape(keyword) + "\"> ");
        out.println("<button type=\"submit\" class=\"layui-btn sz-btn-primary\">查询</button>");
        out.println("</form><table class=\"layui-table\" style=\"margin-top:12px\">");
        out.println("<thead><tr><th>编号</th><th>物种</th><th>观察时间</th><th>经度</th><th>纬度</th>"
                + "<th>数量</th><th>来源</th><th>状态</th></tr></thead><tbody>");
        query(out, keyword);
        out.println("</tbody></table></div>");

        out.println("<div class=\"sz-panel\" style=\"margin-top:16px\"><h3>新增观察记录</h3>");
        out.println("<form method=\"post\" action=\"" + request.getContextPath() + "/obs/jdbcDemo\">");
        out.println("<p>观察编号 <input type=\"text\" name=\"obsNo\" class=\"layui-input sz-input\" required></p>");
        out.println("<p>物种名称 <input type=\"text\" name=\"speciesName\" class=\"layui-input sz-input\"></p>");
        out.println("<p>经度 <input type=\"text\" name=\"longitude\" class=\"layui-input sz-input\" required> "
                + "纬度 <input type=\"text\" name=\"latitude\" class=\"layui-input sz-input\" required></p>");
        out.println("<p>数量 <input type=\"number\" name=\"quantity\" class=\"layui-input sz-input\" value=\"1\"></p>");
        out.println("<p>备注 <input type=\"text\" name=\"remark\" class=\"layui-input sz-input\"></p>");
        out.println("<button type=\"submit\" class=\"layui-btn sz-btn-primary\">保存</button>");
        out.println("</form></div></div></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!loggedIn(request, response)) {
            return;
        }
        LoginUser loginUser = (LoginUser) request.getSession().getAttribute(SessionKeys.LOGIN_USER);
        String message;
        try {
            insert(request, loginUser.getId());
            message = "新增成功";
        } catch (Exception e) {
            message = "新增失败：" + e.getMessage();
        }
        response.sendRedirect(request.getContextPath() + "/obs/jdbcDemo?msg="
                + java.net.URLEncoder.encode(message, "UTF-8"));
    }

    private boolean loggedIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/sys/auth/login");
            return false;
        }
        return true;
    }

    private DataSource dataSource() {
        WebApplicationContext context = WebApplicationContextUtils.getWebApplicationContext(getServletContext());
        if (context == null) {
            throw new IllegalStateException("Spring 容器未初始化");
        }
        return context.getBean(DataSource.class);
    }

    private void query(PrintWriter out, String keyword) {
        String sql = "SELECT obs_no, species_name, observe_time, longitude, latitude, quantity, "
                + "source_type, status FROM obs_observation WHERE is_deleted = 0 "
                + "AND (obs_no LIKE ? OR species_name LIKE ?) ORDER BY observe_time DESC LIMIT " + MAX_ROWS;
        try (Connection conn = dataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                while (rs.next()) {
                    out.println("<tr><td>" + escape(rs.getString("obs_no")) + "</td>"
                            + "<td>" + escape(rs.getString("species_name")) + "</td>"
                            + "<td>" + escape(format.format(rs.getTimestamp("observe_time"))) + "</td>"
                            + "<td>" + rs.getBigDecimal("longitude") + "</td>"
                            + "<td>" + rs.getBigDecimal("latitude") + "</td>"
                            + "<td>" + rs.getInt("quantity") + "</td>"
                            + "<td>" + escape(rs.getString("source_type")) + "</td>"
                            + "<td>" + escape(rs.getString("status")) + "</td></tr>");
                }
            }
        } catch (SQLException e) {
            out.println("<tr><td colspan=\"8\">查询失败：" + escape(e.getMessage()) + "</td></tr>");
        }
    }

    private void insert(HttpServletRequest request, Long operatorId) throws SQLException {
        String sql = "INSERT INTO obs_observation (obs_no, observer_id, observe_time, longitude, latitude, "
                + "coord_system, species_name, quantity, remark, source_type, media_count, identify_status, "
                + "is_public, status, create_by) VALUES (?, ?, ?, ?, ?, 'WGS84', ?, ?, ?, 'FIELD', 0, "
                + "'PENDING', 0, 'DRAFT', ?)";
        try (Connection conn = dataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param(request, "obsNo"));
            ps.setLong(2, operatorId == null ? 0L : operatorId.longValue());
            ps.setTimestamp(3, new Timestamp(new Date().getTime()));
            ps.setBigDecimal(4, new java.math.BigDecimal(param(request, "longitude")));
            ps.setBigDecimal(5, new java.math.BigDecimal(param(request, "latitude")));
            ps.setString(6, param(request, "speciesName"));
            ps.setInt(7, parseInt(param(request, "quantity"), 1));
            ps.setString(8, param(request, "remark"));
            ps.setLong(9, operatorId == null ? 0L : operatorId.longValue());
            ps.executeUpdate();
        }
    }

    private int parseInt(String text, int fallback) {
        try {
            return Integer.parseInt(text);
        } catch (Exception e) {
            return fallback;
        }
    }

    private String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
