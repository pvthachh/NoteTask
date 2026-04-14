package com.mvp.notetask.Adapters;


import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.mvp.notetask.PageFragment;

public class MyFragmentPagerAdapter extends FragmentStatePagerAdapter {

    private final int PAGE_COUNT = 3;
    private String[] tabTitles = new String[] {"Inbox", "Today", "Next 7 days"};

    public MyFragmentPagerAdapter(FragmentManager fm) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0: return PageFragment.newInstance(0);
            case 1: return PageFragment.newInstance(1);
            case 2: return PageFragment.newInstance(2);
            default: return null;
        }
    }

    @Override
    public int getCount() {
        return PAGE_COUNT;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return tabTitles[position];
    }

    @Override
    public int getItemPosition(Object object) {
        return POSITION_NONE;
    }
}