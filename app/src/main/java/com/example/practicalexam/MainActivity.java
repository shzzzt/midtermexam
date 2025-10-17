package com.example.practicalexam; // Application package name

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity"; // Log tag for debugging


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            // Set the layout for the main activity, displaying a menu prompt
            setContentView(R.layout.activity_main);
            Log.d(TAG, "Layout loaded successfully");
        } catch (Exception e) {
            // Handle layout loading errors and exit the activity
            Log.e(TAG, "Failed to load layout: " + e.getMessage());
            finish();
        }
    }

    // Inflate the menu for navigating to other activities
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    // Handle menu item selections to launch corresponding activities
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Intent intent;
        switch (item.getItemId()) {
            case R.id.basicCalMenu:
                // Launch CalculatorActivity for basic arithmetic
                intent = new Intent(this, CalculatorActivity.class);
                startActivity(intent);
                return true;
            case R.id.baseNumberMenu:
                // Launch BaseCalculatorActivity for number base conversions
                intent = new Intent(this, BaseCalculatorActivity.class);
                startActivity(intent);
                return true;
            case R.id.converterMenu:
                // Launch UnitConverterActivity for unit conversions
                intent = new Intent(this, UnitConverterActivity.class);
                startActivity(intent);
                return true;
            default:
                // Handle unrecognized menu items
                return super.onOptionsItemSelected(item);
        }
    }
}