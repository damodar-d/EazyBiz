package com.devdroid.easybiz.model;

import android.text.TextUtils;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

// One order in the cart tab. Serializable, so it can be sent to DetailedCartOrderActivity in an intent.
public class OnlineOrder implements Serializable {

    private String order_number;
    private String date_placed;
    private String date_of_delivery;
    private String mode_of_transaction;
    private String customer_name;
    private String dealer_name;
    private String address;
    private long delivery_charge;
    private ArrayList<OnlineOrderProduct> products= new ArrayList<>();

    public OnlineOrder()
    {

    }

    public String getOrder_number() {
        return order_number;
    }

    public OnlineOrder setOrder_number(String order_number) {
        this.order_number = order_number;
        return this;
    }



    public String getDate_placed() {
        return date_placed;
    }

    public OnlineOrder setDate_placed(String date_placed) {
        this.date_placed = date_placed;
        return this;
    }

    public String getDate_of_delivery() {
        return date_of_delivery;
    }

    public OnlineOrder setDate_of_delivery(String date_of_delivery) {
        this.date_of_delivery = date_of_delivery;
        return this;
    }

    public String getMode_of_transaction() {
        return mode_of_transaction;
    }

    public OnlineOrder setMode_of_transaction(String mode_of_transaction) {
        this.mode_of_transaction = mode_of_transaction;
        return this;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public OnlineOrder setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
        return this;
    }

    public String getDealer_name() {
        return dealer_name;
    }

    public OnlineOrder setDealer_name(String dealer_name) {
        this.dealer_name = dealer_name;
        return this;
    }

    public String getAddress() {
        return address;
    }

    public OnlineOrder setAddress(String address) {
        this.address = address;
        return this;
    }

    // In rupees, 0 when delivery is free
    public long getDelivery_charge() {
        return delivery_charge;
    }

    public OnlineOrder setDelivery_charge(long delivery_charge) {
        this.delivery_charge = delivery_charge;
        return this;
    }

    public ArrayList<OnlineOrderProduct> getProducts() {
        return products;
    }

    public OnlineOrder setProducts(ArrayList<OnlineOrderProduct> products) {
        this.products = products;
        return this;
    }

    // "5 items", counting every piece: 2 dolls and 3 cars are 5 items
    public String totalItemsText()
    {
        int totalItems= 0;
        for(OnlineOrderProduct product: products)
        {
            totalItems+= product.getQuantity();
        }
        return totalItems==1 ? "1 item" : totalItems+" items";
    }

    public long subtotal()
    {
        long subtotal= 0;
        for(OnlineOrderProduct product: products)
        {
            subtotal+= product.total();
        }
        return subtotal;
    }

    public long totalPayment()
    {
        return subtotal()+delivery_charge;
    }

    // "Barbie Doll, Gift Box"
    public String productNames()
    {
        ArrayList<String> names= new ArrayList<>();
        for(OnlineOrderProduct product: products)
        {
            names.add(product.getName());
        }
        return TextUtils.join(", ",names);
    }

    // 124999 becomes ₹1,24,999
    public static String formatRupees(long amount)
    {
        return "₹"+NumberFormat.getIntegerInstance(new Locale("en","IN")).format(amount);
    }
}
