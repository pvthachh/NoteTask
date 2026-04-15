package com.mvp.notetask;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageSwitcher;
import android.widget.ImageView;
import android.widget.ViewSwitcher;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.mvp.notetask.Adapters.MyFragmentPagerAdapter;
import com.mvp.notetask.Database.TodoListContract;
import com.mvp.notetask.Database.TodoListDbHelper;
import com.mvp.notetask.Utils.UpdateDatabase;
import com.mvp.notetask.databinding.ActivityMainBinding;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private ViewPager pager;
    private TabLayout tabLayout;
    private ImageSwitcher descriptImage;
    private FloatingActionButton actionButton;

    UpdateDatabase updateDatabase;
    public static ArrayList<ToDoItem> toDoItems;

    private int currentPage = 0;
    private MyFragmentPagerAdapter pagerAdapter;

    private static final int[] IMAGES = {
            R.drawable.inbox,
            R.drawable.today,
            R.drawable.seven_day
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        pager = binding.viewPager;
        tabLayout = binding.tabs;
        descriptImage = binding.descriptImage;
        actionButton = binding.actionButton;

        initializeComponents();
    }

    private void initializeComponents() {

        updateDatabase = new UpdateDatabase();

        pagerAdapter = new MyFragmentPagerAdapter(getSupportFragmentManager());
        pager.setAdapter(pagerAdapter);
        tabLayout.setupWithViewPager(pager);

        // lần đầu load
        pager.post(() -> openAndQueryDb());

        pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {
                descriptImage.setImageResource(IMAGES[position]);
                changeColor(position);
                currentPage = position;

                openAndQueryDb(); // 🔥 chỉ gọi ở đây
            }

            @Override
            public void onPageScrollStateChanged(int state) {}
        });

        actionButton.setOnClickListener(v -> {
            startActivityForResult(
                    new Intent(MainActivity.this, AddTodoItem.class),
                    1
            );
        });

        descriptImage.setFactory(() -> {
            ImageView imgview = new ImageView(getApplicationContext());
            imgview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return imgview;
        });

        Animation in = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left);
        Animation out = AnimationUtils.loadAnimation(this, android.R.anim.slide_out_right);
        descriptImage.setInAnimation(in);
        descriptImage.setOutAnimation(out);
        descriptImage.setImageResource(IMAGES[0]);
    }

    // 🔥 QUERY ALL DATA (KHÔNG còn switch-case)
    private void openAndQueryDb() {
        new AsyncTask<Void, Void, Void>() {

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                toDoItems = new ArrayList<>();
            }

            @Override
            protected Void doInBackground(Void... params) {

                TodoListDbHelper mDbHelper = new TodoListDbHelper(MainActivity.this);
                SQLiteDatabase db = mDbHelper.getReadableDatabase();
                Cursor cursor = null;

                try {
                    cursor = db.rawQuery(
                            "SELECT content, done, reminderDate FROM " +
                                    TodoListContract.TodoListEntries.TABLE_NAME,
                            null
                    );

                    if (cursor != null && cursor.moveToFirst()) {
                        do {
                            String content = cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            TodoListContract.TodoListEntries.COLUMN_NAME_CONTENT)
                            );

                            int doneInt = cursor.getInt(
                                    cursor.getColumnIndexOrThrow(
                                            TodoListContract.TodoListEntries.COLUMN_NAME_DONE)
                            );

                            String reminderDate = cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            TodoListContract.TodoListEntries.COLUMN_NAME_REMINDERDATE)
                            );

                            boolean done = (doneInt == 1);

                            if (content == null && reminderDate == null) continue;

                            toDoItems.add(new ToDoItem(
                                    content,
                                    done,
                                    reminderDate != null ? reminderDate : " ",
                                    reminderDate != null
                            ));

                        } while (cursor.moveToNext());
                    }

                } finally {
                    if (cursor != null) cursor.close();
                    db.close();
                }

                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);

                // 🔥 update ALL fragment
                for (int i = 0; i < pagerAdapter.getCount(); i++) {
                    PageFragment fragment = pagerAdapter.getFragment(i);
                    if (fragment != null) {
                        fragment.updateData(toDoItems);
                    }
                }
            }
        }.execute();
    }

    private void changeColor(int position) {
        switch (position) {
            case 0:
                applyNewColor("#303f9f", "#757de8", "#3f51b5");
                break;
            case 1:
                applyNewColor("#a00037", "#ff5c8d", "#d81b60");
                break;
            case 2:
                applyNewColor("#4b2c20", "#a98274", "#795548");
                break;
        }
    }

    private void applyNewColor(String actionBarColor, String tabStripColor, String indicatorColor) {
        ActionBar actionBar = getSupportActionBar();
        Window window = this.getWindow();

        if (actionBar != null) {
            actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor(actionBarColor)));
        }

        window.setStatusBarColor(Color.parseColor(indicatorColor));
        binding.tabs.setBackgroundColor(Color.parseColor(tabStripColor));
        binding.tabs.setSelectedTabIndicatorColor(Color.parseColor(indicatorColor));
        actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(actionBarColor)));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            openAndQueryDb();
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}