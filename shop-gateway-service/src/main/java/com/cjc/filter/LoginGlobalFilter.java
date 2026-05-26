package com.cjc.filter;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.cjc.enums.AppConstantsEnum;
import com.cjc.result.Result;
import com.cjc.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

/**
 * 全局过滤器
 */
@Component
@Order(-1)
public class LoginGlobalFilter implements GlobalFilter {

    /**
     * 1. 获取请求的路径
     * 2. 判读请求的路径是否是登陆请求，如果是登陆请求，直接放行。如果不是登陆登陆请求，获取请求头中的token
     * 3. 判断token是否为空，如果为空，返回错误信息。如果不为空，解析token。
     * 4. 解析成功，则代表登录了，直接放行，反之，没登录，返回未登录信息。
     *
     *
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        AntPathMatcher antPathMatcher = new AntPathMatcher();

        // 药房行的路径
        String[] arr = {"/sso/**","/oss/**","/pay/**","/seller/sellerRegister"};

        // 1. 获取请求路径，判断是否是登陆请求。
        ServerHttpRequest request = exchange.getRequest();
        String uri = request.getURI().getPath(); // /login/adminLogin

        // 循环  判断是否是登陆操作
        for (String s : arr) {
            if(antPathMatcher.match(s, uri)){
                return chain.filter(exchange);
            }
        }

        // 不是登陆登陆请求， 获取请求头的token，解析。
        String jwtToken = request.getHeaders().getFirst("token");
        if(StringUtils.isEmpty(jwtToken)){
            // token无效
            return getVoidMono(exchange);
        }

        try {
            // 解析成功，token没有过期，之前 登陆过。直接放行。
            JwtUtil.parseJwt(jwtToken);
        } catch (Exception e) {
            // 解析不成功。token无效，反馈token无效信息
            return getVoidMono(exchange);
        }
        // 放行
        return chain.filter(exchange);
    }

    private Mono<Void> getVoidMono(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        //设置响应码,我要自己处理
        response.setStatusCode(HttpStatus.OK);
        //设置响应头编码
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        //设置响应内容
        Result result = Result.error(AppConstantsEnum.AUTHENTICATION_EXPIRED);  // -1006
        //不输出为null的字段
        byte[] bytes = JSONObject.toJSONBytes(result, SerializerFeature.WriteMapNullValue);
        DataBuffer wrap = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(wrap));
    }
}
