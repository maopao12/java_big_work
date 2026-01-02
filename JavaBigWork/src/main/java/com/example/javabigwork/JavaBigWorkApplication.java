package com.example.javabigwork;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import java.awt.*;
import java.net.URI;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class JavaBigWorkApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaBigWorkApplication.class, args);
    }


    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {

        String url = "http://localhost:8080/login/login.html";

        System.out.println("====== 项目启动成功，正在尝试自动打开浏览器 ======");
        System.out.println("访问地址: " + url);

        try {

            String osName = System.getProperty("os.name", "");

            if (osName.startsWith("Windows")) {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            }

            else if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
            else {
                System.out.println("当前系统不支持自动打开浏览器，请手动复制上面的地址访问。");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("自动打开浏览器失败，请手动访问: " + url);
        }
    }
}