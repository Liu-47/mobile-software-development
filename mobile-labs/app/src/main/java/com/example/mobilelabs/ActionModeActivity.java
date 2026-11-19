package com.example.mobilelabs;

import android.os.Bundle;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 实验三 · 任务4：创建上下文操作模式（ActionMode）的上下文菜单。
 * <p>
 * 用一个 ListView 展示 One ~ Six 多条记录；<b>长按</b>某一行进入 ActionMode：
 * 标题栏显示 "N selected" 和勾选图标，右侧是垃圾桶删除按钮。
 * 进入 ActionMode 后继续点击其他行可多选；点垃圾桶删除所选行，点勾选图标或返回键退出。
 */
public class ActionModeActivity extends AppCompatActivity {

    /** 原始数据来源 */
    private static final String[] RAW_ITEMS = {"One", "Two", "Three", "Four", "Five", "Six"};

    private final List<String> items = new ArrayList<>();
    /** 当前选中的行（保存位置而不是对象，避免同名行互相干扰） */
    private final Set<Integer> selectedPositions = new LinkedHashSet<>();

    private ListView listView;
    private RobotAdapter adapter;
    private ActionMode actionMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_action_mode);
        // 标题由 Manifest 的 android:label 指定（不要调用 setTitle，会挤压状态栏）

        items.addAll(java.util.Arrays.asList(RAW_ITEMS));
        adapter = new RobotAdapter();

        listView = findViewById(R.id.lvActionMode);
        listView.setAdapter(adapter);

        // 长按 -> 进入上下文操作模式
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (selectedPositions.contains(position)) {
                selectedPositions.remove(position);
            } else {
                selectedPositions.add(position);
            }
            if (selectedPositions.isEmpty()) {
                finishActionMode();
            } else {
                startOrUpdateActionMode();
            }
            adapter.notifyDataSetChanged();
            return true;
        });

        // ActionMode 打开期间，单击用来多选/取消选择
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (actionMode == null) {
                return;
            }
            if (!selectedPositions.remove(position)) {
                selectedPositions.add(position);
            }
            if (selectedPositions.isEmpty()) {
                finishActionMode();
            } else {
                actionMode.setTitle(getString(R.string.lab3_t4_selected, selectedPositions.size()));
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void startOrUpdateActionMode() {
        if (actionMode == null) {
            actionMode = startActionMode(new DeleteActionModeCallback());
        }
        if (actionMode != null) {
            actionMode.setTitle(getString(R.string.lab3_t4_selected, selectedPositions.size()));
            actionMode.invalidate();
        }
    }

    private void finishActionMode() {
        if (actionMode != null) {
            actionMode.finish();
        }
    }

    /** ActionMode 回调：标题、勾选状态、菜单项点击 */
    private class DeleteActionModeCallback implements ActionMode.Callback {

        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.lab3_context_menu, menu);
            mode.setTitle(getString(R.string.lab3_t4_selected, selectedPositions.size()));
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            // 刷新标题与"完成"图标状态
            mode.setTitle(getString(R.string.lab3_t4_selected, selectedPositions.size()));
            return true;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if (item.getItemId() == R.id.action_delete) {
                deleteSelected();
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            selectedPositions.clear();
            adapter.notifyDataSetChanged();
        }
    }

    /** 删除所有选中的行（从大到小删，避免位置错乱） */
    private void deleteSelected() {
        List<Integer> positions = new ArrayList<>(selectedPositions);
        positions.sort((a, b) -> b - a);
        int count = positions.size();
        for (int position : positions) {
            if (position >= 0 && position < items.size()) {
                items.remove(position);
            }
        }
        selectedPositions.clear();
        adapter.notifyDataSetChanged();
        Toast.makeText(this, getString(R.string.lab3_t4_deleted, count), Toast.LENGTH_SHORT).show();
    }

    /** 任务4 的列表项适配器：机器人图标 + 名称，选中行蓝底 */
    private class RobotAdapter extends BaseAdapter {

        private final LayoutInflater inflater = LayoutInflater.from(ActionModeActivity.this);

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = inflater.inflate(R.layout.item_action_mode, parent, false);
            }
            TextView tvName = view.findViewById(R.id.tvItemName);
            tvName.setText(items.get(position));

            View root = view.findViewById(R.id.itemRoot);
            boolean selected = selectedPositions.contains(position);
            root.setBackgroundColor(selected
                    ? ContextCompat.getColor(ActionModeActivity.this, R.color.action_mode_selected)
                    : ContextCompat.getColor(ActionModeActivity.this, R.color.white));
            // 蓝底配白字，未选中时深色字
            tvName.setTextColor(ContextCompat.getColor(ActionModeActivity.this,
                    selected ? R.color.white : R.color.dialog_text));
            return view;
        }
    }
}
