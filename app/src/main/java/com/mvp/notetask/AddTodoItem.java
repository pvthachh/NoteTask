package com.mvp.notetask;

import static com.mvp.notetask.PageFragment.toDoItems;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.widget.SwitchCompat;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.mvp.notetask.Utils.MyDateTimeUtils;
import com.mvp.notetask.Utils.UpdateDatabase;
import com.mvp.notetask.databinding.ActivityAddTodoItemBinding;

import java.util.ArrayList;
import java.util.Calendar;


public class AddTodoItem extends AppCompatActivity implements DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener {


    ToDoItem toDoItem;
    MyDateTimeUtils dateTimeUtils;
    UpdateDatabase updateDatabase;

    String content;
    String date;
    String time;

    // Old content for edit function
    String oldContent = "";
    String oldReminder = "";
    Boolean oldHasReminder;
    Boolean oldDone;
    Boolean existingData;

    // rowID after adding into database
    private long newRowId;

    // rowID after deleting from database
    private long oldRowId;

    private ActivityAddTodoItemBinding binding;
    private com.google.android.material.textfield.TextInputEditText materialTextInput;
    private Button buttonSetDate;
    private Button buttonSetTime;
    private SwitchCompat reminderSwitch;
    private TextView reminderText;
    private com.google.android.material.floatingactionbutton.FloatingActionButton addTodoBtn;

//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_add_todo_item);
//        existingData = loadDataIfExist();
//
//        binding = ActivityAddTodoItemBinding.inflate(getLayoutInflater());
//
//        // lấy view
//        materialTextInput = binding.todoEditText;
//
////        addTodoBtn = binding.addTodoBtn;
//        addTodoBtn = findViewById(R.id.addTodoBtn);
//        reminderSwitch = findViewById(R.id.reminderSwitch);
//        buttonSetDate = findViewById(R.id.buttonSetDate);
//        buttonSetTime = findViewById(R.id.buttonSetTime);
//        reminderText = findViewById(R.id.reminderText);
//        toDoItems = new ArrayList<>();
//        initializeComponents();
//    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTodoItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // lấy view từ binding
        materialTextInput = binding.todoEditText;
        addTodoBtn = binding.addTodoBtn;

        reminderSwitch = binding.reminderSwitch;
        buttonSetDate = binding.buttonSetDate;
        buttonSetTime = binding.buttonSetTime;
        reminderText = binding.reminderText;

        existingData = loadDataIfExist();
        initializeComponents();
    }

    // attach view with controllers
    private void initializeComponents() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.add_todo_item);
        }
        updateDatabase = new UpdateDatabase();
        dateTimeUtils = new MyDateTimeUtils();
        date ="";
        time ="";

        Log.d("TEST", "switch = " + reminderSwitch);

        // if switch is check then reveal data and time picker
        reminderSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (!isChecked) {
                    buttonSetDate.setVisibility(View.GONE);
                    buttonSetTime.setVisibility(View.GONE);
                    reminderText.setVisibility(View.GONE);
                    reminderText.setText(getString(R.string.reminder_set_at));
                    date = "";
                    time = "";
                } else {
                    buttonSetDate.setVisibility(View.VISIBLE);
                    buttonSetTime.setVisibility(View.VISIBLE);
                    reminderText.setVisibility(View.VISIBLE);
                }
            }
        });

        buttonSetDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar now = Calendar.getInstance();

                DatePickerDialog dpd = new DatePickerDialog(
                        AddTodoItem.this,
                        (view, year, month, dayOfMonth) -> {

                            // ✅ FIX QUAN TRỌNG
                            date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);

                            Log.d("TEST", "DATE = " + date);

                            // update UI
                            reminderText.setText(
                                    getString(R.string.reminder_set_at) + " " + date + " " + time
                            );
                        },
                        now.get(Calendar.YEAR),
                        now.get(Calendar.MONTH),
                        now.get(Calendar.DAY_OF_MONTH)
                );

                dpd.show();
            }
        });

        buttonSetTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar now = Calendar.getInstance();

                TimePickerDialog tpd = new TimePickerDialog(
                        AddTodoItem.this,
                        (view, hourOfDay, minute) -> {

                            // ✅ FIX QUAN TRỌNG
                            time = String.format("%02d:%02d", hourOfDay, minute);

                            Log.d("TEST", "TIME = " + time);

                            reminderText.setText(
                                    getString(R.string.reminder_set_at) + " " + date + " " + time
                            );
                        },
                        now.get(Calendar.HOUR_OF_DAY),
                        now.get(Calendar.MINUTE),
                        true
                );

                tpd.show();
            }
        });

        addTodoBtn.setOnClickListener(v -> {

            content = materialTextInput.getText().toString();

            if (!validateAllInput())
                return;

            addItemToDatabase();

            if (existingData) {
                UpdateDatabase updateDatabaseInstance = new UpdateDatabase();
                oldRowId = updateDatabaseInstance.removeInDatabase(
                        oldContent, oldReminder, AddTodoItem.this
                );

                dateTimeUtils.cancelScheduledNotification(
                        dateTimeUtils.getNotification(oldContent, AddTodoItem.this),
                        AddTodoItem.this,
                        (int) oldRowId
                );
            }

            if (!date.isEmpty() && !time.isEmpty()) {
                dateTimeUtils.ScheduleNotification(
                        dateTimeUtils.getNotification(content, AddTodoItem.this),
                        AddTodoItem.this,
                        (int) newRowId,
                        date + " " + time
                );
            }

            Log.d("TEST", "content = [" + content + "]");

            // 🔥 QUAN TRỌNG
            setResult(RESULT_OK);
            finish();
        });
    }

    private Boolean validateAllInput() {

        // ❌ chưa nhập content
        if (content == null || content.trim().isEmpty()) {
            Toast.makeText(this, "Content không được để trống", Toast.LENGTH_SHORT).show();
            return false;
        }

        // ❌ chọn date nhưng chưa chọn time
        if (time.equals("") && !date.equals("")) {
            AlertDialog alertDialog = new AlertDialog.Builder(AddTodoItem.this).create();
            alertDialog.setTitle(getString(R.string.time_error));
            alertDialog.setMessage(getString(R.string.time_error_purpose));

            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK", (d, w) -> d.dismiss());

            alertDialog.setButton(AlertDialog.BUTTON_POSITIVE, "CHOOSE DEFAULT 9 A.M.", (d, w) -> {
                time = "09:00"; // ✅ FIX
                reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
            });

            alertDialog.show();
            return false;
        }

        // ❌ không thay đổi gì
        if (oldContent != null && oldReminder != null) {
            if (oldContent.equals(content) && oldReminder.equals(date + " " + time)) {
                finish();
                return false;
            }
        }

        return true;
    }

    // load data passed from another activity, return success or not
    // this one is to distinguish between add and edit activity
    private Boolean loadDataIfExist() {
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras == null) return false;
        // get attributes from intent
        oldContent = extras.getString("content");
        oldReminder = extras.getString("reminder");
        oldHasReminder = extras.getBoolean("hasReminder");
        oldDone = extras.getBoolean("done");

        materialTextInput.setText(oldContent);
        // stop here if no reminder is set, else continue
        if (oldReminder.equals(" "))
            return true;
        // split string to get specific date and time
        date = oldReminder.split("\\s+")[0];
        time = oldReminder.split("\\s+")[1];
        // change text on screen and make date time picker visible
        reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
        reminderSwitch.setChecked(true);
        buttonSetDate.setVisibility(View.VISIBLE);
        buttonSetTime.setVisibility(View.VISIBLE);
        reminderText.setVisibility(View.VISIBLE);
        return true;
    }

    // this function is to add an item into database
    private void addItemToDatabase() {

        String reminderDate;

        // 🔥 FIX CHUẨN
        if (date.isEmpty() || time.isEmpty()) {
            reminderDate = ""; // ❗ KHÔNG dùng " "
        } else {
            reminderDate = date + " " + time;
        }

        if (reminderDate.isEmpty())
            toDoItem = new ToDoItem(content, false, reminderDate, false);
        else
            toDoItem = new ToDoItem(content, false, reminderDate, true);

        Log.d("TEST", "Insert content = [" + content + "]");
        Log.d("TEST", "Reminder = [" + reminderDate + "]");

        newRowId = updateDatabase.addItemToDatabase(
                content,
                false,
                reminderDate,
                AddTodoItem.this
        );
    }


