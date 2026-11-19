package com.example.mobilelabs;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 实验三 · 任务2：创建自定义布局的 AlertDialog。
 * <p>
 * 先用 {@code dialog_custom_login.xml} 搭好对话框界面（橙色标题条 +
 * Username / Password 输入框 + Cancel / Sign in 按钮），
 * 再通过 {@link AlertDialog.Builder#setView(View)} 把这个布局塞进 AlertDialog。
 * 注意：setView 之后不能再调用 setMessage / setPositiveButton，
 * 否则会把自定义布局挤掉，所以两个按钮的点击逻辑在布局里自己处理。
 */
public class CustomDialogActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_dialog);
        // 标题由 Manifest 的 android:label 指定（不要调用 setTitle，会挤压状态栏）

        findViewById(R.id.btnShowDialog).setOnClickListener(v -> showCustomDialog());
    }

    private void showCustomDialog() {
        // 1. 把自定义布局 inflate 出来
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_custom_login, null);
        EditText etUsername = content.findViewById(R.id.etUsername);
        EditText etPassword = content.findViewById(R.id.etPassword);

        // 2. Builder#setView 添加布局
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(content)
                .create();

        // 3. Cancel：直接关闭
        content.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        // 4. Sign in：简单校验后给出反馈
        content.findViewById(R.id.btnSignIn).setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, R.string.lab3_t2_empty_tip, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this,
                    getString(R.string.lab3_t2_sign_in_success, username),
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
        // 点输入框外/键盘弹出时不要误关闭对话框，避免登录框一闪就没
        dialog.setCanceledOnTouchOutside(false);
        // 让对话框宽度接近屏幕（默认会偏窄，输入框看起来局促）
        if (dialog.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
