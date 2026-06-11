package com.orc.amztools;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentials;
import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentialsProvider;
import com.amazon.SellingPartnerAPIAA.LWAAuthorizationCredentials;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.orc.amztools.entity.AmzOrder;
// import com.amazon.spapi.documents.CryptoStreamFactory;
// import com.amazon.spapi.documents.HttpTransferClient;
// import com.amazon.spapi.documents.UploadHelper;
// import com.amazon.spapi.documents.UploadSpecification;
// import com.amazon.spapi.documents.impl.AESCryptoStreamFactory;
import com.orc.amztools.xml.AmzOrderMapper;
// import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import amz.sdk.client.ApiException;
import amz.sdk.client.solicitations.SolicitationsApi;
import io.swagger.client.model.CreateProductReviewAndSellerFeedbackSolicitationResponse;
import io.swagger.client.model.GetSolicitationActionsForOrderResponse;
import io.swagger.client.model.GetSolicitationActionsForOrderResponseLinks;
import io.swagger.client.model.LinkObject;

@Service
public class AmzService {
    @Autowired
    private Environment environment;
    @Autowired
    private AmzOrderMapper amzOrderMapper;
    
    private static final Logger log = LoggerFactory.getLogger(AmzService.class);
    
    private SolicitationsApi solicitationsApi=null;
    //private List<String> marketplaceIds = Arrays.asList(new String[]{"ATVPDKIKX0DER"});//"A2EUQ1WTGCTBG2"
    
    public void init() throws Exception{

        AWSAuthenticationCredentials awsAuthenticationCredentials=AWSAuthenticationCredentials.builder()
        .accessKeyId(environment.getProperty("accessKeyId"))
        .secretKey(environment.getProperty("secretKey"))
        .region(environment.getProperty("aws-region"))
        .build();

        AWSAuthenticationCredentialsProvider awsAuthenticationCredentialsProvider=AWSAuthenticationCredentialsProvider.builder()
        .roleArn(environment.getProperty("roleArn"))
        .roleSessionName(getRandomNonce())
        .build();

        LWAAuthorizationCredentials lwaAuthorizationCredentials = LWAAuthorizationCredentials.builder()
        .clientId(environment.getProperty("clientId"))
        .clientSecret(environment.getProperty("clientSecret"))
        .refreshToken(environment.getProperty("refreshToken"))
        // .withScopes(SCOPE_NOTIFICATIONS_API, SCOPE_MIGRATION_API)
        .endpoint("https://api.amazon.com/auth/o2/token")
        .build();

        solicitationsApi = new SolicitationsApi.Builder()
        .awsAuthenticationCredentials(awsAuthenticationCredentials)
        .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
        .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
        .endpoint(environment.getProperty("apiEndPoint"))
        .build();
    }
    public String getRandomNonce(){
        return UUID.randomUUID().toString().replace("-", "");
    }
    public String getRandomReportScheduleId(){
        return "report_"+UUID.randomUUID().toString().replace("-", "");
    }

    public void errorApiException(ApiException apiE){
        Map<String,List<String>> headers = apiE.getResponseHeaders();
        String body = apiE.getResponseBody();
        log.error("body={}",body);
        Iterator<String> iter = headers.keySet().iterator();
        StringBuffer sb = new StringBuffer();
        sb.append("headers:{\n");
        while(iter.hasNext()){
            String key = iter.next();
            List<String> values = headers.get(key);
            sb.append(key).append(":");
            for(int i=0;i<values.size();i++){
                String value = values.get(i);
                sb.append(value);
                if(i < (values.size() - 1)){
                    sb.append(",");
                }
            }
            sb.append("\n");
        }
        log.error(sb.toString());
        log.error("}\n");
    }


