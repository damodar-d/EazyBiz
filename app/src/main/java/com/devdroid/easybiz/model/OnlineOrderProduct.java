package com.devdroid.easybiz.model;

import java.io.Serializable;

// One product of an order in the cart tab
public class OnlineOrderProduct implements Serializable {

    private String name;
    private long price;
    private int quantity;
    private String image_url;

    public OnlineOrderProduct()
    {

    }

    public String getName() {
        return name;
    }

    public OnlineOrderProduct setName(String name) {
        this.name = name;
        return this;
    }

    // Price of one, in rupees
    public long getPrice() {
        return price;
    }

    public OnlineOrderProduct setPrice(long price) {
        this.price = price;
        return this;
    }

    public int getQuantity() {
        return quantity;
    }

    public OnlineOrderProduct setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public String getImage_url() {
        return image_url;
    }

    public OnlineOrderProduct setImage_url(String image_url) {
        this.image_url = image_url;
        return this;
    }

    public long total()
    {
        return price*quantity;
    }
}
