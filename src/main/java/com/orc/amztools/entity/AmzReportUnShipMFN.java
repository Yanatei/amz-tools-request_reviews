package com.orc.amztools.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("amz_order_mfn")
public class AmzReportUnShipMFN {
    @TableField("filename")
    private String filename;
    @TableField("order_id")
    private String order_id;
    @TableField("order_item_id")
    private String order_item_id;
    @TableField("purchase_date")
    private String purchase_date;
    @TableField("payments_date")
    private String payments_date;
    @TableField("reporting_date")
    private String reporting_date;
    @TableField("promise_date")
    private String promise_date;
    @TableField("days_past_promise")
    private String days_past_promise;
    @TableField("buyer_email")
    private String buyer_email;
    @TableField("buyer_name")
    private String buyer_name;
    @TableField("buyer_phone_number")
    private String buyer_phone_number;
    @TableField("sku")
    private String sku;
    @TableField("product_name")
    private String product_name;
    @TableField("quantity_purchased")
    private String quantity_purchased;
    @TableField("quantity_shipped")
    private String quantity_shipped;
    @TableField("quantity_to_ship")
    private String quantity_to_ship;
    @TableField("ship_service_level")
    private String ship_service_level;
    @TableField("recipient_name")
    private String recipient_name;
    @TableField("ship_address_1")
    private String ship_address_1;
    @TableField("ship_address_2")
    private String ship_address_2;
    @TableField("ship_address_3")
    private String ship_address_3;
    @TableField("ship_city")
    private String ship_city;
    @TableField("ship_state")
    private String ship_state;
    @TableField("ship_postal_code")
    private String ship_postal_code;
    @TableField("ship_country")
    private String ship_country;
    @TableField("customized_url")
    private String customized_url;
    @TableField("customized_page")
    private String customized_page;
    @TableField("is_business_order")
    private String is_business_order;
    @TableField("purchase_order_number")
    private String purchase_order_number;
    @TableField("price_designation")
    private String price_designation;
    @TableField("state")
    private int state=0;
}
