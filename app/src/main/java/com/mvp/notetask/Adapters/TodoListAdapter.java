package com.mvp.notetask.Adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mvp.notetask.R;
import com.mvp.notetask.ToDoItem;
import com.mvp.notetask.Utils.UpdateDatabase;

import java.util.List;

/**
 * Created by luongvo on 19/07/2017.
 */

/*
 * This is an adapter for todolist listview.
 */
public class TodoListAdapter extends ArrayAdapter<ToDoItem> {

    private Context context;
    private int resourceID;
    // a util to do update stuffs in the database
    UpdateDatabase updateUtil = new UpdateDatabase();

    // initiate the adapter with context, resourceID and todoItems.
    public TodoListAdapter(@NonNull Context context, @LayoutRes int resource, @NonNull List<ToDoItem> objects) {
        super(context, resource, objects);
        this.context = context;
        this.resourceID = resource;
    }

    /* A viewholder for later cache in listview. Implemented with Butterknife
     * Basically there are 3 elements in each item of the list:
     * Text content
     * A checkbox to check done or not
     * A clock icon to show if the item has a reminder or not
     */
    static class ViewHolder {
        TextView content;
        CheckBox checkDone;
        ImageView clockReminder;

        public ViewHolder(View view) {
            content = view.findViewById(R.id.todoContent);
            checkDone = view.findViewById(R.id.checkDone);
            clockReminder = view.findViewById(R.id.clockReminder);
        }
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        final ToDoItem toDoItem = getItem(position);
        if (toDoItem == null) return convertView;

        final ViewHolder viewHolder;

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resourceID, parent, false);
            viewHolder = new ViewHolder(convertView);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        viewHolder.content.setText(toDoItem.getContent());

        // 🔥 FIX listener bug
        viewHolder.checkDone.setOnCheckedChangeListener(null);
        viewHolder.checkDone.setChecked(toDoItem.getDone());

        if (toDoItem.getDone()) {
            viewHolder.content.setPaintFlags(viewHolder.content.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            viewHolder.content.setPaintFlags(viewHolder.content.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        viewHolder.clockReminder.setVisibility(
                toDoItem.getHasReminder() ? View.VISIBLE : View.INVISIBLE
        );

        viewHolder.checkDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toDoItem.setDone(isChecked);

            updateUtil.updateDoneInDatabase(
                    toDoItem.getContent(),
                    toDoItem.getReminderDate(),
                    isChecked,
                    context
            );

            if (isChecked) {
                viewHolder.content.setPaintFlags(viewHolder.content.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                viewHolder.content.setPaintFlags(viewHolder.content.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }
        });

        return convertView;
    }
    public void updateData(List<ToDoItem> newList) {
        clear();
        addAll(newList);
        notifyDataSetChanged();
    }
}
