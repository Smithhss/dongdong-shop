package com.cjc.service;

import com.cjc.vo.TbContentVo;

import java.util.List;
import java.util.Map;

public interface ContentService {

    Map<String, List<TbContentVo>> queryContentMap();
}
