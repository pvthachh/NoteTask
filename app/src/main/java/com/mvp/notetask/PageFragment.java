package com.mvp.notetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mvp.notetask.Adapters.TodoListAdapter;
import com.mvp.notetask.databinding.FragmentPageBinding;

import java.util.ArrayList;


public class PageFragment extends Fragment {

    private FragmentPageBinding binding;

    TodoListAdapter fragmentPagerAdapter;
    private ArrayList<ToDoItem> data = new ArrayList<>();

    private static final String ARG_PAGE = "ARG_PAGE";

    public static PageFragment newInstance(int page) {
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        PageFragment fragment = new PageFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // dùng ViewBinding thay vì inflate + ButterKnife
        binding = FragmentPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fragmentPagerAdapter = new TodoListAdapter(
                requireContext(),
                R.layout.todo_item,
                data
        );

        binding.todoList.setAdapter(fragmentPagerAdapter);

        binding.todoList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getContext(), DetailTodoItem.class);

                ToDoItem item = data.get(position);
                intent.putExtra("content", item.getContent());
                intent.putExtra("reminder", item.getReminderDate());
                intent.putExtra("hasReminder", item.getHasReminder());
                intent.putExtra("done", item.getDone());

                startActivityForResult(intent, 2);
            }
        });
    }

    public void updateData(ArrayList<ToDoItem> newData) {
        data.clear();
        data.addAll(newData);

        if (fragmentPagerAdapter != null) {
            fragmentPagerAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // tránh memory leak
    }
}