    public org.threeten.bp.OffsetDateTime getDateOffsetBefore(int minDay){
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, minDay);
        Date curDate = calendar.getTime();
        Instant instant = curDate.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime LocalDate = instant.atZone(zoneId).toLocalDateTime();
        OffsetDateTime d1=LocalDate.atOffset(ZoneOffset.UTC);
        String curtimeStr = d1.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        //log.info("offSetDateTime={}",curtimeStr);
        return org.threeten.bp.OffsetDateTime.parse(curtimeStr);
    }
    public String getDateOffsetBeforeStr(int minDay){
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, minDay);
        Date curDate = calendar.getTime();
        Instant instant = curDate.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime LocalDate = instant.atZone(zoneId).toLocalDateTime();
        OffsetDateTime d1=LocalDate.atOffset(ZoneOffset.UTC);
        String curtimeStr = d1.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        return curtimeStr;
    }

    public List<AmzOrder> getReviewsOrdersAFN(){

        QueryWrapper<AmzOrder> wrapper = new QueryWrapper<AmzOrder>().eq("reqReviewFlag", 0).eq("fulfillmentChannel", "AFN");
        wrapper.eq("refuseFlag", 0).eq("orderStatus", "SHIPPED").eq("aws_region", environment.getProperty("aws-region"));
        String startTime = this.getDateOffsetBeforeStr(-10);
        String endTime = this.getDateOffsetBeforeStr(-3);
        //wrapper.apply("latestShipDate < DATE_FORMAT(DATE_SUB(str_to_date(latestShipDate, '%Y-%m-%dT%h:%i:%sZ'), INTERVAL 5 DAY),'%Y-%m-%dT%h:%i:%sZ')");
        wrapper.lt("latestShipDate", endTime); // <=
        wrapper.gt("latestShipDate", startTime);// >
        log.info("getReviewsOrdersAFN.sql={}",wrapper.getSqlSegment());
        return this.amzOrderMapper.selectList(wrapper);
    }
    public List<AmzOrder> getReviewsOrdersAFNTest(){

        QueryWrapper<AmzOrder> wrapper = new QueryWrapper<AmzOrder>().eq("reqReviewFlag", 0).eq("fulfillmentChannel", "AFN");
        wrapper.eq("refuseFlag", 0).eq("orderStatus", "SHIPPED").eq("aws_region", environment.getProperty("aws-region"));
        String startTime = this.getDateOffsetBeforeStr(-10);
        String endTime = this.getDateOffsetBeforeStr(-3);
        //wrapper.apply("latestShipDate < DATE_FORMAT(DATE_SUB(str_to_date(latestShipDate, '%Y-%m-%dT%h:%i:%sZ'), INTERVAL 5 DAY),'%Y-%m-%dT%h:%i:%sZ')");
        wrapper.lt("latestShipDate", endTime); // <=
        wrapper.gt("latestShipDate", startTime);// >
        wrapper.eq("amazonOrderId", "702-8116265-0951406");
        log.info("getReviewsOrdersAFN.sql={}",wrapper.getSqlSegment());
        return this.amzOrderMapper.selectList(wrapper);
    }

    public List<AmzOrder> getReviewsOrdersMFN(){

        QueryWrapper<AmzOrder> wrapper = new QueryWrapper<AmzOrder>().eq("reqReviewFlag", 0).eq("fulfillmentChannel", "MFN");
        wrapper.eq("refuseFlag", 0).eq("orderStatus", "SHIPPED").eq("aws_region", environment.getProperty("aws-region"));
        String startTime = this.getDateOffsetBeforeStr(-25);
        String endTime = this.getDateOffsetBeforeStr(-12);
        //wrapper.apply("latestShipDate < DATE_FORMAT(DATE_SUB(str_to_date(latestShipDate, '%Y-%m-%dT%h:%i:%sZ'), INTERVAL 5 DAY),'%Y-%m-%dT%h:%i:%sZ')");
        wrapper.lt("latestShipDate", endTime); // <=
        wrapper.gt("latestShipDate", startTime);// >
        log.info("getReviewsOrdersMFN.sql={}",wrapper.getSqlSegment());
        return this.amzOrderMapper.selectList(wrapper);
    }
    public List<AmzOrder> getReviewsOrdersMFNTest(){

        QueryWrapper<AmzOrder> wrapper = new QueryWrapper<AmzOrder>().eq("reqReviewFlag", 0).eq("fulfillmentChannel", "MFN");
        wrapper.eq("refuseFlag", 0).eq("orderStatus", "SHIPPED").eq("aws_region", environment.getProperty("aws-region"));
        String startTime = this.getDateOffsetBeforeStr(-22);
        String endTime = this.getDateOffsetBeforeStr(-12);
        //wrapper.apply("latestShipDate < DATE_FORMAT(DATE_SUB(str_to_date(latestShipDate, '%Y-%m-%dT%h:%i:%sZ'), INTERVAL 5 DAY),'%Y-%m-%dT%h:%i:%sZ')");
        wrapper.lt("latestShipDate", endTime); // <=
        wrapper.gt("latestShipDate", startTime);// >
        log.info("getReviewsOrdersMFN.sql={}",wrapper.getSqlSegment());
        return this.amzOrderMapper.selectList(wrapper);
    }
