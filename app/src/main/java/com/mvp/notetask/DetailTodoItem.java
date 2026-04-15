package com.mvp.notetask;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mvp.notetask.Utils.MyDateTimeUtils;
import com.mvp.notetask.Utils.UpdateDatabase;
import com.mvp.notetask.databinding.ActivityDetailTodoItemBinding;

public class DetailTodoItem extends AppCompatActivity {
    private ActivityDetailTodoItemBinding binding;
    String content;
    String reminder;
    Boolean hasReminder;
    Boolean done;
    UpdateDatabase updateDatabase; // util to do update stuffs in db
    MyDateTimeUtils dateTimeUtils; // util to do stuffs with notification

    private long oldRowId;

    private TextView todoInfo;
    private TextView reminderInfo;
    private FloatingActionButton editTodo;
    private FloatingActionButton deleteTodo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailTodoItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        todoInfo = binding.todoInfo;
        reminderInfo = binding.reminderInfo;
        editTodo = binding.editTodoBtn;
        deleteTodo = binding.deleteTodoBtn;
        initComponents();
        getDataFromIntent();
        assignComponents();
    }

    private void initComponents() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.detail));
        }
        updateDatabase = new UpdateDatabase();
        dateTimeUtils = new MyDateTimeUtils();
    }

    private void getDataFromIntent() {
        // because we go from main activity to here
        Intent intent = getIntent();
        content = intent.getStringExtra("content");
        reminder = intent.getStringExtra("reminder");
        hasReminder = intent.getExtras().getBoolean("hasReminder");
        done = intent.getExtras().getBoolean("done");
    }


    private void assignComponents() {
        // update UI with the content taken from intent
        todoInfo.setText(content);
        if (hasReminder)
            reminderInfo.setText(reminder);
        else reminderInfo.setText(getString(R.string.not_found));
        // if edit button is press fire add activity with a little tweak
        editTodo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailTodoItem.this, AddTodoItem.class);
                intent.putExtra("content", content);
                intent.putExtra("reminder", reminder);
                intent.putExtra("hasReminder", hasReminder);
                intent.putExtra("done", done);
                finish();
                startActivity(intent);
            }
        });

        // if delete is pressed then delete item in databse and alro remove object for notifydatsetchanged
        deleteTodo.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.item_deleted), Toast.LENGTH_SHORT).show();

            oldRowId = updateDatabase.removeInDatabase(content, reminder, this);

            if (!reminder.equals(" ")) {
                dateTimeUtils.cancelScheduledNotification(
                        dateTimeUtils.getNotification(content, this),
                        this,
                        (int) oldRowId
                );
            }

            setResult(RESULT_OK);
            finish();
        });
    }
}