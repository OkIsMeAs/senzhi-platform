package com.sz.verify;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * ★ 验证专用：嵌入式 Tomcat 9 启动器（仅本地页面验证，不随模块合并）。
 * 用法：mvn compile 后运行本类，浏览器访问 http://localhost:18080/login
 */
public final class TomcatStarter {

    private TomcatStarter() {
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 18080;
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Context ctx = tomcat.addWebapp("", webappDir);

        // 开发模式：classes 直接指向 target/classes，改代码后重编译即可
        StandardRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println("======================================================");
        System.out.println("  森知 P6 验证服务已启动：http://localhost:" + port + "/login");
        System.out.println("  演示账号：admin（管理员）/ worker（野外队员·单位1）/ user（普通用户·单位2）");
        System.out.println("======================================================");
        tomcat.getServer().await();
    }
}