//    @Override
//    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
//        // if the date is in the past tell user to choose again
//        if (dateTimeUtils.checkInvalidDate(year, monthOfYear, dayOfMonth)){
//            AlertDialog alertDialog = new AlertDialog.Builder(AddTodoItem.this).create();
//            alertDialog.setTitle("Date not valid!");
//            alertDialog.setIcon(R.drawable.ic_warning_black_24dp);
//            alertDialog.setMessage("You are selecting a time a point of time in the past!");
//            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
//                @Override
//                public void onClick(DialogInterface dialog, int which) {
//                    dialog.dismiss();
//                }
//            });
//            alertDialog.show();
//            return;
//        }
//
//        // set date value to the value user selected and change the text
//        date = dateTimeUtils.dateToString(year, monthOfYear, dayOfMonth);
//        reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
//    }

//    @Override
//    public void onTimeSet(TimePickerDialog view, int hourOfDay, int minute, int second) {
//        // if date is not chosen first but time is chosen -> make today the default date.
//        // also check for valid time, must be today but not the past hour or minutes.
//        if (date.equals(dateTimeUtils.fillDateIfEmpty("")) && dateTimeUtils.checkInvalidTime(hourOfDay, minute)) {
//            AlertDialog alertDialog = new AlertDialog.Builder(AddTodoItem.this).create();
//            alertDialog.setTitle("Time not valid!");
//            alertDialog.setMessage("You are selecting a point of time in the past!");
//            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
//                @Override
//                public void onClick(DialogInterface dialog, int which) {
//                    dialog.dismiss();
//                }
//            });
//            alertDialog.show();
//            return;
//        }
//
//        // set time value and update text
//        time = dateTimeUtils.timeToString(hourOfDay, minute);
//        reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
//    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        if (dateTimeUtils.checkInvalidDate(year, month, dayOfMonth)){
            AlertDialog alertDialog = new AlertDialog.Builder(AddTodoItem.this).create();
            alertDialog.setTitle("Date not valid!");
            alertDialog.setMessage("You are selecting a time a point of time in the past!");
            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK", (d, w) -> d.dismiss());
            alertDialog.show();
            return;
        }

        // ✅ FIX FORMAT
        date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);

        Log.d("TEST", "DATE = " + date);

        reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {

        if (date.equals(dateTimeUtils.fillDateIfEmpty("")) && dateTimeUtils.checkInvalidTime(hourOfDay, minute)) {
            AlertDialog alertDialog = new AlertDialog.Builder(AddTodoItem.this).create();
            alertDialog.setTitle("Time not valid!");
            alertDialog.setMessage("You are selecting a point of time in the past!");
            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK", (d, w) -> d.dismiss());
            alertDialog.show();
            return;
        }

        // ✅ FIX FORMAT
        time = String.format("%02d:%02d", hourOfDay, minute);

        Log.d("TEST", "TIME = " + time);

        reminderText.setText(getString(R.string.reminder_set_at) + " " + date + " " + time);
    }
}