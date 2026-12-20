package com.example.mobilelabs;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 实验四 · 任务1：Photo Picker 图片选择与预览。
 * <p>
 * 使用 Activity Result API 的 {@link ActivityResultContracts.PickVisualMedia} 契约：
 * <ul>
 *   <li>Android 13(API 33) 及以上会打开系统照片选择器（Photo Picker），
 *       无需申请 READ_MEDIA_IMAGES 权限；</li>
 *   <li>低版本上该契约会自动回退到 ACTION_GET_CONTENT 隐式 Intent，
 *       由系统的文件/图库应用 respond；</li>
 *   <li>回调拿到的是 content:// Uri，选择器会自动授予临时读取权限，
 *       因此可以直接 ImageView#setImageUri() 显示。</li>
 * </ul>
 * 再次点击"选择图片"或"重新选择"会更新预览内容。
 */
public class PhotoPickerActivity extends AppCompatActivity {

    private TextView tvPlaceholder;
    private ImageView ivPreview;
    private Button btnRepick;

    /** 注册图片选择契约：回调参数就是选中图片的 Uri，取消时为 null */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) {
                    // 用户中途取消：保留上一次的预览，不做改动
                    return;
                }
                showImage(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_picker);

        tvPlaceholder = findViewById(R.id.tvPlaceholder);
        ivPreview = findViewById(R.id.ivPreview);
        btnRepick = findViewById(R.id.btnRepick);

        findViewById(R.id.btnPickImage).setOnClickListener(v -> launchPicker());
        btnRepick.setOnClickListener(v -> launchPicker());
    }

    /** 发起选择：ImageOnly 表示只选图片，不选视频 */
    private void launchPicker() {
        PickVisualMediaRequest request = new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build();
        pickImageLauncher.launch(request);
    }

    /** 显示选中的图片，并切换占位文字 / 重新选择按钮的状态 */
    private void showImage(Uri uri) {
        ivPreview.setImageURI(uri);
        ivPreview.setVisibility(View.VISIBLE);
        tvPlaceholder.setVisibility(View.GONE);
        btnRepick.setEnabled(true);
        Toast.makeText(this, R.string.lab4_t1_picked, Toast.LENGTH_SHORT).show();
    }
}
