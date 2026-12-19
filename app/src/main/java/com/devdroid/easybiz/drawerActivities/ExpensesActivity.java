package com.devdroid.easybiz.drawerActivities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.devdroid.easybiz.R;
import com.devdroid.easybiz.databaseParameters.FirebaseNodes;
import com.devdroid.easybiz.model.Accepted;
import com.devdroid.easybiz.recyclerview.RecentOrdersRecyclerViewAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class RecentPurchasesActivity extends AppCompatActivity {

    Toolbar toolbar;
    RecyclerView ordersRecyclerView;
    SearchView searchOrders;
    DatabaseReference ordersNode;
    RecentOrdersRecyclerViewAdapter ordersAdapter;
    private ValueEventListener ordersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent_orders);
        toolbar= findViewById(R.id.toolbar_for_activity_recent_purchases);
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RecentPurchasesActivity.this.finish();
            }
            });

        setUpOrdersList();
        setUpSearch();
        loadOrders();
    }

    private void setUpOrdersList()
    {
        ordersRecyclerView= findViewById(R.id.ordersRecyclerView);
        ordersAdapter= new RecentOrdersRecyclerViewAdapter(this);
        ordersRecyclerView.setAdapter(ordersAdapter);
    }

    private void setUpSearch()
    {
        searchOrders= findViewById(R.id.searchOrders);
        searchOrders.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                ordersAdapter.search(newText);
                return true;
            }
        });
    }

    private void loadOrders()
    {
        ordersNode= FirebaseDatabase.getInstance().getReference(FirebaseNodes.ACCEPTED);
        ordersListener= ordersNode.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                ArrayList<Accepted> orders= new ArrayList<>();
                for(DataSnapshot order: snapshot.getChildren())
                {
                    orders.add(order.getValue(Accepted.class));
                }
                ordersAdapter.setOrders(orders);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                Toast.makeText(RecentPurchasesActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        ordersNode.removeEventListener(ordersListener);
        super.onDestroy();
    }
}
