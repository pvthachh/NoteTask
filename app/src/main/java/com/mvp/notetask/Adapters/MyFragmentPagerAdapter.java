package com.mvp.notetask.Adapters;


import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.mvp.notetask.PageFragment;

import java.util.ArrayList;
import java.util.List;

public class MyFragmentPagerAdapter extends FragmentStatePagerAdapter {

    private String[] tabTitles = {"Inbox", "Today", "Next 7 days"};

    @Override
    public CharSequence getPageTitle(int position) {
        return tabTitles[position];
    }

    private final List<PageFragment> fragments = new ArrayList<>();

    public MyFragmentPagerAdapter(FragmentManager fm) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);

        fragments.add(PageFragment.newInstance(0));
        fragments.add(PageFragment.newInstance(1));
        fragments.add(PageFragment.newInstance(2));
    }

    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return fragments.size();
    }

    public PageFragment getFragment(int position) {
        return fragments.get(position);
    }
}