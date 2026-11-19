package com.example.mobilelabs;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 实验三 · 任务1：Android ListView 的用法。
 * <p>
 * 用 {@link SimpleAdapter} 把"名称 + 图片"的 Map 列表绑定到自定义列表项布局
 * {@code item_animal_simple}；单击某一项时：① Toast 显示选中的列表项信息；
 * ② 发送一条通知——通知图标用应用程序图标，Title 为列表项内容，正文自拟。
 */
public class ListViewActivity extends AppCompatActivity {

    /** 通知渠道 ID（Android 8.0 起发通知必须先建渠道） */
    private static final String CHANNEL_ID = "lab3_listview_channel";
    /** 单击某一项后发送通知用的请求码，保证每条通知的 PendingIntent 互不覆盖 */
    private static final int NOTIFY_BASE_ID = 1000;
    /** Android 13 起申请通知权限的请求码 */
    private static final int REQ_POST_NOTIFICATIONS = 100;
    /** 权限被拒后，等用户点了列表项再提示一次 */
    private boolean permissionAsked = false;

    /** 动物名称（与图片一一对应） */
    private static final String[] NAMES = {"Lion", "Tiger", "Monkey", "Dog", "Cat", "Elephant"};
    /** 动物图片资源 */
    private static final int[] PHOTOS = {
            R.drawable.img_lion,
            R.drawable.img_tiger,
            R.drawable.img_monkey,
            R.drawable.img_dog,
            R.drawable.img_cat,
            R.drawable.img_elephant
    };

    private NotificationManager notificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_view);
        // 标题由 Manifest 的 android:label 指定；这里不要调用 setTitle()，
        // 否则在 AppCompat 的普通标题栏样式下会把状态栏顶出屏幕。

        notificationManager = getSystemService(NotificationManager.class);
        createNotificationChannel();
        requestNotificationPermissionIfNeeded();

        // 1. 组装数据源：List<Map<String, Object>>，key 与列表项布局里的 id 对应
        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 0; i < NAMES.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", NAMES[i]);
            item.put("photo", PHOTOS[i]);
            data.add(item);
        }

        // 2. SimpleAdapter：from = 数据 key 数组，to = 列表项里的控件 id 数组
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                data,
                R.layout.item_animal_simple,
                new String[]{"name", "photo"},
                new int[]{R.id.tvName, R.id.ivPhoto});

        ListView listView = findViewById(R.id.lvAnimals);
        listView.setAdapter(adapter);

        // 3. 单击列表项：Toast + 通知
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String name = NAMES[position];
            Toast.makeText(this, getString(R.string.lab3_t1_toast, name), Toast.LENGTH_SHORT)
                    .show();
            sendNotification(position, name);
        });
    }

    /** 创建通知渠道（Android 8.0 / API 26 及以上必需） */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.lab3_t1_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(getString(R.string.lab3_t1_channel_desc));
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * 申请通知权限（Android 13 / API 33 起通知是运行时权限，不授权发出去也不显示）。
     */
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQ_POST_NOTIFICATIONS);
        permissionAsked = true;
    }

    /**
     * 发送通知：图标为应用程序图标，标题为列表项内容，正文自拟。
     */
    private void sendNotification(int position, String name) {
        // 没有通知权限时先申请，本次不发送
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            if (!permissionAsked) {
                requestNotificationPermissionIfNeeded();
            } else {
                Toast.makeText(this, R.string.lab3_t1_need_permission, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // 点击通知回到本页面
        Intent intent = new Intent(this, ListViewActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                position,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                // 通知 Icon 用应用程序图标（照着 launcher 图形画的单色矢量图）。
                // 不能直接用 @mipmap/ic_launcher：自适应图标在通知里非法，通知会被静默丢弃。
                .setSmallIcon(R.drawable.ic_stat_lab3_notify)
                .setContentTitle(name)                        // Title = 列表项内容
                .setContentText(getString(R.string.lab3_t1_notify_text, name))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build();

        notificationManager.notify(NOTIFY_BASE_ID + position, notification);
    }
}
