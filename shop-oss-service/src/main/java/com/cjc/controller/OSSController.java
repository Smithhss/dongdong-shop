package com.cjc.controller;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.cjc.result.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import static com.cjc.enums.AppConstantsEnum.FILE_UPLOAD_FAILED;

@RestController
@RequestMapping("oss")
public class OSSController {

    /**
     * 文件上传接口
     * @param fileName
     * @return
     */
    @PostMapping("/uploadFile")
    public Result uploadFile(@RequestParam("fileName") MultipartFile fileName) {
        // Endpoint以华东1（杭州）为例，填写为https://oss-cn-hangzhou.aliyuncs.com，其它Region请按实际情况填写。
        String endpoint = "https://oss-cn-hangzhou.aliyuncs.com";
        String bucketName = "syq-shop";
        // 创建OSSClient实例。
        // TODO: 从配置文件或环境变量读取 AccessKey
        String accessKeyId = System.getenv("OSS_ACCESS_KEY_ID");
        String accessKeySecret = System.getenv("OSS_ACCESS_KEY_SECRET");
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {

            // 路径， 日期   2026/05/23
            String path = new SimpleDateFormat("yyyy/MM/dd").format(new Date());

            // 文件名   adljf.lksdf.jpg
            String originalFilename = fileName.getOriginalFilename();
            int index = originalFilename.lastIndexOf(".");
            // 获取文件后缀
            String suffix = originalFilename.substring(index);
            // 上传文件
            String objectName = path+"/"+System.currentTimeMillis()+ suffix;;

            ossClient.putObject(bucketName, objectName, fileName.getInputStream());
            // https://syq-shop.oss-cn-hangzhou.aliyuncs.com/exampledir/exampleobject.txt
            String url = "https://syq-shop.oss-cn-hangzhou.aliyuncs.com/"+objectName;
            return Result.success(url);
        } catch (Exception oe) {
            oe.printStackTrace();
            return Result.error(FILE_UPLOAD_FAILED);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 删除接口
     * @param map
     * @return
     */
    @PostMapping("/deleteFile")
    public Result deleteFile(@RequestBody Map<String,String> map) {

        // 文件地址 https://syq-shop.oss-cn-hangzhou.aliyuncs.com/2026/05/23/1779500335026.png
        String url = map.get("url");
        // Endpoint以华东1（杭州）为例，填写为https://oss-cn-hangzhou.aliyuncs.com，其它Region请按实际情况填写。
        String endpoint = "https://oss-cn-hangzhou.aliyuncs.com";
        String bucketName = "syq-shop";
        // 创建OSSClient实例。
        // TODO: 从配置文件或环境变量读取 AccessKey
        String accessKeyId = System.getenv("OSS_ACCESS_KEY_ID");
        String accessKeySecret = System.getenv("OSS_ACCESS_KEY_SECRET");
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {

            int i = url.indexOf("com/");
            String substring = url.substring(i + 4);
            // 5. 删除文件
            ossClient.deleteObject(bucketName, substring);
            return Result.success();
        } catch (Exception oe) {
            oe.printStackTrace();
            return Result.error(FILE_UPLOAD_FAILED);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

}
