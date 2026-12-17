package com.devdroid.easybiz;


import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import com.devdroid.easybiz.authentication.SessionManager;
import com.devdroid.easybiz.codes.RequestCodes;
import com.devdroid.easybiz.databaseParameters.FirebaseNodes;
import com.devdroid.easybiz.dialogFragments.AccountDialogFragment;
import com.devdroid.easybiz.drawerActivities.AboutUsActivity;
import com.devdroid.easybiz.drawerActivities.EmployeeActivity;
import com.devdroid.easybiz.drawerActivities.GiftsActivity;
import com.devdroid.easybiz.drawerActivities.LuxuryActivity;
import com.devdroid.easybiz.drawerActivities.ProvidersActivity;
import com.devdroid.easybiz.drawerActivities.RecentPurchasesActivity;
import com.devdroid.easybiz.drawerActivities.ToysActivity;

import com.devdroid.easybiz.recyclerview.ToysListAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import androidx.appcompat.app.AppCompatActivity;

import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{

    ActionBarDrawerToggle toggle;
    AlertDialog.Builder cancelAlertDialog,signOutDialog;
    BottomNavigationView bottomNavigationView;
    DatabaseReference userEmailsNode,acceptedNode,pendingNode,registeredUsersNode,toysNode;
    DrawerLayout drawerLayout;
    FirebaseAuth auth;
    FirebaseDatabase database;
    FragmentManager fragmentManager;
    Intent intent;
    NavigationView navigationViewMain;
    NotificationManager notificationManager;
    TextView userEmailID,userShopName;
    Toolbar toolbar;
    ToysListAdapter toysListAdapter;
    public static String url="https://sites.google.com/view/easybiz-privacy-policy/home";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        Log.i("Thread Name: ", "run: "+Thread.currentThread().getName());
        database=FirebaseDatabase.getInstance();
        registeredUsersNode= database.getReference("Registered Users");
        acceptedNode=database.getReference("Accepted");
        pendingNode=database.getReference("Pending");
        toysNode=database.getReference("Toys");
        auth= FirebaseAuth.getInstance();

        getReferences();
        getManagers();
        setDrawerHeader();
        cancelAlertDialog= backPressExitDialog();
        signOutDialog=backPressExitDialog();
        setSupportActionBar(toolbar);
        toggle= new ActionBarDrawerToggle(this,drawerLayout,R.string.open_navigation_drawer,R.string.close_navigation_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        navigationViewMain.setNavigationItemSelectedListener(this);
//        binding = ActivityMainBinding.inflate(getLayoutInflater());
//        setContentView(binding.getRoot());
//        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
//        ViewPager viewPager = binding.viewPager;
//        viewPager.setAdapter(sectionsPagerAdapter);
//        TabLayout tabs = binding.tabs;
//        tabs.setupWithViewPager(viewPager);
//        FloatingActionButton fab = binding.fab;

//        fab.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
//                        .setAction("Action", null).show();
//            }
//        });

        // Opens the fragment whose id in navigation/main_navigation.xml matches the tapped tab
        NavHostFragment navHostFragment= (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavigationUI.setupWithNavController(bottomNavigationView,navHostFragment.getNavController());
    }

    private void setDrawerHeader() {

        View view= navigationViewMain.getHeaderView(0);
        userShopName= view.findViewById(R.id.header_shopName);
        userEmailID= view.findViewById(R.id.userEmail);
        Intent intent= getIntent();
        Log.i("Abhiram", "setDrawerHeader: "+ intent.getStringExtra(RequestCodes.INTENT_EXTRA_SHOP_NAME));
        registeredUsersNode.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(auth.getCurrentUser()!=null) {

                    userShopName.setText("Abhiram Shop");
                    userEmailID.setText(auth.getCurrentUser().getEmail());
                }
                else
                {
                    // Nobody is signed in, so there may be no shop name, or the shop may not be registered.
                    // In that case leave the header as it is.
                    String shopName = getIntent().getStringExtra(RequestCodes.INTENT_EXTRA_SHOP_NAME);
                    if(!TextUtils.isEmpty(shopName) && snapshot.hasChild(shopName))
                    {
                        DataSnapshot user = snapshot.child(shopName);
                        userShopName.setText(user.child(FirebaseNodes.SHOP_NAME).getValue(String.class));
                        userEmailID.setText(user.child(FirebaseNodes.EMAIL).getValue(String.class));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        Intent intent;

        if(item.getItemId()==R.id.menu_toys) {open(ToysActivity.class);}
        else if (item.getItemId()==R.id.menu_gifts){open(GiftsActivity.class);}
        else if (item.getItemId()==R.id.menu_luxury){open(LuxuryActivity.class);}
        else if (item.getItemId()==R.id.menu_about_us){open(AboutUsActivity.class);}
        else if (item.getItemId()==R.id.menu_data_privacy){openDataPrivacyWeb();}
        else if (item.getItemId()==R.id.menu_employees){open(EmployeeActivity.class);}
        else if (item.getItemId()==R.id.menu_providers){open(ProvidersActivity.class);}
        else if (item.getItemId()==R.id.menu_recent_orders){open(RecentPurchasesActivity.class);}
        else if (item.getItemId()==R.id.menu_sign_out){confirmSignOut();}
        else{}
        switch (item.getItemId())
        {




            default:
                return false;

        }
    }

    private void confirmSignOut(){

        drawerLayout.closeDrawer(GravityCompat.START);
        View signoutDialogView = getLayoutInflater().inflate(R.layout.dialog_signout,null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(signoutDialogView).create();

        signoutDialogView.findViewById(R.id.btnConfirmSignOut).setOnClickListener((view)->{
            SessionManager.signOut(this);
            dialog.dismiss();
        });

        signoutDialogView.findViewById(R.id.btnCancelSignOut).setOnClickListener((view)->{
            dialog.dismiss();
        });


        dialog.show();

    }

    private void open(Class<?> screen){
        drawerLayout.closeDrawer(GravityCompat.START);
        startActivity(new Intent(this,screen));
    }

    private void openDataPrivacyWeb(){

    }
    @Override
    public void onBackPressed() {
        if(drawerLayout.isDrawerOpen(GravityCompat.START))
        {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
        else
        {
            cancelAlertDialog.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    MainActivity.super.onBackPressed();
                }
            })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });
            cancelAlertDialog.create().show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {


        getMenuInflater().inflate(R.menu.toolbar_menu,menu);
        MenuItem account_button= menu.getItem(0);
        account_button.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {

                Log.i("Abhiram", "onMenuItemClick: call received");
                AccountDialogFragment accountDialogFragment= new AccountDialogFragment();
                accountDialogFragment.show(fragmentManager,"Account Fragment");
                return true;
            }
        });


        return super.onCreateOptionsMenu(menu);

    }


    private void getManagers()
    {
        fragmentManager= getSupportFragmentManager();
        notificationManager= (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private void initViews()
    {
        getWindow().setStatusBarColor(getResources().getColor(R.color.status_bar_color_main_activity));
        toolbar= findViewById(R.id.toolbar);
        drawerLayout= findViewById(R.id.drawer_layout);
        navigationViewMain= findViewById(R.id.navigation_view_main);
        bottomNavigationView= findViewById(R.id.main_bottom_navigation);
    }

    private AlertDialog.Builder backPressExitDialog()
    {
        AlertDialog.Builder builder= new AlertDialog.Builder(this);
        return builder.setTitle("Exit!")
                .setMessage("Are you sure you want to exit ?");
    }


    private void getReferences()
    {
        new Thread(new Runnable() {
            @Override
            public void run() {

            }
        }).start();
    }
}