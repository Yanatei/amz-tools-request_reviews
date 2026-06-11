package com.orc.amztools;

import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class YunexpressService {
    @Autowired
    private RestTemplate rTemplate;
    @Autowired
    private Environment environment;
    private static final Logger log = LoggerFactory.getLogger(YunexpressService.class);

    public String getTrackingNumber(String customerOrderNumber){
        String infAddr = "/api/Waybill/GetTrackingNumber";
        String ret = "";
        String code="",message="";
        try{
            Map<String,String> uriVariables = new HashMap<String,String>();
            uriVariables.put("CustomerOrderNumber",customerOrderNumber);
            JSONObject jsonObject = queryService(infAddr,uriVariables);
            code = jsonObject.getString("Code");
            message = jsonObject.getString("Message");
            if(!"0000".equals(code)){
                log.error("GetTrackingNumber error,code={},message={}", code, message);
                return ret;
            }
            JSONArray items = jsonObject.getJSONArray("Items");
            JSONObject item = items.getJSONObject(0);
            ret =  item.getString("WayBillNumber");
        }catch(Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
        }
        
        return ret;
    }

    private JSONObject queryService(String infAddr,Map<String,String> param){
        String baseAddr = environment.getProperty("yunexpress.addr");
        String url = baseAddr+infAddr;
        ResponseEntity<String> responseEntity = null;
        HttpHeaders header = null;
        HttpEntity<String> httpEntity = null;
        JSONObject ret = new JSONObject();
        ret.put("code", "-1");
        ret.put("code", "undefine error");

        try{
            header = getHttpHeader();
            httpEntity = new HttpEntity<String>(null,header);
            String urlParam = createURLParam(param);
            String uri = url+urlParam;
            responseEntity = rTemplate.exchange(uri, HttpMethod.GET,httpEntity,String.class);
            if(!responseEntity.getStatusCode().is2xxSuccessful()){
                log.error("GET {} error:{}", uri,responseEntity.getStatusCode().toString());
                return ret;
            }
            ret = JSONObject.parseObject(responseEntity.getBody());
            return ret;
        }catch(Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
        }
        
        return ret;
    }

    private HttpHeaders getHttpHeader() throws Exception{
        HttpHeaders headers = new HttpHeaders();
        String custCode = environment.getProperty("yunexpress.cust-code");
        String apiSecret = environment.getProperty("yunexpress.ApiSecret");

        String authorization = custCode+"&"+apiSecret;
        authorization = "Basic "+Base64.getEncoder().encodeToString(authorization.getBytes("UTF-8"));
        headers.add("Accept", "application/json");
        headers.add("Authorization",authorization);
        return headers;
    }

    private String createURLParam(Map<String,String> inParaMap){
        StringBuffer sb = new StringBuffer("?");
        Iterator<String> iter = inParaMap.keySet().iterator();
        while(iter.hasNext()){
            String key = iter.next();
            sb.append(key).append("=").append(inParaMap.get(key)).append("&");
        }
        int lastIndex = sb.lastIndexOf("&");
        int sbLength = sb.length();
        if(lastIndex == sbLength-1){
            sb.delete(sbLength-1, sbLength);
        }
        return sb.toString();
    }

    public void showAuthorization() throws Exception{
        String custCode = environment.getProperty("yunexpress.cust-code");
        String apiSecret = environment.getProperty("yunexpress.ApiSecret");

        String authorization = custCode+"&"+apiSecret;
        authorization = "Basic "+Base64.getEncoder().encodeToString(authorization.getBytes("UTF-8"));
        System.out.println(authorization);
    }
}


