package com.devdroid.easybiz.drawerActivities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;

import com.devdroid.easybiz.R;
import com.devdroid.easybiz.model.Luxury;
import com.devdroid.easybiz.recyclerview.ApparelRecyclerViewAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

public class ApparelActivity extends AppCompatActivity {

    private final String TAB_ALL = "all";
    private final String TAB_APPAREL_TYPE_MEN = "men";
    private final String TAB_APPAREL_TYPE_WOMEN = "women";
    private final String TAB_APPAREL_TYPE_KIDS = "kids";

    private String currentlySelectedGender = "";

    Toolbar toolbar;

    ArrayList<Luxury> apparelItemsList;
    ApparelRecyclerViewAdapter apparelRecyclerViewAdapter;
    private RecyclerView apparelRecyclerView;
    private SearchView apparelItemsSearchView;
    private ChipGroup apparelTypeChips;
    private TabLayout tabLayout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apparel);


        initViews();
        setSupportActionBar(toolbar);
        setRecyclerViewAdapter();
        setRecyclerViewLayoutManager();
        setChipsForTabs(TAB_ALL);
        showMatchingItems();

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ApparelActivity.this.finish();
            }
        });

        apparelItemsSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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


        apparelTypeChips.setOnCheckedChangeListener((group, checkedId) -> {
            showMatchingItems();
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                if(position==0){
                    apparelItemsSearchView.setQueryHint("Search All Apparels...");
                    setChipsForTabs(TAB_ALL);
                }
                if(position==1){
                    currentlySelectedGender="Men";
                    apparelItemsSearchView.setQueryHint("Search Apparels for Men...");
                    setChipsForTabs(TAB_APPAREL_TYPE_MEN);
                }
                if(position==2){
                    currentlySelectedGender="Women";
                    apparelItemsSearchView.setQueryHint("Search Apparels for Women...");
                    setChipsForTabs(TAB_APPAREL_TYPE_WOMEN);}
                if(position==3){
                    currentlySelectedGender="Kids";
                    apparelItemsSearchView.setQueryHint("Search Apparels for Kids...");
                    setChipsForTabs(TAB_APPAREL_TYPE_KIDS);}
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });


    }

    // Applies the selected chip and the search text together
    private void showMatchingItems()
    {
        // The adapter is created when the items arrive from Firebase
        if(apparelRecyclerViewAdapter ==null) {
            return;
        }

        String type= null;
        int checkedId= apparelTypeChips.getCheckedChipId();
        if(checkedId!=View.NO_ID && checkedId!=R.id.chipAll)
        {
            Chip chip= findViewById(checkedId);
            type= chip.getText().toString();
            if(!currentlySelectedGender.isEmpty()){
                apparelItemsSearchView.setQueryHint("Search "+type+" for "+currentlySelectedGender+"...");
            }

        }
        apparelRecyclerViewAdapter.filter(type, apparelItemsSearchView.getQuery().toString());
        apparelRecyclerView.scrollToPosition(0);
    }

    private void setRecyclerViewLayoutManager() {
        apparelRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setRecyclerViewAdapter() {
        apparelItemsList = new ArrayList<>();
        apparelRecyclerViewAdapter = new ApparelRecyclerViewAdapter(this, apparelItemsList);
        apparelRecyclerView.setAdapter(apparelRecyclerViewAdapter);
    }


    private void initViews()
    {
        toolbar= findViewById(R.id.toolbar_for_activity_luxury);
        tabLayout = findViewById(R.id.apparelTabs);
        apparelRecyclerView = findViewById(R.id.luxury_recyclerView);
        apparelItemsSearchView = findViewById(R.id.apparelSearchView);
        apparelTypeChips = findViewById(R.id.apparelTypeChips);
    }

    private void setChipsForTabs(String tabSelected){


        if(tabSelected.equals(TAB_APPAREL_TYPE_MEN)){
            String[] menApparelTypes = getResources().getStringArray(R.array.men);
            apparelTypeChips.removeAllViews();
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
            int viewID = View.generateViewId();
            c.setId(viewID);
            c.setText("All");
            apparelTypeChips.addView(c);
            c.setChecked(true);
            for(String apparelCategory: menApparelTypes){
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
                chip.setId(View.generateViewId());
                chip.setId(View.generateViewId());
                chip.setText(apparelCategory);
                apparelTypeChips.addView(chip);
            }
        }
        else if(tabSelected.equals(TAB_APPAREL_TYPE_WOMEN)){
            String[] womenApparelTypes = getResources().getStringArray(R.array.women);
            apparelTypeChips.removeAllViews();
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
            int viewID = View.generateViewId();
            c.setId(viewID);
            c.setText("All");
            apparelTypeChips.addView(c);
            c.setChecked(true);
            for(String apparelCategory: womenApparelTypes){
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
                chip.setId(View.generateViewId());
                chip.setText(apparelCategory);
                apparelTypeChips.addView(chip);
            }
        }
        else if(tabSelected.equals(TAB_APPAREL_TYPE_KIDS)){
            String[] kidsApparelTypes = getResources().getStringArray(R.array.child);
            apparelTypeChips.removeAllViews();
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
            int viewID = View.generateViewId();
            c.setId(viewID);
            c.setText("All");
            apparelTypeChips.addView(c);
            c.setChecked(true);
            for(String apparelCategory: kidsApparelTypes){
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
                chip.setId(View.generateViewId());
                chip.setText(apparelCategory);
                apparelTypeChips.addView(chip);
            }
        }
        else{
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.chip_apparel_type, apparelTypeChips, false);
            int viewID = View.generateViewId();
            c.setId(viewID);
            c.setText("All");
            apparelTypeChips.addView(c);
            c.setChecked(true);
        }
    }
}