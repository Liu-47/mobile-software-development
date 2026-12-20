package com.example.mobilelabs;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 实验四 · 任务2：使用隐式 Intent 调用系统应用（Intent 工具箱）。
 * <p>
 * 每个按钮构造一个隐式 Intent（只说明 Action / Data / Category / MIME，
 * 不指定 ComponentName），由系统匹配能处理它的应用：
 * <ul>
 *   <li>ACTION_VIEW   + http Uri  → 浏览器打开网页</li>
 *   <li>ACTION_DIAL   + tel Uri   → 拨号界面（只填号码，不拨打）</li>
 *   <li>ACTION_SENDTO + smsto Uri → 短信界面（预填收件人与正文，不发送）</li>
 *   <li>ACTION_VIEW   + geo Uri   → 地图搜索地址</li>
 *   <li>ACTION_SENDTO + mailto Uri→ 邮件界面（预填收件人、主题、正文）</li>
 *   <li>ACTION_SEND   + text/plain→ 系统分享面板</li>
 *   <li>Settings.ACTION_SETTINGS  → 系统设置</li>
 * </ul>
 * 若设备上没有能处理该 Intent 的应用，startActivity 会抛
 * ActivityNotFoundException，这里统一捕获并用 Toast 提示，避免闪退。
 */
public class IntentToolboxActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intent_toolbox);

        findViewById(R.id.btnWeb).setOnClickListener(v -> openWeb());
        findViewById(R.id.btnDial).setOnClickListener(v -> openDial());
        findViewById(R.id.btnSms).setOnClickListener(v -> openSms());
        findViewById(R.id.btnMap).setOnClickListener(v -> openMap());
        findViewById(R.id.btnEmail).setOnClickListener(v -> openEmail());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareText());
        findViewById(R.id.btnSettings).setOnClickListener(v -> openSettings());
    }

    /** 打开网页：ACTION_VIEW + http(s) Uri */
    private void openWeb() {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.baidu.com"));
        safeStart(intent);
    }

    /** 拨号界面：ACTION_DIAL 只把号码填进去，不会真的拨出 */
    private void openDial() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086"));
        safeStart(intent);
    }

    /** 编辑短信：smsto: Uri 指定收件人，sms_body 预填正文，由用户自己点发送 */
    private void openSms() {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086"));
        intent.putExtra("sms_body", getString(R.string.lab4_t2_sms_body));
        safeStart(intent);
    }

    /** 打开地图：geo:0,0?q=地址 会在地图上搜索该位置 */
    private void openMap() {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=北京天安门"));
        safeStart(intent, getString(R.string.lab4_t2_no_map));
    }

    /** 编辑邮件：mailto: Uri 预填收件人， extras 预填主题与正文 */
    private void openEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:teacher@example.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.lab4_t2_email_subject));
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.lab4_t2_email_body));
        safeStart(intent, getString(R.string.lab4_t2_no_email));
    }

    /** 分享文本：ACTION_SEND + MIME type text/plain，交给系统分享面板 */
    private void shareText() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.lab4_t2_share_content));
        try {
            // createChooser 弹出系统分享面板，标题由我们指定
            startActivity(Intent.createChooser(intent,
                    getString(R.string.lab4_t2_share_title)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.lab4_t2_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    /** 系统设置：通过系统 Settings 应用的 ACTION_SETTINGS 打开 */
    private void openSettings() {
        safeStart(new Intent(Settings.ACTION_SETTINGS));
    }

    /** 统一启动入口：捕获"目标应用不存在"，避免 App 闪退 */
    private void safeStart(Intent intent) {
        safeStart(intent, getString(R.string.lab4_t2_no_app));
    }

    private void safeStart(Intent intent, String errorMessage) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
        }
    }
}
