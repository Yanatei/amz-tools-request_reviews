package com.orc.amztools.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import lombok.Data;

@Data
public class AmzOrder {
    //tableid
    @TableId(value="id",type=IdType.AUTO)
    private Integer id;

    //orderinfo
    private String amazonOrderId;
    private String purchaseDate;
    private String orderStatus;
    private String fulfillmentChannel;
    private String orderTotal_amount;
    private Integer numberOfItemsShipped;
    private String marketplaceId;
    private String earliestShipDate;
    private String latestShipDate;
    private String shippingAddress_name;
    private String shippingAddress_city;
    private String shippingAddress_countryCode;
    private String shippingAddress_phone;
    private String shippingAddress_postalCode;
    private String shippingAddress_stateOrRegion;
    private String buyerInfo_buyerName;
    private String buyerInfo_buyerEmail;
    private String aws_region; //AWS-endpoint 区域标记

    //flag 
    //查询次数
    private Integer countTimes;
    //更新次数
    private Integer updateTimes;
    //调用请求评论次数
    private Integer reqReviewTimes;

    //退货标记 0,正常 1,退货
    private Integer refuseFlag;
    //请求评论标记
    private Integer reqReviewFlag;
    //请求评论时间
    private LocalDateTime reqReviewTime;
    private LocalDateTime updateTime;
}
