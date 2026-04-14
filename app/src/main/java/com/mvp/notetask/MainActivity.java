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

import com.mvp.notetask.Adapters.MyFragmentPagerAdapter;
import com.mvp.notetask.Database.TodoListContract;
import com.mvp.notetask.Database.TodoListDbHelper;
import com.mvp.notetask.Utils.UpdateDatabase;
import com.mvp.notetask.databinding.ActivityMainBinding;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private androidx.viewpager.widget.ViewPager pager;
    private com.google.android.material.tabs.TabLayout tabLayout;
    private ImageSwitcher descriptImage;
    private com.google.android.material.floatingactionbutton.FloatingActionButton actionButton;

    UpdateDatabase updateDatabase;
    public static ArrayList<ToDoItem> toDoItems;

    private int currentPage = 0;

    // images for switcher
    private static final int[] IMAGES = {R.drawable.inbox, R.drawable.today, R.drawable.seven_day};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        pager = binding.viewPager;
        tabLayout = binding.tabs;
        descriptImage = binding.descriptImage;
        actionButton = binding.actionButton;
        initializeComponents();
        openAndQueryDb(currentPage); // first query for inbox tab

    }

    private void initializeComponents() {
        currentPage = 0;
        openAndQueryDb(0);
        updateDatabase = new UpdateDatabase();
        // set the pager adapter. More info look in 3rd party library document
//        pager.setAdapter(new MyFragmentPagerAdapter(getSupportFragmentManager()));
        binding.viewPager.setAdapter(new MyFragmentPagerAdapter(getSupportFragmentManager()));

        binding.tabs.setupWithViewPager(binding.viewPager);

        binding.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                // đổi ảnh + màu + data
                binding.descriptImage.setImageResource(IMAGES[position]);
                changeColor(position);
                currentPage = position;
                openAndQueryDb(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        actionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivityForResult(
                        new Intent(MainActivity.this, AddTodoItem.class),
                        1
                );
            }
        });

        descriptImage.setFactory(new ViewSwitcher.ViewFactory() {
            @Override
            public View makeView() {
                // set props for image switcher
                ImageView imgview = new ImageView(getApplicationContext());
                imgview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                return imgview;
            }
        });
        // Photo flies in and out
        Animation in = AnimationUtils.loadAnimation(this,android.R.anim.slide_in_left);
        Animation out = AnimationUtils.loadAnimation(this,android.R.anim.slide_out_right);
        descriptImage.setInAnimation(in);
        descriptImage.setOutAnimation(out);
        descriptImage.setImageResource(IMAGES[0]); // first start render
    }

    // this function open and query todoitems from database
    private void openAndQueryDb(final int mPage) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                toDoItems = new ArrayList<>(); // construct a new arraylist for listview
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                pager.getAdapter().notifyDataSetChanged(); //tell pager not to cache the view or problem happens
                // see commit message ea6cfaf97c1ba3a96f55a514e612dc5f78e2da65
            }

            @Override
            protected Void doInBackground(Void... params) {
                TodoListDbHelper mDbHelper = new TodoListDbHelper(MainActivity.this);
                SQLiteDatabase db = mDbHelper.getReadableDatabase();
                Cursor cursor = null;

                try {
                    switch(mPage)
                    {
                        case 0:
                            cursor = db.rawQuery(
                                    "SELECT content, done, reminderDate FROM " +
                                            TodoListContract.TodoListEntries.TABLE_NAME,
                                    null);
                            break;

                        case 1:
                            cursor = db.rawQuery(
                                    "SELECT content, done, reminderDate FROM " +
                                            TodoListContract.TodoListEntries.TABLE_NAME +
                                            " WHERE datetime(" +
                                            TodoListContract.TodoListEntries.COLUMN_NAME_REMINDERDATE +
                                            ") BETWEEN datetime('now') AND datetime('now', '+1 day')",
                                    null);
                            break;

                        case 2:
                            cursor = db.rawQuery(
                                    "SELECT content, done, reminderDate FROM " +
                                            TodoListContract.TodoListEntries.TABLE_NAME +
                                            " WHERE datetime(" +
                                            TodoListContract.TodoListEntries.COLUMN_NAME_REMINDERDATE +
                                            ") BETWEEN datetime('now') AND datetime('now', '+7 day')",
                                    null);
                            break;

                        default:
                            cursor = null;
                    }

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

                            Log.d("DB_DEBUG", content + " | " + reminderDate); // 🔥 debug

                            toDoItems.add(new ToDoItem(
                                    content,
                                    done,
                                    reminderDate != null ? reminderDate : " ",
                                    reminderDate != null
                            ));
                            Log.d("TEST", "SIZE = " + toDoItems.size());

                        } while (cursor.moveToNext());
                    }

                } finally {
                    if (cursor != null) cursor.close(); // ✅
                    db.close(); // ✅
                }

                return null;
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
            default:
                break;
        }
    }

    // apply new fancy color based on material color tool
    private void applyNewColor (String actionBarColor, String tabStripColor, String indicatorColor) {
        ActionBar actionBar = getSupportActionBar();
        Window window = this.getWindow();

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor(actionBarColor)));
        window.setStatusBarColor(Color.parseColor(indicatorColor));
        binding.tabs.setBackgroundColor(Color.parseColor(tabStripColor));
        binding.tabs.setSelectedTabIndicatorColor(Color.parseColor(indicatorColor));
        actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(actionBarColor)));

    }

    // initiates menu options
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main_activity, menu);
        return super.onCreateOptionsMenu(menu);
    }

    // process menu item clicked
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.about_menu_item) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;

        } else if (id == R.id.clean_all_done) {
            updateDatabase.removeAllDoneItem(MainActivity.this);
            int currentPage = binding.viewPager.getCurrentItem();
            openAndQueryDb(currentPage);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onResume() {
        super.onResume();

        Log.d("TEST", "Reload DB");

        openAndQueryDb(binding.viewPager.getCurrentItem());
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            Log.d("TEST", "Reload DB from result");
            openAndQueryDb(currentPage);
        }
    }

}