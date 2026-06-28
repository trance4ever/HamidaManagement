package com.qsl.controller;

import com.qsl.common.Result;
import com.qsl.dto.Address;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ResponseController {

    @RequestMapping("/hello")
    public Result<String> hello() {
        System.out.println("hello world!");
        return Result.success("Hello world");
    }

    @RequestMapping("/getAddr")
    public Result<Address> getAddr() {
        Address address = new Address("beijing", "beijing");
        return Result.success(address);
    }

    @RequestMapping("/getList")
    public Result<List<String>> getList() {
        List<String> city = new ArrayList<>();
        city.add("beijing");
        city.add("shanghai");
        city.add("jinan");
        return Result.success(city);
    }
}
