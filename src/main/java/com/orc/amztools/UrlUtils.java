package com.orc.amztools;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yvioo
 */
public class UrlUtils {

    /**
     * 获取请求地址中的某个参数
     * @param url
     * @param name
     * @return
     */
    public static String getParam(String url, String name) {
        return urlSplit(url).get(name);
    }

    /**
     * 去掉url中的路径，留下请求参数部分
     * @param url url地址
     * @return url请求参数部分
     */
    private static String truncateUrlPage(String url) {
        String strAllParam = null;
        url = url.trim();
        if(url!=null && url.indexOf("?") > 0){
            strAllParam = url.substring(url.indexOf("?") + 1, url.length());
        }
        return strAllParam;
    }

    /**
     * 将参数存入map集合
     * @param url  url地址
     * @return url请求参数部分存入map集合
     */
    public static Map<String, String> urlSplit(String url) {
        Map<String, String> mapRequest = new HashMap<String, String>();
        String[] arrSplit = null;
        String strUrlParam = truncateUrlPage(url);
        if (strUrlParam == null) {
            return mapRequest;
        }
        arrSplit = strUrlParam.split("[&]");
        for (String strSplit : arrSplit) {
            String[] arrSplitEqual = new String[2];
            int index = strSplit.indexOf("=");
            //解析出键值
            if (index > 0) {
                arrSplitEqual[0] = strSplit.substring(0, index);
                arrSplitEqual[1] = strSplit.substring(index+1, strSplit.length());
                mapRequest.put(arrSplitEqual[0], arrSplitEqual[1]);
            }
        }
        return mapRequest;
    }

}