package com.example.springboot.controller;

import com.alibaba.fastjson.JSONObject;
import com.example.springboot.service.Save;
import com.example.springboot.service.User;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@CrossOrigin
public class UserController {
    @Autowired(required = false)
    private User user;

    @ApiOperation("登陆")
    @PostMapping("/api/accounts")
    public String login(HttpServletRequest request) throws IOException {
        JSONObject jr = JSONObject.parseObject(request.getReader().readLine());
        System.out.println(jr.getString("account"));
        System.out.println(jr.getString("password"));
        String s = user.login(jr.getString("account"), jr.getString("password"));
        System.out.println(s);
        return s;
    }
}
