package com.cjc.controller;

import com.cjc.result.Result;
import com.cjc.service.ContentService;
import com.cjc.vo.TbContentVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/content")
public class ContentController {

    @Autowired
    private ContentService contentService;

    @GetMapping("/queryContentMap")
    public Result queryContentMap(){
        Map<String, List<TbContentVo>> map =contentService.queryContentMap();

        return Result.success(map);
    }
}
