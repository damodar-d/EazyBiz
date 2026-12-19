package com.devdroid.easybiz.drawerActivities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.devdroid.easybiz.R;
import com.devdroid.easybiz.model.Gift;
import com.devdroid.easybiz.model.Luxury;
import com.devdroid.easybiz.recyclerview.GiftsRecyclerViewAdapter;
import com.devdroid.easybiz.recyclerview.LuxuryRecyclerViewAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class LuxuryActivity extends AppCompatActivity {

    Toolbar toolbar;
    ArrayList<Luxury> luxuryItemsList;
    DatabaseReference luxuryNode;
    LuxuryRecyclerViewAdapter luxuryRecyclerViewAdapter;
    private RecyclerView luxuryRecyclerView;
    private SearchView searchLuxury;
    private ChipGroup luxuryTypeChips;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_luxury);


        initViews();
        getReferences();
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LuxuryActivity.this.finish();
            }
        });

        searchLuxury.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                showMatchingItems();
                return true;
            }
        });

        luxuryTypeChips.setOnCheckedChangeListener(new ChipGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(ChipGroup group, int checkedId) {
                showMatchingItems();
            }
        });



        luxuryItemsList= new ArrayList<>();
        new Thread(new Runnable() {
            @Override
            public void run() {
                luxuryNode.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        luxuryItemsList.clear();
                        for(DataSnapshot snapshot1: snapshot.getChildren())
                        {
                            Log.i("Abhiram", "onDataChange: "+Thread.currentThread().getName());
                            Luxury luxury= snapshot1.getValue(Luxury.class);
                            luxuryItemsList.add(luxury);
                        }
                        setAdapter();
                        setManager();
                        showMatchingItems();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }
        }).start();
    }

    // Applies the selected chip and the search text together
    private void showMatchingItems()
    {
        // The adapter is created when the items arrive from Firebase
        if(luxuryRecyclerViewAdapter==null)
        {
            return;
        }

        String type= null;
        int checkedId= luxuryTypeChips.getCheckedChipId();
        if(checkedId!=View.NO_ID && checkedId!=R.id.chipAll)
        {
            Chip chip= findViewById(checkedId);
            type= chip.getText().toString();
        }
        luxuryRecyclerViewAdapter.filter(type,searchLuxury.getQuery().toString());
        luxuryRecyclerView.scrollToPosition(0);
    }

    private void setManager() {
        luxuryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setAdapter() {

        luxuryRecyclerViewAdapter= new LuxuryRecyclerViewAdapter(this,luxuryItemsList);
        luxuryRecyclerView.setAdapter(luxuryRecyclerViewAdapter);
    }

    private void getReferences() {

        Thread thread= new Thread(new Runnable() {
            @Override
            public void run() {

                luxuryNode= FirebaseDatabase.getInstance().getReference("Luxury");
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void initViews()
    {
        toolbar= findViewById(R.id.toolbar_for_activity_luxury);
        luxuryRecyclerView= findViewById(R.id.luxury_recyclerView);
        searchLuxury= findViewById(R.id.searchLuxury);
        luxuryTypeChips= findViewById(R.id.luxuryTypeChips);

    }
}