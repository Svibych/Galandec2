package com.example.galandec;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.galandec.databinding.ActivityMainBinding;
import com.example.galandec.ui.equipment.EquipmentFragment;
import com.example.galandec.ui.home.HomeFragment;
import com.example.galandec.ui.lighting.LightingFragment;
import com.example.galandec.ui.pendant.PendantFragment;
import com.example.galandec.ui.sensors.SensorsFragment;
import com.example.galandec.ui.automation.AutomationFragment;
import com.example.galandec.ui.account.AccountFragment;
import com.example.galandec.ui.settings.SettingsFragment;
import com.example.galandec.ui.more.MoreFragment;
import com.google.android.material.bottomnavigation.BottomNavigationItemView;
import com.google.android.material.bottomnavigation.BottomNavigationMenuView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private BottomNavigationView navView;
    private ViewPager2 viewPager;

    // Кэшируем Drawables для эффективности
    private android.graphics.drawable.Drawable backgroundSelected;
    private android.graphics.drawable.Drawable backgroundLeftAdjacent;
    private android.graphics.drawable.Drawable backgroundRightAdjacent;
    private android.graphics.drawable.Drawable backgroundDefault;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Делаем статус-бар прозрачным, но видимым
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);

        // Настраиваем ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Загружаем Drawables один раз
        backgroundSelected = getDrawable(R.drawable.background_selected);
        backgroundLeftAdjacent = getDrawable(R.drawable.background_left_adjacent);
        backgroundRightAdjacent = getDrawable(R.drawable.background_right_adjacent);
        backgroundDefault = getDrawable(R.drawable.background_default);

        // Находим BottomNavigationView
        navView = findViewById(R.id.nav_view);

        // Находим ViewPager2
        viewPager = findViewById(R.id.viewPager);
        setupViewPager();

        // Синхронизируем BottomNavigationView и ViewPager2
        setupNavigationSync();
    }

    private void setupViewPager() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Синхронизация ViewPager2 с BottomNavigationView при свайпе
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                navView.getMenu().getItem(position).setChecked(true);
                animateBackgroundChanges(position);
            }
        });
    }

    private void setupNavigationSync() {
        navView.setOnItemSelectedListener(item -> {
            int position;
            if (item.getItemId() == R.id.navigation_home) {
                position = 0;
            } else if (item.getItemId() == R.id.navigation_lighting) {
                position = 1;
            } else if (item.getItemId() == R.id.navigation_equipment) {
                position = 2;
            } else if (item.getItemId() == R.id.navigation_pendant) {
                position = 3;
            } else if (item.getItemId() == R.id.navigation_sensors) {
                position = 4;
            } else {
                return false;
            }
            viewPager.setCurrentItem(position, true);
            animateBackgroundChanges(position);
            return true;
        });
    }

    private void animateBackgroundChanges(int checkedPosition) {
        BottomNavigationMenuView menuView = (BottomNavigationMenuView) navView.getChildAt(0);
        int menuSize = navView.getMenu().size();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(300);

        animator.addUpdateListener(animation -> {
            for (int i = 0; i < menuSize; i++) {
                BottomNavigationItemView itemView = (BottomNavigationItemView) menuView.getChildAt(i);
                if (i == checkedPosition) {
                    itemView.setBackground(backgroundSelected);
                } else if (i == checkedPosition - 1) {
                    itemView.setBackground(backgroundLeftAdjacent);
                } else if (i == checkedPosition + 1) {
                    itemView.setBackground(backgroundRightAdjacent);
                } else {
                    itemView.setBackground(backgroundDefault);
                }
            }
        });

        animator.start();
    }

    // Адаптер для ViewPager2
    private static class ViewPagerAdapter extends FragmentStateAdapter {
        public ViewPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new HomeFragment();
                case 1:
                    return new LightingFragment();
                case 2:
                    return new EquipmentFragment();
                case 3:
                    return new PendantFragment();
                case 4:
                    return new SensorsFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 5; // Всего 5 фрагментов
        }
    }
}