//每天晚上10点运行请求评论
    //"秒域 分域 时域 日域 月域 周域 年域"
    @Scheduled(cron = "0 0 22 * * ?")
    public void requestReviewTask(){
        List<AmzOrder> orderList = getReviewsOrdersAFN();
		orderList.addAll(getReviewsOrdersMFN());
		int totalCount=0,sucCount=0,skipCount=0;
		for(AmzOrder curOrder : orderList){
			String retVal = requestReview(curOrder.getAmazonOrderId(), curOrder.getMarketplaceId());
			if("OK".equals(retVal)){
				log.info("AmazonOrderId={} OK!",curOrder.getAmazonOrderId());
				sucCount++;
			}else{
				log.info("AmazonOrderId={} skip",curOrder.getAmazonOrderId());
				skipCount++;
			}
			totalCount++;

			try{
				Thread.sleep(1000);
			}catch(Exception e){
				e.printStackTrace();
			}
			//if(totalCount >= 10)break;
		}
		log.info("\nTask complete : totalCount={},sucCount={},skipCount={}", totalCount,sucCount,skipCount);
    }
    
    public String requestReview(String amazonOrderId,String marketplaceId){
        String ret = "";
        GetSolicitationActionsForOrderResponse getSolicitationResponse = null;
        CreateProductReviewAndSellerFeedbackSolicitationResponse createProductReviewResponse=null;
        try{
            List<String> marketplaceIds = Arrays.asList(new String[]{marketplaceId});
            getSolicitationResponse = solicitationsApi.getSolicitationActionsForOrder(amazonOrderId, marketplaceIds);
            log.info("amazonOrderId={},getSolicitationResponse={}",amazonOrderId,getSolicitationResponse.toString());
            GetSolicitationActionsForOrderResponseLinks links = getSolicitationResponse.getLinks();
            List<LinkObject>  acionList = links.getActions();
            boolean canSend = false;
            for(LinkObject curAction : acionList){
                if("productReviewAndSellerFeedback".equals(curAction.getName())){
                    canSend = true;
                    break;
                }
            }

            AmzOrder tmpAmzOrder = new AmzOrder();
            tmpAmzOrder.setReqReviewTime(LocalDateTime.now(ZoneId.of("UTC")));
            if(canSend){
                createProductReviewResponse = solicitationsApi.createProductReviewAndSellerFeedbackSolicitation(amazonOrderId, marketplaceIds);
                log.info("amazonOrderId={},createProductReviewResponse={}",amazonOrderId,createProductReviewResponse.toString());
                tmpAmzOrder.setReqReviewFlag(1);
                ret= "OK";
            }else{
                //log.info("amazonOrderId={}, not send", amazonOrderId);
                tmpAmzOrder.setReqReviewFlag(0);
                ret= "skip";
            }
            UpdateWrapper<AmzOrder> wrapper = new UpdateWrapper<AmzOrder>().eq("amazonOrderId", amazonOrderId);
            wrapper.setSql("reqReviewTimes=reqReviewTimes+1");
            amzOrderMapper.update(tmpAmzOrder, wrapper);
        }catch(Exception e){
            e.printStackTrace();
            return "ERROR";
        }
        
        return ret;
    }

}
