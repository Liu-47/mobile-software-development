package com.example.mobilelabs;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * 实验三 · 任务3：使用 XML 定义菜单（MenuTest）。
 * <p>
 * 菜单在 {@code res/menu/lab3_menu.xml} 里定义，通过 {@link #onCreateOptionsMenu} 加载：
 * <ul>
 *     <li>字体大小：小(10sp) / 中(16sp) / 大(20sp)，点后设置测试文本字号；</li>
 *     <li>普通菜单项：点后弹 Toast 提示；</li>
 *     <li>字体颜色：红色 / 黑色，点后设置测试文本颜色。</li>
 * </ul>
 * 子菜单内互斥勾选：点击后同组其他项取消勾选、当前项勾选。
 */
public class XmlMenuActivity extends AppCompatActivity {

    /** 小号字 10sp */
    private static final float SIZE_SMALL = 10f;
    /** 中号字 16sp */
    private static final float SIZE_MEDIUM = 16f;
    /** 大号字 20sp */
    private static final float SIZE_LARGE = 20f;

    /** 字号子菜单的三个 id，用于互斥勾选 */
    private static final int[] SIZE_IDS = {
            R.id.menu_size_small, R.id.menu_size_medium, R.id.menu_size_large
    };
    /** 颜色子菜单的两个 id */
    private static final int[] COLOR_IDS = {
            R.id.menu_color_red, R.id.menu_color_black
    };

    private TextView tvTest;
    /** 当前选项菜单的引用，供切换勾选状态用 */
    private Menu optionsMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xml_menu);
        // 标题由 Manifest 的 android:label 指定（不要调用 setTitle，会挤压状态栏）
        tvTest = findViewById(R.id.tvMenuTest);
    }

    /** 加载 XML 定义的菜单 */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.lab3_menu, menu);
        optionsMenu = menu;
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // ── 字体大小（子菜单，互斥） ──
        if (id == R.id.menu_size_small) {
            tvTest.setTextSize(SIZE_SMALL);
            checkOnly(SIZE_IDS, id);
            return true;
        } else if (id == R.id.menu_size_medium) {
            tvTest.setTextSize(SIZE_MEDIUM);
            checkOnly(SIZE_IDS, id);
            return true;
        } else if (id == R.id.menu_size_large) {
            tvTest.setTextSize(SIZE_LARGE);
            checkOnly(SIZE_IDS, id);
            return true;
        }

        // ── 字体颜色（子菜单，互斥） ──
        if (id == R.id.menu_color_red) {
            tvTest.setTextColor(ContextCompat.getColor(this, R.color.menu_red));
            checkOnly(COLOR_IDS, id);
            return true;
        } else if (id == R.id.menu_color_black) {
            tvTest.setTextColor(ContextCompat.getColor(this, R.color.black));
            checkOnly(COLOR_IDS, id);
            return true;
        }

        // ── 普通菜单项：Toast 提示 ──
        if (id == R.id.menu_normal) {
            Toast.makeText(this, R.string.lab3_t3_normal_toast, Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /** 同组菜单项只勾选 selectedId 一项 */
    private void checkOnly(int[] groupIds, int selectedId) {
        if (optionsMenu == null) {
            return;
        }
        for (int id : groupIds) {
            MenuItem menuItem = optionsMenu.findItem(id);
            if (menuItem != null) {
                menuItem.setChecked(id == selectedId);
            }
        }
    }
}
