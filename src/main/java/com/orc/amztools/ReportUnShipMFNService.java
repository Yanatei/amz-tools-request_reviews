package com.orc.amztools;

import java.io.BufferedReader;
import java.io.CharArrayReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.orc.amztools.entity.AmzReportUnShipMFN;
import com.orc.amztools.entity.ShipmentRequestEntity;
import com.orc.amztools.xml.AmzReportUnShipMFNMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReportUnShipMFNService {
    @Autowired
	AmzService amzService;
    @Autowired
	private AmzReportUnShipMFNMapper reportUnShipMFNMapper;
    
    private static final Logger log = LoggerFactory.getLogger(ReportUnShipMFNService.class);
    private final String filepath = "./UnshipmentReportMFN";
    private HashMap<String,Integer> headMap = new HashMap<>();

    public String getReportFileName() throws Exception {
        File file = new File(filepath);
        String[] retFile = null;

        if(!file.exists()){
            file.mkdirs();
        }
        retFile = file.list(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                if (name.endsWith(".txt")) {
                    if(name.length() == 21) {
                        return true;
                    }
                }
                return false;
            }
        });

        if(retFile.length >= 1){
            return retFile[0];
        }else{
            return "";
        }
    }

    public StringBuffer readReport(String filename) throws Exception{
        StringBuffer buffer = new StringBuffer();
        FileInputStream input = new FileInputStream(new File(filepath,filename));
        buffer.append(new String(input.readAllBytes()));
        input.close();
        return buffer;
    }

    public void saveOrders(String filename,StringBuffer reportContent) throws Exception{
        BufferedReader reader = new BufferedReader(new CharArrayReader(reportContent.toString().toCharArray()));
        AmzReportUnShipMFN reportEntity = null;
        //UpdateWrapper<AmzReportUnShipMFN> updateWrapper = new UpdateWrapper<>();
        String line = null,headLine=null;
        int i=0;
        while((line = reader.readLine()) != null){
            if(i++ == 0) {
                headLine = line;
                continue;
            }
            reportEntity = lineText2AmzReportUnShipMFN(filename,line,headLine);
            reportUnShipMFNMapper.insert(reportEntity);
        }

    }

    private AmzReportUnShipMFN lineText2AmzReportUnShipMFN(String filename,String line,String headLine){
        AmzReportUnShipMFN reportEntity = new AmzReportUnShipMFN();
        String[] headValues = headLine.split("\t");
        String[] lineValues = line.split("\t",-1);
        log.info("headValues={},length={}",headValues,headValues.length);
        log.info("lineValues={},length={}",lineValues,lineValues.length);

        reportEntity.setFilename(filename);
        reportEntity.setOrder_id(lineValues[getHeadIndex(headValues,"order-id")]);
        reportEntity.setOrder_item_id(lineValues[getHeadIndex(headValues,"order-item-id")]);
        reportEntity.setPurchase_date(lineValues[getHeadIndex(headValues,"purchase-date")]);
        reportEntity.setPayments_date(lineValues[getHeadIndex(headValues,"payments-date")]);
        reportEntity.setReporting_date(lineValues[getHeadIndex(headValues,"reporting-date")]);
        reportEntity.setPromise_date(lineValues[getHeadIndex(headValues,"promise-date")]);
        reportEntity.setDays_past_promise(lineValues[getHeadIndex(headValues,"days-past-promise")]);
        reportEntity.setBuyer_email(lineValues[getHeadIndex(headValues,"buyer-email")]);
        reportEntity.setBuyer_name(lineValues[getHeadIndex(headValues,"buyer-name")]);
        reportEntity.setBuyer_phone_number(lineValues[getHeadIndex(headValues,"buyer-phone-number")]);
        reportEntity.setSku(lineValues[getHeadIndex(headValues,"sku")]);
        reportEntity.setProduct_name(lineValues[getHeadIndex(headValues,"product-name")]);
        reportEntity.setQuantity_purchased(lineValues[getHeadIndex(headValues,"quantity-purchased")]);
        reportEntity.setQuantity_shipped(lineValues[getHeadIndex(headValues,"quantity-shipped")]);
        reportEntity.setQuantity_to_ship(lineValues[getHeadIndex(headValues,"quantity-to_ship")]);
        reportEntity.setShip_service_level(lineValues[getHeadIndex(headValues,"ship-service-level")]);
        reportEntity.setRecipient_name(lineValues[getHeadIndex(headValues,"recipient-name")]);
        reportEntity.setShip_address_1(lineValues[getHeadIndex(headValues,"ship-address-1")]);
        reportEntity.setShip_address_2(lineValues[getHeadIndex(headValues,"ship-address-2")]);
        reportEntity.setShip_address_3(lineValues[getHeadIndex(headValues,"ship-address-3")]);
        reportEntity.setShip_city(lineValues[getHeadIndex(headValues,"ship-city")]);
        reportEntity.setShip_state(lineValues[getHeadIndex(headValues,"ship-state")]);
        reportEntity.setShip_postal_code(lineValues[getHeadIndex(headValues,"ship-postal-code")]);
        reportEntity.setShip_country(lineValues[getHeadIndex(headValues,"ship-country")]);
        reportEntity.setCustomized_url(lineValues[getHeadIndex(headValues,"customized-url")]);
        reportEntity.setCustomized_page(lineValues[getHeadIndex(headValues,"customized-page")]);
        reportEntity.setIs_business_order(lineValues[getHeadIndex(headValues,"is-business-order")]);
        reportEntity.setPurchase_order_number(lineValues[getHeadIndex(headValues,"purchase-order-number")]);
        reportEntity.setPrice_designation(lineValues[getHeadIndex(headValues,"price-designation")]);
        reportEntity.setState(0);

        return reportEntity;
    }

    private int getHeadIndex(String[] headValues,String name){
        int ret = 0;
        if(headMap.containsKey(name)){
            return headMap.get(name);
        }

        for(int i=0;i<headValues.length;i++){
            String temp = headValues[i];
            if(name.equals(temp)){
                ret = i;
                break;
            }
        }
        
        headMap.put(name, ret);
        return ret;
    }

    public void purchasOrdersFromReportFile() throws Exception{
        String filename = this.getReportFileName();
		if(filename == null || "".equals(filename)){
			log.info("report file not exists!!");
			return;
		}
		StringBuffer reportContent = this.readReport(filename);
		QueryWrapper<AmzReportUnShipMFN> queryWrapper = new QueryWrapper<>();
		QueryWrapper<AmzReportUnShipMFN> queryWrapper2 = new QueryWrapper<>();
		UpdateWrapper<AmzReportUnShipMFN> updateWrapper = new UpdateWrapper<>();
		
		queryWrapper.eq("filename", filename);
		int exists = reportUnShipMFNMapper.selectCount(queryWrapper);
		if(exists <= 0){
			this.saveOrders(filename,reportContent);
		}else{
			log.info("file={} exists, no need save orders!!",filename);
		}
		queryWrapper.clear();
		queryWrapper.select("order_id").eq("filename", filename).eq("state", 0);
		queryWrapper.groupBy("order_id");
		List<AmzReportUnShipMFN> listEntity = this.reportUnShipMFNMapper.selectList(queryWrapper);
		for(AmzReportUnShipMFN curEntity : listEntity){
			queryWrapper2.clear();
			queryWrapper2.select("order_item_id").eq("order_id", curEntity.getOrder_id());
			List<AmzReportUnShipMFN> itemList = reportUnShipMFNMapper.selectList(queryWrapper2);

			String[] tmpItems = new String[itemList.size()];
			for(int i=0;i<itemList.size();i++){
				AmzReportUnShipMFN curItemEntity = itemList.get(i);
				tmpItems[i] = curItemEntity.getOrder_item_id();
			}

			ShipmentRequestEntity sEntity = new ShipmentRequestEntity();
			sEntity.setAmzOrderId(curEntity.getOrder_id());
			sEntity.setAmzOrderItemIds(tmpItems);

			//amzService.shipmentRequest(sEntity);
            sEntity.setTrackingNumber("YTXXXXXXXXXX");
			updateWrapper.clear();
			updateWrapper.set("state", 1);
			updateWrapper.eq("order_id", curEntity.getOrder_id()).eq("filename", filename);
			reportUnShipMFNMapper.update(null, updateWrapper);

            String outfilename = "out_"+filename;
			this.writeOutFile(outfilename,reportContent,sEntity);
            this.moveBackFile(filename,outfilename);
		}
    }

    private void writeOutFile(String outfilename,StringBuffer reportContent, ShipmentRequestEntity sEntity) throws Exception{
        File file = new File(filepath, outfilename);
        FileOutputStream output = null;
        BufferedReader reader = null;
        if(!file.exists()){
            file.createNewFile();
            output = new FileOutputStream(file, true);
            reader = new BufferedReader(new CharArrayReader(reportContent.toString().toCharArray()));
            String headLine = reader.readLine()+"\t"+"TrackingNumber"+"\n";
            output.write(headLine.getBytes());
        }else{
            output = new FileOutputStream(file, true);
            reader = new BufferedReader(new CharArrayReader(reportContent.toString().toCharArray()));
        }
        
        String line = null;
        boolean find = false;
        while((line = reader.readLine()) != null){
            if(line.startsWith(sEntity.getAmzOrderId())){
                String temp = line + "\t"+sEntity.getTrackingNumber()+"\n";
                output.write(temp.getBytes());
                find = true;
            }else{
                if(find == true)break;
            }
        }
        output.flush();
        output.close();
    }

    private void moveBackFile(String filename,String outfilename){
        String backpath = filepath + "/bak";
        File file = new File(backpath);
        if(!file.exists()){
            file.mkdirs();
        }

        File oldfile = new File(filepath,filename);
        oldfile.renameTo(new File(backpath, filename));
    }
}
