package com.devdroid.easybiz.recyclerview;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.devdroid.easybiz.R;
import com.devdroid.easybiz.model.Luxury;

import java.util.ArrayList;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class LuxuryRecyclerViewAdapter extends RecyclerView.Adapter<LuxuryRecyclerViewAdapter.ViewHolder> {

    // This many items or fewer are shown as "Only 5 left"
    private static final int LOW_STOCK= 5;

    private ArrayList<Luxury>luxuryArrayList= new ArrayList<>();
    private final ArrayList<Luxury> filteredItems = new ArrayList<>();
    private final Context context;

    public LuxuryRecyclerViewAdapter( final Context context,ArrayList<Luxury> luxuryArrayList) {
        this.luxuryArrayList = luxuryArrayList;
        this.context = context;
        filteredItems.addAll(luxuryArrayList);
    }

    // Shows only the items of the given type (null for every type) whose name or description contains the text
    public void filter(String type, String text)
    {
        String query= text.trim().toLowerCase(Locale.getDefault());
        filteredItems.clear();
        for(Luxury luxury: luxuryArrayList)
        {
            boolean typeMatches= type==null || type.equalsIgnoreCase(luxury.getProduct_type());
            if(typeMatches && (contains(luxury.getProduct_name(),query) || contains(luxury.getProduct_description(),query)))
            {
                filteredItems.add(luxury);
            }
        }
        notifyDataSetChanged();
    }

    private boolean contains(String value, String query)
    {
        return query.isEmpty() || (value!=null && value.toLowerCase(Locale.getDefault()).contains(query));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_apparel,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Luxury luxury= filteredItems.get(holder.getAdapterPosition());

        Glide.with(context).load(luxury.getImage_url()).into(holder.productImage);
        holder.productName.setText(luxury.getProduct_name());
        showOrHide(holder.productDescription,luxury.getProduct_description());
        showOrHide(holder.productPrice,TextUtils.isEmpty(luxury.getProduct_price()) ? null : "Price: "+luxury.getProduct_price());
        showOrHide(holder.luxuryItemsRemaining,getStockText(luxury.getItems_remaining()));

    }

    // Leaves no empty line when a product is missing a detail
    private void showOrHide(TextView textView, String text)
    {
        textView.setText(text);
        textView.setVisibility(TextUtils.isEmpty(text) ? View.GONE : View.VISIBLE);
    }

    private String getStockText(Long itemsRemaining)
    {
        if(itemsRemaining==null)
        {
            return null;
        }
        if(itemsRemaining<=0)
        {
            return "Out of stock";
        }
        if(itemsRemaining<=LOW_STOCK)
        {
            return "Only "+itemsRemaining+" left";
        }
        return itemsRemaining+" in stock";
    }

    @Override
    public int getItemCount() {

        return filteredItems.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {
        ImageView productImage;
        TextView productName;
        TextView productDescription;
        TextView productPrice;
        TextView luxuryItemsRemaining;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage= itemView.findViewById(R.id.luxuryImageView);
            productName= itemView.findViewById(R.id.luxuryName);
            productDescription= itemView.findViewById(R.id.luxuryDescription);
            productPrice= itemView.findViewById(R.id.luxuryPrice);
            luxuryItemsRemaining= itemView.findViewById(R.id.luxuryRemaining);
        }
    }
}
