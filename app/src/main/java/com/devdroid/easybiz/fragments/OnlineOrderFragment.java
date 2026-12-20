package com.devdroid.easybiz.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.devdroid.easybiz.DetailedOnlineOrderActivity;
import com.devdroid.easybiz.R;
import com.devdroid.easybiz.codes.RequestCodes;
import com.devdroid.easybiz.model.OnlineOrder;
import com.devdroid.easybiz.model.OnlineOrderProduct;
import com.devdroid.easybiz.recyclerview.CartOrdersRecyclerViewAdapter;

import java.util.ArrayList;
import java.util.Arrays;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

// Bottom navigation tab with all online orders and a search bar. Tapping an order opens its details.
public class OnlineOrderFragment extends Fragment {

    private final ArrayList<OnlineOrder> orders= new ArrayList<>();
    private CartOrdersRecyclerViewAdapter ordersAdapter;
    private RecyclerView cartRecyclerView;
    private SearchView searchOnlineOrders;
    private TextView orderCount;
    private TextView onlineOrdersMessage;

    public OnlineOrderFragment() {
        super(R.layout.fragment_online_order);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addSampleOrders();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view,savedInstanceState);
        orderCount= view.findViewById(R.id.cartOrderCount);
        searchOnlineOrders= view.findViewById(R.id.searchOnlineOrders);
        onlineOrdersMessage= view.findViewById(R.id.onlineOrdersMessage);
        cartRecyclerView= view.findViewById(R.id.cartRecyclerView);
        ordersAdapter= new CartOrdersRecyclerViewAdapter(orders,this::openOrder);
        cartRecyclerView.setAdapter(ordersAdapter);
    }

    // Runs after the typed text has been put back (tab switch or rotation), so that doesn't count as a new search
    // and the scroll position is kept
    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        showMatchingOrders();
        searchOnlineOrders.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                showMatchingOrders();
                cartRecyclerView.scrollToPosition(0);
                return true;
            }
        });
    }

    private void showMatchingOrders()
    {
        ordersAdapter.filter(searchOnlineOrders.getQuery().toString());
        int shownOrders= ordersAdapter.getItemCount();
        orderCount.setText(shownOrders==1 ? "1 order" : shownOrders+" orders");
        onlineOrdersMessage.setText(orders.isEmpty() ? "No online orders yet" : "No orders match your search");
        onlineOrdersMessage.setVisibility(shownOrders==0 ? View.VISIBLE : View.GONE);
    }

    private void openOrder(OnlineOrder order)
    {
        startActivity(new Intent(requireContext(), DetailedOnlineOrderActivity.class)
                .putExtra(RequestCodes.INTENT_EXTRA_CART_ORDER,order));
    }

    // SAMPLE DATA: replace this with the real orders before releasing the app.
    private void addSampleOrders()
    {
        orders.add(new OnlineOrder()
                .setOrder_number("1024")
                .setDate_placed("17 Dec 2026")
                .setDate_of_delivery("20 Dec 2026")
                .setMode_of_transaction("UPI")
                .setCustomer_name("Rahul Patil")
                .setDealer_name("Satara Distributors")
                .setAddress("12 MG Road, Satara, Maharashtra 415001")
                .setDelivery_charge(100)
                .setProducts(sampleProducts(
                        sampleProduct("Barbie Doll",1499,2,"baribie_doll"),
                        sampleProduct("Gift Box",349,2,"satara_distributors"),
                        sampleProduct("Racing Car",1799,1,"toyland"))));
        orders.add(new OnlineOrder()
                .setOrder_number("1023")
                .setDate_placed("15 Dec 2026")
                .setDate_of_delivery("18 Dec 2026")
                .setMode_of_transaction("Net Banking")
                .setCustomer_name("Sneha Kulkarni")
                .setDealer_name("Toyland")
                .setAddress("45 FC Road, Pune, Maharashtra 411004")
                .setProducts(sampleProducts(
                        sampleProduct("Building Blocks",899,10,"toyland"),
                        sampleProduct("Photo Frame",450,6,"satara_distributors"))));
        orders.add(new OnlineOrder()
                .setOrder_number("1022")
                .setDate_placed("10 Dec 2026")
                .setDate_of_delivery("13 Dec 2026")
                .setMode_of_transaction("Cash")
                .setCustomer_name("Amit Joshi")
                .setDealer_name("Barbie Collection")
                .setAddress("8 Station Road, Kolhapur, Maharashtra 416001")
                .setDelivery_charge(50)
                .setProducts(sampleProducts(
                        sampleProduct("Barbie Doll",1499,1,"baribie_doll"))));
    }

    private ArrayList<OnlineOrderProduct> sampleProducts(OnlineOrderProduct... products)
    {
        return new ArrayList<>(Arrays.asList(products));
    }

    private OnlineOrderProduct sampleProduct(String name, long price, int quantity, String drawableName)
    {
        return new OnlineOrderProduct()
                .setName(name)
                .setPrice(price)
                .setQuantity(quantity)
                .setImage_url("android.resource://"+requireContext().getPackageName()+"/drawable/"+drawableName);
    }
}
