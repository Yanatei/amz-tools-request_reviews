package com.orc.amztools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.annotation.PostConstruct;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.orc.amztools.entity.AmzOrder;
import com.orc.amztools.entity.AmzReportUnShipMFN;
import com.orc.amztools.entity.ShipmentRequestEntity;
import com.orc.amztools.xml.AmzOrderMapper;
import com.orc.amztools.xml.AmzReportUnShipMFNMapper;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan(value={"com.orc.amztools.xml"})
@EnableScheduling
public class YunexpressApplication implements ApplicationRunner{

	@Autowired
	AmzService amzService;
	@Autowired
	private ReportUnShipMFNService reportUnShipMFNService;

	private static final Logger log = LoggerFactory.getLogger(YunexpressApplication.class);

	@PostConstruct
	public void init() throws Exception{
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		amzService.init();
	}

	public static void main(String[] args) {
		SpringApplication.run(YunexpressApplication.class, args);
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		
	}

	public void testRequestReviewService(ApplicationArguments args) throws Exception{
		List<AmzOrder> orderList = amzService.getReviewsOrdersAFNTest();
		//orderList.addAll(amzService.getReviewsOrdersMFNTest());
		int totalCount=0,sucCount=0,skipCount=0;
		for(AmzOrder curOrder : orderList){
			String retVal = amzService.requestReview(curOrder.getAmazonOrderId(), curOrder.getMarketplaceId());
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

	public void purchaseOrdersFromFile(ApplicationArguments args) throws Exception{
		reportUnShipMFNService.purchasOrdersFromReportFile();
		log.info("Success!!");
	}
}
